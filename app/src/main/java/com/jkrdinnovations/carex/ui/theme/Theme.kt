package com.jkrdinnovations.carex.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CareXColorScheme = darkColorScheme(
    primary = MetallicGold,
    onPrimary = NavyDeep,
    primaryContainer = GoldSubtle,
    onPrimaryContainer = GoldBright,
    secondary = PulseCyan,
    onSecondary = NavyDeep,
    secondaryContainer = PulseCyanSoft,
    onSecondaryContainer = PulseCyan,
    tertiary = SafeTeal,
    onTertiary = NavyDeep,
    tertiaryContainer = SafeTealSoft,
    onTertiaryContainer = SafeTeal,
    background = NavyDeep,
    onBackground = TextPrimary,
    surface = RoyalBlue,
    onSurface = TextPrimary,
    surfaceVariant = RoyalBlueElevated,
    onSurfaceVariant = TextSecondary,
    outline = GoldBorder,
    outlineVariant = BorderGlass,
    error = RiskCoral,
    onError = NavyDeep,
    errorContainer = RiskCoralSoft,
    onErrorContainer = RiskCoral,
)

private val CareXShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CareXTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CareXColorScheme,
        typography = CareXTypography,
        shapes = CareXShapes,
        content = content,
    )
}
