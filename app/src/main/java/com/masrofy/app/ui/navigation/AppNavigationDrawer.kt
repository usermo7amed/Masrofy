package com.masrofy.app.ui.navigation

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.profile.ProfileVisuals
import com.masrofy.core.profile.Profile

/**
 * درج التنقل الجانبي — يعرض البروفايلات النشطة وقائمة الإعدادات.
 * يُستخدم داخل [ModalDrawerSheet] في كل من الوضعين الضيق والموسَّع.
 */
@Composable
internal fun AppNavigationDrawer(
    profiles: List<Profile>,
    activeProfile: Profile?,
    currentRoute: String? = null,
    onSwitchProfile: (String) -> Unit,
    onNavigateTo: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onCloseDrawer: () -> Unit,
) {
    val strings = LocalAppStrings.current

    Column(
        modifier = Modifier
            .width(300.dp)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
    ) {
        // ── Header: Active Profile ────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val activeColor = ProfileVisuals.parseColor(activeProfile?.colorHex)
            val activeIcon = ProfileVisuals.parseIcon(activeProfile?.colorHex)
            Surface(
                modifier = Modifier
                    .size(52.dp)
                    .border(2.5.dp, activeColor, CircleShape),
                shape = CircleShape,
                color = activeColor.copy(alpha = 0.15f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = activeIcon,
                        contentDescription = null,
                        tint = activeColor,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = activeProfile?.name ?: strings.text("active_profile"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── Profile Switcher ─────────────────────────────────────────────────
        if (profiles.size > 1) {
            Text(
                text = strings.text("switch_profile"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp),
            )
            profiles.forEach { profile ->
                val isActive = profile.id == activeProfile?.id
                val itemColor = ProfileVisuals.parseColor(profile.colorHex)
                val itemIcon = ProfileVisuals.parseIcon(profile.colorHex)
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = profile.name,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                    selected = isActive,
                    onClick = { if (!isActive) onSwitchProfile(profile.id) },
                    icon = {
                        Surface(
                            modifier = Modifier.size(26.dp),
                            shape = CircleShape,
                            color = if (isActive) itemColor else itemColor.copy(alpha = 0.15f),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = itemIcon,
                                    contentDescription = null,
                                    tint = if (isActive) androidx.compose.ui.graphics.Color.White else itemColor,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                )
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            )
            Spacer(Modifier.height(8.dp))
        }

        // ── Main Navigation Destinations ─────────────────────────────────────
        MasrofyDestination.topLevel.forEach { destination ->
            val isSelected = currentRoute == destination.route
            NavigationDrawerItem(
                label = {
                    Text(
                        text = strings.text(destination.labelKey),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                },
                selected = isSelected,
                onClick = { onNavigateTo(destination.route) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = strings.text(destination.labelKey),
                        modifier = Modifier.size(22.dp),
                    )
                },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
            )
        }

        Spacer(Modifier.height(8.dp))
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        )
        Spacer(Modifier.height(8.dp))

        // ── Settings ─────────────────────────────────────────────────────────
        val isSettingsSelected = currentRoute == MasrofyDestination.Settings.route ||
            currentRoute?.startsWith("settings") == true
        NavigationDrawerItem(
            label = {
                Text(
                    text = strings.text("settings"),
                    fontWeight = if (isSettingsSelected) FontWeight.Bold else FontWeight.Medium,
                )
            },
            selected = isSettingsSelected,
            onClick = { onOpenSettings() },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = strings.text("settings"),
                    modifier = Modifier.size(22.dp),
                )
            },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
        )
    }
}
