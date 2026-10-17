package com.masrofy.core.backup

import com.masrofy.core.profile.BackupOperationType
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant

/**
 * Metadata entry representing a recorded backup in the central manifest (Rule 16).
 */
@Serializable
data class BackupEntry(
    val id: String,
    val fileName: String,
    val createdAt: String,
    val operationType: String,
    val description: String,
    val profileId: String,
    val profileName: String,
    val expenseCount: Int,
    val categoryCount: Int,
    val fileSizeInBytes: Long = 0L,
)

/**
 * Centralized Backup Manifest (Rule 16).
 * Maintains a single trusted source of truth for all valid automated and manual backups.
 */
@Serializable
data class BackupManifest(
    val version: Int = 1,
    val entries: List<BackupEntry> = emptyList(),
) {
    companion object {
        const val MAX_AUTO_BACKUPS = 5

        private val json = Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        }

        fun encode(manifest: BackupManifest): String = json.encodeToString(manifest)

        fun decode(raw: String): BackupManifest = runCatching {
            json.decodeFromString<BackupManifest>(raw)
        }.getOrDefault(BackupManifest())
    }

    /**
     * Adds an entry and prunes older automated backups if exceeding [maxAutoBackups] (Rule 15).
     * Manual backups are retained.
     */
    fun addAndPrune(
        newEntry: BackupEntry,
        maxAutoBackups: Int = MAX_AUTO_BACKUPS,
    ): Pair<BackupManifest, List<BackupEntry>> {
        val updated = entries + newEntry
        val autoEntries = updated.filter { it.operationType != BackupOperationType.MANUAL.name }
        val manualEntries = updated.filter { it.operationType == BackupOperationType.MANUAL.name }

        val prunedAuto = if (autoEntries.size > maxAutoBackups) {
            val toKeep = autoEntries.takeLast(maxAutoBackups)
            val toDelete = autoEntries.dropLast(maxAutoBackups)
            Pair(toKeep, toDelete)
        } else {
            Pair(autoEntries, emptyList())
        }

        val finalEntries = (manualEntries + prunedAuto.first).sortedBy { it.createdAt }
        return Pair(BackupManifest(version = version, entries = finalEntries), prunedAuto.second)
    }
}
