package com.masrofy.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.masrofy.core.model.ThemeKey

/**
 * Maps a [MasrofyPalette] to a Material 3 light color scheme.
 *
 * Surface hierarchy (lowest → highest elevation):
 *   surfaceContainerLowest  = background
 *   surfaceContainerLow     = surface
 *   surfaceContainer        = surfaceStrong
 *   surfaceContainerHigh    = palette.surfaceContainerHigh
 *   surfaceContainerHighest = slightly darker than surfaceContainerHigh
 *
 * Semantic roles:
 *   tertiary / tertiaryContainer → success / successContainer (positive indicators)
 *   error    / errorContainer    → danger  / dangerContainer  (destructive actions, warnings)
 */
private fun lightScheme(palette: MasrofyPalette) = lightColorScheme(
    primary = palette.primary,
    onPrimary = palette.onPrimary,
    primaryContainer = palette.primaryContainer,
    onPrimaryContainer = palette.onPrimaryContainer,

    secondary = palette.primary,
    onSecondary = palette.onPrimary,
    secondaryContainer = palette.surfaceStrong,
    onSecondaryContainer = palette.text,

    // Tertiary → success / positive semantic
    tertiary = palette.success,
    onTertiary = palette.onSuccess,
    tertiaryContainer = palette.successContainer,
    onTertiaryContainer = palette.onSuccessContainer,

    background = palette.background,
    onBackground = palette.text,

    // Surface tonal elevation stack
    surface = palette.surface,
    onSurface = palette.text,
    surfaceVariant = palette.surfaceStrong,
    onSurfaceVariant = palette.muted,
    surfaceContainerLowest = palette.background,
    surfaceContainerLow = palette.surface,
    surfaceContainer = palette.surfaceStrong,
    surfaceContainerHigh = palette.surfaceContainerHigh,
    surfaceContainerHighest = palette.surfaceContainerHighest,

    inverseSurface = palette.inverseSurface,
    inverseOnSurface = palette.inverseOnSurface,
    inversePrimary = palette.inversePrimary,

    outline = palette.border,
    outlineVariant = palette.border.copy(alpha = 0.5f),

    // Error → danger / destructive semantic
    error = palette.danger,
    onError = Color.White,
    errorContainer = palette.dangerContainer,
    onErrorContainer = palette.onDangerContainer,
)

private fun darkScheme(palette: MasrofyPalette) = darkColorScheme(
    primary = palette.primary,
    onPrimary = palette.onPrimary,
    primaryContainer = palette.primaryContainer,
    onPrimaryContainer = palette.onPrimaryContainer,

    secondary = palette.primary,
    onSecondary = palette.onPrimary,
    secondaryContainer = palette.surfaceStrong,
    onSecondaryContainer = palette.text,

    // Tertiary → success / positive semantic
    tertiary = palette.success,
    onTertiary = palette.onSuccess,
    tertiaryContainer = palette.successContainer,
    onTertiaryContainer = palette.onSuccessContainer,

    background = palette.background,
    onBackground = palette.text,

    // Surface tonal elevation stack
    surface = palette.surface,
    onSurface = palette.text,
    surfaceVariant = palette.surfaceStrong,
    onSurfaceVariant = palette.muted,
    surfaceContainerLowest = palette.background,
    surfaceContainerLow = palette.surface,
    surfaceContainer = palette.surfaceStrong,
    surfaceContainerHigh = palette.surfaceContainerHigh,
    surfaceContainerHighest = palette.surfaceContainerHighest,

    inverseSurface = palette.inverseSurface,
    inverseOnSurface = palette.inverseOnSurface,
    inversePrimary = palette.inversePrimary,

    outline = palette.border,
    outlineVariant = palette.border.copy(alpha = 0.5f),

    // Error → danger / destructive semantic (M3 Tone 80 error paired with Tone 20 onError)
    error = palette.danger,
    onError = Color(0xFF690005),
    errorContainer = palette.dangerContainer,
    onErrorContainer = palette.onDangerContainer,
)

fun paletteFor(theme: ThemeKey, systemDark: Boolean = false): MasrofyPalette = when (theme) {
    ThemeKey.BLUE -> BluePalette
    ThemeKey.OCEAN -> OceanPalette
    ThemeKey.MINT -> MintPalette
    ThemeKey.SUNSET -> SunsetPalette
    ThemeKey.DARK -> DarkPalette
    ThemeKey.OLED_BLACK -> OledBlackPalette
}

@Composable
fun MasrofyTheme(
    theme: ThemeKey = ThemeKey.BLUE,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = theme == ThemeKey.DARK || theme == ThemeKey.OLED_BLACK
    val palette = paletteFor(theme, systemDark)
    val context = LocalContext.current

    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> darkScheme(palette)
        else -> lightScheme(palette)
    }

    val chartPalette = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        ChartPalette(
            primaryBar = colors.primary,
            secondaryBar = colors.primary.copy(alpha = 0.45f),
            gridLine = colors.outline.copy(alpha = 0.35f),
            axisText = colors.onSurfaceVariant,
            valueText = colors.onSurface,
        )
    } else {
        palette.chartPalette
    }

    CompositionLocalProvider(
        LocalChartPalette provides chartPalette,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colors,
            motionScheme = MotionScheme.expressive(),
            shapes = MasrofyShapes,
            typography = MasrofyTypography,
            content = content,
        )
    }
}
