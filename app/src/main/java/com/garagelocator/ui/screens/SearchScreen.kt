package com.garagelocator.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.garagelocator.MockData
import com.garagelocator.ui.components.*
import com.garagelocator.ui.theme.*

private val serviceFilters = listOf(
    "All", "Engine", "Brakes", "Electrical", "AC", "Tyres", "Body Work",
    "Transmission", "Suspension", "Diagnostics"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onGarageClick: (String) -> Unit,
    onBack: () -> Unit
) {
    var query          by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var sortBy         by remember { mutableStateOf("Distance") }
    var showOpenOnly   by remember { mutableStateOf(false) }

    val sortOptions = listOf("Distance", "Rating", "Price")

    val results = remember(query, selectedFilter, sortBy, showOpenOnly) {
        MockData.garages
            .filter { g ->
                val matchesQuery = query.isBlank() ||
                        g.name.contains(query, ignoreCase = true) ||
                        g.address.contains(query, ignoreCase = true) ||
                        g.specialties.any { it.contains(query, ignoreCase = true) }
                val matchesFilter = selectedFilter == "All" ||
                        g.specialties.any { it.contains(selectedFilter, ignoreCase = true) }
                val matchesOpen = !showOpenOnly || g.isOpen
                matchesQuery && matchesFilter && matchesOpen
            }
            .let { list ->
                when (sortBy) {
                    "Rating" -> list.sortedByDescending { it.rating }
                    "Price"  -> list.sortedBy { it.priceRange.min }
                    else     -> list.sortedBy { it.distance }
                }
            }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                GarageTopBar(title = "Search", onBack = onBack)

                OutlinedTextField(
                    value         = query,
                    onValueChange = { query = it },
                    placeholder   = { Text("Garages, services, areas...") },
                    leadingIcon   = { Icon(Icons.Filled.Search, null) },
                    trailingIcon  = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, null)
                            }
                        }
                    },
                    singleLine      = true,
                    modifier        = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape           = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    colors          = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = AccentOrange,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                LazyRow(
                    contentPadding        = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(serviceFilters) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick  = { selectedFilter = filter },
                            label    = { Text(filter, style = MaterialTheme.typography.labelMedium) },
                            colors   = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentOrange,
                                selectedLabelColor     = Color.White
                            )
                        )
                    }
                }

                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text("Sort:", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    sortOptions.forEach { option ->
                        SortChip(label = option, selected = sortBy == option,
                            onClick = { sortBy = option })
                    }
                    Spacer(Modifier.weight(1f))
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Open", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Switch(
                            checked         = showOpenOnly,
                            onCheckedChange = { showOpenOnly = it },
                            colors          = SwitchDefaults.colors(
                                checkedThumbColor = AccentOrange,
                                checkedTrackColor = AccentOrange.copy(alpha = 0.4f)
                            )
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (results.isEmpty()) {
            EmptySearchResult(
                query    = query,
                modifier = Modifier.fillMaxSize().padding(padding)
            )
        } else {
            LazyColumn(
                modifier            = Modifier.fillMaxSize().padding(padding),
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        "${results.size} result${if (results.size != 1) "s" else ""} found",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(results, key = { it.id }) { garage ->
                    AnimatedVisibility(visible = true, enter = fadeIn() + expandVertically()) {
                        GarageCard(garage = garage, onClick = { onGarageClick(garage.id) })
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun SortChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape    = RoundedCornerShape(20.dp),
        color    = if (selected) AccentOrange.copy(alpha = 0.15f) else Color.Transparent,
        border   = (if (selected) BorderStroke(1.dp, AccentOrange) else null) as BorderStroke?,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            label,
            modifier   = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style      = MaterialTheme.typography.labelSmall,
            color      = if (selected) AccentOrange else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun EmptySearchResult(query: String, modifier: Modifier = Modifier) {
    Column(
        modifier            = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.SearchOff, contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint     = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
        Spacer(Modifier.height(16.dp))
        Text(
            text  = if (query.isNotEmpty()) "No results for \"$query\"" else "No garages match your filters",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text  = "Try adjusting your filters or search terms",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}