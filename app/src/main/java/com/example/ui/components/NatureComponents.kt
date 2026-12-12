package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NatureGradBottom
import com.example.ui.theme.NatureGradMid
import com.example.ui.theme.NatureGradTop
import com.example.ui.theme.NightForestBg
import com.example.ui.theme.NightForestElevated
import com.example.ui.theme.NightForestSurface
import com.example.ui.theme.OrangeDotAlert
import com.example.ui.theme.SkyBlueAccent
import com.example.ui.theme.SoftMintContainer
import com.example.ui.theme.WhiteGlassCard
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NatureBackdrop(
    darkTheme: Boolean = isSystemInDarkTheme(),
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val gradColors = if (darkTheme) {
        listOf(NightForestBg, NightForestSurface, NightForestElevated)
    } else {
        listOf(NatureGradTop, NatureGradMid, NatureGradBottom)
    }
    val leafColor = if (darkTheme) ForestGreenPrimary.copy(alpha = 0.14f) else ForestGreenPrimary.copy(alpha = 0.08f)
    val flowerColor = if (darkTheme) SkyBlueAccent.copy(alpha = 0.12f) else SkyBlueAccent.copy(alpha = 0.10f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradColors))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top-right soft leaf cluster
            val trLeaf = Path().apply {
                moveTo(size.width * 0.78f, 0f)
                quadraticTo(size.width * 1.04f, size.height * 0.06f, size.width * 0.92f, size.height * 0.18f)
                quadraticTo(size.width * 0.76f, size.height * 0.12f, size.width * 0.78f, 0f)
                close()
            }
            drawPath(trLeaf, color = leafColor)

            // Mid-left soft botanical leaf
            val mlLeaf = Path().apply {
                moveTo(0f, size.height * 0.36f)
                quadraticTo(size.width * 0.14f, size.height * 0.42f, size.width * 0.07f, size.height * 0.52f)
                quadraticTo(0f, size.height * 0.48f, 0f, size.height * 0.36f)
                close()
            }
            drawPath(mlLeaf, color = leafColor)

            // Bottom-right flower petals
            val cx = size.width * 0.90f
            val cy = size.height * 0.84f
            for (i in 0 until 5) {
                val angle = (i * 72.0) * Math.PI / 180.0
                val px = cx + (28f * cos(angle)).toFloat()
                val py = cy + (28f * sin(angle)).toFloat()
                drawCircle(color = flowerColor, radius = 22f, center = Offset(px, py))
            }
            drawCircle(color = leafColor, radius = 12f, center = Offset(cx, cy))

            // Top-left blossom accent
            val lx = size.width * 0.10f
            val ly = size.height * 0.11f
            for (i in 0 until 5) {
                val angle = (i * 72.0) * Math.PI / 180.0
                val px = lx + (18f * cos(angle)).toFloat()
                val py = ly + (18f * sin(angle)).toFloat()
                drawCircle(color = flowerColor, radius = 14f, center = Offset(px, py))
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color = GlassBorderColor,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    val mod = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Surface(
        modifier = mod.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
fun NatureTopAppBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (onBack != null) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = DarkForestHeading
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            content = trailing
        )
    }
}

data class FloatingTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val showOrangeDot: Boolean = false,
    val badgeCount: Int = 0
)

@Composable
fun FloatingBottomNavBar(
    tabs: List<FloatingTabItem>,
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = WhiteGlassCard,
            border = BorderStroke(1.dp, GlassBorderColor),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val bg = if (selected) SoftMintContainer else Color.Transparent
                    val fg = if (selected) ForestGreenPrimary else MaterialTheme.colorScheme.onSurfaceVariant

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(bg)
                            .clickable { onSelect(tab.route) }
                            .testTag("nav_tab_${tab.route}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                    tint = fg,
                                    modifier = Modifier.size(22.dp)
                                )
                                if (tab.showOrangeDot) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .align(Alignment.TopEnd)
                                            .clip(CircleShape)
                                            .background(OrangeDotAlert)
                                    )
                                }
                            }
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = fg,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProBadge(
    isProActive: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = if (isProActive) ForestGreenPrimary else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isProActive) Icons.Rounded.Verified else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (isProActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = if (isProActive) "PRO" else "FREE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isProActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun LoadingBanner(
    label: String = "Loading ...",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GlassBorderColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.5.dp,
                color = ForestGreenPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

data class ToastNotice(
    val isSuccess: Boolean,
    val message: String,
    val id: Long = System.currentTimeMillis()
)

@Composable
fun StatusToastBanner(
    toast: ToastNotice?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = toast != null,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = modifier
    ) {
        toast?.let { notice ->
            val bg = if (notice.isSuccess) EmeraldSuccess else CrimsonError
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bg,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (notice.isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = notice.message,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss notification",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class MapPreset(val name: String, val lat: Double, val lng: Double)

private val PhilippineLoftPresets = listOf(
    MapPreset("Manila", 14.5995, 120.9842),
    MapPreset("Bulacan", 14.7942, 120.8799),
    MapPreset("Pampanga", 15.0794, 120.6200),
    MapPreset("Cebu", 10.3157, 123.8854),
    MapPreset("Davao", 7.1907, 125.4553)
)

@Composable
fun CoordinateMapPickerDialog(
    initialLat: Double?,
    initialLng: Double?,
    onDismiss: () -> Unit,
    onConfirm: (Double, Double) -> Unit
) {
    // Map bounds cover 4.5..21.5 N and 116.5..127.0 E (Philippines + adjustable manual fields)
    val minLat = 4.5
    val maxLat = 21.5
    val minLng = 116.5
    val maxLng = 127.0

    var lat by remember { mutableStateOf(initialLat ?: 14.5995) }
    var lng by remember { mutableStateOf(initialLng ?: 120.9842) }
    var latInput by remember { mutableStateOf(String.format(Locale.US, "%.5f", lat)) }
    var lngInput by remember { mutableStateOf(String.format(Locale.US, "%.5f", lng)) }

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
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pin Loft on Coordinate Map",
                        style = MaterialTheme.typography.titleLarge,
                        color = DarkForestHeading
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close map picker")
                    }
                }

                Text(
                    text = "Tap anywhere on the coordinate grid or pick a region preset, then fine-tune.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Interactive coordinate grid canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFCDEEE0), Color(0xFFD7ECFA))
                            )
                        )
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val nx = (offset.x / size.width).coerceIn(0f, 1f)
                                val ny = (offset.y / size.height).coerceIn(0f, 1f)
                                val pickedLng = minLng + nx * (maxLng - minLng)
                                val pickedLat = maxLat - ny * (maxLat - minLat)
                                lat = pickedLat
                                lng = pickedLng
                                latInput = String.format(Locale.US, "%.5f", pickedLat)
                                lngInput = String.format(Locale.US, "%.5f", pickedLng)
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val gridColor = Color(0xFF7CB89B).copy(alpha = 0.45f)
                        for (i in 1..4) {
                            val x = size.width * (i / 5f)
                            val y = size.height * (i / 5f)
                            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5f)
                            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                        }

                        // Preset landmarks
                        PhilippineLoftPresets.forEach { preset ->
                            val px = (((preset.lng - minLng) / (maxLng - minLng)).toFloat().coerceIn(0.05f, 0.95f)) * size.width
                            val py = (((maxLat - preset.lat) / (maxLat - minLat)).toFloat().coerceIn(0.05f, 0.95f)) * size.height
                            drawCircle(Color(0xFF2B8A78).copy(alpha = 0.35f), radius = 8f, center = Offset(px, py))
                        }

                        // Active pin marker
                        val pinX = (((lng - minLng) / (maxLng - minLng)).toFloat().coerceIn(0.03f, 0.97f)) * size.width
                        val pinY = (((maxLat - lat) / (maxLat - minLat)).toFloat().coerceIn(0.03f, 0.97f)) * size.height
                        drawCircle(ForestGreenPrimary.copy(alpha = 0.22f), radius = 28f, center = Offset(pinX, pinY))
                        drawCircle(ForestGreenPrimary, radius = 10f, center = Offset(pinX, pinY))
                        drawCircle(Color.White, radius = 4f, center = Offset(pinX, pinY))
                        drawCircle(ForestGreenPrimary, radius = 28f, center = Offset(pinX, pinY), style = Stroke(2f))
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WhiteGlassCard,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ForestGreenPrimary, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${latInput}, $lngInput",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = DarkForestHeading
                            )
                        }
                    }
                }

                // Quick region chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PhilippineLoftPresets.forEach { preset ->
                        OutlinedButton(
                            onClick = {
                                lat = preset.lat
                                lng = preset.lng
                                latInput = String.format(Locale.US, "%.5f", preset.lat)
                                lngInput = String.format(Locale.US, "%.5f", preset.lng)
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text(preset.name, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = latInput,
                        onValueChange = {
                            latInput = it
                            it.toDoubleOrNull()?.let { v -> lat = v }
                        },
                        label = { Text("Latitude") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lngInput,
                        onValueChange = {
                            lngInput = it
                            it.toDoubleOrNull()?.let { v -> lng = v }
                        },
                        label = { Text("Longitude") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val finalLat = latInput.toDoubleOrNull()
                            val finalLng = lngInput.toDoubleOrNull()
                            if (finalLat != null && finalLng != null) {
                                onConfirm(finalLat, finalLng)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
                    ) {
                        Text("Use Coordinates")
                    }
                }
            }
        }
    }
}
