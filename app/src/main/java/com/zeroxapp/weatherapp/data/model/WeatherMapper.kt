package com.zeroxapp.weatherapp.data.model

import com.zeroxapp.weatherapp.domain.model.DailyForecast
import com.zeroxapp.weatherapp.domain.model.HourlyForecast
import com.zeroxapp.weatherapp.domain.model.TemperatureUnit
import com.zeroxapp.weatherapp.domain.model.Weather
import kotlin.math.roundToInt

fun WeatherResponse.toDomain(unit: TemperatureUnit): Weather {
    val today = forecast.forecastday.firstOrNull()
    return Weather(
        city = location.name,
        country = location.country,
        temperature = current.temperature(unit).roundToInt(),
        feelsLike = current.feelsLike(unit).roundToInt(),
        humidity = current.humidity,
        windSpeed = current.wind(unit),
        windDirection = current.windDirection.orEmpty(),
        windDegree = current.windDegree ?: 0,
        pressure = current.pressureMb.roundToInt(),
        visibilityKm = current.visibilityKm,
        cloudCover = current.cloud ?: 0,
        dewPoint = current.dewPoint(unit).roundToInt(),
        precipitationMm = current.precipitationMm ?: 0.0,
        airQualityIndex = current.airQuality?.usEpaIndex,
        uvIndex = current.uv,
        chanceOfRain = today?.day?.chanceOfRain ?: 0,
        sunrise = today?.astro?.sunrise.orEmpty(),
        sunset = today?.astro?.sunset.orEmpty(),
        moonrise = today?.astro?.moonrise.orEmpty(),
        moonset = today?.astro?.moonset.orEmpty(),
        moonPhase = today?.astro?.moonPhase.orEmpty(),
        condition = current.condition.text,
        description = current.condition.text,
        iconUrl = current.condition.icon.toHttpsUrl(),
        measuredAt = location.localTimeEpoch,
        hourly = today?.hour.orEmpty()
            .filter { it.timeEpoch >= location.localTimeEpoch }
            .take(12)
            .map {
                HourlyForecast(
                    epochSeconds = it.timeEpoch,
                    temperature = it.temperature(unit).roundToInt(),
                    chanceOfRain = it.chanceOfRain,
                    precipitationMm = it.precipitationMm ?: 0.0,
                    iconUrl = it.condition.icon.toHttpsUrl()
                )
            },
        daily = forecast.forecastday.map {
            DailyForecast(
                date = it.date,
                high = it.day.max(unit).roundToInt(),
                low = it.day.min(unit).roundToInt(),
                chanceOfRain = it.day.chanceOfRain,
                condition = it.day.condition.text,
                iconUrl = it.day.condition.icon.toHttpsUrl()
            )
        }
    )
}

private fun CurrentDto.temperature(unit: TemperatureUnit) = if (unit == TemperatureUnit.Celsius) tempC else tempF

private fun CurrentDto.feelsLike(unit: TemperatureUnit) = if (unit == TemperatureUnit.Celsius) feelsLikeC else feelsLikeF

private fun CurrentDto.wind(unit: TemperatureUnit) = if (unit == TemperatureUnit.Celsius) windKph else windMph

private fun CurrentDto.dewPoint(unit: TemperatureUnit) = if (unit == TemperatureUnit.Celsius) {
    dewPointC ?: tempC
} else {
    dewPointF ?: tempF
}

private fun HourDto.temperature(unit: TemperatureUnit) = if (unit == TemperatureUnit.Celsius) tempC else tempF

private fun DayDto.max(unit: TemperatureUnit) = if (unit == TemperatureUnit.Celsius) maxTempC else maxTempF

private fun DayDto.min(unit: TemperatureUnit) = if (unit == TemperatureUnit.Celsius) minTempC else minTempF

private fun String.toHttpsUrl() = when {
    startsWith("https:") -> this
    startsWith("//") -> "https:$this"
    else -> this
}
