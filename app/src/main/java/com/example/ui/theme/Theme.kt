package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StatusColors(
    val exemptAccent: Color,
    val exemptContainer: Color,
    val onExemptContainer: Color,
    val restrictedAccent: Color,
    val restrictedContainer: Color,
    val onRestrictedContainer: Color,
    val reviewAccent: Color,
    val reviewContainer: Color,
    val onReviewContainer: Color,
)

private val LightStatusColors = StatusColors(
    exemptAccent = ClearGreenLight,
    exemptContainer = ClearGreenContainerLight,
    onExemptContainer = OnClearGreenContainerLight,
    restrictedAccent = RestrictedTerracottaLight,
    restrictedContainer = RestrictedContainerLight,
    onRestrictedContainer = OnRestrictedContainerLight,
    reviewAccent = ReviewOchreLight,
    reviewContainer = ReviewContainerLight,
    onReviewContainer = OnReviewContainerLight,
)

private val DarkStatusColors = StatusColors(
    exemptAccent = ClearGreenDark,
    exemptContainer = ClearGreenContainerDark,
    onExemptContainer = OnClearGreenContainerDark,
    restrictedAccent = RestrictedTerracottaDark,
    restrictedContainer = RestrictedContainerDark,
    onRestrictedContainer = OnRestrictedContainerDark,
    reviewAccent = ReviewOchreDark,
    reviewContainer = ReviewContainerDark,
    onReviewContainer = OnReviewContainerDark,
)

val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }

private val LafiaLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = OnForestGreen,
    primaryContainer = SageContainer,
    onPrimaryContainer = OnSageContainer,
    secondary = SunriseAmber,
    onSecondary = Color.White,
    secondaryContainer = SunriseAmberContainer,
    onSecondaryContainer = OnSunriseAmberContainer,
    tertiary = ForestGreenLight,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = InkPrimary,
    surface = WarmSurface,
    onSurface = InkPrimary,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF3F2EC),
    surfaceContainer = Color(0xFFECEBE3),
    surfaceContainerHigh = Color(0xFFE5E3DA),
    surfaceContainerHighest = Color(0xFFDCDAD0),
    outline = WarmOutline,
    outlineVariant = WarmOutlineSubtle,
)

private val LafiaDarkColorScheme = darkColorScheme(
    primary = DarkForestPrimary,
    onPrimary = OnDarkForestPrimary,
    primaryContainer = DarkForestContainer,
    onPrimaryContainer = OnDarkForestContainer,
    secondary = DarkAmberSecondary,
    onSecondary = Color(0xFF3E1B00),
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = OnDarkAmberContainer,
    tertiary = ClearGreenDark,
    onTertiary = Color(0xFF033825),
    background = DeepPineBackground,
    onBackground = DarkInkPrimary,
    surface = DeepPineSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DeepPineSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = Color(0xFF0A100D),
    surfaceContainerLow = Color(0xFF141E1A),
    surfaceContainer = Color(0xFF1A2621),
    surfaceContainerHigh = Color(0xFF21302A),
    surfaceContainerHighest = Color(0xFF2B3D36),
    outline = DeepPineOutline,
    outlineVariant = Color(0xFF26362F),
)

val LafiaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LafiaCleanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) LafiaDarkColorScheme else LafiaLightColorScheme
    val statusColors = if (darkTheme) DarkStatusColors else LightStatusColors

    CompositionLocalProvider(LocalStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LafiaTypography,
            shapes = LafiaShapes,
            content = content,
        )
    }
}

object LafiaTheme {
    val statusColors: StatusColors
        @Composable
        get() = LocalStatusColors.current
}
