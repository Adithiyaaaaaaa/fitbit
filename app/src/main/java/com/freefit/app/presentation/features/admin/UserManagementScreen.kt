package com.freefit.app.presentation.features.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagementScreen(
    navController: NavController,
    viewModel: UserManagementViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("User Management") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.onEvent(UserManagementEvent.SearchQueryChanged(it)) },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("Search by email or name") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filter Active:")
                Checkbox(
                    checked = state.filterActive == true,
                    onCheckedChange = { viewModel.onEvent(UserManagementEvent.FilterActiveChanged(if (it) true else null)) }
                )
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.users) { user ->
                    ListItem(
                        headlineContent = { Text(user.email) },
                        supportingContent = { Text("${user.first_name ?: ""} ${user.last_name ?: ""}") },
                        trailingContent = {
                            Row {
                                IconButton(onClick = { /* Navigate to Edit/Goals */ }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Goals")
                                }
                                IconButton(onClick = { viewModel.onEvent(UserManagementEvent.DeleteUser(user.id)) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete User")
                                }
                                Switch(
                                    checked = user.is_active,
                                    onCheckedChange = { viewModel.onEvent(UserManagementEvent.ToggleUserStatus(user.id, user.is_active)) }
                                )
                            }
                        }
                    )
                    Divider()
                }
            }
        }
    }
}
