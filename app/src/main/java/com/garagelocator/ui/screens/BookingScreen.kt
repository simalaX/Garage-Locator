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
import androidx.compose.ui.draw.clip          // ← fixes Unresolved reference 'clip'
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.garagelocator.BookingSlot
import com.garagelocator.MockData
import com.garagelocator.ui.components.GaragePrimaryButton
import com.garagelocator.ui.components.GarageTextField
import com.garagelocator.ui.components.GarageTopBar
import com.garagelocator.ui.components.StarRatingRow
import com.garagelocator.ui.components.StatusBadge
import com.garagelocator.ui.components.formatAmount
// ↓ Single source — import from theme only, never redeclare
import com.garagelocator.ui.theme.AccentOrange

private val services = listOf(
    "Engine Diagnostics" to 3500,
    "Oil Change"         to 1200,
    "Brake Service"      to 4500,
    "AC Repair"          to 6000,
    "Tyre Change"        to 2000,
    "Wheel Alignment"    to 2500,
    "Electrical Repair"  to 5000,
    "Full Service"       to 12000
)

private val dates = listOf(
    "Mon, 14 Oct", "Tue, 15 Oct", "Wed, 16 Oct",
    "Thu, 17 Oct", "Fri, 18 Oct", "Sat, 19 Oct"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    garage: com.garagelocator.Garage,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var selectedDate    by remember { mutableStateOf(dates[0]) }
    var selectedSlot    by remember { mutableStateOf<String?>(null) }
    var selectedService by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var notes           by remember { mutableStateOf("") }
    var showConfirm     by remember { mutableStateOf(false) }

    if (showConfirm) {
        BookingConfirmDialog(
            garage = garage,
            service = selectedService?.first ?: "",
            date = selectedDate,
            time = selectedSlot ?: "",
            amount = selectedService?.second ?: 0,
            onConfirm = { showConfirm = false; onSuccess() },
            onDismiss = { showConfirm = false }
        )
    }

    Scaffold(
        topBar = { GarageTopBar(title = "Book Appointment", onBack = onBack) },
        bottomBar = {
            Surface(tonalElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Column(
                    modifier            = Modifier
                        .navigationBarsPadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (selectedService != null) {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Total Estimate",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "KSH ${selectedService!!.second.formatAmount()}",
                                style      = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color      = AccentOrange
                            )
                        }
                    }
                    GaragePrimaryButton(
                        text    = "Confirm Booking",
                        onClick = { showConfirm = true },
                        enabled = selectedSlot != null && selectedService != null,
                        icon    = Icons.Filled.CheckCircle
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier            = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Garage summary card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier              = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    garage.name,
                                    style      = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (garage.isVerified) {
                                    Icon(
                                        Icons.Filled.Verified, null,
                                        tint     = AccentOrange,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                garage.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            StarRatingRow(garage.rating, garage.reviewCount)
                        }
                        StatusBadge(garage.isOpen)
                    }
                }
            }

            // Select Service
            item {
                Text(
                    "Select Service",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            items(services) { service ->
                ServiceSelectCard(
                    service  = service,
                    selected = selectedService == service,
                    onClick  = {
                        selectedService = if (selectedService == service) null else service
                    }
                )
            }

            // Select Date
            item {
                Text(
                    "Select Date",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dates) { date ->
                        DateChip(
                            date     = date,
                            selected = selectedDate == date,
                            onClick  = { selectedDate = date }
                        )
                    }
                }
            }

            // Select Time Slot
            item {
                Text(
                    "Select Time Slot",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                TimeSlotGrid(
                    slots      = MockData.bookingSlots,
                    selectedId = selectedSlot,
                    onSelect   = { selectedSlot = it }
                )
            }

            // Notes
            item {
                Text(
                    "Additional Notes (Optional)",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                GarageTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Describe your car issue...",
                    singleLine = false,
                    modifier = Modifier.height(100.dp)
                )
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

// ── Service Select Card ───────────────────────────────────────
@Composable
private fun ServiceSelectCard(
    service: Pair<String, Int>,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape    = RoundedCornerShape(12.dp),
        color    = if (selected) AccentOrange.copy(alpha = 0.12f)    // copy now resolves (Color import)
        else          MaterialTheme.colorScheme.surfaceVariant,
        border   = (if (selected) BorderStroke(1.5.dp, AccentOrange) else null) as BorderStroke?,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier              = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))          // clip now resolves
                        .background(
                            if (selected) AccentOrange.copy(alpha = 0.2f)
                            else          MaterialTheme.colorScheme.surface
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Build, null,
                        tint     = if (selected) AccentOrange
                        else          MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    service.first,
                    style      = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "KSH ${service.second.formatAmount()}",
                    style      = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color      = if (selected) AccentOrange
                    else          MaterialTheme.colorScheme.onSurface
                )
                if (selected) {
                    Icon(
                        Icons.Filled.CheckCircle, null,
                        tint     = AccentOrange,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// ── Date Chip ─────────────────────────────────────────────────
@Composable
private fun DateChip(date: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape    = RoundedCornerShape(12.dp),
        color    = if (selected) AccentOrange else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            date,
            modifier   = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            style      = MaterialTheme.typography.labelMedium,
            color      = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

// ── Time Slot Grid ────────────────────────────────────────────
@Composable
private fun TimeSlotGrid(
    slots: List<BookingSlot>,
    selectedId: String?,
    onSelect: (String) -> Unit
) {
    val rows = slots.chunked(4)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { slot ->
                    val selected = selectedId == slot.time
                    Surface(
                        shape    = RoundedCornerShape(10.dp),
                        color    = when {
                            !slot.isAvailable -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            selected          -> AccentOrange
                            else              -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (slot.isAvailable) Modifier.clickable { onSelect(slot.time) }
                                else Modifier
                            )
                    ) {
                        Text(
                            slot.time,
                            modifier   = Modifier.padding(vertical = 10.dp),
                            style      = MaterialTheme.typography.labelSmall,
                            color      = when {
                                !slot.isAvailable -> MaterialTheme.colorScheme.onSurface.copy(0.3f)
                                selected          -> Color.White
                                else              -> MaterialTheme.colorScheme.onSurface
                            },
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            textAlign  = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// ── Booking Confirm Dialog ────────────────────────────────────
@Composable
private fun BookingConfirmDialog(
    garage: com.garagelocator.Garage,
    service: String,
    date: String,
    time: String,
    amount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Booking", fontWeight = FontWeight.Bold) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ConfirmRow("Garage",         garage.name)
                ConfirmRow("Service",        service)
                ConfirmRow("Date",           date)
                ConfirmRow("Time",           time)
                HorizontalDivider()
                ConfirmRow("Estimated Cost", "KSH ${amount.formatAmount()}", highlight = true)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors  = ButtonDefaults.buttonColors(containerColor = AccentOrange)
            ) {
                Text("Confirm", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ConfirmRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style      = MaterialTheme.typography.bodyMedium,
            fontWeight = if (highlight) FontWeight.Black else FontWeight.Medium,
            color      = if (highlight) AccentOrange else MaterialTheme.colorScheme.onSurface
        )
    }
}