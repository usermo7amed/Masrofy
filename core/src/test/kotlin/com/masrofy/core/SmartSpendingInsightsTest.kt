package com.masrofy.core

import com.masrofy.core.domain.Defaults
import com.masrofy.core.domain.SmartSpendingInsights
import com.masrofy.core.model.Expense
import kotlinx.collections.immutable.persistentListOf
import java.time.Instant
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertTrue

class SmartSpendingInsightsTest {
    @Test fun producesBudgetWarningLocally() {
        val base = Defaults.initialState()
        val state = base.copy(
            expenses = persistentListOf(Expense("1", 90.0, "طعام", null, Instant.parse("2026-08-10T10:00:00Z"), false)),
            settings = base.settings.copy(categoryBudgets = mapOf("طعام" to 100.0)),
        )
        val cards = SmartSpendingInsights.build(state, Instant.parse("2026-08-15T10:00:00Z"), ZoneId.of("Africa/Cairo"))
        assertTrue(cards.any { it.titleKey == "smart_budget_warning" })
    }
}
