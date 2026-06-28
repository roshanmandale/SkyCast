package com.zeroxapp.weatherapp.data.repository

import com.zeroxapp.weatherapp.BuildConfig
import com.zeroxapp.weatherapp.data.local.SettingsDataStore
import com.zeroxapp.weatherapp.data.model.toDomain
import com.zeroxapp.weatherapp.data.remote.AiRecommendationService
import com.zeroxapp.weatherapp.data.remote.WeatherApiService
import com.zeroxapp.weatherapp.domain.model.TemperatureUnit
import com.zeroxapp.weatherapp.domain.model.Weather
import com.zeroxapp.weatherapp.domain.repository.WeatherRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val api: WeatherApiService,
    private val settingsDataStore: SettingsDataStore,
    private val aiService: AiRecommendationService
) : WeatherRepository {
    override val cachedWeather: Flow<Weather?> = settingsDataStore.cachedWeather

    override suspend fun getWeatherByCity(city: String, unit: TemperatureUnit): Result<Weather> = runCatching {
        ensureApiKey()
        api.forecast(apiKey = BuildConfig.WEATHER_API_KEY, query = city.trim())
            .toDomain(unit)
            .let { enrichWithAi(it) }
            .also {
                settingsDataStore.saveLastCity(it.city)
                settingsDataStore.saveWeather(it)
            }
    }

    override suspend fun getWeatherByLocation(
        latitude: Double,
        longitude: Double,
        unit: TemperatureUnit
    ): Result<Weather> = runCatching {
        ensureApiKey()
        api.forecast(
            apiKey = BuildConfig.WEATHER_API_KEY,
            query = "$latitude,$longitude"
        ).toDomain(unit)
            .let { enrichWithAi(it) }
            .also {
                settingsDataStore.saveLastCity(it.city)
                settingsDataStore.saveWeather(it)
            }
    }

    private suspend fun enrichWithAi(weather: Weather): Weather = runCatching {
        val recommendations = aiService.getRecommendations(
            city = weather.city,
            temp = weather.temperature,
            condition = weather.condition,
            humidity = weather.humidity,
            windSpeed = weather.windSpeed,
            uvIndex = weather.uvIndex,
            aqi = weather.airQualityIndex
        )
        weather.copy(aiActivityRecommendations = recommendations)
    }.getOrDefault(weather)

    private fun ensureApiKey() {
        check(BuildConfig.WEATHER_API_KEY.isNotBlank()) {
            "Add WEATHER_API_KEY to local.properties before calling WeatherAPI.com."
        }
    }
}
