package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entity.PigeonStatus
import com.example.data.preferences.LoftProfile
import com.example.ui.LoftSummary
import com.example.ui.PigeonSortOrder
import com.example.ui.PigeonWithStats
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.GlassCard
import com.example.ui.components.NatureTopAppBar
import com.example.ui.components.PigeonAvatar
import com.example.ui.components.PigeonStatusPill
import com.example.ui.components.RingNumberBadge
import com.example.ui.components.formatDistance
import com.example.ui.components.formatVelocity
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun LoftScreen(
    loftProfile: LoftProfile,
    summary: LoftSummary,
    pigeons: List<PigeonWithStats>,
    searchQuery: String,
    statusFilter: PigeonStatus?,
    sortOrder: PigeonSortOrder,
    onSearchChange: (String) -> Unit,
    onStatusFilterChange: (PigeonStatus?) -> Unit,
    onSortOrderChange: (PigeonSortOrder) -> Unit,
    onPigeonClick: (Long) -> Unit,
    onAddPigeonClick: () -> Unit,
    onReleaseBirdsClick: () -> Unit,
    onImportBloodlineJson: (String) -> Unit,
    onNotifyError: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var showRfidScanDialog by remember { mutableStateOf(false) }

    val importBloodlineLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (text != null) {
                onImportBloodlineJson(text)
            } else {
                onNotifyError("Could not read bloodline JSON file")
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "My Pigeons",
            subtitle = "${summary.totalBirds} birds • ${loftProfile.loftName}",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { showRfidScanDialog = true }) {
                    Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan RFID / Ring", tint = ForestGreenPrimary)
                }
                Button(
                    onClick = onAddPigeonClick,
                    modifier = Modifier.testTag("my_pigeons_add_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Telemetry Summary Strip
                item {
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("LOFT TELEMETRY", style = MaterialTheme.typography.labelSmall, color = ForestGreenPrimary)
                                Text(
                                    text = "${summary.racingCount} Active • ${summary.breedingCount} Breeders • ${summary.youngBirdCount} YB",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DarkForestHeading
                                )
                                Text(
                                    text = "Total Flown: ${formatDistance(summary.totalDistanceKm, loftProfile.distanceUnit)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (summary.totalBirds > 0) {
                                OutlinedButton(onClick = onReleaseBirdsClick, modifier = Modifier.testTag("hero_release_button")) {
                                    Icon(Icons.Rounded.FlightTakeoff, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (summary.inFlightCount > 0) "${summary.inFlightCount} Live" else "Release")
                                }
                            }
                        }
                    }
                }

                // Search + Sort + Import
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("Search ring #, name, strain...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            modifier = Modifier.weight(1f).testTag("loft_search_input")
                        )

                        Box {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, GlassBorderColor)
                            ) {
                                IconButton(
                                    onClick = { sortMenuExpanded = true },
                                    modifier = Modifier.size(52.dp).testTag("sort_pigeons_button")
                                ) {
                                    Icon(Icons.Rounded.Sort, contentDescription = "Sort pigeons")
                                }
                            }
                            DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                                PigeonSortOrder.entries.forEach { order ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (order == sortOrder) "✓ ${order.label}" else order.label,
                                                fontWeight = if (order == sortOrder) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            onSortOrderChange(order)
                                            sortMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Status Filter Chips
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { onStatusFilterChange(null) },
                            label = { Text("All (${summary.totalBirds})") }
                        )
                        PigeonStatus.entries.forEach { status ->
                            FilterChip(
                                selected = statusFilter == status,
                                onClick = { onStatusFilterChange(if (statusFilter == status) null else status) },
                                label = { Text(status.label) }
                            )
                        }
                    }
                }

                // Roster or Empty State
                if (pigeons.isEmpty()) {
                    item {
                        EmptyLoftState(
                            icon = Icons.Rounded.Pets,
                            title = if (summary.totalBirds == 0) "No Pigeons in Loft Yet" else "No Matching Birds",
                            subtitle = if (summary.totalBirds == 0) {
                                "Register your first pigeon or import a bloodline JSON backup to get started."
                            } else {
                                "Try clearing your search query or changing the status filter."
                            },
                            action = {
                                if (summary.totalBirds == 0) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = onAddPigeonClick,
                                            modifier = Modifier.testTag("empty_add_pigeon_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null)
                                            Spacer(Modifier.width(8.dp))
                                            Text("Register First Pigeon")
                                        }
                                        OutlinedButton(
                                            onClick = { importBloodlineLauncher.launch(arrayOf("application/json", "*/*")) },
                                            modifier = Modifier.testTag("import_bloodline_button")
                                        ) {
                                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Import Bloodline JSON")
                                        }
                                    }
                                } else {
                                    OutlinedButton(onClick = {
                                        onSearchChange("")
                                        onStatusFilterChange(null)
                                    }) {
                                        Text("Reset Filters")
                                    }
                                }
                            }
                        )
                    }
                } else {
                    items(pigeons, key = { it.pigeon.id }) { item ->
                        PigeonRosterCard(
                            item = item,
                            onClick = { onPigeonClick(item.pigeon.id) }
                        )
                    }
                }
            }
        }
    }

    if (showRfidScanDialog) {
        var scannedRing by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showRfidScanDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("RFID / Ring Lookup", style = MaterialTheme.typography.titleLarge, color = DarkForestHeading)
                    Text(
                        text = "Scan or type a pigeon ring or RFID band code to filter or open its profile immediately.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = scannedRing,
                        onValueChange = { scannedRing = it.uppercase() },
                        label = { Text("Ring # or RFID Tag") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showRfidScanDialog = false }) { Text("Cancel") }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = {
                            onSearchChange(scannedRing.trim())
                            showRfidScanDialog = false
                        }) { Text("Find Pigeon") }
                    }
                }
            }
        }
    }
}

@Composable
private fun PigeonRosterCard(
    item: PigeonWithStats,
    onClick: () -> Unit
) {
    val bird = item.pigeon
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("pigeon_card_${bird.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (item.inFlightCount > 0) 1.5.dp else 1.dp,
            color = if (item.inFlightCount > 0) ForestGreenPrimary else GlassBorderColor
        ),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PigeonAvatar(photoPath = bird.photoPath, ringNumber = bird.ringNumber, sex = bird.sex, size = 58.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RingNumberBadge(ringNumber = bird.ringNumber)
                    if (item.inFlightCount > 0) {
                        Surface(shape = RoundedCornerShape(999.dp), color = ForestGreenPrimary.copy(alpha = 0.14f)) {
                            Text(
                                text = "IN FLIGHT",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestGreenPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text(
                    text = bird.name.ifBlank { "${bird.color} ${bird.sex.label}" },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(
                        "${bird.sex.symbol} ${bird.sex.label}",
                        bird.color.takeIf { it.isNotBlank() },
                        bird.strain.takeIf { it.isNotBlank() },
                        "${bird.hatchYear}"
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PigeonStatusPill(status = bird.status)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Text(
                            text = if (item.flightCount == 0) "0 flights" else "${item.flightCount} flt • ${formatVelocity(item.bestVelocity)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
