package com.masrofy.app.data.migration

import com.masrofy.core.domain.StateValidator
import com.masrofy.core.model.AppSettings
import com.masrofy.core.model.CsvTemplate
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.ThemeKey
import com.masrofy.core.model.WeeklyCsvColumn
import kotlinx.collections.immutable.toImmutableList
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import java.time.Instant

/** Parses the exact JSON state shape written by the Stage 10 React Native app. */
object LegacyStateJsonImporter {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    fun parse(raw: String): MasrofyState {
        val root = json.parseToJsonElement(raw)
        val stateElement = when (root) {
            is JsonObject -> root["data"] ?: root
            else -> throw IllegalArgumentException("ملف النسخة الاحتياطية غير صالح")
        }
        val dto = json.decodeFromJsonElement<LegacyStateDto>(stateElement)
        return StateValidator.validate(dto.toDomain())
    }

    @Serializable
    private data class LegacyStateDto(
        val version: Int = 1,
        val expenses: List<LegacyExpenseDto> = emptyList(),
        val categories: List<String> = emptyList(),
        val settings: LegacySettingsDto = LegacySettingsDto(),
    ) {
        fun toDomain(): MasrofyState {
            val settings = this.settings
            return MasrofyState(
                version = version,
                expenses = expenses.map { it.toDomain() }.toImmutableList(),
                categories = categories.toImmutableList(),
                settings = AppSettings(
                    monthlyBudget = settings.monthlyBudget,
                    categoryBudgets = settings.categoryBudgets,
                    budgetCycleStartedAt = settings.budgetCycleStartedAt.takeIf { it.isNotBlank() }?.let(Instant::parse),
                    weeklyCsvColumns = settings.weeklyCsvColumns.mapNotNull(::fromLegacyColumn),
                    csvTemplates = settings.csvTemplates.mapNotNull { it.toDomainOrNull() },
                    availableBalance = settings.availableBalance,
                    balanceModeEnabled = settings.balanceModeEnabled,
                    activeTheme = fromLegacyTheme(settings.activeTheme),
                    lastLightTheme = fromLegacyTheme(settings.lastLightTheme).takeUnless { it == ThemeKey.DARK }
                        ?: ThemeKey.BLUE,
                    onboardingCompleted = settings.onboardingCompleted,
                    defaultCategory = settings.defaultCategory,
                ),
            )
        }
    }

    @Serializable
    private data class LegacyExpenseDto(
        val id: String = "",
        val amount: Double = 0.0,
        val category: String = "",
        val note: String? = null,
        val createdAt: String = "",
        val balanceApplied: Boolean = false,
    ) {
        fun toDomain() = Expense(
            id = id,
            amount = amount,
            category = category,
            note = note,
            createdAt = Instant.parse(createdAt),
            balanceApplied = balanceApplied,
        )
    }

    @Serializable
    private data class LegacySettingsDto(
        val monthlyBudget: Double = 0.0,
        val categoryBudgets: Map<String, Double> = emptyMap(),
        val budgetCycleStartedAt: String = "",
        val weeklyCsvColumns: List<String> = emptyList(),
        val csvTemplates: List<LegacyCsvTemplateDto> = emptyList(),
        val availableBalance: Double = 0.0,
        val balanceModeEnabled: Boolean = false,
        val activeTheme: String = "lavender",
        val lastLightTheme: String = "lavender",
        val onboardingCompleted: Boolean = false,
        val defaultCategory: String = "",
    )

    @Serializable
    private data class LegacyCsvTemplateDto(
        val id: String = "",
        val name: String = "",
        val columns: List<String> = emptyList(),
    ) {
        fun toDomainOrNull(): CsvTemplate? {
            val mapped = columns.mapNotNull(::fromLegacyColumn).distinct()
            if (id.isBlank() || name.isBlank() || mapped.isEmpty()) return null
            return CsvTemplate(id.trim().take(80), name.trim().take(32), mapped)
        }
    }

    private fun fromLegacyColumn(value: String): WeeklyCsvColumn? = when (value.trim().lowercase()) {
        "date" -> WeeklyCsvColumn.DATE
        "category" -> WeeklyCsvColumn.CATEGORY
        "amount" -> WeeklyCsvColumn.AMOUNT
        "note" -> WeeklyCsvColumn.NOTE
        "person" -> WeeklyCsvColumn.PERSON
        "tag" -> WeeklyCsvColumn.TAG
        else -> null
    }

    private fun fromLegacyTheme(value: String): ThemeKey = when (value.trim().lowercase()) {
        "blue", "lavender" -> ThemeKey.BLUE
        "ocean" -> ThemeKey.OCEAN
        "mint" -> ThemeKey.MINT
        "sunset" -> ThemeKey.SUNSET
        "dark" -> ThemeKey.DARK
        "oled", "oled_black", "black_oled" -> ThemeKey.OLED_BLACK
        else -> ThemeKey.BLUE
    }

}
