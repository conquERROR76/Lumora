package com.bykyo.lumora.core.service

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.util.Log

/**
 * Ensures Lumora's NotificationListenerService rebinds automatically after device reboot
 * or app update so notifications keep working without reopening the app.
 */
class LumoraBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED
        ) {
            Log.i("LumoraBoot", "Received $action — requesting NotificationListener rebind")
            runCatching {
                NotificationListenerService.requestRebind(
                    ComponentName(context, LumoraNotificationListenerService::class.java),
                )
            }
        }
    }
}
