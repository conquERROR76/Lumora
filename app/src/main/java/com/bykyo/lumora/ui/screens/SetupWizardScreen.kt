package com.bykyo.lumora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bykyo.lumora.core.model.LumoraSettings
import com.bykyo.lumora.core.util.PermissionHelper
import com.bykyo.lumora.deviceprofiles.CompatibilityTier
import com.bykyo.lumora.deviceprofiles.DetectedDeviceInfo
import com.bykyo.lumora.deviceprofiles.DeviceBrand
import com.bykyo.lumora.deviceprofiles.DeviceProfileRegistry
import com.bykyo.lumora.ui.components.BrandLogoHeader
import com.bykyo.lumora.ui.components.LumoraCard
import com.bykyo.lumora.ui.components.LumoraSectionHeader
import com.bykyo.lumora.ui.components.StatusPill
import com.bykyo.lumora.ui.i18n.LumoraStrings
import com.bykyo.lumora.ui.theme.BykyoColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupWizardScreen(
    settings: LumoraSettings,
    strings: LumoraStrings,
    detectedDevice: DetectedDeviceInfo,
    notificationAccessGranted: Boolean,
    batteryOptimizationExempt: Boolean,
    overlayPermissionGranted: Boolean,
    onSelectBrand: (DeviceBrand?) -> Unit,
    onSelectTier: (CompatibilityTier) -> Unit,
    onCompleteSetup: () -> Unit,
) {
    val context = LocalContext.current
    var showBrandPicker by remember { mutableStateOf(false) }

    val activeBrand = settings.manualBrandOverride ?: detectedDevice.detectedBrand
    val activeProfile = DeviceProfileRegistry.byBrand(activeBrand)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BykyoColors.BgPrimary)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        BrandLogoHeader(subtitle = strings.slogan)

        LumoraCard {
            Text(
                text = strings.setupWelcomeTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = BykyoColors.TextPrimary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.setupWelcomeSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = BykyoColors.TextSecondary,
            )
        }

        // Detected Device & Brand Override
        LumoraSectionHeader(strings.detectedDeviceTitle)
        LumoraCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = detectedDevice.formattedDeviceName,
                        style = MaterialTheme.typography.titleMedium,
                        color = BykyoColors.TextPrimary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Android ${detectedDevice.androidRelease} (API ${detectedDevice.sdkInt}) · ${activeProfile.skinName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BykyoColors.TextSecondary,
                    )
                }
                StatusPill(
                    text = if (settings.manualBrandOverride == null) strings.autoDetected else strings.manualSelected,
                    dotColor = BykyoColors.AccentPrimary,
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = activeProfile.lockScreenNotes.get(strings.isEnglish),
                style = MaterialTheme.typography.bodySmall,
                color = BykyoColors.TextSecondary,
            )
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showBrandPicker = !showBrandPicker },
                    border = BorderStroke(1.dp, BykyoColors.BorderSubtle),
                ) {
                    Text(
                        text = "${strings.changeBrand}: ${activeProfile.displayName.get(strings.isEnglish)}",
                        color = BykyoColors.TextPrimary,
                    )
                }
                if (settings.manualBrandOverride != null) {
                    OutlinedButton(
                        onClick = { onSelectBrand(null) },
                        border = BorderStroke(1.dp, BykyoColors.BorderSubtle),
                    ) {
                        Text(strings.resetAutoDetect, color = BykyoColors.AccentPrimary)
                    }
                }
            }

            if (showBrandPicker) {
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DeviceProfileRegistry.allProfiles.forEach { profile ->
                        val isSelected = profile.brand == activeBrand
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) BykyoColors.AccentPrimary else BykyoColors.BgElevated,
                            border = BorderStroke(1.dp, if (isSelected) BykyoColors.AccentPrimary else BykyoColors.BorderSubtle),
                            modifier = Modifier.clickable {
                                onSelectBrand(profile.brand)
                                onSelectTier(profile.recommendedTier)
                                showBrandPicker = false
                            },
                        ) {
                            Text(
                                text = profile.displayName.get(strings.isEnglish),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) BykyoColors.AccentOn else BykyoColors.TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }

        // Permissions Checklist
        LumoraSectionHeader(strings.permissionsChecklist)
        LumoraCard {
            PermissionStepRow(
                title = strings.notifAccessTitle,
                description = strings.notifAccessDesc,
                granted = notificationAccessGranted,
                grantedLabel = strings.granted,
                grantActionLabel = strings.grantNow,
                onClick = {
                    runCatching { context.startActivity(PermissionHelper.notificationAccessSettingsIntent()) }
                },
            )

            Spacer(Modifier.height(14.dp))

            PermissionStepRow(
                title = strings.batteryExemptionTitle,
                description = strings.batteryExemptionDesc,
                granted = batteryOptimizationExempt,
                grantedLabel = strings.granted,
                grantActionLabel = strings.grantNow,
                onClick = {
                    runCatching { context.startActivity(PermissionHelper.batteryOptimizationSettingsIntent(context)) }
                },
            )

            Spacer(Modifier.height(14.dp))

            PermissionStepRow(
                title = strings.overlayPermTitle,
                description = if (PermissionHelper.canUseFullScreenFallback(context)) {
                    strings.overlayPermDesc
                } else {
                    strings.overlayPermRequiredDesc
                },
                granted = overlayPermissionGranted,
                grantedLabel = strings.granted,
                grantActionLabel = strings.grantNow,
                onClick = {
                    runCatching { context.startActivity(PermissionHelper.overlayPermissionSettingsIntent(context)) }
                },
            )

            if (activeProfile.batteryGuideSteps.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "${activeProfile.displayName.get(strings.isEnglish)} (${activeProfile.skinName}):",
                    style = MaterialTheme.typography.labelMedium,
                    color = BykyoColors.AccentPrimary,
                )
                Spacer(Modifier.height(6.dp))
                activeProfile.batteryGuideSteps.forEachIndexed { idx, step ->
                    Text(
                        text = "${idx + 1}. ${step.get(strings.isEnglish)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BykyoColors.TextSecondary,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                if (activeProfile.autoStartHint != null) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { PermissionHelper.openAutoStartSettings(context) },
                        border = BorderStroke(1.dp, BykyoColors.AccentPrimary),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (strings.isEnglish) {
                                "Open ${activeProfile.skinName} Auto-Start Settings"
                            } else {
                                "${activeProfile.skinName} Otomatik Başlatma Ayarını Aç"
                            },
                            color = BykyoColors.AccentPrimary,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }

        // Compatibility Tier Selection
        LumoraSectionHeader(strings.compatibilityTierTitle)
        LumoraCard {
            CompatibilityTier.entries.forEach { tier ->
                val selected = settings.compatibilityTier == tier
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) BykyoColors.BgElevated else BykyoColors.BgPrimary,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) BykyoColors.AccentPrimary else BykyoColors.BorderSubtle,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onSelectTier(tier) },
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = strings.tierName(tier),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) BykyoColors.AccentPrimary else BykyoColors.TextPrimary,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = strings.tierDescription(tier),
                            style = MaterialTheme.typography.bodySmall,
                            color = BykyoColors.TextSecondary,
                        )
                    }
                }
            }
        }

        Button(
            onClick = onCompleteSetup,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BykyoColors.AccentPrimary,
                contentColor = BykyoColors.AccentOn,
            ),
        ) {
            Text(strings.completeSetup, style = MaterialTheme.typography.labelLarge)
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun PermissionStepRow(
    title: String,
    description: String,
    granted: Boolean,
    grantedLabel: String,
    grantActionLabel: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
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
        if (granted) {
            StatusPill(text = grantedLabel, dotColor = BykyoColors.StatusSuccess)
        } else {
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BykyoColors.AccentPrimary,
                    contentColor = BykyoColors.AccentOn,
                ),
            ) {
                Text(grantActionLabel, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
