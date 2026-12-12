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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.FlightType
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.TelemetryMath
import com.example.data.preferences.LoftProfile
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.NatureTopAppBar
import com.example.ui.components.RingNumberBadge
import com.example.ui.components.formatDateShort
import com.example.ui.components.formatDateTime
import com.example.ui.components.formatDistance
import com.example.ui.components.formatVelocity
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SkyBlueAccent
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightsScreen(
    pigeons: List<PigeonEntity>,
    flights: List<FlightRecordEntity>,
    loftProfile: LoftProfile,
    onNewReleaseClick: () -> Unit,
    onClockArrival: (Long) -> Unit,
    onClockByRing: (String) -> Unit,
    onDeleteFlight: (Long) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val pigeonsById = remember(pigeons) { pigeons.associateBy { it.id } }
    var searchQuery by remember { mutableStateOf("") }
    var statusTab by remember { mutableIntStateOf(0) } // 0 = All, 1 = In Flight, 2 = Completed
    var selectedType by remember { mutableStateOf<FlightType?>(null) }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }
    var showRfidClockDialog by remember { mutableStateOf(false) }

    val matchesFilters: (FlightRecordEntity) -> Boolean = { f ->
        val bird = pigeonsById[f.pigeonId]
        val q = searchQuery.trim().lowercase()
        val matchQ = q.isEmpty() ||
            f.eventName.lowercase().contains(q) ||
            f.releasePointName.lowercase().contains(q) ||
            (bird?.ringNumber?.lowercase()?.contains(q) == true) ||
            (bird?.name?.lowercase()?.contains(q) == true)
        val matchType = selectedType == null || f.flightType == selectedType
        val matchDate = selectedDateMillis == null || isSameDay(f.releaseTimeMillis, selectedDateMillis!!)
        matchQ && matchType && matchDate
    }

    val filteredAll = remember(flights, searchQuery, selectedType, selectedDateMillis, pigeonsById) {
        flights.filter(matchesFilters)
    }
    val inFlightCount = remember(filteredAll) { filteredAll.count { it.isInFlight } }
    val completedCount = remember(filteredAll) { filteredAll.count { !it.isInFlight } }
    val visibleFlights = remember(filteredAll, statusTab) {
        when (statusTab) {
            1 -> filteredAll.filter { it.isInFlight }
            2 -> filteredAll.filter { !it.isInFlight }
            else -> filteredAll
        }
    }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(inFlightCount > 0) {
        while (inFlightCount > 0) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Trainings & Clocking",
            subtitle = "Live arrival clocking & velocity records",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { showRfidClockDialog = true }) {
                    Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan RFID to clock", tint = ForestGreenPrimary)
                }
                Button(onClick = onNewReleaseClick, modifier = Modifier.testTag("flights_new_release_button")) {
                    Icon(Icons.Rounded.FlightTakeoff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Release")
                }
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Search + Date Picker + Filter
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search event, point, ring #...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                            modifier = Modifier.weight(1f).testTag("trainings_search_input")
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GlassBorderColor)
                        ) {
                            IconButton(onClick = { showDatePicker = true }, modifier = Modifier.size(52.dp)) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = "Pick date", tint = ForestGreenPrimary)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GlassBorderColor)
                        ) {
                            IconButton(onClick = { showFilterDialog = true }, modifier = Modifier.size(52.dp)) {
                                Icon(Icons.Rounded.FilterList, contentDescription = "Filter trainings", tint = ForestGreenPrimary)
                            }
                        }
                    }
                }

                // Active Date / Type chip
                if (selectedDateMillis != null || selectedType != null) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            selectedDateMillis?.let { dm ->
                                InputChip(
                                    selected = true,
                                    onClick = { selectedDateMillis = null },
                                    label = { Text(formatDateShort(dm)) },
                                    trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = "Clear date", modifier = Modifier.size(16.dp)) }
                                )
                            }
                            selectedType?.let { ft ->
                                InputChip(
                                    selected = true,
                                    onClick = { selectedType = null },
                                    label = { Text(ft.label) },
                                    trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = "Clear type", modifier = Modifier.size(16.dp)) }
                                )
                            }
                        }
                    }
                }

                // Status Tabs (All / In Flight / Completed)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = statusTab == 0,
                            onClick = { statusTab = 0 },
                            label = { Text("All (${filteredAll.size})") }
                        )
                        FilterChip(
                            selected = statusTab == 1,
                            onClick = { statusTab = 1 },
                            label = { Text("In Flight ($inFlightCount)") }
                        )
                        FilterChip(
                            selected = statusTab == 2,
                            onClick = { statusTab = 2 },
                            label = { Text("Completed ($completedCount)") }
                        )
                    }
                }

                if (visibleFlights.isEmpty()) {
                    item {
                        val hasFilters = searchQuery.isNotBlank() || selectedType != null || selectedDateMillis != null || statusTab != 0
                        EmptyLoftState(
                            icon = Icons.Rounded.FlightTakeoff,
                            title = if (flights.isEmpty()) "No Trainings or Races Logged" else "No matching trainings",
                            subtitle = if (flights.isEmpty()) {
                                "Release birds on a training toss or club race to clock arrivals and calculate velocity."
                            } else {
                                "No records matched your current search or filter settings."
                            },
                            action = {
                                if (hasFilters) {
                                    OutlinedButton(onClick = {
                                        searchQuery = ""
                                        selectedType = null
                                        selectedDateMillis = null
                                        statusTab = 0
                                    }) { Text("Reset Filters") }
                                } else {
                                    Button(onClick = onNewReleaseClick) { Text("Start First Toss / Race") }
                                }
                            }
                        )
                    }
                } else {
                    items(visibleFlights, key = { it.id }) { flight ->
                        val bird = pigeonsById[flight.pigeonId]
                        if (flight.isInFlight) {
                            val elapsed = (nowMillis - flight.releaseTimeMillis).coerceAtLeast(0L)
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                                border = BorderStroke(1.5.dp, ForestGreenPrimary)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            RingNumberBadge(ringNumber = bird?.ringNumber ?: "Bird #${flight.pigeonId}")
                                            if (bird?.name?.isNotBlank() == true) Text(bird.name, style = MaterialTheme.typography.titleSmall)
                                        }
                                        Text(
                                            text = "${flight.eventName} • ${formatDistance(flight.distanceKm, loftProfile.distanceUnit)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = ForestGreenPrimary, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = TelemetryMath.formatDuration(elapsed),
                                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
                                                color = ForestGreenPrimary
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { onClockArrival(flight.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary, contentColor = Color.White),
                                        modifier = Modifier.testTag("clock_arrival_button_${flight.id}")
                                    ) {
                                        Icon(Icons.Rounded.FlightLand, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Clock")
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, GlassBorderColor)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                            RingNumberBadge(ringNumber = bird?.ringNumber ?: "Bird #${flight.pigeonId}")
                                            Text(bird?.name?.ifBlank { flight.eventName } ?: flight.eventName, style = MaterialTheme.typography.titleMedium)
                                        }
                                        IconButton(onClick = { onDeleteFlight(flight.id) }, modifier = Modifier.size(36.dp)) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete flight", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Text("${flight.eventName} • ${flight.flightType.label} • ${flight.releasePointName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = formatDistance(flight.distanceKm, loftProfile.distanceUnit) + " • " +
                                                    (flight.durationMillis?.let { TelemetryMath.formatDuration(it) } ?: "—"),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                            Text(formatDateTime(flight.releaseTimeMillis), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = formatVelocity(flight.velocityMetersPerMin),
                                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
                                                color = SkyBlueAccent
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
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateMillis = pickerState.selectedDateMillis
                    showDatePicker = false
                }) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showFilterDialog) {
        Dialog(onDismissRequest = { showFilterDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Filter Flight Type", style = MaterialTheme.typography.titleLarge, color = DarkForestHeading)
                    FilterChip(selected = selectedType == null, onClick = { selectedType = null }, label = { Text("All Types") })
                    FlightType.entries.forEach { ft ->
                        FilterChip(selected = selectedType == ft, onClick = { selectedType = ft }, label = { Text(ft.label) })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(onClick = { showFilterDialog = false }) { Text("Done") }
                    }
                }
            }
        }
    }

    if (showRfidClockDialog) {
        var ringInput by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showRfidClockDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("RFID / Ring Quick Clock", style = MaterialTheme.typography.titleLarge, color = DarkForestHeading)
                    Text("Scan or type a ring number currently in-flight to clock its arrival timestamp immediately.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = ringInput,
                        onValueChange = { ringInput = it.uppercase() },
                        label = { Text("Ring Number / RFID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showRfidClockDialog = false }) { Text("Cancel") }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = {
                            onClockByRing(ringInput)
                            showRfidClockDialog = false
                        }) { Text("Clock Arrival") }
                    }
                }
            }
        }
    }
}

private fun isSameDay(aMillis: Long, bMillis: Long): Boolean {
    val ca = Calendar.getInstance().apply { timeInMillis = aMillis }
    val cb = Calendar.getInstance().apply { timeInMillis = bMillis }
    return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
        ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
}
