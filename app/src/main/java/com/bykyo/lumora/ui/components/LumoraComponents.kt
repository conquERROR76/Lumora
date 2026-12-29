package com.bykyo.lumora.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.bykyo.lumora.ui.theme.BykyoColors
import java.util.Locale

val LocalAppLocale = staticCompositionLocalOf<Locale> { Locale.forLanguageTag("tr") }

@Composable
fun BrandLogoHeader(
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = BykyoColors.TextPrimary, fontWeight = FontWeight.Bold)) {
                        append("Lumora")
                    }
                    withStyle(SpanStyle(color = BykyoColors.AccentPrimary, fontWeight = FontWeight.Bold)) {
                        append(".")
                    }
                },
                style = MaterialTheme.typography.headlineLarge,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = BykyoColors.TextSecondary,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun LumoraCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cardModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }

    Surface(
        modifier = cardModifier,
        shape = RoundedCornerShape(16.dp),
        color = BykyoColors.BgSurface,
        border = BorderStroke(1.dp, BykyoColors.BorderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content,
        )
    }
}

@Composable
fun LumoraSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    val locale = LocalAppLocale.current
    Text(
        text = title.uppercase(locale),
        style = MaterialTheme.typography.labelMedium,
        color = BykyoColors.TextSecondary,
        modifier = modifier.padding(top = 8.dp, bottom = 6.dp, start = 2.dp),
    )
}

@Composable
fun LumoraToggleRow(
    title: String,
    description: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = BykyoColors.TextPrimary,
            )
            if (!description.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = BykyoColors.TextSecondary,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = BykyoColors.AccentOn,
                checkedTrackColor = BykyoColors.AccentPrimary,
                uncheckedThumbColor = BykyoColors.TextSecondary,
                uncheckedTrackColor = BykyoColors.BgElevated,
                uncheckedBorderColor = BykyoColors.BorderSubtle,
            ),
        )
    }
}

@Composable
fun LumoraSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    stepAmount: Float? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = BykyoColors.TextPrimary,
                modifier = Modifier.weight(1f),
            )
            if (stepAmount != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StepChip(text = "−") {
                        onValueChange((value - stepAmount).coerceIn(valueRange.start, valueRange.endInclusive))
                    }
                    Text(
                        text = valueText,
                        style = MaterialTheme.typography.labelLarge,
                        color = BykyoColors.AccentPrimary,
                    )
                    StepChip(text = "+") {
                        onValueChange((value + stepAmount).coerceIn(valueRange.start, valueRange.endInclusive))
                    }
                }
            } else {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge,
                    color = BykyoColors.AccentPrimary,
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = BykyoColors.AccentPrimary,
                activeTrackColor = BykyoColors.AccentPrimary,
                inactiveTrackColor = BykyoColors.BgElevated,
            ),
        )
    }
}

@Composable
private fun StepChip(
    text: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = BykyoColors.BgElevated,
        border = BorderStroke(1.dp, BykyoColors.BorderSubtle),
        modifier = Modifier
            .size(26.dp)
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = BykyoColors.TextPrimary,
            )
        }
    }
}

@Composable
fun RgbColorPickerPanel(
    colorArgb: Long,
    onColorChanged: (Long) -> Unit,
) {
    val r = ((colorArgb shr 16) and 0xFF).toInt()
    val g = ((colorArgb shr 8) and 0xFF).toInt()
    val b = (colorArgb and 0xFF).toInt()
    val hex = String.format("#%02X%02X%02X", r, g, b)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BykyoColors.BgElevated, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(colorArgb))
                        .border(1.dp, BykyoColors.BorderSubtle, CircleShape),
                )
                Text(hex, style = MaterialTheme.typography.labelLarge, color = BykyoColors.TextPrimary)
            }
            Text("RGB($r, $g, $b)", style = MaterialTheme.typography.labelMedium, color = BykyoColors.TextSecondary)
        }

        RgbChannelSlider("R", r, Color(0xFFEF4444)) { newR ->
            onColorChanged(0xFF000000L or (newR.toLong() shl 16) or (g.toLong() shl 8) or b.toLong())
        }
        RgbChannelSlider("G", g, Color(0xFF22C55E)) { newG ->
            onColorChanged(0xFF000000L or (r.toLong() shl 16) or (newG.toLong() shl 8) or b.toLong())
        }
        RgbChannelSlider("B", b, Color(0xFF38BDF8)) { newB ->
            onColorChanged(0xFF000000L or (r.toLong() shl 16) or (g.toLong() shl 8) or newB.toLong())
        }
    }
}

@Composable
private fun RgbChannelSlider(
    channel: String,
    value: Int,
    accent: Color,
    onValueChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(channel, style = MaterialTheme.typography.labelMedium, color = accent, modifier = Modifier.width(16.dp))
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = BykyoColors.BgPrimary,
            ),
        )
        Text(
            text = value.toString().padStart(3, ' '),
            style = MaterialTheme.typography.labelMedium,
            color = BykyoColors.TextSecondary,
            modifier = Modifier.width(30.dp),
        )
    }
}

@Composable
fun ColorSwatchRow(
    selectedColorArgb: Long,
    onColorSelected: (Long) -> Unit,
    colors: List<Long> = BykyoColors.PresetNotificationColors,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        colors.forEach { argb ->
            val selected = argb == selectedColorArgb
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) BykyoColors.TextPrimary else BykyoColors.BorderSubtle,
                        shape = CircleShape,
                    )
                    .clickable { onColorSelected(argb) },
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = if (argb == 0xFFFFDD00L || argb == 0xFFF5F5F7L) BykyoColors.BgPrimary else Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    dotColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = BykyoColors.BgElevated,
        border = BorderStroke(1.dp, BykyoColors.BorderSubtle),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = BykyoColors.TextPrimary,
            )
        }
    }
}
