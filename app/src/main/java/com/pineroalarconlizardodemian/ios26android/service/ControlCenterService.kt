
package com.pineroalarconlizardodemian.ios26android.service

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class ControlCenterService : Service() {

    private lateinit var windowManager: WindowManager
    private var controlPanel: LinearLayout? = null

    companion object {
        const val ACTION_SHOW =
            "com.pineroalarconlizardodemian.ios26android.CONTROL_SHOW"

        const val ACTION_HIDE =
            "com.pineroalarconlizardodemian.ios26android.CONTROL_HIDE"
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
            ACTION_SHOW -> showControlCenter()
            ACTION_HIDE -> hideControlCenter()
        }

        return START_NOT_STICKY
    }

    private fun showControlCenter() {
        if (controlPanel != null) return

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

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 28, 24, 28)

            background = GradientDrawable().apply {
                setColor(Color.rgb(24, 27, 38))
                cornerRadius = 48f
                setStroke(2, Color.rgb(90, 95, 115))
            }
        }

        val title = TextView(this).apply {
            text = "Centro de control"
            textSize = 21f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        panel.addView(title)

        addControlButton(panel, "Wi-Fi")
        addControlButton(panel, "Bluetooth")
        addControlButton(panel, "Modo avión")
        addControlButton(panel, "Ahorro de energía")
        addControlButton(panel, "Linterna")

        val closeButton = Button(this).apply {
            text = "Cerrar"
            setOnClickListener {
                hideControlCenter()
                stopSelf()
            }
        }

        panel.addView(closeButton)

        val params = WindowManager.LayoutParams(
            (resources.displayMetrics.widthPixels * 0.90f).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        controlPanel = panel
        windowManager.addView(panel, params)
    }

    private fun addControlButton(
        panel: LinearLayout,
        name: String
    ) {
        val button = Button(this).apply {
            text = name
            setOnClickListener {
                Toast.makeText(
                    this@ControlCenterService,
                    "$name: control visual de demostración",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        panel.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                58
            )
        )
    }

    private fun hideControlCenter() {
        controlPanel?.let {
            if (it.isAttachedToWindow) {
                windowManager.removeView(it)
            }
        }
        controlPanel = null
    }

    override fun onDestroy() {
        hideControlCenter()
        super.onDestroy()
    }
}
