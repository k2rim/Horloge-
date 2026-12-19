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
data class HorlogeExtraColors(
    val liveGreen: Color,
    val liveGreenContainer: Color,
    val border: Color,
    val borderSubtle: Color,
    val surfaceElevated: Color,
    val mutedText: Color,
    val subtleText: Color,
    val dialFaceInner: Color,
    val dialFaceOuter: Color,
    val dialBezelLight: Color,
    val dialBezelDark: Color,
    val handPrimary: Color,
    val handSecond: Color,
    val alertRed: Color,
    val alertRedContainer: Color
)

private val DarkExtraColors = HorlogeExtraColors(
    liveGreen = JadeLive,
    liveGreenContainer = JadeContainer,
    border = ObsidianBorder,
    borderSubtle = ObsidianBorderSubtle,
    surfaceElevated = ObsidianSurfaceElevated,
    mutedText = SlateMuted,
    subtleText = SlateSubtle,
    dialFaceInner = Color(0xFF151B23),
    dialFaceOuter = Color(0xFF0C1015),
    dialBezelLight = Color(0xFF394252),
    dialBezelDark = Color(0xFF171D26),
    handPrimary = IvoryText,
    handSecond = ChampagneGold,
    alertRed = CoralAlert,
    alertRedContainer = CoralContainer
)

private val LightExtraColors = HorlogeExtraColors(
    liveGreen = JadeLight,
    liveGreenContainer = JadeLightContainer,
    border = PlatinumBorder,
    borderSubtle = PlatinumBorderSubtle,
    surfaceElevated = PlatinumSurfaceElevated,
    mutedText = GraphiteMuted,
    subtleText = GraphiteSubtle,
    dialFaceInner = Color(0xFFFFFFFF),
    dialFaceOuter = Color(0xFFEDEAE2),
    dialBezelLight = Color(0xFFC8C2B3),
    dialBezelDark = Color(0xFFECE9E1),
    handPrimary = CharcoalText,
    handSecond = BurnishedBronze,
    alertRed = CoralLight,
    alertRedContainer = CoralLightContainer
)

val LocalHorlogeColors = staticCompositionLocalOf { DarkExtraColors }

private val ObsidianDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = OnChampagneGold,
    primaryContainer = ChampagneGoldContainer,
    onPrimaryContainer = ChampagneGold,
    secondary = SteelBlue,
    onSecondary = OnSteelBlue,
    secondaryContainer = SteelBlueContainer,
    onSecondaryContainer = SteelBlue,
    tertiary = JadeLive,
    onTertiary = ObsidianBackground,
    tertiaryContainer = JadeContainer,
    onTertiaryContainer = JadeLive,
    background = ObsidianBackground,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceVariant,
    surfaceContainerHigh = ObsidianSurfaceElevated,
    surfaceContainerHighest = Color(0xFF28303E),
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorderSubtle,
    error = CoralAlert,
    onError = ObsidianBackground,
    errorContainer = CoralContainer,
    onErrorContainer = CoralAlert
)

private val PlatinumLightColorScheme = lightColorScheme(
    primary = BurnishedBronze,
    onPrimary = OnBurnishedBronze,
    primaryContainer = BurnishedBronzeContainer,
    onPrimaryContainer = BurnishedBronze,
    secondary = CobaltSteel,
    onSecondary = OnCobaltSteel,
    secondaryContainer = CobaltSteelContainer,
    onSecondaryContainer = CobaltSteel,
    tertiary = JadeLight,
    onTertiary = Color.White,
    tertiaryContainer = JadeLightContainer,
    onTertiaryContainer = JadeLight,
    background = PlatinumBackground,
    onBackground = CharcoalText,
    surface = PlatinumSurface,
    onSurface = CharcoalText,
    surfaceVariant = PlatinumSurfaceVariant,
    onSurfaceVariant = GraphiteMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAF9F6),
    surfaceContainer = PlatinumSurfaceVariant,
    surfaceContainerHigh = PlatinumSurfaceElevated,
    surfaceContainerHighest = Color(0xFFDAD5C9),
    outline = PlatinumBorder,
    outlineVariant = PlatinumBorderSubtle,
    error = CoralLight,
    onError = Color.White,
    errorContainer = CoralLightContainer,
    onErrorContainer = CoralLight
)

val HorlogeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HorlogeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ObsidianDarkColorScheme else PlatinumLightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalHorlogeColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = HorlogeShapes,
            content = content
        )
    }
}

object HorlogeThemeExtras {
    val colors: HorlogeExtraColors
        @Composable
        get() = LocalHorlogeColors.current
}
