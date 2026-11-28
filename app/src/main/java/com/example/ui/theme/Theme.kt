package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = RoyalBluePrimary,
    onPrimary = Color.White,
    primaryContainer = SkyBlueContainer,
    onPrimaryContainer = OnSkyBlueContainer,
    secondary = AzureBlueAccent,
    onSecondary = Color.White,
    secondaryContainer = AzureBlueContainer,
    onSecondaryContainer = OnAzureBlueContainer,
    tertiary = CyanTealStatus,
    onTertiary = Color.White,
    tertiaryContainer = CyanTealContainer,
    onTertiaryContainer = OnCyanTealContainer,
    background = SkyMistBg,
    onBackground = DeepNavyInk,
    surface = PureIceSurface,
    onSurface = DeepNavyInk,
    surfaceVariant = SoftBlueTintSurface,
    onSurfaceVariant = SlateBlueInk,
    outline = IceBorderOutline,
    outlineVariant = IceBorderVariant,
    error = CrimsonLost,
    onError = Color.White,
    errorContainer = CrimsonLostContainer,
    onErrorContainer = Color(0xFF410002)
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlueDarkPrimary,
    onPrimary = Color(0xFF042647),
    primaryContainer = SkyBlueDarkContainer,
    onPrimaryContainer = SkyBlueContainer,
    secondary = AzureBlueLight,
    onSecondary = Color(0xFF00324A),
    secondaryContainer = Color(0xFF0A476B),
    onSecondaryContainer = AzureBlueContainer,
    tertiary = Color(0xFF6CD6E0),
    onTertiary = Color(0xFF00363D),
    tertiaryContainer = Color(0xFF004F58),
    onTertiaryContainer = CyanTealContainer,
    background = NightBlueBg,
    onBackground = IceWhiteInk,
    surface = NightBlueSurface,
    onSurface = IceWhiteInk,
    surfaceVariant = NightBlueElevated,
    onSurfaceVariant = MutedBlueInk,
    outline = NightBlueOutline,
    outlineVariant = Color(0xFF1F3656),
    error = Color(0xFFFF897D),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = CrimsonLostContainer
)

val IPigeonShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IPigeonDataTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
