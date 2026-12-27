package com.bykyo.lumora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.bykyo.lumora.core.display.AmoledLightCanvas
import com.bykyo.lumora.core.model.LightStyle
import com.bykyo.lumora.core.model.LumoraSettings
import com.bykyo.lumora.ui.components.ColorSwatchRow
import com.bykyo.lumora.ui.components.LumoraCard
import com.bykyo.lumora.ui.components.LumoraSectionHeader
import com.bykyo.lumora.ui.components.LumoraSliderRow
import com.bykyo.lumora.ui.components.LumoraToggleRow
import com.bykyo.lumora.ui.i18n.LumoraStrings
import com.bykyo.lumora.ui.theme.BykyoColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LightEditorScreen(
    settings: LumoraSettings,
    strings: LumoraStrings,
    onUpdateSettings: ((LumoraSettings) -> LumoraSettings) -> Unit,
    onLaunchFullscreenPreview: () -> Unit,
) {
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BykyoColors.BgPrimary)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = strings.cardLightTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = BykyoColors.TextPrimary,
        )

        // Interactive Pure Black (#000000) Live Preview & Drag-to-Position Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, BykyoColors.BorderSubtle, RoundedCornerShape(18.dp))
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (canvasSize.width > 0 && canvasSize.height > 0) {
                            val nx = (offset.x / canvasSize.width).coerceIn(0.05f, 0.95f)
                            val ny = (offset.y / canvasSize.height).coerceIn(0.05f, 0.95f)
                            onUpdateSettings { it.copy(positionXFraction = nx, positionYFraction = ny) }
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        if (canvasSize.width > 0 && canvasSize.height > 0) {
                            val nx = (change.position.x / canvasSize.width).coerceIn(0.05f, 0.95f)
                            val ny = (change.position.y / canvasSize.height).coerceIn(0.05f, 0.95f)
                            onUpdateSettings { it.copy(positionXFraction = nx, positionYFraction = ny) }
                        }
                    }
                },
        ) {
            AmoledLightCanvas(
                settings = settings,
                colorsArgb = if (settings.multiNotificationCycle) {
                    listOf(settings.defaultColorArgb, 0xFF38BDF8L, 0xFF22C55EL)
                } else {
                    listOf(settings.defaultColorArgb)
                },
                enableBurnInShift = false,
            )

            Text(
                text = strings.positionHint,
                style = MaterialTheme.typography.labelMedium,
                color = BykyoColors.TextSecondary,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp),
            )
        }

        Button(
            onClick = onLaunchFullscreenPreview,
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BykyoColors.AccentPrimary,
                contentColor = BykyoColors.AccentOn,
            ),
        ) {
            Text(strings.fullscreenPreview, style = MaterialTheme.typography.labelLarge)
        }

        // Light Style Picker
        LumoraSectionHeader(strings.lightStyleSection)
        LumoraCard {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LightStyle.entries.forEach { style ->
                    val selected = settings.lightStyle == style
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) BykyoColors.AccentPrimary else BykyoColors.BgElevated,
                        border = BorderStroke(
                            1.dp,
                            if (selected) BykyoColors.AccentPrimary else BykyoColors.BorderSubtle,
                        ),
                        modifier = Modifier.clickable {
                            onUpdateSettings { it.copy(lightStyle = style) }
                        },
                    ) {
                        Text(
                            text = strings.lightStyleName(style),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) BykyoColors.AccentOn else BykyoColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = strings.defaultColorTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = BykyoColors.TextPrimary,
            )
            Spacer(Modifier.height(8.dp))
            ColorSwatchRow(
                selectedColorArgb = settings.defaultColorArgb,
                onColorSelected = { color ->
                    onUpdateSettings { it.copy(defaultColorArgb = color) }
                },
            )
        }

        // Pixel Precision Sliders
        LumoraCard {
            LumoraSliderRow(
                label = strings.positionX,
                valueText = "${(settings.positionXFraction * 100).roundToInt()}%",
                value = settings.positionXFraction,
                valueRange = 0.05f..0.95f,
                onValueChange = { v -> onUpdateSettings { it.copy(positionXFraction = v) } },
            )
            LumoraSliderRow(
                label = strings.positionY,
                valueText = "${(settings.positionYFraction * 100).roundToInt()}%",
                value = settings.positionYFraction,
                valueRange = 0.03f..0.95f,
                onValueChange = { v -> onUpdateSettings { it.copy(positionYFraction = v) } },
            )
            LumoraSliderRow(
                label = strings.lightSize,
                valueText = "${settings.sizeDp.roundToInt()} dp",
                value = settings.sizeDp,
                valueRange = 10f..72f,
                onValueChange = { v -> onUpdateSettings { it.copy(sizeDp = v) } },
            )
            LumoraSliderRow(
                label = strings.brightness,
                valueText = "${(settings.brightnessFraction * 100).roundToInt()}%",
                value = settings.brightnessFraction,
                valueRange = 0.10f..1.0f,
                onValueChange = { v -> onUpdateSettings { it.copy(brightnessFraction = v) } },
            )
            LumoraSliderRow(
                label = strings.blinkInterval,
                valueText = "${String.format("%.1f", settings.blinkIntervalMs / 1000f)} sn",
                value = settings.blinkIntervalMs.toFloat(),
                valueRange = 600f..4000f,
                onValueChange = { v -> onUpdateSettings { it.copy(blinkIntervalMs = v.roundToInt()) } },
            )
            LumoraSliderRow(
                label = strings.animationSpeed,
                valueText = "${String.format("%.1f", settings.animationSpeed)}x",
                value = settings.animationSpeed,
                valueRange = 0.5f..2.5f,
                onValueChange = { v -> onUpdateSettings { it.copy(animationSpeed = v) } },
            )
        }

        // Cycling & Status Lights
        LumoraCard {
            LumoraToggleRow(
                title = strings.multiNotifCycleTitle,
                description = strings.multiNotifCycleDesc,
                checked = settings.multiNotificationCycle,
                onCheckedChange = { enabled -> onUpdateSettings { it.copy(multiNotificationCycle = enabled) } },
            )
            Spacer(Modifier.height(10.dp))
            LumoraToggleRow(
                title = strings.chargingLightTitle,
                description = strings.chargingLightDesc,
                checked = settings.showChargingLight,
                onCheckedChange = { enabled -> onUpdateSettings { it.copy(showChargingLight = enabled) } },
            )
            if (settings.showChargingLight) {
                Spacer(Modifier.height(8.dp))
                ColorSwatchRow(
                    selectedColorArgb = settings.chargingColorArgb,
                    onColorSelected = { c -> onUpdateSettings { it.copy(chargingColorArgb = c) } },
                )
            }
            Spacer(Modifier.height(10.dp))
            LumoraToggleRow(
                title = strings.lowBatteryIndicatorTitle,
                description = strings.lowBatteryIndicatorDesc,
                checked = settings.showLowBatteryIndicator,
                onCheckedChange = { enabled -> onUpdateSettings { it.copy(showLowBatteryIndicator = enabled) } },
            )
            if (settings.showLowBatteryIndicator) {
                Spacer(Modifier.height(8.dp))
                ColorSwatchRow(
                    selectedColorArgb = settings.lowBatteryIndicatorColorArgb,
                    onColorSelected = { c -> onUpdateSettings { it.copy(lowBatteryIndicatorColorArgb = c) } },
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
