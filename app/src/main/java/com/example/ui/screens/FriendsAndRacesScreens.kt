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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.window.Dialog
import com.example.data.local.entity.FriendEntity
import com.example.data.local.entity.FriendStatus
import com.example.data.local.entity.FriendlyRaceEntity
import com.example.data.local.entity.MatchStatus
import com.example.data.local.entity.PigeonEntity
import com.example.data.preferences.LoftProfile
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.GlassCard
import com.example.ui.components.NatureTopAppBar
import com.example.ui.components.RingNumberBadge
import com.example.ui.components.formatDateShort
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SoftMintContainer

@Composable
fun FriendsScreen(
    friends: List<FriendEntity>,
    onAddFriend: (name: String, username: String, loftName: String, city: String) -> Unit,
    onUpdateFriendStatus: (FriendEntity, FriendStatus) -> Unit,
    onRemoveFriend: (Long) -> Unit,
    onOpenFriendlyRaces: () -> Unit,
    onOpenLoftDuels: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableIntStateOf(0) } // 0 = My Friends, 1 = Requests
    var showAddDialog by remember { mutableStateOf(false) }

    val acceptedFriends = remember(friends, query) {
        val q = query.trim().lowercase()
        friends.filter { it.status == FriendStatus.FRIEND }.filter {
            q.isEmpty() || it.name.lowercase().contains(q) || it.username.lowercase().contains(q) || it.loftName.lowercase().contains(q)
        }
    }
    val requestList = remember(friends, query) {
        val q = query.trim().lowercase()
        friends.filter { it.status != FriendStatus.FRIEND }.filter {
            q.isEmpty() || it.name.lowercase().contains(q) || it.username.lowercase().contains(q)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Friends & Fanciers",
            subtitle = "Connect with local racing lofts",
            onBack = onBack,
            trailing = {
                Button(onClick = { showAddDialog = true }, modifier = Modifier.testTag("add_friend_button")) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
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
                    placeholder = { Text("Search fancier name, tmp@ username, or loft...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("My Friends (${acceptedFriends.size})") }
                    SegmentedButton(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("Requests (${requestList.size})") }
                }
            }

            item {
                GlassCard(containerColor = SoftMintContainer.copy(alpha = 0.7f)) {
                    Text("Fancier Duels & Friendly Races", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DarkForestHeading)
                    Text("Challenge connected friends in 1v1 Loft Duels or multi-loft Friendly Races.", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenLoftDuels, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.SportsKabaddi, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Loft Duels")
                        }
                        Button(onClick = onOpenFriendlyRaces, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Friendly Races")
                        }
                    }
                }
            }

            val shown = if (tab == 0) acceptedFriends else requestList
            if (shown.isEmpty()) {
                item {
                    EmptyLoftState(
                        icon = Icons.Rounded.People,
                        title = if (tab == 0) "Start Your Fancier Network" else "No Pending Requests",
                        subtitle = "Add fellow fanciers by name and tmp@ username to invite them to Loft Duels and Friendly Races.",
                        action = {
                            Button(onClick = { showAddDialog = true }) { Text("Add Fancier Friend") }
                        }
                    )
                }
            } else {
                items(shown, key = { it.id }) { fr ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GlassBorderColor)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(fr.name, style = MaterialTheme.typography.titleMedium, color = DarkForestHeading)
                                Text("${fr.username} • ${fr.loftName}", style = MaterialTheme.typography.bodySmall, color = ForestGreenPrimary)
                                if (fr.city.isNotBlank()) Text(fr.city, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (fr.status == FriendStatus.INCOMING_REQUEST) {
                                    IconButton(onClick = { onUpdateFriendStatus(fr, FriendStatus.FRIEND) }) {
                                        Icon(Icons.Rounded.Check, contentDescription = "Accept friend", tint = ForestGreenPrimary)
                                    }
                                }
                                IconButton(onClick = { onRemoveFriend(fr.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove friend")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var loftName by remember { mutableStateOf("") }
        var city by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showAddDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add Fancier Friend", style = MaterialTheme.typography.titleLarge, color = DarkForestHeading)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Fancier Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username *") }, prefix = { Text("tmp@") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = loftName, onValueChange = { loftName = it }, label = { Text("Loft Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = {
                            onAddFriend(name, username, loftName, city)
                            showAddDialog = false
                        }) { Text("Connect") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendlyRacesScreen(
    races: List<FriendlyRaceEntity>,
    pigeons: List<PigeonEntity>,
    loftProfile: LoftProfile,
    onSaveRace: (FriendlyRaceEntity) -> Unit,
    onJoinByCode: (code: String, fancierLabel: String, birdRing: String) -> Unit,
    onDeleteRace: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var statusFilter by remember { mutableStateOf<MatchStatus?>(null) }
    var dateBucket by remember { mutableStateOf("All") } // All, Today, Upcoming, Past, Picked
    var pickedDateMillis by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }

    val now = System.currentTimeMillis()
    val filtered = remember(races, statusFilter, dateBucket, pickedDateMillis) {
        races.filter { r ->
            val matchStatus = statusFilter == null || r.status == statusFilter
            val matchDate = when (dateBucket) {
                "Today" -> isSameCalDay(r.dateMillis, now)
                "Upcoming" -> r.dateMillis > now
                "Past" -> r.dateMillis < now - 86_400_000L
                "Picked" -> pickedDateMillis == null || isSameCalDay(r.dateMillis, pickedDateMillis!!)
                else -> true
            }
            matchStatus && matchDate
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Friendly Races",
            subtitle = "Multi-loft matches with join codes",
            onBack = onBack,
            trailing = {
                OutlinedButton(onClick = { showJoinDialog = true }) {
                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Join")
                }
                Button(onClick = { showCreateDialog = true }, modifier = Modifier.testTag("create_friendly_race_button")) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Match")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("ALL (${races.size})") })
                    FilterChip(
                        selected = statusFilter == MatchStatus.ACTIVE,
                        onClick = { statusFilter = MatchStatus.ACTIVE },
                        label = { Text("ACTIVE (${races.count { it.status == MatchStatus.ACTIVE }})") }
                    )
                    FilterChip(
                        selected = statusFilter == MatchStatus.COMPLETED,
                        onClick = { statusFilter = MatchStatus.COMPLETED },
                        label = { Text("COMPLETED (${races.count { it.status == MatchStatus.COMPLETED }})") }
                    )
                }
            }
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Today", "Upcoming", "Past").forEach { b ->
                        FilterChip(selected = dateBucket == b, onClick = { dateBucket = b }, label = { Text(b) })
                    }
                    FilterChip(
                        selected = dateBucket == "Picked",
                        onClick = { showDatePicker = true },
                        leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(pickedDateMillis?.let { formatDateShort(it) } ?: "Pick Date") }
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyLoftState(
                        icon = Icons.Rounded.EmojiEvents,
                        title = "No Matches Yet",
                        subtitle = "Create a Friendly Race to generate a shareable join code, or join a friend's match via code.",
                        action = {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { showJoinDialog = true }) { Text("Join via Code") }
                                Button(onClick = { showCreateDialog = true }) { Text("Create Match") }
                            }
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { race ->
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
                                    RingNumberBadge(ringNumber = race.joinCode)
                                    Surface(shape = RoundedCornerShape(999.dp), color = SoftMintContainer) {
                                        Text(race.status.label, style = MaterialTheme.typography.labelSmall, color = ForestGreenPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                                IconButton(onClick = { onDeleteRace(race.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete match")
                                }
                            }
                            Text(race.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DarkForestHeading)
                            Text(
                                text = "${race.releasePoint.ifBlank { "Open Release" }} • ${race.distanceKm} km • ${race.pigeonsPerFancier} birds/fancier • ${formatDateShort(race.dateMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (race.entriesJson != "[]" && race.entriesJson.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(12.dp), color = SoftMintContainer.copy(alpha = 0.5f)) {
                                    Text(
                                        text = "Lobby Entries:\n${race.entriesJson}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        modifier = Modifier.fillMaxWidth().padding(10.dp)
                                    )
                                }
                            }
                            if (race.status == MatchStatus.ACTIVE) {
                                Button(
                                    onClick = { onSaveRace(race.copy(status = MatchStatus.COMPLETED)) },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Finalize Match Results") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = pickedDateMillis ?: now)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickedDateMillis = state.selectedDateMillis
                    dateBucket = "Picked"
                    showDatePicker = false
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var releasePoint by remember { mutableStateOf("") }
        var distanceText by remember { mutableStateOf("120") }
        var birdsLimitText by remember { mutableStateOf("3") }
        var rules by remember { mutableStateOf("Standard club velocity m/min") }
        val code = remember { "RACE-${(1000..9999).random()}" }

        Dialog(onDismissRequest = { showCreateDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Create Friendly Race", style = MaterialTheme.typography.titleLarge, color = DarkForestHeading)
                    Text("Join Code: $code", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily), color = ForestGreenPrimary)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Race Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = releasePoint, onValueChange = { releasePoint = it }, label = { Text("Release Point") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = distanceText, onValueChange = { distanceText = it }, label = { Text("Distance (km)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = birdsLimitText, onValueChange = { birdsLimitText = it.filter { c -> c.isDigit() } }, label = { Text("Birds/Loft") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = rules, onValueChange = { rules = it }, label = { Text("Rules") }, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            enabled = title.isNotBlank(),
                            onClick = {
                                val firstBird = pigeons.firstOrNull()?.ringNumber ?: "HOST-BIRD"
                                onSaveRace(
                                    FriendlyRaceEntity(
                                        title = title.trim(),
                                        joinCode = code,
                                        dateMillis = System.currentTimeMillis(),
                                        pigeonsPerFancier = birdsLimitText.toIntOrNull() ?: 3,
                                        releasePoint = releasePoint.trim(),
                                        distanceKm = distanceText.toDoubleOrNull() ?: 100.0,
                                        rules = rules.trim(),
                                        entriesJson = "${loftProfile.loftName} • $firstBird • Ready"
                                    )
                                )
                                showCreateDialog = false
                            }
                        ) { Text("Create Match") }
                    }
                }
            }
        }
    }

    if (showJoinDialog) {
        var joinCode by remember { mutableStateOf("") }
        var ringInput by remember { mutableStateOf(pigeons.firstOrNull()?.ringNumber ?: "") }
        Dialog(onDismissRequest = { showJoinDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Join Match via Code", style = MaterialTheme.typography.titleLarge, color = DarkForestHeading)
                    OutlinedTextField(value = joinCode, onValueChange = { joinCode = it.uppercase() }, label = { Text("Match Join Code *") }, placeholder = { Text("e.g. RACE-4821") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = ringInput, onValueChange = { ringInput = it.uppercase() }, label = { Text("Your Pigeon Ring #") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showJoinDialog = false }) { Text("Cancel") }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            enabled = joinCode.isNotBlank(),
                            onClick = {
                                onJoinByCode(joinCode, loftProfile.loftName, ringInput.ifBlank { "ENTRY-BIRD" })
                                showJoinDialog = false
                            }
                        ) { Text("Join") }
                    }
                }
            }
        }
    }
}

private fun isSameCalDay(a: Long, b: Long): Boolean {
    val ca = java.util.Calendar.getInstance().apply { timeInMillis = a }
    val cb = java.util.Calendar.getInstance().apply { timeInMillis = b }
    return ca.get(java.util.Calendar.YEAR) == cb.get(java.util.Calendar.YEAR) &&
        ca.get(java.util.Calendar.DAY_OF_YEAR) == cb.get(java.util.Calendar.DAY_OF_YEAR)
}
