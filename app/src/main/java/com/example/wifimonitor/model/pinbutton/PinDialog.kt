package com.example.wifimonitor.model.pinbutton

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun PinDialog(
    pinState: PinUiState,          // Текущие состояние PIN: Idle / Loading / Error / Success / Blocked
    onConfirm: (String) -> Unit,   // Callback при подтверждении PIN
    onDismiss: () -> Unit          // Callback при закрытии диалога
) {
    // ===== Локальное состояние PIN-кода =====
    // 'remember' позволяет сохранить введенное значение между перерисовками Compose
    var pin by remember { mutableStateOf("") }

    // Флаг загрузки для UI (например, отображение текста "Проверка PIN")
    val isLoading = pinState is PinUiState.Loading

    // Ошибка для отображения в тексте (если есть)
    val errorText = when (pinState) {
        is PinUiState.Error -> pinState.message
        else -> null
    }

    // ===== Диалоговое окно =====
    AlertDialog(
        onDismissRequest = onDismiss, // Вызывается при попытке закрытия диалога по тапу вне его
        title = { Text("Введите PIN-код") },

        // Основной контент диалога
        text = {
            Column {
                // ===== Поле ввода PIN =====
                OutlinedTextField(
                    value = pin,                    // Текущее значение поля
                    onValueChange = { pin = it },   // Обновление состояния при вводе
                    label = { Text("PIN") },
                    isError = errorText != null,    // Подсветка ошибки, если есть
                    enabled = !isLoading,           // Блокировка поля во время проверки PIN
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword // Числовая клавиатура с маской
                    )
                )

                // ===== Отображение текста ошибки =====
                if (errorText != null) {
                    Spacer(Modifier.height(6.dp))  // Отступ
                    Text(
                        text = errorText,
                        color = Color.Red
                    )
                }

                // ===== Отображение индикатора загрузки =====
                if (isLoading) {
                    Spacer(Modifier.height(6.dp))
                    Text("⏳ Проверка PIN...")
                }
            }
        },

        // ===== Кнопка подтверждения =====
        confirmButton = {
            Button(
                onClick = { onConfirm(pin) },           // Отправка PIN при нажатии
                enabled = pin.isNotBlank() && !isLoading // Доступна только если поле не пустое и не идет проверка
            ) {
                Text("OK")
            }
        },

        // ===== Кнопка отмены =====
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading                  // Доступна только если нет загрузки
            ) {
                Text("Отмена")
            }
        }
    )
}