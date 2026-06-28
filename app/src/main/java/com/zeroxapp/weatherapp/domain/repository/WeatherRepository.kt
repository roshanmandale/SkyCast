package com.zeroxapp.weatherapp.domain.repository

import com.zeroxapp.weatherapp.domain.model.TemperatureUnit
import com.zeroxapp.weatherapp.domain.model.Weather
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    val cachedWeather: Flow<Weather?>

    suspend fun getWeatherByCity(city: String, unit: TemperatureUnit): Result<Weather>

    suspend fun getWeatherByLocation(
        latitude: Double,
        longitude: Double,
        unit: TemperatureUnit
    ): Result<Weather>
}
