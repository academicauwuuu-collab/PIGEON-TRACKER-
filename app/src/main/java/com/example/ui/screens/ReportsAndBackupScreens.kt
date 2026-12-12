package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import com.example.data.export.PdfAndReportHelper
import com.example.data.local.entity.BugReportEntity
import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.MarketplaceListingEntity
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.PromoCodeEntity
import com.example.data.preferences.LoftProfile
import com.example.ui.LoftSummary
import com.example.ui.components.GlassCard
import com.example.ui.components.NatureTopAppBar
import com.example.ui.components.formatDateTime
import com.example.ui.components.formatVelocity
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun ReportsScreen(
    loftProfile: LoftProfile,
    summary: LoftSummary,
    pigeons: List<PigeonEntity>,
    flights: List<FlightRecordEntity>,
    listings: List<MarketplaceListingEntity>,
    onGenerateFlightsCsv: suspend () -> String,
    onNotifySuccess: (String) -> Unit,
    onNotifyError: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val csv = onGenerateFlightsCsv()
                runCatching { context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) } }
                    .onSuccess { onNotifySuccess("Exported CSV report") }
                    .onFailure { onNotifyError("Failed to export CSV") }
            }
        }
    }

    fun exportAndSharePdf(fileName: String, title: String, lines: List<String>, shareNow: Boolean) {
        val pdf = PdfAndReportHelper.generateTextReportPdf(context, fileName, title, loftProfile, lines)
        if (shareNow) {
            PdfAndReportHelper.shareFile(context, pdf, "application/pdf", title)
        } else {
            onNotifySuccess("Saved PDF: ${pdf.name}")
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Reports & Exports",
            subtitle = "Includes Loft Name & GPS Coordinates in header",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ReportCardItem(
                    title = "1. Loft Performance Report",
                    subtitle = "${summary.totalBirds} birds • Avg ${formatVelocity(summary.avgVelocityMPerMin)} • Best ${formatVelocity(summary.bestVelocityMPerMin)}",
                    onSavePdf = {
                        exportAndSharePdf(
                            "loft_performance_report.pdf",
                            "Loft Performance Summary",
                            listOf(
                                "Total Registered Pigeons: ${summary.totalBirds}",
                                "Active Racers: ${summary.racingCount}",
                                "Breeders: ${summary.breedingCount} | Young Birds: ${summary.youngBirdCount}",
                                "Total Flights Logged: ${summary.totalFlights}",
                                "Cumulative Distance: ${String.format(Locale.US, "%.2f km", summary.totalDistanceKm)}",
                                "Loft Avg Speed: ${formatVelocity(summary.avgVelocityMPerMin)}",
                                "Best Velocity: ${formatVelocity(summary.bestVelocityMPerMin)}"
                            ),
                            false
                        )
                    },
                    onSharePdf = {
                        exportAndSharePdf(
                            "loft_performance_report.pdf",
                            "Loft Performance Summary",
                            listOf(
                                "Total Pigeons: ${summary.totalBirds}",
                                "Total Flights: ${summary.totalFlights}",
                                "Loft Avg Speed: ${formatVelocity(summary.avgVelocityMPerMin)}",
                                "Best Velocity: ${formatVelocity(summary.bestVelocityMPerMin)}"
                            ),
                            true
                        )
                    }
                )
            }

            item {
                ReportCardItem(
                    title = "2. Pigeon Roster Report",
                    subtitle = "${pigeons.size} registered birds with ring #, sex, strain & status",
                    onSavePdf = {
                        val lines = if (pigeons.isEmpty()) listOf("No pigeons registered.") else pigeons.map {
                            "${it.ringNumber} | ${it.name.ifBlank { it.color }} | ${it.sex.label} | ${it.strain.ifBlank { "—" }} | ${it.status.label}"
                        }
                        exportAndSharePdf("pigeon_roster.pdf", "Pigeon Roster Report", lines, false)
                    },
                    onSharePdf = {
                        val lines = if (pigeons.isEmpty()) listOf("No pigeons registered.") else pigeons.map {
                            "${it.ringNumber} | ${it.name.ifBlank { it.color }} | ${it.sex.label} | ${it.status.label}"
                        }
                        exportAndSharePdf("pigeon_roster.pdf", "Pigeon Roster Report", lines, true)
                    }
                )
            }

            item {
                ReportCardItem(
                    title = "3. Training & Race Results",
                    subtitle = "${flights.size} recorded tosses & races (PDF or CSV spreadsheet)",
                    onSavePdf = {
                        val byId = pigeons.associateBy { it.id }
                        val lines = if (flights.isEmpty()) listOf("No flights logged.") else flights.map { f ->
                            val r = byId[f.pigeonId]?.ringNumber ?: "#${f.pigeonId}"
                            "$r | ${f.eventName} | ${String.format(Locale.US, "%.1f km", f.distanceKm)} | ${formatVelocity(f.velocityMetersPerMin)}"
                        }
                        exportAndSharePdf("training_race_results.pdf", "Training & Race Results", lines, false)
                    },
                    onSharePdf = { exportCsvLauncher.launch("ipigeon_training_results.csv") },
                    shareLabel = "Export CSV"
                )
            }

            item {
                ReportCardItem(
                    title = "4. Loft Pedigree & Sales Summary",
                    subtitle = "${listings.size} marketplace listings & bloodline records",
                    onSavePdf = {
                        val lines = buildList {
                            add("=== MARKETPLACE SUMMARY (${listings.size} listings) ===")
                            listings.forEach {
                                add("${it.ringNumber} (${it.birdName.ifBlank { it.color }}) • PHP ${String.format(Locale.US, "%,.0f", it.pricePhp)} • ${if (it.isSold) "SOLD" else it.saleType.label}")
                            }
                            add("")
                            add("=== PEDIGREE LINEAGE (${pigeons.size} birds) ===")
                            pigeons.forEach {
                                add("${it.ringNumber} -> Sire: ${it.sireRing.ifBlank { "—" }} | Dam: ${it.damRing.ifBlank { "—" }}")
                            }
                        }
                        exportAndSharePdf("pedigree_sales_report.pdf", "Pedigree & Sales Report", lines, false)
                    },
                    onSharePdf = {
                        val lines = pigeons.map { "${it.ringNumber} -> Sire: ${it.sireRing.ifBlank { "—" }} | Dam: ${it.damRing.ifBlank { "—" }}" }
                        exportAndSharePdf("pedigree_sales_report.pdf", "Pedigree & Sales Report", lines.ifEmpty { listOf("No records yet.") }, true)
                    }
                )
            }
        }
    }
}

@Composable
private fun ReportCardItem(
    title: String,
    subtitle: String,
    onSavePdf: () -> Unit,
    onSharePdf: () -> Unit,
    shareLabel: String = "Share PDF"
) {
    GlassCard {
        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DarkForestHeading)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSavePdf, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Generate PDF")
            }
            OutlinedButton(onClick = onSharePdf, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(shareLabel)
            }
        }
    }
}

@Composable
fun BackupAndSyncScreen(
    loftProfile: LoftProfile,
    summary: LoftSummary,
    onSyncNow: () -> Unit,
    onGenerateBackupJson: suspend () -> String,
    onGenerateFlightsCsv: suspend () -> String,
    onImportBackupJson: (String) -> Unit,
    onRecordBackupTimestamp: () -> Unit,
    onNotifySuccess: (String) -> Unit,
    onNotifyError: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onGenerateBackupJson()
                runCatching { context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) } }
                    .onSuccess {
                        onRecordBackupTimestamp()
                        onNotifySuccess("Full JSON backup saved")
                    }
                    .onFailure { onNotifyError("Failed to save JSON backup") }
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val csv = onGenerateFlightsCsv()
                runCatching { context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) } }
                    .onSuccess { onNotifySuccess("Flights CSV exported") }
                    .onFailure { onNotifyError("Failed to write CSV") }
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = runCatching { context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } }.getOrNull()
                if (text != null) onImportBackupJson(text) else onNotifyError("Could not read backup file")
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Backup & Cloud Sync",
            subtitle = "Offline Room vault • ${summary.totalRecordsCount} records",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = ForestGreenPrimary)
                        Text("Sync & Backup Status", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DarkForestHeading)
                    }
                    Text(
                        text = "Last Cloud/Vault Sync: ${loftProfile.lastSyncMillis?.let { formatDateTime(it) } ?: "Not synced yet"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Last JSON Backup: ${loftProfile.lastBackupMillis?.let { formatDateTime(it) } ?: "Not exported yet"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = onSyncNow,
                        modifier = Modifier.fillMaxWidth().testTag("backup_sync_now_button")
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sync Loft Vault Now")
                    }
                }
            }

            item {
                GlassCard {
                    Text("Full JSON Export & Restore", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DarkForestHeading)
                    Text(
                        text = "Exports pigeons, flights, pedigrees, breeding pairs, health logs, calendar events, notes, teams, friends, duels & marketplace listings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { exportJsonLauncher.launch("ipigeon_full_backup.json") },
                        modifier = Modifier.fillMaxWidth().testTag("export_json_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Download Full JSON Backup")
                    }
                    OutlinedButton(
                        onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.fillMaxWidth().testTag("import_json_button")
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Restore from JSON File")
                    }
                    OutlinedButton(
                        onClick = { exportCsvLauncher.launch("ipigeon_flights.csv") },
                        modifier = Modifier.fillMaxWidth().testTag("export_csv_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Export Flights CSV")
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerProAdminScreen(
    loftProfile: LoftProfile,
    promoCodes: List<PromoCodeEntity>,
    bugReports: List<BugReportEntity>,
    onSetPremiumMode: (String) -> Unit,
    onGenerateCode: (String) -> Unit,
    onToggleRevokeCode: (PromoCodeEntity) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var customCode by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Owner PRO Code Manager",
            subtitle = "PREMIUM_MODE & unlock code control",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard {
                    Text("PRO Access Mode", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DarkForestHeading)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = loftProfile.premiumMode == "all_free",
                            onClick = { onSetPremiumMode("all_free") },
                            label = { Text("All Free (all_free)") }
                        )
                        FilterChip(
                            selected = loftProfile.premiumMode == "code",
                            onClick = { onSetPremiumMode("code") },
                            label = { Text("Require Code (code)") }
                        )
                    }
                    OutlinedTextField(
                        value = customCode,
                        onValueChange = { customCode = it.uppercase() },
                        label = { Text("Custom PRO Code (blank = auto)") },
                        placeholder = { Text("e.g. TMP-LOFT-2026") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(onClick = {
                        onGenerateCode(customCode)
                        customCode = ""
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generate Unlock Code")
                    }
                }
            }

            items(promoCodes, key = { it.id }) { promo ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GlassBorderColor)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(promo.code, style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold), color = ForestGreenPrimary)
                            Text(
                                text = when {
                                    promo.isRevoked -> "Revoked"
                                    promo.redeemedBy.isNotBlank() -> "Redeemed by ${promo.redeemedBy}"
                                    else -> "Available"
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        OutlinedButton(onClick = { onToggleRevokeCode(promo) }) {
                            Text(if (promo.isRevoked) "Restore" else "Revoke")
                        }
                    }
                }
            }

            if (bugReports.isNotEmpty()) {
                item {
                    Text("Submitted Bug Reports & Feedback (${bugReports.size})", style = MaterialTheme.typography.titleMedium, color = DarkForestHeading)
                }
                items(bugReports, key = { "bug_${it.id}" }) { br ->
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, GlassBorderColor)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("[${br.category}] ${br.title}", style = MaterialTheme.typography.titleSmall, color = DarkForestHeading)
                            Text(br.description, style = MaterialTheme.typography.bodySmall)
                            Text(formatDateTime(br.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
