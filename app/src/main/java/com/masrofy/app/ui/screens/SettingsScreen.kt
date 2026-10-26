package com.masrofy.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.masrofy.app.BuildConfig
import com.masrofy.app.ui.i18n.AppLanguage
import com.masrofy.app.ui.i18n.AppStrings
import com.masrofy.app.ui.i18n.LocalAppLanguage
import com.masrofy.app.ui.i18n.LocalAppLanguageManager
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.layout.ResponsiveLazyColumn
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing
import com.masrofy.app.ui.theme.SettingsIconTints
import com.masrofy.app.ui.theme.paletteFor
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.ThemeKey
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────────────────────────────────────
// SettingsScreen — الشاشة الرئيسية للإعدادات
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: MasrofyState,
    viewModel: MasrofyViewModel,
    paddingValues: PaddingValues,
    onNavigate: (String) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val manager = LocalAppLanguageManager.current
    val scope = rememberCoroutineScope()

    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val layoutDirection = LocalLayoutDirection.current

    // احتساب ذكي للـ Bottom Inset:
    // يتعرف تلقائيًا على نوع تنقل الهاتف (3-button / gesture / none)
    // ويضمن أن المحتوى لا يختبئ خلف أزرار النظام السفلية.
    val navBarsBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Scaffold(
        topBar = {
            MasrofyCollapsingTopBar(
                title = strings.text("settings"),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.text("back"),
                            )
                        }
                    }
                },
            )
        },
        contentWindowInsets = WindowInsets.navigationBars,
    ) { innerPadding ->
        val smartBottomInset = maxOf(
            paddingValues.calculateBottomPadding(),
            innerPadding.calculateBottomPadding(),
            navBarsBottom,
        )

        val effectivePadding = PaddingValues(
            start = paddingValues.calculateStartPadding(layoutDirection),
            top = innerPadding.calculateTopPadding(),
            end = paddingValues.calculateEndPadding(layoutDirection),
            bottom = smartBottomInset,
        )

        ResponsiveLazyColumn(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            paddingValues = effectivePadding,
            maxContentWidth = 1100.dp,
            horizontalPadding = AppScreenHorizontalPadding,
            verticalPadding = AppScreenVerticalPadding,
        ) {
            // ────────────────────────────────────────────────────────────────
            // قسم: الحسابات — بطاقة البروفايل البارزة (Hero Profile Card)
            // ────────────────────────────────────────────────────────────────
            item {
                SettingsSectionLabel(strings.text("tab_profiles"))
            }
            item {
                val profileName = activeProfile?.name ?: strings.text("default")
                ProfileHeroCard(
                    profileName = profileName,
                    colorHex = activeProfile?.colorHex,
                    activeLabel = strings.text("active_profile"),
                    switchLabel = strings.text("switch_profile"),
                    onClick = { onNavigate("settings/accounts") },
                )
            }

            item { SettingsGroupSpacer() }

            // ────────────────────────────────────────────────────────────────
            // قسم: التخصيص والمظهر
            // ────────────────────────────────────────────────────────────────
            item {
                SettingsSectionLabel(strings.text("personalization"))
            }
            item {
                AppGroupedCard {
                    AppSettingsRow(
                        icon = Icons.Outlined.Language,
                        iconTint = SettingsIconTints.skyBlue,
                        title = strings.text("language"),
                        trailingText = languageLabel(language, strings),
                        onClick = { showLanguageDialog = true },
                        showArrow = false,
                    )
                    AppGroupedInternalDivider()
                    AppSettingsRow(
                        icon = Icons.Outlined.Palette,
                        iconTint = SettingsIconTints.violet,
                        title = strings.text("appearance"),
                        trailingText = themeLabel(state.settings.activeTheme, strings),
                        trailingBadge = {
                            ThemePreviewDot(theme = state.settings.activeTheme)
                        },
                        onClick = { showThemeDialog = true },
                        showArrow = false,
                    )
                }
            }

            item { SettingsGroupSpacer() }

            // ────────────────────────────────────────────────────────────────
            // قسم: المالية
            // ────────────────────────────────────────────────────────────────
            item {
                SettingsSectionLabel(strings.text("money_budget"))
            }
            item {
                AppGroupedCard {
                    val budget = state.settings.monthlyBudget
                    AppSettingsRow(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        iconTint = SettingsIconTints.emerald,
                        title = strings.text("monthly_budget"),
                        subtitle = strings.text("money_budget_subtitle"),
                        trailingText = if (budget > 0.0) strings.money(budget) else null,
                        onClick = { onNavigate("settings/budget") },
                    )
                }
            }

            item { SettingsGroupSpacer() }

            // ────────────────────────────────────────────────────────────────
            // قسم: التنظيم
            // ────────────────────────────────────────────────────────────────
            item {
                SettingsSectionLabel(strings.text("organization"))
            }
            item {
                AppGroupedCard {
                    AppSettingsRow(
                        icon = Icons.Outlined.Category,
                        iconTint = SettingsIconTints.amber,
                        title = strings.text("categories"),
                        trailingText = countLabel(
                            count = state.categories.size,
                            language = language,
                            singularAr = "تصنيف واحد",
                            dualAr = "تصنيفان",
                            pluralSmallAr = { n -> "$n تصنيفات" },
                            pluralLargeAr = { n -> "$n تصنيفًا" },
                        ),
                        onClick = { onNavigate("settings/categories") },
                    )
                    AppGroupedInternalDivider()
                    AppSettingsRow(
                        icon = Icons.Outlined.Tag,
                        iconTint = SettingsIconTints.rose,
                        title = strings.text("person_tags"),
                        trailingText = countLabel(
                            count = state.personTags.size,
                            language = language,
                            singularAr = "شخص واحد",
                            dualAr = "شخصان",
                            pluralSmallAr = { n -> "$n أشخاص" },
                            pluralLargeAr = { n -> "$n شخصًا" },
                        ),
                        onClick = { onNavigate("settings/persons") },
                    )
                }
            }

            item { SettingsGroupSpacer() }

            // ────────────────────────────────────────────────────────────────
            // قسم: البيانات والنسخ الاحتياطي
            // ────────────────────────────────────────────────────────────────
            item {
                SettingsSectionLabel(strings.text("backup_export"))
            }
            item {
                AppGroupedCard {
                    AppSettingsRow(
                        icon = Icons.Outlined.Backup,
                        iconTint = SettingsIconTints.indigo,
                        title = strings.text("data_backup"),
                        subtitle = strings.text("backup_card_create_desc"),
                        onClick = { onNavigate("settings/backup") },
                    )
                }
            }

            item { SettingsGroupSpacer() }

            // ────────────────────────────────────────────────────────────────
            // تذييل: معلومات التطبيق والخصوصية
            // ────────────────────────────────────────────────────────────────
            item {
                AppFooter(
                    privacyText = strings.text("app_local_private"),
                    versionText = strings.text("app_version", BuildConfig.VERSION_NAME),
                )
            }

            // مسافة أمان سفلية إضافية
            item {
                Spacer(modifier = Modifier.height(AppSpacing.s))
            }
        }

        // ── حوار اللغة ──────────────────────────────────────────────────────
        if (showLanguageDialog) {
            AppRadioListDialog(
                title = strings.text("language"),
                items = listOf(AppLanguage.ARABIC, AppLanguage.ENGLISH),
                selectedIndex = if (language == AppLanguage.ARABIC) 0 else 1,
                labelProvider = { languageLabel(it, strings) },
                onSelected = { manager.setLanguage(it) },
                onDismiss = { showLanguageDialog = false },
                icon = Icons.Outlined.Language,
            )
        }

        // ── حوار الثيم ──────────────────────────────────────────────────────
        if (showThemeDialog) {
            AppRadioListDialog(
                title = strings.text("appearance"),
                items = ThemeKey.entries,
                selectedIndex = ThemeKey.entries.indexOf(state.settings.activeTheme),
                labelProvider = { themeLabel(it, strings) },
                onSelected = { theme ->
                    scope.launch { viewModel.setTheme(theme) }
                },
                onDismiss = { showThemeDialog = false },
                icon = Icons.Outlined.Palette,
                trailingIconProvider = { theme ->
                    ThemePreviewDot(
                        theme = theme,
                        size = AppIconSizes.colorDotLarge,
                    )
                },
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Composables مساعدة خاصة بشاشة الإعدادات
// ─────────────────────────────────────────────────────────────────────────────

/**
 * بطاقة البروفايل البارزة (Hero Card) — تعرض صورة الحساب واسمه وحالته النشطة
 * مع مؤشر سريع لإدارة الحسابات والتبديل بينها.
 */
@Composable
private fun ProfileHeroCard(
    profileName: String,
    colorHex: String?,
    activeLabel: String,
    switchLabel: String,
    onClick: () -> Unit,
) {
    val initial = profileName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val customColor = remember(colorHex) {
        colorHex?.takeIf { it.isNotBlank() }?.runCatching {
            Color(android.graphics.Color.parseColor(this))
        }?.getOrNull()
    }

    val avatarBg = customColor ?: MaterialTheme.colorScheme.primaryContainer
    val avatarTextColor = if (customColor != null) Color.White else MaterialTheme.colorScheme.onPrimaryContainer

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
        ) {
            Surface(
                modifier = Modifier.size(AppIconSizes.avatarCompact),
                shape = CircleShape,
                color = avatarBg,
                border = BorderStroke(
                    2.dp,
                    (customColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.30f),
                ),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = avatarTextColor,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Text(
                    text = profileName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
                ) {
                    Box(
                        modifier = Modifier
                            .size(AppIconSizes.activeIndicator)
                            .background(SettingsIconTints.activeIndicator, CircleShape),
                    )
                    Text(
                        text = activeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = AppSpacing.s, vertical = AppSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.micro),
                ) {
                    Text(
                        text = switchLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(AppIconSizes.extraSmall),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

/**
 * مؤشر دائري لمعاينة الثيم:
 * — فاتح: دائرة بلون الثيم الأساسي مع إطار خفيف.
 * — داكن/OLED: دائرة داكنة ذات نواة ملوّنة بلون الـ primary.
 */
@Composable
private fun ThemePreviewDot(
    theme: ThemeKey,
    modifier: Modifier = Modifier,
    size: Dp = AppIconSizes.colorDot,
) {
    val palette = paletteFor(theme)
    val isDark = theme == ThemeKey.OLED_BLACK || theme == ThemeKey.DARK
    val bgColor = if (isDark) palette.surface else palette.primary
    val borderColor = if (isDark) MaterialTheme.colorScheme.outline else palette.primary.copy(alpha = 0.35f)

    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.5.dp, borderColor),
    ) {
        if (isDark) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(size * 0.45f)
                        .background(palette.primary, CircleShape),
                )
            }
        }
    }
}

/**
 * تذييل الشاشة — بطاقة أمان مريحة للعين توضح خصوصية البيانات ورقم الإصدار.
 */
@Composable
private fun AppFooter(privacyText: String, versionText: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.base),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.s),
    ) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = AppSpacing.base, vertical = AppSpacing.s),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(AppIconSizes.extraSmall),
                )
                Text(
                    text = privacyText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = versionText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
    }
}

/**
 * عنوان قسم بلون الـ primary — بدون كارت.
 */
@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(
            start = AppSpacing.xs,
            top = AppSpacing.s,
            bottom = AppSpacing.xs,
        ),
    )
}

/**
 * مسافة عمودية فاصلة بين مجموعات أقسام الإعدادات.
 */
@Composable
private fun SettingsGroupSpacer() {
    Spacer(modifier = Modifier.height(AppSpacing.base))
}

// ─────────────────────────────────────────────────────────────────────────────
// دوال مساعدة خالصة (Pure helpers)
// ─────────────────────────────────────────────────────────────────────────────

/** تسمية اللغة المعروضة في صف الإعداد وقائمة الاختيار. */
private fun languageLabel(language: AppLanguage, strings: AppStrings): String =
    if (language == AppLanguage.ARABIC) strings.text("arabic") else strings.text("english")

/** تسمية الثيم المعروضة في صف الإعداد وقائمة الاختيار. */
private fun themeLabel(theme: ThemeKey, strings: AppStrings): String = when (theme) {
    ThemeKey.BLUE       -> strings.text("theme_blue")
    ThemeKey.OCEAN      -> strings.text("theme_ocean")
    ThemeKey.MINT       -> strings.text("theme_mint")
    ThemeKey.SUNSET     -> strings.text("theme_sunset")
    ThemeKey.DARK       -> strings.text("theme_dark")
    ThemeKey.OLED_BLACK -> strings.text("theme_oled_black")
}

/**
 * تنسيق نص العدد بصيغة عربية ذكية أو رقم بسيط باللغة الإنجليزية.
 * تُستخدم لعرض عدد التصنيفات والأشخاص.
 *
 * @return نص مُنسَّق أو null إذا كان العدد صفرًا.
 */
private fun countLabel(
    count: Int,
    language: AppLanguage,
    singularAr: String,
    dualAr: String,
    pluralSmallAr: (Int) -> String,
    pluralLargeAr: (Int) -> String,
): String? {
    if (count <= 0) return null
    return if (language == AppLanguage.ARABIC) {
        when (count) {
            1      -> singularAr
            2      -> dualAr
            in 3..10 -> pluralSmallAr(count)
            else   -> pluralLargeAr(count)
        }
    } else {
        "$count"
    }
}
