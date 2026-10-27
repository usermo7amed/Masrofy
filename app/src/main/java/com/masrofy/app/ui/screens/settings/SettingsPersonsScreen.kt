package com.masrofy.app.ui.screens.settings

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.layout.ResponsiveLazyColumn
import com.masrofy.app.ui.screens.AppDestructiveConfirmDialog
import com.masrofy.app.ui.screens.AppEmptyState
import com.masrofy.app.ui.screens.AppScreenHorizontalPadding
import com.masrofy.app.ui.screens.AppScreenVerticalPadding
import com.masrofy.app.ui.screens.MasrofyCollapsingTopBar
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.PersonTag
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPersonsScreen(
    state: MasrofyState,
    viewModel: MasrofyViewModel,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val layoutDirection = LocalLayoutDirection.current

    var personDialog by remember { mutableStateOf(false) }
    var personToEdit by remember { mutableStateOf<PersonTag?>(null) }
    var personToDelete by remember { mutableStateOf<PersonTag?>(null) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val navBarsBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val totalLinked = remember(state.personTags, state.expenses) {
        val tagIds = state.personTags.map { it.id }.toSet()
        state.expenses.count { it.personId in tagIds }
    }
    val linkedCountByTagId = remember(state.personTags, state.expenses) {
        state.personTags.associate { tag ->
            tag.id to state.expenses.count { it.personId == tag.id }
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            MasrofyCollapsingTopBar(
                title = strings.text("person_tags"),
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
                        onClick = { personDialog = true },
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.padding(end = AppSpacing.s),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(AppIconSizes.small),
                        )
                        Spacer(Modifier.width(AppSpacing.xs))
                        Text(strings.text("add"), fontWeight = FontWeight.SemiBold)
                    }
                },
            )
        },
        floatingActionButton = {
            if (state.personTags.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { personDialog = true },
                    icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                    text = { Text(strings.text("add_person"), fontWeight = FontWeight.Bold) },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        },
    ) { innerPadding ->
        val smartBottomInset = maxOf(
            innerPadding.calculateBottomPadding(),
            navBarsBottom,
        )

        val effectivePadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection),
            top = innerPadding.calculateTopPadding(),
            end = innerPadding.calculateEndPadding(layoutDirection),
            bottom = smartBottomInset + 72.dp, // clearance for FAB
        )

        ResponsiveLazyColumn(
            paddingValues = effectivePadding,
            maxContentWidth = 900.dp,
            horizontalPadding = AppScreenHorizontalPadding,
            verticalPadding = AppScreenVerticalPadding,
        ) {
            if (state.personTags.isEmpty()) {
                item {
                    AppEmptyState(
                        icon = Icons.Outlined.Person,
                        title = strings.text("no_persons"),
                        message = strings.text("person_tags_subtitle"),
                        actionLabel = strings.text("add_person"),
                        onAction = { personDialog = true },
                    )
                }
            } else {
                // ── Summary Header Card ──
                item {
                    PersonsSummaryCard(
                        count = state.personTags.size,
                        totalLinkedExpenses = totalLinked,
                    )
                }

                item { Spacer(Modifier.height(AppSpacing.s)) }

                // ── Persons List ──
                items(
                    count = state.personTags.size,
                    key = { index -> state.personTags[index].id },
                ) { index ->
                    val tag = state.personTags[index]
                    val linkedCount = linkedCountByTagId[tag.id] ?: 0

                    PersonCardItem(
                        personTag = tag,
                        linkedExpenseCount = linkedCount,
                        onEdit = { personToEdit = tag },
                        onDelete = { personToDelete = tag },
                    )
                    Spacer(Modifier.height(AppSpacing.s))
                }
            }
        }
    }

    // Dialog: Add Person
    if (personDialog) {
        PersonTagFormDialog(
            title = strings.text("add_person"),
            confirmLabel = strings.text("add"),
            initialName = "",
            initialNote = "",
            onDismiss = { personDialog = false },
            onSave = { name, note ->
                personDialog = false
                scope.launch { viewModel.addPersonTag(name, null, note) }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
        )
    }

    // Dialog: Edit Person
    personToEdit?.let { tag ->
        PersonTagFormDialog(
            title = strings.text("edit_person"),
            confirmLabel = strings.text("saved"),
            initialName = tag.name,
            initialNote = tag.note ?: "",
            onDismiss = { personToEdit = null },
            onSave = { name, note ->
                personToEdit = null
                scope.launch { viewModel.updatePersonTag(tag.copy(name = name, note = note)) }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
        )
    }

    // Dialog: Delete Person
    personToDelete?.let { tag ->
        val linkedExpensesCount = remember(tag.id, state.expenses) {
            state.expenses.count { it.personId == tag.id }
        }
        AppDestructiveConfirmDialog(
            title = strings.text("delete_person_title"),
            message = strings.text("delete_person_message", tag.name),
            impactMessage = if (linkedExpensesCount > 0) strings.text("delete_person_impact", linkedExpensesCount) else null,
            confirmLabel = strings.text("delete"),
            cancelLabel = strings.text("cancel"),
            onConfirm = {
                val toDelete = tag
                personToDelete = null
                scope.launch { viewModel.deletePersonTag(toDelete.id) }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onDismiss = { personToDelete = null },
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Components
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PersonsSummaryCard(
    count: Int,
    totalLinkedExpenses: Int,
) {
    val strings = LocalAppStrings.current
    val pinkAccent = Color(0xFFEC4899) // Rose / Pink

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = MaterialTheme.shapes.large,
                    color = pinkAccent.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, pinkAccent.copy(alpha = 0.3f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Tag,
                            contentDescription = null,
                            tint = pinkAccent,
                            modifier = Modifier.size(AppIconSizes.medium),
                        )
                    }
                }
                Column {
                    Text(
                        text = strings.text("person_tags"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.text("person_tags_subtitle"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = pinkAccent.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, pinkAccent.copy(alpha = 0.3f)),
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = pinkAccent,
                    modifier = Modifier.padding(horizontal = AppSpacing.s, vertical = AppSpacing.xs),
                )
            }
        }
    }
}

@Composable
private fun PersonCardItem(
    personTag: PersonTag,
    linkedExpenseCount: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val pinkAccent = Color(0xFFEC4899)
    val initial = personTag.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "#"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable { onEdit() },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.cardPadding, vertical = AppSpacing.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
        ) {
            // Initial Avatar
            Surface(
                modifier = Modifier.size(46.dp),
                shape = CircleShape,
                color = pinkAccent.copy(alpha = 0.15f),
                border = BorderStroke(1.5.dp, pinkAccent.copy(alpha = 0.35f)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = pinkAccent,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Text(
                        text = personTag.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        shape = CircleShape,
                        color = pinkAccent.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = "#${personTag.name}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = pinkAccent,
                            modifier = Modifier.padding(horizontal = AppSpacing.xs, vertical = 2.dp),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                        contentDescription = null,
                        modifier = Modifier.size(AppIconSizes.extraSmall),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                    Text(
                        text = if (linkedExpenseCount > 0) {
                            "$linkedExpenseCount ${strings.text("tab_all")}"
                        } else {
                            strings.text("no_expenses_recorded")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                val note = personTag.note
                if (!note.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        )
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = strings.text("edit_person"),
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

// ── PersonTagFormDialog ────────────────────────────────────────────────────────

@Composable
internal fun PersonTagFormDialog(
    title: String,
    confirmLabel: String,
    initialName: String = "",
    initialNote: String = "",
    onDismiss: () -> Unit,
    onSave: (name: String, note: String?) -> Unit,
) {
    val strings = LocalAppStrings.current
    var name by remember { mutableStateOf(initialName) }
    var note by remember { mutableStateOf(initialNote) }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.base),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (isError && it.isNotBlank()) isError = false
                    },
                    label = { Text(strings.text("person_name")) },
                    isError = isError,
                    supportingText = if (isError) {
                        { Text(strings.text("field_required"), color = MaterialTheme.colorScheme.error) }
                    } else null,
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.text("person_note")) },
                    singleLine = false,
                    maxLines = 3,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) isError = true
                    else onSave(name.trim(), note.trim().takeIf { it.isNotBlank() })
                },
                shape = MaterialTheme.shapes.large,
            ) { Text(confirmLabel, fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shape = MaterialTheme.shapes.large) {
                Text(strings.text("cancel"), fontWeight = FontWeight.Medium)
            }
        },
    )
}
