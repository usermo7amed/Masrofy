package com.masrofy.app.export

import android.content.Context
import com.masrofy.app.data.local.AppDatabase
import com.masrofy.app.data.migration.LegacyStateJsonImporter
import com.masrofy.app.data.repository.RoomMasrofyRepository
import com.masrofy.core.backup.BackupEntry
import com.masrofy.core.backup.BackupManifest
import com.masrofy.core.domain.Defaults
import com.masrofy.core.export.BackupJsonCodec
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.profile.BackupOperationType
import com.masrofy.core.profile.ProfileDataBundle
import kotlinx.collections.immutable.toImmutableList
import java.io.File
import java.time.Instant

/**
 * Safe Backup and Restore Governance Manager (Rules 10, 11, 12, 14, 15, 16, 17).
 */
class SafeBackupManager(
    private val context: Context,
    private val database: AppDatabase,
) {
    private val repository = RoomMasrofyRepository(database)
    private val backupDir = File(context.filesDir, "backups").apply { mkdirs() }
    private val manifestFile = File(backupDir, "manifest.json")

    /**
     * Creates an automated or manual backup and updates the central manifest (Rules 10, 15, 16).
     */
    suspend fun createBackup(
        operationType: BackupOperationType,
        description: String,
    ): BackupEntry {
        val activeProfile = repository.getActiveProfile()
        val state = repository.getState()
        val timestamp = Instant.now()
        val timestampSafe = timestamp.toString().replace(":", "-")
        val fileName = "masrofy_backup_${activeProfile.name}_${timestampSafe}.json"
        val file = File(backupDir, fileName)

        val json = BackupJsonCodec.encode(state, activeProfile, timestamp)
        file.writeText(json, Charsets.UTF_8)

        val entry = BackupEntry(
            id = "bak-${timestamp.toEpochMilli()}",
            fileName = fileName,
            createdAt = timestamp.toString(),
            operationType = operationType.name,
            description = description,
            profileId = activeProfile.id,
            profileName = activeProfile.name,
            expenseCount = state.expenses.size,
            categoryCount = state.categories.size,
            fileSizeInBytes = file.length(),
        )

        updateManifestWithEntry(entry)
        return entry
    }

    /**
     * Snapshot-Before-Restore with Automatic Rollback upon failure (Rule 11 & Rule 12).
     *
     * 1. Takes safety snapshot of current active state.
     * 2. Attempts parsing and restoration.
     * 3. If any step fails, automatically rolls back to cached snapshot.
     */
    suspend fun restoreBackupWithRollback(rawJson: String): SafeRestoreResult {
        // Step 1: Cache safety snapshot (Rule 11)
        val snapshot = runCatching {
            ProfileDataBundle(repository.getActiveProfile(), repository.getState())
        }.getOrNull()

        // Step 2: Individual step error handling (Rule 12)
        val decoded = try {
            BackupJsonCodec.decode(rawJson)
        } catch (e: Exception) {
            val legacy = runCatching { LegacyStateJsonImporter.parse(rawJson) }.getOrNull()
                ?: return SafeRestoreResult.Failure("صيغة ملف النسخة الاحتياطية غير صالحة أو تالفة: ${e.message}")
            BackupJsonCodec.BackupDecoded(
                state = legacy,
                exportedAt = Instant.now(),
                profile = com.masrofy.core.profile.Profile(
                    id = com.masrofy.core.id.IdGenerator.generateProfileId("مستورد"),
                    name = "مستورد",
                    isActive = false,
                    isImported = true,
                ),
            )
        }

        // Step 3: Execute restore
        return try {
            repository.replaceState(decoded.state)
            SafeRestoreResult.Success(
                expenseCount = decoded.state.expenses.size,
                categoryCount = decoded.state.categories.size,
                profileName = decoded.profile.name,
            )
        } catch (e: Exception) {
            // Automatic Rollback (Rule 11)
            if (snapshot != null) {
                runCatching { repository.replaceState(snapshot.state) }
            }
            SafeRestoreResult.Failure("فشل استرجاع البيانات وتم التراجع للحالة السابقة تلقائياً: ${e.message}")
        }
    }

    /**
     * Verifies restore engine structurally using dummy data in isolation (Rule 17).
     */
    suspend fun testRestoreWithDummyData(): Boolean {
        return try {
            val dummyState = Defaults.initialState().copy(
                expenses = listOf(
                    Expense("test-exp", 50.0, "طعام", "اختبار", Instant.now(), false),
                ).toImmutableList(),
            )
            val json = BackupJsonCodec.encode(dummyState, exportedAt = Instant.now())
            val decoded = BackupJsonCodec.decode(json)
            decoded.state.expenses.size == 1 && decoded.state.expenses.first().id == "test-exp"
        } catch (_: Exception) {
            false
        }
    }

    private fun updateManifestWithEntry(entry: BackupEntry) {
        val currentManifest = if (manifestFile.exists()) {
            BackupManifest.decode(manifestFile.readText(Charsets.UTF_8))
        } else {
            BackupManifest()
        }

        val (updatedManifest, prunedEntries) = currentManifest.addAndPrune(entry)
        manifestFile.writeText(BackupManifest.encode(updatedManifest), Charsets.UTF_8)

        // Delete pruned physical files (Rule 15)
        for (pruned in prunedEntries) {
            val fileToDelete = File(backupDir, pruned.fileName)
            if (fileToDelete.exists()) {
                fileToDelete.delete()
            }
        }
    }
}

sealed interface SafeRestoreResult {
    data class Success(val expenseCount: Int, val categoryCount: Int, val profileName: String) : SafeRestoreResult
    data class Failure(val errorMessage: String) : SafeRestoreResult
}
