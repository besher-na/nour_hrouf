package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = DarkSkyPrimary,
    onPrimary = Color(0xFF002A52),
    primaryContainer = Color(0xFF17457A),
    onPrimaryContainer = Color(0xFFD6ECFF),
    secondary = DarkMintSecondary,
    onSecondary = Color(0xFF00332B),
    secondaryContainer = Color(0xFF0B544A),
    onSecondaryContainer = Color(0xFFCFF4EC),
    tertiary = DarkAmberTertiary,
    onTertiary = Color(0xFF3E2200),
    tertiaryContainer = Color(0xFF693E00),
    onTertiaryContainer = Color(0xFFFFE8C2),
    background = DarkNavyBackground,
    onBackground = DarkTextLight,
    surface = DarkNavySurface,
    onSurface = DarkTextLight,
    surfaceVariant = DarkNavyVariant,
    onSurfaceVariant = Color(0xFFC8D3E6),
    outline = Color(0xFF3B4A66)
)

private val LightColorScheme = lightColorScheme(
    primary = SkyBluePrimary,
    onPrimary = Color.White,
    primaryContainer = SkyBlueContainer,
    onPrimaryContainer = OnSkyBlueContainer,
    secondary = MintTealSecondary,
    onSecondary = Color.White,
    secondaryContainer = MintTealContainer,
    onSecondaryContainer = OnMintTealContainer,
    tertiary = SunnyAmberTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SunnyAmberContainer,
    onTertiaryContainer = OnSunnyAmberContainer,
    background = CreamBackground,
    onBackground = DeepInk,
    surface = WarmSurface,
    onSurface = DeepInk,
    surfaceVariant = SoftCreamSurfaceVariant,
    onSurfaceVariant = MutedInk,
    outline = SoftOutline
)

val NoorShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun NoorHuroofTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NoorTypography,
            shapes = NoorShapes,
            content = content
        )
    }
}
