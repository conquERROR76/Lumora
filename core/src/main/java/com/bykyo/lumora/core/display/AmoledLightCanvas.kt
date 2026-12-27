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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.bykyo.lumora.core.engine.BurnInProtectionEngine
import com.bykyo.lumora.core.model.LightStyle
import com.bykyo.lumora.core.model.LumoraSettings
import kotlinx.coroutines.delay

data class LightRenderItem(
    val colorArgb: Long,
    val style: LightStyle,
)

/**
 * Pure black (#000000) AMOLED notification light renderer supporting 8 light styles,
 * customizable glow/shadow intensity & spread, stroke width, edge corner radius,
 * multi-notification color+style cycling, and burn-in micro pixel shifting.
 */
@Composable
fun AmoledLightCanvas(
    settings: LumoraSettings,
    colorsArgb: List<Long> = listOf(settings.defaultColorArgb),
    renderItems: List<LightRenderItem>? = null,
    modifier: Modifier = Modifier,
    enableBurnInShift: Boolean = settings.burnInShiftEnabled,
) {
    val activeItems = remember(renderItems, colorsArgb, settings.defaultColorArgb, settings.lightStyle) {
        when {
            !renderItems.isNullOrEmpty() -> renderItems
            colorsArgb.isNotEmpty() -> colorsArgb.map { LightRenderItem(it, settings.lightStyle) }
            else -> listOf(LightRenderItem(settings.defaultColorArgb, settings.lightStyle))
        }
    }

    var itemIndex by remember(activeItems) { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableLongStateOf(0L) }

    val cycleDurationMs = (settings.blinkIntervalMs / settings.animationSpeed.coerceIn(0.3f, 3.0f))
        .toInt()
        .coerceIn(450, 6000)

    LaunchedEffect(activeItems, settings.multiNotificationCycle, cycleDurationMs) {
        if (activeItems.size <= 1 || !settings.multiNotificationCycle) {
            itemIndex = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(cycleDurationMs.toLong())
            itemIndex = (itemIndex + 1) % activeItems.size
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

    val currentItem = activeItems[itemIndex % activeItems.size]
    val currentColor = Color(currentItem.colorArgb)
    val currentStyle = currentItem.style

    val brightness = settings.brightnessFraction.coerceIn(0.08f, 1.0f)
    val glowIntensity = settings.glowIntensity.coerceIn(0f, 1f)
    val glowSpread = settings.glowSpread.coerceIn(1.0f, 4.0f)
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
                x = (size.width * settings.positionXFraction.coerceIn(0.02f, 0.98f)) + shiftX,
                y = (size.height * settings.positionYFraction.coerceIn(0.02f, 0.98f)) + shiftY,
            )
            val radiusPx = (settings.sizeDp.dp.toPx() / 2f).coerceAtLeast(3f)
            val strokePx = settings.strokeWidthDp.dp.toPx().coerceIn(2f, 48f)

            when (currentStyle) {
                LightStyle.CLASSIC_DOT -> {
                    val pulse = if (phase < 0.65f) 1f else 0.12f
                    val alpha = (brightness * pulse).coerceIn(0.04f, 1f)
                    if (glowIntensity > 0.01f) {
                        val glowRadius = radiusPx * glowSpread
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    currentColor.copy(alpha = alpha * glowIntensity),
                                    currentColor.copy(alpha = alpha * glowIntensity * 0.4f),
                                    Color.Transparent,
                                ),
                                center = center,
                                radius = glowRadius,
                            ),
                            radius = glowRadius,
                            center = center,
                        )
                    }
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
                    if (glowIntensity > 0.01f) {
                        val glowRadius = dynamicRadius * glowSpread
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    currentColor.copy(alpha = alpha * glowIntensity),
                                    currentColor.copy(alpha = alpha * glowIntensity * 0.35f),
                                    Color.Transparent,
                                ),
                                center = center,
                                radius = glowRadius,
                            ),
                            radius = glowRadius,
                            center = center,
                        )
                    }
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
                    if (glowIntensity > 0.01f) {
                        val glowRadius = radiusPx * glowSpread
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    currentColor.copy(alpha = alpha * glowIntensity),
                                    Color.Transparent,
                                ),
                                center = center,
                                radius = glowRadius,
                            ),
                            radius = glowRadius,
                            center = center,
                        )
                    }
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
                    if (glowIntensity > 0.01f) {
                        drawCircle(
                            color = currentColor.copy(alpha = alpha * glowIntensity * 0.4f),
                            radius = ringRadius,
                            center = center,
                            style = Stroke(width = strokePx * glowSpread),
                        )
                    }
                    drawCircle(
                        color = currentColor.copy(alpha = alpha),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = strokePx),
                    )
                }

                LightStyle.ROTATING_CAMERA_RING -> {
                    val ringRadius = radiusPx * 1.2f
                    val startAngle = phase * 360f
                    drawCircle(
                        color = currentColor.copy(alpha = brightness * 0.16f),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = strokePx),
                    )
                    if (glowIntensity > 0.01f) {
                        drawArc(
                            color = currentColor.copy(alpha = brightness * glowIntensity * 0.4f),
                            startAngle = startAngle,
                            sweepAngle = 125f,
                            useCenter = false,
                            topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                            size = Size(ringRadius * 2f, ringRadius * 2f),
                            style = Stroke(width = strokePx * glowSpread, cap = StrokeCap.Round),
                        )
                    }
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
                    val inset = strokePx / 2f + 2f
                    val corner = settings.edgeCornerRadiusDp.dp.toPx()
                    if (glowIntensity > 0.01f) {
                        drawRoundRect(
                            color = currentColor.copy(alpha = alpha * glowIntensity * 0.35f),
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - inset * 2f, size.height - inset * 2f),
                            cornerRadius = CornerRadius(corner, corner),
                            style = Stroke(width = strokePx * glowSpread),
                        )
                    }
                    drawRoundRect(
                        color = currentColor.copy(alpha = alpha),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = CornerRadius(corner, corner),
                        style = Stroke(width = strokePx),
                    )
                }

                LightStyle.STAR_SPARKLE -> {
                    val wave = 0.30f + 0.70f * (0.5f - 0.5f * kotlin.math.cos(phase * 2f * Math.PI).toFloat())
                    val alpha = (brightness * wave).coerceIn(0.06f, 1f)
                    val outer = radiusPx * (0.95f + 0.25f * wave)
                    val inner = outer * 0.26f

                    if (glowIntensity > 0.01f) {
                        val glowR = outer * glowSpread
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    currentColor.copy(alpha = alpha * glowIntensity * 0.75f),
                                    Color.Transparent,
                                ),
                                center = center,
                                radius = glowR,
                            ),
                            radius = glowR,
                            center = center,
                        )
                    }

                    val starPath = Path().apply {
                        moveTo(center.x, center.y - outer)
                        quadraticTo(center.x + inner, center.y - inner, center.x + outer, center.y)
                        quadraticTo(center.x + inner, center.y + inner, center.x, center.y + outer)
                        quadraticTo(center.x - inner, center.y + inner, center.x - outer, center.y)
                        quadraticTo(center.x - inner, center.y - inner, center.x, center.y - outer)
                        close()
                    }
                    drawPath(path = starPath, color = currentColor.copy(alpha = alpha))
                }

                LightStyle.SIDE_BARS -> {
                    val wave = 0.25f + 0.75f * (0.5f - 0.5f * kotlin.math.cos(phase * 2f * Math.PI).toFloat())
                    val alpha = (brightness * wave).coerceIn(0.06f, 1f)
                    val barHeight = (size.height * (settings.sizeDp / 140f).coerceIn(0.15f, 0.85f))
                    val barTop = (center.y - barHeight / 2f).coerceIn(16f, (size.height - barHeight - 16f).coerceAtLeast(16f))
                    val barRadius = CornerRadius(strokePx, strokePx)

                    // Left bar
                    if (glowIntensity > 0.01f) {
                        drawRoundRect(
                            color = currentColor.copy(alpha = alpha * glowIntensity * 0.35f),
                            topLeft = Offset(0f, barTop - strokePx),
                            size = Size(strokePx * glowSpread, barHeight + strokePx * 2f),
                            cornerRadius = barRadius,
                        )
                        drawRoundRect(
                            color = currentColor.copy(alpha = alpha * glowIntensity * 0.35f),
                            topLeft = Offset(size.width - strokePx * glowSpread, barTop - strokePx),
                            size = Size(strokePx * glowSpread, barHeight + strokePx * 2f),
                            cornerRadius = barRadius,
                        )
                    }
                    drawRoundRect(
                        color = currentColor.copy(alpha = alpha),
                        topLeft = Offset(2f, barTop),
                        size = Size(strokePx, barHeight),
                        cornerRadius = barRadius,
                    )
                    // Right bar
                    drawRoundRect(
                        color = currentColor.copy(alpha = alpha),
                        topLeft = Offset(size.width - strokePx - 2f, barTop),
                        size = Size(strokePx, barHeight),
                        cornerRadius = barRadius,
                    )
                }
            }
        }
    }
}
