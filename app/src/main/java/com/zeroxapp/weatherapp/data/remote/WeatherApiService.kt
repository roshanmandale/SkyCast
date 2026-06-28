package com.zeroxapp.weatherapp.data.remote

import com.zeroxapp.weatherapp.data.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("forecast.json")
    suspend fun forecast(
        @Query("key") apiKey: String,
        @Query("q") query: String,
        @Query("days") days: Int = 7,
        @Query("aqi") airQuality: String = "yes",
        @Query("alerts") alerts: String = "no"
    ): WeatherResponse
}
