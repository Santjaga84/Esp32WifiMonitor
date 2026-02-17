package com.example.wifimonitor.model.loggers

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// ===== ViewModel для управления логами ESP =====
@HiltViewModel  // Аннотация Hilt для автоматической инъекции зависимостей и создания ViewModel
class EspLogViewModel @Inject constructor(
    logger: EspLogger   // Hilt автоматически передаст экземпляр EspLogger
) : ViewModel() {

    // StateFlow с текущим списком логов
    // ViewModel просто делегирует поток из EspLogger, не хранит отдельное состояние
    // Compose экраны будут подписываться на logs через collectAsState()
    val logs = logger.logs

    // 🔹 Пояснение:
    // Здесь нет методов модификации логов — только чтение.
    // Все изменения идут через EspLogger.log() или EspLogger.clear().
    // Это позволяет централизованно контролировать состояние и избежать расхождений.
}