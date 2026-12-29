package com.bykyo.lumora.core.display

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.bykyo.lumora.core.util.PermissionHelper

/**
 * Instant pure-black (#000000) TYPE_APPLICATION_OVERLAY curtain placed over the lock screen
 * BEFORE [AmoledLightActivity] wakes the display.
 *
 * Because WindowManager.addView is synchronous on the main thread (no Activity/Compose startup
 * latency), it prevents the OEM lock screen wallpaper/clock from flashing for 200-500 ms before
 * [AmoledLightActivity] renders its first frame.
 *
 * Always auto-dismisses after a short safety timeout so the screen can never remain stuck black.
 */
object BlackCurtainOverlay {

    private const val TAG = "LumoraCurtain"
    private const val SAFETY_TIMEOUT_MS = 1800L

    private val mainHandler = Handler(Looper.getMainLooper())
    private var curtainView: View? = null
    private var appContext: Context? = null

    private val safetyDismissRunnable = Runnable {
        appContext?.let { dismissInternal(it) }
    }

    fun show(context: Context) {
        val appCtx = context.applicationContext
        if (!PermissionHelper.canDrawOverlays(appCtx)) return

        val action = Runnable { showInternal(appCtx) }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action.run()
        } else {
            mainHandler.post(action)
        }
    }

    fun dismiss(context: Context) {
        val appCtx = context.applicationContext
        val action = Runnable { dismissInternal(appCtx) }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action.run()
        } else {
            mainHandler.post(action)
        }
    }

    private fun showInternal(context: Context) {
        appContext = context
        mainHandler.removeCallbacks(safetyDismissRunnable)

        if (curtainView != null) {
            mainHandler.postDelayed(safetyDismissRunnable, SAFETY_TIMEOUT_MS)
            return
        }

        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return
        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY
        }

        @Suppress("DEPRECATION")
        val flags = WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            WindowManager.LayoutParams.FLAG_FULLSCREEN or
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayType,
            flags,
            PixelFormat.OPAQUE,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            windowAnimations = 0
            screenBrightness = 0.04f
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        val view = View(context).apply {
            setBackgroundColor(Color.BLACK)
        }

        runCatching {
            wm.addView(view, params)
            curtainView = view
            mainHandler.postDelayed(safetyDismissRunnable, SAFETY_TIMEOUT_MS)
            Log.d(TAG, "Pure-black curtain attached")
        }.onFailure { e ->
            Log.w(TAG, "Failed to attach black curtain: ${e.message}")
        }
    }

    private fun dismissInternal(context: Context) {
        mainHandler.removeCallbacks(safetyDismissRunnable)
        val view = curtainView ?: return
        curtainView = null
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return
        runCatching {
            wm.removeViewImmediate(view)
            Log.d(TAG, "Pure-black curtain removed")
        }.onFailure { e ->
            Log.w(TAG, "Failed to remove black curtain: ${e.message}")
        }
    }
}
