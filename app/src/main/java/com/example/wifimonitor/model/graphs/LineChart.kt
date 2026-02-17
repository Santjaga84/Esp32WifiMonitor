package com.example.wifimonitor.model.graphs


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import kotlin.math.max


@Composable
fun LineChart(
    data: List<ChartPoint>, // Список точек графика (модель ChartPoint)
    minY: Float,            // Минимальное значение по оси Y для нормализации
    maxY: Float             // Максимальное значение по оси Y для нормализации
) {

    // Ширина графика в dp: минимум 300, иначе пропорционально числу точек
    val chartWidth = max(data.size * 12, 300)

    // Если данных меньше двух точек — рисовать нечего
    if (data.size < 2) return

    // Обёртка для горизонтальной прокрутки
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState()) // ScrollState сохраняется при пересоздании
    ) {
        Canvas(
            modifier = Modifier
                .width(chartWidth.dp)           // ширина канваса
                .height(220.dp)                // высота канваса
                .background(Color(0xFF0E132E), RoundedCornerShape(12.dp)) // фон с закруглением
                .padding(12.dp)                // внутренние отступы
        ) {

            val chartWidth = size.width     // ширина в пикселях для Canvas
            val chartHeight = size.height   // высота в пикселях для Canvas

            val minX = data.first().time    // минимальное время (ось X)
            val maxX = data.last().time     // максимальное время (ось X)

            // ---------- Оси ----------
            // Y-ось (левая вертикальная)
            drawLine(
                color = Color.Gray,
                start = Offset(0f, 0f),
                end = Offset(0f, chartHeight),
                strokeWidth = 2f
            )

            // X-ось (нижняя горизонтальная)
            drawLine(
                color = Color.Gray,
                start = Offset(0f, chartHeight),
                end = Offset(chartWidth, chartHeight),
                strokeWidth = 2f
            )

            // ---------- Сетка по Y ----------
            val steps = 4                      // количество промежуточных делений
            val stepY = chartHeight / steps    // расстояние между линиями сетки по пикселям
            val valueStep = (maxY - minY) / steps // разница значений по Y между линиями

            repeat(steps + 1) { i ->
                val y = chartHeight - stepY * i // вычисляем Y для линии (координата Canvas начинается сверху)

                // Рисуем сетку (тонкие линии)
                drawLine(
                    color = Color(0x33FFFFFF),
                    start = Offset(0f, y),
                    end = Offset(chartWidth, y),
                    strokeWidth = 1f
                )

                // Подписываем значение сетки
                drawContext.canvas.nativeCanvas.drawText(
                    String.format("%.1f", minY + valueStep * i), // значение для Y
                    4f,           // X позиция текста
                    y - 4f,       // Y позиция текста (чуть выше линии)
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 26f
                    }
                )
            }

            // ---------- Линия графика ----------
            // Преобразуем данные в координаты Canvas
            val points = data.map {
                // X: нормализуем по времени: (t - t_min)/(t_max - t_min) * chartWidth
                val x = ((it.time - minX).toFloat() / (maxX - minX)) * chartWidth
                // Y: нормализуем по значениям: chartHeight - ((v - minY)/(maxY - minY)) * chartHeight
                val y = chartHeight - ((it.value - minY) / (maxY - minY)) * chartHeight
                Offset(x, y)
            }

            // Рисуем линии между точками
            for (i in 0 until points.size - 1) {
                drawLine(
                    color = Color(0xFF40A4FF),
                    start = points[i],
                    end = points[i + 1],
                    strokeWidth = 3f
                )
            }
        }
    }
}