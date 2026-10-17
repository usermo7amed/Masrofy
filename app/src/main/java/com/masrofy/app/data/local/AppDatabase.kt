package com.masrofy.app.data.local

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.Dispatchers

@Database(
    entities = [
        ProfileEntity::class,
        CategoryEntity::class,
        ExpenseEntity::class,
        CategoryBudgetEntity::class,
        AppSettingsEntity::class,
        CsvTemplateEntity::class,
        WeeklyCsvColumnEntity::class,
        MigrationMetadataEntity::class,
        PersonTagEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryBudgetDao(): CategoryBudgetDao
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun csvTemplateDao(): CsvTemplateDao
    abstract fun weeklyCsvColumnDao(): WeeklyCsvColumnDao
    abstract fun migrationMetadataDao(): MigrationMetadataDao
    abstract fun personTagDao(): PersonTagDao

    companion object {
        const val DATABASE_NAME = "masrofy.db"

        val MIGRATION_1_2 = object : androidx.room3.migration.Migration(1, 2) {
            override suspend fun migrate(connection: androidx.sqlite.SQLiteConnection) {
                connection.execSQL("ALTER TABLE expenses ADD COLUMN personId TEXT DEFAULT NULL")
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS person_tags (
                        id TEXT NOT NULL PRIMARY KEY,
                        profileId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        colorHex TEXT,
                        note TEXT,
                        createdAtEpochMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_person_tags_profileId ON person_tags (profileId)")
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder<AppDatabase>(context, DATABASE_NAME)
                    .setDriver(BundledSQLiteDriver())
                    .setQueryCoroutineContext(Dispatchers.IO)
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { instance = it }
            }
    }
}
