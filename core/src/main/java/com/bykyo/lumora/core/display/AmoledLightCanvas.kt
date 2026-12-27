package com.bykyo.lumora.core.display

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.bykyo.lumora.core.engine.BurnInProtectionEngine
import com.bykyo.lumora.core.model.LightStyle
import com.bykyo.lumora.core.model.LumoraSettings
import kotlinx.coroutines.delay

/**
 * Pure black (#000000) AMOLED notification light renderer supporting all 6 light styles,
 * multi-notification color cycling, and periodic burn-in micro pixel shifting.
 */
@Composable
fun AmoledLightCanvas(
    settings: LumoraSettings,
    colorsArgb: List<Long>,
    modifier: Modifier = Modifier,
    enableBurnInShift: Boolean = settings.burnInShiftEnabled,
) {
    val activeColors = remember(colorsArgb, settings.defaultColorArgb) {
        if (colorsArgb.isEmpty()) listOf(settings.defaultColorArgb) else colorsArgb
    }

    var colorIndex by remember(activeColors) { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableLongStateOf(0L) }

    val cycleDurationMs = (settings.blinkIntervalMs / settings.animationSpeed.coerceIn(0.3f, 3.0f))
        .toInt()
        .coerceIn(450, 6000)

    LaunchedEffect(activeColors, settings.multiNotificationCycle, cycleDurationMs) {
        if (activeColors.size <= 1 || !settings.multiNotificationCycle) {
            colorIndex = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(cycleDurationMs.toLong())
            colorIndex = (colorIndex + 1) % activeColors.size
        }
    }

    LaunchedEffect(enableBurnInShift, settings.burnInShiftIntervalSec) {
        if (!enableBurnInShift) {
            elapsedSec = 0L
            return@LaunchedEffect
        }
        while (true) {
            delay(1000L)
            elapsedSec += 1L
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "lumora_light_anim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "lumora_phase",
    )

    val currentColor = Color(activeColors[colorIndex % activeColors.size])
    val brightness = settings.brightnessFraction.coerceIn(0.08f, 1.0f)
    val burnInOffset = BurnInProtectionEngine.computeOffset(
        enabled = enableBurnInShift,
        elapsedSeconds = elapsedSec,
        intervalSeconds = settings.burnInShiftIntervalSec,
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black), // Pure #000000 for AMOLED pixel-off
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val shiftX = burnInOffset.dxDp.dp.toPx()
            val shiftY = burnInOffset.dyDp.dp.toPx()
            val center = Offset(
                x = (size.width * settings.positionXFraction.coerceIn(0.05f, 0.95f)) + shiftX,
                y = (size.height * settings.positionYFraction.coerceIn(0.03f, 0.95f)) + shiftY,
            )
            val radiusPx = (settings.sizeDp.dp.toPx() / 2f).coerceAtLeast(4f)

            when (settings.lightStyle) {
                LightStyle.CLASSIC_DOT -> {
                    val pulse = if (phase < 0.65f) 1f else 0.12f
                    val alpha = (brightness * pulse).coerceIn(0.04f, 1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                currentColor.copy(alpha = alpha),
                                currentColor.copy(alpha = alpha * 0.45f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = radiusPx * 2.1f,
                        ),
                        radius = radiusPx * 2.1f,
                        center = center,
                    )
                    drawCircle(
                        color = currentColor.copy(alpha = alpha),
                        radius = radiusPx * 0.72f,
                        center = center,
                    )
                }

                LightStyle.BREATHING_DOT -> {
                    val wave = (0.5f - 0.5f * kotlin.math.cos(phase * 2f * Math.PI).toFloat())
                    val alpha = (brightness * (0.15f + 0.85f * wave)).coerceIn(0.05f, 1f)
                    val dynamicRadius = radiusPx * (0.85f + 0.35f * wave)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                currentColor.copy(alpha = alpha),
                                currentColor.copy(alpha = alpha * 0.35f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = dynamicRadius * 2.4f,
                        ),
                        radius = dynamicRadius * 2.4f,
                        center = center,
                    )
                    drawCircle(
                        color = currentColor.copy(alpha = alpha),
                        radius = dynamicRadius * 0.68f,
                        center = center,
                    )
                }

                LightStyle.DOUBLE_PULSE -> {
                    val pulse = when {
                        phase in 0.05f..0.22f -> 1f
                        phase in 0.30f..0.47f -> 1f
                        else -> 0.08f
                    }
                    val alpha = (brightness * pulse).coerceIn(0.04f, 1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                currentColor.copy(alpha = alpha),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = radiusPx * 2.2f,
                        ),
                        radius = radiusPx * 2.2f,
                        center = center,
                    )
                    drawCircle(
                        color = currentColor.copy(alpha = alpha),
                        radius = radiusPx * 0.75f,
                        center = center,
                    )
                }

                LightStyle.CAMERA_RING -> {
                    val wave = 0.35f + 0.65f * (0.5f - 0.5f * kotlin.math.cos(phase * 2f * Math.PI).toFloat())
                    val alpha = (brightness * wave).coerceIn(0.08f, 1f)
                    val ringRadius = radiusPx * 1.15f
                    val strokePx = (radiusPx * 0.24f).coerceIn(3f, 14f)
                    drawCircle(
                        color = currentColor.copy(alpha = alpha * 0.35f),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = strokePx * 2.2f),
                    )
                    drawCircle(
                        color = currentColor.copy(alpha = alpha),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = strokePx),
                    )
                }

                LightStyle.ROTATING_CAMERA_RING -> {
                    val ringRadius = radiusPx * 1.2f
                    val strokePx = (radiusPx * 0.26f).coerceIn(3.5f, 14f)
                    val startAngle = phase * 360f
                    drawCircle(
                        color = currentColor.copy(alpha = brightness * 0.16f),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = strokePx),
                    )
                    drawArc(
                        color = currentColor.copy(alpha = brightness),
                        startAngle = startAngle,
                        sweepAngle = 125f,
                        useCenter = false,
                        topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                        size = Size(ringRadius * 2f, ringRadius * 2f),
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }

                LightStyle.EDGE_GLOW -> {
                    val wave = 0.25f + 0.75f * (0.5f - 0.5f * kotlin.math.cos(phase * 2f * Math.PI).toFloat())
                    val alpha = (brightness * wave).coerceIn(0.06f, 1f)
                    val strokePx = (settings.sizeDp.dp.toPx() * 0.28f).coerceIn(4f, 24f)
                    val inset = strokePx / 2f + 2f
                    val corner = 32.dp.toPx()
                    drawRoundRect(
                        color = currentColor.copy(alpha = alpha * 0.35f),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = CornerRadius(corner, corner),
                        style = Stroke(width = strokePx * 2f),
                    )
                    drawRoundRect(
                        color = currentColor.copy(alpha = alpha),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = CornerRadius(corner, corner),
                        style = Stroke(width = strokePx),
                    )
                }
            }
        }
    }
}
