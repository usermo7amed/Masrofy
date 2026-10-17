package com.masrofy.core.domain

import com.masrofy.core.model.AppSettings
import com.masrofy.core.model.CsvTemplate
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.ThemeKey
import com.masrofy.core.model.WeeklyCsvColumn
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

object Defaults {
    const val STATE_VERSION = 1
    val WEEK_START_DAY = java.time.DayOfWeek.SATURDAY

    val categories: List<String> = listOf("طعام", "مواصلات", "فواتير", "تسوق", "صحة")

    val weeklyCsvColumns = listOf(
        WeeklyCsvColumn.DATE,
        WeeklyCsvColumn.CATEGORY,
        WeeklyCsvColumn.AMOUNT,
        WeeklyCsvColumn.NOTE,
        WeeklyCsvColumn.PERSON,
        WeeklyCsvColumn.TAG,
    )

    val csvTemplates = listOf(
        CsvTemplate("default-full", "كامل", weeklyCsvColumns),
        CsvTemplate("default-compact", "مختصر", listOf(WeeklyCsvColumn.DATE, WeeklyCsvColumn.CATEGORY, WeeklyCsvColumn.AMOUNT)),
        CsvTemplate("default-accounting", "للمحاسبة", listOf(WeeklyCsvColumn.DATE, WeeklyCsvColumn.AMOUNT, WeeklyCsvColumn.CATEGORY)),
    )

    fun initialState(): MasrofyState = MasrofyState(
        expenses = persistentListOf(),
        categories = categories.toImmutableList(),
        settings = AppSettings(
            monthlyBudget = 0.0,
            categoryBudgets = emptyMap(),
            budgetCycleStartedAt = null,
            weeklyCsvColumns = weeklyCsvColumns,
            csvTemplates = csvTemplates,
            availableBalance = 0.0,
            balanceModeEnabled = false,
            activeTheme = ThemeKey.BLUE,
            lastLightTheme = ThemeKey.BLUE,
            onboardingCompleted = false,
            defaultCategory = categories.first(),
        ),
    )
}
