package com.masrofy.app.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Immutable color palette for Masrofy's visual identity.
 *
 * Surface layer hierarchy (low → high elevation):
 *   background → surface → surfaceStrong → surfaceContainerHigh
 *
 * Semantic containers:
 *   successContainer / onSuccessContainer  — positive indicators, savings, budget under control
 *   dangerContainer  / onDangerContainer   — destructive actions, over-budget warnings
 */
data class MasrofyPalette(
    // Backgrounds & surfaces
    val background: Color,
    val surface: Color,
    val surfaceStrong: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,

    // Text
    val text: Color,
    val muted: Color,

    // Primary brand color (reserved for nav + primary CTA only)
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,

    // Border / outline
    val border: Color,

    // Semantic — danger
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,

    // Semantic — success / positive
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,

    // High-contrast inverted roles (Snackbars, Tooltips)
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val inversePrimary: Color,
)

val BluePalette = MasrofyPalette(
    background = Color(0xFFF7FAFD),
    surface = Color(0xFFEDF4FA),
    surfaceStrong = Color(0xFFDFECF6),
    surfaceContainerHigh = Color(0xFFCCE0F0),
    surfaceContainerHighest = Color(0xFFBDD8EC),

    text = Color(0xFF0A1E33),
    muted = Color(0xFF2A3E52),

    primary = Color(0xFF00629E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCFE5FF),
    onPrimaryContainer = Color(0xFF001D35),

    border = Color(0xFFB5D0E8),

    danger = Color(0xFFB3261E),
    dangerContainer = Color(0xFFF9DEDC),
    onDangerContainer = Color(0xFF8C1D18),

    success = Color(0xFF166D46),
    onSuccess = Color.White,
    successContainer = Color(0xFFD1F2E2),
    onSuccessContainer = Color(0xFF053B21),

    inverseSurface = Color(0xFF2E353B),
    inverseOnSurface = Color(0xFFF0F4F8),
    inversePrimary = Color(0xFF98CAFF),
)



val OceanPalette = MasrofyPalette(
    background = Color(0xFFF7FBFD),
    surface = Color(0xFFEDF7FB),
    surfaceStrong = Color(0xFFDCEFF6),
    surfaceContainerHigh = Color(0xFFC8E5F0),
    surfaceContainerHighest = Color(0xFFB8DFED),

    text = Color(0xFF0B2A39),
    muted = Color(0xFF2A4758),

    primary = Color(0xFF00658A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC3E8FE),
    onPrimaryContainer = Color(0xFF001E2C),

    border = Color(0xFFA8CFE3),

    danger = Color(0xFFB3261E),
    dangerContainer = Color(0xFFF9DEDC),
    onDangerContainer = Color(0xFF8C1D18),

    success = Color(0xFF176C50),
    onSuccess = Color.White,
    successContainer = Color(0xFFB7F0D8),
    onSuccessContainer = Color(0xFF002117),

    inverseSurface = Color(0xFF2B3438),
    inverseOnSurface = Color(0xFFEFF5F8),
    inversePrimary = Color(0xFF7CD0FF),
)

val MintPalette = MasrofyPalette(
    background = Color(0xFFF6FBF7),
    surface = Color(0xFFEDF7F1),
    surfaceStrong = Color(0xFFDCEFE4),
    surfaceContainerHigh = Color(0xFFC8E4D4),
    surfaceContainerHighest = Color(0xFFB5DCC7),

    text = Color(0xFF143629),
    muted = Color(0xFF2B4539),

    primary = Color(0xFF3C6B58),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBEF0D9),
    onPrimaryContainer = Color(0xFF002114),

    border = Color(0xFFB1D6C1),

    danger = Color(0xFFB3261E),
    dangerContainer = Color(0xFFF9DEDC),
    onDangerContainer = Color(0xFF8C1D18),

    success = Color(0xFF24683E),
    onSuccess = Color.White,
    successContainer = Color(0xFFBCF0D0),
    onSuccessContainer = Color(0xFF002112),

    inverseSurface = Color(0xFF2B3530),
    inverseOnSurface = Color(0xFFEEF6F1),
    inversePrimary = Color(0xFF8FD8B8),
)

val SunsetPalette = MasrofyPalette(
    background = Color(0xFFFFFAF8),
    surface = Color(0xFFFBF2EE),
    surfaceStrong = Color(0xFFF4E2D9),
    surfaceContainerHigh = Color(0xFFEDD0C2),
    surfaceContainerHighest = Color(0xFFE5C3B2),

    text = Color(0xFF442014),
    muted = Color(0xFF563A30),

    primary = Color(0xFF8B4A2F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCF),
    onPrimaryContainer = Color(0xFF370E03),

    border = Color(0xFFE6BCA9),

    danger = Color(0xFFB3261E),
    dangerContainer = Color(0xFFF9DEDC),
    onDangerContainer = Color(0xFF8C1D18),

    success = Color(0xFF2E6B46),
    onSuccess = Color.White,
    successContainer = Color(0xFFD4EDE1),
    onSuccessContainer = Color(0xFF0A3B1D),

    inverseSurface = Color(0xFF39302D),
    inverseOnSurface = Color(0xFFFCEEE9),
    inversePrimary = Color(0xFFFFB59B),
)

val DarkPalette = MasrofyPalette(
    // ── Flat-style surface stack (elevation = 0, تمييز بفروق لونية) ──
    background = Color(0xFF0A1220),           // تغيّر: 0xFF0B1320 → 0xFF0A1220
    surface = Color(0xFF131F35),              // تغيّر: 0xFF131F33 → 0xFF131F35
    surfaceStrong = Color(0xFF1B2B47),        // تغيّر: 0xFF1C2C47 → 0xFF1B2B47  (surfaceContainer)
    surfaceContainerHigh = Color(0xFF26395A), // تغيّر: 0xFF263C5F → 0xFF26395A
    surfaceContainerHighest = Color(0xFF324D79),

    text = Color(0xFFE6ECF7),                 // تغيّر: 0xFFE2EDF8 → 0xFFE6ECF7  (onSurface)
    muted = Color(0xFF9AA8C0),                // تغيّر: 0xFF9DB8D6 → 0xFF9AA8C0  (onSurfaceVariant)

    primary = Color(0xFF90CAF9),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFD1E4FF),

    border = Color(0xFF7C8AA5),               // تغيّر: 0xFF2E466B → 0xFF7C8AA5  (outline — للتلميحات فقط)

    danger = Color(0xFFFFB4AB),
    dangerContainer = Color(0xFF93000A),
    onDangerContainer = Color(0xFFFFDAD6),

    success = Color(0xFF98D9AC),
    onSuccess = Color(0xFF0A3B1D),
    successContainer = Color(0xFF1B5230),
    onSuccessContainer = Color(0xFFB7F0D8),

    inverseSurface = Color(0xFFE2EDF8),
    inverseOnSurface = Color(0xFF0B1320),
    inversePrimary = Color(0xFF00629E),
)

val OledBlackPalette = MasrofyPalette(
    background = Color(0xFF000000),
    surface = Color(0xFF0E0E12),
    surfaceStrong = Color(0xFF18181E),
    surfaceContainerHigh = Color(0xFF26262E),
    surfaceContainerHighest = Color(0xFF353540),

    text = Color(0xFFF5F5F7),
    muted = Color(0xFFAEB2BE),

    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF002B55),
    primaryContainer = Color(0xFF00427A),
    onPrimaryContainer = Color(0xFFD2E3FC),

    border = Color(0xFF3E3E48),

    danger = Color(0xFFFF8585),
    dangerContainer = Color(0xFF4A0006),
    onDangerContainer = Color(0xFFFFDAD6),

    success = Color(0xFF66BB6A),
    onSuccess = Color(0xFF003915),
    successContainer = Color(0xFF0D3D1A),
    onSuccessContainer = Color(0xFFC8E6C9),

    inverseSurface = Color(0xFFE4E4EC),
    inverseOnSurface = Color(0xFF121216),
    inversePrimary = Color(0xFF1A73E8),
)

/**
 * Theme tokens for charts and data visualization.
 */
data class ChartPalette(
    val primaryBar: Color,
    val secondaryBar: Color,
    val gridLine: Color,
    val axisText: Color,
    val valueText: Color,
)

val MasrofyPalette.chartPalette: ChartPalette
    get() = ChartPalette(
        primaryBar = primary,
        secondaryBar = primary.copy(alpha = 0.45f),
        gridLine = border.copy(alpha = 0.35f),
        axisText = muted,
        valueText = text,
    )

val LocalChartPalette = staticCompositionLocalOf<ChartPalette> {
    BluePalette.chartPalette
}
