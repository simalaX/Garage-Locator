package com.garagelocator.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.garagelocator.ui.components.GarageTopBar
import com.garagelocator.ui.theme.*

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    var locationAccess    by remember { mutableStateOf(true) }
    var notifications     by remember { mutableStateOf(true) }
    var biometricLogin    by remember { mutableStateOf(false) }
    var dataSharing       by remember { mutableStateOf(false) }
    var analyticsEnabled  by remember { mutableStateOf(true) }
    var locationPrecision by remember { mutableStateOf(true) }

    Scaffold(
        topBar = { GarageTopBar(title = "Settings", onBack = onBack) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsGroup(title = "Privacy & Security") {
                SettingsToggleRow("Location Access", "Allow GPS for garage discovery",
                    Icons.Filled.LocationOn, locationAccess, AccentOrange) { locationAccess = it }
                SettingsToggleRow("High Precision GPS", "More accurate results (uses more battery)",
                    Icons.Filled.GpsFixed, locationPrecision, SuccessGreen) { locationPrecision = it }
                SettingsToggleRow("Biometric Login", "Use fingerprint or face ID",
                    Icons.Filled.Fingerprint, biometricLogin, NavyLight) { biometricLogin = it }
                SettingsToggleRow("Data Sharing", "Share anonymised usage data",
                    Icons.Filled.Share, dataSharing, GoldAccent) { dataSharing = it }
            }

            SettingsGroup(title = "Notifications") {
                SettingsToggleRow("Push Notifications", "Booking updates, messages",
                    Icons.Filled.Notifications, notifications, AccentOrange) { notifications = it }
                SettingsToggleRow("Analytics", "Help improve the app",
                    Icons.Filled.Analytics, analyticsEnabled, SuccessGreen) { analyticsEnabled = it }
            }

            SettingsGroup(title = "App") {
                SettingsNavRow("Clear Cache", Icons.Filled.CleaningServices, SlateGray) {}
                SettingsNavRow("Delete Account", Icons.Filled.DeleteForever, ErrorRed) {}
                SettingsNavRow("App Version", Icons.Filled.Info, NavyLight, subtitle = "v1.0.0 (Beta)") {}
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp))
        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Column(content = content)
        }
    }
}

@Composable
private fun SettingsToggleRow(
    label: String, subtitle: String,
    icon: ImageVector,
    checked: Boolean, tint: Color,
    onChanged: (Boolean) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChanged,
            colors = SwitchDefaults.colors(checkedThumbColor = AccentOrange,
                checkedTrackColor = AccentOrange.copy(alpha = 0.4f)))
    }
}

@Composable
private fun SettingsNavRow(
    label: String,
    icon: ImageVector,
    tint: Color,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium,
                color = if (tint == ErrorRed) ErrorRed else MaterialTheme.colorScheme.onSurface)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Filled.ChevronRight, null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}
