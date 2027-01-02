package com.bykyo.lumora.core.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import android.view.Display
import androidx.core.app.NotificationCompat
import com.bykyo.lumora.core.data.LumoraPreferencesRepository
import com.bykyo.lumora.core.display.AmoledLightActivity
import com.bykyo.lumora.core.display.BlackCurtainOverlay
import com.bykyo.lumora.core.engine.BatteryGuard
import com.bykyo.lumora.core.engine.NotificationColorResolver
import com.bykyo.lumora.core.engine.SleepScheduleEvaluator
import com.bykyo.lumora.core.model.ActiveNotificationItem
import com.bykyo.lumora.core.model.LumoraSettings
import com.bykyo.lumora.core.util.PermissionHelper
import java.util.Calendar

class LumoraNotificationListenerService : NotificationListenerService() {

    private lateinit var repository: LumoraPreferencesRepository
    private val mainHandler = Handler(Looper.getMainLooper())
    private var screenOffReceiverRegistered = false

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != Intent.ACTION_SCREEN_OFF) return
            val settings = repository.settings.value
            if (!settings.masterEnabled) return

            // If unread notifications still exist when the user locks the screen again,
            // re-display the AMOLED light after a short settle delay (after OEM lock transition).
            mainHandler.removeCallbacks(retriggerOnScreenOffRunnable)
            if (ActiveNotificationStore.activeNotifications.value.isNotEmpty()) {
                Log.i(TAG, "Screen turned off with ${ActiveNotificationStore.activeNotifications.value.size} unread notifications; scheduling AMOLED re-show")
                mainHandler.postDelayed(retriggerOnScreenOffRunnable, 350L)
            }
        }
    }

    private val retriggerOnScreenOffRunnable = Runnable {
        val settings = repository.settings.value
        if (!settings.masterEnabled) return@Runnable
        if (ActiveNotificationStore.activeNotifications.value.isEmpty()) return@Runnable
        if (shouldTriggerAmoledLight(settings)) {
            launchAmoledLightOverlay()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        return START_STICKY
    }

    override fun onCreate() {
        super.onCreate()
        repository = LumoraPreferencesRepository.getInstance(this)
        ensureTriggerChannel()
        registerScreenOffReceiver()
        Log.i(TAG, "LumoraNotificationListenerService created")
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(retriggerOnScreenOffRunnable)
        unregisterScreenOffReceiver()
        super.onDestroy()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        ActiveNotificationStore.setListenerConnected(true)
        syncExistingNotifications()
        Log.i(TAG, "NotificationListener connected (synced=${ActiveNotificationStore.activeNotifications.value.size})")
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        ActiveNotificationStore.setListenerConnected(false)
        Log.w(TAG, "NotificationListener disconnected; requesting rebind")
        runCatching {
            requestRebind(ComponentName(this, LumoraNotificationListenerService::class.java))
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        Log.i(TAG, "Task removed from Recents; keeping listener bound")
        runCatching {
            requestRebind(ComponentName(this, LumoraNotificationListenerService::class.java))
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName == packageName) return

        val settings = repository.settings.value
        if (!settings.masterEnabled) {
            Log.d(TAG, "Ignored notification: masterEnabled=false")
            return
        }

        val item = convertToActiveItemOrNull(sbn, settings) ?: return
        ActiveNotificationStore.upsert(item)

        if (!shouldTriggerAmoledLight(settings)) return

        repository.recordActiveSession(durationSeconds = 0L, shownNotificationDelta = 1)
        launchAmoledLightOverlay()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName == packageName) return
        val becameEmpty = ActiveNotificationStore.remove(sbn.key)
        if (becameEmpty) {
            mainHandler.removeCallbacks(retriggerOnScreenOffRunnable)
        }
        Log.i(TAG, "Notification removed: pkg=${sbn.packageName}, queueEmpty=$becameEmpty")
    }

    private fun syncExistingNotifications() {
        val settings = repository.settings.value
        val existing = runCatching { activeNotifications?.toList().orEmpty() }.getOrDefault(emptyList())
        existing.forEach { sbn ->
            if (sbn.packageName != packageName) {
                convertToActiveItemOrNull(sbn, settings)?.let { ActiveNotificationStore.upsert(it) }
            }
        }
    }

    private fun convertToActiveItemOrNull(
        sbn: StatusBarNotification,
        settings: LumoraSettings,
    ): ActiveNotificationItem? {
        val notification = sbn.notification ?: return null
        if (settings.ignoreOngoingNotifications &&
            (sbn.isOngoing || (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0)
        ) {
            return null
        }

        val importance = currentRanking?.let { rankingMap ->
            val ranking = Ranking()
            if (rankingMap.getRanking(sbn.key, ranking)) ranking.importance else 3
        } ?: 3

        if (!NotificationColorResolver.passesPriorityFilter(settings.priorityFilter, importance)) {
            Log.d(TAG, "Filtered out by priority: pkg=${sbn.packageName} importance=$importance")
            return null
        }

        val extras = notification.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val resolved = NotificationColorResolver.resolveAppearanceOrNull(
            settings = settings,
            packageName = sbn.packageName,
            titleOrSender = title,
        ) ?: return null

        return ActiveNotificationItem(
            key = sbn.key,
            packageName = sbn.packageName,
            title = title.ifBlank { sbn.packageName },
            colorArgb = resolved.colorArgb,
            lightStyle = resolved.lightStyle,
            postedAtMillis = sbn.postTime,
        )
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
        val canDrawOverlays = PermissionHelper.canDrawOverlays(this)

        // Attach a synchronous pure-black overlay BEFORE waking the screen so the OEM lock screen
        // wallpaper/clock never flashes during Activity/Compose startup.
        if (canDrawOverlays) {
            BlackCurtainOverlay.show(this)
        }

        // Keep only the CPU awake while launching AmoledLightActivity; let the Activity itself
        // turn the screen on (android:turnScreenOn + setTurnScreenOn) once its black window is ready.
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        val cpuWakeLock = pm?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "Lumora:AmoledLaunch",
        )
        runCatching { cpuWakeLock?.acquire(2500L) }

        val launchedDirect = runCatching {
            startActivity(intent)
            true
        }.onFailure { e ->
            Log.w(TAG, "Direct startActivity failed: ${e.message}")
        }.getOrDefault(false)

        Log.i(TAG, "launchAmoledLightOverlay direct=$launchedDirect canDrawOverlays=$canDrawOverlays")

        if (!launchedDirect || !canDrawOverlays) {
            if (PermissionHelper.canUseFullScreenFallback(this)) {
                postFullScreenFallback(intent)
            } else {
                Log.w(TAG, "Light needs the display-over-other-apps permission in this build")
            }
        }
    }

    private fun postFullScreenFallback(activityIntent: Intent) {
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
            .setTimeoutAfter(1500L)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .build()

        runCatching {
            nm.notify(TRIGGER_NOTIF_ID, notification)
        }.onFailure { e ->
            Log.w(TAG, "FullScreenIntent fallback failed: ${e.message}")
        }
    }

    private fun registerScreenOffReceiver() {
        if (screenOffReceiverRegistered) return
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenOffReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(screenOffReceiver, filter)
        }
        screenOffReceiverRegistered = true
    }

    private fun unregisterScreenOffReceiver() {
        if (!screenOffReceiverRegistered) return
        runCatching { unregisterReceiver(screenOffReceiver) }
        screenOffReceiverRegistered = false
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
