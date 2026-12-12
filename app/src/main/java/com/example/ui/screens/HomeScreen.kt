package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.CalendarEventType
import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.PigeonNoteEntity
import com.example.data.preferences.LoftProfile
import com.example.ui.LoftSummary
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.GlassCard
import com.example.ui.components.LoadingBanner
import com.example.ui.components.ProBadge
import com.example.ui.components.formatDateShort
import com.example.ui.theme.AmberWarningBg
import com.example.ui.theme.AmberWarningBorder
import com.example.ui.theme.AmberWarningInk
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SkyBlueAccent
import com.example.ui.theme.SoftMintContainer
import java.util.Calendar

data class HomeFeatureTile(
    val id: String,
    val title: String,
    val keywords: String,
    val icon: ImageVector,
    val tint: Color
)

private val AllFeatureTiles = listOf(
    HomeFeatureTile("my_pigeons", "My Pigeons", "pigeons birds loft ring ibon", Icons.Rounded.Pets, ForestGreenPrimary),
    HomeFeatureTile("marketplace", "Marketplace", "buy sell auction benta palengke", Icons.Rounded.Storefront, Color(0xFF0D7C66)),
    HomeFeatureTile("loft_duels", "Loft Duel", "duel challenge 1v1 kalaban", Icons.Rounded.SportsKabaddi, Color(0xFFD97706)),
    HomeFeatureTile("friendly_races", "Friendly Races", "race club karera match", Icons.Rounded.EmojiEvents, Color(0xFF2C7FB8)),
    HomeFeatureTile("friends", "Friends", "fancier kaibigan network", Icons.Rounded.People, Color(0xFF4F46E5)),
    HomeFeatureTile("teams", "Teams", "racing team grupo", Icons.Rounded.Groups, Color(0xFF0F766E)),
    HomeFeatureTile("trainings", "Trainings", "toss flight lipad training", Icons.Rounded.FlightTakeoff, ForestGreenPrimary),
    HomeFeatureTile("pedigree", "Pedigree", "bloodline breeding tree lahi", Icons.Rounded.AccountTree, Color(0xFF6D28D9)),
    HomeFeatureTile("clocking", "Clocking Site", "clock timer arrival clocking", Icons.Rounded.Timer, Color(0xFF0284C7)),
    HomeFeatureTile("backup", "Backup", "json restore cloud sync export", Icons.Rounded.Backup, Color(0xFF2B8A78)),
    HomeFeatureTile("calculator", "Calculator", "speed velocity m/min calculator", Icons.Rounded.Calculate, Color(0xFF0369A1)),
    HomeFeatureTile("reports", "Reports", "pdf csv performance loft stats", Icons.Rounded.Assessment, Color(0xFF15803D))
)

private data class DailyVerse(val text: String, val ref: String)

private val DailyVerses = listOf(
    DailyVerse("But those who hope in the Lord will renew their strength. They will soar on wings like eagles.", "Isaiah 40:31"),
    DailyVerse("Commit to the Lord whatever you do, and he will establish your plans.", "Proverbs 16:3"),
    DailyVerse("Look at the birds of the air; your heavenly Father feeds them.", "Matthew 6:26"),
    DailyVerse("Be strong and courageous. Do not be afraid; the Lord your God is with you wherever you go.", "Joshua 1:9"),
    DailyVerse("The Lord is my shepherd, I lack nothing. He leads me beside quiet waters.", "Psalm 23:1-2"),
    DailyVerse("Let all that you do be done in love and patience.", "1 Corinthians 16:14"),
    DailyVerse("For I know the plans I have for you, plans to give you hope and a future.", "Jeremiah 29:11")
)

private data class ActivityItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timestampMillis: Long,
    val icon: ImageVector
)

@Composable
fun HomeScreen(
    loftProfile: LoftProfile,
    summary: LoftSummary,
    events: List<CalendarEventEntity>,
    notes: List<PigeonNoteEntity>,
    flights: List<FlightRecordEntity>,
    isLoading: Boolean,
    onOpenLoftProfile: () -> Unit,
    onOpenLoftGpsSetup: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenFeature: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var featureQuery by remember { mutableStateOf("") }
    var showAllFeatures by remember { mutableStateOf(false) }

    val now = System.currentTimeMillis()
    val thirtyDaysAhead = now + 30L * 24 * 60 * 60 * 1000L
    val next30DayEvents = remember(events, now) {
        events.filter { it.dateMillis in (now - 86_400_000L)..thirtyDaysAhead }
    }
    val upcomingHatchesAndEvents = remember(events, now) {
        events.count { it.dateMillis >= now - 86_400_000L || it.type == CalendarEventType.HATCH }
    }

    val verse = remember {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        DailyVerses[day % DailyVerses.size]
    }

    val displayedFeatures = remember(featureQuery, showAllFeatures) {
        val q = featureQuery.trim().lowercase()
        if (q.isEmpty()) {
            if (showAllFeatures) AllFeatureTiles else AllFeatureTiles.take(6)
        } else {
            AllFeatureTiles.filter {
                it.title.lowercase().contains(q) || it.keywords.lowercase().contains(q)
            }
        }
    }

    val recentActivity = remember(notes, events, flights) {
        val list = mutableListOf<ActivityItem>()
        notes.take(4).forEach { n ->
            list.add(
                ActivityItem(
                    id = "note_${n.id}",
                    title = "Note: ${n.title}",
                    subtitle = "${n.noteType.label}${if (n.pigeonRing.isNotBlank()) " • ${n.pigeonRing}" else ""}",
                    timestampMillis = n.dateMillis,
                    icon = Icons.Rounded.NoteAlt
                )
            )
        }
        events.take(4).forEach { e ->
            list.add(
                ActivityItem(
                    id = "evt_${e.id}",
                    title = "${e.type.label}: ${e.title}",
                    subtitle = "${formatDateShort(e.dateMillis)} • ${e.timeLabel}",
                    timestampMillis = e.createdAt,
                    icon = Icons.Rounded.CalendarMonth
                )
            )
        }
        flights.take(4).forEach { f ->
            list.add(
                ActivityItem(
                    id = "flt_${f.id}",
                    title = "${f.flightType.label}: ${f.eventName}",
                    subtitle = if (f.isInFlight) "In flight from ${f.releasePointName}" else "Clocked • ${f.releasePointName}",
                    timestampMillis = f.releaseTimeMillis,
                    icon = Icons.Rounded.FlightTakeoff
                )
            )
        }
        list.sortedByDescending { it.timestampMillis }.take(6)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isLoading) {
                item { LoadingBanner("Loading ...") }
            }

            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Good day, ${loftProfile.loftName}",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = DarkForestHeading,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            ProBadge(isProActive = loftProfile.isProActive)
                        }
                        Text(
                            text = "Track the loft with calm, useful detail.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = SoftMintContainer,
                        border = BorderStroke(1.dp, GlassBorderColor),
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(onClick = onOpenLoftProfile)
                            .testTag("home_profile_avatar")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Open Loft Profile",
                                tint = ForestGreenPrimary
                            )
                        }
                    }
                }
            }

            // Yellow GPS Setup Banner (hidden once GPS saved)
            if (!loftProfile.hasGps) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = AmberWarningBg,
                        border = BorderStroke(1.dp, AmberWarningBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOff,
                                contentDescription = null,
                                tint = AmberWarningInk,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "LOFT GPS SETUP NEEDED",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = AmberWarningInk
                                )
                                Text(
                                    text = "Set Up Loft Coordinates for race distances & marketplace radius.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AmberWarningInk
                                )
                            }
                            Button(
                                onClick = onOpenLoftGpsSetup,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmberWarningInk,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("home_set_gps_button")
                            ) {
                                Text("Set GPS", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Verse of the Day + Pigeon Mascot
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SoftMintContainer
                            ) {
                                Text(
                                    text = "VERSE OF THE DAY",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ForestGreenPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "\"${verse.text}\"",
                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                color = DarkForestHeading
                            )
                            Text(
                                text = "— ${verse.ref}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = ForestGreenPrimary
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.img_pigeon_mascot),
                            contentDescription = "Track My Pigeon mascot wearing cap and holding phone",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                }
            }

            // Loft Operations Overview (4 stat cards with progress bars)
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Loft Operations Overview",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DarkForestHeading
                        )
                        TextButton(onClick = { onOpenFeature("performance") }) {
                            Text("Performance")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OverviewStatCard(
                            label = "Total Pigeons",
                            value = summary.totalBirds,
                            progress = (summary.totalBirds / 50f).coerceIn(0.05f, 1f),
                            accent = ForestGreenPrimary,
                            onClick = { onOpenFeature("my_pigeons") },
                            modifier = Modifier.weight(1f)
                        )
                        OverviewStatCard(
                            label = "Trainings",
                            value = summary.totalFlights,
                            progress = (summary.totalFlights / 30f).coerceIn(0.05f, 1f),
                            accent = SkyBlueAccent,
                            onClick = { onOpenFeature("trainings") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OverviewStatCard(
                            label = "Upcoming",
                            value = upcomingHatchesAndEvents,
                            progress = (upcomingHatchesAndEvents / 15f).coerceIn(0.05f, 1f),
                            accent = Color(0xFF0D7C66),
                            onClick = onOpenCalendar,
                            modifier = Modifier.weight(1f)
                        )
                        OverviewStatCard(
                            label = "Schedules",
                            value = events.size,
                            progress = (events.size / 20f).coerceIn(0.05f, 1f),
                            accent = Color(0xFFD97706),
                            onClick = onOpenCalendar,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 30-day schedule row
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftMintContainer.copy(alpha = 0.6f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenCalendar)
                            .testTag("home_next_30_days_row")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = ForestGreenPrimary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "${next30DayEvents.size} Scheduled events for next 30 days",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DarkForestHeading
                                )
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ForestGreenPrimary)
                        }
                    }
                }
            }

            // Features & Menu (Search + Grid + More/Less)
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Features & Menu",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DarkForestHeading
                        )
                        if (featureQuery.isBlank()) {
                            TextButton(
                                onClick = { showAllFeatures = !showAllFeatures },
                                modifier = Modifier.testTag("home_features_more_less")
                            ) {
                                Text(if (showAllFeatures) "Less" else "More")
                                Icon(
                                    imageVector = if (showAllFeatures) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = featureQuery,
                        onValueChange = { featureQuery = it },
                        placeholder = {
                            Text(
                                "Maghanap ng feature (e.g. Clocking, Pigeons)...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (featureQuery.isNotEmpty()) {
                                IconButton(onClick = { featureQuery = "" }) {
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_feature_search")
                    )

                    if (displayedFeatures.isEmpty()) {
                        Text(
                            text = "Walang nakitang feature para sa \"$featureQuery\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        val rows = displayedFeatures.chunked(3)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { rowTiles ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowTiles.forEach { tile ->
                                        FeatureTileCard(
                                            tile = tile,
                                            onClick = { onOpenFeature(tile.id) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(3 - rowTiles.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Activity Timeline
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent activity",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DarkForestHeading
                        )
                        TextButton(onClick = onOpenCalendar) {
                            Text("View calendar")
                        }
                    }

                    if (recentActivity.isEmpty()) {
                        EmptyLoftState(
                            icon = Icons.Rounded.CalendarMonth,
                            title = "No recent activity yet",
                            subtitle = "Add a pigeon, schedule a loft event, write a note, or log a training toss to see updates here.",
                            action = {
                                Button(onClick = onOpenCalendar) {
                                    Text("Open Calendar")
                                }
                            }
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            recentActivity.forEach { act ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SoftMintContainer.copy(alpha = 0.35f))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(SoftMintContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = act.icon,
                                            contentDescription = null,
                                            tint = ForestGreenPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = act.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DarkForestHeading,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = act.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = formatDateShort(act.timestampMillis),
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

@Composable
private fun OverviewStatCard(
    label: String,
    value: Int,
    progress: Float,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, GlassBorderColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
            LinearProgressIndicator(
                progress = { if (value == 0) 0f else progress },
                color = accent,
                trackColor = SoftMintContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
        }
    }
}

@Composable
private fun FeatureTileCard(
    tile: HomeFeatureTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(92.dp)
            .clickable(onClick = onClick)
            .testTag("feature_tile_${tile.id}"),
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, GlassBorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tile.tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = tile.title,
                    tint = tile.tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = tile.title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = DarkForestHeading,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
