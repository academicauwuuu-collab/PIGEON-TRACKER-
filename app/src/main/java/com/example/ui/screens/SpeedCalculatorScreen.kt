package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricChipBox
import com.example.ui.components.NatureTopAppBar
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CrimsonErrorContainer
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SoftMintContainer
import java.util.Locale

@Composable
fun SpeedCalculatorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var distanceKmText by remember { mutableStateOf("100") }
    var hoursText by remember { mutableStateOf("1") }
    var minutesText by remember { mutableStateOf("25") }
    var secondsText by remember { mutableStateOf("0") }

    val distanceKm = distanceKmText.toDoubleOrNull()
    val hours = hoursText.toDoubleOrNull() ?: 0.0
    val minutes = minutesText.toDoubleOrNull() ?: 0.0
    val seconds = secondsText.toDoubleOrNull() ?: 0.0
    val totalMinutes = hours * 60.0 + minutes + (seconds / 60.0)

    val mPerMin = if (distanceKm != null && distanceKm > 0 && totalMinutes > 0) {
        (distanceKm * 1000.0) / totalMinutes
    } else null
    val mPerSec = mPerMin?.div(60.0)
    val kmPerHour = mPerMin?.times(0.06)

    val isStandardRange = mPerMin != null && mPerMin in 700.0..1400.0

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Speed Calculator",
            subtitle = "Official Fancier Velocity Calculator",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassCard {
                    Text("Flight Distance (km)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DarkForestHeading)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(50, 100, 200, 300).forEach { km ->
                            FilterChip(
                                selected = distanceKm == km.toDouble(),
                                onClick = { distanceKmText = km.toString() },
                                label = { Text("$km km") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = distanceKmText,
                        onValueChange = { distanceKmText = it },
                        label = { Text("Custom Distance (km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("calc_distance_input")
                    )

                    Text("Flight Duration (H : M : S)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DarkForestHeading)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hoursText,
                            onValueChange = { hoursText = it.filter { c -> c.isDigit() } },
                            label = { Text("Hours") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("calc_hours_input")
                        )
                        OutlinedTextField(
                            value = minutesText,
                            onValueChange = { minutesText = it.filter { c -> c.isDigit() } },
                            label = { Text("Minutes") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("calc_minutes_input")
                        )
                        OutlinedTextField(
                            value = secondsText,
                            onValueChange = { secondsText = it.filter { c -> c.isDigit() } },
                            label = { Text("Seconds") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("calc_seconds_input")
                        )
                    }
                }
            }

            item {
                val resultBg = when {
                    mPerMin == null -> SoftMintContainer
                    isStandardRange -> Color(0xFFD9F7E6)
                    else -> CrimsonErrorContainer
                }
                val resultInk = when {
                    mPerMin == null -> ForestGreenPrimary
                    isStandardRange -> EmeraldSuccess
                    else -> CrimsonError
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = resultBg,
                    border = BorderStroke(1.5.dp, resultInk)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (mPerMin == null) {
                                "Ready to Calculate"
                            } else if (isStandardRange) {
                                "Standard Racing Range (700–1400 m/min)"
                            } else {
                                "Outside Typical Range (<700 or >1400 m/min)"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = resultInk
                        )
                        Text(
                            text = mPerMin?.let { String.format(Locale.US, "%.2f m/min", it) } ?: "Enter distance & time",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = resultInk
                        )
                        if (mPerSec != null && kmPerHour != null) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MetricChipBox("Meters / sec", String.format(Locale.US, "%.2f m/s", mPerSec), Modifier.weight(1f), resultInk)
                                MetricChipBox("Speed (km/h)", String.format(Locale.US, "%.2f km/h", kmPerHour), Modifier.weight(1f), resultInk)
                            }
                        }
                    }
                }
            }

            item {
                GlassCard {
                    Text("Official Fancier Velocity Formula", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DarkForestHeading)
                    Text("Velocity (m/min) = Distance in Meters ÷ Flight Time in Minutes", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily), color = ForestGreenPrimary)
                    Text(
                        text = "Standard homing pigeon race velocities generally range between 700 and 1400 meters per minute depending on wind and terrain.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
