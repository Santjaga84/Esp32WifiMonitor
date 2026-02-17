package com.example.wifimonitor.model.pinbutton

// Sealed class для описания всех возможных состояний PIN-кода
// Используется для управления UI и логикой проверки PIN
sealed class PinUiState {

    // ===== Начальное состояние =====
    // Диалог открыт, пользователь еще не ввел PIN, никаких действий не выполняется
    object Idle : PinUiState()

    // ===== Состояние загрузки =====
    // Проверка PIN выполняется (например, запрос к ESP32)
    // UI может показывать индикатор загрузки и блокировать ввод
    object Loading : PinUiState()

    // ===== Успешная проверка PIN =====
    // opened: true — замок открылся
    // opened: false — замок закрыт (PIN верный, но действие закрытия)
    data class Success(val opened: Boolean) : PinUiState()

    // ===== Ошибка при вводе PIN =====
    // message содержит текст ошибки для отображения в диалоге
    data class Error(val message: String) : PinUiState()

    // ===== Замок заблокирован =====
    // seconds — время блокировки в секундах
    // Используется, если превышено количество неправильных попыток
    data class Blocked(val seconds: Int) : PinUiState()
}