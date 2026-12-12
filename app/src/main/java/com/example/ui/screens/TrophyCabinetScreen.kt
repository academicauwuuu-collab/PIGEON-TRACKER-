package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.local.entity.TrophyAwardEntity
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.NatureTopAppBar
import com.example.ui.components.formatDateShort
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.SoftMintContainer
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun TrophyCabinetScreen(
    awards: List<TrophyAwardEntity>,
    onPersistPhoto: suspend (Uri) -> String?,
    onSaveAward: (TrophyAwardEntity) -> Unit,
    onDeleteAward: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Trophy Cabinet & Awards",
            subtitle = "${awards.size} recorded loft honors",
            onBack = onBack,
            trailing = {
                Button(onClick = { showAddDialog = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (awards.isEmpty()) {
                item {
                    EmptyLoftState(
                        icon = Icons.Rounded.EmojiEvents,
                        title = "No Trophies Recorded Yet",
                        subtitle = "Add race certificates, club medals, and championship accomplishments with photos.",
                        action = {
                            Button(onClick = { showAddDialog = true }) {
                                Text("Add First Trophy")
                            }
                        }
                    )
                }
            } else {
                items(awards, key = { it.id }) { award ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GlassBorderColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(8.dp), color = SoftMintContainer) {
                                    Text(
                                        text = award.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForestGreenPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteAward(award.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete award")
                                }
                            }
                            Text(award.title, style = MaterialTheme.typography.titleMedium, color = DarkForestHeading)
                            Text(
                                text = "${award.eventOrYear} • ${formatDateShort(award.dateMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!award.photoPath.isNullOrBlank() && File(award.photoPath).exists()) {
                                AsyncImage(
                                    model = File(award.photoPath),
                                    contentDescription = "Award photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                            if (award.notes.isNotBlank()) {
                                Text(award.notes, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        val scope = rememberCoroutineScope()
        var title by remember { mutableStateOf("") }
        var eventYear by remember { mutableStateOf("2026 Club Derby") }
        var category by remember { mutableStateOf("Medal") }
        var notes by remember { mutableStateOf("") }
        var photoPath by remember { mutableStateOf<String?>(null) }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                scope.launch {
                    val saved = onPersistPhoto(uri)
                    if (saved != null) photoPath = saved
                }
            }
        }

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add Trophy / Certificate", style = MaterialTheme.typography.titleLarge, color = DarkForestHeading)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Medal", "Certificate", "Trophy").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Award Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = eventYear, onValueChange = { eventYear = it }, label = { Text("Race / Event / Year") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes / Bird Ring #") }, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (photoPath == null) "Attach Photo / Certificate" else "Photo Attached")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            enabled = title.isNotBlank(),
                            onClick = {
                                onSaveAward(
                                    TrophyAwardEntity(
                                        title = title.trim(),
                                        eventOrYear = eventYear.trim(),
                                        category = category,
                                        photoPath = photoPath,
                                        notes = notes.trim()
                                    )
                                )
                                showAddDialog = false
                            }
                        ) { Text("Save") }
                    }
                }
            }
        }
    }
}
