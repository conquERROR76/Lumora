package com.bykyo.lumora.core.model

import com.bykyo.lumora.deviceprofiles.CompatibilityTier
import com.bykyo.lumora.deviceprofiles.DeviceBrand

enum class AppLanguage(val code: String) {
    TR("tr"),
    EN("en"),
}

enum class LightStyle(val id: String) {
    CLASSIC_DOT("classic_dot"),
    CAMERA_RING("camera_ring"),
    ROTATING_CAMERA_RING("rotating_camera_ring"),
    EDGE_GLOW("edge_glow"),
    BREATHING_DOT("breathing_dot"),
    DOUBLE_PULSE("double_pulse"),
    STAR_SPARKLE("star_sparkle"),
    SIDE_BARS("side_bars"),
}

enum class NotificationPriorityFilter(val id: String) {
    ALL("all"),
    DEFAULT_AND_HIGH("default_and_high"),
    HIGH_ONLY("high_only"),
}

data class AppColorRule(
    val packageName: String,
    val appLabel: String,
    val colorArgb: Long,
    val enabled: Boolean = true,
    val lightStyleOverride: LightStyle? = null,
)

data class ContactColorRule(
    val id: String,
    val contactQuery: String,
    val colorArgb: Long,
    val enabled: Boolean = true,
    val lightStyleOverride: LightStyle? = null,
)

data class DeviceVerificationChecks(
    val lockScreenWithoutUiPassed: Boolean = false,
    val instantDismissPassed: Boolean = false,
    val deepDozeWakePassed: Boolean = false,
    val eightHourBatteryPercent: Float? = null,
)

data class LumoraSettings(
    val masterEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val language: AppLanguage = AppLanguage.TR,
    val manualBrandOverride: DeviceBrand? = null,
    val compatibilityTier: CompatibilityTier = CompatibilityTier.DEDICATED_AMOLED,

    // Light design, position, glow/shadow & stroke
    val lightStyle: LightStyle = LightStyle.CLASSIC_DOT,
    val defaultColorArgb: Long = 0xFFFFDD00L,
    val positionXFraction: Float = 0.50f,
    val positionYFraction: Float = 0.08f,
    val sizeDp: Float = 28f,
    val brightnessFraction: Float = 0.55f,
    val glowIntensity: Float = 0.65f,
    val glowSpread: Float = 2.2f,
    val strokeWidthDp: Float = 6f,
    val edgeCornerRadiusDp: Float = 32f,
    val blinkIntervalMs: Int = 1800,
    val animationSpeed: Float = 1.0f,
    val multiNotificationCycle: Boolean = true,

    // Charging & low battery indicators
    val showChargingLight: Boolean = false,
    val chargingColorArgb: Long = 0xFF22C55EL,
    val showLowBatteryIndicator: Boolean = false,
    val lowBatteryIndicatorColorArgb: Long = 0xFFEF4444L,

    // Filtering & per-app/per-contact rules
    val priorityFilter: NotificationPriorityFilter = NotificationPriorityFilter.DEFAULT_AND_HIGH,
    val ignoreOngoingNotifications: Boolean = true,
    val onlySelectedAppsMode: Boolean = false,
    val appRules: List<AppColorRule> = emptyList(),
    val contactRules: List<ContactColorRule> = emptyList(),

    // Battery & AMOLED screen health
    val pocketDetectionEnabled: Boolean = true,
    val faceDownDetectionEnabled: Boolean = true,
    val burnInShiftEnabled: Boolean = true,
    val burnInShiftIntervalSec: Int = 60,
    val sleepScheduleEnabled: Boolean = false,
    val sleepStartHour: Int = 23,
    val sleepStartMinute: Int = 0,
    val sleepEndHour: Int = 7,
    val sleepEndMinute: Int = 0,
    val autoTurnOffMinutes: Int = 15,
    val lowBatteryCutoffEnabled: Boolean = true,
    val lowBatteryCutoffPercent: Int = 15,

    // Telemetry & verification (strictly local)
    val totalActiveSecondsToday: Long = 0L,
    val notificationsShownToday: Int = 0,
    val verificationChecks: DeviceVerificationChecks = DeviceVerificationChecks(),
)

data class ActiveNotificationItem(
    val key: String,
    val packageName: String,
    val title: String,
    val colorArgb: Long,
    val lightStyle: LightStyle = LightStyle.CLASSIC_DOT,
    val postedAtMillis: Long,
)
