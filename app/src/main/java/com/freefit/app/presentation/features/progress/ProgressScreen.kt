package com.freefit.app.presentation.features.progress

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.freefit.app.data.remote.dto.AchievementDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    navController: NavController,
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("My Progress") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Summary Card (BMI / Current Weight)
            item {
                AnalyticsSummaryCard(state)
            }

            // Quick Log Weight
            item {
                WeightLogCard(state, viewModel)
            }

            // Achievements
            item {
                Text("Achievements", style = MaterialTheme.typography.titleLarge)
            }

            state.analytics?.earned_achievements?.let { list ->
                items(list) { achievement ->
                    AchievementListItem(achievement)
                }
            }
        }
    }
}

@Composable
fun AnalyticsSummaryCard(state: ProgressState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Health Overview", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("${state.analytics?.bmi ?: "--"}", style = MaterialTheme.typography.headlineMedium)
                    Text("Current BMI", style = MaterialTheme.typography.bodySmall)
                }
                Column {
                    val weight = state.analytics?.weight_history?.lastOrNull()?.weight ?: "--"
                    Text("$weight kg", style = MaterialTheme.typography.headlineMedium)
                    Text("Last Weight", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun WeightLogCard(state: ProgressState, viewModel: ProgressViewModel) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Log Weight", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.weightInput,
                    onValueChange = { viewModel.onEvent(ProgressEvent.WeightInputChanged(it)) },
                    label = { Text("Weight (kg)") },
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { viewModel.onEvent(ProgressEvent.LogWeight) },
                    modifier = Modifier.align(Alignment.CenterVertically)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }
        }
    }
}

@Composable
fun AchievementListItem(achievement: AchievementDto) {
    ListItem(
        headlineContent = { Text(achievement.name) },
        supportingContent = { Text(achievement.description) },
        leadingContent = { Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
    )
}
