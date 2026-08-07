package com.freefit.app.presentation.features.notifications

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    navController: NavController,
    viewModel: NotificationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Notifications") }) }
    ) { padding ->
        if (state.notifications.isEmpty() && !state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No notifications yet.")
            }
        }

        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
            items(state.notifications) { notification ->
                ListItem(
                    headlineContent = { Text(notification.title) },
                    supportingContent = { Text(notification.message) },
                    leadingContent = { 
                        Icon(
                            Icons.Default.Notifications, 
                            contentDescription = null,
                            tint = if (notification.is_read) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
                        ) 
                    },
                    modifier = Modifier.padding(8.dp),
                    trailingContent = {
                        if (!notification.is_read) {
                            TextButton(onClick = { viewModel.onEvent(NotificationEvent.MarkAsRead(notification.id)) }) {
                                Text("Mark Read")
                            }
                        }
                    }
                )
                Divider()
            }
        }
    }
}
