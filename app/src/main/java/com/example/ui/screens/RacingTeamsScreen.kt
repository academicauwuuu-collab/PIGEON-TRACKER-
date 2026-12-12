package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.RacingTeamEntity
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricChipBox
import com.example.ui.components.NatureTopAppBar
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.SoftMintContainer

@Composable
fun RacingTeamsScreen(
    teams: List<RacingTeamEntity>,
    pigeons: List<PigeonEntity>,
    onSaveTeam: (RacingTeamEntity) -> Unit,
    onDeleteTeam: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pigeonsById = remember(pigeons) { pigeons.associateBy { it.id } }
    var showEditor by remember { mutableStateOf(false) }
    var editingTeam by remember { mutableStateOf<RacingTeamEntity?>(null) }

    val totalAssignedBirds = remember(teams) {
        teams.flatMap { it.pigeonIdsCsv.split(",").mapNotNull { s -> s.trim().toLongOrNull() } }.distinct().size
    }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Racing Teams",
            subtitle = "Organize North, South & Young Bird squads",
            onBack = onBack,
            trailing = {
                Button(
                    onClick = {
                        editingTeam = null
                        showEditor = true
                    },
                    modifier = Modifier.testTag("create_team_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Create Team")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricChipBox("Teams", teams.size.toString(), Modifier.weight(1f), ForestGreenPrimary)
                        MetricChipBox("Birds Assigned", totalAssignedBirds.toString(), Modifier.weight(1f), ForestGreenPrimary)
                    }
                }
            }

            if (teams.isEmpty()) {
                item {
                    EmptyLoftState(
                        icon = Icons.Rounded.Groups,
                        title = "No Racing Teams Yet",
                        subtitle = "Group your flyers into North Route, South Route, or Young Bird racing teams.",
                        action = {
                            Button(onClick = {
                                editingTeam = null
                                showEditor = true
                            }) { Text("Create First Team") }
                        }
                    )
                }
            } else {
                items(teams, key = { it.id }) { team ->
                    val memberIds = team.pigeonIdsCsv.split(",").mapNotNull { it.trim().toLongOrNull() }
                    val memberRings = memberIds.mapNotNull { pigeonsById[it]?.ringNumber }
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable {
                            editingTeam = team
                            showEditor = true
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GlassBorderColor)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(team.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DarkForestHeading)
                                    Surface(shape = RoundedCornerShape(8.dp), color = SoftMintContainer) {
                                        Text(team.routeOrCategory, style = MaterialTheme.typography.labelSmall, color = ForestGreenPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                                IconButton(onClick = { onDeleteTeam(team.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete team")
                                }
                            }
                            Text("${memberIds.size} pigeon(s) assigned", style = MaterialTheme.typography.labelMedium, color = ForestGreenPrimary)
                            if (memberRings.isNotEmpty()) {
                                Text(memberRings.joinToString(", "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (team.notes.isNotBlank()) {
                                Text(team.notes, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        TeamEditorDialog(
            initial = editingTeam,
            pigeons = pigeons,
            onDismiss = { showEditor = false },
            onSave = {
                onSaveTeam(it)
                showEditor = false
            }
        )
    }
}

@Composable
private fun TeamEditorDialog(
    initial: RacingTeamEntity?,
    pigeons: List<PigeonEntity>,
    onDismiss: () -> Unit,
    onSave: (RacingTeamEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var route by remember { mutableStateOf(initial?.routeOrCategory ?: "North Route") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var selectedIds by remember {
        mutableStateOf(
            initial?.pigeonIdsCsv?.split(",")?.mapNotNull { it.trim().toLongOrNull() }?.toSet() ?: emptySet()
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (initial == null) "Create Racing Team" else "Edit Racing Team", style = MaterialTheme.typography.titleLarge, color = DarkForestHeading)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Team Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = route, onValueChange = { route = it }, label = { Text("Route / Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
                Text("Select Pigeons (${selectedIds.size})", style = MaterialTheme.typography.labelLarge)
                if (pigeons.isEmpty()) {
                    Text("No pigeons registered in My Pigeons yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        pigeons.forEach { bird ->
                            val checked = selectedIds.contains(bird.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedIds = if (checked) selectedIds - bird.id else selectedIds + bird.id
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = checked, onCheckedChange = {
                                    selectedIds = if (checked) selectedIds - bird.id else selectedIds + bird.id
                                })
                                Text("${bird.ringNumber} ${if (bird.name.isNotBlank()) "• ${bird.name}" else ""}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        enabled = name.isNotBlank(),
                        onClick = {
                            onSave(
                                RacingTeamEntity(
                                    id = initial?.id ?: 0L,
                                    name = name.trim(),
                                    routeOrCategory = route.trim().ifBlank { "Open" },
                                    pigeonIdsCsv = selectedIds.joinToString(","),
                                    notes = notes.trim(),
                                    createdAt = initial?.createdAt ?: System.currentTimeMillis()
                                )
                            )
                        }
                    ) { Text("Save Team") }
                }
            }
        }
    }
}
