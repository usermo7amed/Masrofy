package com.masrofy.app.export

import android.content.Context
import android.net.Uri
import com.masrofy.app.data.local.AppDatabase
import com.masrofy.app.data.migration.LegacyStateJsonImporter
import com.masrofy.app.data.repository.RoomMasrofyRepository
import com.masrofy.core.export.BackupJsonCodec
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.profile.BackupOperationType
import com.masrofy.core.profile.ProfileDataBundle
import java.io.File
import java.time.Instant

class BackupFileService(
    private val context: Context,
    private val database: AppDatabase,
) {
    private val repository = RoomMasrofyRepository(database)
    private val safeBackupManager = SafeBackupManager(context, database)

    /**
     * Cache-First Safe JSON Export (Rule 18 & Rule 19).
     * Writes to a temporary cache file first; cleans up immediately if an error occurs.
     */
    suspend fun writeJson(uri: Uri, state: MasrofyState): Unit {
        val cacheDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val tempFile = File(cacheDir, "temp_export_${System.currentTimeMillis()}.json")

        try {
            val activeProfile = runCatching { repository.getActiveProfile() }.getOrNull()
            val payload = BackupJsonCodec.encode(state, activeProfile, Instant.now())
            tempFile.writeText(payload, Charsets.UTF_8)

            context.contentResolver.openOutputStream(uri)?.use { output ->
                tempFile.inputStream().use { input -> input.copyTo(output) }
            } ?: error("تعذر فتح وجهة النسخة الاحتياطية للكتابة")
        } catch (e: Exception) {
            if (tempFile.exists()) tempFile.delete()
            throw e
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }

    /**
     * Exports a specific profile as JSON by its profileId.
     */
    suspend fun exportProfileJson(uri: Uri, profileId: String): Unit {
        val cacheDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val tempFile = File(cacheDir, "temp_export_${System.currentTimeMillis()}.json")

        try {
            val bundle = repository.exportProfile(profileId)
            val payload = BackupJsonCodec.encode(bundle.state, bundle.profile, Instant.now())
            tempFile.writeText(payload, Charsets.UTF_8)

            context.contentResolver.openOutputStream(uri)?.use { output ->
                tempFile.inputStream().use { input -> input.copyTo(output) }
            } ?: error("تعذر فتح وجهة النسخة الاحتياطية للكتابة")
        } catch (e: Exception) {
            if (tempFile.exists()) tempFile.delete()
            throw e
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }

    /**
     * Imports backup as a brand new isolated profile by default (Rule 5 & Rule 6).
     */
    suspend fun importAsNewProfile(uri: Uri, autoActivate: Boolean = false): ImportResult {
        val raw = try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                input.reader(Charsets.UTF_8).readText()
            } ?: error("تعذر قراءة ملف النسخة الاحتياطية")
        } catch (e: Exception) {
            return ImportResult.Failed("تعذر فتح ملف النسخة الاحتياطية: ${e.message}")
        }

        val decoded = try {
            BackupJsonCodec.decode(raw)
        } catch (e: Exception) {
            val legacy = runCatching { LegacyStateJsonImporter.parse(raw) }.getOrNull()
                ?: return ImportResult.Failed("ملف النسخة الاحتياطية غير صالح أو تالف: ${e.message}")
            BackupJsonCodec.BackupDecoded(legacy, Instant.now(), com.masrofy.core.profile.Profile(
                id = com.masrofy.core.id.IdGenerator.generateProfileId("مستورد"),
                name = "مستورد",
                isActive = false,
                isImported = true,
            ))
        }

        return try {
            val bundle = ProfileDataBundle(decoded.profile, decoded.state)
            val created = repository.importAsNewProfile(bundle, autoActivate = autoActivate)
            ImportResult.Imported(
                expenseCount = decoded.state.expenses.size,
                categoryCount = decoded.state.categories.size,
                profileName = created.name,
            )
        } catch (e: Exception) {
            ImportResult.Failed("فشل حفظ البروفايل المستورد: ${e.message}")
        }
    }

    /**
     * Restores backup onto active profile with snapshot-before-restore rollback safety (Rule 11).
     */
    suspend fun restoreOntoActive(uri: Uri): ImportResult {
        // Rule 10: Auto backup before restore
        runCatching {
            safeBackupManager.createBackup(
                operationType = BackupOperationType.AUTO_BEFORE_RESTORE,
                description = "نسخة تلقائية قبل الاسترجاع",
            )
        }

        val raw = try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                input.reader(Charsets.UTF_8).readText()
            } ?: error("تعذر قراءة ملف النسخة الاحتياطية")
        } catch (e: Exception) {
            return ImportResult.Failed("تعذر فتح ملف النسخة الاحتياطية: ${e.message}")
        }

        return when (val result = safeBackupManager.restoreBackupWithRollback(raw)) {
            is SafeRestoreResult.Success -> ImportResult.Imported(
                result.expenseCount,
                result.categoryCount,
                result.profileName,
            )
            is SafeRestoreResult.Failure -> ImportResult.Failed(result.errorMessage)
        }
    }
}

sealed interface ImportResult {
    data class Imported(val expenseCount: Int, val categoryCount: Int, val profileName: String = "") : ImportResult
    data class AlreadyImported(val expenseCount: Int, val categoryCount: Int) : ImportResult
    data class Failed(val reason: String) : ImportResult
}
