package com.freefit.app.presentation.features.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.freefit.app.data.remote.dto.StatCardDto
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    navController: NavController,
    viewModel: AdminDashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("FreeFit Admin", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.headlineSmall)
                Divider()
                NavigationDrawerItem(
                    label = { Text("Dashboard") },
                    selected = true,
                    onClick = { scope.launch { drawerState.close() } },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Users") },
                    selected = false,
                    onClick = { 
                        navController.navigate(Screen.UserManagement.route)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.People, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Exercises") },
                    selected = false,
                    onClick = { /* Navigate */ },
                    icon = { Icon(Icons.Default.FitnessCenter, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Workout Builder") },
                    selected = false,
                    onClick = { 
                        navController.navigate("workout_builder")
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Build, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Nutrition") },
                    selected = false,
                    onClick = { /* Navigate */ },
                    icon = { Icon(Icons.Default.Restaurant, contentDescription = null) }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Dashboard") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                item {
                    state.stats?.let { stats ->
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .height(250.dp)
                                .padding(8.dp),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            items(stats.cards) { card ->
                                AdminStatCard(card)
                            }
                        }
                    }
                }

                item {
                    Text(
                        "Recent Activity",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                items(state.users) { user ->
                    ListItem(
                        headlineContent = { Text(user.email) },
                        supportingContent = { Text(if (user.is_superuser) "Administrator" else "Premium User") },
                        leadingContent = {
                            Icon(
                                if (user.is_superuser) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                                contentDescription = null
                            )
                        },
                        trailingContent = {
                            Switch(
                                checked = user.is_active,
                                onCheckedChange = {
                                    viewModel.onEvent(AdminDashboardEvent.ToggleUserStatus(user.id, user.is_active))
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AdminStatCard(card: StatCardDto) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(card.label, style = MaterialTheme.typography.labelMedium)
            Text(card.value, style = MaterialTheme.typography.headlineMedium)
            card.trend?.let { trend ->
                Text(
                    text = if (trend > 0) "+$trend%" else "$trend%",
                    color = if (trend > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
