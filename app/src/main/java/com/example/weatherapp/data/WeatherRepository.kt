package com.example.weatherapp.data

import com.example.weatherapp.BuildConfig

class WeatherRepository(
    private val geoApi: ApiNinjasService,
    private val weatherApi: OpenMeteoService,
    private val apiKey: String = BuildConfig.API_NINJAS_KEY
) {
    suspend fun getCoordinates(city: String): GeocodingResponse? {
        return try {
            val response = geoApi.getCoordinates(city, apiKey)
            response.firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getWeather(lat: Double, lon: Double): WeatherResponse {
        return weatherApi.getWeather(lat, lon)
    }
}