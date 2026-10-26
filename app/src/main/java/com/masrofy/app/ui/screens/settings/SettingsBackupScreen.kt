package com.masrofy.app.ui.screens.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.masrofy.app.MasrofyApplication
import com.masrofy.app.export.FileTransferCoordinator
import com.masrofy.app.export.ImportResult
import com.masrofy.app.export.ShareFileIntent
import com.masrofy.app.ui.i18n.LocalAppLanguage
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.layout.ResponsiveLazyColumn
import com.masrofy.app.ui.screens.AppGroupedCard
import com.masrofy.app.ui.screens.AppGroupedInternalDivider
import com.masrofy.app.ui.screens.AppScreenHorizontalPadding
import com.masrofy.app.ui.screens.AppScreenVerticalPadding
import com.masrofy.app.ui.screens.AppSettingsRow
import com.masrofy.app.ui.screens.MasrofyCollapsingTopBar
import com.masrofy.app.ui.screens.MasrofyProgressDialog
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing
import com.masrofy.core.export.ImportPreviewData
import com.masrofy.core.model.MasrofyState
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBackupScreen(
    state: MasrofyState,
    viewModel: MasrofyViewModel,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val layoutDirection = LocalLayoutDirection.current

    val fileTransfer = remember(context) {
        val app = context.applicationContext as? MasrofyApplication
        val database = app?.appComponent?.database ?: error("MasrofyApplication is not initialized")
        FileTransferCoordinator(context = context.applicationContext, database = database)
    }

    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now(zone) }

    var pendingBackupPreview by remember { mutableStateOf<Pair<Uri, ImportPreviewData>?>(null) }
    var pendingCsvPreview by remember { mutableStateOf<Pair<Uri, ImportPreviewData>?>(null) }
    var pendingExcelPreview by remember { mutableStateOf<Pair<Uri, ImportPreviewData>?>(null) }

    var feedback by remember { mutableStateOf<String?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var processingMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(feedback) {
        feedback?.let { msg ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            snackbarHostState.showSnackbar(msg)
            feedback = null
        }
    }

    val profilePrefix = activeProfile?.name?.trim()?.replace("\\s+".toRegex(), "_")?.takeIf { it.isNotBlank() } ?: "Profile"
    val dateSuffix = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
    val backupFilename = "masrofy-backup-${profilePrefix}-${dateSuffix}.json"
    val csvFilename = "masrofy-expenses-${profilePrefix}-${dateSuffix}.csv"
    val excelFilename = "masrofy-expenses-${profilePrefix}-${dateSuffix}.xlsx"
    val pdfFilename = "masrofy-report-${profilePrefix}-${dateSuffix}.pdf"

    val createBackup = {
        scope.launch {
            processingMessage = strings.text("saving_backup"); isProcessing = true
            var exportedUri: android.net.Uri? = null
            try {
                val uri = fileTransfer.createExportFile(backupFilename, "application/json")
                fileTransfer.exportBackup(uri, state)
                exportedUri = uri
            } catch (e: Exception) {
                feedback = e.message ?: strings.text("failed_save_backup")
            } finally { isProcessing = false }
            exportedUri?.let { uri ->
                val result = snackbarHostState.showSnackbar(strings.text("saved_backup"), actionLabel = "فتح")
                if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/json")
                        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    }
                    context.startActivity(Intent.createChooser(intent, "فتح"))
                }
            }
        }
    }

    val openBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            processingMessage = strings.text("loading"); isProcessing = true
            try {
                val preview = fileTransfer.previewBackup(uri, state)
                pendingBackupPreview = uri to preview
            } catch (e: Exception) {
                feedback = e.message ?: strings.text("failed_save_backup")
            } finally { isProcessing = false }
        }
    }

    val createCsv = {
        scope.launch {
            processingMessage = strings.text("exporting_csv"); isProcessing = true
            var exportedUri: android.net.Uri? = null
            try {
                val uri = fileTransfer.createExportFile(csvFilename, "text/csv")
                fileTransfer.exportCsv(uri, state, language)
                exportedUri = uri
            } catch (e: Exception) {
                feedback = e.message ?: strings.text("failed_export_csv")
            } finally { isProcessing = false }
            exportedUri?.let { uri ->
                val result = snackbarHostState.showSnackbar(strings.text("exported_csv"), actionLabel = "فتح")
                if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "text/csv")
                        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    }
                    context.startActivity(Intent.createChooser(intent, "فتح"))
                }
            }
        }
    }

    val openCsv = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            processingMessage = strings.text("loading"); isProcessing = true
            try {
                val preview = fileTransfer.previewCsv(uri, state)
                pendingCsvPreview = uri to preview
            } catch (e: Exception) {
                feedback = e.message ?: strings.text("failed_import_csv")
            } finally { isProcessing = false }
        }
    }

    val createExcel = {
        scope.launch {
            processingMessage = strings.text("exporting_excel"); isProcessing = true
            var exportedUri: android.net.Uri? = null
            try {
                val uri = fileTransfer.createExportFile(excelFilename, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                fileTransfer.exportExcel(uri, state, language)
                exportedUri = uri
            } catch (e: Exception) {
                feedback = e.message ?: strings.text("failed_export_excel")
            } finally { isProcessing = false }
            exportedUri?.let { uri ->
                val result = snackbarHostState.showSnackbar(strings.text("exported_excel"), actionLabel = "فتح")
                if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    }
                    context.startActivity(Intent.createChooser(intent, "فتح"))
                }
            }
        }
    }

    val openExcel = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            processingMessage = strings.text("loading"); isProcessing = true
            try {
                val preview = fileTransfer.previewExcel(uri, state)
                pendingExcelPreview = uri to preview
            } catch (e: Exception) {
                feedback = e.message ?: strings.text("failed_import_excel")
            } finally { isProcessing = false }
        }
    }

    val createPdf = {
        scope.launch {
            processingMessage = strings.text("exporting_pdf"); isProcessing = true
            var exportedUri: android.net.Uri? = null
            try {
                val uri = fileTransfer.createExportFile(pdfFilename, "application/pdf")
                fileTransfer.exportPdf(uri, state, language, activeProfile?.name)
                exportedUri = uri
            } catch (e: Exception) {
                feedback = e.message ?: strings.text("failed_export_pdf")
            } finally { isProcessing = false }
            exportedUri?.let { uri ->
                val result = snackbarHostState.showSnackbar(strings.text("exported_pdf"), actionLabel = "فتح")
                if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/pdf")
                        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    }
                    context.startActivity(Intent.createChooser(intent, "فتح"))
                }
            }
        }
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val navBarsBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            MasrofyCollapsingTopBar(
                title = strings.text("data_backup"),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.text("back"),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val smartBottomInset = maxOf(
            innerPadding.calculateBottomPadding(),
            navBarsBottom,
        )

        val effectivePadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection),
            top = innerPadding.calculateTopPadding(),
            end = innerPadding.calculateEndPadding(layoutDirection),
            bottom = smartBottomInset,
        )

        ResponsiveLazyColumn(
            paddingValues = effectivePadding,
            maxContentWidth = 900.dp,
            horizontalPadding = AppScreenHorizontalPadding,
            verticalPadding = AppScreenVerticalPadding,
        ) {
            // ────────────────────────────────────────────────────────────────
            // Hero Header Card: معلومات الحساب وحالة الأمان
            // ────────────────────────────────────────────────────────────────
            item {
                BackupHeroHeaderCard(
                    profileName = activeProfile?.name ?: strings.text("default"),
                    expenseCount = state.expenses.size,
                )
            }

            item { Spacer(Modifier.height(AppSpacing.m)) }

            // ────────────────────────────────────────────────────────────────
            // Section 1: النسخ الاحتياطي والاستعادة (JSON)
            // ────────────────────────────────────────────────────────────────
            item {
                Text(
                    text = strings.text("backup_restore_card_title"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = AppSpacing.xs, bottom = AppSpacing.xs),
                )
            }
            item {
                AppGroupedCard {
                    AppSettingsRow(
                        icon = Icons.Outlined.FileUpload,
                        iconTint = Color(0xFF6366F1), // Indigo
                        title = strings.text("backup"),
                        subtitle = strings.text("backup_card_create_desc"),
                        onClick = { createBackup() },
                    )
                    AppGroupedInternalDivider()
                    AppSettingsRow(
                        icon = Icons.Outlined.FileDownload,
                        iconTint = Color(0xFF8B5CF6), // Violet
                        title = strings.text("import_backup"),
                        subtitle = strings.text("backup_card_restore_desc"),
                        onClick = { openBackup.launch(arrayOf("application/json", "text/plain")) },
                    )
                    AppGroupedInternalDivider()
                    AppSettingsRow(
                        icon = Icons.Outlined.Share,
                        iconTint = Color(0xFF10B981), // Emerald Green
                        title = strings.text("share_backup"),
                        subtitle = strings.text("backup_card_share_desc"),
                        onClick = {
                            runCatching {
                                val uri = fileTransfer.createShareableBackup(state)
                                context.startActivity(
                                    Intent.createChooser(
                                        ShareFileIntent.create(context, uri, "application/json", backupFilename),
                                        strings.text("share_backup"),
                                    ),
                                )
                            }.onFailure { feedback = it.message ?: strings.text("share_backup_error") }
                        },
                    )
                }
            }

            item { Spacer(Modifier.height(AppSpacing.m)) }

            // ────────────────────────────────────────────────────────────────
            // Section 2: تصدير التقارير والبيانات (Export Data)
            // ────────────────────────────────────────────────────────────────
            item {
                Text(
                    text = strings.text("export_card_title"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = AppSpacing.xs, bottom = AppSpacing.xs),
                )
            }
            item {
                AppGroupedCard {
                    AppSettingsRow(
                        icon = Icons.Outlined.TableChart,
                        iconTint = Color(0xFF16A34A), // Excel Green
                        title = strings.text("export_excel"),
                        subtitle = strings.text("export_excel_desc"),
                        onClick = { createExcel() },
                    )
                    AppGroupedInternalDivider()
                    AppSettingsRow(
                        icon = Icons.Outlined.TableChart,
                        iconTint = Color(0xFF0D9488), // Teal
                        title = strings.text("export_csv"),
                        subtitle = strings.text("export_csv_desc"),
                        onClick = { createCsv() },
                    )
                    AppGroupedInternalDivider()
                    AppSettingsRow(
                        icon = Icons.Outlined.PictureAsPdf,
                        iconTint = Color(0xFFE11D48), // Rose / PDF Red
                        title = strings.text("export_pdf"),
                        subtitle = strings.text("export_pdf_desc"),
                        onClick = { createPdf() },
                    )
                }
            }

            item { Spacer(Modifier.height(AppSpacing.m)) }

            // ────────────────────────────────────────────────────────────────
            // Section 3: الاستيراد الخارجي (External Import)
            // ────────────────────────────────────────────────────────────────
            item {
                Text(
                    text = strings.text("import_card_title"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = AppSpacing.xs, bottom = AppSpacing.xs),
                )
            }
            item {
                AppGroupedCard {
                    AppSettingsRow(
                        icon = Icons.Outlined.FileDownload,
                        iconTint = Color(0xFF0284C7), // Sky Blue
                        title = strings.text("import_csv"),
                        subtitle = strings.text("import_csv_desc"),
                        onClick = {
                            openCsv.launch(arrayOf("text/csv", "text/comma-separated-values", "application/csv"))
                        },
                    )
                    AppGroupedInternalDivider()
                    AppSettingsRow(
                        icon = Icons.Outlined.TableChart,
                        iconTint = Color(0xFFD97706), // Warm Amber
                        title = strings.text("import_excel"),
                        subtitle = strings.text("import_excel_desc"),
                        onClick = {
                            openExcel.launch(
                                arrayOf(
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                    "application/vnd.ms-excel",
                                )
                            )
                        },
                    )
                }
            }

            item { Spacer(Modifier.height(AppSpacing.m)) }

            // ────────────────────────────────────────────────────────────────
            // Note Card: ملاحظة مهمة حول الاستيراد
            // ────────────────────────────────────────────────────────────────
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(AppSpacing.cardPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.m),
                    ) {
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(AppIconSizes.extraSmall),
                                )
                            }
                        }
                        Text(
                            text = strings.text("import_note"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(AppSpacing.base)) }
        }
    }

    // ── Preview Dialog: JSON Backup ──
    pendingBackupPreview?.let { (uri, preview) ->
        ImportPreviewDialog(
            preview = preview,
            primaryLabel = strings.text("import_as_new_profile"),
            primaryDesc = strings.text("import_as_new_profile_desc"),
            onPrimary = {
                pendingBackupPreview = null
                scope.launch {
                    processingMessage = strings.text("importing_backup"); isProcessing = true
                    try {
                        when (val result = fileTransfer.importBackupAsNewProfile(uri, autoActivate = true)) {
                            is ImportResult.Imported -> feedback = "${strings.text("imported_expense", result.expenseCount)} (${result.profileName})"
                            is ImportResult.Failed -> feedback = result.reason
                            else -> feedback = strings.text("saved")
                        }
                    } finally { isProcessing = false }
                }
            },
            secondaryLabel = strings.text("restore_onto_active"),
            secondaryDesc = strings.text("restore_onto_active_desc"),
            onSecondary = {
                pendingBackupPreview = null
                scope.launch {
                    processingMessage = strings.text("importing_backup"); isProcessing = true
                    try {
                        when (val result = fileTransfer.restoreBackupOntoActive(uri)) {
                            is ImportResult.Imported -> feedback = strings.text("imported_expense", result.expenseCount)
                            is ImportResult.Failed -> feedback = result.reason
                            else -> feedback = strings.text("saved")
                        }
                    } finally { isProcessing = false }
                }
            },
            onDismiss = { pendingBackupPreview = null },
        )
    }

    // ── Preview Dialog: CSV Import ──
    pendingCsvPreview?.let { (uri, preview) ->
        ImportPreviewDialog(
            preview = preview,
            primaryLabel = strings.text("import_merge"),
            primaryDesc = strings.text("import_strategy_merge_desc"),
            onPrimary = {
                pendingCsvPreview = null
                scope.launch {
                    processingMessage = strings.text("importing_csv"); isProcessing = true
                    try {
                        feedback = runCatching {
                            val imported = fileTransfer.importCsv(uri, state, merge = true)
                            viewModel.replaceState(imported).getOrThrow()
                            strings.text("imported_csv")
                        }.getOrElse { it.message ?: strings.text("failed_import_csv") }
                    } finally { isProcessing = false }
                }
            },
            secondaryLabel = strings.text("import_replace"),
            secondaryDesc = strings.text("import_strategy_replace_desc"),
            onSecondary = {
                pendingCsvPreview = null
                scope.launch {
                    processingMessage = strings.text("importing_csv"); isProcessing = true
                    try {
                        feedback = runCatching {
                            val imported = fileTransfer.importCsv(uri, state, merge = false)
                            viewModel.replaceState(imported).getOrThrow()
                            strings.text("imported_csv")
                        }.getOrElse { it.message ?: strings.text("failed_import_csv") }
                    } finally { isProcessing = false }
                }
            },
            onDismiss = { pendingCsvPreview = null },
        )
    }

    // ── Preview Dialog: Excel Import ──
    pendingExcelPreview?.let { (uri, preview) ->
        ImportPreviewDialog(
            preview = preview,
            primaryLabel = strings.text("import_merge"),
            primaryDesc = strings.text("import_strategy_merge_desc"),
            onPrimary = {
                pendingExcelPreview = null
                scope.launch {
                    processingMessage = strings.text("importing_excel"); isProcessing = true
                    try {
                        feedback = runCatching {
                            val imported = fileTransfer.importExcel(uri, state, merge = true)
                            viewModel.replaceState(imported).getOrThrow()
                            strings.text("imported_excel")
                        }.getOrElse { it.message ?: strings.text("failed_import_excel") }
                    } finally { isProcessing = false }
                }
            },
            secondaryLabel = strings.text("import_replace"),
            secondaryDesc = strings.text("import_strategy_replace_desc"),
            onSecondary = {
                pendingExcelPreview = null
                scope.launch {
                    processingMessage = strings.text("importing_excel"); isProcessing = true
                    try {
                        feedback = runCatching {
                            val imported = fileTransfer.importExcel(uri, state, merge = false)
                            viewModel.replaceState(imported).getOrThrow()
                            strings.text("imported_excel")
                        }.getOrElse { it.message ?: strings.text("failed_import_excel") }
                    } finally { isProcessing = false }
                }
            },
            onDismiss = { pendingExcelPreview = null },
        )
    }

    MasrofyProgressDialog(visible = isProcessing, message = processingMessage)
}

// ─────────────────────────────────────────────────────────────────────────────
// Components
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun BackupHeroHeaderCard(
    profileName: String,
    expenseCount: Int,
) {
    val strings = LocalAppStrings.current
    val indigoAccent = Color(0xFF6366F1) // Indigo

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        border = BorderStroke(1.5.dp, indigoAccent.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.m),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
            ) {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = MaterialTheme.shapes.large,
                    color = indigoAccent.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, indigoAccent.copy(alpha = 0.35f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = indigoAccent,
                            modifier = Modifier.size(AppIconSizes.medium),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profileName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$expenseCount ${strings.text("expenses")}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = AppSpacing.m, vertical = AppSpacing.s),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(Color(0xFF10B981), CircleShape),
                    )
                    Text(
                        text = strings.text("app_local_private"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

// ── ImportPreviewDialog ────────────────────────────────────────────────────────

@Composable
internal fun ImportPreviewDialog(
    preview: ImportPreviewData,
    primaryLabel: String,
    primaryDesc: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    secondaryDesc: String,
    onSecondary: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val numberFormat = remember {
        NumberFormat.getNumberInstance(Locale.getDefault()).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        icon = {
            Icon(
                Icons.Outlined.FileDownload,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(AppIconSizes.large),
            )
        },
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
            ) {
                Text(
                    text = strings.text("preview_title"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = preview.format,
                        modifier = Modifier.padding(horizontal = AppSpacing.s, vertical = 2.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.s),
            ) {
                // Summary Stats Card
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Column(
                        modifier = Modifier.padding(AppSpacing.m),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = strings.text("preview_expense_count"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${preview.expenseCount}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = strings.text("preview_total_amount"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = numberFormat.format(preview.totalAmount),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        val start = preview.dateRangeStart
                        val end = preview.dateRangeEnd
                        if (start != null && end != null) {
                            val startStr = DateTimeFormatter.ISO_LOCAL_DATE.format(start.atZone(ZoneId.systemDefault()))
                            val endStr = DateTimeFormatter.ISO_LOCAL_DATE.format(end.atZone(ZoneId.systemDefault()))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "الفترة الزمنية",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "$startStr → $endStr",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                        if (preview.categories.isNotEmpty()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = AppSpacing.xxs))
                            Text(
                                text = "${strings.text("preview_categories")}: ${preview.categories.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (preview.newCategories.isNotEmpty()) {
                                Text(
                                    text = "${strings.text("preview_new_categories")}: +${preview.newCategories.size} (${preview.newCategories.joinToString("، ")})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                        if (preview.persons.isNotEmpty()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = AppSpacing.xxs))
                            Text(
                                text = "${strings.text("preview_persons")}: ${preview.persons.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (preview.newPersons.isNotEmpty()) {
                                Text(
                                    text = "${strings.text("preview_new_persons")}: +${preview.newPersons.size} (${preview.newPersons.joinToString("، ")})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }

                // Warnings Card (if any)
                if (preview.warningRows.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                    ) {
                        Column(modifier = Modifier.padding(AppSpacing.s)) {
                            Text(
                                text = strings.text("preview_warnings") + " (${preview.warningRows.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold,
                            )
                            preview.warningRows.take(3).forEach { warning ->
                                Text(
                                    text = "• $warning",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                            if (preview.warningRows.size > 3) {
                                Text(
                                    text = "... و ${preview.warningRows.size - 3} ملاحظات أخرى",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }
                }

                Text(
                    text = strings.text("import_strategy_message"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Option 1: Primary
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    onClick = onPrimary,
                ) {
                    Column(
                        modifier = Modifier.padding(AppSpacing.m),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                    ) {
                        Text(
                            text = primaryLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = primaryDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                    }
                }

                // Option 2: Secondary
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
                    onClick = onSecondary,
                ) {
                    Column(
                        modifier = Modifier.padding(AppSpacing.m),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                    ) {
                        Text(
                            text = secondaryLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Text(
                            text = secondaryDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss, shape = MaterialTheme.shapes.large) {
                Text(strings.text("cancel"), fontWeight = FontWeight.Medium)
            }
        },
    )
}
