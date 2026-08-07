package com.freefit.app.presentation.features.nutrition

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.freefit.app.domain.model.Food

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodSearchScreen(
    navController: NavController,
    viewModel: FoodSearchViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Food Search") },
                actions = {
                    IconButton(onClick = { /* Launch Barcode Scanner */ }) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { viewModel.onEvent(FoodSearchEvent.QueryChanged(it)) },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("Search foods...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
            )

            if (state.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                if (state.query.isBlank() && state.recent.isNotEmpty()) {
                    item {
                        Text("Recent Foods", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                    }
                    items(state.recent) { food ->
                        FoodListItem(food, onFavorite = { 
                            viewModel.onEvent(FoodSearchEvent.ToggleFavorite(food.id, food.isFavorite)) 
                        }) {
                            // Navigate to log food
                        }
                    }
                }

                items(state.results) { food ->
                    FoodListItem(food, onFavorite = { 
                        viewModel.onEvent(FoodSearchEvent.ToggleFavorite(food.id, food.isFavorite)) 
                    }) {
                        // Navigate to log food
                    }
                }
            }
        }
    }
}

@Composable
fun FoodListItem(food: Food, onFavorite: () -> Unit, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable { onClick() },
        headlineContent = { Text(food.name) },
        supportingContent = { 
            Text("${food.calories.toInt()} kcal • P: ${food.protein}g C: ${food.carbs}g F: ${food.fats}g") 
        },
        trailingContent = {
            IconButton(onClick = onFavorite) {
                Icon(
                    if (food.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = if (food.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    )
    Divider()
}
