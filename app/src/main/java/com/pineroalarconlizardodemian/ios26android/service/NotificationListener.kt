
package com.pineroalarconlizardodemian.ios26android.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotificationListener : NotificationListenerService() {

    companion object {
        @Volatile
        var activeInstance: NotificationListener? = null
            private set

        @Volatile
        var notifications: List<StatusBarNotification> = emptyList()
            private set
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        activeInstance = this
        updateNotifications()
    }

    override fun onNotificationPosted(
        sbn: StatusBarNotification?
    ) {
        super.onNotificationPosted(sbn)
        updateNotifications()
    }

    override fun onNotificationRemoved(
        sbn: StatusBarNotification?
    ) {
        super.onNotificationRemoved(sbn)
        updateNotifications()
    }

    private fun updateNotifications() {
        notifications = try {
            activeNotifications?.toList() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        if (activeInstance === this) {
            activeInstance = null
            notifications = emptyList()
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
