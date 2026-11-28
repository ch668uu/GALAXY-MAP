package com.galaxymap.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GalaxyColorScheme = darkColorScheme(
    primary = Cyan,
    onPrimary = DeepSpace,
    primaryContainer = Color(0xFF0E3D50),
    onPrimaryContainer = CyanSoft,
    secondary = NebulaViolet,
    onSecondary = DeepSpace,
    secondaryContainer = Color(0xFF221E47),
    onSecondaryContainer = Color(0xFFE5DFFF),
    tertiary = StellarGold,
    onTertiary = DeepSpace,
    tertiaryContainer = Color(0xFF3D2D13),
    onTertiaryContainer = Color(0xFFFFEDC2),
    error = WarningRed,
    onError = DeepSpace,
    errorContainer = Color(0xFF411523),
    onErrorContainer = Color(0xFFFFD9E1),
    background = DeepSpace,
    onBackground = TextPrimary,
    surface = DeepSpaceElevated,
    onSurface = TextPrimary,
    surfaceVariant = PanelHigh,
    onSurfaceVariant = TextSecondary,
    outline = Divider,
    outlineVariant = Color(0xFF162A3D),
    inverseSurface = TextPrimary,
    inverseOnSurface = DeepSpace,
    scrim = Color.Black,
)

val GalaxyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun GalaxyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GalaxyColorScheme,
        typography = GalaxyTypography,
        shapes = GalaxyShapes,
        content = content,
    )
}
