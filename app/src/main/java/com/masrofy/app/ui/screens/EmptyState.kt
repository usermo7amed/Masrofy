package com.masrofy.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FilterAltOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing

// -------------------------------------------------------------------------
// The Four Standard Screen States (Principle 3 & Principle 9)
// -------------------------------------------------------------------------

/**
 * Standardized structure across all 4 states:
 * Large Icon -> titleLarge Heading -> bodyMedium Description -> Optional Action Button
 */
@Composable
internal fun AppScreenStateLayout(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    iconTint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    actionButton: (@Composable () -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.extraLarge,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.dialogPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = MaterialTheme.shapes.large,
                color = iconContainerColor,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(AppIconSizes.large),
                    )
                }
            }
            Spacer(Modifier.height(AppSpacing.badgePadding))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            if (!message.isNullOrBlank()) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            if (actionButton != null) {
                Spacer(Modifier.height(AppSpacing.badgePadding))
                actionButton()
            }
        }
    }
}

/**
 * 1. Empty State (الحالة الفاضية)
 */
@Composable
internal fun AppEmptyState(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    AppScreenStateLayout(
        icon = icon,
        title = title,
        message = message,
        modifier = modifier,
        actionButton = if (actionLabel != null && onAction != null) {
            {
                AppPrimaryButton(text = actionLabel, onClick = onAction)
            }
        } else null,
    )
}

/**
 * 2. Loading State (حالة التحميل) - Fullscreen & Compact variants
 */
@Composable
internal fun AppLoadingState(
    modifier: Modifier = Modifier,
    message: String? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.dialogPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(AppIconSizes.large),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 3.dp,
            )
            if (!message.isNullOrBlank()) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
internal fun AppCompactLoading(
    modifier: Modifier = Modifier,
) {
    CircularProgressIndicator(
        modifier = modifier.size(AppIconSizes.medium),
        color = MaterialTheme.colorScheme.primary,
        strokeWidth = 2.5.dp,
    )
}

/**
 * 3. Error State (حالة الخطأ) - Mandatory retry button for recoverable failures
 */
@Composable
internal fun AppErrorState(
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    retryLabel: String = "إعادة المحاولة",
) {
    AppScreenStateLayout(
        icon = Icons.Outlined.ErrorOutline,
        title = title,
        message = message,
        modifier = modifier,
        iconTint = MaterialTheme.colorScheme.error,
        iconContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
        actionButton = {
            AppPrimaryButton(
                text = retryLabel,
                onClick = onRetry,
                icon = Icons.Outlined.Refresh,
            )
        },
    )
}

/**
 * 4. Success State (حالة النجاح) - Confirmation icon and next step
 */
@Composable
internal fun AppSuccessState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    AppScreenStateLayout(
        icon = Icons.Outlined.CheckCircleOutline,
        title = title,
        message = message,
        modifier = modifier,
        iconTint = MaterialTheme.colorScheme.tertiary,
        iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
        actionButton = if (actionLabel != null && onAction != null) {
            {
                AppPrimaryButton(text = actionLabel, onClick = onAction)
            }
        } else null,
    )
}

// -------------------------------------------------------------------------
// Existing Empty State Adapter for backward compatibility
// -------------------------------------------------------------------------

internal enum class EmptyStateType {
    NO_EXPENSES,
    NO_SEARCH_RESULTS,
    NO_FILTER_RESULTS,
    NO_ANALYTICS_DATA,
    NO_WEEKLY_EXPENSES,
}

@Composable
internal fun MasrofyEmptyState(
    type: EmptyStateType,
    modifier: Modifier = Modifier,
    onAction: (() -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    val content = when (type) {
        EmptyStateType.NO_EXPENSES -> EmptyStateContent(
            icon = Icons.AutoMirrored.Outlined.EventNote,
            title = strings.text("empty_expenses_title"),
            message = strings.text("first_expense_message"),
            actionLabel = strings.text("add_expense"),
        )
        EmptyStateType.NO_SEARCH_RESULTS -> EmptyStateContent(
            icon = Icons.Outlined.SearchOff,
            title = strings.text("empty_results_title"),
            message = strings.text("search_diff"),
        )
        EmptyStateType.NO_FILTER_RESULTS -> EmptyStateContent(
            icon = Icons.Outlined.FilterAltOff,
            title = strings.text("empty_period_title"),
            message = strings.text("filter_diff"),
        )
        EmptyStateType.NO_ANALYTICS_DATA -> EmptyStateContent(
            icon = Icons.AutoMirrored.Outlined.ShowChart,
            title = strings.text("empty_data_title"),
            message = strings.text("analytics_diff"),
        )
        EmptyStateType.NO_WEEKLY_EXPENSES -> EmptyStateContent(
            icon = Icons.AutoMirrored.Outlined.EventNote,
            title = strings.text("empty_week_title"),
            message = strings.text("week_diff"),
        )
    }

    AppEmptyState(
        icon = content.icon,
        title = content.title,
        message = content.message,
        actionLabel = if (onAction != null) content.actionLabel else null,
        onAction = onAction,
        modifier = modifier,
    )
}

private data class EmptyStateContent(
    val icon: ImageVector,
    val title: String,
    val message: String,
    val actionLabel: String? = null,
)

