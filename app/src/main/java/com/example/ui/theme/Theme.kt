package com.example.ui.theme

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

private val YaWahabLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = NavyContainerLight,
    onPrimaryContainer = NavyPrimary,
    secondary = BrandGreen,
    onSecondary = PureWhite,
    secondaryContainer = BrandGreenSoft,
    onSecondaryContainer = BrandGreen,
    tertiary = WarningAmber,
    onTertiary = TextPrimary,
    tertiaryContainer = WarningAmberSoft,
    onTertiaryContainer = WarningAmberText,
    background = PureWhite,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = SoftSlateSurface,
    onSurfaceVariant = TextSecondarySlate,
    outline = OutlineMist,
    outlineVariant = Color(0xFFEAEFF7),
    error = AccountingRed,
    onError = PureWhite,
    errorContainer = AccountingRedSoft,
    onErrorContainer = AccountingRed
)

private val YaWahabDarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = NavyPrimary,
    primaryContainer = NavySecondary,
    onPrimaryContainer = PureWhite,
    secondary = BrandGreen,
    onSecondary = PureWhite,
    secondaryContainer = NavyTertiary,
    onSecondaryContainer = PureWhite,
    tertiary = WarningAmber,
    onTertiary = TextPrimary,
    background = NavyDeep,
    onBackground = PureWhite,
    surface = NavySurfaceDark,
    onSurface = PureWhite,
    surfaceVariant = NavySecondary,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF28436E)
)

private val YaWahabShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun YaWahabTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) YaWahabDarkColorScheme else YaWahabLightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = YaWahabTypography,
            shapes = YaWahabShapes,
            content = content
        )
    }
}
