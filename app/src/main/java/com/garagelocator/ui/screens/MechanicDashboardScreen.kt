package com.garagelocator.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.garagelocator.MockData
import com.garagelocator.ui.components.*
import com.garagelocator.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MechanicDashboardScreen(onBack: () -> Unit) {
    var isOnline by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            GarageTopBar(
                title   = "Dashboard",
                onBack  = onBack,
                actions = {
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text  = if (isOnline) "Online" else "Offline",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isOnline) SuccessGreen else SlateGray
                        )
                        Switch(
                            checked         = isOnline,
                            onCheckedChange = { isOnline = it },
                            modifier        = Modifier.scale(0.8f),
                            colors          = SwitchDefaults.colors(
                                checkedThumbColor = SuccessGreen,
                                checkedTrackColor = SuccessGreen.copy(alpha = 0.4f)
                            )
                        )
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier            = Modifier.fillMaxSize().padding(padding),
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Status banner
            item {
                Surface(
                    shape    = RoundedCornerShape(16.dp),
                    color    = if (isOnline) SuccessGreen.copy(alpha = 0.1f)
                    else          SlateGray.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier              = Modifier.padding(16.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isOnline) SuccessGreen else SlateGray)
                        )
                        Column {
                            Text(
                                text       = if (isOnline) "You're Online" else "You're Offline",
                                style      = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color      = if (isOnline) SuccessGreen else SlateGray
                            )
                            Text(
                                text  = if (isOnline) "Customers can find and book you now"
                                else "Toggle online to start receiving requests",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Stats
            item {
                Text(
                    "Today's Summary",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashStatCard("3",       "Jobs",     Icons.Filled.Build,     AccentOrange, Modifier.weight(1f))
                    DashStatCard("KSH 14k", "Earnings", Icons.Filled.Payments,  GoldAccent,   Modifier.weight(1f))
                    DashStatCard("4.9★",   "Rating",   Icons.Filled.Star,      SuccessGreen, Modifier.weight(1f))
                }
            }

            // Pending requests
            item { SectionHeader("Pending Requests") }

            items(MockData.bookings.take(2)) { booking ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier            = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    booking.service,
                                    style      = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${booking.date} • ${booking.time}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "KSH ${booking.amount.formatAmount()}",
                                style      = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color      = AccentOrange
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // FIX: removed private RowScope.OutlinedButton stub that shadowed
                            //      Material3's OutlinedButton and caused TODO() crashes.
                            //      Using Material3 OutlinedButton directly with correct params.
                            OutlinedButton(
                                onClick  = {},
                                modifier = Modifier.weight(1f).height(38.dp),
                                shape    = RoundedCornerShape(10.dp),
                                colors   = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                                border   = BorderStroke(1.dp, ErrorRed)
                            ) {
                                Text("Decline", style = MaterialTheme.typography.labelSmall)
                            }
                            Button(
                                onClick  = {},
                                modifier = Modifier.weight(1f).height(38.dp),
                                shape    = RoundedCornerShape(10.dp),
                                colors   = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Text("Accept", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

// FIX: deleted all stubs:
//   - private fun RowScope.OutlinedButton(...)  → shadowed Material3 OutlinedButton
//   - @Composable fun BorderStroke(x0, x1)      → shadowed androidx.compose.foundation.BorderStroke,
//                                                  called TODO() causing the crash in LoginScreen
//   - private fun ERROR.measure(...)             → dead stub
//   - annotation class ERROR                     → dead artifact

@Composable
private fun DashStatCard(
    value:    String,
    label:    String,
    icon:     ImageVector,
    color:    Color,
    modifier: Modifier
) {
    Surface(
        modifier = modifier,
        shape    = RoundedCornerShape(12.dp),
        color    = color.copy(alpha = 0.1f)
    ) {
        Column(
            modifier            = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Text(
                value,
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color      = color
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun Modifier.scale(factor: Float) = this.then(
    Modifier.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val w = (placeable.width  * factor).toInt()
        val h = (placeable.height * factor).toInt()
        layout(w, h) {
            placeable.place(
                -(placeable.width  - w) / 2,
                -(placeable.height - h) / 2
            )
        }
    }
)