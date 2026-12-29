package com.bykyo.lumora.core.display

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bykyo.lumora.core.data.LumoraPreferencesRepository
import com.bykyo.lumora.core.sensor.PocketAndFaceDownMonitor
import com.bykyo.lumora.core.service.ActiveNotificationStore
import com.bykyo.lumora.deviceprofiles.CompatibilityTier
import kotlinx.coroutines.delay

/**
 * Full-screen pure black (#000000) AMOLED notification light activity.
 * Displays over the lock screen without unlocking the device, respects proximity/face-down
 * sensors, auto-dismisses when notifications are cleared or timeout elapses, and supports
 * double-tap to close.
 */
class AmoledLightActivity : ComponentActivity() {

    private lateinit var repository: LumoraPreferencesRepository
    private lateinit var sensorMonitor: PocketAndFaceDownMonitor
    private var sessionStartMillis: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        disableTransitions()
        super.onCreate(savedInstanceState)
        // Clear any temporary full-screen trigger notification immediately so it never lingers on AOD
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
        nm?.cancel(7701)
        window.setBackgroundDrawable(ColorDrawable(Color.BLACK))

        repository = LumoraPreferencesRepository.getInstance(this)
        sensorMonitor = PocketAndFaceDownMonitor(this)
        sessionStartMillis = System.currentTimeMillis()

        val isPreviewMode = intent.getBooleanExtra(EXTRA_PREVIEW_MODE, false)
        val previewColor = intent.getLongExtra(EXTRA_PREVIEW_COLOR, -1L)

        configureLockScreenWindow()

        val currentSettings = repository.settings.value
        if (!isPreviewMode) {
            sensorMonitor.start(
                enableProximity = currentSettings.pocketDetectionEnabled,
                enableFaceDown = currentSettings.faceDownDetectionEnabled,
            )
        }

        setContent {
            val settings by repository.settings.collectAsStateWithLifecycle()
            val activeItems by ActiveNotificationStore.activeNotifications.collectAsStateWithLifecycle()
            val sensorState by sensorMonitor.state.collectAsStateWithLifecycle()

            // Remove the pre-wake pure-black curtain once our Compose frame is on screen
            LaunchedEffect(Unit) {
                window.decorView.postDelayed({ BlackCurtainOverlay.dismiss(this@AmoledLightActivity) }, 120L)
            }

            LaunchedEffect(Unit) {
                if (!isPreviewMode) {
                    ActiveNotificationStore.dismissOverlayEvents.collect {
                        finishSafely()
                    }
                }
            }

            // Auto turn-off timeout (or short burst for Tier 3 Universal Compatibility)
            LaunchedEffect(settings.autoTurnOffMinutes, settings.compatibilityTier, isPreviewMode) {
                if (!isPreviewMode) {
                    val timeoutMs = when (settings.compatibilityTier) {
                        CompatibilityTier.UNIVERSAL_COMPATIBILITY -> 10_000L
                        else -> settings.autoTurnOffMinutes.coerceIn(1, 120) * 60_000L
                    }
                    delay(timeoutMs)
                    finishSafely()
                }
            }

            // Apply low screen brightness tailored to user preference
            LaunchedEffect(settings.brightnessFraction) {
                val lp = window.attributes
                lp.screenBrightness = (0.04f + settings.brightnessFraction * 0.46f).coerceIn(0.04f, 0.65f)
                window.attributes = lp
            }

            val suppressed = !isPreviewMode && sensorState.shouldSuppress(
                pocketEnabled = settings.pocketDetectionEnabled,
                faceDownEnabled = settings.faceDownDetectionEnabled,
            )

            val renderItems = when {
                isPreviewMode && previewColor != -1L -> listOf(LightRenderItem(previewColor, settings.lightStyle))
                isPreviewMode -> listOf(
                    LightRenderItem(settings.defaultColorArgb, settings.lightStyle),
                    LightRenderItem(0xFF38BDF8L, settings.lightStyle),
                    LightRenderItem(0xFF22C55EL, settings.lightStyle),
                )
                activeItems.isNotEmpty() -> activeItems
                    .map { LightRenderItem(it.colorArgb, it.lightStyle) }
                    .distinct()
                else -> listOf(LightRenderItem(settings.defaultColorArgb, settings.lightStyle))
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = { finishSafely() },
                            onTap = { if (isPreviewMode) finishSafely() },
                        )
                    },
            ) {
                if (!suppressed) {
                    AmoledLightCanvas(
                        settings = settings,
                        renderItems = renderItems,
                        enableBurnInShift = !isPreviewMode && settings.burnInShiftEnabled,
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        BlackCurtainOverlay.dismiss(this)
        sensorMonitor.stop()
        val isPreviewMode = intent.getBooleanExtra(EXTRA_PREVIEW_MODE, false)
        if (!isPreviewMode && sessionStartMillis > 0L) {
            val elapsedSec = ((System.currentTimeMillis() - sessionStartMillis) / 1000L).coerceAtLeast(0L)
            repository.recordActiveSession(durationSeconds = elapsedSec)
        }
        super.onDestroy()
    }

    private fun finishSafely() {
        if (!isFinishing) {
            finish()
            disableTransitions()
        }
    }

    private fun disableTransitions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }

    private fun configureLockScreenWindow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    companion object {
        const val EXTRA_PREVIEW_MODE = "extra_preview_mode"
        const val EXTRA_PREVIEW_COLOR = "extra_preview_color"

        fun createLaunchIntent(
            context: Context,
            previewMode: Boolean = false,
            previewColorArgb: Long? = null,
        ): Intent = Intent(context, AmoledLightActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION,
            )
            putExtra(EXTRA_PREVIEW_MODE, previewMode)
            if (previewColorArgb != null) {
                putExtra(EXTRA_PREVIEW_COLOR, previewColorArgb)
            }
        }
    }
}
