package com.zeroxapp.weatherapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeroxapp.weatherapp.data.local.SettingsDataStore
import com.zeroxapp.weatherapp.domain.model.TemperatureUnit
import com.zeroxapp.weatherapp.domain.model.ThemeMode
import com.zeroxapp.weatherapp.domain.repository.WeatherRepository
import com.zeroxapp.weatherapp.utils.LocationProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repository: WeatherRepository,
    private val settingsDataStore: SettingsDataStore,
    private val locationProvider: LocationProvider
) : ViewModel() {
    private val mutableState = MutableStateFlow(WeatherUiState())

    val uiState: StateFlow<WeatherUiState> = combine(
        mutableState,
        settingsDataStore.settings,
        repository.cachedWeather
    ) { state, settings, cachedWeather ->
        state.copy(
            settings = settings,
            weather = state.weather ?: cachedWeather,
            isOffline = state.isOffline || (state.errorMessage != null && cachedWeather != null)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WeatherUiState())

    init {
        viewModelScope.launch {
            val settings = settingsDataStore.settings.first()
            if (settings.onboardingCompleted) {
                loadCity(settings.lastCity, isInitial = true)
            } else {
                mutableState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onSearchChanged(query: String) {
        mutableState.update { it.copy(searchQuery = query) }
    }

    fun search() {
        val city = mutableState.value.searchQuery.ifBlank { uiState.value.settings.lastCity }
        loadCity(city)
    }

    fun refresh() {
        val city = uiState.value.weather?.city ?: uiState.value.settings.lastCity
        loadCity(city, isRefresh = true)
    }

    fun loadCity(city: String, isInitial: Boolean = false, isRefresh: Boolean = false) {
        viewModelScope.launch {
            mutableState.update {
                it.copy(
                    isLoading = isInitial,
                    isRefreshing = isRefresh,
                    errorMessage = null,
                    isOffline = false
                )
            }
            repository.getWeatherByCity(city, uiState.value.settings.temperatureUnit)
                .onSuccess { weather ->
                    mutableState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isOffline = false,
                            weather = weather,
                            searchQuery = weather.city
                        )
                    }
                }
                .onFailure { throwable ->
                    mutableState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isOffline = it.weather != null,
                            errorMessage = throwable.message ?: "Weather data is unavailable right now."
                        )
                    }
                }
        }
    }

    fun loadCurrentLocation() {
        viewModelScope.launch {
            mutableState.update { it.copy(isRefreshing = true, errorMessage = null) }
            val coordinates = locationProvider.currentCoordinates().getOrElse { throwable ->
                mutableState.update {
                    it.copy(
                        isRefreshing = false,
                        errorMessage = throwable.message ?: "Location is unavailable."
                    )
                }
                return@launch
            }
            repository.getWeatherByLocation(
                latitude = coordinates.first,
                longitude = coordinates.second,
                unit = uiState.value.settings.temperatureUnit
            ).onSuccess { weather ->
                mutableState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isOffline = false,
                        weather = weather,
                        searchQuery = weather.city
                    )
                }
            }.onFailure { throwable ->
                mutableState.update {
                    it.copy(
                        isRefreshing = false,
                        isOffline = it.weather != null,
                        errorMessage = throwable.message ?: "Weather data is unavailable right now."
                    )
                }
            }
        }
    }

    fun completeOnboarding(loadLocationWeather: Boolean) {
        viewModelScope.launch {
            settingsDataStore.completeOnboarding()
            if (loadLocationWeather) {
                loadCurrentLocation()
            } else {
                mutableState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Location permission is required to show your current weather."
                    )
                }
            }
        }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch { settingsDataStore.setThemeMode(themeMode) }
    }

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch {
            settingsDataStore.setTemperatureUnit(unit)
            loadCity(uiState.value.weather?.city ?: uiState.value.settings.lastCity)
        }
    }
}
