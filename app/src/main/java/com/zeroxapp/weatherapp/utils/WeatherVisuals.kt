package com.zeroxapp.weatherapp.utils

import androidx.compose.ui.graphics.Color
import com.zeroxapp.weatherapp.domain.model.Weather
import java.time.Instant
import java.time.ZoneId

enum class WeatherScene {
    Morning, Afternoon, Evening, Night, Rain, Thunderstorm, Snow, Fog, Clear, Cloudy
}

data class WeatherBackground(
    val scene: WeatherScene,
    val colors: List<Color>
)

fun weatherBackgroundFor(weather: Weather?): WeatherBackground {
    val condition = weather?.condition.orEmpty().lowercase()
    val hour = weather?.let {
        Instant.ofEpochSecond(it.measuredAt).atZone(ZoneId.systemDefault()).hour
    } ?: 12

    val scene = when {
        "thunderstorm" in condition -> WeatherScene.Thunderstorm
        "rain" in condition || "drizzle" in condition -> WeatherScene.Rain
        "snow" in condition -> WeatherScene.Snow
        "mist" in condition || "fog" in condition || "haze" in condition -> WeatherScene.Fog
        "cloud" in condition -> WeatherScene.Cloudy
        "clear" in condition -> WeatherScene.Clear
        hour in 5..10 -> WeatherScene.Morning
        hour in 11..16 -> WeatherScene.Afternoon
        hour in 17..19 -> WeatherScene.Evening
        else -> WeatherScene.Night
    }

    return WeatherBackground(
        scene = scene,
        colors = when (scene) {
            WeatherScene.Morning -> listOf(Color(0xFFFFB86C), Color(0xFFFFE6A7), Color(0xFF7DD3FC))
            WeatherScene.Afternoon -> listOf(Color(0xFF38BDF8), Color(0xFF60A5FA), Color(0xFFE0F2FE))
            WeatherScene.Evening -> listOf(Color(0xFFFF8A4C), Color(0xFFA855F7), Color(0xFF1E1B4B))
            WeatherScene.Night -> listOf(Color(0xFF020617), Color(0xFF172554), Color(0xFF312E81))
            WeatherScene.Rain -> listOf(Color(0xFF5BB9F2), Color(0xFF4FA7C7), Color(0xFF2E8DB7))
            WeatherScene.Thunderstorm -> listOf(Color(0xFF1D4D7A), Color(0xFF2878B8), Color(0xFF164C74))
            WeatherScene.Snow -> listOf(Color(0xFFF8FAFC), Color(0xFFBAE6FD), Color(0xFFE0F2FE))
            WeatherScene.Fog -> listOf(Color(0xFF64748B), Color(0xFFCBD5E1), Color(0xFF94A3B8))
            WeatherScene.Clear -> listOf(Color(0xFF0EA5E9), Color(0xFF22D3EE), Color(0xFFFDE68A))
            WeatherScene.Cloudy -> listOf(Color(0xFF475569), Color(0xFF94A3B8), Color(0xFFE2E8F0))
        }
    )
}
