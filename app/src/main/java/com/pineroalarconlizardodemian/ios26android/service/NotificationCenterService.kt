
package com.pineroalarconlizardodemian.ios26android.service

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast
import com.pineroalarconlizardodemian.ios26android.ui.NotificationCenterView

class NotificationCenterService : Service() {

    private lateinit var windowManager: WindowManager
    private var notificationView: NotificationCenterView? = null

    companion object {
        const val ACTION_SHOW =
            "com.pineroalarconlizardodemian.ios26android.NOTIFICATIONS_SHOW"

        const val ACTION_HIDE =
            "com.pineroalarconlizardodemian.ios26android.NOTIFICATIONS_HIDE"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        when (intent?.action) {
            ACTION_SHOW -> showNotifications()
            ACTION_HIDE -> hideNotifications()
        }
        return START_NOT_STICKY
    }

    private fun showNotifications() {
        if (notificationView != null) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            !Settings.canDrawOverlays(this)
        ) {
            Toast.makeText(
                this,
                "Activa el permiso de ventanas flotantes",
                Toast.LENGTH_SHORT
            ).show()
            stopSelf()
            return
        }

        val view = NotificationCenterView(this)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }

        notificationView = view

        try {
            windowManager.addView(view, params)
        } catch (e: Exception) {
            notificationView = null
            stopSelf()
        }
    }

    private fun hideNotifications() {
        notificationView?.let {
            if (it.isAttachedToWindow) {
                windowManager.removeView(it)
            }
        }
        notificationView = null
        stopSelf()
    }

    override fun onDestroy() {
        hideNotifications()
        super.onDestroy()
    }
}
