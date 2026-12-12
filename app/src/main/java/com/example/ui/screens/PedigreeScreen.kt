package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.export.PdfAndReportHelper
import com.example.data.local.entity.BreedingPairEntity
import com.example.data.local.entity.PigeonEntity
import com.example.data.preferences.LoftProfile
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.NatureTopAppBar
import com.example.ui.components.PigeonAvatar
import com.example.ui.components.RingNumberBadge
import com.example.ui.components.formatDateShort
import com.example.ui.theme.AzureBlueAccent
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedigreeScreen(
    pigeons: List<PigeonEntity>,
    breedingPairs: List<BreedingPairEntity>,
    loftProfile: LoftProfile,
    initialPigeonId: Long? = null,
    onAddPairClick: () -> Unit,
    onEditPairClick: (BreedingPairEntity) -> Unit,
    onDeletePairClick: (Long) -> Unit,
    onOpenPigeonDetail: (Long) -> Unit,
    onNotifySuccess: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedBirdId by remember { mutableStateOf(initialPigeonId ?: pigeons.firstOrNull()?.id) }
    var birdMenuExpanded by remember { mutableStateOf(false) }
    var showPhotos by remember { mutableStateOf(true) }
    var genCount by remember { mutableIntStateOf(4) }

    LaunchedEffect(initialPigeonId, pigeons) {
        if (initialPigeonId != null) {
            selectedBirdId = initialPigeonId
            selectedTab = 0
        } else if (selectedBirdId == null && pigeons.isNotEmpty()) {
            selectedBirdId = pigeons.first().id
        }
    }

    val byRing = remember(pigeons) { pigeons.associateBy { it.ringNumber.trim().uppercase() } }
    val selectedBird = remember(pigeons, selectedBirdId) {
        pigeons.find { it.id == selectedBirdId } ?: pigeons.firstOrNull()
    }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Pedigree & Breeding",
            subtitle = "Up to 4-gen bloodline tree & nest pairings",
            onBack = onBack,
            trailing = {
                if (selectedTab == 1) {
                    Button(onClick = onAddPairClick, modifier = Modifier.testTag("add_breeding_pair_button")) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pair")
                    }
                }
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.testTag("pedigree_tab_tree")
                        ) { Text("Pedigree Tree") }
                        SegmentedButton(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.testTag("pedigree_tab_pairs")
                        ) { Text("Breeding Pairs (${breedingPairs.size})") }
                    }
                }

                if (selectedTab == 0) {
                    if (selectedBird == null) {
                        item {
                            EmptyLoftState(
                                icon = Icons.Rounded.AccountTree,
                                title = "No Pigeons in Loft Yet",
                                subtitle = "Register pigeons with Sire and Dam ring numbers in My Pigeons to build a 4-generation pedigree tree.",
                                action = {
                                    if (onBack != null) {
                                        Button(onClick = onBack) { Text("Go Back") }
                                    }
                                }
                            )
                        }
                    } else {
                        item {
                            ExposedDropdownMenuBox(
                                expanded = birdMenuExpanded,
                                onExpandedChange = { birdMenuExpanded = !birdMenuExpanded }
                            ) {
                                OutlinedTextField(
                                    value = "${selectedBird.ringNumber} ${if (selectedBird.name.isNotBlank()) "• ${selectedBird.name}" else ""}",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Select Subject Bird") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = birdMenuExpanded) },
                                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                )
                                ExposedDropdownMenu(
                                    expanded = birdMenuExpanded,
                                    onDismissRequest = { birdMenuExpanded = false }
                                ) {
                                    pigeons.forEach { bird ->
                                        DropdownMenuItem(
                                            text = { Text("${bird.ringNumber} ${if (bird.name.isNotBlank()) "• ${bird.name}" else ""}") },
                                            onClick = {
                                                selectedBirdId = bird.id
                                                birdMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Controls: Show/Hide Photos + Gen Selector + PDF/Print/Share
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, GlassBorderColor)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text("Generations:", style = MaterialTheme.typography.labelLarge)
                                            listOf(2, 3, 4).forEach { g ->
                                                FilterChip(
                                                    selected = genCount == g,
                                                    onClick = { genCount = g },
                                                    label = { Text("${g}G") }
                                                )
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("Photos", style = MaterialTheme.typography.labelMedium)
                                            Switch(checked = showPhotos, onCheckedChange = { showPhotos = it })
                                        }
                                    }

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                val lines = PdfAndReportHelper.buildPedigreeLines(selectedBird, byRing, genCount)
                                                val pdf = PdfAndReportHelper.generateTextReportPdf(
                                                    context = context,
                                                    fileName = "pedigree_${selectedBird.ringNumber}.pdf",
                                                    title = "Official Pigeon Pedigree ($genCount Generations)",
                                                    loftProfile = loftProfile,
                                                    lines = lines
                                                )
                                                onNotifySuccess("Saved PDF: ${pdf.name}")
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("PDF")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val lines = PdfAndReportHelper.buildPedigreeLines(selectedBird, byRing, genCount)
                                                val pdf = PdfAndReportHelper.generateTextReportPdf(
                                                    context = context,
                                                    fileName = "pedigree_${selectedBird.ringNumber}.pdf",
                                                    title = "Official Pigeon Pedigree ($genCount Generations)",
                                                    loftProfile = loftProfile,
                                                    lines = lines
                                                )
                                                PdfAndReportHelper.printPdfFile(context, "Pedigree ${selectedBird.ringNumber}", pdf)
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Print")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val lines = PdfAndReportHelper.buildPedigreeLines(selectedBird, byRing, genCount)
                                                val pdf = PdfAndReportHelper.generateTextReportPdf(
                                                    context = context,
                                                    fileName = "pedigree_${selectedBird.ringNumber}.pdf",
                                                    title = "Official Pigeon Pedigree ($genCount Generations)",
                                                    loftProfile = loftProfile,
                                                    lines = lines
                                                )
                                                PdfAndReportHelper.shareFile(context, pdf, "application/pdf", "Share Pedigree PDF")
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Share")
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            PedigreeTreeView(
                                subject = selectedBird,
                                byRing = byRing,
                                genCount = genCount,
                                showPhotos = showPhotos,
                                onNodeClick = { bird -> onOpenPigeonDetail(bird.id) }
                            )
                        }
                    }
                } else {
                    if (breedingPairs.isEmpty()) {
                        item {
                            EmptyLoftState(
                                icon = Icons.Rounded.Favorite,
                                title = "No Breeding Pairs Recorded",
                                subtitle = "Create a breeding pair to track Sire, Dam, incubation stages, and banded squabs.",
                                action = {
                                    Button(onClick = onAddPairClick, modifier = Modifier.testTag("empty_add_pair_button")) {
                                        Icon(Icons.Rounded.Add, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Create Breeding Pair")
                                    }
                                }
                            )
                        }
                    } else {
                        items(breedingPairs, key = { it.id }) { pair ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, GlassBorderColor),
                                modifier = Modifier.fillMaxWidth().clickable { onEditPairClick(pair) }
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            RingNumberBadge(ringNumber = pair.pairCode)
                                            Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                                Text(
                                                    text = pair.status.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        IconButton(onClick = { onDeletePairClick(pair.id) }, modifier = Modifier.size(36.dp)) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete pair", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("♂ Sire", style = MaterialTheme.typography.labelMedium)
                                                Text(pair.sireRing.ifBlank { "Unassigned" }, style = MaterialTheme.typography.labelSmall, color = ForestGreenPrimary)
                                            }
                                        }
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("♀ Dam", style = MaterialTheme.typography.labelMedium)
                                                Text(pair.damRing.ifBlank { "Unassigned" }, style = MaterialTheme.typography.labelSmall, color = AzureBlueAccent)
                                            }
                                        }
                                    }
                                    if (pair.offspringRings.isNotBlank()) {
                                        Text("Squabs: ${pair.offspringRings}", style = MaterialTheme.typography.bodySmall, color = ForestGreenPrimary)
                                    }
                                    Text("Paired ${formatDateShort(pair.pairedDateMillis)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
private fun PedigreeTreeView(
    subject: PigeonEntity,
    byRing: Map<String, PigeonEntity>,
    genCount: Int,
    showPhotos: Boolean,
    onNodeClick: (PigeonEntity) -> Unit
) {
    fun find(ring: String?): PigeonEntity? = ring?.takeIf { it.isNotBlank() }?.let { byRing[it.uppercase()] }

    val sire = find(subject.sireRing)
    val dam = find(subject.damRing)
    val patGs = find(sire?.sireRing)
    val patGd = find(sire?.damRing)
    val matGs = find(dam?.sireRing)
    val matGd = find(dam?.damRing)
    val lineColor = MaterialTheme.colorScheme.outline

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GlassBorderColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("$genCount-Generation Lineage", style = MaterialTheme.typography.titleMedium, color = DarkForestHeading)

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (showPhotos) {
                    PigeonAvatar(photoPath = subject.photoPath, ringNumber = subject.ringNumber, sex = subject.sex, size = 56.dp)
                }
                PedigreeNodeCard(
                    role = "SUBJECT (G1)",
                    ring = subject.ringNumber,
                    title = subject.name.ifBlank { subject.color },
                    subtitle = "${subject.sex.symbol} ${subject.strain.ifBlank { subject.status.label }}",
                    isHighlight = true,
                    onClick = { onNodeClick(subject) },
                    modifier = Modifier.weight(1f)
                )
            }

            Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
                val midX = size.width / 2f
                val leftX = size.width * 0.25f
                val rightX = size.width * 0.75f
                drawLine(lineColor, Offset(midX, 0f), Offset(midX, size.height / 2f), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(leftX, size.height / 2f), Offset(rightX, size.height / 2f), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(leftX, size.height / 2f), Offset(leftX, size.height), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(rightX, size.height / 2f), Offset(rightX, size.height), strokeWidth = 3f, cap = StrokeCap.Round)
            }

            // G2: Parents
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PedigreeNodeCard(
                    role = "♂ SIRE (G2)",
                    ring = subject.sireRing.ifBlank { "Unknown" },
                    title = sire?.name?.ifBlank { sire.color } ?: if (subject.sireRing.isNotBlank()) "External" else "—",
                    subtitle = sire?.strain ?: "",
                    onClick = sire?.let { { onNodeClick(it) } },
                    modifier = Modifier.weight(1f)
                )
                PedigreeNodeCard(
                    role = "♀ DAM (G2)",
                    ring = subject.damRing.ifBlank { "Unknown" },
                    title = dam?.name?.ifBlank { dam.color } ?: if (subject.damRing.isNotBlank()) "External" else "—",
                    subtitle = dam?.strain ?: "",
                    onClick = dam?.let { { onNodeClick(it) } },
                    modifier = Modifier.weight(1f)
                )
            }

            if (genCount >= 3) {
                Text("Grandparents (G3)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PedigreeNodeCard("P. Grandsire", sire?.sireRing?.ifBlank { "—" } ?: "—", patGs?.name?.ifBlank { patGs.color } ?: "—", "", onClick = patGs?.let { { onNodeClick(it) } }, modifier = Modifier.weight(1f))
                    PedigreeNodeCard("P. Granddam", sire?.damRing?.ifBlank { "—" } ?: "—", patGd?.name?.ifBlank { patGd.color } ?: "—", "", onClick = patGd?.let { { onNodeClick(it) } }, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PedigreeNodeCard("M. Grandsire", dam?.sireRing?.ifBlank { "—" } ?: "—", matGs?.name?.ifBlank { matGs.color } ?: "—", "", onClick = matGs?.let { { onNodeClick(it) } }, modifier = Modifier.weight(1f))
                    PedigreeNodeCard("M. Granddam", dam?.damRing?.ifBlank { "—" } ?: "—", matGd?.name?.ifBlank { matGd.color } ?: "—", "", onClick = matGd?.let { { onNodeClick(it) } }, modifier = Modifier.weight(1f))
                }
            }

            if (genCount >= 4) {
                Text("Great-Grandparents (G4)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val g4Slots = listOf(
                    "P.GGS1" to patGs?.sireRing, "P.GGD1" to patGs?.damRing,
                    "P.GGS2" to patGd?.sireRing, "P.GGD2" to patGd?.damRing,
                    "M.GGS1" to matGs?.sireRing, "M.GGD1" to matGs?.damRing,
                    "M.GGS2" to matGd?.sireRing, "M.GGD2" to matGd?.damRing
                )
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    g4Slots.forEach { (role, ring) ->
                        val bird = find(ring)
                        PedigreeNodeCard(
                            role = role,
                            ring = ring?.ifBlank { "—" } ?: "—",
                            title = bird?.name?.ifBlank { bird.color } ?: if (!ring.isNullOrBlank()) "External" else "—",
                            subtitle = bird?.strain ?: "",
                            onClick = bird?.let { { onNodeClick(it) } },
                            modifier = Modifier.width(124.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PedigreeNodeCard(
    role: String,
    ring: String,
    title: String,
    subtitle: String,
    isHighlight: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(14.dp),
        color = if (isHighlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, if (isHighlight) ForestGreenPrimary else GlassBorderColor)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(role, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(ring, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ForestGreenPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(title, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
