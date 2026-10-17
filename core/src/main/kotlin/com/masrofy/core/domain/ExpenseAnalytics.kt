package com.masrofy.core.domain

import com.masrofy.core.model.CategoryAmount
import com.masrofy.core.model.CategoryBudgetProgress
import com.masrofy.core.model.DayOfWeekSpending
import com.masrofy.core.model.Expense
import com.masrofy.core.model.FinancialKpis
import com.masrofy.core.model.HistoryDateFilter
import com.masrofy.core.model.InsightsPeriod
import com.masrofy.core.model.MonthComparison
import com.masrofy.core.model.MonthlyTrendItem
import com.masrofy.core.model.WeekRange
import com.masrofy.core.model.WeeklySummary
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object ExpenseAnalytics {
    private val arabicLocale = Locale.forLanguageTag("ar-EG")

    fun monthKey(date: LocalDate): String = "%04d-%02d".format(Locale.ROOT, date.year, date.monthValue)

    fun localDate(expense: Expense, zone: ZoneId): LocalDate = expense.createdAt.atZone(zone).toLocalDate()

    fun monthlyExpenses(expenses: List<Expense>, date: LocalDate, zone: ZoneId): List<Expense> {
        val target = YearMonth.from(date)
        return expenses.filter { YearMonth.from(localDate(it, zone)) == target }
    }

    fun weekRange(anchor: LocalDate, zone: ZoneId): WeekRange {
        val start = anchor.minusDays(((anchor.dayOfWeek.value - Defaults.WEEK_START_DAY.value + 7) % 7).toLong())
        val startZdt = start.atStartOfDay(zone)
        val endZdt = start.plusDays(6).atTime(23, 59, 59, 999_000_000).atZone(zone)
        return WeekRange(startZdt, endZdt)
    }

    fun weeklyExpenses(expenses: List<Expense>, anchor: LocalDate, zone: ZoneId): List<Expense> {
        val range = weekRange(anchor, zone)
        return expenses.filter { expense ->
            val instant = expense.createdAt
            instant >= range.start.toInstant() && instant <= range.end.toInstant()
        }
    }

    fun weeklySummary(expenses: List<Expense>, anchor: LocalDate, zone: ZoneId): WeeklySummary {
        val range = weekRange(anchor, zone)
        val week = weeklyExpenses(expenses, anchor, zone)
        return WeeklySummary(range.start, range.end, week, totalAmount(week), categoryTotals(week))
    }

    fun budgetCycleExpenses(expenses: List<Expense>, cycleStartedAt: Instant?, today: LocalDate, zone: ZoneId): List<Expense> {
        if (cycleStartedAt == null) return monthlyExpenses(expenses, today, zone)
        val end = today.atTime(23, 59, 59, 999_000_000).atZone(zone).toInstant()
        return expenses.filter { it.createdAt >= cycleStartedAt && it.createdAt <= end }
    }

    fun totalAmount(expenses: List<Expense>): Double = expenses.sumOf(Expense::amount)

    fun categoryTotals(expenses: List<Expense>): List<CategoryAmount> = expenses
        .groupingBy(Expense::category)
        .fold(0.0) { acc, expense -> acc + expense.amount }
        .map { (category, amount) -> CategoryAmount(category, amount) }
        .sortedByDescending(CategoryAmount::amount)

    fun personTotals(expenses: List<Expense>, personMap: Map<String, String>): List<com.masrofy.core.model.PersonAmount> = expenses
        .filter { it.personId != null && personMap.containsKey(it.personId) }
        .groupBy { it.personId!! }
        .map { (personId, items) ->
            com.masrofy.core.model.PersonAmount(
                personId = personId,
                personName = personMap[personId].orEmpty(),
                amount = items.sumOf { it.amount },
                count = items.size,
            )
        }
        .sortedByDescending { it.amount }

    fun categoryBudgetProgress(
        expenses: List<Expense>,
        categories: List<String>,
        budgets: Map<String, Double>,
        today: LocalDate,
        cycleStartedAt: Instant?,
        zone: ZoneId,
    ): List<CategoryBudgetProgress> {
        val totals = categoryTotals(budgetCycleExpenses(expenses, cycleStartedAt, today, zone)).associate { it.category to it.amount }
        return categories.map { category ->
            val budget = budgets[category] ?: 0.0
            val spent = totals[category] ?: 0.0
            CategoryBudgetProgress(category, spent, budget, if (budget > 0.0) spent / budget * 100.0 else 0.0)
        }
    }

    fun filterExpenses(
        expenses: List<Expense>,
        query: String,
        filter: HistoryDateFilter,
        now: Instant,
        zone: ZoneId,
        category: String = "all",
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        personMap: Map<String, String> = emptyMap(),
    ): List<Expense> {
        val localNow = now.atZone(zone)
        val dayStart = localNow.toLocalDate().atStartOfDay(zone)
        val dayEnd = localNow.toLocalDate().atTime(23, 59, 59, 999_000_000).atZone(zone)
        val week = weekRange(localNow.toLocalDate(), zone)
        val month = YearMonth.from(localNow)
        val normalizedQuery = query.trim().lowercase(arabicLocale)

        return expenses.filter { expense ->
            val instant = expense.createdAt
            val matchesDate = when (filter) {
                HistoryDateFilter.ALL -> true
                HistoryDateFilter.TODAY -> instant >= dayStart.toInstant() && instant <= dayEnd.toInstant()
                HistoryDateFilter.WEEK -> instant >= week.start.toInstant() && instant <= week.end.toInstant()
                HistoryDateFilter.MONTH -> YearMonth.from(expense.createdAt.atZone(zone)) == month
                HistoryDateFilter.CUSTOM -> {
                    val afterStart = startDate == null || !expense.createdAt.isBefore(startDate.atStartOfDay(zone).toInstant())
                    val beforeEnd = endDate == null || !expense.createdAt.isAfter(endDate.atTime(23, 59, 59, 999_000_000).atZone(zone).toInstant())
                    afterStart && beforeEnd
                }
            }
            val personName = expense.personId?.let { personMap[it] }.orEmpty()
            val haystack = "${expense.category} ${expense.note.orEmpty()} ${expense.amount} $personName #$personName".lowercase(arabicLocale)
            matchesDate && (category == "all" || expense.category == category) && (normalizedQuery.isEmpty() || haystack.contains(normalizedQuery))
        }
    }

    fun monthComparison(expenses: List<Expense>, date: LocalDate, zone: ZoneId): MonthComparison {
        val current = totalAmount(monthlyExpenses(expenses, date, zone))
        val previous = totalAmount(monthlyExpenses(expenses, date.minusMonths(1), zone))
        val difference = current - previous
        return MonthComparison(current, previous, difference, if (previous > 0.0) difference / previous * 100.0 else null)
    }

    fun monthlyTrend(expenses: List<Expense>, count: Int, until: LocalDate, zone: ZoneId): List<MonthlyTrendItem> {
        require(count > 0)
        val formatter = DateTimeFormatter.ofPattern("MMM", arabicLocale)
        return (0 until count).map { index ->
            val month = YearMonth.from(until).minusMonths((count - 1 - index).toLong())
            val representative = month.atDay(1)
            MonthlyTrendItem(
                key = monthKey(representative),
                label = formatter.format(representative),
                amount = totalAmount(monthlyExpenses(expenses, representative, zone)),
            )
        }
    }

    /** فلترة المصاريف وفق نطاق زمني محدد (InsightsPeriod). */
    fun periodExpenses(
        expenses: List<Expense>,
        period: InsightsPeriod,
        now: Instant,
        zone: ZoneId,
    ): List<Expense> {
        val today = now.atZone(zone).toLocalDate()
        return when (period) {
            InsightsPeriod.THIS_MONTH -> monthlyExpenses(expenses, today, zone)
            InsightsPeriod.THIS_WEEK -> weeklyExpenses(expenses, today, zone)
            InsightsPeriod.LAST_30_DAYS -> {
                val start = today.minusDays(29).atStartOfDay(zone).toInstant()
                val end = today.atTime(23, 59, 59, 999_000_000).atZone(zone).toInstant()
                expenses.filter { it.createdAt >= start && it.createdAt <= end }
            }
            InsightsPeriod.ALL_TIME -> expenses
        }
    }

    /**
     * توزيع الإنفاق حسب أيام الأسبوع.
     * يرتب الأيام ابتداءً من السبت (dayOfWeek=SATURDAY) وصولاً إلى الجمعة.
     */
    fun dayOfWeekSpending(
        expenses: List<Expense>,
        zone: ZoneId,
        locale: Locale = Locale.forLanguageTag("ar-EG"),
    ): List<DayOfWeekSpending> {
        // ترتيب من السبت إلى الجمعة
        val orderedDays = listOf(
            DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY,
        )
        val formatter = DateTimeFormatter.ofPattern("EEE", locale)

        // تجميع الإنفاق حسب اليوم
        val grouped = expenses.groupBy { expense ->
            expense.createdAt.atZone(zone).dayOfWeek
        }

        return orderedDays.mapIndexed { index, dayOfWeek ->
            val dayExpenses = grouped[dayOfWeek] ?: emptyList()
            val dayName = dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, locale)
            DayOfWeekSpending(
                dayIndex = index + 1,
                dayName = dayName,
                amount = dayExpenses.sumOf { it.amount },
                count = dayExpenses.size,
            )
        }
    }

    /**
     * حساب المؤشرات المالية الرئيسية (KPIs) لفترة محددة.
     */
    fun financialKpis(
        expenses: List<Expense>,
        zone: ZoneId,
        locale: Locale = Locale.forLanguageTag("ar-EG"),
    ): FinancialKpis {
        if (expenses.isEmpty()) {
            return FinancialKpis(
                dailyAverage = 0.0,
                highestDayAmount = 0.0,
                highestDayName = "—",
                transactionCount = 0,
                largestSingleExpense = 0.0,
                largestSingleExpenseLabel = "—",
            )
        }

        // متوسط إنفاق يومي = إجمالي / عدد أيام متميزة بها إنفاق
        val total = expenses.sumOf { it.amount }
        val distinctDays = expenses.map { it.createdAt.atZone(zone).toLocalDate() }.toSet()
        val dailyAverage = if (distinctDays.isNotEmpty()) total / distinctDays.size else 0.0

        // أعلى يوم إنفاقاً
        val dayTotals = expenses.groupBy { it.createdAt.atZone(zone).toLocalDate() }
            .mapValues { (_, items) -> items.sumOf { it.amount } }
        val topDay = dayTotals.maxByOrNull { it.value }
        val highestDayAmount = topDay?.value ?: 0.0
        val highestDayName = topDay?.key?.let {
            val formatter = DateTimeFormatter.ofPattern("EEEE", locale)
            formatter.format(it)
        } ?: "—"

        // أكبر مصروف منفرد
        val largestExpense = expenses.maxByOrNull { it.amount }
        val largestSingleExpense = largestExpense?.amount ?: 0.0
        val largestSingleExpenseLabel = largestExpense?.let {
            it.note?.takeIf { n -> n.isNotBlank() } ?: it.category
        } ?: "—"

        return FinancialKpis(
            dailyAverage = dailyAverage,
            highestDayAmount = highestDayAmount,
            highestDayName = highestDayName,
            transactionCount = expenses.size,
            largestSingleExpense = largestSingleExpense,
            largestSingleExpenseLabel = largestSingleExpenseLabel,
        )
    }
}
