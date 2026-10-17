package com.masrofy.core.domain

import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import kotlinx.collections.immutable.toImmutableList

object ExpenseOperations {
    fun add(state: MasrofyState, expense: Expense): MasrofyState {
        require(expense.category in state.categories) { "التصنيف غير موجود" }
        require(expense.amount.isFinite() && expense.amount > 0.0) { "بيانات المصروف غير صالحة" }

        val balanceApplied = state.settings.balanceModeEnabled
        val available = if (balanceApplied) state.settings.availableBalance - expense.amount else state.settings.availableBalance
        require(!balanceApplied || available >= 0.0) { "المصروف أكبر من المبلغ المتاح" }

        return StateValidator.validate(
            state.copy(
                expenses = listOf(expense.copy(balanceApplied = balanceApplied), *state.expenses.toTypedArray()).toImmutableList(),
                settings = state.settings.copy(availableBalance = available),
            ),
        )
    }

    fun update(state: MasrofyState, updatedExpense: Expense): MasrofyState {
        val previous = state.expenses.firstOrNull { it.id == updatedExpense.id }
            ?: error("المصروف المطلوب تعديله غير موجود")
        require(updatedExpense.category in state.categories) { "التصنيف غير موجود" }
        require(updatedExpense.amount.isFinite() && updatedExpense.amount > 0.0) { "بيانات المصروف غير صالحة" }

        val delta = updatedExpense.amount - previous.amount
        val available = if (previous.balanceApplied) state.settings.availableBalance - delta else state.settings.availableBalance
        require(!previous.balanceApplied || available >= 0.0) { "المصروف الجديد أكبر من المبلغ المتاح" }

        return StateValidator.validate(
            state.copy(
                expenses = state.expenses.map {
                    if (it.id == updatedExpense.id) updatedExpense.copy(
                        note = updatedExpense.note?.trim()?.ifEmpty { null },
                        balanceApplied = previous.balanceApplied,
                    ) else it
                }.toImmutableList(),
                settings = state.settings.copy(availableBalance = available),
            ),
        )
    }

    fun delete(state: MasrofyState, expenseId: String): MasrofyState {
        val removed = state.expenses.firstOrNull { it.id == expenseId }
            ?: error("المصروف المطلوب حذفه غير موجود")
        val available = if (removed.balanceApplied) state.settings.availableBalance + removed.amount else state.settings.availableBalance

        return StateValidator.validate(
            state.copy(
                expenses = state.expenses.filterNot { it.id == expenseId }.toImmutableList(),
                settings = state.settings.copy(availableBalance = available),
            ),
        )
    }

    fun removeCategory(state: MasrofyState, category: String): MasrofyState {
        val normalized = category.trim()
        if (normalized !in state.categories) return state
        require(state.categories.size > 1) { "يجب الاحتفاظ بتصنيف واحد على الأقل" }
        require(state.expenses.none { it.category == normalized }) {
            "لا يمكن حذف تصنيف مستخدم في مصروفات سابقة. انقل المصروفات إلى تصنيف آخر أولًا."
        }

        val categories = state.categories.filterNot { it == normalized }
        val budgets = state.settings.categoryBudgets.filterKeys { it != normalized }
        val defaultCategory = if (state.settings.defaultCategory == normalized) categories.first() else state.settings.defaultCategory

        return StateValidator.validate(
            state.copy(
                categories = categories.toImmutableList(),
                settings = state.settings.copy(
                    categoryBudgets = budgets,
                    defaultCategory = defaultCategory,
                ),
            ),
        )
    }

    fun setBalanceMode(state: MasrofyState, enabled: Boolean): MasrofyState {
        if (enabled) {
            return StateValidator.validate(state.copy(settings = state.settings.copy(balanceModeEnabled = true)))
        }
        return StateValidator.validate(
            state.copy(
                expenses = state.expenses.map { it.copy(balanceApplied = false) }.toImmutableList(),
                settings = state.settings.copy(balanceModeEnabled = false),
            ),
        )
    }

    fun addCategory(state: MasrofyState, category: String): MasrofyState {
        val normalized = category.trim().take(50)
        require(normalized.isNotBlank()) { "اسم التصنيف لا يمكن أن يكون فارغًا" }
        require(state.categories.none { it.equals(normalized, ignoreCase = true) }) {
            "هذا التصنيف موجود بالفعل"
        }
        return StateValidator.validate(state.copy(categories = (state.categories + normalized).toImmutableList()))
    }

    fun setMonthlyBudget(state: MasrofyState, amount: Double): MasrofyState {
        require(amount.isFinite() && amount >= 0.0) { "الميزانية الشهرية غير صالحة" }
        return StateValidator.validate(state.copy(settings = state.settings.copy(monthlyBudget = amount)))
    }

    fun setCategoryBudget(state: MasrofyState, category: String, amount: Double): MasrofyState {
        val normalized = category.trim()
        require(normalized in state.categories) { "التصنيف غير موجود" }
        require(amount.isFinite() && amount >= 0.0) { "ميزانية التصنيف غير صالحة" }
        val budgets = state.settings.categoryBudgets.toMutableMap()
        if (amount == 0.0) budgets.remove(normalized) else budgets[normalized] = amount
        return StateValidator.validate(state.copy(settings = state.settings.copy(categoryBudgets = budgets)))
    }

    fun startBudgetCycle(state: MasrofyState, startedAt: java.time.Instant): MasrofyState {
        return StateValidator.validate(
            state.copy(settings = state.settings.copy(budgetCycleStartedAt = startedAt)),
        )
    }

    fun setTheme(state: MasrofyState, theme: com.masrofy.core.model.ThemeKey): MasrofyState {
        val isDark = theme == com.masrofy.core.model.ThemeKey.DARK || theme == com.masrofy.core.model.ThemeKey.OLED_BLACK
        val lastLight = if (isDark) {
            val activeIsDark = state.settings.activeTheme == com.masrofy.core.model.ThemeKey.DARK || state.settings.activeTheme == com.masrofy.core.model.ThemeKey.OLED_BLACK
            if (activeIsDark) {
                state.settings.lastLightTheme
            } else {
                state.settings.activeTheme
            }
        } else {
            theme
        }
        return StateValidator.validate(
            state.copy(
                settings = state.settings.copy(
                    activeTheme = theme,
                    lastLightTheme = lastLight,
                ),
            ),
        )
    }

    fun setAvailableBalance(state: MasrofyState, amount: Double): MasrofyState {
        require(amount.isFinite() && amount >= 0.0) { "المبلغ المتاح غير صالح" }
        return StateValidator.validate(state.copy(settings = state.settings.copy(availableBalance = amount)))
    }
}


