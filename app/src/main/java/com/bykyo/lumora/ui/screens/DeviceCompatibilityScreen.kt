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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.bykyo.lumora.core.model.ActiveNotificationItem
import com.bykyo.lumora.core.model.LumoraSettings
import com.bykyo.lumora.core.service.ActiveNotificationStore
import com.bykyo.lumora.core.util.PermissionHelper
import com.bykyo.lumora.deviceprofiles.CompatibilityTier
import com.bykyo.lumora.deviceprofiles.DetectedDeviceInfo
import com.bykyo.lumora.deviceprofiles.DeviceBrand
import com.bykyo.lumora.deviceprofiles.DeviceProfileRegistry
import com.bykyo.lumora.ui.components.LumoraCard
import com.bykyo.lumora.ui.components.LumoraSectionHeader
import com.bykyo.lumora.ui.components.StatusPill
import com.bykyo.lumora.ui.i18n.LumoraStrings
import com.bykyo.lumora.ui.theme.BykyoColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceCompatibilityScreen(
    settings: LumoraSettings,
    strings: LumoraStrings,
    detectedDevice: DetectedDeviceInfo,
    onUpdateSettings: ((LumoraSettings) -> LumoraSettings) -> Unit,
    onTestAmoledNow: () -> Unit,
) {
    val context = LocalContext.current
    val activeBrand = settings.manualBrandOverride ?: detectedDevice.detectedBrand
    val profile = DeviceProfileRegistry.byBrand(activeBrand)

    var batteryInput by remember(settings.verificationChecks.eightHourBatteryPercent) {
        mutableStateOf(settings.verificationChecks.eightHourBatteryPercent?.toString().orEmpty())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BykyoColors.BgPrimary)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = strings.cardCompatTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = BykyoColors.TextPrimary,
        )

        // Device & 12 Brand Selector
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
                    Text(
                        text = "Android ${detectedDevice.androidRelease} · ${profile.skinName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BykyoColors.TextSecondary,
                    )
                }
                StatusPill(
                    text = if (settings.manualBrandOverride == null) strings.autoDetected else strings.manualSelected,
                    dotColor = BykyoColors.AccentPrimary,
                )
            }

            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DeviceProfileRegistry.allProfiles.forEach { item ->
                    val selected = item.brand == activeBrand
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) BykyoColors.AccentPrimary else BykyoColors.BgElevated,
                        border = BorderStroke(
                            1.dp,
                            if (selected) BykyoColors.AccentPrimary else BykyoColors.BorderSubtle,
                        ),
                        modifier = Modifier.clickable {
                            onUpdateSettings {
                                it.copy(
                                    manualBrandOverride = if (item.brand == detectedDevice.detectedBrand) null else item.brand,
                                    compatibilityTier = item.recommendedTier,
                                )
                            }
                        },
                    ) {
                        Text(
                            text = item.displayName.get(strings.isEnglish),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) BykyoColors.AccentOn else BykyoColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }

        // Brand-specific Battery & Permission Guide
        LumoraSectionHeader(strings.brandGuideTitle)
        LumoraCard {
            Text(
                text = profile.lockScreenNotes.get(strings.isEnglish),
                style = MaterialTheme.typography.bodyMedium,
                color = BykyoColors.TextPrimary,
            )
            Spacer(Modifier.height(10.dp))
            profile.batteryGuideSteps.forEachIndexed { idx, step ->
                Text(
                    text = "${idx + 1}. ${step.get(strings.isEnglish)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = BykyoColors.TextSecondary,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { PermissionHelper.openAutoStartSettings(context) },
                    border = BorderStroke(1.dp, BykyoColors.AccentPrimary),
                ) {
                    Text(strings.openAutoStartSettings, color = BykyoColors.AccentPrimary, style = MaterialTheme.typography.labelMedium)
                }
            }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = {
                    runCatching { context.startActivity(PermissionHelper.appDetailsSettingsIntent(context)) }
                },
                border = BorderStroke(1.dp, BykyoColors.BorderSubtle),
            ) {
                Text(strings.openAppSettings, color = BykyoColors.TextPrimary, style = MaterialTheme.typography.labelMedium)
            }
        }

        // Compatibility Tier
        LumoraSectionHeader(strings.compatibilityTierTitle)
        LumoraCard {
            CompatibilityTier.entries.forEach { tier ->
                val selected = settings.compatibilityTier == tier
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) BykyoColors.BgElevated else BykyoColors.BgPrimary,
                    border = BorderStroke(
                        if (selected) 1.5.dp else 1.dp,
                        if (selected) BykyoColors.AccentPrimary else BykyoColors.BorderSubtle,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            onUpdateSettings { it.copy(compatibilityTier = tier) }
                        },
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = strings.tierName(tier),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) BykyoColors.AccentPrimary else BykyoColors.TextPrimary,
                        )
                        Text(
                            text = strings.tierDescription(tier),
                            style = MaterialTheme.typography.bodySmall,
                            color = BykyoColors.TextSecondary,
                        )
                    }
                }
            }
        }

        // 4 Critical Physical-Device Verification Tests
        LumoraSectionHeader(strings.verificationTitle)
        LumoraCard {
            Text(
                text = strings.verificationDisclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = BykyoColors.TextSecondary,
            )
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onTestAmoledNow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BykyoColors.AccentPrimary,
                        contentColor = BykyoColors.AccentOn,
                    ),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(strings.testAmoledNow, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = {
                        ActiveNotificationStore.upsert(
                            ActiveNotificationItem(
                                key = "lumora_sim_${System.currentTimeMillis()}",
                                packageName = "com.bykyo.lumora.test",
                                title = "Lumora Test",
                                colorArgb = settings.defaultColorArgb,
                                postedAtMillis = System.currentTimeMillis(),
                            ),
                        )
                    },
                    border = BorderStroke(1.dp, BykyoColors.BorderSubtle),
                ) {
                    Text(strings.simulateNotification, color = BykyoColors.TextPrimary, style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = { ActiveNotificationStore.clearAll() },
                border = BorderStroke(1.dp, BykyoColors.BorderSubtle),
            ) {
                Text(strings.clearSimulated, color = BykyoColors.TextSecondary, style = MaterialTheme.typography.labelMedium)
            }

            Spacer(Modifier.height(10.dp))
            VerificationCheckRow(
                text = strings.test1LockScreen,
                checked = settings.verificationChecks.lockScreenWithoutUiPassed,
                onCheckedChange = { c ->
                    onUpdateSettings {
                        it.copy(verificationChecks = it.verificationChecks.copy(lockScreenWithoutUiPassed = c))
                    }
                },
            )
            VerificationCheckRow(
                text = strings.test2InstantDismiss,
                checked = settings.verificationChecks.instantDismissPassed,
                onCheckedChange = { c ->
                    onUpdateSettings {
                        it.copy(verificationChecks = it.verificationChecks.copy(instantDismissPassed = c))
                    }
                },
            )
            VerificationCheckRow(
                text = strings.test3DeepDoze,
                checked = settings.verificationChecks.deepDozeWakePassed,
                onCheckedChange = { c ->
                    onUpdateSettings {
                        it.copy(verificationChecks = it.verificationChecks.copy(deepDozeWakePassed = c))
                    }
                },
            )

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = batteryInput,
                onValueChange = { raw ->
                    batteryInput = raw
                    val parsed = raw.replace(',', '.').toFloatOrNull()
                    onUpdateSettings {
                        it.copy(verificationChecks = it.verificationChecks.copy(eightHourBatteryPercent = parsed))
                    }
                },
                label = { Text(strings.test4EightHourBattery, color = BykyoColors.TextSecondary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BykyoColors.AccentPrimary,
                    unfocusedBorderColor = BykyoColors.BorderSubtle,
                    focusedTextColor = BykyoColors.TextPrimary,
                    unfocusedTextColor = BykyoColors.TextPrimary,
                ),
            )
        }

        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun VerificationCheckRow(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = BykyoColors.AccentPrimary,
                checkmarkColor = BykyoColors.AccentOn,
                uncheckedColor = BykyoColors.BorderSubtle,
            ),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = BykyoColors.TextPrimary,
        )
    }
}
