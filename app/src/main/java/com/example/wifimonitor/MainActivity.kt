package com.example.wifimonitor

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.wifimonitor.screen.MainScreen
import com.example.wifimonitor.ui.theme.WifiMonitorTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
// Hilt аннотация для внедрения зависимостей в Activity
class MainActivity : ComponentActivity() {

    private val LOCATION_PERMISSION_REQUEST = 1001
    // Константа для запроса разрешения на доступ к геолокации
    // Используется при вызове ActivityCompat.requestPermissions и в onRequestPermissionsResult

    @RequiresApi(Build.VERSION_CODES.Q)
    // Метка, что метод использует API >= Android 10 (Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        // Функция для расширения контента приложения на всю площадь экрана,
        // включая вырезы и навигационные панели (Edge-to-Edge UI)

        // 🔹 Проверяем разрешение на доступ к геолокации
        // ACCESS_FINE_LOCATION нужен, чтобы получать SSID Wi-Fi начиная с Android 9+
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Если разрешение не предоставлено, запрашиваем у пользователя
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST
            )
        }

        setContent {
            // Основная точка входа Compose UI
            WifiMonitorTheme {
                // Применяем кастомную тему для приложения

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Scaffold — базовая структура экрана (TopAppBar, BottomBar, Snackbar и т.д.)
                    // innerPadding нужен, чтобы правильно учитывать паддинги TopAppBar и других компонентов

                    MainScreen(innerPadding)
                    // Основной Composable экран приложения
                    // Здесь будет мониторинг ESP32, графики и управление замком
                }
            }
        }
    }
}