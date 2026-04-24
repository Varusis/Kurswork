package com.example.weatherapp.ui
import com.example.weatherapp.data.CityWeather

sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(val data: List<CityWeather>) : WeatherUiState
    data class Error(val msg: String) : WeatherUiState
}