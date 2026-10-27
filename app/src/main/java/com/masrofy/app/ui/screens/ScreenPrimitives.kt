package com.masrofy.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.theme.AppAlpha
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing

// Semantic spacing mappings (Principle 1)
internal val AppScreenHorizontalPadding = AppSpacing.screenHorizontal
internal val AppScreenVerticalPadding = AppSpacing.screenVertical
internal val AppCardPadding = AppSpacing.cardPadding
internal val AppControlMinHeight = AppSpacing.minTouchTarget
internal val AppSectionSpacing = AppSpacing.sectionGap

internal operator fun PaddingValues.plus(other: PaddingValues): PaddingValues {
    val ltr = LayoutDirection.Ltr
    return PaddingValues(
        start = this.calculateStartPadding(ltr) + other.calculateStartPadding(ltr),
        top = this.calculateTopPadding() + other.calculateTopPadding(),
        end = this.calculateEndPadding(ltr) + other.calculateEndPadding(ltr),
        bottom = this.calculateBottomPadding() + other.calculateBottomPadding(),
    )
}

@Composable
internal fun AppScreenHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(AppSpacing.minTouchTarget),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.primaryContainer,
            tonalElevation = AppSpacing.micro,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null, // Decorative icon beside clear title (Principle 15)
                    modifier = Modifier.size(AppIconSizes.medium),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.micro),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun AppSectionCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppCardPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
            content = { content() },
        )
    }
}

/**
 * Elevated variant — uses [surfaceContainerHigh] to visually lift a card
 * without needing a heavy drop shadow (Principle 13).
 */
@Composable
internal fun AppElevatedSectionCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppCardPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
            content = { content() },
        )
    }
}

// -------------------------------------------------------------------------
// Standard Button Suite with Enforced Constraints (Principle 6 & 14)
// -------------------------------------------------------------------------

@Composable
internal fun AppPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        // Fitts's Law: 56.dp is the minimum comfortable thumb target for CTA buttons
        modifier = modifier.heightIn(min = 56.dp),
        shape = MaterialTheme.shapes.large,
        content = content,
    )
}

@Composable
internal fun AppPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    AppPrimaryButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(AppIconSizes.small),
            )
            Spacer(Modifier.width(AppSpacing.itemGap))
        }
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
internal fun AppSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = AppControlMinHeight),
        shape = MaterialTheme.shapes.large,
        content = content,
    )
}

@Composable
internal fun AppSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    AppSecondaryButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(AppIconSizes.small),
            )
            Spacer(Modifier.width(AppSpacing.itemGap))
        }
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Medium,
        )
    }
}

/**
 * Destructive button — carries the [error] color early to indicate danger before clicking (Principle 14).
 */
@Composable
internal fun AppDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = Icons.Outlined.DeleteOutline,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
        ),
        modifier = modifier.heightIn(min = AppControlMinHeight),
        shape = MaterialTheme.shapes.large,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(AppIconSizes.small),
            )
            Spacer(Modifier.width(AppSpacing.itemGap))
        }
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
internal fun AppFilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    androidx.compose.material3.FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = AppControlMinHeight),
        shape = MaterialTheme.shapes.large,
        content = content,
    )
}

@Composable
internal fun AppFilledTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    AppFilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(AppIconSizes.small),
            )
            Spacer(Modifier.width(AppSpacing.itemGap))
        }
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
internal fun AppTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = AppControlMinHeight),
        shape = MaterialTheme.shapes.large,
    ) {
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Medium,
        )
    }
}

/**
 * Standard Dialog for Choosing CSV Import Strategy (Merge vs Replace)
 */
@Composable
internal fun ImportStrategyDialog(
    onMerge: () -> Unit,
    onReplace: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(AppIconSizes.large),
            )
        },
        title = {
            Text(
                text = strings.text("import_strategy_title"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap)) {
                Text(
                    text = strings.text("import_strategy_message"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button, onClick = onMerge),
                ) {
                    Column(Modifier.padding(AppSpacing.listItemPadding), verticalArrangement = Arrangement.spacedBy(AppSpacing.micro)) {
                        Text(
                            text = strings.text("import_strategy_merge"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = strings.text("import_strategy_merge_desc"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button, onClick = onReplace),
                ) {
                    Column(Modifier.padding(AppSpacing.listItemPadding), verticalArrangement = Arrangement.spacedBy(AppSpacing.micro)) {
                        Text(
                            text = strings.text("import_strategy_replace"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Text(
                            text = strings.text("import_strategy_replace_desc"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = MaterialTheme.shapes.large,
            ) {
                Text(strings.text("cancel"), fontWeight = FontWeight.Medium)
            }
        },
    )
}

// -------------------------------------------------------------------------
// Grouped List Card Pattern (Principle 13)
// -------------------------------------------------------------------------

/**
 * Grouped card container — combines related items into a single card with subtle dividers.
 */
@Composable
internal fun AppGroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = { content() },
        )
    }
}

@Composable
internal fun AppGroupedListItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    isInactive: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val alpha = if (isInactive) AppAlpha.Disabled else 1f
    val clickModifier = if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(clickModifier)
            .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.listItemPadding)
            .heightIn(min = AppControlMinHeight)
            .alpha(alpha),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(AppIconSizes.medium),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.micro),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (trailingContent != null) {
            trailingContent()
        }
    }
}

@Composable
internal fun AppGroupedDivider(
    modifier: Modifier = Modifier,
) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = AppSpacing.screenHorizontal),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

// -------------------------------------------------------------------------
// Destructive Action Governance Dialog (Principle 8 & 7)
// -------------------------------------------------------------------------

/**
 * Full governance dialog for destructive actions:
 * 1. Safe default choice (Cancel).
 * 2. Displays blast radius / impact count.
 * 3. Restricts error color strictly to destructive confirmation.
 * 4. Disables confirm button if invalid.
 * 5. Supports strict non-cancellable mode for high-stakes actions.
 */
@Composable
internal fun AppDestructiveConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    impactMessage: String? = null,
    isConfirmEnabled: Boolean = true,
    cancellable: Boolean = true,
) {
    AlertDialog(
        onDismissRequest = if (cancellable) onDismiss else { {} },
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = cancellable,
            dismissOnClickOutside = cancellable,
        ),
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        icon = {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(AppIconSizes.large),
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!impactMessage.isNullOrBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                    ) {
                        Text(
                            text = impactMessage,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(AppSpacing.itemGap),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = isConfirmEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                shape = MaterialTheme.shapes.large,
            ) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = MaterialTheme.shapes.large,
            ) {
                Text(cancelLabel, fontWeight = FontWeight.Medium)
            }
        },
    )
}

/**
 * Standard two-way confirmation dialog (Type B):
 * Explicit confirm / cancel, with optional destructive visual style.
 */
@Composable
internal fun AppSimpleAlertDialog(
    title: String,
    message: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isConfirmDestructive: Boolean = false,
    icon: ImageVector? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        icon = if (icon != null) {
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isConfirmDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(AppIconSizes.large),
                )
            }
        } else null,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        confirmButton = {
            if (isConfirmDestructive) {
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Text(confirmLabel, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onConfirm,
                    shape = MaterialTheme.shapes.large,
                ) {
                    Text(confirmLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = MaterialTheme.shapes.large,
            ) {
                Text(cancelLabel, fontWeight = FontWeight.Medium)
            }
        },
    )
}

/**
 * Standard simple notification / alert dialog (Type A - Simple Message Dialog):
 * Single acknowledge button (no decision needed from the user).
 * Used for simple notifications, non-fatal informative notices, or completed operations.
 */
@Composable
internal fun AppMessageDialog(
    title: String,
    message: String,
    dismissLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        icon = if (icon != null) {
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(AppIconSizes.large),
                )
            }
        } else null,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = MaterialTheme.shapes.large,
            ) {
                Text(dismissLabel, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

/**
 * Single-choice Radio List Dialog (Type H - RadioListDialog):
 * - Constrained maximum height (screenHeight - 200dp) so it's scrollable and doesn't overwhelm the screen.
 * - Automatically centers on the currently selected item.
 * - Tapping any row selects the value and dismisses the dialog immediately (no redundant confirmation button).
 */
@Composable
internal fun <T> AppRadioListDialog(
    title: String,
    items: List<T>,
    selectedIndex: Int,
    labelProvider: @Composable (T) -> String,
    onSelected: (T) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailingIconProvider: (@Composable (T) -> Unit)? = null,
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val windowInfo = androidx.compose.ui.platform.LocalWindowInfo.current
    val maxHeight = with(density) { (windowInfo.containerSize.height.toDp() - 200.dp).coerceAtLeast(240.dp) }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState(
        initialFirstVisibleItemIndex = if (selectedIndex in items.indices) selectedIndex else 0,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        icon = if (icon != null) {
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(AppIconSizes.large),
                )
            }
        } else null,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxHeight),
            ) {
                androidx.compose.foundation.lazy.LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    itemsIndexed(items) { index, item ->
                        val isSelected = index == selectedIndex
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = AppSpacing.minTouchTarget)
                                .clickable(role = Role.RadioButton) {
                                    onSelected(item)
                                    onDismiss()
                                },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppSpacing.listItemPadding, vertical = AppSpacing.itemGap),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
                            ) {
                                androidx.compose.material3.RadioButton(
                                    selected = isSelected,
                                    onClick = null,
                                )
                                Text(
                                    text = labelProvider(item),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                if (trailingIconProvider != null) {
                                    trailingIconProvider(item)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            val strings = LocalAppStrings.current
            TextButton(
                onClick = onDismiss,
                shape = MaterialTheme.shapes.large,
            ) {
                Text(
                    text = strings.text("cancel"),
                    fontWeight = FontWeight.Medium,
                )
            }
        },
    )
}

/**
 * Text Input Dialog (Type K - Text Input Dialog):
 * - Pre-filled current value.
 * - Validation on submit or disabled confirm when empty.
 */
@Composable
internal fun AppTextInputDialog(
    title: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    initialValue: String = "",
    label: String? = null,
    placeholder: String? = null,
    prefix: (@Composable () -> Unit)? = null,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default,
    validate: (String) -> String? = { if (it.isBlank()) "مطلوب" else null },
) {
    var text by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(initialValue) }
    var errorMsg by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }

    val currentLabel = label
    val currentPlaceholder = placeholder
    val currentError = errorMsg

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                androidx.compose.material3.OutlinedTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        if (errorMsg != null) errorMsg = null
                    },
                    label = if (currentLabel != null) { { Text(currentLabel) } } else null,
                    placeholder = if (currentPlaceholder != null) { { Text(currentPlaceholder) } } else null,
                    prefix = prefix,
                    isError = currentError != null,
                    supportingText = if (currentError != null) {
                        { Text(currentError, color = MaterialTheme.colorScheme.error) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = keyboardOptions,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val validationError = validate(text)
                    if (validationError != null) {
                        errorMsg = validationError
                    } else {
                        onConfirm(text.trim())
                    }
                },
                shape = MaterialTheme.shapes.large,
            ) {
                Text(confirmLabel, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = MaterialTheme.shapes.large,
            ) {
                Text(cancelLabel, fontWeight = FontWeight.Medium)
            }
        },
    )
}

/**
 * App Lifecycle Notice Dialog (Type P - App Lifecycle Notice with Do Not Show Again):
 * Used for product announcements, rebrands, and version updates with a persistent "Do not show again" preference.
 */
@Composable
internal fun AppLifecycleNoticeDialog(
    title: String,
    message: String,
    confirmLabel: String,
    doNotShowAgainLabel: String,
    onConfirm: (doNotShowAgain: Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    cancelLabel: String? = null,
    icon: ImageVector? = null,
) {
    val strings = LocalAppStrings.current
    var doNotShowAgain by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        icon = if (icon != null) {
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(AppIconSizes.large),
                )
            }
        } else null,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = AppSpacing.minTouchTarget)
                        .clickable(role = Role.Checkbox) { doNotShowAgain = !doNotShowAgain },
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = doNotShowAgain,
                        onCheckedChange = null,
                    )
                    Text(
                        text = doNotShowAgainLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(doNotShowAgain) },
                shape = MaterialTheme.shapes.large,
            ) {
                Text(confirmLabel, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = MaterialTheme.shapes.large,
            ) {
                Text(cancelLabel ?: strings.text("cancel"), fontWeight = FontWeight.Medium)
            }
        },
    )
}

@Composable
internal fun AppSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(AppIconSizes.extraSmall),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.micro),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Returns an expressive, context-appropriate icon for any category name (Arabic or English).
 */
fun categoryIcon(category: String): ImageVector {
    val normalized = category.trim().lowercase()
    return when {
        normalized.contains("طعام") || normalized.contains("أكل") || normalized.contains("مطاعم") ||
            normalized.contains("food") || normalized.contains("restaurant") || normalized.contains("dining") ||
            normalized.contains("وجب") -> Icons.Outlined.Restaurant
        normalized.contains("بقالة") || normalized.contains("سوبر") || normalized.contains("grocery") ||
            normalized.contains("groceries") || normalized.contains("تموين") -> Icons.Outlined.ShoppingCart
        normalized.contains("مواصلات") || normalized.contains("بنزين") || normalized.contains("سيارة") ||
            normalized.contains("transport") || normalized.contains("car") || normalized.contains("fuel") ||
            normalized.contains("taxi") || normalized.contains("توصيل") -> Icons.Outlined.DirectionsCar
        normalized.contains("فواتير") || normalized.contains("كهرباء") || normalized.contains("غاز") ||
            normalized.contains("مياه") || normalized.contains("انترنت") || normalized.contains("نت") ||
            normalized.contains("bills") || normalized.contains("utilities") || normalized.contains("electricity") ||
            normalized.contains("إيجار") || normalized.contains("rent") -> Icons.AutoMirrored.Outlined.ReceiptLong
        normalized.contains("تسوق") || normalized.contains("شراء") || normalized.contains("ملابس") ||
            normalized.contains("مشتريات") || normalized.contains("shopping") || normalized.contains("store") ||
            normalized.contains("amazon") || normalized.contains("noon") -> Icons.Outlined.ShoppingBag
        normalized.contains("صحة") || normalized.contains("صيدلية") || normalized.contains("دواء") ||
            normalized.contains("طبيب") || normalized.contains("مستشفى") || normalized.contains("علاج") ||
            normalized.contains("health") || normalized.contains("medical") || normalized.contains("pharmacy") -> Icons.Outlined.LocalHospital
        normalized.contains("ترفيه") || normalized.contains("سينما") || normalized.contains("ألعاب") ||
            normalized.contains("خروج") || normalized.contains("فسحة") || normalized.contains("entertainment") ||
            normalized.contains("games") || normalized.contains("cinema") -> Icons.Outlined.SportsEsports
        normalized.contains("تعليم") || normalized.contains("كتب") || normalized.contains("دراسة") ||
            normalized.contains("جامعة") || normalized.contains("مدرسة") || normalized.contains("كورس") ||
            normalized.contains("education") || normalized.contains("school") || normalized.contains("books") -> Icons.Outlined.School
        normalized.contains("سفر") || normalized.contains("طيران") || normalized.contains("فندق") ||
            normalized.contains("رحل") || normalized.contains("travel") || normalized.contains("flight") ||
            normalized.contains("hotel") -> Icons.Outlined.Flight
        normalized.contains("رياضة") || normalized.contains("جيم") || normalized.contains("gym") ||
            normalized.contains("fitness") || normalized.contains("تمرين") -> Icons.Outlined.FitnessCenter
        normalized.contains("هدايا") || normalized.contains("هدية") || normalized.contains("gift") ||
            normalized.contains("gifts") -> Icons.Outlined.CardGiftcard
        else -> Icons.Outlined.Category
    }
}

@Composable
fun CategoryBadge(
    category: String,
    modifier: Modifier = Modifier,
    size: Dp = AppSpacing.minTouchTarget,
    iconSize: Dp = AppIconSizes.medium,
) {
    Surface(
        modifier = modifier.size(size),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = AppSpacing.micro,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = categoryIcon(category),
                contentDescription = category,
                modifier = Modifier.size(iconSize),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
internal fun appStandardFilterChipColors(
    containerColor: Color = MaterialTheme.colorScheme.surface,
) = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
    selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
    containerColor = containerColor,
    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
)

@Composable
internal fun appStandardFilterChipBorder(selected: Boolean) = FilterChipDefaults.filterChipBorder(
    enabled = true,
    selected = selected,
    selectedBorderColor = MaterialTheme.colorScheme.primary,
    selectedBorderWidth = 1.5.dp,
    borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    borderWidth = 1.dp,
)
/**
 * AppSuccessFeedback — a unified micro-animation composable for confirming a successful action.
 * Uses AnimatedVisibility to show a CheckCircle + success message.
 * Implements: Peak-End Rule (positive end experience) + Doherty Threshold (< 400ms feedback).
 *
 * Usage: Place inside a BottomBar or inline after the primary CTA.
 */
@Composable
internal fun AppSuccessFeedback(
    visible: Boolean,
    message: String,
    modifier: Modifier = Modifier,
) {
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        enter = androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(200)) +
            androidx.compose.animation.scaleIn(initialScale = 0.85f, animationSpec = androidx.compose.animation.core.tween(200)),
        exit = androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(150)),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(AppIconSizes.small),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/**
 * AppSnackbarDeleteState — helper data class to carry the deleted item info for the Undo Snackbar pattern.
 * Implements: Doherty Threshold (instant undo < 400ms) + Gulf of Evaluation (clear outcome).
 *
 * Usage:
 * ```
 * var pendingUndo by remember { mutableStateOf<AppSnackbarDeleteState<Expense>?>(null) }
 * // on delete:
 * pendingUndo = AppSnackbarDeleteState(item = expense, label = expense.category)
 * // on undo in Snackbar:
 * pendingUndo?.item?.let { viewModel.undoDelete(it) }
 * pendingUndo = null
 * ```
 */
data class AppSnackbarDeleteState<T>(
    val item: T,
    val label: String,
)

// -------------------------------------------------------------------------
// M3 Settings Primitives (Flat / Gmail-style)
// -------------------------------------------------------------------------

/**
 * Divider داخلي في AppGroupedCard — indent يبدأ بعد حاوية الأيقونة.
 * مطابق لنمط Gmail Settings حيث الفاصل لا يمتد لحافة الشاشة.
 */
@Composable
internal fun AppGroupedInternalDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = (AppSpacing.screenHorizontal + AppIconSizes.iconContainer + AppSpacing.listItemPadding)),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f),
        thickness = 0.5.dp,
    )
}

/**
 * صف إعدادات موحد بحاوية أيقونة ملوّنة — نمط M3 Flat كـ Gmail.
 * الأيقونة داخل Surface بلون فاتح من [iconTint] لتوفير تسلسل هرمي بصري.
 */
@Composable
internal fun AppSettingsRow(
    icon: ImageVector? = null,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    trailingText: String? = null,
    trailingBadge: (@Composable () -> Unit)? = null,
    leadingBadge: (@Composable () -> Unit)? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    showArrow: Boolean = true,
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        headlineContent = {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = if (subtitle != null) {
            {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else null,
        leadingContent = if (leadingBadge != null) {
            leadingBadge
        } else if (icon != null) {
            {
                Surface(
                    modifier = Modifier.size(AppIconSizes.iconContainer),
                    shape = MaterialTheme.shapes.medium,
                    color = iconTint.copy(alpha = 0.12f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(AppIconSizes.small),
                        )
                    }
                }
            }
        } else null,
        trailingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
            ) {
                if (trailingText != null) {
                    Text(
                        text = trailingText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (trailingBadge != null) {
                    trailingBadge()
                }
                if (showArrow) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                }
            }
        },
    )
}
/**
 * Common Collapsing Top App Bar for main screens.
 * Uses Material 3 LargeTopAppBar with exitUntilCollapsedScrollBehavior.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun MasrofyCollapsingTopBar(
    title: String,
    scrollBehavior: androidx.compose.material3.TopAppBarScrollBehavior,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
) {
    androidx.compose.material3.LargeTopAppBar(
        title = {
            androidx.compose.material3.Text(
                text = title,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        },
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
        colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
            scrolledContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
        )
    )
}

/**
 * Standard Top App Bar with enterAlwaysScrollBehavior:
 * يختفي بالكامل مع النزول ويعود فوراً مع أول سحبة لأعلى.
 * مناسب للشاشة الرئيسية والسجل والشاشات التي تحتوي على نماذج.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun MasrofyTopBar(
    title: String,
    scrollBehavior: androidx.compose.material3.TopAppBarScrollBehavior? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
) {
    androidx.compose.material3.TopAppBar(
        title = {
            androidx.compose.material3.Text(
                text = title,
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        },
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
        colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
            scrolledContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
        )
    )
}
