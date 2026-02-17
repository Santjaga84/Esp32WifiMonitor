package com.example.wifimonitor.model.loggers

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

// Синглтон-логгер для всего приложения
// Используем Hilt @Singleton и @Inject, чтобы EspLogger можно было внедрять через DI
@Singleton
class EspLogger @Inject constructor() {

    // ---- Внутренний поток логов ----
    // MutableStateFlow хранит текущее состояние списка логов
    // Начальное состояние — пустой список
    private val _logs = MutableStateFlow<List<EspLog>>(emptyList())

    // ---- Публичная версия StateFlow ----
    // Мы отдаём только read-only StateFlow наружу,
    // чтобы никто не мог случайно изменить логи напрямую
    val logs: StateFlow<List<EspLog>> = _logs

    // ---- Добавление нового лога ----
    fun log(log: EspLog) {
        _logs.update { currentList ->
            // Создаём новый список из текущего + новый лог
            // update() атомарно изменяет значение, безопасно для корутин
            currentList + log
        }
    }

    // ---- Очистка логов ----
    fun clear() {
        // Сбрасываем список на пустой
        _logs.value = emptyList()
    }
}