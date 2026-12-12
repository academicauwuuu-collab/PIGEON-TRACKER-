package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entity.FriendEntity
import com.example.data.local.entity.FriendStatus
import com.example.data.local.entity.LoftDuelEntity
import com.example.data.local.entity.MatchStatus
import com.example.data.local.entity.PigeonEntity
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.GlassCard
import com.example.ui.components.NatureTopAppBar
import com.example.ui.components.RingNumberBadge
import com.example.ui.components.formatDateShort
import com.example.ui.components.formatDateTime
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.SoftMintContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoftDuelsScreen(
    duels: List<LoftDuelEntity>,
    friends: List<FriendEntity>,
    pigeons: List<PigeonEntity>,
    onSaveDuel: (LoftDuelEntity) -> Unit,
    onClockDuelArrival: (LoftDuelEntity, Boolean, String) -> Unit,
    onDeleteDuel: (Long) -> Unit,
    onOpenFriends: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var dateBucket by remember { mutableStateOf("All") } // All, Today, Tomorrow, Picked
    var pickedDate by remember { mutableStateOf<Long?>(null) }
    var statusFilter by remember { mutableStateOf<MatchStatus?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val acceptedFriends = remember(friends) { friends.filter { it.status == FriendStatus.FRIEND } }
    val now = System.currentTimeMillis()
    val tomorrow = now + 86_400_000L

    val filtered = remember(duels, query, dateBucket, pickedDate, statusFilter) {
        val q = query.trim().lowercase()
        duels.filter { d ->
            val mQ = q.isEmpty() || d.title.lowercase().contains(q) || d.opponentName.lowercase().contains(q) || d.myPigeonRing.lowercase().contains(q)
            val mS = statusFilter == null || d.status == statusFilter
            val mD = when (dateBucket) {
                "Today" -> sameDay(d.duelDateMillis, now)
                "Tomorrow" -> sameDay(d.duelDateMillis, tomorrow)
                "Picked" -> pickedDate == null || sameDay(d.duelDateMillis, pickedDate!!)
                else -> true
            }
            mQ && mS && mD
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Loft Duels",
            subtitle = "${duels.size} 1v1 loft challenge(s)",
            onBack = onBack,
            trailing = {
                Button(onClick = { showCreateDialog = true }, modifier = Modifier.testTag("start_new_duel_button")) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Start New Duel")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search duel title, opponent, ring #...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Today", "Tomorrow").forEach { b ->
                        FilterChip(selected = dateBucket == b, onClick = { dateBucket = b }, label = { Text(b) })
                    }
                    FilterChip(
                        selected = dateBucket == "Picked",
                        onClick = { showDatePicker = true },
                        leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(pickedDate?.let { formatDateShort(it) } ?: "Pick Date") }
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("ALL") })
                    FilterChip(selected = statusFilter == MatchStatus.ACTIVE, onClick = { statusFilter = MatchStatus.ACTIVE }, label = { Text("ACTIVE") })
                    FilterChip(selected = statusFilter == MatchStatus.COMPLETED, onClick = { statusFilter = MatchStatus.COMPLETED }, label = { Text("COMPLETED") })
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyLoftState(
                        icon = Icons.Rounded.SportsKabaddi,
                        title = "No Loft Duels Found",
                        subtitle = "Challenge a connected fancier friend to a head-to-head pigeon duel.",
                        action = {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (dateBucket != "All" || statusFilter != null || query.isNotBlank()) {
                                    OutlinedButton(onClick = {
                                        dateBucket = "All"
                                        statusFilter = null
                                        query = ""
                                    }) { Text("View All Dates") }
                                }
                                Button(onClick = { showCreateDialog = true }) { Text("Start New Duel") }
                            }
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { duel ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GlassBorderColor)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    RingNumberBadge(ringNumber = duel.myPigeonRing)
                                    Text("vs ${duel.opponentName}", style = MaterialTheme.typography.titleMedium, color = DarkForestHeading)
                                }
                                IconButton(onClick = { onDeleteDuel(duel.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete duel")
                                }
                            }
                            Text("${duel.title} • ${duel.opponentLoft} • ${formatDateShort(duel.duelDateMillis)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            duel.myArrivalMillis?.let {
                                Text("My Bird Clocked: ${formatDateTime(it)}", style = MaterialTheme.typography.labelSmall, color = ForestGreenPrimary)
                            }
                            duel.opponentArrivalMillis?.let {
                                Text("Opponent Clocked: ${formatDateTime(it)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            if (duel.winner.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(10.dp), color = SoftMintContainer) {
                                    Text("Winner: ${duel.winner}", style = MaterialTheme.typography.labelLarge, color = ForestGreenPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onClockDuelArrival(duel, false, "") },
                                        enabled = duel.myArrivalMillis == null,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.FlightLand, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Clock Mine")
                                    }
                                    OutlinedButton(
                                        onClick = { onClockDuelArrival(duel, true, "") },
                                        enabled = duel.opponentArrivalMillis == null,
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Clock Opponent") }
                                }
                            }
                        }
                    }
                }
            }

            // How Loft Duels Work (3-step info box)
            item {
                GlassCard(containerColor = SoftMintContainer.copy(alpha = 0.55f)) {
                    Text("How Loft Duels Work", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DarkForestHeading)
                    Text("1. Pick a Friend Opponent from your connected fanciers.", style = MaterialTheme.typography.bodySmall)
                    Text("2. Select 1 Pigeon from your loft and choose the duel date.", style = MaterialTheme.typography.bodySmall)
                    Text("3. Clock arrivals directly in the duel card to determine the winner.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = pickedDate ?: now)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickedDate = state.selectedDateMillis
                    dateBucket = "Picked"
                    showDatePicker = false
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        var selectedFriend by remember { mutableStateOf(acceptedFriends.firstOrNull()) }
        var selectedBird by remember { mutableStateOf(pigeons.firstOrNull()) }
        var dateOption by remember { mutableStateOf("Today") }

        Dialog(onDismissRequest = { showCreateDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Start New Loft Duel", style = MaterialTheme.typography.titleLarge, color = DarkForestHeading)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Duel Title *") }, placeholder = { Text("e.g. 200km North Challenge") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Text("1. Select Opponent", style = MaterialTheme.typography.labelLarge)
                    if (acceptedFriends.isEmpty()) {
                        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFFF5CC), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("No friends found. Add friends first!", style = MaterialTheme.typography.bodySmall)
                                OutlinedButton(onClick = {
                                    showCreateDialog = false
                                    onOpenFriends()
                                }) { Text("Go to Friends") }
                            }
                        }
                    } else {
                        Column(modifier = Modifier.heightIn(max = 120.dp).verticalScroll(rememberScrollState())) {
                            acceptedFriends.forEach { fr ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { selectedFriend = fr },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = selectedFriend?.id == fr.id, onClick = { selectedFriend = fr })
                                    Text("${fr.name} (${fr.loftName})", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    Text("2. Select 1 Pigeon", style = MaterialTheme.typography.labelLarge)
                    if (pigeons.isEmpty()) {
                        Text("Register a pigeon in My Pigeons first.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        Column(modifier = Modifier.heightIn(max = 120.dp).verticalScroll(rememberScrollState())) {
                            pigeons.forEach { bird ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { selectedBird = bird },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = selectedBird?.id == bird.id, onClick = { selectedBird = bird })
                                    Text("${bird.ringNumber} ${if (bird.name.isNotBlank()) "• ${bird.name}" else ""}", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = dateOption == "Today", onClick = { dateOption = "Today" }, label = { Text("Today") })
                        FilterChip(selected = dateOption == "Tomorrow", onClick = { dateOption = "Tomorrow" }, label = { Text("Tomorrow") })
                    }
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes / Stakes") }, modifier = Modifier.fillMaxWidth())

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            enabled = title.isNotBlank() && selectedFriend != null && selectedBird != null,
                            onClick = {
                                val f = selectedFriend!!
                                val b = selectedBird!!
                                onSaveDuel(
                                    LoftDuelEntity(
                                        title = title.trim(),
                                        opponentName = f.name,
                                        opponentLoft = f.loftName,
                                        myPigeonId = b.id,
                                        myPigeonRing = b.ringNumber,
                                        duelDateMillis = if (dateOption == "Tomorrow") tomorrow else now,
                                        notes = notes.trim()
                                    )
                                )
                                showCreateDialog = false
                            }
                        ) { Text("Start Duel") }
                    }
                }
            }
        }
    }
}

private fun sameDay(a: Long, b: Long): Boolean {
    val ca = java.util.Calendar.getInstance().apply { timeInMillis = a }
    val cb = java.util.Calendar.getInstance().apply { timeInMillis = b }
    return ca.get(java.util.Calendar.YEAR) == cb.get(java.util.Calendar.YEAR) &&
        ca.get(java.util.Calendar.DAY_OF_YEAR) == cb.get(java.util.Calendar.DAY_OF_YEAR)
}
