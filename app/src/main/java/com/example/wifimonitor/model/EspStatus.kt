package com.example.wifimonitor.model

// Sealed class для описания состояния подключения к Wi-Fi и ESP32
// Используется для управления UI и логикой работы с устройством
sealed class EspStatus {

    // ===== Нет Wi-Fi =====
    // Пользователь не подключен ни к какой Wi-Fi сети
    object NoWifi : EspStatus()

    // ===== Другая Wi-Fi сеть =====
    // Пользователь подключен к Wi-Fi, но это не сеть ESP32
    // Используется для показа предупреждения, что устройство недоступно
    object OtherWifi : EspStatus()

    // ===== Устройство онлайн =====
    // ping: Long? — задержка (в миллисекундах) ответа от ESP32
    // null, если ping еще не измерен
    data class Online(val ping: Long?) : EspStatus()

    // ===== Устройство не отвечает =====
    // Wi-Fi ESP32 виден, но устройство не отвечает на HTTP-запросы
    object Offline : EspStatus()
}