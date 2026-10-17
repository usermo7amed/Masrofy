package com.masrofy.app.export

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.masrofy.app.data.local.AppDatabase
import com.masrofy.app.ui.i18n.AppLanguage
import com.masrofy.core.export.BackupJsonCodec
import com.masrofy.core.export.CsvImporter
import com.masrofy.core.model.MasrofyState
import java.io.File
import java.time.Instant
import java.time.ZoneId

/** Coordinates Android SAF/file sharing with the pure export/import services. */
class FileTransferCoordinator(
    private val context: Context,
    private val database: AppDatabase,
) {
    private val backup = BackupFileService(context, database)
    private val csv = CsvFileService(context)
    private val pdf = PdfReportGenerator(ZoneId.systemDefault())

    fun createExportFile(filename: String, mimeType: String): Uri {
        val resolver = context.contentResolver
        val contentValues = android.content.ContentValues().apply {
            put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(android.provider.MediaStore.MediaColumns.MIME_TYPE, mimeType)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS + "/Masrouf")
            }
        }
        val collection = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI
        } else {
            // For older devices, create folder manually in public downloads
            val dir = File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS), "Masrouf")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, filename)
            // Use FileProvider to share this file if needed, but for writing we can just use its Uri
            return Uri.fromFile(file)
        }
        return resolver.insert(collection, contentValues) ?: error("تعذر إنشاء الملف")
    }

    suspend fun exportBackup(uri: Uri, state: MasrofyState) = backup.writeJson(uri, state)

    /** Exports a specific profile as JSON by its profileId */
    suspend fun exportProfile(uri: Uri, profileId: String) = backup.exportProfileJson(uri, profileId)

    /** Imports as an isolated new profile (Rule 5 & Rule 6 - Default Safe Strategy) */
    suspend fun importBackupAsNewProfile(uri: Uri, autoActivate: Boolean = true): ImportResult =
        backup.importAsNewProfile(uri, autoActivate)

    /** Restores over active profile with Snapshot rollback protection (Rule 11) */
    suspend fun restoreBackupOntoActive(uri: Uri): ImportResult =
        backup.restoreOntoActive(uri)

    suspend fun importBackup(uri: Uri): ImportResult =
        backup.importAsNewProfile(uri, autoActivate = true)

    fun exportCsv(uri: Uri, state: MasrofyState, language: AppLanguage) {
        val cacheDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val tempFile = File(cacheDir, "temp_export_${System.currentTimeMillis()}.csv")
        try {
            val tempUri = Uri.fromFile(tempFile)
            csv.writeExpenses(
                tempUri,
                state.expenses,
                state.settings.weeklyCsvColumns,
                ZoneId.systemDefault(),
                language,
            )
            context.contentResolver.openOutputStream(uri)?.use { output ->
                tempFile.inputStream().use { input -> input.copyTo(output) }
            } ?: error("تعذر فتح ملف CSV للكتابة")
        } catch (e: Exception) {
            if (tempFile.exists()) tempFile.delete()
            throw e
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }

    fun exportPdf(uri: Uri, state: MasrofyState, language: AppLanguage, profileName: String? = null) {
        val cacheDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val tempFile = File(cacheDir, "temp_export_${System.currentTimeMillis()}.pdf")
        try {
            tempFile.outputStream().use { output ->
                pdf.writeExpenses(
                    output = output,
                    expenses = state.expenses,
                    language = language,
                    profileName = profileName,
                    personMap = state.personTags.associate { it.id to it.name },
                )
            }
            context.contentResolver.openOutputStream(uri)?.use { output ->
                tempFile.inputStream().use { input -> input.copyTo(output) }
            } ?: error("تعذر فتح ملف PDF للكتابة")
        } catch (e: Exception) {
            if (tempFile.exists()) tempFile.delete()
            throw e
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }

    fun exportExcel(uri: Uri, state: MasrofyState, language: AppLanguage) {
        val cacheDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val tempFile = File(cacheDir, "temp_export_${System.currentTimeMillis()}.xlsx")
        try {
            tempFile.outputStream().use { output ->
                val excelColumns = (state.settings.weeklyCsvColumns + listOf(
                    com.masrofy.core.model.WeeklyCsvColumn.PERSON,
                    com.masrofy.core.model.WeeklyCsvColumn.TAG,
                )).distinct()
                com.masrofy.core.export.FastExcelExporter.exportExpenses(
                    expenses = state.expenses,
                    columns = excelColumns,
                    outputStream = output,
                    zoneId = ZoneId.systemDefault(),
                    arabicHeaders = language == AppLanguage.ARABIC,
                    personMap = state.personTags.associate { it.id to it.name },
                )
            }
            context.contentResolver.openOutputStream(uri)?.use { output ->
                tempFile.inputStream().use { input -> input.copyTo(output) }
            } ?: error("تعذر فتح ملف Excel للكتابة")
        } catch (e: Exception) {
            if (tempFile.exists()) tempFile.delete()
            throw e
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }

    suspend fun importCsv(uri: Uri, current: MasrofyState, merge: Boolean = true): MasrofyState {
        val raw = context.contentResolver.openInputStream(uri)?.use { input ->
            input.reader(Charsets.UTF_8).readText()
        } ?: error("تعذر قراءة ملف CSV")
        return CsvImporter.importExpenses(raw, current, ZoneId.systemDefault(), merge)
    }

    suspend fun importExcel(uri: Uri, current: MasrofyState, merge: Boolean = true): MasrofyState {
        return context.contentResolver.openInputStream(uri)?.use { input ->
            com.masrofy.core.export.FastExcelImporter.importExpenses(input, current, ZoneId.systemDefault(), merge)
        } ?: error("تعذر قراءة ملف Excel")
    }

    fun previewBackup(uri: Uri, current: MasrofyState): com.masrofy.core.export.ImportPreviewData {
        val raw = context.contentResolver.openInputStream(uri)?.use { input ->
            input.reader(Charsets.UTF_8).readText()
        } ?: error("تعذر قراءة ملف النسخة الاحتياطية")
        return try {
            BackupJsonCodec.preview(raw, current)
        } catch (e: Exception) {
            val legacy = runCatching { com.masrofy.app.data.migration.LegacyStateJsonImporter.parse(raw) }.getOrNull()
                ?: throw e
            BackupJsonCodec.previewState(legacy, current)
        }
    }

    fun previewCsv(uri: Uri, current: MasrofyState): com.masrofy.core.export.ImportPreviewData {
        val raw = context.contentResolver.openInputStream(uri)?.use { input ->
            input.reader(Charsets.UTF_8).readText()
        } ?: error("تعذر قراءة ملف CSV")
        return CsvImporter.preview(raw, current, ZoneId.systemDefault())
    }

    fun previewExcel(uri: Uri, current: MasrofyState): com.masrofy.core.export.ImportPreviewData {
        return context.contentResolver.openInputStream(uri)?.use { input ->
            com.masrofy.core.export.FastExcelImporter.preview(input, current, ZoneId.systemDefault())
        } ?: error("تعذر قراءة ملف Excel")
    }

    fun createShareableBackup(state: MasrofyState): Uri {
        val directory = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(directory, "masrofy-backup.json")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val payload = BackupJsonCodec.encode(state, Instant.now())
        file.outputStream().bufferedWriter(Charsets.UTF_8).use { it.write(payload) }
        return uri
    }
}
