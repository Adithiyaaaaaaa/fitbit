package com.freefit.app.presentation.features.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.freefit.app.domain.model.Exercise
import com.freefit.app.presentation.navigation.Screen

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseLibraryScreen(
    navController: NavController,
    viewModel: ExerciseLibraryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Exercise Library") })
        }
    ) { padding ->
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + slideInVertically(),
            modifier = Modifier.padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Search Bar
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.onEvent(ExerciseLibraryEvent.SearchQueryChanged(it)) },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    placeholder = { Text("Search exercises...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
                    singleLine = true
                )

            // Difficulty Filters
            LazyRow(modifier = Modifier.padding(horizontal = 16.dp)) {
                val difficulties = listOf("BEGINNER", "INTERMEDIATE", "ADVANCED")
                items(difficulties) { diff ->
                    FilterChip(
                        selected = state.selectedDifficulty == diff,
                        onClick = { 
                            viewModel.onEvent(ExerciseLibraryEvent.DifficultySelected(
                                if (state.selectedDifficulty == diff) null else diff
                            ))
                        },
                        label = { Text(diff) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                // Recently Viewed Section
                if (state.recentlyViewed.isNotEmpty()) {
                    item {
                        Text("Recently Viewed", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                        LazyRow(modifier = Modifier.padding(horizontal = 16.dp)) {
                            items(state.recentlyViewed) { exercise ->
                                ExerciseCompactCard(exercise) {
                                    navController.navigate("${Screen.Workout.route}/${exercise.id}")
                                }
                            }
                        }
                    }
                }

                item {
                    Text("All Exercises", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                }

                items(
                    items = state.exercises,
                    key = { it.id }
                ) { exercise ->
                    ExerciseListItem(
                        modifier = Modifier.animateItemPlacement(),
                        exercise = exercise,
                        onFavoriteClick = { viewModel.onEvent(ExerciseLibraryEvent.ToggleFavorite(exercise.id, exercise.isFavorite)) },
                        onClick = { navController.navigate("${Screen.Workout.route}/${exercise.id}") }
                    )
                }
            }
        }
    }
}

@Composable
fun ExerciseListItem(
    modifier: Modifier = Modifier,
    exercise: Exercise,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit
) {
    ListItem(
        modifier = modifier.clickable(
            onClickLabel = "Open ${exercise.name} details"
        ) { onClick() },
        headlineContent = { Text(exercise.name) },
        supportingContent = { Text("${exercise.bodyPartName} • ${exercise.difficulty}") },
        leadingContent = {
            AsyncImage(
                model = exercise.thumbnailUrl,
                contentDescription = "Thumbnail for ${exercise.name}",
                modifier = Modifier.size(56.dp),
                contentScale = ContentScale.Crop
            )
        },
        trailingContent = {
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    if (exercise.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = if (exercise.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    )
}

@Composable
fun ExerciseCompactCard(exercise: Exercise, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(120.dp)
            .padding(end = 8.dp)
            .clickable { onClick() }
    ) {
        Column {
            AsyncImage(
                model = exercise.thumbnailUrl,
                contentDescription = null,
                modifier = Modifier.height(80.dp).fillMaxWidth(),
                contentScale = ContentScale.Crop
            )
            Text(
                exercise.name,
                modifier = Modifier.padding(8.dp),
                maxLines = 1,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
