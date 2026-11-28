package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.FlightType
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.TelemetryMath
import com.example.data.preferences.LoftProfile
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.RingNumberBadge
import com.example.ui.components.formatDateTime
import com.example.ui.components.formatDistance
import com.example.ui.components.formatVelocity
import com.example.ui.theme.AzureBlueAccent
import com.example.ui.theme.CyanTealStatus
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun FlightsScreen(
    pigeons: List<PigeonEntity>,
    flights: List<FlightRecordEntity>,
    loftProfile: LoftProfile,
    onNewReleaseClick: () -> Unit,
    onClockArrival: (Long) -> Unit,
    onDeleteFlight: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val pigeonsById = remember(pigeons) { pigeons.associateBy { it.id } }
    var selectedType by remember { mutableStateOf<FlightType?>(null) }

    val inFlightRecords = remember(flights) { flights.filter { it.isInFlight } }
    val completedRecords = remember(flights, selectedType) {
        flights
            .filter { !it.isInFlight }
            .filter { selectedType == null || it.flightType == selectedType }
    }

    // Live 1-second stopwatch clock only active when birds are in flight
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(inFlightRecords.isNotEmpty()) {
        while (inFlightRecords.isNotEmpty()) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Flight Clock & Logs",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Live arrival timing & m/min velocity",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onNewReleaseClick,
                        modifier = Modifier.testTag("flights_new_release_button")
                    ) {
                        Icon(Icons.Rounded.FlightTakeoff, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Release")
                    }
                }
            }

            // Active In-Flight Birds
            if (inFlightRecords.isNotEmpty()) {
                item {
                    Text(
                        text = "In-Flight Live Clock (${inFlightRecords.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyanTealStatus
                    )
                }

                items(inFlightRecords, key = { "live_${it.id}" }) { flight ->
                    val bird = pigeonsById[flight.pigeonId]
                    val elapsed = (nowMillis - flight.releaseTimeMillis).coerceAtLeast(0L)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.5.dp, CyanTealStatus)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RingNumberBadge(ringNumber = bird?.ringNumber ?: "Bird #${flight.pigeonId}")
                                    if (bird?.name?.isNotBlank() == true) {
                                        Text(bird.name, style = MaterialTheme.typography.titleSmall)
                                    }
                                }
                                Text(
                                    text = "${flight.eventName} • ${formatDistance(flight.distanceKm, loftProfile.distanceUnit)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = CyanTealStatus,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = TelemetryMath.formatDuration(elapsed),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = CyanTealStatus
                                    )
                                }
                            }

                            Button(
                                onClick = { onClockArrival(flight.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyanTealStatus,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("clock_arrival_button_${flight.id}")
                            ) {
                                Icon(Icons.Rounded.FlightLand, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Clock")
                            }
                        }
                    }
                }
            }

            // Completed Flights Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedType == null,
                        onClick = { selectedType = null },
                        label = { Text("All Completed (${flights.count { !it.isInFlight }})") }
                    )
                    FlightType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = if (selectedType == type) null else type },
                            label = { Text(type.label) }
                        )
                    }
                }
            }

            if (flights.isEmpty()) {
                item {
                    EmptyLoftState(
                        icon = Icons.Rounded.FlightTakeoff,
                        title = stringResource(R.string.no_flights_title),
                        subtitle = stringResource(R.string.no_flights_subtitle),
                        action = {
                            Button(
                                onClick = onNewReleaseClick,
                                modifier = Modifier.testTag("empty_new_release_button")
                            ) {
                                Text("Start First Toss / Race")
                            }
                        }
                    )
                }
            } else if (completedRecords.isEmpty() && inFlightRecords.isNotEmpty()) {
                item {
                    Text(
                        text = "Tap Clock when your bird traps into the loft to record its arrival velocity.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(completedRecords, key = { "done_${it.id}" }) { flight ->
                    val bird = pigeonsById[flight.pigeonId]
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RingNumberBadge(ringNumber = bird?.ringNumber ?: "Bird #${flight.pigeonId}")
                                    Text(
                                        text = bird?.name?.ifBlank { flight.eventName } ?: flight.eventName,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteFlight(flight.id) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Delete flight",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Text(
                                text = "${flight.eventName} • ${flight.flightType.label} • ${flight.releasePointName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = formatDistance(flight.distanceKm, loftProfile.distanceUnit) +
                                            " • " +
                                            (flight.durationMillis?.let { TelemetryMath.formatDuration(it) } ?: "—"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = formatDateTime(flight.releaseTimeMillis),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatVelocity(flight.velocityMetersPerMin),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AzureBlueAccent
                                    )
                                    flight.speedKmPerHour?.let { kmh ->
                                        Text(
                                            text = String.format(Locale.US, "%.1f km/h", kmh) +
                                                if (flight.rankOrPosition.isNotBlank()) " • ${flight.rankOrPosition}" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
