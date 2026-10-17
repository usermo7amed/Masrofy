package com.masrofy.app.export

import android.content.Context
import android.net.Uri
import com.masrofy.core.export.CsvExporter
import com.masrofy.core.model.Expense
import com.masrofy.core.model.WeeklyCsvColumn
import com.masrofy.app.ui.i18n.AppLanguage
import java.time.ZoneId

class CsvFileService(private val context: Context) {
    fun writeExpenses(
        uri: Uri,
        expenses: List<Expense>,
        columns: List<WeeklyCsvColumn>,
        zoneId: ZoneId = ZoneId.systemDefault(),
        language: AppLanguage = AppLanguage.ARABIC,
    ) {
        val csv = CsvExporter.exportExpenses(
            expenses = expenses,
            columns = columns,
            zoneId = zoneId,
            arabicHeaders = language == AppLanguage.ARABIC,
        )
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
            output.writer(Charsets.UTF_8).use { writer -> writer.write(csv) }
        } ?: error("تعذر فتح ملف CSV للكتابة")
    }
}
