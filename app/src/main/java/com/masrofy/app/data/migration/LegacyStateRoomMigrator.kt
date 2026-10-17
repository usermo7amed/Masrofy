package com.masrofy.app.data.migration

import androidx.room3.withWriteTransaction
import com.masrofy.app.data.local.AppDatabase
import com.masrofy.app.data.local.AppSettingsEntity
import com.masrofy.app.data.local.CategoryBudgetEntity
import com.masrofy.app.data.local.CategoryEntity
import com.masrofy.app.data.local.CsvTemplateEntity
import com.masrofy.app.data.local.ExpenseEntity
import com.masrofy.app.data.local.MigrationMetadataEntity
import com.masrofy.app.data.local.ProfileEntity
import com.masrofy.app.data.local.WeeklyCsvColumnEntity
import com.masrofy.app.export.ImportResult
import com.masrofy.core.model.MasrofyState
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.time.Instant
import kotlin.math.abs

class LegacyStateRoomMigrator(
    private val database: AppDatabase,
) {
    private val json = Json { encodeDefaults = true }
    suspend fun importJson(rawJson: String, importedAt: Instant = Instant.now()): ImportResult {
        val sourceHash = sha256(rawJson)
        val existingMetadata = database.migrationMetadataDao().get()
        if (existingMetadata != null) {
            if (existingMetadata.sourceSha256 != sourceHash) {
                throw IllegalStateException("تم استيراد بيانات قديمة بالفعل، ورفضنا استبدال قاعدة البيانات تلقائيًا")
            }
            val currentExpenseCount = database.expenseDao().getAll().size
            val currentCategoryCount = database.categoryDao().getAll().size
            check(currentExpenseCount == existingMetadata.expenseCount && currentCategoryCount == existingMetadata.categoryCount) {
                "سجل استيراد قديم موجود لكن قاعدة البيانات لا تطابقه"
            }
            return ImportResult.AlreadyImported(currentExpenseCount, currentCategoryCount)
        }

        val hasCategories = database.categoryDao().getAll().isNotEmpty()
        val hasExpenses = database.expenseDao().getAll().isNotEmpty()
        if (hasCategories || hasExpenses) {
            throw IllegalStateException("قاعدة البيانات ليست فارغة؛ تم إيقاف الاستيراد لمنع فقدان البيانات")
        }

        val state = LegacyStateJsonImporter.parse(rawJson)
        writeVerified(state, sourceHash, importedAt)
        return ImportResult.Imported(state.expenses.size, state.categories.size)
    }

    private suspend fun writeVerified(
        state: MasrofyState,
        sourceHash: String,
        importedAt: Instant,
    ) {
        database.withWriteTransaction {
            val defaultProfileId = ProfileEntity.DEFAULT_PROFILE_ID
            val defaultProfile = ProfileEntity(
                id = defaultProfileId,
                name = ProfileEntity.DEFAULT_PROFILE_NAME,
                isActive = true,
                isImported = false,
            )
            database.profileDao().upsert(defaultProfile)

            val categoryMap = state.categories.mapIndexed { index, name ->
                name to CategoryEntity(
                    id = categoryId(name),
                    profileId = defaultProfileId,
                    name = name,
                    sortOrder = index,
                )
            }.toMap()

            database.categoryDao().upsertAll(categoryMap.values.toList())

            database.expenseDao().upsertAll(
                state.expenses.map { expense ->
                    ExpenseEntity(
                        id = expense.id,
                        profileId = defaultProfileId,
                        amount = expense.amount,
                        categoryId = categoryMap.getValue(expense.category).id,
                        note = expense.note,
                        createdAtEpochMillis = expense.createdAt.toEpochMilli(),
                        balanceApplied = expense.balanceApplied,
                    )
                },
            )

            database.categoryBudgetDao().upsertAll(
                state.settings.categoryBudgets.map { (category, amount) ->
                    CategoryBudgetEntity(categoryMap.getValue(category).id, defaultProfileId, amount)
                },
            )

            database.appSettingsDao().upsert(
                AppSettingsEntity(
                    profileId = defaultProfileId,
                    monthlyBudget = state.settings.monthlyBudget,
                    budgetCycleStartedAtEpochMillis = state.settings.budgetCycleStartedAt?.toEpochMilli(),
                    availableBalance = state.settings.availableBalance,
                    balanceModeEnabled = state.settings.balanceModeEnabled,
                    activeTheme = state.settings.activeTheme.name.lowercase(),
                    lastLightTheme = state.settings.lastLightTheme.name.lowercase(),
                    onboardingCompleted = state.settings.onboardingCompleted,
                    defaultCategoryId = categoryMap.getValue(state.settings.defaultCategory).id,
                ),
            )

            database.weeklyCsvColumnDao().upsertAll(
                state.settings.weeklyCsvColumns.mapIndexed { index, column ->
                    WeeklyCsvColumnEntity(defaultProfileId, index, column.name.lowercase())
                },
            )

            database.csvTemplateDao().upsertAll(
                state.settings.csvTemplates.map { template ->
                    CsvTemplateEntity(
                        id = template.id,
                        profileId = defaultProfileId,
                        name = template.name,
                        columnsJson = json.encodeToString(template.columns.map { it.name.lowercase() }),
                    )
                },
            )

            database.migrationMetadataDao().upsert(
                MigrationMetadataEntity(
                    sourceFormat = "stage10_json",
                    sourceVersion = state.version,
                    sourceSha256 = sourceHash,
                    importedAtEpochMillis = importedAt.toEpochMilli(),
                    expenseCount = state.expenses.size,
                    categoryCount = state.categories.size,
                ),
            )
        }

        verifyWritten(state)
    }

    private suspend fun verifyWritten(state: MasrofyState) {
        val categories = database.categoryDao().getAll().map { it.name }
        val expenses = database.expenseDao().getAll()
        val settings = database.appSettingsDao().get() ?: error("AppSettings missing")

        check(categories.size == state.categories.size) { "الفئات بعد الهجرة غير مطابقة" }
        check(expenses.size == state.expenses.size) { "عدد المصروفات بعد الهجرة غير مطابق" }

        val totalSource = state.expenses.sumOf { it.amount }
        val totalWritten = expenses.sumOf { it.amount }
        check(abs(totalSource - totalWritten) < 0.0001) { "مجموع المصروفات بعد الهجرة غير مطابق" }
        check(settings.monthlyBudget == state.settings.monthlyBudget) { "إعدادات الميزانية غير مطابقة" }
    }

    private fun categoryId(name: String): String = "cat-" + sha256(name.trim()).take(24)

    private fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
