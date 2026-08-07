package com.freefit.app.presentation.features.nutrition

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.freefit.app.presentation.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealLoggerScreen(
    navController: NavController,
    viewModel: MealLoggerViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Log Meal") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.onEvent(MealLoggerEvent.SaveMeal) }) {
                Icon(Icons.Default.Save, contentDescription = "Save")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Daily Summary Header
            state.dailySummary?.let { summary ->
                DailyNutritionCard(summary)
            }

            // Meal Type Selector
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val types = listOf("Breakfast", "Lunch", "Dinner", "Snack")
                types.forEach { type ->
                    FilterChip(
                        selected = state.selectedMealType == type,
                        onClick = { viewModel.onEvent(MealLoggerEvent.MealTypeSelected(type)) },
                        label = { Text(type) }
                    )
                }
            }

            // Entries List
            LazyColumn(modifier = Modifier.weight(1f)) {
                item {
                    Text("Current Log", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                }
                
                if (state.currentEntries.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            Text("No items added yet. Search to add.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                items(state.currentEntries) { entry ->
                    ListItem(
                        headlineContent = { Text("Food Item") },
                        supportingContent = { Text("${entry.calories} kcal") }
                    )
                }
            }

            Button(
                onClick = { navController.navigate(Screen.Nutrition.route) },
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Search & Add Food")
            }
        }
    }
}

@Composable
fun DailyNutritionCard(summary: com.freefit.app.data.remote.dto.DailyNutritionSummaryDto) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Daily Progress", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MacroStat("Cals", summary.total_calories.toInt().toString())
                MacroStat("Protein", "${summary.total_protein.toInt()}g")
                MacroStat("Carbs", "${summary.total_carbs.toInt()}g")
                MacroStat("Fat", "${summary.total_fats.toInt()}g")
            }
        }
    }
}

@Composable
fun MacroStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
