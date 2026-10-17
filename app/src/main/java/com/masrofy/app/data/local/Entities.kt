package com.masrofy.app.data.local

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val isActive: Boolean,
    val isImported: Boolean = false,
    val importedFrom: String? = null,
    val importedAtEpochMillis: Long? = null,
    val originalProfileName: String? = null,
    val colorHex: String? = null,
) {
    companion object {
        const val DEFAULT_PROFILE_ID = "PRF-v1-00000000-main-00000001"
        const val DEFAULT_PROFILE_NAME = "الرئيسي"
    }
}

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["profileId", "name"], unique = true),
        Index(value = ["profileId"]),
    ],
)
data class CategoryEntity(
    @PrimaryKey val id: String,
    val profileId: String = ProfileEntity.DEFAULT_PROFILE_ID,
    val name: String,
    val sortOrder: Int,
)

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.NO_ACTION,
        ),
    ],
    indices = [
        Index(value = ["profileId"]),
        Index(value = ["categoryId"]),
        Index(value = ["createdAtEpochMillis"]),
    ],
)
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val profileId: String = ProfileEntity.DEFAULT_PROFILE_ID,
    val amount: Double,
    val categoryId: String,
    val note: String?,
    val createdAtEpochMillis: Long,
    val balanceApplied: Boolean,
    val personId: String? = null,
)

@Entity(
    tableName = "person_tags",
    indices = [
        Index(value = ["profileId"]),
    ],
)
data class PersonTagEntity(
    @PrimaryKey val id: String,
    val profileId: String = ProfileEntity.DEFAULT_PROFILE_ID,
    val name: String,
    val colorHex: String? = null,
    val note: String? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "category_budgets",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.NO_ACTION,
        ),
    ],
    indices = [
        Index(value = ["profileId"]),
    ],
)
data class CategoryBudgetEntity(
    @PrimaryKey val categoryId: String,
    val profileId: String = ProfileEntity.DEFAULT_PROFILE_ID,
    val amount: Double,
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val profileId: String = ProfileEntity.DEFAULT_PROFILE_ID,
    val monthlyBudget: Double,
    val budgetCycleStartedAtEpochMillis: Long?,
    val availableBalance: Double,
    val balanceModeEnabled: Boolean,
    val activeTheme: String,
    val lastLightTheme: String,
    val onboardingCompleted: Boolean,
    val defaultCategoryId: String,
)

@Entity(
    tableName = "csv_templates",
    indices = [Index(value = ["profileId"])],
)
data class CsvTemplateEntity(
    @PrimaryKey val id: String,
    val profileId: String = ProfileEntity.DEFAULT_PROFILE_ID,
    val name: String,
    val columnsJson: String,
)

@Entity(
    tableName = "weekly_csv_columns",
    primaryKeys = ["profileId", "position"],
    indices = [Index(value = ["profileId"])],
)
data class WeeklyCsvColumnEntity(
    val profileId: String = ProfileEntity.DEFAULT_PROFILE_ID,
    val position: Int,
    val columnName: String,
)

@Entity(tableName = "migration_metadata")
data class MigrationMetadataEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val sourceFormat: String,
    val sourceVersion: Int,
    val sourceSha256: String,
    val importedAtEpochMillis: Long,
    val expenseCount: Int,
    val categoryCount: Int,
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
