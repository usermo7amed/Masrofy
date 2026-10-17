package com.masrofy.core.domain

import com.masrofy.core.model.AppSettings
import com.masrofy.core.model.CsvTemplate
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.WeeklyCsvColumn
import kotlinx.collections.immutable.toImmutableList

object StateValidator {
    fun validate(input: MasrofyState): MasrofyState {
        require(input.version == Defaults.STATE_VERSION) { "صيغة بيانات غير مدعومة" }

        val categories = input.categories.map(String::trim).filter(String::isNotEmpty)
        require(categories.isNotEmpty() && categories.size == categories.toSet().size) { "التصنيفات غير صالحة" }

        val settings = input.settings
        val sanitizedCategoryBudgets = settings.categoryBudgets.filterKeys(categories::contains)
        require(settings.monthlyBudget.isFinite() && settings.monthlyBudget >= 0.0) { "الميزانية الشهرية غير صالحة" }
        require(settings.availableBalance.isFinite() && settings.availableBalance >= 0.0) { "المبلغ المتاح غير صالح" }
        require(sanitizedCategoryBudgets.values.all { it.isFinite() && it >= 0.0 }) { "ميزانيات التصنيفات غير صالحة" }

        val weeklyColumns = settings.weeklyCsvColumns
            .distinct()
            .filter { it in WeeklyCsvColumn.entries }
            .ifEmpty { Defaults.weeklyCsvColumns }

        val templates = settings.csvTemplates
            .asSequence()
            .mapNotNull(::sanitizeTemplate)
            .distinctBy(CsvTemplate::id)
            .take(12)
            .toList()
            .ifEmpty { Defaults.csvTemplates }

        require(input.expenses.map { it.id }.distinct().size == input.expenses.size) { "يوجد معرف مصروف مكرر" }
        input.expenses.forEach { expense ->
            require(expense.id.isNotBlank()) { "معرف مصروف غير صالح" }
            require(expense.amount.isFinite() && expense.amount > 0.0) { "يوجد مصروف غير صالح" }
            require(expense.category.isNotBlank() && expense.category in categories) { "تصنيف مصروف غير صالح" }
        }

        val normalizedExpenses = input.expenses
            .map { it.copy(category = it.category.trim(), note = it.note?.trim()?.ifEmpty { null }) }
            .sortedByDescending { it.createdAt }

        val onboardingCompleted = if (input.settings.onboardingCompleted) true else normalizedExpenses.isNotEmpty()
        val activeTheme = input.settings.activeTheme
        val isDark = activeTheme == com.masrofy.core.model.ThemeKey.DARK || activeTheme == com.masrofy.core.model.ThemeKey.OLED_BLACK
        val lastLightTheme = if (isDark) {
            val lastIsDark = input.settings.lastLightTheme == com.masrofy.core.model.ThemeKey.DARK || input.settings.lastLightTheme == com.masrofy.core.model.ThemeKey.OLED_BLACK
            if (lastIsDark) com.masrofy.core.model.ThemeKey.BLUE else input.settings.lastLightTheme
        } else {
            activeTheme
        }

        val defaultCategory = input.settings.defaultCategory.takeIf { it in categories } ?: categories.first()

        val sanitizedPersonTags = input.personTags
            .map { it.copy(name = it.name.trim(), note = it.note?.trim()?.ifEmpty { null }) }
            .filter { it.name.isNotEmpty() }
            .distinctBy { it.id }

        return input.copy(
            categories = categories.toImmutableList(),
            expenses = normalizedExpenses.toImmutableList(),
            personTags = sanitizedPersonTags.toImmutableList(),
            settings = AppSettings(
                monthlyBudget = settings.monthlyBudget,
                categoryBudgets = settings.categoryBudgets.filterKeys(categories::contains),
                budgetCycleStartedAt = settings.budgetCycleStartedAt,
                weeklyCsvColumns = weeklyColumns,
                csvTemplates = templates,
                availableBalance = settings.availableBalance,
                balanceModeEnabled = settings.balanceModeEnabled,
                activeTheme = activeTheme,
                lastLightTheme = lastLightTheme,
                onboardingCompleted = onboardingCompleted,
                defaultCategory = defaultCategory,
            ),
        )
    }

    private fun sanitizeTemplate(template: CsvTemplate): CsvTemplate? {
        val id = template.id.trim().take(80)
        val name = template.name.trim().take(32)
        val columns = template.columns.distinct().filter { it in WeeklyCsvColumn.entries }
        if (id.isBlank() || name.isBlank() || columns.isEmpty()) return null
        return CsvTemplate(id, name, columns)
    }
}
