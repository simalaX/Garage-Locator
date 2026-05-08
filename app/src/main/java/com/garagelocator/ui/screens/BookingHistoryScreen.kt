package com.garagelocator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.garagelocator.Booking
import com.garagelocator.BookingStatus
import com.garagelocator.MockData
import com.garagelocator.ui.components.GarageTopBar
import com.garagelocator.ui.components.formatAmount
// ↓ Single source — import from theme only, never redeclare
import com.garagelocator.ui.theme.AccentOrange
import com.garagelocator.ui.theme.ErrorRed
import com.garagelocator.ui.theme.SlateGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingHistoryScreen(
    onBack: () -> Unit,
    onGarageClick: (String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf<BookingStatus?>(null) }

    val filtered = if (selectedStatus == null) MockData.bookings
    else MockData.bookings.filter { it.status == selectedStatus }

    Scaffold(
        topBar         = { GarageTopBar(title = "My Bookings", onBack = onBack) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier            = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Status filter chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedStatus == null,
                            onClick  = { selectedStatus = null },
                            label    = { Text("All") },
                            colors   = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentOrange,
                                selectedLabelColor     = Color.White
                            )
                        )
                    }
                    items(BookingStatus.values()) { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick  = {
                                selectedStatus = if (selectedStatus == status) null else status
                            },
                            label  = { Text(status.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = status.color,
                                selectedLabelColor     = Color.White
                            )
                        )
                    }
                }
            }

            // Empty state
            if (filtered.isEmpty()) {
                item {
                    Box(
                        modifier         = Modifier.fillParentMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Filled.BookmarkBorder, null,
                                modifier = Modifier.size(64.dp),
                                tint     = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                            )
                            Text(
                                "No bookings found",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filtered) { booking ->
                    BookingCard(
                        booking = booking,
                        onClick = { onGarageClick(booking.garageId) }
                    )
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun BookingCard(booking: Booking, onClick: () -> Unit) {
    Card(
        onClick   = onClick,
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier            = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    booking.garageName,
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                BookingStatusBadge(booking.status)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Build, null, tint = AccentOrange, modifier = Modifier.size(14.dp))
                Text(
                    booking.service,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.CalendarToday, null, tint = SlateGray, modifier = Modifier.size(14.dp))
                    Text(
                        booking.date,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Schedule, null, tint = SlateGray, modifier = Modifier.size(14.dp))
                    Text(
                        booking.time,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    "KSH ${booking.amount.formatAmount()}",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color      = AccentOrange
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (booking.status == BookingStatus.COMPLETED) {
                        OutlinedButton(
                            onClick         = {},
                            modifier        = Modifier.height(32.dp),
                            shape           = RoundedCornerShape(8.dp),
                            contentPadding  = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text("Review", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (booking.status == BookingStatus.PENDING ||
                        booking.status == BookingStatus.CONFIRMED) {
                        OutlinedButton(
                            onClick        = {},
                            modifier       = Modifier.height(32.dp),
                            shape          = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text(
                                "Cancel",
                                style = MaterialTheme.typography.labelSmall,
                                color = ErrorRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingStatusBadge(status: BookingStatus) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = status.color.copy(alpha = 0.15f)
    ) {
        Text(
            status.label,
            modifier   = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            style      = MaterialTheme.typography.labelSmall,
            color      = status.color,
            fontWeight = FontWeight.SemiBold
        )
    }
}