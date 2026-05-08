package com.garagelocator.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.garagelocator.Garage
import com.garagelocator.MockData
import com.garagelocator.ui.components.*
import com.garagelocator.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onGarageClick: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedGarage   by remember { mutableStateOf<Garage?>(null) }
    var filterOpen       by remember { mutableStateOf(false) }
    var showVerifiedOnly by remember { mutableStateOf(false) }
    var maxDistance      by remember { mutableStateOf(5f) }

    val filtered = MockData.garages.filter { g ->
        (!filterOpen || g.isOpen) &&
                (!showVerifiedOnly || g.isVerified) &&
                g.distance <= maxDistance
    }

    Scaffold(
        topBar = {
            GarageTopBar(
                title   = "Map View",
                onBack  = onBack,
                actions = {
                    IconButton(onClick = { filterOpen = !filterOpen }) {
                        Icon(Icons.Filled.FilterList, "Filter")
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Filter Bar ─────────────────────────────────────────────────────
            AnimatedVisibility(
                visible = filterOpen,
                enter   = expandVertically(),
                exit    = shrinkVertically()
            ) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
                    Column(
                        modifier            = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text       = "Filters",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier              = Modifier.fillMaxWidth()
                        ) {
                            Text("Open Now Only", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked         = filterOpen,
                                onCheckedChange = { filterOpen = it },
                                colors          = SwitchDefaults.colors(
                                    checkedThumbColor = AccentOrange,
                                    checkedTrackColor = AccentOrange.copy(alpha = 0.4f)
                                )
                            )
                        }
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier              = Modifier.fillMaxWidth()
                        ) {
                            Text("Verified Only", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked         = showVerifiedOnly,
                                onCheckedChange = { showVerifiedOnly = it },
                                colors          = SwitchDefaults.colors(
                                    checkedThumbColor = AccentOrange,
                                    checkedTrackColor = AccentOrange.copy(alpha = 0.4f)
                                )
                            )
                        }
                        Text(
                            "Max Distance: ${maxDistance.toInt()} km",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Slider(
                            value         = maxDistance,
                            onValueChange = { maxDistance = it },
                            valueRange    = 1f..20f,
                            colors        = SliderDefaults.colors(
                                thumbColor       = AccentOrange,
                                activeTrackColor = AccentOrange
                            )
                        )
                    }
                }
            }

            // ── Mock Map Placeholder ───────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF1A2740))
            ) {
                // Grid lines
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val gridColor = Color(0xFF1E3050)
                    val step = 60f
                    var x = 0f
                    while (x < size.width) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), 1f)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1f)
                        y += step
                    }
                }

                // Road lines
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(Color(0xFF243860),
                        Offset(0f, size.height * 0.4f), Offset(size.width, size.height * 0.4f), 14f)
                    drawLine(Color(0xFF243860),
                        Offset(size.width * 0.35f, 0f), Offset(size.width * 0.35f, size.height), 10f)
                    drawLine(Color(0xFF243860),
                        Offset(0f, size.height * 0.7f), Offset(size.width, size.height * 0.7f), 8f)
                }

                // Garage pins
                filtered.forEachIndexed { index, garage ->
                    val xBias = ((0.15f + index * 0.18f).coerceAtMost(0.85f)) * 2f - 1f
                    val yBias = if (index % 2 == 0) 0.35f * 2f - 1f else 0.6f * 2f - 1f
                    GarageMapPin(
                        garage   = garage,
                        selected = selectedGarage?.id == garage.id,
                        modifier = Modifier
                            .align(BiasAlignment(xBias, yBias))
                            .clickable {
                                selectedGarage =
                                    if (selectedGarage?.id == garage.id) null else garage
                            }
                    )
                }

                // User location dot
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(AccentOrange)
                        .border(3.dp, Color.White, CircleShape)
                )

                // Map attribution
                Text(
                    "Map • Nairobi, Kenya",
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.5f)
                )

                // Zoom controls
                Column(
                    modifier            = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MapControlButton(icon = Icons.Filled.Add, onClick = {})
                    MapControlButton(icon = Icons.Filled.Remove, onClick = {})
                    MapControlButton(icon = Icons.Filled.MyLocation, onClick = {})
                }
            }

            // ── Selected Garage Mini Card ──────────────────────────────────────
            AnimatedVisibility(
                visible = selectedGarage != null,
                enter   = slideInVertically { it } + fadeIn(),
                exit    = slideOutVertically { it } + fadeOut()
            ) {
                selectedGarage?.let { g ->
                    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 8.dp) {
                        Row(
                            modifier              = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier            = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment     = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text       = g.name,
                                        style      = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (g.isVerified) Icon(
                                        imageVector        = Icons.Filled.Verified,
                                        contentDescription = null,
                                        tint               = AccentOrange,
                                        modifier           = Modifier.size(14.dp)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // FIX: removed stale `label=` param (deleted from MetaChip),
                                    //      replaced TODO() text/tint with real values.
                                    MetaChip(
                                        icon = Icons.Filled.Star,
                                        text = "${g.rating}",
                                        tint = GoldAccent
                                    )
                                    MetaChip(
                                        icon = Icons.Filled.LocationOn,
                                        text = "${g.distance} km",
                                        tint = SlateGray
                                    )
                                    StatusBadge(isOpen = g.isOpen)
                                }
                            }
                            Button(
                                onClick = { onGarageClick(g.id) },
                                shape   = RoundedCornerShape(10.dp),
                                colors  = ButtonDefaults.buttonColors(containerColor = AccentOrange)
                            ) {
                                Text("View", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // ── Garage List ────────────────────────────────────────────────────
            if (selectedGarage == null) {
                LazyColumn(
                    modifier            = Modifier.fillMaxWidth(),
                    contentPadding      = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            "${filtered.size} garages found",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(filtered) { garage ->
                        GarageCard(garage = garage, onClick = { onGarageClick(garage.id) })
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

// ── Map Pin ────────────────────────────────────────────────────────────────────

@Composable
private fun GarageMapPin(garage: Garage, selected: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier            = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Surface(
            shape           = RoundedCornerShape(8.dp),
            color           = when {
                selected      -> AccentOrange
                garage.isOpen -> NavyLight
                else          -> Color(0xFF3D3D3D)
            },
            shadowElevation = if (selected) 8.dp else 2.dp
        ) {
            Row(
                modifier              = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector        = Icons.Filled.LocalParking,
                    contentDescription = null,
                    tint               = if (selected) Color.White else SlateGray,
                    modifier           = Modifier.size(12.dp)
                )
                Text(
                    text  = garage.name.take(10),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) Color.White else SlateGray
                )
            }
        }
        // Pin triangle indicator
        Box(
            modifier = Modifier
                .size(width = 10.dp, height = 6.dp)
                .clip(GenericShape { size, _ ->
                    moveTo(size.width / 2f, size.height)
                    lineTo(0f, 0f)
                    lineTo(size.width, 0f)
                    close()
                })
                .background(
                    when {
                        selected      -> AccentOrange
                        garage.isOpen -> NavyLight
                        else          -> Color(0xFF3D3D3D)
                    }
                )
        )
    }
}

// ── Map Control Button ─────────────────────────────────────────────────────────

@Composable
private fun MapControlButton(icon: ImageVector, onClick: () -> Unit) {
    Surface(
        onClick         = onClick,
        shape           = RoundedCornerShape(8.dp),
        color           = NavyLight.copy(alpha = 0.9f),
        shadowElevation = 4.dp,
        modifier        = Modifier.size(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector        = icon,
                contentDescription = null,
                tint               = Color.White,
                modifier           = Modifier.size(18.dp)
            )
        }
    }
}