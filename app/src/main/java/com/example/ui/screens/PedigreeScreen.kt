package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.BreedingPairEntity
import com.example.data.local.entity.PigeonEntity
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.RingNumberBadge
import com.example.ui.components.formatDateShort
import com.example.ui.theme.AzureBlueAccent
import com.example.ui.theme.CyanTealStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedigreeScreen(
    pigeons: List<PigeonEntity>,
    breedingPairs: List<BreedingPairEntity>,
    initialPigeonId: Long? = null,
    onAddPairClick: () -> Unit,
    onEditPairClick: (BreedingPairEntity) -> Unit,
    onDeletePairClick: (Long) -> Unit,
    onOpenPigeonDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Pedigree Tree, 1 = Breeding Pairs
    var selectedBirdId by remember { mutableStateOf(initialPigeonId ?: pigeons.firstOrNull()?.id) }
    var birdMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(initialPigeonId, pigeons) {
        if (initialPigeonId != null) {
            selectedBirdId = initialPigeonId
            selectedTab = 0
        } else if (selectedBirdId == null && pigeons.isNotEmpty()) {
            selectedBirdId = pigeons.first().id
        }
    }

    val byRing = remember(pigeons) {
        pigeons.associateBy { it.ringNumber.trim().uppercase() }
    }
    val selectedBird = remember(pigeons, selectedBirdId) {
        pigeons.find { it.id == selectedBirdId } ?: pigeons.firstOrNull()
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Pedigree & Breeding",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "3-generation bloodlines & nest pairings",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selectedTab == 1) {
                        Button(
                            onClick = onAddPairClick,
                            modifier = Modifier.testTag("add_breeding_pair_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pair")
                        }
                    }
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("pedigree_tab_tree")
                    ) {
                        Text("Pedigree Tree")
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("pedigree_tab_pairs")
                    ) {
                        Text("Breeding Pairs (${breedingPairs.size})")
                    }
                }
            }

            if (selectedTab == 0) {
                if (selectedBird == null) {
                    item {
                        EmptyLoftState(
                            icon = Icons.Rounded.AccountTree,
                            title = "No Pedigree Available Yet",
                            subtitle = "Register pigeons with Sire and Dam ring numbers in the Loft tab to build an interactive 3-generation pedigree tree."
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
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

                    item {
                        PedigreeTreeView(
                            subject = selectedBird,
                            byRing = byRing,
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
                                Button(
                                    onClick = onAddPairClick,
                                    modifier = Modifier.testTag("empty_add_pair_button")
                                ) {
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
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEditPairClick(pair) }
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
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        RingNumberBadge(ringNumber = pair.pairCode)
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = pair.status.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onDeletePairClick(pair.id) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete pair",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("♂ Sire", style = MaterialTheme.typography.labelMedium)
                                            Text(
                                                text = pair.sireRing.ifBlank { "Unassigned" },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("♀ Dam", style = MaterialTheme.typography.labelMedium)
                                            Text(
                                                text = pair.damRing.ifBlank { "Unassigned" },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AzureBlueAccent
                                            )
                                        }
                                    }
                                }

                                if (pair.offspringRings.isNotBlank()) {
                                    Text(
                                        text = "Squabs: ${pair.offspringRings}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyanTealStatus
                                    )
                                }
                                Text(
                                    text = "Paired ${formatDateShort(pair.pairedDateMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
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

@Composable
private fun PedigreeTreeView(
    subject: PigeonEntity,
    byRing: Map<String, PigeonEntity>,
    onNodeClick: (PigeonEntity) -> Unit
) {
    val sire = subject.sireRing.takeIf { it.isNotBlank() }?.let { byRing[it.uppercase()] }
    val dam = subject.damRing.takeIf { it.isNotBlank() }?.let { byRing[it.uppercase()] }

    val patGrandsire = sire?.sireRing?.takeIf { it.isNotBlank() }?.let { byRing[it.uppercase()] }
    val patGranddam = sire?.damRing?.takeIf { it.isNotBlank() }?.let { byRing[it.uppercase()] }
    val matGrandsire = dam?.sireRing?.takeIf { it.isNotBlank() }?.let { byRing[it.uppercase()] }
    val matGranddam = dam?.damRing?.takeIf { it.isNotBlank() }?.let { byRing[it.uppercase()] }

    val lineColor = MaterialTheme.colorScheme.outline

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "3-Generation Lineage",
                style = MaterialTheme.typography.titleMedium
            )

            // Gen 1: Subject
            PedigreeNodeCard(
                role = "SUBJECT",
                ring = subject.ringNumber,
                title = subject.name.ifBlank { subject.color },
                subtitle = "${subject.sex.symbol} ${subject.strain.ifBlank { subject.status.label }}",
                isHighlight = true,
                onClick = { onNodeClick(subject) }
            )

            // Connector from Subject -> Sire / Dam
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
            ) {
                val midX = size.width / 2f
                val leftX = size.width * 0.25f
                val rightX = size.width * 0.75f
                drawLine(lineColor, Offset(midX, 0f), Offset(midX, size.height / 2f), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(leftX, size.height / 2f), Offset(rightX, size.height / 2f), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(leftX, size.height / 2f), Offset(leftX, size.height), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(rightX, size.height / 2f), Offset(rightX, size.height), strokeWidth = 3f, cap = StrokeCap.Round)
            }

            // Gen 2: Parents
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PedigreeNodeCard(
                    role = "♂ SIRE",
                    ring = subject.sireRing.ifBlank { "Unknown" },
                    title = sire?.name?.ifBlank { sire.color } ?: if (subject.sireRing.isNotBlank()) "External Bird" else "Not recorded",
                    subtitle = sire?.strain ?: "",
                    onClick = sire?.let { { onNodeClick(it) } },
                    modifier = Modifier.weight(1f)
                )
                PedigreeNodeCard(
                    role = "♀ DAM",
                    ring = subject.damRing.ifBlank { "Unknown" },
                    title = dam?.name?.ifBlank { dam.color } ?: if (subject.damRing.isNotBlank()) "External Bird" else "Not recorded",
                    subtitle = dam?.strain ?: "",
                    onClick = dam?.let { { onNodeClick(it) } },
                    modifier = Modifier.weight(1f)
                )
            }

            // Gen 3: Grandparents
            Text(
                text = "Grandparents",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PedigreeNodeCard(
                    role = "P. Grandsire",
                    ring = sire?.sireRing?.ifBlank { "—" } ?: "—",
                    title = patGrandsire?.name?.ifBlank { patGrandsire.color } ?: "—",
                    subtitle = "",
                    onClick = patGrandsire?.let { { onNodeClick(it) } },
                    modifier = Modifier.weight(1f)
                )
                PedigreeNodeCard(
                    role = "P. Granddam",
                    ring = sire?.damRing?.ifBlank { "—" } ?: "—",
                    title = patGranddam?.name?.ifBlank { patGranddam.color } ?: "—",
                    subtitle = "",
                    onClick = patGranddam?.let { { onNodeClick(it) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PedigreeNodeCard(
                    role = "M. Grandsire",
                    ring = dam?.sireRing?.ifBlank { "—" } ?: "—",
                    title = matGrandsire?.name?.ifBlank { matGrandsire.color } ?: "—",
                    subtitle = "",
                    onClick = matGrandsire?.let { { onNodeClick(it) } },
                    modifier = Modifier.weight(1f)
                )
                PedigreeNodeCard(
                    role = "M. Granddam",
                    ring = dam?.damRing?.ifBlank { "—" } ?: "—",
                    title = matGranddam?.name?.ifBlank { matGranddam.color } ?: "—",
                    subtitle = "",
                    onClick = matGranddam?.let { { onNodeClick(it) } },
                    modifier = Modifier.weight(1f)
                )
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
        color = if (isHighlight) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        border = BorderStroke(
            1.dp,
            if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = role,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = ring,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
