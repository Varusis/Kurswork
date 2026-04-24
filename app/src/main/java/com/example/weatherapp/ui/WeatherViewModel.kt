package com.example.weatherapp.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.CitySuggestionResponse
import com.example.weatherapp.data.WeatherRepository
import com.example.weatherapp.data.WeatherResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: WeatherRepository,
    initialCities: List<String>
) : ViewModel() {

    val cities = mutableStateListOf<String>().apply { addAll(initialCities) }
    var uiState by mutableStateOf<Map<String, WeatherResponse>>(emptyMap())

    var suggestions = mutableStateOf<List<CitySuggestionResponse>>(emptyList())
    var isSearching by mutableStateOf(false)

    private var searchJob: Job? = null

    fun searchCitySuggestions(query: String) {
        searchJob?.cancel()

        val cleanQuery = query.trim()
        if (cleanQuery.length < 3) {
            suggestions.value = emptyList()
            isSearching = false
            return
        }

        searchJob = viewModelScope.launch {
            try {
                delay(500)
                isSearching = true
                val result = repository.searchCities(cleanQuery)
                suggestions.value = result
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                suggestions.value = emptyList()
            } finally {
                isSearching = false
            }
        }
    }

    fun addCity(name: String) {
        if (cities.any { it.equals(name, ignoreCase = true) }) return
        cities.add(name)
        loadAllWeather()
    }

    fun removeCity(name: String) {
        cities.remove(name)
        val currentMap = uiState.toMutableMap()
        currentMap.remove(name)
        uiState = currentMap
    }

    fun loadAllWeather() {
        viewModelScope.launch {
            val results = mutableMapOf<String, WeatherResponse>()
            cities.forEach { city ->
                try {
                    val coords = repository.getCoordinates(city)
                    if (coords != null) {
                        results[city] = repository.getWeather(coords.latitude, coords.longitude)
                    }
                } catch (e: Exception) { e.printStackTrace() }
            }
            uiState = results
        }
    }
}