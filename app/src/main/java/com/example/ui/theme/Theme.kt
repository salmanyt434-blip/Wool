package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KnitLightColorScheme = lightColorScheme(
    primary = CoralYarnPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD1),
    onPrimaryContainer = Color(0xFF410E00),
    secondary = TealStitchSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCBF3F5),
    onSecondaryContainer = Color(0xFF00373A),
    tertiary = SunGoldTertiary,
    onTertiary = DeepCocoa,
    tertiaryContainer = Color(0xFFFFE7A3),
    onTertiaryContainer = Color(0xFF3A2800),
    background = CreamCanvas,
    onBackground = DeepCocoa,
    surface = CardCream,
    onSurface = DeepCocoa,
    surfaceVariant = WarmLinen,
    onSurfaceVariant = MutedCocoa,
    outline = SlotEmptyTan,
)

val KnitShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun KnitUnravelTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = KnitLightColorScheme,
        typography = KnitTypography,
        shapes = KnitShapes,
        content = content,
    )
}
