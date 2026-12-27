package com.bykyo.lumora.core.engine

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
            // Spans midnight (e.g., 23:00 -> 07:00)
            now >= start || now < end
        }
    }
}

data class PixelOffset(val dxDp: Float, val dyDp: Float)

object BurnInProtectionEngine {
    /**
     * Produces a deterministic micro-shift within [maxRadiusDp] based on elapsed seconds,
     * distributing AMOLED pixel wear without noticeable visual drift.
     */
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

    /**
     * Rough local estimate of battery impact based on active AMOLED seconds.
     * Note: Always marked as an estimate; real physical 8-hour measurement is tracked separately.
     */
    fun estimateBatteryPercentImpact(activeSeconds: Long, brightnessFraction: Float): Float {
        if (activeSeconds <= 0L) return 0f
        val hours = activeSeconds / 3600f
        val brightnessFactor = 0.4f + (brightnessFraction.coerceIn(0.05f, 1f) * 0.6f)
        // Conservative ~0.9%/hr baseline for Dedicated AMOLED mode on modern panels
        return ((hours * 0.9f * brightnessFactor) * 100f).roundToInt() / 100f
    }
}

object NotificationColorResolver {

    fun passesPriorityFilter(
        filter: NotificationPriorityFilter,
        importance: Int,
    ): Boolean {
        // NotificationManager.IMPORTANCE_LOW = 2, DEFAULT = 3, HIGH = 4
        return when (filter) {
            NotificationPriorityFilter.ALL -> importance >= 1
            NotificationPriorityFilter.DEFAULT_AND_HIGH -> importance >= 3
            NotificationPriorityFilter.HIGH_ONLY -> importance >= 4
        }
    }

    /**
     * Resolves notification color in precedence order:
     * 1. Enabled matching contact rule (case-insensitive substring match on title/sender)
     * 2. Matching app rule (returns null if app is explicitly disabled)
     * 3. Default Lumora color
     */
    fun resolveColorOrNull(
        settings: LumoraSettings,
        packageName: String,
        titleOrSender: String,
    ): Long? {
        val appRule = settings.appRules.firstOrNull { it.packageName == packageName }
        if (appRule != null && !appRule.enabled) {
            return null
        }

        val normalizedTitle = titleOrSender.trim()
        if (normalizedTitle.isNotEmpty()) {
            val contactMatch = settings.contactRules.firstOrNull { rule ->
                rule.enabled &&
                    rule.contactQuery.isNotBlank() &&
                    normalizedTitle.contains(rule.contactQuery.trim(), ignoreCase = true)
            }
            if (contactMatch != null) {
                return contactMatch.colorArgb
            }
        }

        return appRule?.colorArgb ?: settings.defaultColorArgb
    }
}
