package com.freefit.app.presentation.features.workout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.freefit.app.presentation.navigation.Screen
import androidx.compose.foundation.text.KeyboardOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    navController: NavController,
    viewModel: ActiveWorkoutViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.isCompleted) {
        if (state.isCompleted) {
            navController.navigate(Screen.Dashboard.route) {
                popUpTo(Screen.Dashboard.route) { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Active Workout") },
                actions = {
                    Button(onClick = { viewModel.onEvent(ActiveWorkoutEvent.FinishWorkout) }) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Text("Finish")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { /* Open Exercise Picker */ },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Exercise") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            itemsIndexed(state.exercises) { exIndex, exercise ->
                ExerciseLogCard(
                    exercise = exercise,
                    onAddSet = { viewModel.onEvent(ActiveWorkoutEvent.AddSet(exIndex)) },
                    onUpdateSet = { setIndex, reps, weight ->
                        viewModel.onEvent(ActiveWorkoutEvent.UpdateSet(exIndex, setIndex, reps, weight))
                    }
                )
            }
        }
    }
}

@Composable
fun ExerciseLogCard(
    exercise: com.freefit.app.data.remote.dto.WorkoutLogExerciseDto,
    onAddSet: () -> Unit,
    onUpdateSet: (Int, String, String) -> Unit
) {
    Card(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(exercise.exercise_name ?: "Unknown", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            
            exercise.sets.forEachIndexed { index, set ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Set ${index + 1}", modifier = Modifier.width(50.dp))
                    OutlinedTextField(
                        value = set.reps.toString(),
                        onValueChange = { onUpdateSet(index, it, set.weight.toString()) },
                        label = { Text("Reps") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = set.weight.toString(),
                        onValueChange = { onUpdateSet(index, set.reps.toString(), it) },
                        label = { Text("Kg") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            
            TextButton(onClick = onAddSet) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Add Set")
            }
        }
    }
}
