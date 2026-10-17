package com.masrofy.core.model

/** نموذج إعدادات التطبيق والسمة البصرية. */

enum class ThemeKey {
    BLUE,
    OCEAN,
    MINT,
    SUNSET,
    DARK,
    OLED_BLACK,
}

data class AppSettings(
    val monthlyBudget: Double,
    val categoryBudgets: Map<String, Double>,
    val budgetCycleStartedAt: java.time.Instant?,
    val weeklyCsvColumns: List<WeeklyCsvColumn>,
    val csvTemplates: List<CsvTemplate>,
    val availableBalance: Double,
    val balanceModeEnabled: Boolean,
    val activeTheme: ThemeKey,
    val lastLightTheme: ThemeKey,
    val onboardingCompleted: Boolean,
    val defaultCategory: String,
)
