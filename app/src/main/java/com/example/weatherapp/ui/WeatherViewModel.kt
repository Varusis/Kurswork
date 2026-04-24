package com.example.weatherapp.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.WeatherRepository
import com.example.weatherapp.data.WeatherResponse
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: WeatherRepository,
    val cities: List<String>
) : ViewModel() {

    var uiState by mutableStateOf<Map<String, WeatherResponse>>(emptyMap())
    var isLoading by mutableStateOf(false)

    fun loadAllWeather() {
        viewModelScope.launch {
            isLoading = true
            val results = mutableMapOf<String, WeatherResponse>()
            cities.forEach { city ->
                try {
                    val coords = repository.getCoordinates(city)
                    if (coords != null) {
                        val weather = repository.getWeather(coords.latitude, coords.longitude)
                        results[city] = weather
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            uiState = results
            isLoading = false
        }
    }
}