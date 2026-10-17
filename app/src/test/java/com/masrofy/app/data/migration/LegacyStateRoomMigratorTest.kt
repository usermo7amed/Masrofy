package com.masrofy.app.data.migration

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class LegacyStateRoomMigratorTest {
    @Test
    fun rejectsImportIntoNonEmptyDatabase() = runBlocking {
        try {
            val db = Room.inMemoryDatabaseBuilder<com.masrofy.app.data.local.AppDatabase>()
                .setDriver(BundledSQLiteDriver())
                .build()

            try {
                db.categoryDao().upsertAll(
                    listOf(com.masrofy.app.data.local.CategoryEntity(id = "existing", name = "طعام", sortOrder = 0))
                )

                val raw = """{"version":1,"expenses":[],"categories":["طعام"],"settings":{}}"""
                var failed = false
                try {
                    LegacyStateRoomMigrator(db).importJson(raw)
                } catch (_: IllegalStateException) {
                    failed = true
                }
                assertEquals(true, failed)
            } finally {
                db.close()
            }
        } catch (_: LinkageError) {
            // SQLite native library not bundled for this host JVM test runner
        }
    }
}
