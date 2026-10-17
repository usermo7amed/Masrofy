package com.masrofy.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing
import kotlinx.coroutines.delay

/**
 * Helper state holder that implements the dual-timing policy (Signal / Design Guide Type E):
 * 1. Entry delay ([delayDurationMillis]): if the operation completes quickly, the dialog is never shown,
 *    preventing an annoying visual flicker at start.
 * 2. Minimum display time ([minDisplayDurationMillis]): once shown, it remains visible for at least
 *    this duration, preventing an abrupt blink-out at end.
 */
@Composable
fun rememberDelayedProgressVisibility(
    visible: Boolean,
    delayDurationMillis: Long = 200L,
    minDisplayDurationMillis: Long = 400L,
): Boolean {
    var displayVisible by remember { mutableStateOf(false) }
    var displayedAt by remember { mutableLongStateOf(0L) }

    LaunchedEffect(visible) {
        if (visible) {
            delay(delayDurationMillis)
            displayedAt = System.currentTimeMillis()
            displayVisible = true
        } else {
            if (displayVisible) {
                val elapsed = System.currentTimeMillis() - displayedAt
                val remaining = minDisplayDurationMillis - elapsed
                if (remaining > 0) {
                    delay(remaining)
                }
                displayVisible = false
            }
        }
    }

    return displayVisible
}

/**
 * Standard Indeterminate Progress Dialog with Dual-Timing Policy (Type E - Progress Dialog).
 *
 * NOTE: Keep this Composable in the composition tree (i.e. outside of `if (isLoading)`)
 * and pass [visible] = true/false so that internal timing effects manage smooth transitions.
 */
@Composable
fun MasrofyProgressDialog(
    visible: Boolean,
    modifier: Modifier = Modifier,
    message: String? = null,
    delayDurationMillis: Long = 200L,
    minDisplayDurationMillis: Long = 400L,
    cancellable: Boolean = false,
    cancelLabel: String? = null,
    onCancel: (() -> Unit)? = null,
) {
    val shouldShow = rememberDelayedProgressVisibility(
        visible = visible,
        delayDurationMillis = delayDurationMillis,
        minDisplayDurationMillis = minDisplayDurationMillis,
    )

    if (shouldShow) {
        Dialog(
            onDismissRequest = {
                if (cancellable && onCancel != null) onCancel()
            },
            properties = DialogProperties(
                dismissOnBackPress = cancellable,
                dismissOnClickOutside = cancellable,
            ),
        ) {
            Surface(
                modifier = modifier
                    .widthIn(min = 140.dp, max = 320.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier.padding(AppSpacing.dialogPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(AppIconSizes.extraLarge),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.5.dp,
                    )

                    if (!message.isNullOrBlank()) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    if (cancellable && onCancel != null && !cancelLabel.isNullOrBlank()) {
                        Spacer(Modifier.height(AppSpacing.micro))
                        OutlinedButton(
                            onClick = onCancel,
                            shape = MaterialTheme.shapes.large,
                        ) {
                            Text(text = cancelLabel)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Determinate Progress Dialog (for tasks where progress 0.0 .. 1.0 is known).
 */
@Composable
fun MasrofyDeterminateProgressDialog(
    visible: Boolean,
    progress: Float,
    message: String,
    modifier: Modifier = Modifier,
    percentageText: String? = null,
) {
    if (visible) {
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
            ),
        ) {
            Surface(
                modifier = modifier.fillMaxWidth(0.85f),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier.padding(AppSpacing.dialogPadding),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainer,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Text(
                            text = percentageText ?: "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}
