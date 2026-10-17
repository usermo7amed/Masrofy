package com.masrofy.core

import com.masrofy.core.domain.Defaults
import com.masrofy.core.domain.ExpenseOperations
import com.masrofy.core.model.ThemeKey
import java.time.Instant

private fun assertThat(condition: Boolean, message: String) {
    if (!condition) error(message)
}

fun main() {
    var state = Defaults.initialState()

    state = ExpenseOperations.addCategory(state, "  سفر  ")
    assertThat("سفر" in state.categories, "category should be normalized and added")

    state = ExpenseOperations.setCategoryBudget(state, "سفر", 1500.0)
    assertThat(state.settings.categoryBudgets["سفر"] == 1500.0, "category budget should be saved")

    state = ExpenseOperations.setCategoryBudget(state, "سفر", 0.0)
    assertThat("سفر" !in state.settings.categoryBudgets, "zero budget should remove category budget")

    state = ExpenseOperations.setMonthlyBudget(state, 5000.0)
    assertThat(state.settings.monthlyBudget == 5000.0, "monthly budget should be saved")

    val cycle = Instant.parse("2026-08-15T07:00:00Z")
    state = ExpenseOperations.startBudgetCycle(state, cycle)
    assertThat(state.settings.budgetCycleStartedAt == cycle, "budget cycle start should be saved")

    state = ExpenseOperations.setTheme(state, ThemeKey.OCEAN)
    assertThat(state.settings.activeTheme == ThemeKey.OCEAN, "light theme should be saved")
    state = ExpenseOperations.setTheme(state, ThemeKey.DARK)
    assertThat(state.settings.activeTheme == ThemeKey.DARK, "dark theme should be saved")
    assertThat(state.settings.lastLightTheme == ThemeKey.OCEAN, "last light theme should be preserved")

    state = ExpenseOperations.add(state, com.masrofy.core.model.Expense("e1", 100.0, "سفر", null, cycle, false))
    runCatching { ExpenseOperations.removeCategory(state, "سفر") }
        .onSuccess { error("deleting a used category must fail") }

    println("K8 settings tests: PASS")
}
