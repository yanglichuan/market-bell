package com.marketbell.hours.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.marketbell.hours.model.DrawKind
import com.marketbell.hours.model.Phase
import com.marketbell.hours.model.Region

data class BellColors(
    val jade: Color,
    val amber: Color,
    val sky: Color,
    val dusk: Color,
    val brass: Color,
    val closed: Color,
    val track: Color,
    val card: Color,
    val cardLine: Color,
    val asia: Color,
    val europe: Color,
    val americas: Color,
    val middleEast: Color,
    val africa: Color,
    val fx: Color,
    val densityRamp: List<Color>,
) {
    fun region(region: Region): Color = when (region) {
        Region.ASIA -> asia
        Region.EUROPE -> europe
        Region.AMERICAS -> americas
        Region.MIDDLE_EAST -> middleEast
        Region.AFRICA -> africa
        Region.FX -> fx
    }

    fun density(count: Int): Color {
        if (count <= 0) return track
        return densityRamp[(count - 1).coerceAtMost(densityRamp.lastIndex)]
    }
}

val LocalBellColors = staticCompositionLocalOf { darkBells() }

private fun darkBells() = BellColors(
    jade = Color(0xFF8EEDC8),
    amber = Color(0xFFE2A85A),
    sky = Color(0xFF9CC7EE),
    dusk = Color(0xFFC9B7F0),
    brass = Color(0xFFE2C15A),
    closed = Color(0xFF93A3AD),
    track = Color(0xFF1C2E36),
    card = Color(0xFF101B22),
    cardLine = Color(0xFF243640),
    asia = Color(0xFF2BB8A0),
    europe = Color(0xFF7EB0E8),
    americas = Color(0xFFE39A62),
    middleEast = Color(0xFFE2C15A),
    africa = Color(0xFFB5C98A),
    fx = Color(0xFFA9B9C6),
    densityRamp = listOf(
        Color(0xFF14332E),
        Color(0xFF1B5348),
        Color(0xFF1F7A62),
        Color(0xFF1FBF86),
        Color(0xFFD7A441),
        Color(0xFFF0D48A),
    ),
)

private fun lightBells() = BellColors(
    jade = Color(0xFF0E7A56),
    amber = Color(0xFF8A5A12),
    sky = Color(0xFF1D5F93),
    dusk = Color(0xFF5C4D86),
    brass = Color(0xFF8A6410),
    closed = Color(0xFF5C6E78),
    track = Color(0xFFD5DFDB),
    card = Color(0xFFFFFFFF),
    cardLine = Color(0xFFD5DEDB),
    asia = Color(0xFF0F766E),
    europe = Color(0xFF1D5F93),
    americas = Color(0xFFA15C28),
    middleEast = Color(0xFF8A6410),
    africa = Color(0xFF4E6B32),
    fx = Color(0xFF4E6474),
    densityRamp = listOf(
        Color(0xFFD5EBE3),
        Color(0xFF9FCFBE),
        Color(0xFF3E9B78),
        Color(0xFF0E7A56),
        Color(0xFFC4922E),
        Color(0xFF8A6410),
    ),
)

private val darkScheme = darkColorScheme(
    primary = Color(0xFF8EEDC8),
    onPrimary = Color(0xFF003828),
    primaryContainer = Color(0xFF0E7A56),
    onPrimaryContainer = Color(0xFFE8FFF5),
    secondary = Color(0xFFE2C15A),
    onSecondary = Color(0xFF3D2E04),
    secondaryContainer = Color(0xFF2A2416),
    onSecondaryContainer = Color(0xFFE2C15A),
    tertiary = Color(0xFFB7C9D4),
    onTertiary = Color(0xFF14303A),
    tertiaryContainer = Color(0xFF1C333D),
    onTertiaryContainer = Color(0xFFD5E4EC),
    background = Color(0xFF071116),
    onBackground = Color(0xFFE6EEF2),
    surface = Color(0xFF071116),
    onSurface = Color(0xFFE6EEF2),
    surfaceVariant = Color(0xFF1A2A32),
    onSurfaceVariant = Color(0xFF93A3AD),
    surfaceContainerLowest = Color(0xFF050D11),
    surfaceContainerLow = Color(0xFF0C181E),
    surfaceContainer = Color(0xFF101B22),
    surfaceContainerHigh = Color(0xFF15242C),
    surfaceContainerHighest = Color(0xFF1B2C36),
    outline = Color(0xFF2C3E48),
    outlineVariant = Color(0xFF243640),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

private val lightScheme = lightColorScheme(
    primary = Color(0xFF0E7A56),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFBFE9D6),
    onPrimaryContainer = Color(0xFF063524),
    secondary = Color(0xFF8A6410),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF8E7B8),
    onSecondaryContainer = Color(0xFF3D2E04),
    tertiary = Color(0xFF3E5560),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD7E4EA),
    onTertiaryContainer = Color(0xFF142830),
    background = Color(0xFFF4F7F5),
    onBackground = Color(0xFF142228),
    surface = Color(0xFFF4F7F5),
    onSurface = Color(0xFF142228),
    surfaceVariant = Color(0xFFE4ECE8),
    onSurfaceVariant = Color(0xFF52636C),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF3F1),
    surfaceContainer = Color(0xFFE7EEEB),
    surfaceContainerHigh = Color(0xFFE1E8E5),
    surfaceContainerHighest = Color(0xFFD9E2DE),
    outline = Color(0xFFD5DEDB),
    outlineVariant = Color(0xFFE1E8E5),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
)

private val marketTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 40.sp,
        lineHeight = 44.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

@Composable
fun Phase.tint(): Color {
    val bell = LocalBellColors.current
    return when (this) {
        Phase.OPEN -> bell.jade
        Phase.LUNCH -> bell.amber
        Phase.PRE -> bell.sky
        Phase.AFTER -> bell.dusk
        Phase.CLOSED, Phase.WEEKEND -> bell.closed
    }
}

@Composable
fun DrawKind.tint(region: Region): Color {
    val bell = LocalBellColors.current
    return when (this) {
        DrawKind.REGULAR -> bell.region(region)
        DrawKind.FX -> bell.fx
        DrawKind.LUNCH -> bell.amber
        DrawKind.PRE, DrawKind.AFTER -> bell.region(region).copy(alpha = 0.55f)
    }
}

@Composable
fun MarketBellTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalBellColors provides if (dark) darkBells() else lightBells()) {
        MaterialTheme(
            colorScheme = if (dark) darkScheme else lightScheme,
            typography = marketTypography,
            content = content,
        )
    }
}
