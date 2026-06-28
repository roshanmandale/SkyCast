package com.zeroxapp.weatherapp.data.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val location: LocationDto,
    val current: CurrentDto,
    val forecast: ForecastDto
)

data class LocationDto(
    val name: String,
    val country: String,
    @SerializedName("localtime_epoch") val localTimeEpoch: Long
)

data class CurrentDto(
    @SerializedName("temp_c") val tempC: Double,
    @SerializedName("temp_f") val tempF: Double,
    @SerializedName("feelslike_c") val feelsLikeC: Double,
    @SerializedName("feelslike_f") val feelsLikeF: Double,
    @SerializedName("wind_kph") val windKph: Double,
    @SerializedName("wind_mph") val windMph: Double,
    @SerializedName("wind_degree") val windDegree: Int?,
    @SerializedName("wind_dir") val windDirection: String?,
    @SerializedName("pressure_mb") val pressureMb: Double,
    @SerializedName("vis_km") val visibilityKm: Double,
    @SerializedName("precip_mm") val precipitationMm: Double?,
    @SerializedName("dewpoint_c") val dewPointC: Double?,
    @SerializedName("dewpoint_f") val dewPointF: Double?,
    val cloud: Int?,
    val humidity: Int,
    val uv: Double,
    @SerializedName("air_quality") val airQuality: AirQualityDto?,
    val condition: ConditionDto
)

data class ConditionDto(
    val text: String,
    val icon: String,
    val code: Int
)

data class AirQualityDto(
    @SerializedName("us-epa-index") val usEpaIndex: Int?
)

data class ForecastDto(
    val forecastday: List<ForecastDayDto>
)

data class ForecastDayDto(
    val date: String,
    @SerializedName("date_epoch") val dateEpoch: Long,
    val day: DayDto,
    val astro: AstroDto,
    val hour: List<HourDto>
)

data class DayDto(
    @SerializedName("maxtemp_c") val maxTempC: Double,
    @SerializedName("maxtemp_f") val maxTempF: Double,
    @SerializedName("mintemp_c") val minTempC: Double,
    @SerializedName("mintemp_f") val minTempF: Double,
    @SerializedName("daily_chance_of_rain") val chanceOfRain: Int,
    val condition: ConditionDto
)

data class AstroDto(
    val sunrise: String,
    val sunset: String,
    val moonrise: String?,
    val moonset: String?,
    @SerializedName("moon_phase") val moonPhase: String
)

data class HourDto(
    @SerializedName("time_epoch") val timeEpoch: Long,
    @SerializedName("temp_c") val tempC: Double,
    @SerializedName("temp_f") val tempF: Double,
    @SerializedName("chance_of_rain") val chanceOfRain: Int,
    @SerializedName("precip_mm") val precipitationMm: Double?,
    val condition: ConditionDto
)
