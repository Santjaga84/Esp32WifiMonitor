package com.example.wifimonitor.model.graphs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ChartCard(
    // Заголовок карточки (например: "Температура", "Батарея", "Сигнал")
    title: String,

    // Slot-параметр.
    // Позволяет передать любой Composable-контент внутрь карточки:
    // график, текст, индикатор и т.д.
    content: @Composable () -> Unit
) {
    // Material3 Card — базовый контейнер с тенью и формой
    Card(
        // Modifier управляет размером и расположением
        modifier = Modifier.fillMaxWidth(), // карточка занимает всю доступную ширину

        // Скругление углов карточки
        shape = RoundedCornerShape(16.dp),

        // Цвета карточки
        colors = CardDefaults.cardColors(
            // Тёмный фон (подходит под dashboard / monitoring UI)
            containerColor = Color(0xFF0E132E)
        )
    ) {
        // Column размещает элементы вертикально
        Column(
            // Внутренние отступы от краёв карточки
            modifier = Modifier.padding(12.dp)
        ) {
            // Заголовок карточки
            Text(
                text = title,
                color = Color.White // белый текст для контраста на тёмном фоне
            )

            // Вертикальный отступ между заголовком и контентом
            Spacer(
                modifier = Modifier.height(8.dp)
            )

            // Вставка переданного контента
            // Здесь будет:
            // - график
            // - индикатор
            // - любой кастомный UI
            content()
        }
    }
}