package com.bykyo.lumora.core.engine

import com.bykyo.lumora.core.model.LightStyle
import com.bykyo.lumora.core.model.LumoraSettings
import com.bykyo.lumora.core.model.NotificationPriorityFilter
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object SleepScheduleEvaluator {
    fun isWithinSleepSchedule(
        enabled: Boolean,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        currentHour: Int,
        currentMinute: Int,
    ): Boolean {
        if (!enabled) return false
        val start = startHour * 60 + startMinute
        val end = endHour * 60 + endMinute
        val now = currentHour * 60 + currentMinute
        if (start == end) return false
        return if (start < end) {
            now in start until end
        } else {
            now >= start || now < end
        }
    }
}

data class PixelOffset(val dxDp: Float, val dyDp: Float)

object BurnInProtectionEngine {
    fun computeOffset(
        enabled: Boolean,
        elapsedSeconds: Long,
        intervalSeconds: Int,
        maxRadiusDp: Float = 4f,
    ): PixelOffset {
        if (!enabled || intervalSeconds <= 0) return PixelOffset(0f, 0f)
        val step = (elapsedSeconds / intervalSeconds.toLong()) % 8L
        if (step == 0L) return PixelOffset(0f, 0f)
        val angleRad = (step.toDouble() / 8.0) * (2.0 * Math.PI)
        val dx = (cos(angleRad) * maxRadiusDp).toFloat()
        val dy = (sin(angleRad) * maxRadiusDp).toFloat()
        return PixelOffset(
            dxDp = (dx * 10f).roundToInt() / 10f,
            dyDp = (dy * 10f).roundToInt() / 10f,
        )
    }
}

object BatteryGuard {
    fun shouldSuppressForLowBattery(
        cutoffEnabled: Boolean,
        cutoffPercent: Int,
        currentBatteryPercent: Int,
        isCharging: Boolean,
    ): Boolean {
        if (!cutoffEnabled || isCharging) return false
        return currentBatteryPercent in 0..cutoffPercent
    }

    fun estimateBatteryPercentImpact(activeSeconds: Long, brightnessFraction: Float): Float {
        if (activeSeconds <= 0L) return 0f
        val hours = activeSeconds / 3600f
        val brightnessFactor = 0.4f + (brightnessFraction.coerceIn(0.05f, 1f) * 0.6f)
        return ((hours * 0.9f * brightnessFactor) * 100f).roundToInt() / 100f
    }
}

data class ResolvedNotificationAppearance(
    val colorArgb: Long,
    val lightStyle: LightStyle,
)

object NotificationColorResolver {

    fun passesPriorityFilter(
        filter: NotificationPriorityFilter,
        importance: Int,
    ): Boolean {
        return when (filter) {
            NotificationPriorityFilter.ALL -> importance >= 1
            NotificationPriorityFilter.DEFAULT_AND_HIGH -> importance >= 3
            NotificationPriorityFilter.HIGH_ONLY -> importance >= 4
        }
    }

    /**
     * Resolves both color and light style for a notification.
     * - If [LumoraSettings.onlySelectedAppsMode] is true, only apps with an enabled [AppColorRule] pass.
     * - If an app rule exists and is disabled, returns null.
     * - Contact rule color/style overrides app rule, which overrides global default.
     */
    fun resolveAppearanceOrNull(
        settings: LumoraSettings,
        packageName: String,
        titleOrSender: String,
    ): ResolvedNotificationAppearance? {
        val appRule = settings.appRules.firstOrNull { it.packageName == packageName }
        if (settings.onlySelectedAppsMode) {
            if (appRule == null || !appRule.enabled) return null
        } else {
            if (appRule != null && !appRule.enabled) return null
        }

        val normalizedTitle = titleOrSender.trim()
        val contactMatch = if (normalizedTitle.isNotEmpty()) {
            settings.contactRules.firstOrNull { rule ->
                rule.enabled &&
                    rule.contactQuery.isNotBlank() &&
                    normalizedTitle.contains(rule.contactQuery.trim(), ignoreCase = true)
            }
        } else {
            null
        }

        val finalColor = contactMatch?.colorArgb
            ?: appRule?.colorArgb
            ?: settings.defaultColorArgb

        val finalStyle = contactMatch?.lightStyleOverride
            ?: appRule?.lightStyleOverride
            ?: settings.lightStyle

        return ResolvedNotificationAppearance(
            colorArgb = finalColor,
            lightStyle = finalStyle,
        )
    }

    fun resolveColorOrNull(
        settings: LumoraSettings,
        packageName: String,
        titleOrSender: String,
    ): Long? = resolveAppearanceOrNull(settings, packageName, titleOrSender)?.colorArgb
}
