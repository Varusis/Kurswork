package com.example.weatherapp.data
import com.google.gson.annotations.SerializedName

data class WeatherDto(
    @SerializedName("hourly") val hourly: HourlyDto
)

data class HourlyDto(
    @SerializedName("temperature_2m") val temperatures: List<Double>
)