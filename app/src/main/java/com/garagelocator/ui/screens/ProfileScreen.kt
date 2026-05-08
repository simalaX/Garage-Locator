package com.garagelocator.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.garagelocator.UserSession
import com.garagelocator.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout:         () -> Unit,
    onNotifications:  () -> Unit,
    onSettings:       () -> Unit,
    onBookings:       () -> Unit,
    onRegisterGarage: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var darkMode         by remember { mutableStateOf(true) }

    // FIX: read live from UserSession — updates whenever the user registers/logs in
    val displayName = UserSession.fullName.ifBlank { "Guest" }
    val displayEmail = UserSession.email.ifBlank { "" }
    val initials = UserSession.initials.ifBlank { "?" }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title   = { Text("Sign Out", fontWeight = FontWeight.Bold) },
            text    = { Text("Are you sure you want to sign out?") },
            confirmButton = {
                Button(
                    onClick = { showLogoutDialog = false; onLogout() },
                    colors  = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) { Text("Sign Out") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar         = { GarageTopBarNoBack(title = "Profile") },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Header ────────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(NavyDark, NavyLight),
                            start = Offset.Zero,
                            end   = Offset(1000f, 400f)
                        )
                    )
            ) {
                Column(
                    modifier            = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box {
                        Box(
                            modifier         = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(AccentOrange, AccentOrange.copy(alpha = 0.7f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            // FIX: shows real initials from registered name
                            Text(
                                text       = initials,
                                color      = Color.White,
                                style      = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Box(
                            modifier         = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .align(Alignment.BottomEnd)
                                .clickable {},
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Edit, null, tint = AccentOrange, modifier = Modifier.size(14.dp))
                        }
                    }

                    // FIX: shows real full name from UserSession
                    Text(
                        text       = displayName,
                        style      = MaterialTheme.typography.headlineSmall,
                        color      = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    // FIX: shows real email from UserSession
                    if (displayEmail.isNotEmpty()) {
                        Text(
                            text  = displayEmail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateGray
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(20.dp), color = SuccessGreen.copy(alpha = 0.2f)) {
                            Row(
                                modifier              = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Verified, null, tint = SuccessGreen, modifier = Modifier.size(12.dp))
                                Text("Verified Driver", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                            }
                        }
                        Surface(shape = RoundedCornerShape(20.dp), color = GoldAccent.copy(alpha = 0.2f)) {
                            Text(
                                "★ 4.9",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style    = MaterialTheme.typography.labelSmall,
                                color    = GoldAccent
                            )
                        }
                    }
                }
            }

            // ── Stats ─────────────────────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatCard(value = "12", label = "Bookings",  modifier = Modifier.weight(1f))
                ProfileStatCard(value = "8",  label = "Completed", modifier = Modifier.weight(1f))
                ProfileStatCard(value = "3",  label = "Upcoming",  modifier = Modifier.weight(1f))
            }

            // ── Menu sections ─────────────────────────────────────────────────
            ProfileSection(title = "Account") {
                ProfileMenuItem(icon = Icons.Filled.Person,        label = "Personal Info",   tint = AccentOrange)
                ProfileMenuItem(icon = Icons.Filled.DirectionsCar, label = "My Vehicles",     tint = NavyLight)
                ProfileMenuItem(icon = Icons.Filled.BookOnline,    label = "Booking History", tint = SuccessGreen, onClick = onBookings)
                ProfileMenuItem(icon = Icons.Filled.Payment,       label = "Payment Methods", tint = GoldAccent)
            }

            ProfileSection(title = "For Mechanics") {
                ProfileMenuItem(
                    icon     = Icons.Filled.Store,
                    label    = "Register Your Garage",
                    tint     = AccentOrange,
                    subtitle = "List your garage on the platform",
                    onClick  = onRegisterGarage
                )
                ProfileMenuItem(icon = Icons.Filled.Dashboard, label = "Mechanic Dashboard", tint = SuccessGreen)
            }

            ProfileSection(title = "Preferences") {
                ProfileMenuItemWithToggle(
                    icon            = Icons.Filled.DarkMode,
                    label           = "Dark Mode",
                    checked         = darkMode,
                    tint            = NavyLight,
                    onCheckedChange = { darkMode = it }
                )
                ProfileMenuItem(icon = Icons.Filled.Notifications, label = "Notifications", tint = GoldAccent,   onClick = onNotifications)
                ProfileMenuItem(icon = Icons.Filled.Language,      label = "Language",      tint = SuccessGreen, subtitle = "English")
                ProfileMenuItem(icon = Icons.Filled.Settings,      label = "Settings",      tint = SlateGray,    onClick = onSettings)
            }

            ProfileSection(title = "Support") {
                ProfileMenuItem(icon = Icons.Filled.Help,       label = "Help & FAQ",     tint = AccentOrange)
                ProfileMenuItem(icon = Icons.Filled.PrivacyTip, label = "Privacy Policy", tint = NavyLight)
                ProfileMenuItem(icon = Icons.Filled.Star,       label = "Rate the App",   tint = GoldAccent)
                ProfileMenuItem(
                    icon    = Icons.Filled.ExitToApp,
                    label   = "Sign Out",
                    tint    = ErrorRed,
                    onClick = { showLogoutDialog = true }
                )
            }

            Spacer(Modifier.height(90.dp))
        }
    }
}

@Composable
private fun ProfileStatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(
            modifier            = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = AccentOrange)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text       = title.uppercase(),
            style      = MaterialTheme.typography.labelSmall,
            color      = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            modifier   = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
        )
        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Column(content = content)
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon:     ImageVector,
    label:    String,
    tint:     Color   = AccentOrange,
    subtitle: String? = null,
    onClick:  () -> Unit = {}
) {
    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier         = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ProfileMenuItemWithToggle(
    icon:            ImageVector,
    label:           String,
    checked:         Boolean,
    tint:            Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier              = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier         = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Switch(
            checked         = checked,
            onCheckedChange = onCheckedChange,
            colors          = SwitchDefaults.colors(
                checkedThumbColor = AccentOrange,
                checkedTrackColor = AccentOrange.copy(alpha = 0.4f)
            )
        )
    }
}

@Composable
private fun GarageTopBarNoBack(title: String) {
    com.garagelocator.ui.components.GarageTopBar(title = title)
}