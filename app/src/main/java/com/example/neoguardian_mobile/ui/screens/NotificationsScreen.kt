package com.example.neoguardian_mobile.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.neoguardian_mobile.notification.NotificationSender
import com.example.neoguardian_mobile.ui.components.NotificationCard
import com.example.neoguardian_mobile.viewmodel.CollisionViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Notifications

/**
 * Main notifications screen showing list of collision alerts
 */
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun NotificationsScreen(
//    viewModel: CollisionViewModel = viewModel(),
//    onNavigateToDashboard: () -> Unit
//) {
//    val notifications by viewModel.notifications.collectAsState()
//    val unreadCount by viewModel.unreadCount.collectAsState()
//    var showMenu by remember { mutableStateOf(false) }
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = {
//                    Column {
//                        Text("NEO-Orrery")
//                        Text(
//                            text = "$unreadCount unread notifications",
//                            style = MaterialTheme.typography.bodySmall
//                        )
//                    }
//                },
//                actions = {
//                    // Test notification button
//                    val context = androidx.compose.ui.platform.LocalContext.current
//                    IconButton(
//                        onClick = {
//                            com.example.neoguardian_mobile.notification.NotificationSender.sendDirectNotification(
//                                context,
//                                "Test Background Notification",
//                                "This notification should appear even when app is in background",
//                                "high"
//                            )
//                        }
//                    ) {
//                        Icon(Icons.Default.Notifications, contentDescription = "Test Notification")
//                    }
//
//                    IconButton(onClick = onNavigateToDashboard) {
//                        Icon(Icons.Default.Menu, contentDescription = "Dashboard")
//                    }



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    viewModel: CollisionViewModel = viewModel(),
    onNavigateToDashboard: () -> Unit
) {
    val notifications by viewModel.notifications.collectAsState()
    val unreadCount by viewModel.unreadCount.collectAsState()
    var showMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current  // Add this

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("NEO-Orrery")
                        Text(
                            text = "$unreadCount unread notifications",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                actions = {
                    // Test notification button - ADD THIS
                    IconButton(onClick = {
                        NotificationSender.sendDirectNotification(
                            context = context,
                            title = "High Risk Collision Alert",
                            message = "2014 JU15 approaching OneWeb-0789 - 22% collision probability",
                            severity = "high"
                        )
                    }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Test Notification")
                    }

                    IconButton(onClick = onNavigateToDashboard) {
                        Icon(Icons.Default.Menu, contentDescription = "Dashboard")
                    }

                    // ... rest of your code

                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Mark all as read") },
                                onClick = {
                                    viewModel.markAllAsRead()
                                    showMenu = false
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        if (notifications.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "No collision alerts",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "All systems nominal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // Notifications list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(notifications, key = { it.id }) { notification ->
                    NotificationCard(
                        notification = notification,
                        onMarkAsRead = { viewModel.markAsRead(notification.id) },
                        onDelete = { viewModel.deleteNotification(notification.id) }
                    )
                }
            }
        }
    }
}