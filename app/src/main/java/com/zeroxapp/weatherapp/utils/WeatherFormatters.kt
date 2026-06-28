package com.zeroxapp.weatherapp.utils

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun formatWeatherTime(epochSeconds: Long): String {
    return Instant.ofEpochSecond(epochSeconds)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("h a", Locale.getDefault()))
}

fun Double.formatOneDecimal(): String = String.format(Locale.getDefault(), "%.1f", this)
