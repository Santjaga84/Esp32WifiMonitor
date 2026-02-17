package com.example.wifimonitor

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
// Аннотация Hilt, которая превращает этот класс Application в контейнер зависимостей.
// Hilt генерирует код для внедрения зависимостей в Activity, Fragment, ViewModel и другие Android-компоненты.
// Это **точка входа для DI** во всём приложении.
class MyApp : Application()
// Класс Application, который создаётся первым при запуске приложения.
// Позволяет инициализировать глобальные объекты, такие как DI, библиотеки и настройки.