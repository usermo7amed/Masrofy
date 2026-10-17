package com.masrofy.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.layout.ResponsiveContent
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val titleKey: String,
    val bodyKey: String,
    val icon: ImageVector,
)

private val pages = listOf(
    OnboardingPage("onboarding_1_title", "onboarding_1_body", Icons.Outlined.AccountBalanceWallet),
    OnboardingPage("onboarding_2_title", "onboarding_2_body", Icons.Outlined.AutoAwesome),
    OnboardingPage("onboarding_3_title", "onboarding_3_body", Icons.Filled.Check),
)

@Composable
fun OnboardingScreen(
    viewModel: MasrofyViewModel,
) {
    var savedPage by rememberSaveable { mutableIntStateOf(0) }
    var finishing by rememberSaveable { mutableStateOf(false) }
    var finishError by rememberSaveable { mutableStateOf<String?>(null) }
    val pagerState = rememberPagerState(
        initialPage = savedPage.coerceIn(0, pages.lastIndex),
        pageCount = { pages.size },
    )
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    LaunchedEffect(pagerState.currentPage) {
        savedPage = pagerState.currentPage
    }

    BackHandler(enabled = pagerState.currentPage > 0 && !finishing) {
        scope.launch {
            pagerState.animateScrollToPage(pagerState.currentPage - 1)
        }
    }

    val setupFailed = strings.text("setup_failed")

    suspend fun finish() {
        if (finishing) return
        finishing = true
        finishError = null
        viewModel.completeOnboarding().onFailure {
            finishing = false
            finishError = it.message ?: setupFailed
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        ResponsiveContent(
            modifier = Modifier.fillMaxHeight(),
            maxContentWidth = 720.dp,
            horizontalPadding = AppSpacing.screenHorizontal,
            verticalPadding = AppSpacing.screenVertical,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    LocalAppStrings.current.text("app_name"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                if (pagerState.currentPage < pages.lastIndex && !finishing) {
                    AppSecondaryButton(
                        text = LocalAppStrings.current.text("skip"),
                        onClick = { scope.launch { finish() } },
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
            ) { page ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = AppSpacing.itemGap, vertical = AppSpacing.listItemPadding),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ),
                        shape = MaterialTheme.shapes.extraLarge,
                    ) {
                        Column(
                            modifier = Modifier.padding(AppSpacing.dialogPadding),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(56.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = pages[page].icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(AppIconSizes.large),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                            Text(
                                text = LocalAppStrings.current.text(pages[page].titleKey),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = LocalAppStrings.current.text(pages[page].bodyKey),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    pages.indices.forEach { index ->
                        Surface(
                            modifier = Modifier
                                .padding(horizontal = AppSpacing.xs)
                                .clip(MaterialTheme.shapes.small),
                            color = if (index == pagerState.currentPage) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                        ) {
                            Box(Modifier.padding(horizontal = if (index == pagerState.currentPage) AppSpacing.listItemPadding else AppSpacing.itemGap, vertical = AppSpacing.xs)) {}
                        }
                    }
                }

                finishError?.takeIf { it.isNotBlank() }?.let { error ->
                    Text(
                        text = error,
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                }

                if (pagerState.currentPage < pages.lastIndex) {
                    AppPrimaryButton(
                        text = LocalAppStrings.current.text("next"),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        enabled = !finishing,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                    )
                } else {
                    AppPrimaryButton(
                        text = if (finishing) LocalAppStrings.current.text("preparing") else LocalAppStrings.current.text("start_using"),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        enabled = !finishing,
                        onClick = { scope.launch { finish() } },
                    )
                }
            }
        }
    }
}
