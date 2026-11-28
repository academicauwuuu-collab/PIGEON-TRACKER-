package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.HealthLogEntity
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.TelemetryMath
import com.example.data.preferences.LoftProfile
import com.example.ui.components.MetricChipBox
import com.example.ui.components.PigeonAvatar
import com.example.ui.components.PigeonStatusPill
import com.example.ui.components.RingNumberBadge
import com.example.ui.components.formatDateShort
import com.example.ui.components.formatDateTime
import com.example.ui.components.formatDistance
import com.example.ui.components.formatVelocity
import com.example.ui.theme.AzureBlueAccent
import com.example.ui.theme.CyanTealStatus
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PigeonDetailScreen(
    pigeon: PigeonEntity?,
    allPigeons: List<PigeonEntity>,
    flights: List<FlightRecordEntity>,
    healthLogs: List<HealthLogEntity>,
    loftProfile: LoftProfile,
    onBack: () -> Unit,
    onEditClick: (PigeonEntity) -> Unit,
    onDeleteConfirm: (PigeonEntity) -> Unit,
    onLogFlightClick: (PigeonEntity) -> Unit,
    onLogHealthClick: (PigeonEntity) -> Unit,
    onClockArrival: (Long) -> Unit,
    onOpenPedigree: (Long) -> Unit,
    onNavigateToPigeon: (Long) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = pigeon?.ringNumber ?: "Pigeon Profile",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (pigeon != null) {
                        IconButton(
                            onClick = { onEditClick(pigeon) },
                            modifier = Modifier.testTag("detail_edit_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit pigeon")
                        }
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.testTag("detail_delete_button")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete pigeon")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (pigeon == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Pigeon record not found.")
            }
            return@Scaffold
        }

        val completedFlights = flights.filter { !it.isInFlight }
        val velocities = completedFlights.mapNotNull { it.velocityMetersPerMin }
        val bestVel = velocities.maxOrNull()
        val avgVel = if (velocities.isNotEmpty()) velocities.average() else null
        val totalKm = completedFlights.sumOf { it.distanceKm }

        val sireBird = remember(allPigeons, pigeon.sireRing) {
            pigeon.sireRing.takeIf { it.isNotBlank() }?.let { ring ->
                allPigeons.find { it.ringNumber.equals(ring, ignoreCase = true) }
            }
        }
        val damBird = remember(allPigeons, pigeon.damRing) {
            pigeon.damRing.takeIf { it.isNotBlank() }?.let { ring ->
                allPigeons.find { it.ringNumber.equals(ring, ignoreCase = true) }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Identity Card
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                PigeonAvatar(
                                    photoPath = pigeon.photoPath,
                                    ringNumber = pigeon.ringNumber,
                                    sex = pigeon.sex,
                                    size = 76.dp
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        RingNumberBadge(ringNumber = pigeon.ringNumber)
                                        PigeonStatusPill(status = pigeon.status)
                                    }
                                    Text(
                                        text = pigeon.name.ifBlank { "${pigeon.color} ${pigeon.sex.label}" },
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                    Text(
                                        text = "${pigeon.sex.symbol} ${pigeon.sex.label} • Hatched ${pigeon.hatchYear} • ${pigeon.loftSection}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Specs Grid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetricChipBox(
                                    label = "Color",
                                    value = pigeon.color.ifBlank { "—" },
                                    modifier = Modifier.weight(1f),
                                    accentColor = MaterialTheme.colorScheme.onSurface
                                )
                                MetricChipBox(
                                    label = "Strain",
                                    value = pigeon.strain.ifBlank { "—" },
                                    modifier = Modifier.weight(1f),
                                    accentColor = MaterialTheme.colorScheme.onSurface
                                )
                                MetricChipBox(
                                    label = "Eye Sign",
                                    value = pigeon.eyeSign.ifBlank { "—" },
                                    modifier = Modifier.weight(1f),
                                    accentColor = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (pigeon.notes.isNotBlank()) {
                                Text(
                                    text = pigeon.notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Quick Action Buttons
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onLogFlightClick(pigeon) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("detail_release_button")
                        ) {
                            Icon(Icons.Rounded.FlightTakeoff, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Release")
                        }
                        FilledTonalButton(
                            onClick = { onLogHealthClick(pigeon) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.MedicalServices, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Care Log")
                        }
                        OutlinedButton(
                            onClick = { onOpenPedigree(pigeon.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Tree")
                        }
                    }
                }

                // Performance Telemetry
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricChipBox(
                            label = "Flights",
                            value = "${flights.size}",
                            modifier = Modifier.weight(1f)
                        )
                        MetricChipBox(
                            label = "Best Speed",
                            value = formatVelocity(bestVel),
                            modifier = Modifier.weight(1f),
                            accentColor = CyanTealStatus
                        )
                        MetricChipBox(
                            label = "Avg / Total",
                            value = if (avgVel != null) "${avgVel.toInt()} m/m" else formatDistance(totalKm, loftProfile.distanceUnit),
                            modifier = Modifier.weight(1f),
                            accentColor = AzureBlueAccent
                        )
                    }
                }

                // Parents / Lineage Strip
                if (pigeon.sireRing.isNotBlank() || pigeon.damRing.isNotBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Lineage", style = MaterialTheme.typography.titleSmall)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ParentCard(
                                        role = "♂ Sire",
                                        ring = pigeon.sireRing.ifBlank { "Unknown" },
                                        linkedBird = sireBird,
                                        onClick = { sireBird?.let { onNavigateToPigeon(it.id) } },
                                        modifier = Modifier.weight(1f)
                                    )
                                    ParentCard(
                                        role = "♀ Dam",
                                        ring = pigeon.damRing.ifBlank { "Unknown" },
                                        linkedBird = damBird,
                                        onClick = { damBird?.let { onNavigateToPigeon(it.id) } },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Flight History Section
                item {
                    Text(
                        text = "Flight History (${flights.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                if (flights.isEmpty()) {
                    item {
                        Text(
                            text = "No flights recorded for this pigeon yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(flights, key = { "f_${it.id}" }) { flight ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "${flight.eventName} • ${flight.flightType.label}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${flight.releasePointName} • ${formatDistance(flight.distanceKm, loftProfile.distanceUnit)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = formatDateTime(flight.releaseTimeMillis),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (flight.isInFlight) {
                                    Button(
                                        onClick = { onClockArrival(flight.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CyanTealStatus)
                                    ) {
                                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Clock")
                                    }
                                } else {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatVelocity(flight.velocityMetersPerMin),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = CyanTealStatus
                                        )
                                        Text(
                                            text = flight.durationMillis?.let { TelemetryMath.formatDuration(it) } ?: "—",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Health Logs Section
                item {
                    Text(
                        text = "Care & Health History (${healthLogs.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                if (healthLogs.isEmpty()) {
                    item {
                        Text(
                            text = "No health logs for this pigeon yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(healthLogs, key = { "h_${it.id}" }) { log ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${log.category.label}: ${log.title}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = log.pigeonRing,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Text(
                                    text = buildString {
                                        append(formatDateShort(log.dateMillis))
                                        if (log.dosage.isNotBlank()) append(" • ${log.dosage}")
                                        log.nextDueMillis?.let { append(" • Next: ${formatDateShort(it)}") }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog && pigeon != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete ${pigeon.ringNumber}?") },
            text = { Text("This will remove this pigeon and its flight history from your local loft database.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirm(pigeon)
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ParentCard(
    role: String,
    ring: String,
    linkedBird: PigeonEntity?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.then(if (linkedBird != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = role,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = ring,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (linkedBird != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            if (linkedBird?.name?.isNotBlank() == true) {
                Text(
                    text = linkedBird.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
