package com.example.weatherapp

import com.example.weatherapp.data.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.weatherapp.BuildConfig

class AppContainer {
    private val baseUrlGeo = "https://api.api-ninjas.com/"
    private val baseUrlWeather = "https://api.open-meteo.com/"

    private val geoRetrofit = Retrofit.Builder()
        .baseUrl(baseUrlGeo)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val weatherRetrofit = Retrofit.Builder()
        .baseUrl(baseUrlWeather)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val repository: WeatherRepository by lazy {
        WeatherRepository(
            geoApi = geoRetrofit.create(ApiNinjasService::class.java),
            weatherApi = weatherRetrofit.create(OpenMeteoService::class.java),
            apiKey = BuildConfig.API_NINJAS_KEY
        )
    }
}