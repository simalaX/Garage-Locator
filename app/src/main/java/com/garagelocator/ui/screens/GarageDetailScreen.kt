package com.garagelocator.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset   // ← fixes tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.garagelocator.Garage                                       // ← single Garage import
import com.garagelocator.ui.components.*
import com.garagelocator.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarageDetailScreen(
    garage: Garage,
    onBook: () -> Unit,
    onChat: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Overview", "Services", "Reviews")

    Scaffold(
        bottomBar = {
            Surface(tonalElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GarageSecondaryButton(
                        text     = "Message",
                        onClick  = onChat,
                        modifier = Modifier.weight(1f),
                        icon     = Icons.Filled.Chat
                    )
                    GaragePrimaryButton(
                        text     = if (garage.isOpen) "Book Now" else "Closed",
                        onClick  = onBook,
                        enabled  = garage.isOpen,
                        modifier = Modifier.weight(1f),
                        icon     = Icons.Filled.BookOnline
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Hero Banner ────────────────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(NavyDark, AccentOrange.copy(alpha = 0.6f)), // NavyLight→NavyDark
                                    start  = Offset.Zero,
                                    end    = Offset(1000f, 600f)
                                )
                            )
                    )
                    // Abstract pattern
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        repeat(6) { i ->
                            drawCircle(
                                color  = Color.White.copy(alpha = 0.04f),
                                radius = (80f + i * 40f),
                                center = Offset(size.width * 0.75f, size.height * 0.3f)
                            )
                        }
                    }

                    Icon(
                        Icons.Filled.DirectionsCar, null,
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.Center),
                        tint = Color.White.copy(alpha = 0.15f)
                    )

                    // Back button
                    IconButton(
                        onClick  = onBack,
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(8.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.3f))
                    ) {
                        Icon(Icons.Filled.ArrowBackIosNew, "Back", tint = Color.White)
                    }

                    // Favourite
                    var fav by remember { mutableStateOf(false) }
                    IconButton(
                        onClick  = { fav = !fav },
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(8.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.3f))
                            .align(Alignment.TopEnd)
                    ) {
                        Icon(
                            if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            "Favourite",
                            tint = if (fav) ErrorRed else Color.White
                        )
                    }

                    // Bottom gradient scrim
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, MaterialTheme.colorScheme.background)
                                )
                            )
                    )
                }
            }

            // ── Header Info ────────────────────────────────────────────────────
            item {
                Column(
                    modifier            = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier              = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                garage.name,
                                style      = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black
                            )
                            if (garage.isVerified) {
                                Icon(Icons.Filled.Verified, "Verified",
                                    tint     = AccentOrange,
                                    modifier = Modifier.size(20.dp))
                            }
                        }
                        StatusBadge(garage.isOpen)
                    }

                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, null, tint = AccentOrange,
                            modifier = Modifier.size(16.dp))
                        Text(
                            garage.address,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    StarRatingRow(rating = garage.rating, reviewCount = garage.reviewCount)

                    // Stats row
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DetailStatCard("Distance", "${garage.distance} km", Icons.Filled.NearMe,
                            AccentOrange, Modifier.weight(1f))
                        DetailStatCard(
                            "Wait Time",
                            if (garage.isOpen) "${garage.estimatedWait} min" else "N/A",
                            Icons.Filled.Schedule, SuccessGreen, Modifier.weight(1f)
                        )
                        DetailStatCard("Price", "KSH ${garage.priceRange.min.formatAmount()}+",
                            Icons.Filled.Payments, GoldAccent, Modifier.weight(1f))
                    }
                }
            }

            // ── Tab Row ────────────────────────────────────────────────────────
            item {
                Spacer(Modifier.height(16.dp))
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor   = MaterialTheme.colorScheme.surface,
                    contentColor     = AccentOrange,
                    indicator        = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]), // ← now resolves
                            color = AccentOrange
                        )
                    }
                ) {
                    tabs.forEachIndexed { i, title ->
                        Tab(
                            selected = selectedTab == i,
                            onClick  = { selectedTab = i },
                            text     = {
                                Text(
                                    title,
                                    style      = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selectedTab == i) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }

            // ── Tab Content ────────────────────────────────────────────────────
            when (selectedTab) {
                0 -> item { OverviewTab(garage) }
                1 -> items(garage.specialties) { specialty -> ServiceItem(specialty) }
                2 -> items(5) { i -> ReviewItem(i) }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ── Overview Tab ───────────────────────────────────────────────────────────────

@Composable
private fun OverviewTab(garage: Garage) {
    Column(
        modifier            = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("About", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            "A trusted and verified garage in ${garage.address}, managed by ${garage.ownerName}. " +
                    "Specializing in ${garage.specialties.joinToString(", ")} with competitive pricing and fast turnaround. " +
                    "Our mechanics are fully certified and committed to quality service.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        Text("Contact", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        ContactRow(Icons.Filled.Phone, garage.phone)
        ContactRow(Icons.Filled.Language, "www.${garage.name.lowercase().replace(" ", "")}.co.ke")
        ContactRow(Icons.Filled.LocationOn, garage.address)

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        Text("Working Hours", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        listOf(
            "Monday – Friday" to "7:00 AM – 7:00 PM",
            "Saturday"        to "8:00 AM – 5:00 PM",
            "Sunday"          to if (garage.isOpen) "9:00 AM – 2:00 PM" else "Closed"
        ).forEach { (day, hours) ->
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(day, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(hours, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun ContactRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier         = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(AccentOrange.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = AccentOrange, modifier = Modifier.size(16.dp))
        }
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ServiceItem(specialty: String) {
    Surface(
        color    = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
    ) {
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier         = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentOrange.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Build, null, tint = AccentOrange, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(specialty, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold)
                    Text("Available on request", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(Icons.Filled.ChevronRight, null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ReviewItem(index: Int) {
    val names    = listOf("John M.", "Alice W.", "Brian K.", "Grace N.", "David O.")
    val comments = listOf(
        "Excellent service! Fixed my engine issue in 2 hours.",
        "Very professional and transparent about pricing.",
        "Quick and reliable. Highly recommend!",
        "Honest mechanics. Will definitely return.",
        "Great experience. Clean workshop and friendly staff."
    )
    Column(
        modifier            = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier         = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(NavyLight),                        // NavyLight exists in your theme
                    contentAlignment = Alignment.Center
                ) {
                    Text(names[index].first().toString(),
                        color = Color.White, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text(names[index], style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold)
                    Text("${index + 1} week ago", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            StarRatingRow(rating = (4f + (index % 2) * 0.5f), reviewCount = 0)
        }
        Text(comments[index], style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
private fun DetailStatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape    = RoundedCornerShape(12.dp),
        color    = color.copy(alpha = 0.1f)
    ) {
        Column(
            modifier            = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
            Text(value, style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}