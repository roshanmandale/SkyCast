package com.zeroxapp.weatherapp.ui.viewmodel

import com.zeroxapp.weatherapp.domain.model.AppSettings
import com.zeroxapp.weatherapp.domain.model.Weather

data class WeatherUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val weather: Weather? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val settings: AppSettings = AppSettings()
)
