package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.entity.HealthLogEntity
import com.example.data.location.OfflineLocationHelper
import com.example.data.preferences.DistanceUnit
import com.example.data.preferences.LoftProfile
import com.example.data.preferences.ThemeMode
import com.example.ui.LoftSummary
import com.example.ui.components.OfflineReadyPill
import com.example.ui.components.formatDateShort
import com.example.ui.theme.CyanTealStatus
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun LoftToolsScreen(
    loftProfile: LoftProfile,
    summary: LoftSummary,
    healthLogs: List<HealthLogEntity>,
    onSaveLoftProfile: (
        loftName: String,
        fancierName: String,
        clubName: String,
        homeLat: Double?,
        homeLng: Double?,
        distanceUnit: DistanceUnit,
        themeMode: ThemeMode
    ) -> Unit,
    onAddHealthLogClick: () -> Unit,
    onDeleteHealthLog: (Long) -> Unit,
    onGenerateBackupJson: suspend () -> String,
    onGenerateFlightsCsv: suspend () -> String,
    onImportBackupJson: (String) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var loftName by remember { mutableStateOf(loftProfile.loftName) }
    var fancierName by remember { mutableStateOf(loftProfile.fancierName) }
    var clubName by remember { mutableStateOf(loftProfile.clubName) }
    var latText by remember { mutableStateOf(loftProfile.homeLat?.toString() ?: "") }
    var lngText by remember { mutableStateOf(loftProfile.homeLng?.toString() ?: "") }
    var distanceUnit by remember { mutableStateOf(loftProfile.distanceUnit) }
    var themeMode by remember { mutableStateOf(loftProfile.themeMode) }

    LaunchedEffect(loftProfile) {
        loftName = loftProfile.loftName
        fancierName = loftProfile.fancierName
        clubName = loftProfile.clubName
        latText = loftProfile.homeLat?.let { String.format(Locale.US, "%.5f", it) } ?: ""
        lngText = loftProfile.homeLng?.let { String.format(Locale.US, "%.5f", it) } ?: ""
        distanceUnit = loftProfile.distanceUnit
        themeMode = loftProfile.themeMode
    }

    // Offline Velocity Quick Calculator
    var calcDistanceKm by remember { mutableStateOf("100") }
    var calcDurationMin by remember { mutableStateOf("80") }
    val computedVelocity = remember(calcDistanceKm, calcDurationMin) {
        val d = calcDistanceKm.toDoubleOrNull()
        val m = calcDurationMin.toDoubleOrNull()
        if (d != null && m != null && d > 0 && m > 0) (d * 1000.0) / m else null
    }

    // SAF Backup & Export launchers (Zero storage permissions required)
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onGenerateBackupJson()
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                }.onSuccess {
                    onNotify("Exported offline JSON backup")
                }.onFailure {
                    onNotify("Failed to write backup file")
                }
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val csv = onGenerateFlightsCsv()
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
                }.onSuccess {
                    onNotify("Exported flights CSV spreadsheet")
                }.onFailure {
                    onNotify("Failed to write CSV file")
                }
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (text != null) {
                    onImportBackupJson(text)
                } else {
                    onNotify("Could not read selected backup file")
                }
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch {
                val coord = OfflineLocationHelper.getCurrentLocation(context)
                if (coord != null) {
                    latText = String.format(Locale.US, "%.5f", coord.latitude)
                    lngText = String.format(Locale.US, "%.5f", coord.longitude)
                    onNotify("Home Loft GPS coordinates captured")
                } else {
                    onNotify("GPS signal unavailable — enter coordinates manually")
                }
            }
        } else {
            onNotify("Location permission denied")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Loft, Health & Tools",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Instant offline storage • Backup & telemetry tools",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OfflineReadyPill(recordCount = summary.totalRecordsCount)
                }
            }

            // Home Loft Settings & GPS
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Home Loft Profile & Coordinates", style = MaterialTheme.typography.titleLarge)

                        OutlinedTextField(
                            value = loftName,
                            onValueChange = { loftName = it },
                            label = { Text("Loft Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = fancierName,
                                onValueChange = { fancierName = it },
                                label = { Text("Fancier Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = clubName,
                                onValueChange = { clubName = it },
                                label = { Text("Club") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = latText,
                                onValueChange = { latText = it },
                                label = { Text("Home Lat") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = lngText,
                                onValueChange = { lngText = it },
                                label = { Text("Home Lng") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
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
                                            val coord = OfflineLocationHelper.getCurrentLocation(context)
                                            if (coord != null) {
                                                latText = String.format(Locale.US, "%.5f", coord.latitude)
                                                lngText = String.format(Locale.US, "%.5f", coord.longitude)
                                                onNotify("Home Loft GPS coordinates captured")
                                            } else {
                                                onNotify("GPS signal unavailable — enter coordinates manually")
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
                                }
                            ) {
                                Icon(Icons.Rounded.MyLocation, contentDescription = "Capture GPS", modifier = Modifier.size(18.dp))
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Units:", style = MaterialTheme.typography.labelLarge)
                            DistanceUnit.entries.forEach { unit ->
                                FilterChip(
                                    selected = distanceUnit == unit,
                                    onClick = { distanceUnit = unit },
                                    label = { Text(unit.shortLabel.uppercase()) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Theme:", style = MaterialTheme.typography.labelLarge)
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = themeMode == mode,
                                    onClick = { themeMode = mode },
                                    label = { Text(mode.label) }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onSaveLoftProfile(
                                    loftName,
                                    fancierName,
                                    clubName,
                                    latText.toDoubleOrNull(),
                                    lngText.toDoubleOrNull(),
                                    distanceUnit,
                                    themeMode
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_loft_settings_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Save Loft Profile")
                        }
                    }
                }
            }

            // Offline Velocity Calculator
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Quick Velocity Calculator", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = calcDistanceKm,
                                onValueChange = { calcDistanceKm = it },
                                label = { Text("Distance (km)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = calcDurationMin,
                                onValueChange = { calcDurationMin = it },
                                label = { Text("Flight Time (min)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(
                            text = if (computedVelocity != null) {
                                val kmh = (calcDistanceKm.toDouble() / (calcDurationMin.toDouble() / 60.0))
                                String.format(Locale.US, "Velocity: %.1f m/min  •  %.1f km/h", computedVelocity, kmh)
                            } else {
                                "Enter distance and flight minutes to calculate speed"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CyanTealStatus
                        )
                    }
                }
            }

            // Offline Backup & Export
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text("Offline Backup & Export", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "All data lives directly on your device with zero load time. Export a full JSON backup or flights CSV anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { exportJsonLauncher.launch("ipigeon_backup.json") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_json_button")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Backup JSON")
                            }
                            OutlinedButton(
                                onClick = { exportCsvLauncher.launch("ipigeon_flights.csv") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_csv_button")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Flights CSV")
                            }
                        }
                        OutlinedButton(
                            onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_json_button")
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Restore from JSON Backup")
                        }
                    }
                }
            }

            // Health & Loft Care Logs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.MedicalServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Loft Care & Vaccines (${healthLogs.size})",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Button(
                        onClick = onAddHealthLogClick,
                        modifier = Modifier.testTag("add_health_log_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Log Care")
                    }
                }
            }

            if (healthLogs.isEmpty()) {
                item {
                    Text(
                        text = "No health logs yet. Record PMV vaccines, deworming, or vitamin schedules here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(healthLogs, key = { it.id }) { log ->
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
                                    text = "${log.category.label}: ${log.title}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = buildString {
                                        append(log.pigeonRing)
                                        append(" • ")
                                        append(formatDateShort(log.dateMillis))
                                        if (log.dosage.isNotBlank()) append(" • ${log.dosage}")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                log.nextDueMillis?.let { due ->
                                    Text(
                                        text = "Next due: ${formatDateShort(due)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onDeleteHealthLog(log.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete health log",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
