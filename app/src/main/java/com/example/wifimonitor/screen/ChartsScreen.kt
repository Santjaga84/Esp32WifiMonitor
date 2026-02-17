package com.example.wifimonitor.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.wifimonitor.model.WifiViewModel
import com.example.wifimonitor.model.graphs.LineChart
@RequiresApi(Build.VERSION_CODES.Q)
// Функция использует API >= Q (Android 10), так как ViewModel использует wifiSsidFlow, который требует этого API
@Composable
fun ChartsScreen(
    viewModel: WifiViewModel = hiltViewModel() // Hilt автоматически предоставляет ViewModel
) {
    // Подписка на историю температуры. collectAsState() конвертирует StateFlow в Compose State
    val temp by viewModel.temperatureHistory.collectAsState()

    // Подписка на историю батареи. collectAsState() обеспечивает автоматическое обновление UI при изменении данных
    val batt by viewModel.batteryHistory.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()  // Колонка занимает весь экран
            .padding(16.dp) // Внутренний отступ от краев экрана
    ) {
        // Заголовок для графика температуры
        Text(
            "🌡 Температура",
            fontSize = 18.sp // Размер текста 18 sp
        )

        // График температуры
        LineChart(
            data = temp,  // Данные графика — список ChartPoint с временем и температурой
            minY = -20f,  // Минимальное значение по оси Y
            maxY = 80f    // Максимальное значение по оси Y
        )

        Spacer(Modifier.height(24.dp)) // Разделитель между графиками, высотой 24dp

        // Заголовок для графика батареи
        Text(
            "🔋 Батарея",
            fontSize = 18.sp
        )

        // График батареи
        LineChart(
            data = batt, // Данные графика — список ChartPoint с временем и уровнем батареи
            minY = 9f,   // Минимальное значение батареи для оси Y
            maxY = 13f   // Максимальное значение батареи для оси Y
        )
    }
}