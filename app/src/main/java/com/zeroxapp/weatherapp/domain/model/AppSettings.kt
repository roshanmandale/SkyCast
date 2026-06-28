package com.zeroxapp.weatherapp.domain.model

enum class ThemeMode { System, Light, Dark }

enum class TemperatureUnit(val symbol: String, val windUnit: String) {
    Celsius("C", "km/h"),
    Fahrenheit("F", "mph")
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.Celsius,
    val lastCity: String = "London",
    val recentSearches: List<String> = emptyList(),
    val onboardingCompleted: Boolean = false
)
