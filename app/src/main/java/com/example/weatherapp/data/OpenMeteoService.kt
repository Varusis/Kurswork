package com.example.weatherapp.data

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoService {
    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current_weather") current: Boolean = true,
        @Query("hourly") hourly: String = "temperature_2m,precipitation_probability"
    ): WeatherResponse
}

data class WeatherResponse(
    val current_weather: CurrentWeather,
    val hourly: HourlyData
)

data class CurrentWeather(
    val temperature: Double,
    val weathercode: Int
)

data class HourlyData(
    val time: List<String>,
    val temperature_2m: List<Double>,
    val precipitation_probability: List<Int>
)