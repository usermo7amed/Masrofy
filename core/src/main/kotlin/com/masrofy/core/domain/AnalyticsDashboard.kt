package com.masrofy.core.domain

import com.masrofy.core.model.CategoryAmount
import com.masrofy.core.model.CategoryBudgetProgress
import com.masrofy.core.model.DayOfWeekSpending
import com.masrofy.core.model.FinancialKpis
import com.masrofy.core.model.InsightsPeriod
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.MonthComparison
import com.masrofy.core.model.MonthlyTrendItem
import com.masrofy.core.model.PersonAmount
import com.masrofy.core.model.WeeklySummary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Single source of truth for values shown by the analytics and weekly screens.
 * The UI only renders this immutable snapshot.
 */
object AnalyticsDashboard {
    data class InsightsSnapshot(
        val month: LocalDate,
        val monthComparison: MonthComparison,
        val trend: List<MonthlyTrendItem>,
        // --- الفترة المختارة ---
        val selectedPeriod: InsightsPeriod = InsightsPeriod.THIS_MONTH,
        // --- بيانات الشهر الحالي (ثابتة لـ OverviewCard و BudgetCard) ---
        val categoryTotals: List<CategoryAmount>,
        val categoryBudgets: List<CategoryBudgetProgress>,
        val monthlyBudget: Double,
        val monthlyBudgetSpent: Double,
        val personTotals: List<PersonAmount> = emptyList(),
        // --- بيانات الفترة المحددة (تتغير بتغيير الفلتر) ---
        val periodCategoryTotals: List<CategoryAmount> = emptyList(),
        val periodPersonTotals: List<PersonAmount> = emptyList(),
        val periodTotal: Double = 0.0,
        // --- مؤشرات KPIs ---
        val financialKpis: FinancialKpis = FinancialKpis(0.0, 0.0, "—", 0, 0.0, "—"),
        // --- توزيع الأيام ---
        val dayOfWeekSpending: List<DayOfWeekSpending> = emptyList(),
    )

    fun buildInsights(
        state: MasrofyState,
        now: Instant,
        zone: ZoneId,
        trendCount: Int = 6,
        period: InsightsPeriod = InsightsPeriod.THIS_MONTH,
    ): InsightsSnapshot {
        val today = now.atZone(zone).toLocalDate()
        val monthExpenses = ExpenseAnalytics.monthlyExpenses(state.expenses, today, zone)
        val comparison = ExpenseAnalytics.monthComparison(state.expenses, today, zone)
        val trend = ExpenseAnalytics.monthlyTrend(state.expenses, trendCount, today, zone)
        val categoryTotals = ExpenseAnalytics.categoryTotals(monthExpenses)
        val categoryBudgets = ExpenseAnalytics.categoryBudgetProgress(
            expenses = state.expenses,
            categories = state.categories,
            budgets = state.settings.categoryBudgets,
            today = today,
            cycleStartedAt = state.settings.budgetCycleStartedAt,
            zone = zone,
        )
        val personMap = state.personTags.associate { it.id to it.name }
        val personTotals = ExpenseAnalytics.personTotals(
            expenses = monthExpenses,
            personMap = personMap,
        )

        // بيانات الفترة المحددة
        val periodExpenses = ExpenseAnalytics.periodExpenses(state.expenses, period, now, zone)
        val periodCategoryTotals = ExpenseAnalytics.categoryTotals(periodExpenses)
        val periodPersonTotals = ExpenseAnalytics.personTotals(periodExpenses, personMap)
        val periodTotal = ExpenseAnalytics.totalAmount(periodExpenses)

        // KPIs و توزيع الأيام على بيانات الفترة
        val kpis = ExpenseAnalytics.financialKpis(periodExpenses, zone)
        val dowSpending = ExpenseAnalytics.dayOfWeekSpending(periodExpenses, zone)

        return InsightsSnapshot(
            month = today,
            monthComparison = comparison,
            trend = trend,
            selectedPeriod = period,
            categoryTotals = categoryTotals,
            categoryBudgets = categoryBudgets,
            monthlyBudget = state.settings.monthlyBudget,
            monthlyBudgetSpent = comparison.current,
            personTotals = personTotals,
            periodCategoryTotals = periodCategoryTotals,
            periodPersonTotals = periodPersonTotals,
            periodTotal = periodTotal,
            financialKpis = kpis,
            dayOfWeekSpending = dowSpending,
        )
    }

    fun buildWeekly(
        state: MasrofyState,
        now: Instant,
        zone: ZoneId,
    ): WeeklySummary {
        val today = now.atZone(zone).toLocalDate()
        return ExpenseAnalytics.weeklySummary(state.expenses, today, zone)
    }
}
