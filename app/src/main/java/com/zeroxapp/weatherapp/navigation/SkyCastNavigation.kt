package com.zeroxapp.weatherapp.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zeroxapp.weatherapp.domain.model.ThemeMode
import com.zeroxapp.weatherapp.ui.screens.home.HomeScreen
import com.zeroxapp.weatherapp.ui.screens.onboarding.OnboardingScreen
import com.zeroxapp.weatherapp.ui.screens.settings.SettingsScreen
import com.zeroxapp.weatherapp.ui.theme.SkyCastTheme
import com.zeroxapp.weatherapp.ui.viewmodel.WeatherViewModel

private object Routes {
    const val Onboarding = "onboarding"
    const val Home = "home"
    const val Settings = "settings"
}

@Composable
fun SkyCastApp() {
    val viewModel: WeatherViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (state.settings.themeMode) {
        ThemeMode.System -> systemDark
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val navController = rememberNavController()
    val startDestination = if (state.settings.onboardingCompleted) Routes.Home else Routes.Onboarding

    SkyCastTheme(darkTheme = darkTheme) {
        LaunchedEffect(state.settings.onboardingCompleted) {
            if (state.settings.onboardingCompleted) {
                navController.navigate(Routes.Home) {
                    popUpTo(Routes.Onboarding) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }

        NavHost(navController = navController, startDestination = startDestination) {
            composable(Routes.Onboarding) {
                OnboardingScreen(
                    onFinished = { loadCurrentLocation ->
                        viewModel.completeOnboarding(loadCurrentLocation)
                    }
                )
            }
            composable(Routes.Home) {
                HomeScreen(
                    state = state,
                    onSearchChange = viewModel::onSearchChanged,
                    onSearch = viewModel::search,
                    onCityClick = { viewModel.loadCity(it) },
                    onRefresh = viewModel::refresh,
                    onLocationWeather = viewModel::loadCurrentLocation,
                    onSettingsClick = { navController.navigate(Routes.Settings) }
                )
            }
            composable(Routes.Settings) {
                SettingsScreen(
                    settings = state.settings,
                    onBack = { navController.popBackStack() },
                    onThemeChange = viewModel::setThemeMode,
                    onUnitChange = viewModel::setTemperatureUnit
                )
            }
        }
    }
}
