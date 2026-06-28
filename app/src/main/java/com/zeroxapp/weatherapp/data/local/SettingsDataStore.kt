package com.zeroxapp.weatherapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.zeroxapp.weatherapp.domain.model.AppSettings
import com.zeroxapp.weatherapp.domain.model.TemperatureUnit
import com.zeroxapp.weatherapp.domain.model.ThemeMode
import com.zeroxapp.weatherapp.domain.model.Weather
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore(name = "skycast_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    private object Keys {
        val lastCity = stringPreferencesKey("last_city")
        val theme = stringPreferencesKey("theme")
        val unit = stringPreferencesKey("unit")
        val recentSearches = stringPreferencesKey("recent_searches")
        val cachedWeather = stringPreferencesKey("cached_weather")
        val onboardingCompleted = booleanPreferencesKey("onboarding_completed")
    }

    val settings: Flow<AppSettings> = context.settingsStore.data.map { preferences ->
        AppSettings(
            themeMode = preferences[Keys.theme]?.let(ThemeMode::valueOf) ?: ThemeMode.System,
            temperatureUnit = preferences[Keys.unit]?.let(TemperatureUnit::valueOf) ?: TemperatureUnit.Celsius,
            lastCity = preferences[Keys.lastCity] ?: "London",
            recentSearches = preferences[Keys.recentSearches]
                ?.split("|")
                ?.filter(String::isNotBlank)
                .orEmpty(),
            onboardingCompleted = preferences[Keys.onboardingCompleted] ?: false
        )
    }

    val cachedWeather: Flow<Weather?> = context.settingsStore.data.map { preferences ->
        preferences[Keys.cachedWeather]?.let {
            runCatching { gson.fromJson(it, Weather::class.java).takeIf(::isUsableWeatherCache) }.getOrNull()
        }
    }

    suspend fun saveWeather(weather: Weather) {
        context.settingsStore.edit { it[Keys.cachedWeather] = gson.toJson(weather) }
    }

    suspend fun saveLastCity(city: String) {
        context.settingsStore.edit { preferences ->
            val current = preferences[Keys.recentSearches]?.split("|").orEmpty()
            val updated = (listOf(city) + current)
                .map(String::trim)
                .filter(String::isNotBlank)
                .distinctBy(String::lowercase)
                .take(6)
            preferences[Keys.lastCity] = city
            preferences[Keys.recentSearches] = updated.joinToString("|")
        }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.settingsStore.edit { it[Keys.theme] = themeMode.name }
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.settingsStore.edit { it[Keys.unit] = unit.name }
    }

    suspend fun completeOnboarding() {
        context.settingsStore.edit { it[Keys.onboardingCompleted] = true }
    }

    private fun isUsableWeatherCache(weather: Weather): Boolean = runCatching {
        weather.hashCode()
        weather.city.isNotBlank() &&
            weather.country.isNotBlank() &&
            weather.condition.isNotBlank() &&
            weather.description.isNotBlank() &&
            weather.iconUrl.isNotBlank()
    }.getOrDefault(false)
}
