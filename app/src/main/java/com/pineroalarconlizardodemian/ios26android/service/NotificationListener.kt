
package com.pineroalarconlizardodemian.ios26android.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.os.Handler
import android.os.Looper
import android.app.Notification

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
        var onNotificationsChanged: ((List<NotificationItem>) -> Unit)? = null
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onListenerConnected() {
        super.onListenerConnected()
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

    private fun updateNotifications() {
        val updated = try {
            activeNotifications
                ?.filter { !it.isOngoing }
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

                    NotificationItem(
                        appName = appName,
                        title = extras.getCharSequence(
                            Notification.EXTRA_TITLE
                        )?.toString() ?: appName,
                        text = (
                            extras.getCharSequence(
                                Notification.EXTRA_BIG_TEXT
                            ) ?: extras.getCharSequence(
                                Notification.EXTRA_TEXT
                            )
                        )?.toString() ?: "",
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
        requestRebind(
            android.content.ComponentName(
                this,
                NotificationListener::class.java
            )
        )
    }
}
