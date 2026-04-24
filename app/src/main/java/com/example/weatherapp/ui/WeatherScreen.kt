package com.example.weatherapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.weatherapp.R

@Composable
fun WeatherAppNavigation(viewModel: WeatherViewModel) {
    val navController = rememberNavController()
    val localizedCities = stringArrayResource(R.array.city_list)

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            CityListScreen(viewModel) { index ->
                navController.navigate("details/$index")
            }
        }
        composable(
            "details/{cityIndex}",
            arguments = listOf(navArgument("cityIndex") { type = NavType.IntType })
        ) { backStack ->
            val index = backStack.arguments?.getInt("cityIndex") ?: 0
            val apiName = viewModel.cities[index]
            val displayName = localizedCities.getOrNull(index) ?: apiName
            WeatherDetailScreen(apiName, displayName, viewModel) { navController.popBackStack() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityListScreen(viewModel: WeatherViewModel, onCityClick: (Int) -> Unit) {
    val localizedCities = stringArrayResource(R.array.city_list)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = stringResource(R.string.title_world_weather), fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
            itemsIndexed(viewModel.cities) { index, cityApiName ->
                val data = viewModel.uiState[cityApiName]
                val displayName = localizedCities.getOrNull(index) ?: cityApiName

                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp, 8.dp).clickable { onCityClick(index) },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(Modifier.padding(20.dp).fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text(text = displayName, fontSize = 20.sp)
                        Text(
                            text = if (data != null) "${data.current_weather.temperature}°C" else "--",
                            fontSize = 24.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailScreen(apiName: String, displayName: String, viewModel: WeatherViewModel, onBack: () -> Unit) {
    val data = viewModel.uiState[apiName]
    val gradient = Brush.verticalGradient(listOf(Color(0xFF64B5F6), Color(0xFF1976D2)))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = displayName, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back_button), tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(gradient).padding(padding)) {
            if (data != null) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = stringResource(id = R.string.current_temp, data.current_weather.temperature.toFloat()),
                        color = Color.White,
                        fontSize = 28.sp
                    )
                    Spacer(Modifier.height(32.dp))
                    Text(text = stringResource(R.string.forecast_24h), color = Color.White, fontWeight = FontWeight.Bold)

                    LazyRow(Modifier.padding(top = 16.dp)) {
                        items(24) { i ->
                            Card(
                                modifier = Modifier.padding(end = 12.dp).width(110.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = data.hourly.time[i].substring(11, 16), color = Color.White)
                                    Text(text = "${data.hourly.temperature_2m[i]}°", color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = stringResource(id = R.string.precipitation_label, data.hourly.precipitation_probability[i].toInt()),
                                        color = Color(0xFFBBDEFB)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color.White)
            }
        }
    }
}