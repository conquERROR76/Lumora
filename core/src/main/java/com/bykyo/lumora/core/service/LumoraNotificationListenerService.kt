package com.bykyo.lumora.core.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.PowerManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import android.view.Display
import androidx.core.app.NotificationCompat
import com.bykyo.lumora.core.data.LumoraPreferencesRepository
import com.bykyo.lumora.core.display.AmoledLightActivity
import com.bykyo.lumora.core.engine.BatteryGuard
import com.bykyo.lumora.core.engine.NotificationColorResolver
import com.bykyo.lumora.core.engine.SleepScheduleEvaluator
import com.bykyo.lumora.core.model.ActiveNotificationItem
import com.bykyo.lumora.core.model.LumoraSettings
import com.bykyo.lumora.core.util.PermissionHelper
import java.util.Calendar

class LumoraNotificationListenerService : NotificationListenerService() {

    private lateinit var repository: LumoraPreferencesRepository

    override fun onCreate() {
        super.onCreate()
        repository = LumoraPreferencesRepository.getInstance(this)
        ensureTriggerChannel()
        Log.i(TAG, "LumoraNotificationListenerService created")
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        ActiveNotificationStore.setListenerConnected(true)
        Log.i(TAG, "NotificationListener connected")
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        ActiveNotificationStore.setListenerConnected(false)
        Log.i(TAG, "NotificationListener disconnected")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName == packageName) return

        val settings = repository.settings.value
        if (!settings.masterEnabled) {
            Log.d(TAG, "Ignored notification: masterEnabled=false")
            return
        }

        val notification = sbn.notification ?: return
        if (settings.ignoreOngoingNotifications &&
            (sbn.isOngoing || (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0)
        ) {
            return
        }

        val importance = currentRanking?.let { rankingMap ->
            val ranking = Ranking()
            if (rankingMap.getRanking(sbn.key, ranking)) ranking.importance else 3
        } ?: 3

        if (!NotificationColorResolver.passesPriorityFilter(settings.priorityFilter, importance)) {
            Log.d(TAG, "Filtered out by priority: pkg=${sbn.packageName} importance=$importance")
            return
        }

        val extras = notification.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val resolved = NotificationColorResolver.resolveAppearanceOrNull(
            settings = settings,
            packageName = sbn.packageName,
            titleOrSender = title,
        ) ?: return

        ActiveNotificationStore.upsert(
            ActiveNotificationItem(
                key = sbn.key,
                packageName = sbn.packageName,
                title = title.ifBlank { sbn.packageName },
                colorArgb = resolved.colorArgb,
                lightStyle = resolved.lightStyle,
                postedAtMillis = sbn.postTime,
            ),
        )

        if (!shouldTriggerAmoledLight(settings)) return

        repository.recordActiveSession(durationSeconds = 0L, shownNotificationDelta = 1)
        launchAmoledLightOverlay()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName == packageName) return
        val becameEmpty = ActiveNotificationStore.remove(sbn.key)
        Log.i(TAG, "Notification removed: pkg=${sbn.packageName}, queueEmpty=$becameEmpty")
    }

    private fun shouldTriggerAmoledLight(settings: LumoraSettings): Boolean {
        val displayManager = getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val displayState = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.state
        val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isScreenFullyOn = if (displayState != null) {
            displayState == Display.STATE_ON
        } else {
            powerManager?.isInteractive ?: true
        }

        if (isScreenFullyOn) {
            Log.d(TAG, "Skip AMOLED trigger: display is already STATE_ON")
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
        if (inSleep) {
            Log.d(TAG, "Skip AMOLED trigger: within sleep schedule")
            return false
        }

        val (batteryPct, isCharging) = PermissionHelper.readBatteryState(this)
        if (BatteryGuard.shouldSuppressForLowBattery(
                cutoffEnabled = settings.lowBatteryCutoffEnabled,
                cutoffPercent = settings.lowBatteryCutoffPercent,
                currentBatteryPercent = batteryPct,
                isCharging = isCharging,
            )
        ) {
            Log.d(TAG, "Skip AMOLED trigger: low battery cutoff ($batteryPct%)")
            return false
        }

        return true
    }

    private fun launchAmoledLightOverlay() {
        val intent = AmoledLightActivity.createLaunchIntent(this, previewMode = false)

        // Acquire brief wake lock to ensure screen transition completes on deep Doze wakeups
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        @Suppress("DEPRECATION")
        val wakeLock = pm?.newWakeLock(
            PowerManager.SCREEN_DIM_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "Lumora:AmoledWake",
        )
        runCatching { wakeLock?.acquire(3500L) }

        val launchedDirect = runCatching {
            startActivity(intent)
            true
        }.onFailure { e ->
            Log.w(TAG, "Direct startActivity failed: ${e.message}")
        }.getOrDefault(false)

        Log.i(TAG, "launchAmoledLightOverlay direct=$launchedDirect canDrawOverlays=${PermissionHelper.canDrawOverlays(this)}")

        // Also trigger silent full-screen intent fallback when overlay permission isn't granted
        if (!PermissionHelper.canDrawOverlays(this)) {
            postFullScreenFallback(intent)
        }
    }

    private fun postFullScreenFallback(activityIntent: android.content.Intent) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            FULLSCREEN_REQ_CODE,
            activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, TRIGGER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Lumora")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSilent(true)
            .setAutoCancel(true)
            .setTimeoutAfter(2500L)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .build()

        runCatching {
            nm.notify(TRIGGER_NOTIF_ID, notification)
        }.onFailure { e ->
            Log.w(TAG, "FullScreenIntent fallback failed: ${e.message}")
        }
    }

    private fun ensureTriggerChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                TRIGGER_CHANNEL_ID,
                "Lumora AMOLED Trigger",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_SECRET
            }
            nm.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val TAG = "LumoraNLS"
        private const val TRIGGER_CHANNEL_ID = "lumora_amoled_trigger"
        private const val TRIGGER_NOTIF_ID = 7701
        private const val FULLSCREEN_REQ_CODE = 7702
    }
}
