package com.example.wifimonitor.model.loggers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
// ===== Composable экран для отображения логов =====
@Composable
fun EspLogScreen() {

    // Получаем ViewModel через Hilt (dependency injection)
    val viewModel: EspLogViewModel = hiltViewModel()

    // Подписываемся на StateFlow логов из ViewModel
    // collectAsState() преобразует StateFlow в State, Compose будет автоматически перерисовывать экран при изменении
    val logs by viewModel.logs.collectAsState()

    // Scaffold — базовая структура экрана (можно добавить TopBar, BottomBar, FloatingActionButton)
    Scaffold { innerPadding ->

        // LazyColumn — вертикальный список с ленивой загрузкой элементов
        // Поддерживает большие списки без проблем с производительностью
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()                  // Заполняет весь экран
                .padding(innerPadding)          // Учитывает внутренние отступы Scaffold
                .background(Color.Blue)         // Фон для всей LazyColumn
                .padding(8.dp)                  // Внутренний отступ для контента
        ) {

            // Отображаем каждый элемент списка logs
            items(logs) { log ->

                // Определяем цвет текста в зависимости от типа лога
                val color = when (log) {
                    is EspLog.AppToEsp -> Color.Cyan       // Сообщение отправлено из приложения на ESP
                    is EspLog.EspToApp -> Color.Green      // Сообщение получено с ESP
                    is EspLog.SystemLog -> Color.Gray      // Системное сообщение/лог
                }

                // Отображаем текст лога с цветом и размером
                Text(
                    text = formatLog(log),  // Форматируем строку с временем и сообщением
                    color = color,
                    fontSize = 12.sp
                )

                // Небольшой отступ между элементами
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

// ===== Функция для форматирования логов в человекочитаемый вид =====
private fun formatLog(log: EspLog): String {

    // Деструктуризация: получаем время и текст сообщения
    val (time, message) = when (log) {
        is EspLog.AppToEsp -> {
            // Преобразуем timestamp в строку HH:mm:ss
            val t = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
                .format(java.util.Date(log.timestamp))
            // Возвращаем время и текст с стрелкой APP → ESP
            t to "➡ APP → ESP: ${log.message}"
        }
        is EspLog.EspToApp -> {
            val t = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
                .format(java.util.Date(log.timestamp))
            t to "⬅ ESP → APP: ${log.message}"
        }
        is EspLog.SystemLog -> {
            val t = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
                .format(java.util.Date(log.timestamp))
            t to "⚙ ${log.message}"  // Системные сообщения
        }
    }

    // Возвращаем финальную строку с временем в квадратных скобках
    return "[$time] $message"
}