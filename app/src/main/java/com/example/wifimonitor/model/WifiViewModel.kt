package com.example.wifimonitor.model

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wifimonitor.model.buttonesp.EspEvent
import com.example.wifimonitor.model.buttonesp.EspHttpClient
import com.example.wifimonitor.model.buttonesp.EspState
import com.example.wifimonitor.model.graphs.ChartPoint
import com.example.wifimonitor.model.pinbutton.PinUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.Q) // Этот ViewModel использует API >= Android 10 (Q), потому что для получения SSID нужен доступ к современному Wi-Fi API
@HiltViewModel // Hilt автоматически внедряет зависимости в конструктор ViewModel
class WifiViewModel @Inject constructor(
    application: Application,        // Контекст приложения нужен для работы с системными сервисами Wi-Fi и ConnectivityManager
    private val espHttpClient: EspHttpClient // HTTP-клиент для взаимодействия с ESP32: отправка команд и получение состояния
) : AndroidViewModel(application) { // AndroidViewModel позволяет хранить context приложения безопасно

    // ================== Контекст приложения ==================
    @SuppressLint("StaticFieldLeak")
    private val context = application.applicationContext
    // Используем applicationContext, чтобы избежать утечки Activity при долгих Flow и callback'ах

    // ================== Состояние ESP ==================
    private val _espState = MutableStateFlow<EspState?>(null)
    val espState: StateFlow<EspState?> = _espState
    // _espState хранит текущее состояние замка (кнопка, батарея, температура, pin)
    // StateFlow позволяет Compose UI подписываться на изменения и обновлять интерфейс автоматически

    // ================== Состояние PIN ==================
    private val _pinState = MutableStateFlow<PinUiState>(PinUiState.Idle)
    val pinState = _pinState.asStateFlow()
    private var waitingPinResult = false
    // _pinState хранит текущий статус ввода PIN: Idle, Loading, Success, Error, Blocked
    // waitingPinResult — флаг, что мы ждём результат ввода PIN, чтобы не реагировать на случайные события ESP

    // ================== История графиков ==================
    private val _temperatureHistory = MutableStateFlow<List<ChartPoint>>(emptyList())
    val temperatureHistory: StateFlow<List<ChartPoint>> = _temperatureHistory
    // Список точек температуры для графика, обновляется каждый раз при получении состояния

    private val _batteryHistory = MutableStateFlow<List<ChartPoint>>(emptyList())
    val batteryHistory: StateFlow<List<ChartPoint>> = _batteryHistory
    // Список точек батареи для графика, хранит последние 300 значений, чтобы не раздувать память

    companion object {
        private const val ESP_IP = "192.168.4.1"  // Локальный IP ESP32 для HTTP-запросов
        private const val ESP_SSID = "ESP32_AP"   // SSID сети ESP32, для проверки подключения
    }

    // ================== Flow для SSID ==================
    @RequiresApi(Build.VERSION_CODES.Q)
    @SuppressLint("MissingPermission")
    val wifiSsidFlow = callbackFlow<String?> {
        // callbackFlow позволяет конвертировать callback API (ConnectivityManager) в Flow
        // Каждое изменение сети будет "выдаваться" как новый элемент потока

        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        // Получаем Wi-Fi менеджер для чтения текущего SSID

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                // Вызывается, когда характеристики сети изменились (например, подключились к Wi-Fi)
                val ssid = wifiManager.connectionInfo.ssid
                    ?.replace("\"", "") // Убираем кавычки вокруг SSID (Android оборачивает их)
                    ?.takeIf { it != "<unknown ssid>" && it != "0x" } // Фильтруем некорректные значения
                trySend(ssid) // Отправляем SSID в Flow
            }

            override fun onLost(network: Network) {
                trySend(null) // Если сеть теряется, отправляем null
            }
        }

        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI) // Отслеживаем только Wi-Fi сети
            .build()
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        cm.registerNetworkCallback(request, callback) // Регистрируем callback для получения событий сети

        // Немедленно отправляем текущее SSID при старте Flow
        trySend(
            wifiManager.connectionInfo.ssid?.replace("\"", "")
                ?.takeIf { it != "<unknown ssid>" && it != "0x" }
        )

        awaitClose { cm.unregisterNetworkCallback(callback) } // Очистка callback при закрытии Flow
    }

    // ================== Состояние подключения к ESP ==================
    @RequiresApi(Build.VERSION_CODES.Q)
    @OptIn(ExperimentalCoroutinesApi::class)
    val espStatus: StateFlow<EspStatus> =
        wifiSsidFlow.map { ssid -> // map трансформирует SSID в статус ESP
            when {
                ssid == ESP_SSID -> EspStatus.Online(null) // Подключены к нужной сети ESP32
                ssid == null -> EspStatus.NoWifi          // Wi-Fi отсутствует
                else -> EspStatus.OtherWifi               // Подключены к другой Wi-Fi сети
            }
        }.stateIn(
            viewModelScope,          // Flow живет в scope ViewModel
            SharingStarted.Eagerly,  // Flow стартует сразу при подписке
            EspStatus.NoWifi          // Начальное значение
        )

    init {
        // ================== Подписка на события ESP ==================
        viewModelScope.launch {
            espHttpClient.events.collect { event -> // collect подписывается на SharedFlow событий ESP
                when (event) {
                    is EspEvent.State -> {
                        _espState.value = event.state // Обновляем состояние замка

                        // ====== Добавляем данные в графики ======
                        val now = System.currentTimeMillis()
                        _temperatureHistory.value =
                            (_temperatureHistory.value + ChartPoint(now, event.state.temperature))
                                .takeLast(300) // Храним только последние 300 точек
                        _batteryHistory.value =
                            (_batteryHistory.value + ChartPoint(now, event.state.battery))
                                .takeLast(300)

                        handleEspState(event.state) // Обработка PIN и блокировок
                    }

                    is EspEvent.PinError -> {
                        waitingPinResult = false
                        _pinState.value = PinUiState.Error(event.message) // Показываем ошибку PIN
                    }
                }
            }
        }

        // ================== Старт опроса ESP32 ==================
        espHttpClient.start() // Запускаем цикл опроса состояния устройства
    }

    override fun onCleared() {
        // При уничтожении ViewModel останавливаем опрос ESP32, чтобы не было утечек
        espHttpClient.stop()
    }

    // ================== Обработка состояния PIN ==================
    private fun handleEspState(state: EspState) {
        if (!waitingPinResult) return // Если не ждём PIN, игнорируем изменения
        if (_pinState.value !is PinUiState.Loading) return // Реагируем только если был ввод PIN

        when {
            state.blocked == 1 -> {
                waitingPinResult = false
                _pinState.value = PinUiState.Blocked(state.blockSeconds ?: 0) // Устройство заблокировано
            }
            state.pinOk == 0 -> {
                waitingPinResult = false
                _pinState.value = PinUiState.Error("Неверный PIN") // PIN неверный
            }
            state.pinOk == 1 -> {
                waitingPinResult = false
                _pinState.value = PinUiState.Success(opened = state.button == 1) // PIN верный, замок открыт/закрыт
            }
        }
    }

    // ================== Команды замка ==================
    fun openLock(pin: String) {
        sendLockCommand(action = 1, pin = pin) // Отправка команды открыть замок
    }

    fun closeLock(pin: String) {
        sendLockCommand(action = 2, pin = pin) // Отправка команды закрыть замок
    }

    private fun sendLockCommand(action: Int, pin: String) {
        viewModelScope.launch {
            _pinState.value = PinUiState.Loading // Показываем, что идет проверка PIN
            waitingPinResult = true
            try {
                espHttpClient.sendCommandWithPin(action, pin) // Отправка команды с PIN на ESP32
            } catch (e: Exception) {
                waitingPinResult = false
                _pinState.value = PinUiState.Error("Ошибка связи с ESP32") // Ошибка сети или устройства
            }
        }
    }
}
