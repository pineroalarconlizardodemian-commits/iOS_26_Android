
package com.pineroalarcondemian.ios26android.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.pineroalarcondemian.ios26android.MainActivity
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LockScreenActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())

    private lateinit var clockText: TextView
    private lateinit var dateText: TextView

    private var firstCode = ""
    private var mode = "UNLOCK"

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout

    private val preferences by lazy {
        getSharedPreferences("lock_screen_private", Context.MODE_PRIVATE)
    }

    private val clockUpdater = object : Runnable {
        override fun run() {
            updateClock()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 65, 28, 30)

            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(25, 35, 65),
                    Color.rgb(10, 15, 35),
                    Color.BLACK
                )
            )
        }

        dateText = TextView(this).apply {
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        clockText = TextView(this).apply {
            textSize = 82f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.create(
                "sans-serif-light",
                Typeface.NORMAL
            )
        }

        val glassCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(25, 20, 25, 20)

            background = GradientDrawable().apply {
                setColor(Color.argb(55, 255, 255, 255))
                cornerRadius = 35f
                setStroke(1, Color.argb(100, 255, 255, 255))
            }
        }

        glassCard.addView(dateText)
        glassCard.addView(clockText)

        root.addView(
            glassCard,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        root.addView(
            content,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)

        updateClock()
        showPinScreen()
    }

    private fun updateClock() {
        val now = Date()

        clockText.text =
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)

        dateText.text =
            SimpleDateFormat(
                "EEEE, d 'de' MMMM",
                Locale("es", "MX")
            ).format(now).replaceFirstChar { it.uppercase() }
    }

    private fun showPinScreen() {
        content.removeAllViews()

        val savedHash = preferences.getString("pin_hash", null)

        mode = when {
            savedHash == null -> "CREATE"
            else -> "UNLOCK"
        }

        val title = when (mode) {
            "CREATE" -> "Crea tu código"
            "CONFIRM" -> "Confirma tu código"
            else -> "Introduce tu código"
        }

        val subtitle = TextView(this).apply {
            text = title
            textSize = 23f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val pinInput = EditText(this).apply {
            hint = "••••••"
            textSize = 30f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
            filters = arrayOf(
                android.text.InputFilter.LengthFilter(6)
            )
            background = GradientDrawable().apply {
                setColor(Color.argb(45, 255, 255, 255))
                cornerRadius = 20f
                setStroke(1, Color.argb(100, 255, 255, 255))
            }
            setPadding(15, 15, 15, 15)
        }

        val message = TextView(this).apply {
            text = "Introduce 6 dígitos"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val confirmButton = Button(this).apply {
            text = "Confirmar"
            textSize = 16f
            isAllCaps = false
        }

        confirmButton.setOnClickListener {
            val pin = pinInput.text.toString()

            if (pin.length != 6 || !pin.all { it.isDigit() }) {
                message.text = "El código debe tener 6 dígitos"
                return@setOnClickListener
            }

            when (mode) {
                "CREATE" -> {
                    firstCode = pin
                    mode = "CONFIRM"
                    showPinScreen()
                }

                "CONFIRM" -> {
                    if (pin == firstCode) {
                        savePin(pin)
                        unlock()
                    } else {
                        firstCode = ""
                        mode = "CREATE"
                        showPinScreen()
                        showMessage("Los códigos no coinciden")
                    }
                }

                "UNLOCK" -> {
                    val storedSalt = preferences.getString("pin_salt", null)
                    val storedHash = preferences.getString("pin_hash", null)

                    if (storedSalt != null && storedHash != null &&
                        hashPin(pin, storedSalt) == storedHash
                    ) {
                        unlock()
                    } else {
                        message.text = "Código incorrecto. Inténtalo de nuevo."
                        pinInput.text.clear()
                    }
                }
            }
        }

        content.addView(
            subtitle,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                65
            )
        )

        content.addView(
            pinInput,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                65
            )
        )

        content.addView(
            message,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                45
            )
        )

        content.addView(
            confirmButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                55
            )
        )
    }

    private fun showMessage(text: String) {
        if (content.childCount > 2) {
            (content.getChildAt(2) as? TextView)?.text = text
        }
    }

    private fun savePin(pin: String) {
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)

        val salt = saltBytes.joinToString("") {
            "%02x".format(it)
        }

        val hash = hashPin(pin, salt)

        preferences.edit()
            .putString("pin_salt", salt)
            .putString("pin_hash", hash)
            .apply()
    }

    private fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val result = digest.digest("$salt:$pin".toByteArray())

        return result.joinToString("") {
            "%02x".format(it)
        }
    }

    private fun unlock() {
        startActivity(
            Intent(this, MainActivity::class.java)
        )
        finish()
    }

    override fun onResume() {
        super.onResume()
        handler.post(clockUpdater)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(clockUpdater)
    }
}
