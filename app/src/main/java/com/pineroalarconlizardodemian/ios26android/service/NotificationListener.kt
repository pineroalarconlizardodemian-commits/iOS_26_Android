
package com.pineroalarconlizardodemian.ios26android.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.os.Handler
import android.os.Looper

data class NotificationItem(
    val appName: String,
    val title: String,
    val text: String,
    val packageName: String,
    val postTime: Long
)

class NotificationListener : NotificationListenerService() {

    companion object {
        @Volatile
        var notifications: List<NotificationItem> = emptyList()
            private set

        @Volatile
        var activeInstance: NotificationListener? = null
            private set

        @Volatile
        var onNotificationsChanged:
            ((List<NotificationItem>) -> Unit)? = null
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onListenerConnected() {
        super.onListenerConnected()
        activeInstance = this
        updateNotifications()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        updateNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        updateNotifications()
    }

    fun clearAllNotifications() {
        try {
            cancelAllNotifications()
            updateNotifications()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateNotifications() {
        val updated = try {
            activeNotifications
                ?.filter { !it.isOngoing }
                ?.sortedByDescending { it.postTime }
                ?.map { sbn ->

                    val extras = sbn.notification.extras

                    val appName = try {
                        packageManager.getApplicationLabel(
                            packageManager.getApplicationInfo(
                                sbn.packageName,
                                0
                            )
                        ).toString()
                    } catch (e: Exception) {
                        sbn.packageName
                    }

                    val title = extras.getCharSequence(
                        Notification.EXTRA_TITLE
                    )?.toString() ?: appName

                    val message = (
                        extras.getCharSequence(
                            Notification.EXTRA_BIG_TEXT
                        ) ?: extras.getCharSequence(
                            Notification.EXTRA_TEXT
                        )
                    )?.toString() ?: ""

                    NotificationItem(
                        appName = appName,
                        title = title,
                        text = message,
                        packageName = sbn.packageName,
                        postTime = sbn.postTime
                    )
                } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        notifications = updated

        mainHandler.post {
            onNotificationsChanged?.invoke(updated)
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()

        if (activeInstance === this) {
            activeInstance = null
        }

        try {
            requestRebind(
                android.content.ComponentName(
                    this,
                    NotificationListener::class.java
                )
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        if (activeInstance === this) {
            activeInstance = null
            notifications = emptyList()
        }

        super.onDestroy()
    }
}
