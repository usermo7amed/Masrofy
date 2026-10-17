package com.masrofy.app.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.screens.AppDestructiveConfirmDialog
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.PersonTag
import kotlinx.coroutines.launch
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton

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

    var personDialog by remember { mutableStateOf(false) }
    var personToEdit by remember { mutableStateOf<PersonTag?>(null) }
    var personToDelete by remember { mutableStateOf<PersonTag?>(null) }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(strings.text("person_tags")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.text("back"))
                    }
                },
                actions = {},
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            androidx.compose.material3.ExtendedFloatingActionButton(
                onClick = { personDialog = true },
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text(strings.text("add_person"), fontWeight = FontWeight.SemiBold) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding),
        ) {
            if (state.personTags.isEmpty()) {
                Text(
                    text = strings.text("no_persons"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.m),
                )
            } else {
                state.personTags.forEachIndexed { index, tag ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        )
                    }
                    val linkedCount = remember(tag.id, state.expenses) {
                        state.expenses.count { it.personId == tag.id }
                    }
                    PersonTagListRow(
                        personTag = tag,
                        linkedExpenseCount = linkedCount,
                        onEdit = { personToEdit = tag },
                        onDelete = { personToDelete = tag },
                    )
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

@Composable
private fun PersonTagListRow(
    personTag: PersonTag,
    linkedExpenseCount: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = LocalAppStrings.current
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable { onEdit() },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            Surface(
                modifier = Modifier.size(AppIconSizes.iconContainer),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "#",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
        supportingContent = {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.micro)) {
                val note = personTag.note
                if (!note.isNullOrBlank()) {
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = if (linkedExpenseCount > 0) "${linkedExpenseCount} " + strings.text("tab_all") else strings.text("no_expenses_recorded"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                )
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit, modifier = Modifier.size(AppSpacing.minTouchTarget)) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = strings.text("edit_person"),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(AppSpacing.minTouchTarget)) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = strings.text("delete"),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                }
            }
        },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
        ) {
            Text(
                text = personTag.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
            ) {
                Text(
                    text = "#${personTag.name}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = AppSpacing.xs, vertical = AppSpacing.micro),
                )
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
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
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
