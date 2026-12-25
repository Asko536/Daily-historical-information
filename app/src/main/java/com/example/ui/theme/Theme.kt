package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ColorShiftDark = androidx.compose.ui.graphics.Color(0xFF3E342A)

private val ChronicleDarkColorScheme = darkColorScheme(
    primary = WaxRoseDark,
    onPrimary = WaxRoseOnDark,
    primaryContainer = WaxRoseContainerDark,
    onPrimaryContainer = WaxRoseOnContainerDark,
    secondary = GoldLeafDark,
    onSecondary = GoldLeafOnDark,
    secondaryContainer = GoldLeafContainerDark,
    onSecondaryContainer = GoldLeafOnContainerDark,
    tertiary = VerdigrisDark,
    onTertiary = VerdigrisOnDark,
    tertiaryContainer = VerdigrisContainerDark,
    onTertiaryContainer = VerdigrisOnContainerDark,
    background = NightStudyBackground,
    onBackground = WarmParchmentInk,
    surface = NightStudySurface,
    onSurface = WarmParchmentInk,
    surfaceVariant = NightStudySurfaceHigh,
    onSurfaceVariant = WarmMutedInk,
    surfaceContainerLowest = NightStudyBackground,
    surfaceContainerLow = NightStudySurface,
    surfaceContainer = NightStudyCard,
    surfaceContainerHigh = NightStudySurfaceHigh,
    surfaceContainerHighest = ColorShiftDark,
    outline = NightStudyOutline,
    outlineVariant = NightStudyOutlineVariant,
)

private val ChronicleLightColorScheme = lightColorScheme(
    primary = WaxCrimson,
    onPrimary = WarmWhite,
    primaryContainer = WaxCrimsonContainer,
    onPrimaryContainer = WaxCrimsonOnContainer,
    secondary = AntiqueBrass,
    onSecondary = WarmWhite,
    secondaryContainer = AntiqueBrassContainer,
    onSecondaryContainer = AntiqueBrassOnContainer,
    tertiary = ArchiveSlate,
    onTertiary = WarmWhite,
    tertiaryContainer = ArchiveSlateContainer,
    onTertiaryContainer = ArchiveSlateOnContainer,
    background = ParchmentBackground,
    onBackground = IronGallInk,
    surface = ParchmentSurface,
    onSurface = IronGallInk,
    surfaceVariant = ParchmentSurfaceHigh,
    onSurfaceVariant = MutedSepiaInk,
    surfaceContainerLowest = ParchmentCard,
    surfaceContainerLow = ParchmentBackground,
    surfaceContainer = ParchmentSurface,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    surfaceContainerHighest = ParchmentOutlineVariant,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineVariant,
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Composable
fun ChronicleTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDarkTheme) ChronicleDarkColorScheme else ChronicleLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ChronicleTypography,
        shapes = ChronicleShapes,
        content = content,
    )
}
