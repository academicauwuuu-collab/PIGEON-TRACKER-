package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.PigeonStatus
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricChipBox
import com.example.ui.components.NatureTopAppBar
import com.example.ui.components.RingNumberBadge
import com.example.ui.components.formatVelocity
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SkyBlueAccent
import com.example.ui.theme.SoftMintContainer
import java.util.Locale

private data class TopPerformerRow(
    val pigeon: PigeonEntity,
    val bestVelocity: Double,
    val avgVelocity: Double,
    val completedTosses: Int,
    val score: Double
)

@Composable
fun LoftPerformanceScreen(
    pigeons: List<PigeonEntity>,
    flights: List<FlightRecordEntity>,
    onStartTrainingClick: () -> Unit,
    onOpenPigeonDetail: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFlyers = remember(pigeons) {
        pigeons.count { it.status == PigeonStatus.RACING || it.status == PigeonStatus.YOUNG_BIRD }
    }
    val completedFlights = remember(flights) { flights.filter { !it.isInFlight && it.velocityMetersPerMin != null } }
    val loftAvgSpeed = remember(completedFlights) {
        val vels = completedFlights.mapNotNull { it.velocityMetersPerMin }
        if (vels.isNotEmpty()) vels.average() else null
    }
    val returnRatePct = remember(flights) {
        if (flights.isEmpty()) null else (flights.count { !it.isInFlight } * 100.0 / flights.size)
    }

    val topPerformers = remember(pigeons, completedFlights) {
        val byPid = completedFlights.groupBy { it.pigeonId }
        pigeons.mapNotNull { bird ->
            val list = byPid[bird.id].orEmpty()
            val vels = list.mapNotNull { it.velocityMetersPerMin }
            if (vels.isEmpty()) null else {
                val best = vels.maxOrNull() ?: 0.0
                val avg = vels.average()
                TopPerformerRow(
                    pigeon = bird,
                    bestVelocity = best,
                    avgVelocity = avg,
                    completedTosses = list.size,
                    score = best * 0.65 + avg * 0.35
                )
            }
        }.sortedByDescending { it.score }
    }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Loft Performance",
            subtitle = "Analytics computed from Trainings & Flights",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricChipBox("Active Flyers", activeFlyers.toString(), Modifier.weight(1f), ForestGreenPrimary)
                        MetricChipBox("Total Tosses", flights.size.toString(), Modifier.weight(1f), SkyBlueAccent)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricChipBox("Loft Avg Speed", formatVelocity(loftAvgSpeed), Modifier.weight(1f), ForestGreenPrimary)
                        MetricChipBox(
                            "Return Rate",
                            returnRatePct?.let { String.format(Locale.US, "%.0f%%", it) } ?: "—",
                            Modifier.weight(1f),
                            SkyBlueAccent
                        )
                    }
                }
            }

            item {
                Column {
                    Text(
                        text = "Top Performers",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = DarkForestHeading
                    )
                    Text(
                        text = "Sorted by best flight velocity & consistency",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (topPerformers.isEmpty()) {
                item {
                    EmptyLoftState(
                        icon = Icons.Rounded.Assessment,
                        title = "No Training Data Recorded",
                        subtitle = "Log completed training tosses or races to compute loft average velocity, return rate, and top performers.",
                        action = {
                            Button(onClick = onStartTrainingClick) { Text("Log Training Toss") }
                        }
                    )
                }
            } else {
                itemsIndexed(topPerformers, key = { _, row -> row.pigeon.id }) { index, row ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenPigeonDetail(row.pigeon.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GlassBorderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (index == 0) ForestGreenPrimary else SoftMintContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${index + 1}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (index == 0) Color.White else ForestGreenPrimary
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    RingNumberBadge(ringNumber = row.pigeon.ringNumber)
                                    Text(
                                        text = row.pigeon.name.ifBlank { row.pigeon.color },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                Text(
                                    text = "${row.completedTosses} tosses • Avg ${formatVelocity(row.avgVelocity)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatVelocity(row.bestVelocity),
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
                                color = ForestGreenPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
