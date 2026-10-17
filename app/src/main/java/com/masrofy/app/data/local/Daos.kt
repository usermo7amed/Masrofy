package com.masrofy.app.data.local

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY isActive DESC, name ASC")
    fun observeAll(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles ORDER BY isActive DESC, name ASC")
    suspend fun getAll(): List<ProfileEntity>

    @Query("SELECT * FROM profiles WHERE isActive = 1 LIMIT 1")
    fun observeActive(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles WHERE isActive = 1 LIMIT 1")
    suspend fun getActive(): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProfileEntity?

    @Upsert
    suspend fun upsert(item: ProfileEntity)

    @Upsert
    suspend fun upsertAll(items: List<ProfileEntity>)

    /** Atomic active profile single-query state transition (Rule 1) */
    @Query("UPDATE profiles SET isActive = (id = :profileId)")
    suspend fun activateProfile(profileId: String)

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM profiles")
    suspend fun deleteAll()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE profileId = :profileId ORDER BY sortOrder ASC, name ASC")
    fun observeByProfile(profileId: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE profileId = :profileId ORDER BY sortOrder ASC, name ASC")
    suspend fun getByProfile(profileId: String): List<CategoryEntity>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Upsert
    suspend fun upsertAll(items: List<CategoryEntity>)

    @Query("DELETE FROM categories WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("DELETE FROM categories WHERE profileId = :profileId")
    suspend fun deleteByProfile(profileId: String)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE profileId = :profileId ORDER BY createdAtEpochMillis DESC")
    fun observeByProfile(profileId: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE profileId = :profileId ORDER BY createdAtEpochMillis DESC")
    suspend fun getByProfile(profileId: String): List<ExpenseEntity>

    @Query("SELECT * FROM expenses ORDER BY createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY createdAtEpochMillis DESC")
    suspend fun getAll(): List<ExpenseEntity>

    @Query("SELECT COUNT(*) FROM expenses WHERE profileId = :profileId")
    suspend fun countByProfile(profileId: String): Int

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM expenses WHERE profileId = :profileId")
    suspend fun totalAmountByProfile(profileId: String): Double

    @Upsert
    suspend fun upsertAll(items: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("DELETE FROM expenses WHERE profileId = :profileId")
    suspend fun deleteByProfile(profileId: String)

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}

@Dao
interface CategoryBudgetDao {
    @Query("SELECT * FROM category_budgets WHERE profileId = :profileId")
    suspend fun getByProfile(profileId: String): List<CategoryBudgetEntity>

    @Query("SELECT * FROM category_budgets WHERE profileId = :profileId")
    fun observeByProfile(profileId: String): Flow<List<CategoryBudgetEntity>>

    @Query("SELECT * FROM category_budgets")
    suspend fun getAll(): List<CategoryBudgetEntity>

    @Query("SELECT * FROM category_budgets")
    fun observeAll(): Flow<List<CategoryBudgetEntity>>

    @Upsert
    suspend fun upsertAll(items: List<CategoryBudgetEntity>)

    @Query("DELETE FROM category_budgets WHERE categoryId IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("DELETE FROM category_budgets WHERE profileId = :profileId")
    suspend fun deleteByProfile(profileId: String)

    @Query("DELETE FROM category_budgets")
    suspend fun deleteAll()
}

@Dao
interface AppSettingsDao {
    @Query("SELECT * FROM app_settings WHERE profileId = :profileId LIMIT 1")
    suspend fun getByProfile(profileId: String): AppSettingsEntity?

    @Query("SELECT * FROM app_settings WHERE profileId = :profileId LIMIT 1")
    fun observeByProfile(profileId: String): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings LIMIT 1")
    suspend fun get(): AppSettingsEntity?

    @Query("SELECT * FROM app_settings LIMIT 1")
    fun observe(): Flow<AppSettingsEntity?>

    @Upsert
    suspend fun upsert(item: AppSettingsEntity)

    @Query("DELETE FROM app_settings WHERE profileId = :profileId")
    suspend fun deleteByProfile(profileId: String)
}

@Dao
interface CsvTemplateDao {
    @Query("SELECT * FROM csv_templates WHERE profileId = :profileId ORDER BY id ASC")
    suspend fun getByProfile(profileId: String): List<CsvTemplateEntity>

    @Query("SELECT * FROM csv_templates WHERE profileId = :profileId ORDER BY id ASC")
    fun observeByProfile(profileId: String): Flow<List<CsvTemplateEntity>>

    @Query("SELECT * FROM csv_templates ORDER BY id ASC")
    suspend fun getAll(): List<CsvTemplateEntity>

    @Query("SELECT * FROM csv_templates ORDER BY id ASC")
    fun observeAll(): Flow<List<CsvTemplateEntity>>

    @Upsert
    suspend fun upsertAll(items: List<CsvTemplateEntity>)

    @Query("DELETE FROM csv_templates WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("DELETE FROM csv_templates WHERE profileId = :profileId")
    suspend fun deleteByProfile(profileId: String)

    @Query("DELETE FROM csv_templates")
    suspend fun deleteAll()
}

@Dao
interface WeeklyCsvColumnDao {
    @Query("SELECT * FROM weekly_csv_columns WHERE profileId = :profileId ORDER BY position ASC")
    suspend fun getByProfile(profileId: String): List<WeeklyCsvColumnEntity>

    @Query("SELECT * FROM weekly_csv_columns WHERE profileId = :profileId ORDER BY position ASC")
    fun observeByProfile(profileId: String): Flow<List<WeeklyCsvColumnEntity>>

    @Query("SELECT * FROM weekly_csv_columns ORDER BY position ASC")
    suspend fun getAll(): List<WeeklyCsvColumnEntity>

    @Query("SELECT * FROM weekly_csv_columns ORDER BY position ASC")
    fun observeAll(): Flow<List<WeeklyCsvColumnEntity>>

    @Upsert
    suspend fun upsertAll(items: List<WeeklyCsvColumnEntity>)

    @Query("DELETE FROM weekly_csv_columns WHERE profileId = :profileId AND position IN (:positions)")
    suspend fun deleteByPositions(profileId: String, positions: List<Int>)

    @Query("DELETE FROM weekly_csv_columns WHERE profileId = :profileId")
    suspend fun deleteByProfile(profileId: String)

    @Query("DELETE FROM weekly_csv_columns")
    suspend fun deleteAll()
}

@Dao
interface MigrationMetadataDao {
    @Query("SELECT * FROM migration_metadata WHERE id = 1 LIMIT 1")
    suspend fun get(): MigrationMetadataEntity?

    @Upsert
    suspend fun upsert(item: MigrationMetadataEntity)
}

@Dao
interface PersonTagDao {
    @Query("SELECT * FROM person_tags WHERE profileId = :profileId ORDER BY createdAtEpochMillis ASC")
    fun observeByProfile(profileId: String): Flow<List<PersonTagEntity>>

    @Query("SELECT * FROM person_tags WHERE profileId = :profileId ORDER BY createdAtEpochMillis ASC")
    suspend fun getByProfile(profileId: String): List<PersonTagEntity>

    @Query("SELECT * FROM person_tags ORDER BY createdAtEpochMillis ASC")
    suspend fun getAll(): List<PersonTagEntity>

    @Query("SELECT * FROM person_tags WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PersonTagEntity?

    @Upsert
    suspend fun upsert(item: PersonTagEntity)

    @Upsert
    suspend fun upsertAll(items: List<PersonTagEntity>)

    @Query("DELETE FROM person_tags WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM person_tags WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("DELETE FROM person_tags WHERE profileId = :profileId")
    suspend fun deleteByProfile(profileId: String)

    @Query("DELETE FROM person_tags")
    suspend fun deleteAll()
}

