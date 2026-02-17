package com.example.wifimonitor.model.buttonesp

import com.example.wifimonitor.model.loggers.EspLog
import com.example.wifimonitor.model.loggers.EspLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
// Класс объявлен Singleton, чтобы во всём приложении существовал
// ровно один экземпляр клиента работы с ESP32.
// Это важно, чтобы:
// 1) не запускать несколько polling-корутин
// 2) не дублировать HTTP-запросы
// 3) иметь единый поток событий состояния устройства
class EspHttpClient @Inject constructor(

    // OkHttpClient внедряется через DI (Hilt/Dagger).
    // Клиент должен быть сконфигурирован в DI-модуле:
    // таймауты, логирование, retry-политика и т.п.
    private val okHttpClient: OkHttpClient,
) {

    // Внутренний MutableSharedFlow для публикации событий.
    // Используется как "event bus" между data-layer и ViewModel.
    private val _events = MutableSharedFlow<EspEvent>(

        // replay = 1 означает:
        // последний отправленный Event будет немедленно получен
        // новым подписчиком (например, при пересоздании экрана).
        replay = 1,

        // extraBufferCapacity = 1 позволяет отправить событие
        // даже если в данный момент нет активных подписчиков.
        // Это защищает от потери состояния при кратковременных
        // lifecycle-изменениях (rotation, background/foreground).
        extraBufferCapacity = 1
    )

    // Публичный immutable Flow.
    // Снаружи никто не может emit'ить события,
    // только подписываться.
    val events = _events.asSharedFlow()

    // Job используется для управления жизненным циклом polling-корутины.
    // null = polling не запущен
    private var job: Job? = null

    // Запуск фонового опроса ESP32
    fun start() {

        // Защита от повторного запуска.
        // Если polling уже запущен — просто выходим.
        if (job != null) return

        // Создаём отдельный CoroutineScope:
        // - SupervisorJob: ошибка в одном запросе
        //   НЕ отменяет всю корутину
        // - Dispatchers.IO: оптимально для сетевых операций
        job = CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {

            // Цикл работает пока корутина активна
            while (isActive) {
                try {
                    // Загружаем состояние ESP32
                    loadStatus()
                } catch (e: Exception) {
                    // Исключения намеренно игнорируются,
                    // чтобы polling не прекращался.
                    // Ошибки связи — нормальная ситуация
                    // для embedded-устройств.
                }

                // Пауза между запросами (1 секунда).
                // Частоту можно вынести в конфигурацию.
                delay(1000)
            }
        }
    }

    // Остановка polling-корутины
    fun stop() {
        // Отменяем job, что автоматически:
        // - завершает while(isActive)
        // - отменяет текущие suspend-операции
        job?.cancel()
        job = null
    }

    // Парсинг JSON-ответа ESP32 в модель состояния
    private fun parseState(json: JSONObject): EspState {
        return EspState(

            // Кнопка (например: 0/1)
            button = json.getInt("button"),

            // Концевик открытия
            openLimit = json.getInt("open_limit"),

            // Концевик закрытия
            closeLimit = json.getInt("close_limit"),

            // Напряжение батареи (Double -> Float)
            battery = json.getDouble("battery").toFloat(),

            // Флаг аварийного состояния батареи
            batteryEmergency = json.getInt("battery_emergency"),

            // Температура устройства
            temperature = json.getDouble("temperature").toFloat(),

            // pinOk:
            // если поле отсутствует — optInt вернёт -1
            // takeIf превращает -1 в null
            // null = состояние неактуально
            pinOk = json.optInt("pin_ok", -1).takeIf { it != -1 },

            // Флаг блокировки устройства
            blocked = json.optInt("blocked", -1).takeIf { it != -1 },

            // Количество секунд до разблокировки
            blockSeconds = json.optInt("block_seconds", -1).takeIf { it != -1 }
        )
    }

    // Загрузка текущего состояния ESP32
    private suspend fun loadStatus() = withContext(Dispatchers.IO) {

        try {
            // Формируем HTTP GET запрос
            val request = Request.Builder()
                .url("http://192.168.4.1/api/status")
                .build()

            // Синхронный вызов OkHttp внутри IO-диспетчера
            okHttpClient.newCall(request).execute().use { response ->

                // Читаем тело ответа.
                // Если тело null — выходим без генерации события
                val body = response.body?.string() ?: return@use

                // Парсим JSON и создаём модель состояния
                val state = parseState(JSONObject(body))

                // Публикуем событие состояния в Flow
                _events.emit(EspEvent.State(state))
            }
        } catch (e: Exception) {
            // Ошибка сети / парсинга / таймаута
            // намеренно не пробрасывается выше,
            // чтобы polling продолжал работать
        }
    }

    // Отправка команды на ESP32 с PIN-кодом
    suspend fun sendCommandWithPin(action: Int, pin: String) =
        withContext(Dispatchers.IO) {

            // Формируем URL с параметрами команды
            val url = "http://192.168.4.1/api/set?btn=$action&pwd=$pin"

            try {
                val request = Request.Builder()
                    .url(url)
                    .build()

                okHttpClient.newCall(request).execute().use { response ->

                    // Если ESP32 вернула пустой ответ —
                    // считаем это ошибкой протокола
                    val body = response.body?.string()
                        ?: throw IOException("Пустой ответ ESP32")

                    // Парсим новое состояние
                    val state = parseState(JSONObject(body))

                    // Отправляем обновлённое состояние
                    _events.emit(EspEvent.State(state))
                }
            } catch (e: Exception) {

                // Любая ошибка (неверный PIN, таймаут,
                // отсутствие ESP32, malformed JSON)
                // транслируется как отдельное событие ошибки
                _events.emit(
                    EspEvent.PinError("Ошибка связи с ESP32")
                )
            }
        }
}
