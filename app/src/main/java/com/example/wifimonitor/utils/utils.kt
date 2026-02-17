package com.example.wifimonitor.utils

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.annotation.RequiresApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

@RequiresApi(Build.VERSION_CODES.Q)
// Функция использует Settings.Panel.ACTION_WIFI, который появился в Android 10 (Q)
fun openSystemWifiPanel(context: Context) {
    // Создаем Intent для открытия системного Wi-Fi окна (панели настроек)
    val intent = Intent(Settings.Panel.ACTION_WIFI)

    // Запускаем активити с этим Intent
    // Пользователь попадет в системное окно выбора Wi-Fi, не выходя из приложения
    context.startActivity(intent)
}


fun isLocationEnabled(context: Context): Boolean {
    // Получаем системный сервис LocationManager для проверки состояния геолокации
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    // Проверяем включен ли GPS или сетевая локация
    // isProviderEnabled возвращает true, если данный провайдер доступен
    return lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    // Возвращаем true, если хотя бы один провайдер включен
    // Используется в MonitorScreen для проверки перед получением SSID Wi-Fi
}



