package com.example.service

import android.app.Notification
import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.model.WatchNotificationItem

class SyskaNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationFeedBus.setListenerConnected(true)
        runCatching {
            val active = activeNotifications?.mapNotNull { toWatchItem(it) } ?: emptyList()
            NotificationFeedBus.replaceAll(active)
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationFeedBus.setListenerConnected(false)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        toWatchItem(sbn)?.let { NotificationFeedBus.upsertNotification(it) }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn ?: return
        NotificationFeedBus.removeNotification(sbn.key)
    }

    private fun toWatchItem(sbn: StatusBarNotification): WatchNotificationItem? {
        val notification = sbn.notification ?: return null
        val extras = notification.extras ?: return null
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()

        if (title.isEmpty() && text.isEmpty()) return null

        val pkg = sbn.packageName.orEmpty()
        val appLabel = resolveAppLabel(pkg)
        return WatchNotificationItem(
            id = sbn.key,
            packageName = pkg,
            appName = appLabel,
            title = title.ifEmpty { appLabel },
            message = text.ifEmpty { "New notification" },
            timestampMillis = sbn.postTime,
            category = NotificationFeedBus.categorizePackage(pkg),
            isRead = false
        )
    }

    private fun resolveAppLabel(packageName: String): String {
        return try {
            val ai = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(ai).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }
}
