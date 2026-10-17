package com.masrofy.app.data.migration

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class LegacyStateJsonImporterTest {
    @Test
    fun importsStage10BackupEnvelope() {
        val json = """
            {
              "format": "masrofy-backup",
              "version": 1,
              "exportedAt": "2026-08-15T07:00:00Z",
              "data": {
                "version": 1,
                "expenses": [
                  {
                    "id": "e1",
                    "amount": 125.5,
                    "category": "طعام",
                    "note": "غداء",
                    "createdAt": "2026-08-14T09:00:00Z",
                    "balanceApplied": true
                  },
                  {
                    "id": "e2",
                    "amount": 40.0,
                    "category": "مواصلات",
                    "note": null,
                    "createdAt": "2026-08-13T10:00:00Z",
                    "balanceApplied": false
                  }
                ],
                "categories": ["طعام", "مواصلات"],
                "settings": {
                  "monthlyBudget": 5000.0,
                  "categoryBudgets": {"طعام": 1000.0},
                  "budgetCycleStartedAt": "2026-08-01T00:00:00Z",
                  "weeklyCsvColumns": ["date", "category", "amount", "note"],
                  "csvTemplates": [
                    {"id": "default-full", "name": "كامل", "columns": ["date", "category", "amount", "note"]}
                  ],
                  "availableBalance": 834.5,
                  "balanceModeEnabled": true,
                  "activeTheme": "ocean",
                  "lastLightTheme": "ocean",
                  "onboardingCompleted": true,
                  "defaultCategory": "طعام"
                }
              }
            }
        """.trimIndent()

        val state = LegacyStateJsonImporter.parse(json)

        assertEquals(2, state.expenses.size)
        assertEquals(2, state.categories.size)
        assertEquals(165.5, state.expenses.sumOf { it.amount })
        assertEquals(834.5, state.settings.availableBalance)
        assertEquals("طعام", state.settings.defaultCategory)
        assertEquals("ocean", state.settings.activeTheme.name.lowercase())
        assertNotNull(state.settings.budgetCycleStartedAt)
    }
}
