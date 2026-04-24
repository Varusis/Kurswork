package com.example.weatherapp.data // замени на свой package
import com.google.gson.annotations.SerializedName

data class CityDto(
    @SerializedName("name") val name: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)