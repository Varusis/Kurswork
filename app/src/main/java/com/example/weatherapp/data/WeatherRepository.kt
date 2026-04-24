package com.example.weatherapp.data

import com.example.weatherapp.BuildConfig
import retrofit2.HttpException
import kotlinx.coroutines.CancellationException

class WeatherRepository(
    private val geoApi: ApiNinjasService,
    private val weatherApi: OpenMeteoService,
    private val apiKey: String = BuildConfig.API_NINJAS_KEY
) {
    suspend fun getCoordinates(city: String): GeocodingResponse? {
        return try {
            geoApi.getCoordinates(city, apiKey).firstOrNull()
        } catch (e: Exception) { null }
    }

    suspend fun getWeather(lat: Double, lon: Double): WeatherResponse {
        return weatherApi.getWeather(lat, lon)
    }

    suspend fun searchCities(query: String): List<CitySuggestionResponse> {
        return try {
            val response = geoApi.searchCities(query, apiKey)
            println("DEBUG_API: Успех, найдено ${response.size}")
            response
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            println("DEBUG_API: Ошибка сервера ${e.code()}")
            emptyList()
        } catch (e: Exception) {
            println("DEBUG_API: Ошибка сети: ${e.message}")
            emptyList()
        }
    }
}