package com.example.weatherapp.data

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface ApiNinjasService {
    @GET("v1/geocoding")
    suspend fun getCoordinates(
        @Query("city") city: String,
        @Header("X-Api-Key") apiKey: String
    ): List<GeocodingResponse>

    @GET("v1/city")
    suspend fun searchCities(
        @Query("name") name: String,
        @Header("X-Api-Key") apiKey: String
    ): List<CitySuggestionResponse>
}

data class GeocodingResponse(val latitude: Double, val longitude: Double)
data class CitySuggestionResponse(val name: String, val country: String)