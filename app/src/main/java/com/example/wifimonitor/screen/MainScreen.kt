package com.example.wifimonitor.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController


@RequiresApi(Build.VERSION_CODES.Q)
// Функция использует API >= Q (Android 10).
// Это связано с тем, что ViewModel или компоненты внутри могут использовать wifiSsidFlow, доступный только с Q
@OptIn(ExperimentalMaterial3Api::class)
// Используем экспериментальный API Material3 (Scaffold, TopAppBar и др.), требуется явная аннотация OptIn
@Composable
fun MainScreen(innerPadding: PaddingValues) {

    // Создаем навигационный контроллер для Compose Navigation
    val navController = rememberNavController()

    Scaffold(
        // Scaffold — это базовая структура экрана Material3: topBar, bottomBar, floatingActionButton, content
        // В данном случае мы пока не используем topBar/bottomBar, но Scaffold обеспечивает внутренние паддинги
    ) { innerPadding ->

        // Здесь отображаем NavHost с навигацией между экранами
        AppNavGraph(innerPadding, navController)
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AppNavGraph(innerPadding: PaddingValues, navController: NavHostController) {

    // NavHost — контейнер, который отображает экран в зависимости от текущего состояния навигации
    // startDestination — экран, который отображается первым при запуске приложения
    NavHost(
        navController = navController,
        startDestination = "MonitorScreen" // Главный экран — мониторинг состояния ESP32
    ) {

        // composable — определяет отдельный экран/маршрут для NavHost
        composable("MonitorScreen") {
            // Отображаем MonitorScreen, передаем navController для возможной навигации внутри
            // innerPadding учитывает паддинги Scaffold, чтобы контент не накладывался на systemBars
            MonitorScreen(navController, innerPadding)
        }

        // В дальнейшем можно добавлять новые экраны:
        // composable("ChartsScreen") { ChartsScreen() }
        // composable("SettingsScreen") { SettingsScreen() }
    }
}