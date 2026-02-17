package com.example.wifimonitor.screen

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.wifimonitor.model.EspStatus
import com.example.wifimonitor.model.WifiViewModel
import com.example.wifimonitor.model.graphs.ChartCard
import com.example.wifimonitor.model.pinbutton.PinDialog
import com.example.wifimonitor.model.pinbutton.PinUiState
import com.example.wifimonitor.utils.isLocationEnabled
import com.example.wifimonitor.utils.openSystemWifiPanel

@OptIn(ExperimentalMaterial3Api::class)
// Мы используем экспериментальные компоненты Material3 (TopAppBar, Scaffold, ButtonDefaults)
@RequiresApi(Build.VERSION_CODES.Q)
// Функция требует Android 10+ для работы с wifiSsidFlow (получение SSID)
@Composable
fun MonitorScreen(
    navController: NavHostController, // Навигационный контроллер для переходов между экранами
    innerPadding: PaddingValues // Паддинги Scaffold (например, из TopAppBar)
) {

    // Получаем ViewModel через Hilt (внедрение зависимостей)
    val viewModel: WifiViewModel = hiltViewModel()

    // Compose context, используем для Toast, разрешений, системных операций
    val context = LocalContext.current

    // ------------------- Подписки на данные -------------------

    // Подписка на текущий SSID Wi-Fi через Flow
    // collectAsState конвертирует Flow в Compose State, автоматически пересоздает UI при изменении
    val wifiSsid by viewModel.wifiSsidFlow.collectAsState(initial = null)

    // Подписка на состояние ESP32: Online / Offline / NoWifi / OtherWifi
    val espStatus by viewModel.espStatus.collectAsState()

    // Подписка на текущее состояние ESP32 (температура, батарея, PIN, блокировки)
    val state by viewModel.espState.collectAsState()

    // ------------------- PIN -------------------

    val pinState by viewModel.pinState.collectAsState()
    // Флаг для отображения диалога PIN
    var showPinDialog by remember { mutableStateOf(false) }
    // Флаг действия: 1 = открыть, 2 = закрыть замок
    var pendingAction by remember { mutableStateOf<Int?>(null) }

    // ------------------- Проверка разрешений и Location -------------------

    LaunchedEffect(Unit) {
        // Проверяем включен ли Location (необходим для получения SSID)
        if (!isLocationEnabled(context)) {
            Toast.makeText(
                context,
                "Включите геолокацию для получения Wi-Fi SSID",
                Toast.LENGTH_LONG
            ).show()
        }

        // Проверяем разрешение ACCESS_FINE_LOCATION
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Запрашиваем разрешение у пользователя
            ActivityCompat.requestPermissions(
                context as Activity,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1001
            )
        }
    }

    // ------------------- Реакция на изменения PIN -------------------

    LaunchedEffect(pinState) {
        // Когда меняется pinState, реагируем соответствующим образом
        when (pinState) {
            is PinUiState.Success -> {
                // PIN верный, закрываем диалог, очищаем pendingAction
                showPinDialog = false
                pendingAction = null
                Toast.makeText(context, "✅ Успешно", Toast.LENGTH_SHORT).show()
            }

            is PinUiState.Error -> {
                // Ошибка PIN: диалог остаётся открытым, показываем сообщение
                Toast.makeText(
                    context,
                    (pinState as PinUiState.Error).message,
                    Toast.LENGTH_SHORT
                ).show()
            }

            is PinUiState.Blocked -> {
                // Замок заблокирован, закрываем диалог и pendingAction
                showPinDialog = false
                pendingAction = null

                val sec = (pinState as PinUiState.Blocked).seconds
                Toast.makeText(
                    context,
                    "⛔ Блокировка на $sec сек",
                    Toast.LENGTH_LONG
                ).show()
            }

            else -> Unit // Idle или Loading — не делаем ничего
        }
    }

    // ------------------- Scaffold -------------------

    Scaffold(
        topBar = {
            // Верхняя панель приложения
            TopAppBar(
                title = { Text("ESP32 Monitor") },
                actions = {
                    // Кнопка открытия системного Wi-Fi
                    IconButton(onClick = { openSystemWifiPanel(context) }) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = "Wi-Fi"
                        )
                    }
                }
            )
        }
    ) { padding ->

        // Column для всего контента с вертикальным скроллом
        Column(
            modifier = Modifier
                .fillMaxSize() // Занимает весь экран
                .verticalScroll(rememberScrollState()) // Скролл всей колонки
                .padding(padding) // учитываем паддинги Scaffold (например TopAppBar)
                .background(Color(0xFF6478D0)) // фон экрана
                .padding(16.dp), // внутренние отступы
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(8.dp))

            // ------------------- Wi-Fi -------------------
            Text(
                text = wifiSsid?.let { "📶 Wi-Fi: $it" } ?: "❌ Нет Wi-Fi",
                color = if (wifiSsid != null) Color(0xFF4CAF50) else Color.LightGray
            )

            Spacer(Modifier.height(8.dp))

            // ------------------- Статус ESP -------------------
            Text(
                text = when (espStatus) {
                    is EspStatus.NoWifi -> "❌ Нет Wi-Fi"
                    is EspStatus.OtherWifi -> "📡 Подключено к другой сети"
                    is EspStatus.Online -> "🟢 ESP32 online\nIP: 192.168.4.1"
                    is EspStatus.Offline -> "🔴 ESP32 offline"
                },
                color = when (espStatus) {
                    is EspStatus.Online -> Color(0xFF4CAF50)
                    is EspStatus.OtherWifi -> Color.Yellow
                    else -> Color.Red
                }
            )

            Spacer(Modifier.height(12.dp))

            // ------------------- Кнопки управления -------------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp) // промежуток между кнопками
            ) {

                // ===== Открыть замок =====
                Button(
                    onClick = {
                        if (state?.blocked == 1) {
                            // Замок заблокирован, показываем Toast
                            Toast.makeText(context, "⛔ Замок заблокирован", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        pendingAction = 1
                        showPinDialog = true // открываем диалог PIN
                    },
                    modifier = Modifier.weight(1f), // каждая кнопка занимает 50% ширины Row
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50), // зеленый
                        contentColor = Color.Black
                    )
                ) {
                    Text("🔓 Открыть замок")
                }

                // ===== Закрыть замок =====
                Button(
                    onClick = {
                        if (state?.blocked == 1) {
                            Toast.makeText(context, "⛔ Замок заблокирован", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        pendingAction = 2
                        showPinDialog = true
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB71C1C), // красный
                        contentColor = Color.White
                    )
                ) {
                    Text("🔒 Закрыть замок")
                }
            }

            // ------------------- Диалог PIN -------------------
            if (showPinDialog) {
                PinDialog(
                    pinState = pinState,
                    onConfirm = { pin ->
                        // Выполняем действие в зависимости от pendingAction
                        when (pendingAction) {
                            1 -> viewModel.openLock(pin)
                            2 -> viewModel.closeLock(pin)
                        }
                    },
                    onDismiss = {
                        showPinDialog = false
                        pendingAction = null
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            // ------------------- Статус замка -------------------
            Column {
                Text(
                    when {
                        state?.openLimit == 1 -> "🔓 Замок открыт"
                        state?.closeLimit == 1 -> "🔒 Замок закрыт"
                        else -> "⏳ Замок в движении"
                    }
                )
            }

            Spacer(Modifier.height(24.dp))

            // ------------------- График температуры -------------------
            ChartCard("🌡 Температура") {
                Text(
                    "Текущая: ${state?.temperature ?: "--"} °C",
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                // LineChart можно добавить позже
                // LineChart(
                        // data = temp.takeLast(120),
                        // minY = -20f,
                        // maxY = 80f //
                // )
            }

            Spacer(Modifier.height(16.dp))

            // ------------------- График батареи -------------------
            ChartCard("🔋 Батарея") {
                Text(
                    "Текущая: ${state?.battery ?: "--"} V",
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                if (state?.batteryEmergency == 1) {
                    Text("⚠️ Низкий заряд батареи!", color = Color.Red)
                }
                // LineChart можно добавить позже
                // LineChart( // data = batt.takeLast(60), // minY = 9f, // maxY = 13f // )
            }
        }
    }
}