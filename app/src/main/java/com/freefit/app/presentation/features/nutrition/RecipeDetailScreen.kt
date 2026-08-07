package com.freefit.app.presentation.features.nutrition

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: String,
    navController: NavController,
    viewModel: RecipeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(recipeId) {
        viewModel.onEvent(RecipeEvent.SelectRecipe(recipeId))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.selectedRecipe?.name ?: "Loading...") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        state.selectedRecipe?.let { recipe ->
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                item {
                    AsyncImage(
                        model = recipe.image_url,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Description", style = MaterialTheme.typography.titleLarge)
                        Text(recipe.description ?: "No description provided.", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(16.dp))
                        
                        Text("Servings", style = MaterialTheme.typography.titleMedium)
                        Row {
                            Slider(
                                value = state.servingMultiplier,
                                onValueChange = { viewModel.onEvent(RecipeEvent.AdjustServings(it)) },
                                valueRange = 0.5f..4f,
                                steps = 6,
                                modifier = Modifier.weight(1f)
                            )
                            Text("x${state.servingMultiplier}")
                        }
                    }
                }

                item {
                    Text("Ingredients", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
                }

                items(recipe.ingredients) { ingredient ->
                    ListItem(
                        headlineContent = { Text(ingredient.food.name) },
                        trailingContent = { 
                            Text(ingredient.quantity_display) // Multiplier logic could be added here
                        }
                    )
                }

                item {
                    Text("Cooking Instructions", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
                    Text(recipe.instructions, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}
