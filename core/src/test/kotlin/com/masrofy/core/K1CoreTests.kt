package com.masrofy.core

import kotlin.test.Test
import com.masrofy.core.domain.Defaults
import com.masrofy.core.domain.ExpenseAnalytics
import com.masrofy.core.domain.ExpenseOperations
import com.masrofy.core.domain.StateValidator
import com.masrofy.core.model.HistoryDateFilter
import com.masrofy.core.model.ThemeKey
import com.masrofy.core.util.InputNormalization
import kotlinx.collections.immutable.persistentListOf
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private fun assertEquals(expected: Any?, actual: Any?, message: String) {
    if (expected != actual) error("$message\nexpected=$expected\nactual=$actual")
}
private fun assertTrue(value: Boolean, message: String) { if (!value) error(message) }
private fun assertThrows(message: String, block: () -> Unit) {
    try { block() } catch (_: Throwable) { return }
    error("Expected exception: $message")
}

@Test
fun coreRulesPass() {
    val zone = ZoneId.of("Africa/Cairo")
    var state = Defaults.initialState()

    val now = Instant.parse("2026-08-14T09:00:00Z")
    val expense1 = com.masrofy.core.model.Expense("1", 40.0, "طعام", "غداء", now, false)
    state = ExpenseOperations.setBalanceMode(state, true)
    state = ExpenseOperations.setAvailableBalance(state, 100.0)
    state = ExpenseOperations.add(state, expense1)
    assertEquals(60.0, state.settings.availableBalance, "balance after add")
    assertEquals(true, state.expenses.single().balanceApplied, "balanceApplied after add")

    state = ExpenseOperations.update(state, expense1.copy(amount = 65.0))
    assertEquals(35.0, state.settings.availableBalance, "balance after edit")
    state = ExpenseOperations.delete(state, "1")
    assertEquals(100.0, state.settings.availableBalance, "balance after delete")

    assertThrows("overspend") {
        var s = ExpenseOperations.setAvailableBalance(Defaults.initialState().let { ExpenseOperations.setBalanceMode(it, true) }, 50.0)
        ExpenseOperations.add(s, expense1.copy(amount = 51.0))
    }

    val old = expense1.copy(id = "2", amount = 20.0, createdAt = Instant.parse("2026-08-01T10:00:00Z"))
    val mixed = Defaults.initialState().copy(expenses = persistentListOf(old))
    val balanceSession = ExpenseOperations.setBalanceMode(mixed, true)
    val deletedOld = ExpenseOperations.delete(balanceSession, "2")
    assertEquals(0.0, deletedOld.settings.availableBalance, "old expense must not restore current session balance")

    val saturday = Instant.parse("2026-08-08T06:00:00Z")
    val fridayBefore = Instant.parse("2026-08-07T17:00:00Z")
    val monday = Instant.parse("2026-08-10T10:00:00Z")
    val weekExpenses = listOf(
        expense1.copy(id = "sat", createdAt = saturday),
        expense1.copy(id = "fri", createdAt = fridayBefore),
        expense1.copy(id = "mon", createdAt = monday),
    )
    val week = ExpenseAnalytics.weeklyExpenses(weekExpenses, LocalDate.of(2026, 8, 14), zone)
    assertEquals(listOf("sat", "mon"), week.map { it.id }, "Saturday-Friday week")

    val cairoBoundary = Instant.parse("2026-07-31T21:30:00Z")
    val august = ExpenseAnalytics.monthlyExpenses(
        listOf(expense1.copy(id = "boundary", createdAt = cairoBoundary)),
        LocalDate.of(2026, 8, 1),
        zone,
    )
    assertEquals(1, august.size, "Cairo local month boundary")

    val filtered = ExpenseAnalytics.filterExpenses(
        listOf(expense1.copy(note = "غداء", category = "طعام", createdAt = now)),
        "غداء",
        HistoryDateFilter.MONTH,
        now,
        zone,
    )
    assertEquals(1, filtered.size, "Arabic search")

    assertEquals("125.50", InputNormalization.normalizeNumberInput("١٢٥،٥٠ ج.م"), "Arabic number normalization")
    assertEquals("1250.75", InputNormalization.normalizeNumberInput("1,250.75"), "mixed decimal normalization")

    val validated = StateValidator.validate(Defaults.initialState().copy(settings = Defaults.initialState().settings.copy(activeTheme = ThemeKey.DARK)))
    assertEquals(ThemeKey.BLUE, validated.settings.lastLightTheme, "dark theme must keep a light fallback")

}
