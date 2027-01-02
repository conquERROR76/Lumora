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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bykyo.lumora.core.engine.BatteryGuard
import com.bykyo.lumora.core.model.LumoraSettings
import com.bykyo.lumora.ui.components.LumoraCard
import com.bykyo.lumora.ui.components.LumoraSectionHeader
import com.bykyo.lumora.ui.components.LumoraSliderRow
import com.bykyo.lumora.ui.components.LumoraToggleRow
import com.bykyo.lumora.ui.i18n.LumoraStrings
import com.bykyo.lumora.ui.theme.BykyoColors
import kotlin.math.roundToInt

@Composable
fun HealthAndBatteryScreen(
    settings: LumoraSettings,
    strings: LumoraStrings,
    onUpdateSettings: ((LumoraSettings) -> LumoraSettings) -> Unit,
) {
    val estBatteryPct = BatteryGuard.estimateBatteryPercentImpact(
        activeSeconds = settings.totalActiveSecondsToday,
        brightnessFraction = settings.brightnessFraction,
    )
    val activeMin = settings.totalActiveSecondsToday / 60L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BykyoColors.BgPrimary)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = strings.cardHealthTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = BykyoColors.TextPrimary,
        )

        // Sensors
        LumoraCard {
            LumoraToggleRow(
                title = strings.pocketDetectTitle,
                description = strings.pocketDetectDesc,
                checked = settings.pocketDetectionEnabled,
                onCheckedChange = { v -> onUpdateSettings { it.copy(pocketDetectionEnabled = v) } },
            )
            Spacer(Modifier.height(10.dp))
            LumoraToggleRow(
                title = strings.faceDownDetectTitle,
                description = strings.faceDownDetectDesc,
                checked = settings.faceDownDetectionEnabled,
                onCheckedChange = { v -> onUpdateSettings { it.copy(faceDownDetectionEnabled = v) } },
            )
        }

        // AMOLED Burn-in Protection
        LumoraCard {
            LumoraToggleRow(
                title = strings.burnInTitle,
                description = strings.burnInDesc,
                checked = settings.burnInShiftEnabled,
                onCheckedChange = { v -> onUpdateSettings { it.copy(burnInShiftEnabled = v) } },
            )
            if (settings.burnInShiftEnabled) {
                Spacer(Modifier.height(8.dp))
                LumoraSliderRow(
                    label = strings.burnInIntervalLabel,
                    valueText = "${settings.burnInShiftIntervalSec} s",
                    value = settings.burnInShiftIntervalSec.toFloat(),
                    valueRange = 15f..180f,
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(burnInShiftIntervalSec = v.roundToInt()) }
                    },
                )
            }
        }

        // Sleep Schedule & Timeout
        LumoraCard {
            LumoraToggleRow(
                title = strings.sleepScheduleTitle,
                description = strings.sleepScheduleDesc,
                checked = settings.sleepScheduleEnabled,
                onCheckedChange = { v -> onUpdateSettings { it.copy(sleepScheduleEnabled = v) } },
            )
            if (settings.sleepScheduleEnabled) {
                Spacer(Modifier.height(8.dp))
                LumoraSliderRow(
                    label = strings.sleepStartLabel,
                    valueText = String.format("%02d:00", settings.sleepStartHour),
                    value = settings.sleepStartHour.toFloat(),
                    valueRange = 0f..23f,
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(sleepStartHour = v.roundToInt(), sleepStartMinute = 0) }
                    },
                )
                LumoraSliderRow(
                    label = strings.sleepEndLabel,
                    valueText = String.format("%02d:00", settings.sleepEndHour),
                    value = settings.sleepEndHour.toFloat(),
                    valueRange = 0f..23f,
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(sleepEndHour = v.roundToInt(), sleepEndMinute = 0) }
                    },
                )
            }

            Spacer(Modifier.height(8.dp))
            LumoraSliderRow(
                label = strings.autoOffLabel,
                valueText = "${settings.autoTurnOffMinutes} ${if (strings.isEnglish) "min" else "dk"}",
                value = settings.autoTurnOffMinutes.toFloat(),
                valueRange = 1f..60f,
                onValueChange = { v ->
                    onUpdateSettings { it.copy(autoTurnOffMinutes = v.roundToInt()) }
                },
            )
        }

        // Low Battery Cutoff
        LumoraCard {
            LumoraToggleRow(
                title = strings.lowBatteryCutoffTitle,
                description = strings.lowBatteryCutoffDesc,
                checked = settings.lowBatteryCutoffEnabled,
                onCheckedChange = { v -> onUpdateSettings { it.copy(lowBatteryCutoffEnabled = v) } },
            )
            if (settings.lowBatteryCutoffEnabled) {
                Spacer(Modifier.height(8.dp))
                LumoraSliderRow(
                    label = "%",
                    valueText = "${settings.lowBatteryCutoffPercent}%",
                    value = settings.lowBatteryCutoffPercent.toFloat(),
                    valueRange = 5f..40f,
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(lowBatteryCutoffPercent = v.roundToInt()) }
                    },
                )
            }
        }

        // Local Battery Telemetry
        LumoraSectionHeader(strings.batteryStatsTitle)
        LumoraCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = strings.estimatedBattery24h,
                    style = MaterialTheme.typography.titleMedium,
                    color = BykyoColors.TextPrimary,
                )
                Text(
                    text = "~${String.format("%.2f", estBatteryPct)}% (${activeMin}m)",
                    style = MaterialTheme.typography.labelLarge,
                    color = BykyoColors.AccentPrimary,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.batteryStatsDisclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = BykyoColors.TextSecondary,
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}
