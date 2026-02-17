package com.example.wifimonitor.model.buttonesp

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

// Dagger/Hilt модуль.
// Используется для предоставления зависимостей,
// связанных с сетью (network layer).
@Module

// Указываем, что зависимости из этого модуля
// будут жить в SingletonComponent,
// то есть в течение всего жизненного цикла приложения.
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // Аннотация @Provides говорит Hilt,
    // что этот метод вручную создаёт зависимость,
    // а не через @Inject конструктор.
    @Provides

    // @Singleton означает:
    // один экземпляр OkHttpClient на всё приложение.
    // Это важно:
    // - повторное использование connection pool
    // - экономия памяти
    // - корректная работа keep-alive соединений
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
    // Создаём базовый OkHttpClient.
    // Конфигурация минимальная и безопасная.
    //
    // При необходимости сюда можно добавить:
    // - timeouts
    // - interceptors (логирование, auth, retry)
        // - поддержку HTTPS / certificates
        OkHttpClient.Builder().build()
}