package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.example.R
import com.example.model.NotificationCategory
import com.example.model.WatchNotificationItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object NotificationFeedBus {
    private const val CHANNEL_ID = "syska_sw100_alerts"
    private val _notifications = MutableStateFlow<List<WatchNotificationItem>>(emptyList())
    val notifications: StateFlow<List<WatchNotificationItem>> = _notifications.asStateFlow()

    private val _listenerConnected = MutableStateFlow(false)
    val listenerConnected: StateFlow<Boolean> = _listenerConnected.asStateFlow()

    fun setListenerConnected(connected: Boolean) {
        _listenerConnected.value = connected
    }

    fun replaceAll(items: List<WatchNotificationItem>) {
        _notifications.value = items.sortedByDescending { it.timestampMillis }
    }

    fun upsertNotification(item: WatchNotificationItem) {
        _notifications.update { current ->
            val filtered = current.filterNot { it.id == item.id }
            (listOf(item) + filtered).sortedByDescending { it.timestampMillis }.take(80)
        }
    }

    fun removeNotification(id: String) {
        _notifications.update { current -> current.filterNot { it.id == id } }
    }

    fun markAllRead() {
        _notifications.update { list -> list.map { it.copy(isRead = true) } }
    }

    fun clearAll() {
        _notifications.value = emptyList()
    }

    fun categorizePackage(packageName: String): NotificationCategory {
        val lower = packageName.lowercase()
        return when {
            lower.contains("whatsapp") -> NotificationCategory.WHATSAPP
            lower.contains("instagram") -> NotificationCategory.INSTAGRAM
            lower.contains("vending") || lower.contains("play") -> NotificationCategory.PLAY_STORE
            lower.contains("fit") || lower.contains("health") || lower.contains("syska") -> NotificationCategory.FITNESS
            else -> NotificationCategory.OTHER
        }
    }

    fun isNotificationListenerEnabled(context: Context): Boolean {
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        val cn = ComponentName(context, SyskaNotificationListenerService::class.java)
        return flat.contains(cn.flattenToString()) || flat.contains(cn.flattenToShortString())
    }

    fun postWatchTestNotification(context: Context, title: String, body: String, appSourceLabel: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Syska SW100 Watch Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Live watch notifications mirrored to Syska SW100"
            }
            nm.createNotificationChannel(channel)
        }

        val notifId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setSubText(appSourceLabel)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            nm.notify(notifId, notification)
        } catch (_: SecurityException) {
            // Handled by permission check in UI
        }

        // Also reflect directly in the watch feed if listener permission hasn't been enabled yet
        if (!isNotificationListenerEnabled(context)) {
            val category = when {
                appSourceLabel.contains("WhatsApp", true) -> NotificationCategory.WHATSAPP
                appSourceLabel.contains("Instagram", true) -> NotificationCategory.INSTAGRAM
                appSourceLabel.contains("Play", true) -> NotificationCategory.PLAY_STORE
                else -> NotificationCategory.FITNESS
            }
            upsertNotification(
                WatchNotificationItem(
                    id = "local_$notifId",
                    packageName = context.packageName,
                    appName = appSourceLabel,
                    title = title,
                    message = body,
                    timestampMillis = System.currentTimeMillis(),
                    category = category,
                    isRead = false
                )
            )
        }
    }
}
