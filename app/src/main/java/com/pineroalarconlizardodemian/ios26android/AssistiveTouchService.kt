
package com.pineroalarconlizardodemian.ios26android

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

import com.pineroalarconlizardodemian.ios26android.service.ControlCenterService

class AssistiveTouchService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var button: TextView
    private var menu: View? = null

    private lateinit var buttonParams: WindowManager.LayoutParams

    private var startX = 0
    private var startY = 0
    private var touchX = 0f
    private var touchY = 0f

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        createFloatingButton()
    }

    private fun createFloatingButton() {

        button = TextView(this).apply {
            text = "●"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)

            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = 100f
                setStroke(2, Color.DKGRAY)
            }

            alpha = 0.85f
        }

        buttonParams = WindowManager.LayoutParams(
            58,
            58,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 300
        }

        button.setOnTouchListener { _, event ->

            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    startX = buttonParams.x
                    startY = buttonParams.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    buttonParams.x =
                        startX + (event.rawX - touchX).toInt()

                    buttonParams.y =
                        startY + (event.rawY - touchY).toInt()

                    windowManager.updateViewLayout(
                        button,
                        buttonParams
                    )
                    true
                }

                MotionEvent.ACTION_UP -> {
                    val moved =
                        kotlin.math.abs(event.rawX - touchX) > 10 ||
                        kotlin.math.abs(event.rawY - touchY) > 10

                    if (!moved) toggleMenu()
                    true
                }

                else -> false
            }
        }

        windowManager.addView(button, buttonParams)
    }

    private fun toggleMenu() {
        if (menu != null) {
            closeMenu()
        } else {
            showMenu()
        }
    }

    private fun showMenu() {

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(18, 18, 18, 18)

            background = GradientDrawable().apply {
                setColor(Color.rgb(20, 20, 24))
                cornerRadius = 35f
                setStroke(1, Color.DKGRAY)
            }
        }

        val actions = listOf(
            "⌂\nInicio",
            "▦\nApps recientes",
            "☰\nCentro de control",
            "◉\nNotificaciones",
            "♪\nVolumen",
            "✕\nCerrar menú"
        )

        actions.forEach { action ->

            val item = TextView(this).apply {
                text = action
                textSize = 15f
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setPadding(15, 12, 15, 12)

                setOnClickListener {
                    handleAction(action)
                }
            }

            panel.addView(
                item,
                LinearLayout.LayoutParams(220, 65)
            )
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        menu = panel
        windowManager.addView(panel, params)
    }

    private fun handleAction(action: String) {

        when {

            action.contains("Inicio") -> {
                closeMenu()

                val intent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }

                startActivity(intent)
            }

            action.contains("Centro de control") -> {
                closeMenu()

                try {
                    val intent = Intent(
                        this,
                        ControlCenterService::class.java
                    ).apply {
                        this.action = ControlCenterService.ACTION_SHOW
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(intent)
                    } else {
                        startService(intent)
                    }

                } catch (e: Exception) {
                    Toast.makeText(
                        this,
                        "No se pudo abrir el Centro de control",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            action.contains("Notificaciones") -> {
                closeMenu()

                Toast.makeText(
                    this,
                    "Las notificaciones se conectarán en el siguiente paso",
                    Toast.LENGTH_SHORT
                ).show()
            }

            action.contains("Volumen") -> {
                closeMenu()

                val intent = Intent(
                    Settings.ACTION_SOUND_SETTINGS
                ).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }

                startActivity(intent)
            }

            action.contains("Apps recientes") -> {
                Toast.makeText(
                    this,
                    "Para abrir recientes se necesita el servicio de accesibilidad",
                    Toast.LENGTH_LONG
                ).show()
            }

            else -> closeMenu()
        }
    }

    private fun closeMenu() {
        menu?.let {
            if (it.isAttachedToWindow) {
                windowManager.removeView(it)
            }
        }
        menu = null
    }

    override fun onDestroy() {
        closeMenu()

        if (::button.isInitialized && button.isAttachedToWindow) {
            windowManager.removeView(button)
        }

        super.onDestroy()
    }
}
