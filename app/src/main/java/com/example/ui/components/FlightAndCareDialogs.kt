package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.local.entity.BreedingPairEntity
import com.example.data.local.entity.BreedingStatus
import com.example.data.local.entity.FlightType
import com.example.data.local.entity.HealthCategory
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.PigeonSex
import com.example.data.local.entity.TelemetryMath
import com.example.data.location.OfflineLocationHelper
import com.example.data.preferences.DistanceUnit
import com.example.data.preferences.LoftProfile
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun NewReleaseDialog(
    pigeons: List<PigeonEntity>,
    loftProfile: LoftProfile,
    preselectedPigeonId: Long? = null,
    onDismiss: () -> Unit,
    onRelease: (
        pigeonIds: List<Long>,
        eventName: String,
        flightType: FlightType,
        releasePointName: String,
        releaseLat: Double?,
        releaseLng: Double?,
        distanceKm: Double,
        releaseTimeMillis: Long,
        arrivalTimeMillis: Long?,
        weatherNotes: String,
        rankOrPosition: String,
        notes: String
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val selectedIds = remember {
        mutableStateListOf<Long>().apply {
            if (preselectedPigeonId != null) add(preselectedPigeonId)
        }
    }
    var eventName by remember { mutableStateOf("") }
    var flightType by remember { mutableStateOf(FlightType.TRAINING) }
    var releasePoint by remember { mutableStateOf("") }
    var releaseLatText by remember { mutableStateOf("") }
    var releaseLngText by remember { mutableStateOf("") }
    var distanceText by remember { mutableStateOf("") }
    var liveClockMode by remember { mutableStateOf(true) }
    var durationMinutesText by remember { mutableStateOf("45") }
    var weatherNotes by remember { mutableStateOf("") }
    var rankText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var gpsStatus by remember { mutableStateOf<String?>(null) }
    var selectionError by remember { mutableStateOf(false) }

    fun recalculateDistanceFromGps(latStr: String, lngStr: String) {
        val rLat = latStr.toDoubleOrNull()
        val rLng = lngStr.toDoubleOrNull()
        val hLat = loftProfile.homeLat
        val hLng = loftProfile.homeLng
        if (rLat != null && rLng != null && hLat != null && hLng != null) {
            val km = TelemetryMath.haversineKm(rLat, rLng, hLat, hLng)
            val displayed = if (loftProfile.distanceUnit == DistanceUnit.KM) km else TelemetryMath.kmToMiles(km)
            distanceText = String.format(Locale.US, "%.2f", displayed)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch {
                gpsStatus = "Acquiring GPS..."
                val coord = OfflineLocationHelper.getCurrentLocation(context)
                if (coord != null) {
                    releaseLatText = String.format(Locale.US, "%.5f", coord.latitude)
                    releaseLngText = String.format(Locale.US, "%.5f", coord.longitude)
                    recalculateDistanceFromGps(releaseLatText, releaseLngText)
                    gpsStatus = "Release GPS captured"
                } else {
                    gpsStatus = "GPS unavailable — enter distance manually"
                }
            }
        } else {
            gpsStatus = "Location denied — enter distance manually"
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Release / Log Flight", style = MaterialTheme.typography.headlineSmall)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close dialog")
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Flight Type", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FlightType.entries.forEach { type ->
                            FilterChip(
                                selected = flightType == type,
                                onClick = { flightType = type },
                                label = { Text(type.label) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = eventName,
                        onValueChange = { eventName = it },
                        label = { Text("Event / Toss Name") },
                        placeholder = { Text("e.g. Morning North Toss") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("flight_event_input")
                    )

                    OutlinedTextField(
                        value = releasePoint,
                        onValueChange = { releasePoint = it },
                        label = { Text("Release Point") },
                        placeholder = { Text("e.g. Tarlac Exit / 50km Gate") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = distanceText,
                            onValueChange = { distanceText = it },
                            label = { Text("Distance (${loftProfile.distanceUnit.shortLabel}) *") },
                            placeholder = { Text("e.g. 50.0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("flight_distance_input")
                        )
                        OutlinedButton(
                            onClick = {
                                val hasFine = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                val hasCoarse = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasFine || hasCoarse) {
                                    scope.launch {
                                        gpsStatus = "Acquiring GPS..."
                                        val coord = OfflineLocationHelper.getCurrentLocation(context)
                                        if (coord != null) {
                                            releaseLatText = String.format(Locale.US, "%.5f", coord.latitude)
                                            releaseLngText = String.format(Locale.US, "%.5f", coord.longitude)
                                            recalculateDistanceFromGps(releaseLatText, releaseLngText)
                                            gpsStatus = "Release GPS captured"
                                        } else {
                                            gpsStatus = "GPS unavailable — enter distance manually"
                                        }
                                    }
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            modifier = Modifier.height(54.dp)
                        ) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Use GPS")
                        }
                    }

                    if (gpsStatus != null) {
                        Text(
                            text = gpsStatus!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Live Flight Clock",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (liveClockMode) {
                                        "Birds stay In-Flight until you tap Clock Arrival"
                                    } else {
                                        "Log an already completed flight duration"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = liveClockMode,
                                onCheckedChange = { liveClockMode = it }
                            )
                        }
                    }

                    if (!liveClockMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = durationMinutesText,
                                onValueChange = { durationMinutesText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Flight Duration (min)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = rankText,
                                onValueChange = { rankText = it },
                                label = { Text("Rank / Pos") },
                                placeholder = { Text("e.g. 2nd / 40") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = weatherNotes,
                        onValueChange = { weatherNotes = it },
                        label = { Text("Weather / Wind") },
                        placeholder = { Text("Clear, SE Tailwind 10 km/h") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Select pigeons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Birds (${selectedIds.size} selected)",
                            style = MaterialTheme.typography.labelLarge
                        )
                        if (pigeons.isNotEmpty()) {
                            TextButton(
                                onClick = {
                                    if (selectedIds.size == pigeons.size) {
                                        selectedIds.clear()
                                    } else {
                                        selectedIds.clear()
                                        selectedIds.addAll(pigeons.map { it.id })
                                    }
                                    selectionError = false
                                }
                            ) {
                                Text(if (selectedIds.size == pigeons.size) "Clear All" else "Select All")
                            }
                        }
                    }

                    if (selectionError) {
                        Text(
                            text = "Select at least one pigeon to release.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (pigeons.isEmpty()) {
                        Text(
                            text = "No pigeons registered in your loft yet. Add a pigeon on the Loft tab first.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            pigeons.forEach { bird ->
                                val isChecked = selectedIds.contains(bird.id)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isChecked) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (isChecked) selectedIds.remove(bird.id) else selectedIds.add(bird.id)
                                            selectionError = false
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { checked ->
                                                if (checked) {
                                                    if (!selectedIds.contains(bird.id)) selectedIds.add(bird.id)
                                                } else {
                                                    selectedIds.remove(bird.id)
                                                }
                                                selectionError = false
                                            }
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${bird.ringNumber} ${if (bird.name.isNotBlank()) "• ${bird.name}" else ""}",
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = "${bird.status.label} • ${bird.color}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Release Notes") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) { Text("Cancel") }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            enabled = pigeons.isNotEmpty(),
                            onClick = {
                                if (selectedIds.isEmpty()) {
                                    selectionError = true
                                    return@Button
                                }
                                val rawDist = distanceText.toDoubleOrNull() ?: 0.0
                                val distKm = if (loftProfile.distanceUnit == DistanceUnit.KM) {
                                    rawDist
                                } else {
                                    TelemetryMath.milesToKm(rawDist)
                                }
                                val now = System.currentTimeMillis()
                                val arrival: Long?
                                val release: Long
                                if (liveClockMode) {
                                    release = now
                                    arrival = null
                                } else {
                                    val mins = (durationMinutesText.toDoubleOrNull() ?: 30.0).coerceAtLeast(0.5)
                                    arrival = now
                                    release = now - (mins * 60_000.0).toLong()
                                }
                                onRelease(
                                    selectedIds.toList(),
                                    eventName,
                                    flightType,
                                    releasePoint,
                                    releaseLatText.toDoubleOrNull(),
                                    releaseLngText.toDoubleOrNull(),
                                    distKm,
                                    release,
                                    arrival,
                                    weatherNotes,
                                    rankText,
                                    notes
                                )
                                onDismiss()
                            },
                            modifier = Modifier.testTag("confirm_release_button")
                        ) {
                            Text(if (liveClockMode) "Release Now" else "Save Flight")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedingPairDialog(
    initialPair: BreedingPairEntity? = null,
    pigeons: List<PigeonEntity>,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        pairCode: String,
        sireId: Long?,
        sireRing: String,
        damId: Long?,
        damRing: String,
        pairedDateMillis: Long,
        firstEggDateMillis: Long?,
        hatchDateMillis: Long?,
        offspringRings: String,
        status: BreedingStatus,
        notes: String
    ) -> Unit
) {
    var pairCode by remember { mutableStateOf(initialPair?.pairCode ?: "PAIR-A1") }
    var sireRing by remember { mutableStateOf(initialPair?.sireRing ?: "") }
    var sireId by remember { mutableStateOf(initialPair?.sireId) }
    var damRing by remember { mutableStateOf(initialPair?.damRing ?: "") }
    var damId by remember { mutableStateOf(initialPair?.damId) }
    var status by remember { mutableStateOf(initialPair?.status ?: BreedingStatus.ACTIVE) }
    var offspringRings by remember { mutableStateOf(initialPair?.offspringRings ?: "") }
    var notes by remember { mutableStateOf(initialPair?.notes ?: "") }
    var sireExpanded by remember { mutableStateOf(false) }
    var damExpanded by remember { mutableStateOf(false) }

    val cocks = remember(pigeons) { pigeons.filter { it.sex != PigeonSex.HEN } }
    val hens = remember(pigeons) { pigeons.filter { it.sex != PigeonSex.COCK } }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (initialPair == null) "New Breeding Pair" else "Edit Breeding Pair",
                    style = MaterialTheme.typography.headlineSmall
                )

                OutlinedTextField(
                    value = pairCode,
                    onValueChange = { pairCode = it },
                    label = { Text("Box / Pair Code") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = sireExpanded && cocks.isNotEmpty(),
                    onExpandedChange = { sireExpanded = !sireExpanded }
                ) {
                    OutlinedTextField(
                        value = sireRing,
                        onValueChange = {
                            sireRing = it
                            sireId = cocks.find { c -> c.ringNumber.equals(it, ignoreCase = true) }?.id
                        },
                        label = { Text("Sire (Cock) Ring #") },
                        trailingIcon = if (cocks.isNotEmpty()) {
                            { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sireExpanded) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryEditable)
                    )
                    if (cocks.isNotEmpty()) {
                        ExposedDropdownMenu(
                            expanded = sireExpanded,
                            onDismissRequest = { sireExpanded = false }
                        ) {
                            cocks.forEach { cock ->
                                DropdownMenuItem(
                                    text = { Text("${cock.ringNumber} ${if (cock.name.isNotBlank()) "• ${cock.name}" else ""}") },
                                    onClick = {
                                        sireRing = cock.ringNumber
                                        sireId = cock.id
                                        sireExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = damExpanded && hens.isNotEmpty(),
                    onExpandedChange = { damExpanded = !damExpanded }
                ) {
                    OutlinedTextField(
                        value = damRing,
                        onValueChange = {
                            damRing = it
                            damId = hens.find { h -> h.ringNumber.equals(it, ignoreCase = true) }?.id
                        },
                        label = { Text("Dam (Hen) Ring #") },
                        trailingIcon = if (hens.isNotEmpty()) {
                            { ExposedDropdownMenuDefaults.TrailingIcon(expanded = damExpanded) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryEditable)
                    )
                    if (hens.isNotEmpty()) {
                        ExposedDropdownMenu(
                            expanded = damExpanded,
                            onDismissRequest = { damExpanded = false }
                        ) {
                            hens.forEach { hen ->
                                DropdownMenuItem(
                                    text = { Text("${hen.ringNumber} ${if (hen.name.isNotBlank()) "• ${hen.name}" else ""}") },
                                    onClick = {
                                        damRing = hen.ringNumber
                                        damId = hen.id
                                        damExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Text("Pairing Stage", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BreedingStatus.entries.forEach { s ->
                        FilterChip(
                            selected = status == s,
                            onClick = { status = s },
                            label = { Text(s.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = offspringRings,
                    onValueChange = { offspringRings = it },
                    label = { Text("Squab / Offspring Ring #s") },
                    placeholder = { Text("e.g. PH-2026-201, PH-2026-202") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                initialPair?.id ?: 0L,
                                pairCode,
                                sireId,
                                sireRing,
                                damId,
                                damRing,
                                initialPair?.pairedDateMillis ?: System.currentTimeMillis(),
                                initialPair?.firstEggDateMillis,
                                initialPair?.hatchDateMillis,
                                offspringRings,
                                status,
                                notes
                            )
                            onDismiss()
                        },
                        modifier = Modifier.testTag("save_pair_button")
                    ) {
                        Text("Save Pair")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthLogDialog(
    pigeons: List<PigeonEntity>,
    preselectedPigeon: PigeonEntity? = null,
    onDismiss: () -> Unit,
    onSave: (
        pigeonId: Long?,
        pigeonRing: String,
        category: HealthCategory,
        title: String,
        dateMillis: Long,
        nextDueMillis: Long?,
        dosage: String,
        notes: String
    ) -> Unit
) {
    var selectedBird by remember { mutableStateOf(preselectedPigeon) }
    var birdExpanded by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf(HealthCategory.VACCINE) }
    var title by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var dueDaysText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Log Loft / Bird Care", style = MaterialTheme.typography.headlineSmall)

                ExposedDropdownMenuBox(
                    expanded = birdExpanded,
                    onExpandedChange = { birdExpanded = !birdExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedBird?.let { "${it.ringNumber} (${it.name.ifBlank { it.color }})" }
                            ?: "Whole Loft (All Birds)",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Target") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = birdExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = birdExpanded,
                        onDismissRequest = { birdExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Whole Loft (All Birds)") },
                            onClick = {
                                selectedBird = null
                                birdExpanded = false
                            }
                        )
                        pigeons.forEach { bird ->
                            DropdownMenuItem(
                                text = { Text("${bird.ringNumber} ${if (bird.name.isNotBlank()) "• ${bird.name}" else ""}") },
                                onClick = {
                                    selectedBird = bird
                                    birdExpanded = false
                                }
                            )
                        }
                    }
                }

                Text("Category", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HealthCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Treatment / Vaccine Name") },
                    placeholder = { Text("e.g. PMV-1 Paramyxo / Canker Tab") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it },
                        label = { Text("Dosage") },
                        placeholder = { Text("0.2ml / 1 tab") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dueDaysText,
                        onValueChange = { dueDaysText = it.filter { c -> c.isDigit() } },
                        label = { Text("Next Due (days)") },
                        placeholder = { Text("e.g. 30") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val now = System.currentTimeMillis()
                            val dueDays = dueDaysText.toLongOrNull()
                            val nextDue = dueDays?.let { now + it * 86_400_000L }
                            onSave(
                                selectedBird?.id,
                                selectedBird?.ringNumber ?: "ALL LOFT",
                                category,
                                title,
                                now,
                                nextDue,
                                dosage,
                                notes
                            )
                            onDismiss()
                        },
                        modifier = Modifier.testTag("save_health_button")
                    ) {
                        Text("Save Log")
                    }
                }
            }
        }
    }
}
