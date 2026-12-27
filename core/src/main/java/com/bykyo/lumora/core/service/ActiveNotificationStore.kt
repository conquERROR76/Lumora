package com.bykyo.lumora.core.service

import com.bykyo.lumora.core.model.ActiveNotificationItem
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

object ActiveNotificationStore {

    private val _activeNotifications = MutableStateFlow<List<ActiveNotificationItem>>(emptyList())
    val activeNotifications: StateFlow<List<ActiveNotificationItem>> = _activeNotifications.asStateFlow()

    private val _isListenerConnected = MutableStateFlow(false)
    val isListenerConnected: StateFlow<Boolean> = _isListenerConnected.asStateFlow()

    private val _dismissOverlayEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val dismissOverlayEvents: SharedFlow<Unit> = _dismissOverlayEvents.asSharedFlow()

    fun setListenerConnected(connected: Boolean) {
        _isListenerConnected.value = connected
    }

    fun upsert(item: ActiveNotificationItem) {
        val current = _activeNotifications.value.filterNot { it.key == item.key }
        _activeNotifications.value = listOf(item) + current
    }

    fun remove(key: String): Boolean {
        val before = _activeNotifications.value
        val after = before.filterNot { it.key == key }
        _activeNotifications.value = after
        val becameEmpty = before.isNotEmpty() && after.isEmpty()
        if (becameEmpty) {
            _dismissOverlayEvents.tryEmit(Unit)
        }
        return becameEmpty
    }

    fun clearAll() {
        _activeNotifications.value = emptyList()
        _dismissOverlayEvents.tryEmit(Unit)
    }

    fun requestDismissOverlay() {
        _dismissOverlayEvents.tryEmit(Unit)
    }
}
