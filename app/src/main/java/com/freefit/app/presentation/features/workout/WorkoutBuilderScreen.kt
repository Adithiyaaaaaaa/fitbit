package com.freefit.app.presentation.features.workout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutBuilderScreen(
    navController: NavController,
    viewModel: WorkoutBuilderViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Workout Builder") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* Navigate to Create Screen */ }) {
                Icon(Icons.Default.Add, contentDescription = "Create Workout")
            }
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            items(state.templates) { template ->
                ListItem(
                    headlineContent = { Text(template.name) },
                    supportingContent = { Text(template.description ?: "No description") },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { viewModel.onEvent(WorkoutBuilderEvent.DuplicateWorkout(template.id!!)) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate")
                            }
                            IconButton(onClick = { viewModel.onEvent(WorkoutBuilderEvent.DeleteWorkout(template.id!!)) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                )
                Divider()
            }
        }
    }
}
