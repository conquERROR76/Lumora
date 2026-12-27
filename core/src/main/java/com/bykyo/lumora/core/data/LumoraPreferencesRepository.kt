package com.bykyo.lumora.core.data

import android.content.Context
import android.content.SharedPreferences
import com.bykyo.lumora.core.model.AppColorRule
import com.bykyo.lumora.core.model.AppLanguage
import com.bykyo.lumora.core.model.ContactColorRule
import com.bykyo.lumora.core.model.DeviceVerificationChecks
import com.bykyo.lumora.core.model.LightStyle
import com.bykyo.lumora.core.model.LumoraSettings
import com.bykyo.lumora.core.model.NotificationPriorityFilter
import com.bykyo.lumora.deviceprofiles.CompatibilityTier
import com.bykyo.lumora.deviceprofiles.DeviceBrand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class LumoraPreferencesRepository private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<LumoraSettings> = _settings.asStateFlow()

    fun update(transform: (LumoraSettings) -> LumoraSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        save(updated)
    }

    fun recordActiveSession(durationSeconds: Long, shownNotificationDelta: Int = 0) {
        if (durationSeconds <= 0L && shownNotificationDelta <= 0) return
        update { current ->
            current.copy(
                totalActiveSecondsToday = current.totalActiveSecondsToday + durationSeconds.coerceAtLeast(0L),
                notificationsShownToday = current.notificationsShownToday + shownNotificationDelta.coerceAtLeast(0),
            )
        }
    }

    private fun load(): LumoraSettings {
        val lang = AppLanguage.entries.firstOrNull { it.code == prefs.getString(KEY_LANGUAGE, "tr") }
            ?: AppLanguage.TR
        val manualBrand = prefs.getString(KEY_MANUAL_BRAND, null)?.let { id ->
            DeviceBrand.entries.firstOrNull { it.id == id }
        }
        val tier = CompatibilityTier.entries.firstOrNull {
            it.level == prefs.getInt(KEY_COMPATIBILITY_TIER, CompatibilityTier.DEDICATED_AMOLED.level)
        } ?: CompatibilityTier.DEDICATED_AMOLED
        val style = LightStyle.entries.firstOrNull {
            it.id == prefs.getString(KEY_LIGHT_STYLE, LightStyle.CLASSIC_DOT.id)
        } ?: LightStyle.CLASSIC_DOT
        val priority = NotificationPriorityFilter.entries.firstOrNull {
            it.id == prefs.getString(KEY_PRIORITY_FILTER, NotificationPriorityFilter.DEFAULT_AND_HIGH.id)
        } ?: NotificationPriorityFilter.DEFAULT_AND_HIGH

        val eightHourBattery = if (prefs.contains(KEY_VERIFY_8H_BATTERY)) {
            prefs.getFloat(KEY_VERIFY_8H_BATTERY, 0f)
        } else {
            null
        }

        return LumoraSettings(
            masterEnabled = prefs.getBoolean(KEY_MASTER_ENABLED, true),
            onboardingCompleted = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false),
            language = lang,
            manualBrandOverride = manualBrand,
            compatibilityTier = tier,
            lightStyle = style,
            defaultColorArgb = prefs.getLong(KEY_DEFAULT_COLOR, 0xFFFFDD00L),
            positionXFraction = prefs.getFloat(KEY_POS_X, 0.50f),
            positionYFraction = prefs.getFloat(KEY_POS_Y, 0.08f),
            sizeDp = prefs.getFloat(KEY_SIZE_DP, 28f),
            brightnessFraction = prefs.getFloat(KEY_BRIGHTNESS, 0.55f),
            glowIntensity = prefs.getFloat(KEY_GLOW_INTENSITY, 0.65f),
            glowSpread = prefs.getFloat(KEY_GLOW_SPREAD, 2.2f),
            strokeWidthDp = prefs.getFloat(KEY_STROKE_WIDTH_DP, 6f),
            edgeCornerRadiusDp = prefs.getFloat(KEY_EDGE_CORNER_DP, 32f),
            blinkIntervalMs = prefs.getInt(KEY_BLINK_INTERVAL_MS, 1800),
            animationSpeed = prefs.getFloat(KEY_ANIM_SPEED, 1.0f),
            multiNotificationCycle = prefs.getBoolean(KEY_MULTI_CYCLE, true),
            showChargingLight = prefs.getBoolean(KEY_SHOW_CHARGING, false),
            chargingColorArgb = prefs.getLong(KEY_CHARGING_COLOR, 0xFF22C55EL),
            showLowBatteryIndicator = prefs.getBoolean(KEY_SHOW_LOW_BATTERY, false),
            lowBatteryIndicatorColorArgb = prefs.getLong(KEY_LOW_BATTERY_COLOR, 0xFFEF4444L),
            priorityFilter = priority,
            ignoreOngoingNotifications = prefs.getBoolean(KEY_IGNORE_ONGOING, true),
            onlySelectedAppsMode = prefs.getBoolean(KEY_ONLY_SELECTED_APPS, false),
            appRules = decodeAppRules(prefs.getString(KEY_APP_RULES, null)),
            contactRules = decodeContactRules(prefs.getString(KEY_CONTACT_RULES, null)),
            pocketDetectionEnabled = prefs.getBoolean(KEY_POCKET_DETECTION, true),
            faceDownDetectionEnabled = prefs.getBoolean(KEY_FACE_DOWN_DETECTION, true),
            burnInShiftEnabled = prefs.getBoolean(KEY_BURN_IN_SHIFT, true),
            burnInShiftIntervalSec = prefs.getInt(KEY_BURN_IN_INTERVAL_SEC, 60),
            sleepScheduleEnabled = prefs.getBoolean(KEY_SLEEP_ENABLED, false),
            sleepStartHour = prefs.getInt(KEY_SLEEP_START_H, 23),
            sleepStartMinute = prefs.getInt(KEY_SLEEP_START_M, 0),
            sleepEndHour = prefs.getInt(KEY_SLEEP_END_H, 7),
            sleepEndMinute = prefs.getInt(KEY_SLEEP_END_M, 0),
            autoTurnOffMinutes = prefs.getInt(KEY_AUTO_OFF_MIN, 15),
            lowBatteryCutoffEnabled = prefs.getBoolean(KEY_LOW_BAT_CUTOFF_ENABLED, true),
            lowBatteryCutoffPercent = prefs.getInt(KEY_LOW_BAT_CUTOFF_PCT, 15),
            totalActiveSecondsToday = prefs.getLong(KEY_ACTIVE_SEC_TODAY, 0L),
            notificationsShownToday = prefs.getInt(KEY_NOTIFS_TODAY, 0),
            verificationChecks = DeviceVerificationChecks(
                lockScreenWithoutUiPassed = prefs.getBoolean(KEY_VERIFY_LOCKSCREEN, false),
                instantDismissPassed = prefs.getBoolean(KEY_VERIFY_DISMISS, false),
                deepDozeWakePassed = prefs.getBoolean(KEY_VERIFY_DOZE, false),
                eightHourBatteryPercent = eightHourBattery,
            ),
        )
    }

    private fun save(s: LumoraSettings) {
        prefs.edit().apply {
            putBoolean(KEY_MASTER_ENABLED, s.masterEnabled)
            putBoolean(KEY_ONBOARDING_COMPLETED, s.onboardingCompleted)
            putString(KEY_LANGUAGE, s.language.code)
            if (s.manualBrandOverride != null) {
                putString(KEY_MANUAL_BRAND, s.manualBrandOverride.id)
            } else {
                remove(KEY_MANUAL_BRAND)
            }
            putInt(KEY_COMPATIBILITY_TIER, s.compatibilityTier.level)
            putString(KEY_LIGHT_STYLE, s.lightStyle.id)
            putLong(KEY_DEFAULT_COLOR, s.defaultColorArgb)
            putFloat(KEY_POS_X, s.positionXFraction)
            putFloat(KEY_POS_Y, s.positionYFraction)
            putFloat(KEY_SIZE_DP, s.sizeDp)
            putFloat(KEY_BRIGHTNESS, s.brightnessFraction)
            putFloat(KEY_GLOW_INTENSITY, s.glowIntensity)
            putFloat(KEY_GLOW_SPREAD, s.glowSpread)
            putFloat(KEY_STROKE_WIDTH_DP, s.strokeWidthDp)
            putFloat(KEY_EDGE_CORNER_DP, s.edgeCornerRadiusDp)
            putInt(KEY_BLINK_INTERVAL_MS, s.blinkIntervalMs)
            putFloat(KEY_ANIM_SPEED, s.animationSpeed)
            putBoolean(KEY_MULTI_CYCLE, s.multiNotificationCycle)
            putBoolean(KEY_SHOW_CHARGING, s.showChargingLight)
            putLong(KEY_CHARGING_COLOR, s.chargingColorArgb)
            putBoolean(KEY_SHOW_LOW_BATTERY, s.showLowBatteryIndicator)
            putLong(KEY_LOW_BATTERY_COLOR, s.lowBatteryIndicatorColorArgb)
            putString(KEY_PRIORITY_FILTER, s.priorityFilter.id)
            putBoolean(KEY_IGNORE_ONGOING, s.ignoreOngoingNotifications)
            putBoolean(KEY_ONLY_SELECTED_APPS, s.onlySelectedAppsMode)
            putString(KEY_APP_RULES, encodeAppRules(s.appRules))
            putString(KEY_CONTACT_RULES, encodeContactRules(s.contactRules))
            putBoolean(KEY_POCKET_DETECTION, s.pocketDetectionEnabled)
            putBoolean(KEY_FACE_DOWN_DETECTION, s.faceDownDetectionEnabled)
            putBoolean(KEY_BURN_IN_SHIFT, s.burnInShiftEnabled)
            putInt(KEY_BURN_IN_INTERVAL_SEC, s.burnInShiftIntervalSec)
            putBoolean(KEY_SLEEP_ENABLED, s.sleepScheduleEnabled)
            putInt(KEY_SLEEP_START_H, s.sleepStartHour)
            putInt(KEY_SLEEP_START_M, s.sleepStartMinute)
            putInt(KEY_SLEEP_END_H, s.sleepEndHour)
            putInt(KEY_SLEEP_END_M, s.sleepEndMinute)
            putInt(KEY_AUTO_OFF_MIN, s.autoTurnOffMinutes)
            putBoolean(KEY_LOW_BAT_CUTOFF_ENABLED, s.lowBatteryCutoffEnabled)
            putInt(KEY_LOW_BAT_CUTOFF_PCT, s.lowBatteryCutoffPercent)
            putLong(KEY_ACTIVE_SEC_TODAY, s.totalActiveSecondsToday)
            putInt(KEY_NOTIFS_TODAY, s.notificationsShownToday)
            putBoolean(KEY_VERIFY_LOCKSCREEN, s.verificationChecks.lockScreenWithoutUiPassed)
            putBoolean(KEY_VERIFY_DISMISS, s.verificationChecks.instantDismissPassed)
            putBoolean(KEY_VERIFY_DOZE, s.verificationChecks.deepDozeWakePassed)
            if (s.verificationChecks.eightHourBatteryPercent != null) {
                putFloat(KEY_VERIFY_8H_BATTERY, s.verificationChecks.eightHourBatteryPercent)
            } else {
                remove(KEY_VERIFY_8H_BATTERY)
            }
            apply()
        }
    }

    private fun encodeAppRules(rules: List<AppColorRule>): String {
        val arr = JSONArray()
        rules.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("pkg", r.packageName)
                    put("label", r.appLabel)
                    put("color", r.colorArgb)
                    put("enabled", r.enabled)
                    if (r.lightStyleOverride != null) {
                        put("style", r.lightStyleOverride.id)
                    }
                },
            )
        }
        return arr.toString()
    }

    private fun decodeAppRules(raw: String?): List<AppColorRule> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val styleId = obj.optString("style", "")
                    val styleOverride = LightStyle.entries.firstOrNull { it.id == styleId }
                    add(
                        AppColorRule(
                            packageName = obj.getString("pkg"),
                            appLabel = obj.optString("label", obj.getString("pkg")),
                            colorArgb = obj.getLong("color"),
                            enabled = obj.optBoolean("enabled", true),
                            lightStyleOverride = styleOverride,
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeContactRules(rules: List<ContactColorRule>): String {
        val arr = JSONArray()
        rules.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("query", r.contactQuery)
                    put("color", r.colorArgb)
                    put("enabled", r.enabled)
                    if (r.lightStyleOverride != null) {
                        put("style", r.lightStyleOverride.id)
                    }
                },
            )
        }
        return arr.toString()
    }

    private fun decodeContactRules(raw: String?): List<ContactColorRule> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val styleId = obj.optString("style", "")
                    val styleOverride = LightStyle.entries.firstOrNull { it.id == styleId }
                    add(
                        ContactColorRule(
                            id = obj.getString("id"),
                            contactQuery = obj.getString("query"),
                            colorArgb = obj.getLong("color"),
                            enabled = obj.optBoolean("enabled", true),
                            lightStyleOverride = styleOverride,
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val PREFS_NAME = "lumora_settings_v1"

        private const val KEY_MASTER_ENABLED = "master_enabled"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_MANUAL_BRAND = "manual_brand"
        private const val KEY_COMPATIBILITY_TIER = "compatibility_tier"
        private const val KEY_LIGHT_STYLE = "light_style"
        private const val KEY_DEFAULT_COLOR = "default_color"
        private const val KEY_POS_X = "pos_x"
        private const val KEY_POS_Y = "pos_y"
        private const val KEY_SIZE_DP = "size_dp"
        private const val KEY_BRIGHTNESS = "brightness"
        private const val KEY_GLOW_INTENSITY = "glow_intensity"
        private const val KEY_GLOW_SPREAD = "glow_spread"
        private const val KEY_STROKE_WIDTH_DP = "stroke_width_dp"
        private const val KEY_EDGE_CORNER_DP = "edge_corner_dp"
        private const val KEY_BLINK_INTERVAL_MS = "blink_interval_ms"
        private const val KEY_ANIM_SPEED = "anim_speed"
        private const val KEY_MULTI_CYCLE = "multi_cycle"
        private const val KEY_SHOW_CHARGING = "show_charging"
        private const val KEY_CHARGING_COLOR = "charging_color"
        private const val KEY_SHOW_LOW_BATTERY = "show_low_battery"
        private const val KEY_LOW_BATTERY_COLOR = "low_battery_color"
        private const val KEY_PRIORITY_FILTER = "priority_filter"
        private const val KEY_IGNORE_ONGOING = "ignore_ongoing"
        private const val KEY_ONLY_SELECTED_APPS = "only_selected_apps"
        private const val KEY_APP_RULES = "app_rules"
        private const val KEY_CONTACT_RULES = "contact_rules"
        private const val KEY_POCKET_DETECTION = "pocket_detection"
        private const val KEY_FACE_DOWN_DETECTION = "face_down_detection"
        private const val KEY_BURN_IN_SHIFT = "burn_in_shift"
        private const val KEY_BURN_IN_INTERVAL_SEC = "burn_in_interval_sec"
        private const val KEY_SLEEP_ENABLED = "sleep_enabled"
        private const val KEY_SLEEP_START_H = "sleep_start_h"
        private const val KEY_SLEEP_START_M = "sleep_start_m"
        private const val KEY_SLEEP_END_H = "sleep_end_h"
        private const val KEY_SLEEP_END_M = "sleep_end_m"
        private const val KEY_AUTO_OFF_MIN = "auto_off_min"
        private const val KEY_LOW_BAT_CUTOFF_ENABLED = "low_bat_cutoff_enabled"
        private const val KEY_LOW_BAT_CUTOFF_PCT = "low_bat_cutoff_pct"
        private const val KEY_ACTIVE_SEC_TODAY = "active_sec_today"
        private const val KEY_NOTIFS_TODAY = "notifs_today"
        private const val KEY_VERIFY_LOCKSCREEN = "verify_lockscreen"
        private const val KEY_VERIFY_DISMISS = "verify_dismiss"
        private const val KEY_VERIFY_DOZE = "verify_doze"
        private const val KEY_VERIFY_8H_BATTERY = "verify_8h_battery"

        @Volatile
        private var instance: LumoraPreferencesRepository? = null

        fun getInstance(context: Context): LumoraPreferencesRepository {
            return instance ?: synchronized(this) {
                instance ?: LumoraPreferencesRepository(context).also { instance = it }
            }
        }
    }
}
