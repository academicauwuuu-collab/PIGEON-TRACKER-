package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.PigeonSex
import com.example.data.local.entity.PigeonStatus
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PigeonEditorDialog(
    initialPigeon: PigeonEntity? = null,
    existingPigeons: List<PigeonEntity>,
    onDismiss: () -> Unit,
    onPersistPhoto: suspend (android.net.Uri) -> String?,
    onSave: (
        existingId: Long,
        ringNumber: String,
        name: String,
        sex: PigeonSex,
        hatchYear: Int,
        color: String,
        strain: String,
        eyeSign: String,
        status: PigeonStatus,
        loftSection: String,
        sireRing: String,
        damRing: String,
        photoPath: String?,
        notes: String,
        createdAt: Long,
        hatchDateMillis: Long?,
        achievements: String
    ) -> Unit
) {
    val scope = rememberCoroutineScope()
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }

    var ringNumber by remember { mutableStateOf(initialPigeon?.ringNumber ?: "") }
    var name by remember { mutableStateOf(initialPigeon?.name ?: "") }
    var sex by remember { mutableStateOf(initialPigeon?.sex ?: PigeonSex.UNKNOWN) }
    var status by remember { mutableStateOf(initialPigeon?.status ?: PigeonStatus.RACING) }
    var hatchYearText by remember { mutableStateOf((initialPigeon?.hatchYear ?: currentYear).toString()) }
    var color by remember { mutableStateOf(initialPigeon?.color ?: "Blue Bar") }
    var strain by remember { mutableStateOf(initialPigeon?.strain ?: "") }
    var eyeSign by remember { mutableStateOf(initialPigeon?.eyeSign ?: "") }
    var loftSection by remember { mutableStateOf(initialPigeon?.loftSection ?: "Main Loft") }
    var sireRing by remember { mutableStateOf(initialPigeon?.sireRing ?: "") }
    var damRing by remember { mutableStateOf(initialPigeon?.damRing ?: "") }
    var photoPath by remember { mutableStateOf(initialPigeon?.photoPath) }
    var notes by remember { mutableStateOf(initialPigeon?.notes ?: "") }
    var achievements by remember { mutableStateOf(initialPigeon?.achievements ?: "") }
    var hatchDateText by remember {
        mutableStateOf(
            initialPigeon?.hatchDateMillis?.let {
                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(it))
            } ?: ""
        )
    }
    var ringError by remember { mutableStateOf(false) }

    var sireExpanded by remember { mutableStateOf(false) }
    var damExpanded by remember { mutableStateOf(false) }

    val cocks = remember(existingPigeons, initialPigeon) {
        existingPigeons.filter { it.id != initialPigeon?.id && it.sex != PigeonSex.HEN }
    }
    val hens = remember(existingPigeons, initialPigeon) {
        existingPigeons.filter { it.id != initialPigeon?.id && it.sex != PigeonSex.COCK }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = onPersistPhoto(uri)
                if (saved != null) photoPath = saved
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (initialPigeon == null) "Register Pigeon" else "Edit Pigeon",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close dialog")
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PigeonAvatar(
                            photoPath = photoPath,
                            ringNumber = ringNumber.ifBlank { "NEW" },
                            sex = sex,
                            size = 68.dp
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.testTag("pick_pigeon_photo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddAPhoto,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (photoPath == null) "Add Bird Photo" else "Change Photo")
                            }
                            if (photoPath != null) {
                                TextButton(onClick = { photoPath = null }) {
                                    Text("Remove Photo")
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = ringNumber,
                        onValueChange = {
                            ringNumber = it
                            ringError = false
                        },
                        label = { Text("Band / Ring Number *") },
                        placeholder = { Text("e.g. PH-2026-10482") },
                        isError = ringError,
                        supportingText = if (ringError) {
                            { Text("Ring number is required") }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pigeon_ring_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Bird Name") },
                            placeholder = { Text("e.g. Sky Bolt") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("pigeon_name_input")
                        )
                        OutlinedTextField(
                            value = hatchYearText,
                            onValueChange = { hatchYearText = it.filter { ch -> ch.isDigit() }.take(4) },
                            label = { Text("Year") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    Text("Sex", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PigeonSex.entries.forEach { option ->
                            FilterChip(
                                selected = sex == option,
                                onClick = { sex = option },
                                label = { Text("${option.symbol} ${option.label}") }
                            )
                        }
                    }

                    Text("Loft Status", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PigeonStatus.entries.forEach { option ->
                            FilterChip(
                                selected = status == option,
                                onClick = { status = option },
                                label = { Text(option.label) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = color,
                            onValueChange = { color = it },
                            label = { Text("Color / Plumage") },
                            placeholder = { Text("Blue Bar") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = strain,
                            onValueChange = { strain = it },
                            label = { Text("Strain / Line") },
                            placeholder = { Text("Janssen, Van Loon") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = eyeSign,
                            onValueChange = { eyeSign = it },
                            label = { Text("Eye Sign") },
                            placeholder = { Text("Pearl / Yellow") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = loftSection,
                            onValueChange = { loftSection = it },
                            label = { Text("Loft / Perch") },
                            placeholder = { Text("Racing Loft A") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Sire & Dam pedigree inputs
                    ExposedDropdownMenuBox(
                        expanded = sireExpanded && cocks.isNotEmpty(),
                        onExpandedChange = { sireExpanded = !sireExpanded }
                    ) {
                        OutlinedTextField(
                            value = sireRing,
                            onValueChange = { sireRing = it },
                            label = { Text("Sire (Father) Ring #") },
                            placeholder = { Text("Optional ring number") },
                            trailingIcon = if (cocks.isNotEmpty()) {
                                { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sireExpanded) }
                            } else null,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryEditable)
                        )
                        if (cocks.isNotEmpty()) {
                            ExposedDropdownMenu(
                                expanded = sireExpanded,
                                onDismissRequest = { sireExpanded = false }
                            ) {
                                cocks.forEach { cock ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${cock.ringNumber} ${if (cock.name.isNotBlank()) "• ${cock.name}" else ""}"
                                            )
                                        },
                                        onClick = {
                                            sireRing = cock.ringNumber
                                            sireExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = damExpanded && hens.isNotEmpty(),
                        onExpandedChange = { damExpanded = !damExpanded }
                    ) {
                        OutlinedTextField(
                            value = damRing,
                            onValueChange = { damRing = it },
                            label = { Text("Dam (Mother) Ring #") },
                            placeholder = { Text("Optional ring number") },
                            trailingIcon = if (hens.isNotEmpty()) {
                                { ExposedDropdownMenuDefaults.TrailingIcon(expanded = damExpanded) }
                            } else null,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryEditable)
                        )
                        if (hens.isNotEmpty()) {
                            ExposedDropdownMenu(
                                expanded = damExpanded,
                                onDismissRequest = { damExpanded = false }
                            ) {
                                hens.forEach { hen ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${hen.ringNumber} ${if (hen.name.isNotBlank()) "• ${hen.name}" else ""}"
                                            )
                                        },
                                        onClick = {
                                            damRing = hen.ringNumber
                                            damExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = hatchDateText,
                        onValueChange = { hatchDateText = it },
                        label = { Text("Hatch Date (YYYY-MM-DD, optional)") },
                        placeholder = { Text("e.g. 2026-03-14") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = achievements,
                        onValueChange = { achievements = it },
                        label = { Text("Race Achievements / Wins") },
                        placeholder = { Text("e.g. 1st Club Tuguegarao 250km") },
                        minLines = 1,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes / Traits") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(4.dp))
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel")
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (ringNumber.isBlank()) {
                                    ringError = true
                                    return@Button
                                }
                                val parsedHatch = runCatching {
                                    if (hatchDateText.isBlank()) null
                                    else java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).parse(hatchDateText.trim())?.time
                                }.getOrNull()
                                onSave(
                                    initialPigeon?.id ?: 0L,
                                    ringNumber,
                                    name,
                                    sex,
                                    hatchYearText.toIntOrNull() ?: currentYear,
                                    color,
                                    strain,
                                    eyeSign,
                                    status,
                                    loftSection,
                                    sireRing,
                                    damRing,
                                    photoPath,
                                    notes,
                                    initialPigeon?.createdAt ?: System.currentTimeMillis(),
                                    parsedHatch,
                                    achievements
                                )
                                onDismiss()
                            },
                            modifier = Modifier.testTag("save_pigeon_button")
                        ) {
                            Text(if (initialPigeon == null) "Save Pigeon" else "Update")
                        }
                    }
                }
            }
        }
    }
}
