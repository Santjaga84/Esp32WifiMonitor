package com.example.wifimonitor.model.buttonesp

sealed class EspEvent {

    // Обновляем UI, графики, состояние замка
    data class State(val state: EspState) : EspEvent()
    // Показываем ошибку пользователю
    data class PinError(val message: String) : EspEvent()  // <-- добавляем сюда
}