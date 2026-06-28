package com.zeroxapp.weatherapp.domain.model

data class Weather(
    val city: String,
    val country: String,
    val temperature: Int,
    val feelsLike: Int,
    val humidity: Int,
    val windSpeed: Double,
    val windDirection: String,
    val windDegree: Int,
    val pressure: Int,
    val visibilityKm: Double,
    val cloudCover: Int,
    val dewPoint: Int,
    val precipitationMm: Double,
    val airQualityIndex: Int?,
    val uvIndex: Double,
    val chanceOfRain: Int,
    val sunrise: String,
    val sunset: String,
    val moonrise: String,
    val moonset: String,
    val moonPhase: String,
    val condition: String,
    val description: String,
    val iconUrl: String,
    val measuredAt: Long,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val aiActivityRecommendations: String? = null
)

data class HourlyForecast(
    val epochSeconds: Long,
    val temperature: Int,
    val chanceOfRain: Int,
    val precipitationMm: Double,
    val iconUrl: String
)

data class DailyForecast(
    val date: String,
    val high: Int,
    val low: Int,
    val chanceOfRain: Int,
    val condition: String,
    val iconUrl: String
)
