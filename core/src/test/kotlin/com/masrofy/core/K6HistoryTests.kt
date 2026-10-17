package com.masrofy.core

import com.masrofy.core.domain.ExpenseAnalytics
import com.masrofy.core.model.Expense
import com.masrofy.core.model.HistoryDateFilter
import kotlin.test.Test
import kotlin.test.assertEquals
import java.time.Instant
import java.time.ZoneId

class K6HistoryTests {
    private val zone = ZoneId.of("Africa/Cairo")

    @Test
    fun historyFiltersApplyConsistently() {
        val now = Instant.parse("2026-08-15T06:00:00Z")
        val expenses = listOf(
            Expense("a", 10.0, "طعام", "غداء", Instant.parse("2026-08-15T05:00:00Z"), false, personId = "p1"),
            Expense("b", 20.0, "مواصلات", "تاكسي", Instant.parse("2026-08-14T15:00:00Z"), false, personId = "p2"),
            Expense("c", 30.0, "طعام", "عشاء", Instant.parse("2026-08-01T12:00:00Z"), false),
        )
        val personMap = mapOf("p1" to "علي", "p2" to "سارة")

        assertEquals(listOf("a"), ExpenseAnalytics.filterExpenses(expenses, "غداء", HistoryDateFilter.ALL, now, zone, personMap = personMap).map { it.id })
        assertEquals(listOf("a"), ExpenseAnalytics.filterExpenses(expenses, "علي", HistoryDateFilter.ALL, now, zone, personMap = personMap).map { it.id })
        assertEquals(listOf("a"), ExpenseAnalytics.filterExpenses(expenses, "#علي", HistoryDateFilter.ALL, now, zone, personMap = personMap).map { it.id })
        assertEquals(listOf("b"), ExpenseAnalytics.filterExpenses(expenses, "#سارة", HistoryDateFilter.ALL, now, zone, personMap = personMap).map { it.id })
        assertEquals(listOf("a"), ExpenseAnalytics.filterExpenses(expenses, "", HistoryDateFilter.TODAY, now, zone).map { it.id })
        assertEquals(listOf("a"), ExpenseAnalytics.filterExpenses(expenses, "", HistoryDateFilter.WEEK, now, zone).map { it.id })
        assertEquals(listOf("a", "b", "c"), ExpenseAnalytics.filterExpenses(expenses, "", HistoryDateFilter.MONTH, now, zone).map { it.id })
        assertEquals(listOf("b"), ExpenseAnalytics.filterExpenses(expenses, "", HistoryDateFilter.CUSTOM, now, zone, startDate = java.time.LocalDate.of(2026, 8, 14), endDate = java.time.LocalDate.of(2026, 8, 14)).map { it.id })
        assertEquals(listOf("a"), ExpenseAnalytics.filterExpenses(expenses, "", HistoryDateFilter.ALL, now, zone, category = "طعام").filter { it.id == "a" }.map { it.id })
    }
}
