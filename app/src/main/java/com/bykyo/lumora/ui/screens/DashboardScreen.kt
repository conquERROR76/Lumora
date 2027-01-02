package com.bykyo.lumora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.bykyo.lumora.core.engine.BatteryGuard
import com.bykyo.lumora.core.model.LumoraSettings
import com.bykyo.lumora.deviceprofiles.DetectedDeviceInfo
import com.bykyo.lumora.deviceprofiles.DeviceProfileRegistry
import com.bykyo.lumora.ui.components.BrandLogoHeader
import com.bykyo.lumora.ui.components.LumoraCard
import com.bykyo.lumora.ui.components.LumoraSectionHeader
import com.bykyo.lumora.ui.components.StatusPill
import com.bykyo.lumora.ui.i18n.LumoraStrings
import com.bykyo.lumora.ui.theme.BykyoColors

@Composable
fun DashboardScreen(
    settings: LumoraSettings,
    strings: LumoraStrings,
    detectedDevice: DetectedDeviceInfo,
    notificationAccessGranted: Boolean,
    listenerConnected: Boolean,
    overlayPermissionMissing: Boolean,
    activeNotificationsCount: Int,
    onToggleMaster: (Boolean) -> Unit,
    onLaunchLivePreview: () -> Unit,
    onNavigateToLight: () -> Unit,
    onNavigateToApps: () -> Unit,
    onNavigateToHealth: () -> Unit,
    onNavigateToCompatibility: () -> Unit,
) {
    val activeBrand = settings.manualBrandOverride ?: detectedDevice.detectedBrand
    val profile = DeviceProfileRegistry.byBrand(activeBrand)
    val estBatteryPct = BatteryGuard.estimateBatteryPercentImpact(
        activeSeconds = settings.totalActiveSecondsToday,
        brightnessFraction = settings.brightnessFraction,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BykyoColors.BgPrimary)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        BrandLogoHeader(
            subtitle = strings.slogan,
            trailing = {
                Switch(
                    checked = settings.masterEnabled,
                    onCheckedChange = onToggleMaster,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = BykyoColors.AccentOn,
                        checkedTrackColor = BykyoColors.AccentPrimary,
                        uncheckedThumbColor = BykyoColors.TextSecondary,
                        uncheckedTrackColor = BykyoColors.BgElevated,
                    ),
                )
            },
        )

        // Hero Status & Live Preview Card
        LumoraCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusPill(
                    text = if (notificationAccessGranted && overlayPermissionMissing) {
                        strings.overlayPermMissing
                    } else if (notificationAccessGranted && listenerConnected) {
                        strings.serviceConnected
                    } else if (notificationAccessGranted) {
                        if (settings.masterEnabled) strings.active else strings.paused
                    } else {
                        strings.serviceDisconnected
                    },
                    dotColor = when {
                        !notificationAccessGranted || overlayPermissionMissing -> BykyoColors.StatusWarning
                        settings.masterEnabled -> BykyoColors.StatusSuccess
                        else -> BykyoColors.TextSecondary
                    },
                )
                StatusPill(
                    text = if (settings.manualBrandOverride == null) {
                        detectedDevice.brandBadgeLabel
                    } else {
                        profile.displayName.get(strings.isEnglish)
                    },
                    dotColor = BykyoColors.AccentPrimary,
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = strings.tierName(settings.compatibilityTier),
                style = MaterialTheme.typography.titleMedium,
                color = BykyoColors.TextPrimary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = strings.tierDescription(settings.compatibilityTier),
                style = MaterialTheme.typography.bodySmall,
                color = BykyoColors.TextSecondary,
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile(
                    label = strings.estimatedBattery24h,
                    value = "~${String.format("%.2f", estBatteryPct)}%",
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = strings.activeNotificationsCount,
                    value = activeNotificationsCount.toString(),
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = strings.shownTodayCount,
                    value = settings.notificationsShownToday.toString(),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onLaunchLivePreview,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BykyoColors.AccentPrimary,
                    contentColor = BykyoColors.AccentOn,
                ),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.padding(horizontal = 4.dp))
                Text(strings.livePreview, style = MaterialTheme.typography.labelLarge)
            }
        }

        LumoraSectionHeader(strings.quickActions)

        QuickAccessCard(
            icon = Icons.Default.LightMode,
            title = strings.cardLightTitle,
            description = strings.cardLightDesc,
            badge = strings.lightStyleName(settings.lightStyle),
            onClick = onNavigateToLight,
        )

        QuickAccessCard(
            icon = Icons.Default.Apps,
            title = strings.cardAppsTitle,
            description = strings.cardAppsDesc,
            badge = "${settings.appRules.size + settings.contactRules.size}",
            onClick = onNavigateToApps,
        )

        QuickAccessCard(
            icon = Icons.Default.BatteryChargingFull,
            title = strings.cardHealthTitle,
            description = strings.cardHealthDesc,
            badge = "${settings.autoTurnOffMinutes}m",
            onClick = onNavigateToHealth,
        )

        QuickAccessCard(
            icon = Icons.Default.PhoneAndroid,
            title = strings.cardCompatTitle,
            description = strings.cardCompatDesc,
            badge = profile.skinName,
            onClick = onNavigateToCompatibility,
        )

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(BykyoColors.BgElevated, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = BykyoColors.AccentPrimary,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = BykyoColors.TextSecondary,
            maxLines = 2,
        )
    }
}

@Composable
private fun QuickAccessCard(
    icon: ImageVector,
    title: String,
    description: String,
    badge: String,
    onClick: () -> Unit,
) {
    LumoraCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BykyoColors.AccentPrimary,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = BykyoColors.TextPrimary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = BykyoColors.TextSecondary,
                )
            }
            StatusPill(text = badge, dotColor = BykyoColors.AccentPrimary)
        }
    }
}
