package com.garagelocator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.garagelocator.Notification
import com.garagelocator.NotificationType
import com.garagelocator.MockData
import com.garagelocator.ui.components.*
import com.garagelocator.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(onBack: () -> Unit) {
    val notifications = remember { mutableStateListOf<Notification>().also { it.addAll(MockData.notifications) } }

    Scaffold(
        topBar = {
            GarageTopBar(
                title   = "Notifications",
                onBack  = onBack,
                actions = {
                    TextButton(onClick = {}) {
                        Text("Mark all read", style = MaterialTheme.typography.labelMedium,
                            color = AccentOrange)
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.NotificationsOff, null, modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
                    Text("No notifications", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier        = Modifier.fillMaxSize().padding(padding),
                contentPadding  = PaddingValues(vertical = 8.dp)
            ) {
                items(notifications, key = { it.id }) { notif ->
                    NotificationItem(notif)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(horizontal = 16.dp))
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun NotificationItem(notif: Notification) {
    val (icon, color) = when (notif.type) {
        NotificationType.BOOKING -> Icons.Filled.BookOnline to AccentOrange
        NotificationType.MESSAGE -> Icons.Filled.Chat to SuccessGreen
        NotificationType.ALERT   -> Icons.Filled.Warning to GoldAccent
        NotificationType.SYSTEM  -> Icons.Filled.Info to NavyLight
    }

    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .background(
                if (!notif.isRead) MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)
                else Color.Transparent
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment     = Alignment.Top
    ) {
        Box(
            modifier         = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                .background(color.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text(notif.title, style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (!notif.isRead) FontWeight.Bold else FontWeight.Normal)
                Text(notif.time, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(notif.body, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (!notif.isRead) {
            Box(modifier = Modifier.size(8.dp).offset(y = 4.dp).clip(androidx.compose.foundation.shape.CircleShape)
                .background(AccentOrange))
        }
    }
}
