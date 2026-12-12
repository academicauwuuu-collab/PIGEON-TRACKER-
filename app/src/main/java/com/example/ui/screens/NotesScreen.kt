package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.PigeonNoteEntity
import com.example.data.local.entity.PigeonNoteType
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.RingNumberBadge
import com.example.ui.components.formatDateShort
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.SoftMintContainer
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesScreen(
    notes: List<PigeonNoteEntity>,
    pigeons: List<PigeonEntity>,
    onPersistPhoto: suspend (Uri) -> String?,
    onCreateCameraUri: () -> Uri,
    onSaveNote: (PigeonNoteEntity) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onNotifyError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf<PigeonNoteType?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<PigeonNoteEntity?>(null) }

    val filtered = remember(notes, query, typeFilter) {
        val q = query.trim().lowercase()
        notes.filter { n ->
            val matchesType = typeFilter == null || n.noteType == typeFilter
            val matchesQuery = q.isEmpty() ||
                n.title.lowercase().contains(q) ||
                n.content.lowercase().contains(q) ||
                n.tags.lowercase().contains(q) ||
                n.pigeonRing.lowercase().contains(q)
            matchesType && matchesQuery
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                        Text(
                            text = "Pigeon Notes",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = DarkForestHeading
                        )
                        Surface(shape = RoundedCornerShape(999.dp), color = SoftMintContainer) {
                            Text(
                                text = notes.size.toString(),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ForestGreenPrimary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Button(
                        onClick = {
                            editingNote = null
                            showEditor = true
                        },
                        modifier = Modifier.testTag("notes_add_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "New note", modifier = Modifier.size(18.dp))
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search notes, tags, ring #...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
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
                        .testTag("notes_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = typeFilter == null,
                        onClick = { typeFilter = null },
                        label = { Text("All (${notes.size})") }
                    )
                    PigeonNoteType.entries.forEach { nt ->
                        FilterChip(
                            selected = typeFilter == nt,
                            onClick = { typeFilter = if (typeFilter == nt) null else nt },
                            label = { Text(nt.label) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyLoftState(
                        icon = Icons.Rounded.NoteAlt,
                        title = if (notes.isEmpty()) "No Pigeon Notes Yet" else "No Matching Notes",
                        subtitle = if (notes.isEmpty()) {
                            "Record pedigree observations, health milestones, egg hatches, or loft photos."
                        } else {
                            "Try clearing your search or changing the note category."
                        },
                        action = {
                            Button(
                                onClick = {
                                    editingNote = null
                                    showEditor = true
                                },
                                modifier = Modifier.testTag("write_first_note_button")
                            ) {
                                Text("Write First Note")
                            }
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { note ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editingNote = note
                                showEditor = true
                            },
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = SoftMintContainer) {
                                        Text(
                                            text = note.noteType.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ForestGreenPrimary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (note.pigeonRing.isNotBlank()) {
                                        RingNumberBadge(ringNumber = note.pigeonRing)
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteNote(note.id) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DarkForestHeading
                            )
                            if (note.content.isNotBlank()) {
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (!note.photoPath.isNullOrBlank() && File(note.photoPath).exists()) {
                                AsyncImage(
                                    model = File(note.photoPath),
                                    contentDescription = "Note attachment photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = note.tags.ifBlank { "No tags" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForestGreenPrimary
                                )
                                Text(
                                    text = formatDateShort(note.dateMillis),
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

    if (showEditor) {
        NoteEditorDialog(
            initial = editingNote,
            pigeons = pigeons,
            onPersistPhoto = onPersistPhoto,
            onCreateCameraUri = onCreateCameraUri,
            onNotifyError = onNotifyError,
            onDismiss = { showEditor = false },
            onSave = { saved ->
                onSaveNote(saved)
                showEditor = false
            }
        )
    }
}

@Composable
private fun NoteEditorDialog(
    initial: PigeonNoteEntity?,
    pigeons: List<PigeonEntity>,
    onPersistPhoto: suspend (Uri) -> String?,
    onCreateCameraUri: () -> Uri,
    onNotifyError: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (PigeonNoteEntity) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }

    var title by remember { mutableStateOf(initial?.title ?: "") }
    var content by remember { mutableStateOf(initial?.content ?: "") }
    var tags by remember { mutableStateOf(initial?.tags ?: "") }
    var pigeonRing by remember { mutableStateOf(initial?.pigeonRing ?: "") }
    var noteType by remember { mutableStateOf(initial?.noteType ?: PigeonNoteType.PEDIGREE_OBS) }
    var photoPath by remember { mutableStateOf(initial?.photoPath) }
    var dateText by remember { mutableStateOf(sdf.format(Date(initial?.dateMillis ?: System.currentTimeMillis()))) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = onPersistPhoto(uri)
                if (path != null) photoPath = path
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val camUri = pendingCameraUri
        if (success && camUri != null) {
            scope.launch {
                val path = onPersistPhoto(camUri)
                if (path != null) photoPath = path
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = onCreateCameraUri()
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            onNotifyError("Camera permission denied")
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (initial == null) "Write Pigeon Note" else "Edit Note",
                    style = MaterialTheme.typography.titleLarge,
                    color = DarkForestHeading
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PigeonNoteType.entries.forEach { t ->
                        FilterChip(selected = noteType == t, onClick = { noteType = t }, label = { Text(t.label) })
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Note Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Details / Observation") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pigeonRing,
                    onValueChange = { pigeonRing = it.uppercase() },
                    label = { Text("Linked Pigeon Ring # (optional)") },
                    placeholder = { Text(pigeons.firstOrNull()?.ringNumber ?: "e.g. PH-2026-1001") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (pigeons.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pigeons.take(6).forEach { bird ->
                            FilterChip(
                                selected = pigeonRing == bird.ringNumber,
                                onClick = { pigeonRing = bird.ringNumber },
                                label = { Text(bird.ringNumber) }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tags,
                        onValueChange = { tags = it },
                        label = { Text("Tags (comma separated)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        label = { Text("Date") },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }

                // Photo attachment via Camera or Gallery
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val hasCam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                                PackageManager.PERMISSION_GRANTED
                            if (hasCam) {
                                val uri = onCreateCameraUri()
                                pendingCameraUri = uri
                                cameraLauncher.launch(uri)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Camera")
                    }
                    OutlinedButton(
                        onClick = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Gallery")
                    }
                }

                if (!photoPath.isNullOrBlank() && File(photoPath!!).exists()) {
                    AsyncImage(
                        model = File(photoPath!!),
                        contentDescription = "Selected note photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    TextButton(onClick = { photoPath = null }) { Text("Remove Photo") }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                onNotifyError("Note title is required")
                                return@Button
                            }
                            val parsedDate = runCatching { sdf.parse(dateText.trim())?.time }.getOrNull()
                                ?: System.currentTimeMillis()
                            onSave(
                                PigeonNoteEntity(
                                    id = initial?.id ?: 0L,
                                    title = title.trim(),
                                    content = content.trim(),
                                    tags = tags.trim(),
                                    pigeonRing = pigeonRing.trim().uppercase(),
                                    noteType = noteType,
                                    photoPath = photoPath,
                                    dateMillis = parsedDate,
                                    createdAt = initial?.createdAt ?: System.currentTimeMillis()
                                )
                            )
                        }
                    ) {
                        Text("Save Note")
                    }
                }
            }
        }
    }
}
