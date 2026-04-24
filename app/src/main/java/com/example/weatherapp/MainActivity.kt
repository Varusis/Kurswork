package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.weatherapp.ui.WeatherAppNavigation
import com.example.weatherapp.ui.WeatherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = AppContainer()

        setContent {
            MaterialTheme {
                val factory = viewModelFactory {
                    initializer { WeatherViewModel(container.repository, emptyList()) }
                }
                val vm: WeatherViewModel = viewModel(factory = factory)

                LaunchedEffect(Unit) { vm.loadAllWeather() }

                WeatherAppNavigation(vm)
            }
        }
    }
}