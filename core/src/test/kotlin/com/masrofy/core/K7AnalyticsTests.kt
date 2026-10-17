package com.masrofy.core

import com.masrofy.core.domain.AnalyticsDashboard
import com.masrofy.core.domain.Defaults
import com.masrofy.core.model.AppSettings
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.ThemeKey
import com.masrofy.core.model.WeeklyCsvColumn
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import java.time.Instant
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class K7AnalyticsTests {
    private val zone = ZoneId.of("Africa/Cairo")

    private fun state(): MasrofyState = MasrofyState(
        expenses = persistentListOf(
            Expense("1", 100.0, "طعام", null, created("2026-08-01T10:00:00Z"), true),
            Expense("2", 200.0, "مواصلات", null, created("2026-08-10T10:00:00Z"), true),
            Expense("3", 50.0, "طعام", null, created("2026-07-20T10:00:00Z"), true),
            Expense("4", 75.0, "فواتير", null, created("2026-08-14T20:00:00Z"), true),
            Expense("5", 25.0, "صحة", null, created("2026-08-15T01:00:00Z"), true),
        ),
        categories = Defaults.categories.toPersistentList(),
        settings = AppSettings(
            monthlyBudget = 500.0,
            categoryBudgets = mapOf("طعام" to 250.0, "مواصلات" to 300.0),
            budgetCycleStartedAt = created("2026-08-01T00:00:00Z"),
            weeklyCsvColumns = Defaults.weeklyCsvColumns,
            csvTemplates = Defaults.csvTemplates,
            availableBalance = 1000.0,
            balanceModeEnabled = true,
            activeTheme = ThemeKey.BLUE,
            lastLightTheme = ThemeKey.BLUE,
            onboardingCompleted = true,
            defaultCategory = Defaults.categories.first(),
        ),
    )

    @Test
    fun insightsUsesSingleMonthAndTrendSource() {
        val snapshot = AnalyticsDashboard.buildInsights(
            state(),
            created("2026-08-15T06:00:00Z"),
            zone,
        )

        assertEquals(400.0, snapshot.monthComparison.current)
        assertEquals(50.0, snapshot.monthComparison.previous)
        assertEquals(350.0, snapshot.monthComparison.difference)
        assertEquals(4, snapshot.categoryTotals.size)
        assertEquals("مواصلات", snapshot.categoryTotals.first().category)
        assertEquals(200.0, snapshot.categoryTotals.first().amount)
        assertEquals(500.0, snapshot.monthlyBudget)
        assertEquals(400.0, snapshot.monthlyBudgetSpent)
        assertEquals(6, snapshot.trend.size)
    }

    @Test
    fun weeklySummaryUsesSaturdayToFriday() {
        val summary = AnalyticsDashboard.buildWeekly(
            state(),
            created("2026-08-15T06:00:00Z"),
            zone,
        )

        assertEquals(25.0, summary.total)
        assertEquals(1, summary.expenses.size)
        assertEquals("صحة", summary.expenses.first().category)
        assertTrue(summary.start.toLocalDate().toString() == "2026-08-15")
        assertTrue(summary.end.toLocalDate().toString() == "2026-08-21")
    }

    @Test
    fun categoryBudgetProgressUsesActiveBudgetCycle() {
        val snapshot = AnalyticsDashboard.buildInsights(
            state(),
            created("2026-08-15T06:00:00Z"),
            zone,
        )

        val food = snapshot.categoryBudgets.first { it.category == "طعام" }
        assertEquals(100.0, food.spent)
        assertEquals(250.0, food.budget)
        assertEquals(40.0, food.percentage)
    }

    private fun created(value: String): Instant = Instant.parse(value)
}
