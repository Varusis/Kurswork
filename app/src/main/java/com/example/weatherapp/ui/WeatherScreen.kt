package com.example.weatherapp.ui

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.weatherapp.R

@Composable
fun WeatherAppNavigation(viewModel: WeatherViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            CityListScreen(viewModel) { index -> navController.navigate("details/$index") }
        }
        composable(
            "details/{cityIndex}",
            arguments = listOf(navArgument("cityIndex") { type = NavType.IntType })
        ) { backStack ->
            val index = backStack.arguments?.getInt("cityIndex") ?: 0
            val apiName = viewModel.cities.getOrNull(index) ?: ""
            WeatherDetailScreen(apiName, viewModel) { navController.popBackStack() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityListScreen(viewModel: WeatherViewModel, onCityClick: (Int) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var isMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.title_world_weather), fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Column {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                viewModel.searchCitySuggestions(it)
                                isMenuExpanded = it.isNotEmpty()
                            },
                            label = { Text(stringResource(R.string.search_city_label)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        DropdownMenu(
                            expanded = isMenuExpanded && viewModel.suggestions.value.isNotEmpty(),
                            onDismissRequest = { isMenuExpanded = false },
                            properties = PopupProperties(focusable = false),
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            viewModel.suggestions.value.forEach { suggestion ->
                                DropdownMenuItem(
                                    text = { Text("${suggestion.name}, ${suggestion.country}") },
                                    onClick = {
                                        viewModel.addCity(suggestion.name)
                                        searchQuery = ""
                                        isMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                Button(
                    onClick = {
                        if (searchQuery.isNotBlank()) {
                            viewModel.addCity(searchQuery)
                            searchQuery = ""
                            isMenuExpanded = false
                        }
                    },
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (viewModel.isSearching) {
                        CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Add, contentDescription = null)
                    }
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(viewModel.cities) { index, city ->
                    val data = viewModel.uiState[city]
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(16.dp, 8.dp).clickable { onCityClick(index) },
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(Modifier.padding(20.dp).fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = city, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    text = if (data != null) "${data.current_weather.temperature}°C"
                                    else stringResource(R.string.loading),
                                    fontSize = 24.sp, fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = { viewModel.removeCity(city) }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailScreen(apiName: String, viewModel: WeatherViewModel, onBack: () -> Unit) {
    val data = viewModel.uiState[apiName]
    val gradient = Brush.verticalGradient(listOf(Color(0xFF64B5F6), Color(0xFF1976D2)))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = apiName, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(gradient).padding(padding)) {
            if (data != null) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        stringResource(R.string.current_temp, data.current_weather.temperature),
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(32.dp))
                    LazyRow {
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
                                    Text(data.hourly.time[i].substring(11, 16), color = Color.White)
                                    Text("${data.hourly.temperature_2m[i]}°", color = Color.White, fontWeight = FontWeight.Bold)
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