package com.ziadev.nida.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val NidaLightScheme = lightColorScheme(
    primary = NidaPalette.AccentLight,
    onPrimary = NidaPalette.PaperLight,
    primaryContainer = NidaPalette.AccentContainerLight,
    onPrimaryContainer = NidaPalette.InkLight,
    secondary = NidaPalette.InkMutedLight,
    onSecondary = NidaPalette.PaperLight,
    secondaryContainer = NidaPalette.PaperElevatedLight,
    onSecondaryContainer = NidaPalette.InkLight,
    background = NidaPalette.PaperLight,
    onBackground = NidaPalette.InkLight,
    surface = NidaPalette.PaperLight,
    onSurface = NidaPalette.InkLight,
    surfaceVariant = NidaPalette.PaperElevatedLight,
    onSurfaceVariant = NidaPalette.InkMutedLight,
    surfaceContainerLowest = NidaPalette.PaperLight,
    surfaceContainerLow = NidaPalette.PaperLowLight,
    surfaceContainer = NidaPalette.PaperElevatedLight,
    surfaceContainerHigh = NidaPalette.PaperElevatedLight,
    surfaceContainerHighest = NidaPalette.RuleLight,
    outline = NidaPalette.RuleLight,
    outlineVariant = NidaPalette.RuleLight,
    error = NidaPalette.AlertLight,
    onError = NidaPalette.PaperLight,
    errorContainer = NidaPalette.AlertContainerLight,
    onErrorContainer = NidaPalette.AlertLight
)

private val NidaDarkScheme = darkColorScheme(
    primary = NidaPalette.AccentDark,
    onPrimary = NidaPalette.PaperDark,
    primaryContainer = NidaPalette.AccentContainerDark,
    onPrimaryContainer = NidaPalette.InkDark,
    secondary = NidaPalette.InkMutedDark,
    onSecondary = NidaPalette.PaperDark,
    secondaryContainer = NidaPalette.PaperElevatedDark,
    onSecondaryContainer = NidaPalette.InkDark,
    background = NidaPalette.PaperDark,
    onBackground = NidaPalette.InkDark,
    surface = NidaPalette.PaperDark,
    onSurface = NidaPalette.InkDark,
    surfaceVariant = NidaPalette.PaperElevatedDark,
    onSurfaceVariant = NidaPalette.InkMutedDark,
    surfaceContainerLowest = NidaPalette.PaperDark,
    surfaceContainerLow = NidaPalette.PaperLowDark,
    surfaceContainer = NidaPalette.PaperElevatedDark,
    surfaceContainerHigh = NidaPalette.PaperElevatedDark,
    surfaceContainerHighest = NidaPalette.RuleDark,
    outline = NidaPalette.RuleDark,
    outlineVariant = NidaPalette.RuleDark,
    error = NidaPalette.AlertDark,
    onError = NidaPalette.PaperDark,
    errorContainer = NidaPalette.AlertContainerDark,
    onErrorContainer = NidaPalette.AlertDark
)

/**
 * NIDA Material 3 theme.
 * Dynamic color is intentionally OFF (§7.0) so the paper/ink/green-accent brand stays consistent.
 * Forced RTL layout direction ensures authentic Arabic-first typesetting (§7.6).
 */
@Composable
fun NidaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NidaDarkScheme else NidaLightScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NidaTypography,
            shapes = NidaShapes,
            content = content
        )
    }
}
