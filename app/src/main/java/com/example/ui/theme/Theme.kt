package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftMintContainer,
    onPrimaryContainer = OnSoftMintContainer,
    secondary = SkyBlueAccent,
    onSecondary = Color.White,
    secondaryContainer = SkyBlueContainer,
    onSecondaryContainer = OnSkyBlueContainer,
    tertiary = SkyLeafSecondary,
    onTertiary = Color.White,
    tertiaryContainer = SoftMintContainer,
    onTertiaryContainer = OnSoftMintContainer,
    background = NatureGradTop,
    onBackground = DeepForestInk,
    surface = WhiteGlassCard,
    onSurface = DeepForestInk,
    surfaceVariant = SoftSageSurface,
    onSurfaceVariant = MutedForestInk,
    outline = GlassBorderColor,
    outlineVariant = GlassBorderSubtle,
    error = CrimsonError,
    onError = Color.White,
    errorContainer = CrimsonErrorContainer,
    onErrorContainer = Color(0xFF410002)
)

private val DarkColorScheme = darkColorScheme(
    primary = MintDarkPrimary,
    onPrimary = Color(0xFF06331C),
    primaryContainer = MintDarkContainer,
    onPrimaryContainer = SoftMintContainer,
    secondary = Color(0xFF7EC8F2),
    onSecondary = Color(0xFF06304A),
    secondaryContainer = Color(0xFF144869),
    onSecondaryContainer = SkyBlueContainer,
    tertiary = Color(0xFF6DD6C2),
    onTertiary = Color(0xFF06362E),
    tertiaryContainer = Color(0xFF145046),
    onTertiaryContainer = SoftMintContainer,
    background = NightForestBg,
    onBackground = CreamLeafInk,
    surface = NightForestSurface,
    onSurface = CreamLeafInk,
    surfaceVariant = NightForestElevated,
    onSurfaceVariant = MutedLeafInk,
    outline = NightForestOutline,
    outlineVariant = Color(0xFF234031),
    error = Color(0xFFFF897D),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = CrimsonErrorContainer
)

val IPigeonShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IPigeonDataTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = IPigeonTypography,
        shapes = IPigeonShapes,
        content = content
    )
}
