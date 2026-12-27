package com.bykyo.lumora.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object BykyoColors {
    val BgPrimary = Color(0xFF0D0D0F)
    val BgSurface = Color(0xFF18181D)
    val BgElevated = Color(0xFF222229)
    val BorderSubtle = Color(0xFF2C2C35)
    val TextPrimary = Color(0xFFF5F5F7)
    val TextSecondary = Color(0xFFA1A1AA)
    val AccentPrimary = Color(0xFFFFDD00)
    val AccentOn = Color(0xFF0D0D0F)
    val AmoledBlack = Color(0xFF000000)

    val StatusSuccess = Color(0xFF22C55E)
    val StatusWarning = Color(0xFFF59E0B)
    val StatusDanger = Color(0xFFEF4444)
    val StatusInfo = Color(0xFF38BDF8)

    val PresetNotificationColors: List<Long> = listOf(
        0xFFFFDD00L, // bykyo Yellow
        0xFF22C55EL, // Green
        0xFF38BDF8L, // Cyan / Sky
        0xFF6366F1L, // Indigo
        0xFFA855F7L, // Purple
        0xFFEC4899L, // Pink
        0xFFEF4444L, // Red
        0xFFF97316L, // Orange
        0xFFF5F5F7L, // Pure White
    )
}

private val LumoraDarkScheme = darkColorScheme(
    primary = BykyoColors.AccentPrimary,
    onPrimary = BykyoColors.AccentOn,
    secondary = BykyoColors.TextPrimary,
    onSecondary = BykyoColors.BgPrimary,
    background = BykyoColors.BgPrimary,
    onBackground = BykyoColors.TextPrimary,
    surface = BykyoColors.BgSurface,
    onSurface = BykyoColors.TextPrimary,
    surfaceVariant = BykyoColors.BgElevated,
    onSurfaceVariant = BykyoColors.TextSecondary,
    outline = BykyoColors.BorderSubtle,
)

private val LumoraTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum",
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
    ),
)

@Composable
fun LumoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LumoraDarkScheme,
        typography = LumoraTypography,
        content = content,
    )
}
