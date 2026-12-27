package com.bykyo.lumora.core.service

import android.app.Notification
import android.content.Context
import android.os.PowerManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.bykyo.lumora.core.data.LumoraPreferencesRepository
import com.bykyo.lumora.core.display.AmoledLightActivity
import com.bykyo.lumora.core.engine.BatteryGuard
import com.bykyo.lumora.core.engine.NotificationColorResolver
import com.bykyo.lumora.core.engine.SleepScheduleEvaluator
import com.bykyo.lumora.core.model.ActiveNotificationItem
import com.bykyo.lumora.core.util.PermissionHelper
import java.util.Calendar

class LumoraNotificationListenerService : NotificationListenerService() {

    private lateinit var repository: LumoraPreferencesRepository

    override fun onCreate() {
        super.onCreate()
        repository = LumoraPreferencesRepository.getInstance(this)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        ActiveNotificationStore.setListenerConnected(true)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        ActiveNotificationStore.setListenerConnected(false)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName == packageName) return

        val settings = repository.settings.value
        if (!settings.masterEnabled) return

        val notification = sbn.notification ?: return
        if (settings.ignoreOngoingNotifications && (sbn.isOngoing || (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0)) {
            return
        }

        val importance = currentRanking?.let { rankingMap ->
            val ranking = Ranking()
            if (rankingMap.getRanking(sbn.key, ranking)) ranking.importance else 3
        } ?: 3

        if (!NotificationColorResolver.passesPriorityFilter(settings.priorityFilter, importance)) {
            return
        }

        val extras = notification.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val resolvedColor = NotificationColorResolver.resolveColorOrNull(
            settings = settings,
            packageName = sbn.packageName,
            titleOrSender = title,
        ) ?: return

        ActiveNotificationStore.upsert(
            ActiveNotificationItem(
                key = sbn.key,
                packageName = sbn.packageName,
                title = title.ifBlank { sbn.packageName },
                colorArgb = resolvedColor,
                postedAtMillis = sbn.postTime,
            ),
        )

        if (!shouldTriggerAmoledLight(settings)) return

        repository.recordActiveSession(durationSeconds = 0L, shownNotificationDelta = 1)
        runCatching {
            startActivity(AmoledLightActivity.createLaunchIntent(this, previewMode = false))
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null) return
        ActiveNotificationStore.remove(sbn.key)
    }

    private fun shouldTriggerAmoledLight(settings: com.bykyo.lumora.core.model.LumoraSettings): Boolean {
        val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isScreenInteractive = powerManager?.isInteractive ?: true
        if (isScreenInteractive) {
            // Only show AMOLED notification light when screen is off / locked
            return false
        }

        val now = Calendar.getInstance()
        val inSleep = SleepScheduleEvaluator.isWithinSleepSchedule(
            enabled = settings.sleepScheduleEnabled,
            startHour = settings.sleepStartHour,
            startMinute = settings.sleepStartMinute,
            endHour = settings.sleepEndHour,
            endMinute = settings.sleepEndMinute,
            currentHour = now.get(Calendar.HOUR_OF_DAY),
            currentMinute = now.get(Calendar.MINUTE),
        )
        if (inSleep) return false

        val (batteryPct, isCharging) = PermissionHelper.readBatteryState(this)
        if (BatteryGuard.shouldSuppressForLowBattery(
                cutoffEnabled = settings.lowBatteryCutoffEnabled,
                cutoffPercent = settings.lowBatteryCutoffPercent,
                currentBatteryPercent = batteryPct,
                isCharging = isCharging,
            )
        ) {
            return false
        }

        return true
    }
}
