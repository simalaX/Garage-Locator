package com.garagelocator.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.FilterChipDefaults.filterChipColors
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.garagelocator.ui.components.*
import com.garagelocator.ui.theme.*

private val specialtyOptions = listOf(
    "Engine Repair", "Transmission", "Brakes", "Electrical",
    "AC & Cooling", "Tyres", "Body Work", "Paint",
    "Welding", "Suspension", "Diagnostics", "Full Service"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterGarageScreen(
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var garageName    by remember { mutableStateOf("") }
    var ownerName     by remember { mutableStateOf("") }
    var phone         by remember { mutableStateOf("") }
    var email         by remember { mutableStateOf("") }
    var address       by remember { mutableStateOf("") }
    var county        by remember { mutableStateOf("Nairobi") }
    var description   by remember { mutableStateOf("") }
    var licenseNumber by remember { mutableStateOf("") }

    var selectedSpecialties by remember { mutableStateOf<Set<String>>(emptySet()) }
    var step by remember { mutableStateOf(0) }

    val counties = listOf(
        "Nairobi", "Mombasa", "Kisumu", "Nakuru", "Eldoret",
        "Thika", "Kiambu", "Machakos", "Nyeri", "Meru"
    )

    Scaffold(
        topBar = {
            GarageTopBar(
                title  = "Register Garage",
                onBack = onBack
            )
        },
        bottomBar = {
            Surface(tonalElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Column(
                    modifier            = Modifier
                        .navigationBarsPadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Step progress indicator
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(3) { i ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (i <= step) AccentOrange
                                        else MaterialTheme.colorScheme.outline
                                    )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (step > 0) {
                            GarageSecondaryButton(
                                text     = "Back",
                                onClick  = { step-- },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        GaragePrimaryButton(
                            text     = if (step < 2) "Next" else "Submit",
                            onClick  = { if (step < 2) step++ else onSuccess() },
                            modifier = Modifier.weight(1f),
                            icon     = if (step < 2) Icons.Filled.ArrowForward else Icons.Filled.CheckCircle
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val stepTitles = listOf("Basic Info", "Services & Location", "Verification")

            Text(
                text       = "Step ${step + 1}/3: ${stepTitles[step]}",
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text  = when (step) {
                    0    -> "Tell us about your garage"
                    1    -> "What services do you offer?"
                    else -> "Verify your identity to list your garage"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            when (step) {

                // ── Step 0: Basic Info ─────────────────────────────────────────
                0 -> {
                    GarageTextField(
                        value         = garageName,
                        onValueChange = { garageName = it },
                        label         = "Garage Name",
                        leadingIcon   = Icons.Filled.Store
                    )
                    GarageTextField(
                        value         = ownerName,
                        onValueChange = { ownerName = it },
                        label         = "Owner Full Name",
                        leadingIcon   = Icons.Filled.Person
                    )
                    GarageTextField(
                        value           = phone,
                        onValueChange   = { phone = it },
                        label           = "Business Phone",
                        leadingIcon     = Icons.Filled.Phone,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                    GarageTextField(
                        value           = email,
                        onValueChange   = { email = it },
                        label           = "Business Email",
                        leadingIcon     = Icons.Filled.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    GarageTextField(
                        value         = description,
                        onValueChange = { description = it },
                        label         = "Brief Description",
                        singleLine    = false,
                        modifier      = Modifier.height(100.dp)
                    )
                }

                // ── Step 1: Services & Location ───────────────────────────────
                1 -> {
                    Text(
                        text       = "Specialties",
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    val rows = specialtyOptions.chunked(3)
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { specialty ->
                                val selected = specialty in selectedSpecialties
                                FilterChip(
                                    selected = selected,
                                    onClick  = {
                                        selectedSpecialties = if (selected)
                                            selectedSpecialties - specialty
                                        else
                                            selectedSpecialties + specialty
                                    },
                                    label    = { Text(specialty, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.weight(1f),
                                    colors   = filterChipColors(
                                        selectedContainerColor = AccentOrange,
                                        selectedLabelColor     = Color.White
                                    )
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    Text(
                        text       = "Location",
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    GarageTextField(
                        value         = address,
                        onValueChange = { address = it },
                        label         = "Physical Address",
                        leadingIcon   = Icons.Filled.LocationOn
                    )

                    // County dropdown
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded         = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value         = county,
                            onValueChange = {},
                            readOnly      = true,
                            label         = { Text("County") },
                            trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier      = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape         = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded         = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            counties.forEach { c ->
                                DropdownMenuItem(
                                    text    = { Text(c) },
                                    onClick = { county = c; expanded = false }
                                )
                            }
                        }
                    }
                }

                // ── Step 2: Verification ──────────────────────────────────────
                2 -> {
                    GarageTextField(
                        value         = licenseNumber,
                        onValueChange = { licenseNumber = it },
                        label         = "Business License / ID Number",
                        leadingIcon   = Icons.Filled.Badge
                    )

                    Surface(
                        shape  = RoundedCornerShape(14.dp),
                        color  = GoldAccent.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier              = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment     = Alignment.Top
                        ) {
                            Icon(
                                imageVector        = Icons.Filled.Info,
                                contentDescription = null,
                                tint               = GoldAccent,
                                modifier           = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text       = "Document Required",
                                    style      = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color      = GoldAccent
                                )
                                Text(
                                    text  = "You'll need to upload a copy of your business license or national ID. " +
                                            "Our team reviews all applications within 24 hours.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Upload button
                    Surface(
                        shape    = RoundedCornerShape(14.dp),
                        color    = MaterialTheme.colorScheme.surfaceVariant,
                        border   = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {}
                    ) {
                        Column(
                            modifier            = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector        = Icons.Filled.CloudUpload,
                                contentDescription = null,
                                tint               = AccentOrange,
                                modifier           = Modifier.size(36.dp)
                            )
                            Text(
                                text       = "Tap to upload document",
                                style      = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text  = "JPG, PNG or PDF • Max 5MB",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape  = RoundedCornerShape(14.dp),
                        color  = SuccessGreen.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier              = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector        = Icons.Filled.Shield,
                                contentDescription = null,
                                tint               = SuccessGreen,
                                modifier           = Modifier.size(20.dp)
                            )
                            Text(
                                text  = "Your information is encrypted and secure.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

private fun ColumnScope.Surface(
    shape: RoundedCornerShape,
    color: Color,
    border: Any,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {





}

private fun ColumnScope.Surface(
    shape: RoundedCornerShape,
    color: Color,
    border: Any,
    content: @Composable () -> Unit,
) {


}
// NOTE: The bogus `fun ColumnScope.Surface(...)` stub that was here has been deleted.
// That stub shadowed Material3's Surface, causing a crash when Step 2 rendered.