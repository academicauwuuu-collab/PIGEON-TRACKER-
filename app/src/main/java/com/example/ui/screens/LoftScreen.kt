package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Speed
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.PigeonStatus
import com.example.data.preferences.LoftProfile
import com.example.ui.LoftSummary
import com.example.ui.PigeonSortOrder
import com.example.ui.PigeonWithStats
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.OfflineReadyPill
import com.example.ui.components.PigeonAvatar
import com.example.ui.components.PigeonStatusPill
import com.example.ui.components.RingNumberBadge
import com.example.ui.components.formatDistance
import com.example.ui.components.formatVelocity
import com.example.ui.theme.AzureBlueAccent
import com.example.ui.theme.CyanTealStatus
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoyalBlueDark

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
    modifier: Modifier = Modifier
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Loft Brand Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = loftProfile.loftName,
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append("iPigeon Data")
                                if (loftProfile.clubName.isNotBlank()) {
                                    append(" • ${loftProfile.clubName}")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OfflineReadyPill(recordCount = summary.totalRecordsCount)
                }
            }

            // Telemetry Hero Card
            item {
                LoftTelemetryHeroCard(
                    summary = summary,
                    loftProfile = loftProfile,
                    onReleaseBirdsClick = onReleaseBirdsClick
                )
            }

            // Search + Sort row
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
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null)
                        },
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
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("loft_search_input")
                    )

                    Box {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            IconButton(
                                onClick = { sortMenuExpanded = true },
                                modifier = Modifier
                                    .size(52.dp)
                                    .testTag("sort_pigeons_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sort,
                                    contentDescription = "Sort pigeons"
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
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
                            onClick = {
                                onStatusFilterChange(if (statusFilter == status) null else status)
                            },
                            label = { Text(status.label) }
                        )
                    }
                }
            }

            // Bird Roster or Empty State
            if (pigeons.isEmpty()) {
                item {
                    EmptyLoftState(
                        icon = Icons.Rounded.Pets,
                        title = if (summary.totalBirds == 0) {
                            stringResource(R.string.no_pigeons_title)
                        } else {
                            "No Matching Birds"
                        },
                        subtitle = if (summary.totalBirds == 0) {
                            stringResource(R.string.no_pigeons_subtitle)
                        } else {
                            "Try clearing your search query or changing the status filter."
                        },
                        action = {
                            if (summary.totalBirds == 0) {
                                Button(
                                    onClick = onAddPigeonClick,
                                    modifier = Modifier.testTag("empty_add_pigeon_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Register First Pigeon")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        onSearchChange("")
                                        onStatusFilterChange(null)
                                    }
                                ) {
                                    Text("Reset Filters")
                                }
                            }
                        }
                    )
                }
            } else {
                items(
                    items = pigeons,
                    key = { it.pigeon.id }
                ) { item ->
                    PigeonRosterCard(
                        item = item,
                        loftProfile = loftProfile,
                        onClick = { onPigeonClick(item.pigeon.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LoftTelemetryHeroCard(
    summary: LoftSummary,
    loftProfile: LoftProfile,
    onReleaseBirdsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        RoyalBlueDark,
                        MaterialTheme.colorScheme.primary,
                        AzureBlueAccent
                    )
                )
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LOFT TELEMETRY",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    Text(
                        text = "${summary.totalBirds} Birds Registered",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
                AnimatedVisibility(visible = summary.totalBirds > 0) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier
                            .clickable(onClick = onReleaseBirdsClick)
                            .testTag("hero_release_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FlightTakeoff,
                                contentDescription = "Release birds",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (summary.inFlightCount > 0) {
                                    "${summary.inFlightCount} In-Flight"
                                } else {
                                    "Release"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroStatBlock(
                    label = "Racers",
                    value = summary.racingCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                HeroStatBlock(
                    label = "Flown",
                    value = formatDistance(summary.totalDistanceKm, loftProfile.distanceUnit),
                    modifier = Modifier.weight(1f)
                )
                HeroStatBlock(
                    label = "Top Speed",
                    value = summary.bestVelocityMPerMin?.let { "${it.toInt()} m/m" } ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroStatBlock(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.14f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PigeonRosterCard(
    item: PigeonWithStats,
    loftProfile: LoftProfile,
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
            color = if (item.inFlightCount > 0) {
                CyanTealStatus
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PigeonAvatar(
                photoPath = bird.photoPath,
                ringNumber = bird.ringNumber,
                sex = bird.sex,
                size = 58.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RingNumberBadge(ringNumber = bird.ringNumber)
                    if (item.inFlightCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = CyanTealStatus.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "IN FLIGHT",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanTealStatus,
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (item.flightCount == 0) {
                                "0 flights"
                            } else {
                                "${item.flightCount} flt • ${formatVelocity(item.bestVelocity)}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
