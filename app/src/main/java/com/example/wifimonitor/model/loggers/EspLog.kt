package com.example.wifimonitor.model.loggers
import java.lang.System

// Sealed class позволяет ограничить набор подклассов,
// т.е. все типы логов будут строго определены здесь.
sealed class EspLog {

    // ---- Лог, когда приложение отправляет команду на ESP ----
    data class AppToEsp(
        val message: String, // Текст команды или сообщения, отправленного приложением
        val timestamp: Long = java.lang.System.currentTimeMillis()
        // Время логирования. По умолчанию ставим текущее время.
    ) : EspLog() // Наследуемся от EspLog

    // ---- Лог, когда ESP присылает сообщение обратно приложению ----
    data class EspToApp(
        val message: String, // Текст ответа от ESP
        val timestamp: Long = java.lang.System.currentTimeMillis()
        // Автоматическая отметка времени получения
    ) : EspLog()

    // ---- Системный лог для событий внутри приложения ----
    data class SystemLog(
        val message: String, // Сообщение о состоянии системы или ошибке
        val timestamp: Long = java.lang.System.currentTimeMillis()
        // Автоматическая отметка времени
    ) : EspLog()
}