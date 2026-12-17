package com.example.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.model.LiveNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object NotificationFeedBridge {
    private val _notifications = MutableStateFlow<List<LiveNotification>>(emptyList())
    val notifications: StateFlow<List<LiveNotification>> = _notifications.asStateFlow()

    private val _isListenerConnected = MutableStateFlow(false)
    val isListenerConnected: StateFlow<Boolean> = _isListenerConnected.asStateFlow()

    private val dismissedKeys = mutableSetOf<String>()

    fun setConnected(connected: Boolean) {
        _isListenerConnected.value = connected
    }

    fun updateAll(items: List<LiveNotification>) {
        _notifications.value = items.filterNot { it.key in dismissedKeys }
            .sortedByDescending { it.timestampMillis }
    }

    fun addOrUpdate(item: LiveNotification) {
        dismissedKeys.remove(item.key)
        val current = _notifications.value.filterNot { it.key == item.key }.toMutableList()
        current.add(0, item)
        _notifications.value = current.sortedByDescending { it.timestampMillis }.take(25)
    }

    fun removeByKey(key: String) {
        _notifications.value = _notifications.value.filterNot { it.key == key }
    }

    fun dismissFromLockScreen(key: String) {
        dismissedKeys.add(key)
        _notifications.value = _notifications.value.filterNot { it.key == key }
    }

    fun isNotificationAccessEnabled(context: Context): Boolean {
        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        val flat = ComponentName(context, GlassNotificationListenerService::class.java).flattenToString()
        return enabledListeners.contains(flat)
    }

    fun openNotificationListenerSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}

class GlassNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationFeedBridge.setConnected(true)
        refreshActiveNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationFeedBridge.setConnected(false)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val converted = sbn.toLiveNotification(applicationContext) ?: return
        NotificationFeedBridge.addOrUpdate(converted)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn ?: return
        NotificationFeedBridge.removeByKey(sbn.key)
    }

    private fun refreshActiveNotifications() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        val mapped = active.mapNotNull { it.toLiveNotification(applicationContext) }
        NotificationFeedBridge.updateAll(mapped)
    }

    private fun StatusBarNotification.toLiveNotification(context: Context): LiveNotification? {
        val extras = notification.extras ?: return null
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        if (title.isBlank() && text.isBlank()) return null

        val appLabel = runCatching {
            val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
            context.packageManager.getApplicationLabel(appInfo).toString()
        }.getOrElse { packageName.substringAfterLast('.') }

        return LiveNotification(
            key = key,
            packageName = packageName,
            appName = appLabel,
            title = title.ifBlank { appLabel },
            text = text,
            timestampMillis = postTime,
            isOngoing = isOngoing
        )
    }
}
