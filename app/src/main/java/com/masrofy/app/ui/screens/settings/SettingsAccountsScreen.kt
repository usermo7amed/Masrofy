package com.masrofy.app.ui.screens.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.layout.ResponsiveLazyColumn
import com.masrofy.app.ui.profile.ProfileVisuals
import com.masrofy.app.ui.screens.AppDestructiveConfirmDialog
import com.masrofy.app.ui.screens.AppGroupedCard
import com.masrofy.app.ui.screens.AppGroupedInternalDivider
import com.masrofy.app.ui.screens.AppScreenHorizontalPadding
import com.masrofy.app.ui.screens.AppScreenVerticalPadding
import com.masrofy.app.ui.screens.AppSettingsRow
import com.masrofy.app.ui.screens.MasrofyCollapsingTopBar
import com.masrofy.app.ui.screens.MasrofyProgressDialog
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppMotion
import com.masrofy.app.ui.theme.AppSpacing
import com.masrofy.core.export.ImportPreviewData
import com.masrofy.core.profile.Profile
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAccountsScreen(
    viewModel: MasrofyViewModel,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val layoutDirection = LocalLayoutDirection.current

    val fileTransfer = remember(context) {
        val app = context.applicationContext as? MasrofyApplication
        val database = app?.appComponent?.database ?: error("MasrofyApplication is not initialized")
        FileTransferCoordinator(context = context.applicationContext, database = database)
    }

    val today = remember { LocalDate.now(ZoneId.systemDefault()) }
    val dateSuffix = today.format(DateTimeFormatter.ISO_LOCAL_DATE)

    var profileDialog by remember { mutableStateOf(false) }
    var profileToEdit by remember { mutableStateOf<Profile?>(null) }
    var profileToDelete by remember { mutableStateOf<Profile?>(null) }
    var profileToExport by remember { mutableStateOf<Profile?>(null) }

    var feedback by remember { mutableStateOf<String?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var processingMessage by remember { mutableStateOf<String?>(null) }
    var pendingBackupPreview by remember { mutableStateOf<Pair<Uri, ImportPreviewData>?>(null) }

    LaunchedEffect(feedback) {
        feedback?.let { msg ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            snackbarHostState.showSnackbar(msg)
            feedback = null
        }
    }

    val createProfileBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val target = profileToExport
        profileToExport = null
        if (uri != null && target != null) scope.launch {
            processingMessage = strings.text("saving_backup"); isProcessing = true
            try {
                fileTransfer.exportProfile(uri, target.id)
                feedback = strings.text("export_profile_success")
            } catch (e: Exception) {
                feedback = e.message ?: strings.text("failed_save_backup")
            } finally { isProcessing = false }
        }
    }

    val openBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            processingMessage = strings.text("loading"); isProcessing = true
            try {
                val preview = fileTransfer.previewBackup(
                    uri,
                    (viewModel.uiState.value as? com.masrofy.app.ui.state.MasrofyUiState.Ready)?.data
                        ?: com.masrofy.core.domain.Defaults.initialState()
                )
                pendingBackupPreview = uri to preview
            } catch (e: Exception) {
                feedback = e.message ?: strings.text("failed_save_backup")
            } finally { isProcessing = false }
        }
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val navBarsBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            MasrofyCollapsingTopBar(
                title = strings.text("tab_profiles"),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.text("back"),
                        )
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = { profileDialog = true },
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.padding(end = AppSpacing.s),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(AppIconSizes.small),
                        )
                        Spacer(Modifier.width(AppSpacing.xs))
                        Text(strings.text("add_profile"), fontWeight = FontWeight.SemiBold)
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
            // Hero Card: الحساب النشط حالياً
            // ────────────────────────────────────────────────────────────────
            activeProfile?.let { current ->
                item {
                    Text(
                        text = strings.text("active_profile"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = AppSpacing.xs, bottom = AppSpacing.xs),
                    )
                }
                item {
                    val profileColor = ProfileVisuals.parseColor(current.colorHex)
                    val profileIcon = ProfileVisuals.parseIcon(current.colorHex)

                    ActiveProfileHeroCard(
                        profile = current,
                        profileColor = profileColor,
                        profileIcon = profileIcon,
                        onEdit = { profileToEdit = current },
                        onExport = {
                            profileToExport = current
                            val profilePrefix = current.name.trim().replace("\\s+".toRegex(), "_").ifBlank { "Profile" }
                            createProfileBackup.launch("masrofy-backup-${profilePrefix}-${dateSuffix}.json")
                        },
                    )
                }
            }

            // ────────────────────────────────────────────────────────────────
            // Section: الحسابات الأخرى (إن وُجدت)
            // ────────────────────────────────────────────────────────────────
            val otherProfiles = profiles.filter { it.id != activeProfile?.id }
            if (otherProfiles.isNotEmpty()) {
                item { Spacer(Modifier.height(AppSpacing.m)) }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.xs, vertical = AppSpacing.xs),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.text("switch_profile"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "${otherProfiles.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                items(
                    count = otherProfiles.size,
                    key = { otherProfiles[it].id },
                ) { index ->
                    val profile = otherProfiles[index]
                    val itemColor = ProfileVisuals.parseColor(profile.colorHex)
                    val itemIcon = ProfileVisuals.parseIcon(profile.colorHex)

                    OtherProfileCardItem(
                        profile = profile,
                        itemColor = itemColor,
                        itemIcon = itemIcon,
                        onSwitch = {
                            scope.launch { viewModel.switchProfile(profile.id) }
                        },
                        onEdit = { profileToEdit = profile },
                        onExport = {
                            profileToExport = profile
                            val profilePrefix = profile.name.trim().replace("\\s+".toRegex(), "_").ifBlank { "Profile" }
                            createProfileBackup.launch("masrofy-backup-${profilePrefix}-${dateSuffix}.json")
                        },
                        onDelete = { profileToDelete = profile },
                    )
                    Spacer(Modifier.height(AppSpacing.s))
                }
            }

            item { Spacer(Modifier.height(AppSpacing.m)) }

            // ────────────────────────────────────────────────────────────────
            // Quick Actions: إنشاء حساب واستيراد
            // ────────────────────────────────────────────────────────────────
            item {
                Text(
                    text = strings.text("settings"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = AppSpacing.xs, bottom = AppSpacing.xs),
                )
            }
            item {
                AppGroupedCard {
                    AppSettingsRow(
                        icon = Icons.Outlined.Add,
                        iconTint = Color(0xFF8B5CF6), // Violet
                        title = strings.text("add_profile"),
                        subtitle = strings.text("onboarding_1_title"),
                        onClick = { profileDialog = true },
                    )
                    AppGroupedInternalDivider()
                    AppSettingsRow(
                        icon = Icons.Outlined.FileDownload,
                        iconTint = Color(0xFF0284C7), // Sky Blue
                        title = strings.text("import_backup"),
                        subtitle = strings.text("backup_card_restore_desc"),
                        onClick = { openBackup.launch(arrayOf("application/json", "text/plain")) },
                    )
                }
            }

            item { Spacer(Modifier.height(AppSpacing.m)) }

            // ────────────────────────────────────────────────────────────────
            // Information Card
            // ────────────────────────────────────────────────────────────────
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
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
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(AppIconSizes.extraSmall),
                                )
                            }
                        }
                        Text(
                            text = strings.text("app_local_private"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(AppSpacing.base)) }
        }
    }

    // Dialog: Add Profile
    if (profileDialog) {
        ProfileFormDialog(
            title = strings.text("add_profile"),
            confirmLabel = strings.text("saved"),
            initialName = "",
            initialColorHex = ProfileVisuals.DEFAULT_COLOR,
            initialIconId = ProfileVisuals.DEFAULT_ICON,
            onDismiss = { profileDialog = false },
            onSave = { name, composite ->
                profileDialog = false
                scope.launch { viewModel.createProfile(name, composite, activate = true) }
            },
        )
    }

    // Dialog: Edit Profile
    profileToEdit?.let { profile ->
        ProfileFormDialog(
            title = strings.text("edit_profile"),
            confirmLabel = strings.text("saved"),
            initialName = profile.name,
            initialColorHex = ProfileVisuals.getColorHex(profile.colorHex),
            initialIconId = ProfileVisuals.getIconId(profile.colorHex),
            onDismiss = { profileToEdit = null },
            onSave = { newName, composite ->
                profileToEdit = null
                scope.launch { viewModel.updateProfile(profile.id, newName, composite) }
            },
        )
    }

    // Dialog: Delete Profile
    profileToDelete?.let { profile ->
        val isDeletingActive = profile.id == activeProfile?.id
        AppDestructiveConfirmDialog(
            title = strings.text("delete_profile_title"),
            message = strings.text("delete_profile_message", profile.name),
            impactMessage = if (isDeletingActive) strings.text("delete_active_profile_warning") else null,
            confirmLabel = strings.text("delete"),
            cancelLabel = strings.text("cancel"),
            onConfirm = {
                val toDelete = profile
                profileToDelete = null
                scope.launch { viewModel.deleteProfile(toDelete.id) }
            },
            onDismiss = { profileToDelete = null },
        )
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

    MasrofyProgressDialog(
        visible = isProcessing,
        message = processingMessage ?: strings.text("loading"),
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Components
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ActiveProfileHeroCard(
    profile: Profile,
    profileColor: Color,
    profileIcon: ImageVector,
    onEdit: () -> Unit,
    onExport: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        border = BorderStroke(1.5.dp, profileColor.copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.base),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
            ) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = profileColor.copy(alpha = 0.2f),
                    border = BorderStroke(2.dp, profileColor.copy(alpha = 0.6f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = profileIcon,
                            contentDescription = null,
                            tint = profileColor,
                            modifier = Modifier.size(AppIconSizes.medium),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (profile.isImported) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = strings.text("imported_badge"),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFF10B981), CircleShape),
                        )
                        Text(
                            text = strings.text("active_profile"),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // Quick actions on the active profile
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
            ) {
                FilledTonalButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                    Spacer(Modifier.width(AppSpacing.xs))
                    Text(strings.text("edit_profile"), fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onExport,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FileUpload,
                        contentDescription = null,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                    Spacer(Modifier.width(AppSpacing.xs))
                    Text(strings.text("export_profile"), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun OtherProfileCardItem(
    profile: Profile,
    itemColor: Color,
    itemIcon: ImageVector,
    onSwitch: () -> Unit,
    onEdit: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable { onSwitch() },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.cardPadding, vertical = AppSpacing.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = CircleShape,
                color = itemColor.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, itemColor.copy(alpha = 0.35f)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = itemIcon,
                        contentDescription = null,
                        tint = itemColor,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (profile.isImported) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = strings.text("imported_badge"),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
                Text(
                    text = strings.text("switch_profile_tap"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Trailing actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                IconButton(
                    onClick = onExport,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FileUpload,
                        contentDescription = strings.text("export_profile"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = strings.text("edit_profile"),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = strings.text("delete"),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                }
            }
        }
    }
}

// ── ProfileFormDialog ────────────────────────────────────────────────────────

@Composable
internal fun ProfileFormDialog(
    title: String,
    confirmLabel: String,
    initialName: String = "",
    initialColorHex: String = ProfileVisuals.DEFAULT_COLOR,
    initialIconId: String = ProfileVisuals.DEFAULT_ICON,
    onDismiss: () -> Unit,
    onSave: (name: String, compositeColorHex: String) -> Unit,
) {
    val strings = LocalAppStrings.current
    var name by remember { mutableStateOf(initialName) }
    var selectedColorHex by remember { mutableStateOf(initialColorHex) }
    var selectedIconId by remember { mutableStateOf(initialIconId) }
    var isError by remember { mutableStateOf(false) }

    val activeColor = runCatching {
        Color(android.graphics.Color.parseColor(selectedColorHex))
    }.getOrElse { MaterialTheme.colorScheme.primary }

    val activeIcon = ProfileVisuals.ICONS.firstOrNull { it.id == selectedIconId }?.icon ?: Icons.Outlined.Person

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.base),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier
                            .size(AppIconSizes.avatarMedium)
                            .border(2.5.dp, activeColor, CircleShape),
                        shape = CircleShape,
                        color = activeColor.copy(alpha = 0.15f),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = activeIcon,
                                contentDescription = null,
                                tint = activeColor,
                                modifier = Modifier.size(AppIconSizes.large),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (isError && it.isNotBlank()) isError = false
                    },
                    label = { Text(strings.text("profile_name")) },
                    isError = isError,
                    supportingText = if (isError) {
                        { Text(strings.text("field_required"), color = MaterialTheme.colorScheme.error) }
                    } else null,
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                )

                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.s)) {
                    Text(
                        text = strings.text("profile_icon"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
                    ) {
                        ProfileVisuals.ICONS.forEach { item ->
                            val isSelected = item.id == selectedIconId
                            Surface(
                                modifier = Modifier
                                    .size(AppIconSizes.pickerItem)
                                    .clip(CircleShape)
                                    .clickable { selectedIconId = item.id }
                                    .then(
                                        if (isSelected) Modifier.border(2.5.dp, activeColor, CircleShape)
                                        else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), CircleShape)
                                    ),
                                shape = CircleShape,
                                color = if (isSelected) activeColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = strings.text(item.labelKey),
                                        tint = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(AppIconSizes.small),
                                    )
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.s)) {
                    Text(
                        text = strings.text("profile_color"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
                    ) {
                        ProfileVisuals.COLORS.forEach { hex ->
                            val isSelected = hex.equals(selectedColorHex, ignoreCase = true)
                            val itemColor = runCatching {
                                Color(android.graphics.Color.parseColor(hex))
                            }.getOrElse { Color.Gray }

                            Surface(
                                modifier = Modifier
                                    .size(AppIconSizes.iconContainer)
                                    .clip(CircleShape)
                                    .clickable { selectedColorHex = hex }
                                    .then(
                                        if (isSelected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                        else Modifier
                                    ),
                                shape = CircleShape,
                                color = itemColor,
                            ) {
                                if (isSelected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(AppIconSizes.small),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        isError = true
                    } else {
                        val composite = ProfileVisuals.buildComposite(selectedColorHex, selectedIconId)
                        onSave(name.trim(), composite)
                    }
                },
                shape = MaterialTheme.shapes.large,
            ) {
                Text(confirmLabel, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shape = MaterialTheme.shapes.large) {
                Text(strings.text("cancel"), fontWeight = FontWeight.Medium)
            }
        },
    )
}
