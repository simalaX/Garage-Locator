package com.garagelocator.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.garagelocator.MockData
import com.garagelocator.UserSession
import com.garagelocator.ui.components.*
import com.garagelocator.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onGarageClick:       (String) -> Unit,
    onSearchClick:       () -> Unit,
    onMapClick:          () -> Unit,
    onNotificationClick: () -> Unit
) {
    val unreadCount = MockData.notifications.count { !it.isRead }

    // FIX: read live from UserSession instead of hardcoded "Stanley"
    val firstName = UserSession.firstName.ifBlank { "there" }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyColumn(
            modifier            = Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // ── Header ─────────────────────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(NavyDark, NavyLight),
                                start  = Offset.Zero,
                                end    = Offset(1000f, 400f)
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .offset(x = 220.dp, y = (-40).dp)
                            .clip(CircleShape)
                            .background(AccentOrange.copy(alpha = 0.08f))
                    )
                    Column(
                        modifier = Modifier
                            .systemBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Good morning,",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateGray
                                )
                                // FIX: shows registered first name dynamically
                                Text(
                                    "$firstName 👋",
                                    style      = MaterialTheme.typography.headlineLarge,
                                    color      = Color.White,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            BadgedBox(badge = {
                                if (unreadCount > 0) Badge { Text("$unreadCount") }
                            }) {
                                IconButton(
                                    onClick  = onNotificationClick,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.1f))
                                ) {
                                    Icon(Icons.Filled.Notifications, "Notifications", tint = Color.White)
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.LocationOn, null, tint = AccentOrange, modifier = Modifier.size(16.dp))
                            Text("Westlands, Nairobi", style = MaterialTheme.typography.bodySmall, color = SlateGray)
                            Icon(Icons.Filled.KeyboardArrowDown, null, tint = SlateGray, modifier = Modifier.size(16.dp))
                        }

                        Spacer(Modifier.height(20.dp))

                        Surface(
                            shape    = RoundedCornerShape(14.dp),
                            color    = Color.White.copy(alpha = 0.1f),
                            modifier = Modifier.fillMaxWidth().clickable(onClick = onSearchClick)
                        ) {
                            Row(
                                modifier              = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.Search, null, tint = SlateGray, modifier = Modifier.size(20.dp))
                                Text("Search garages, services...", color = SlateGray, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickStatCard("${MockData.garages.count { it.isOpen }}",    "Open Now", Icons.Filled.CheckCircle, SuccessGreen, Modifier.weight(1f))
                            QuickStatCard("${MockData.garages.size}",                   "Nearby",   Icons.Filled.LocationOn,  AccentOrange, Modifier.weight(1f))
                            QuickStatCard("${MockData.garages.count { it.isVerified }}", "Verified", Icons.Filled.Verified,   GoldAccent,   Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }

            // ── Quick Actions ──────────────────────────────────────────────────
            item {
                Spacer(Modifier.height(20.dp))
                SectionHeader("Quick Actions")
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton("Map View",   Icons.Filled.Map,       AccentOrange, Modifier.weight(1f), onClick = onMapClick)
                    QuickActionButton("Emergency",  Icons.Filled.Warning,   ErrorRed,     Modifier.weight(1f), onClick = {})
                    QuickActionButton("Bookings",   Icons.Filled.BookOnline,SuccessGreen, Modifier.weight(1f), onClick = {})
                    QuickActionButton("History",    Icons.Filled.History,   GoldAccent,   Modifier.weight(1f), onClick = {})
                }
            }

            // ── Nearby Garages ─────────────────────────────────────────────────
            item {
                Spacer(Modifier.height(24.dp))
                SectionHeader("Nearby Open Garages", actionText = "See all", onAction = {})
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    contentPadding        = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(MockData.garages.filter { it.isOpen }) { garage ->
                        GarageCardHorizontal(garage = garage, onClick = { onGarageClick(garage.id) })
                    }
                }
            }

            // ── Top Rated ──────────────────────────────────────────────────────
            item {
                Spacer(Modifier.height(24.dp))
                SectionHeader("Top Rated", actionText = "See all", onAction = {})
                Spacer(Modifier.height(12.dp))
            }

            items(MockData.garages.sortedByDescending { it.rating }) { garage ->
                GarageCard(
                    garage   = garage,
                    onClick  = { onGarageClick(garage.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(10.dp))
            }

            item { Spacer(Modifier.height(90.dp)) }
        }
    }
}

@Composable
private fun QuickStatCard(
    value:    String,
    label:    String,
    icon:     androidx.compose.ui.graphics.vector.ImageVector,
    color:    Color,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = color.copy(alpha = 0.12f)) {
        Column(
            modifier            = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun QuickActionButton(
    label:    String,
    icon:     androidx.compose.ui.graphics.vector.ImageVector,
    color:    Color,
    modifier: Modifier = Modifier,
    onClick:  () -> Unit
) {
    Column(
        modifier            = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier         = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(color.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
        }
        Text(
            label,
            style     = MaterialTheme.typography.labelSmall,
            color     = MaterialTheme.colorScheme.onBackground,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}