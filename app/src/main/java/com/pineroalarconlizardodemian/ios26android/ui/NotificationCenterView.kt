
package com.pineroalarcondemian.ios26android.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotificationCenterView(context: Context) : FrameLayout(context) {

    private val white = Color.WHITE
    private lateinit var notificationsList: LinearLayout
    private lateinit var emptyMessage: TextView

    init {
        setBackgroundColor(Color.argb(145, 0, 0, 0))

        val glass = LiquidGlassView(
            context = context,
            blurRadius = 20f,
            glassOpacity = 75,
            cornerRadius = 35f
        )

        addView(
            glass,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            ).apply {
                setMargins(dp(12), dp(35), dp(12), dp(25))
            }
        )

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(15))
        }

        glass.addView(
            content,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
        )

        // Encabezado

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(context).apply {
            text = "Notificaciones"
            textSize = 23f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        }

        val closeButton = createSmallButton("✕")

        closeButton.setOnClickListener {
            visibility = View.GONE
        }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, dp(45), 1f)
        )

        header.addView(
            closeButton,
            LinearLayout.LayoutParams(dp(42), dp(42))
        )

        content.addView(header)

        // Reloj y fecha

        val clock = TextView(context).apply {
            text = SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            ).format(Date())

            textSize = 55f
            setTextColor(white)
            typeface = Typeface.create(
                "sans-serif-light",
                Typeface.NORMAL
            )
            gravity = Gravity.CENTER
        }

        val date = TextView(context).apply {
            text = SimpleDateFormat(
                "EEEE, d 'de' MMMM",
                Locale("es", "MX")
            ).format(Date()).replaceFirstChar {
                it.uppercase()
            }

            textSize = 16f
            setTextColor(white)
            gravity = Gravity.CENTER
        }

        content.addView(clock)

        content.addView(
            date,
            LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dp(35)
            )
        )

        // Encabezado de avisos

        val notificationHeader = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val notificationTitle = TextView(context).apply {
            text = "Notificaciones recientes"
            textSize = 17f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        }

        val clearButton = TextView(context).apply {
            text = "Borrar"
            textSize = 14f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(7), dp(12), dp(7))
            background = roundedBackground(
                Color.argb(65, 255, 255, 255),
                20
            )
        }

        clearButton.setOnClickListener {
            notificationsList.removeAllViews()
            emptyMessage.visibility = View.VISIBLE
        }

        notificationHeader.addView(
            notificationTitle,
            LinearLayout.LayoutParams(0, dp(45), 1f)
        )

        notificationHeader.addView(clearButton)

        content.addView(notificationHeader)

        // Lista desplazable

        val scroll = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
        }

        notificationsList = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        emptyMessage = TextView(context).apply {
            text = "No tienes notificaciones"
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            visibility = View.GONE
            setPadding(0, dp(30), 0, dp(30))
        }

        notificationsList.addView(emptyMessage)

        scroll.addView(notificationsList)

        content.addView(
            scroll,
            LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        // Notificaciones de demostración

        addNotification(
            "Mensajes",
            "Tienes una nueva notificación de ejemplo.",
            "Ahora"
        )

        addNotification(
            "Sistema",
            "Tu pantalla de inicio está preparada.",
            "Hace 5 min"
        )

        addNotification(
            "Aplicaciones",
            "Aquí aparecerán tus notificaciones.",
            "Hace 10 min"
        )

        // Indicador inferior

        val indicator = View(context).apply {
            background = roundedBackground(
                Color.WHITE,
                20
            )
        }

        content.addView(
            indicator,
            LinearLayout.LayoutParams(
                dp(110),
                dp(5)
            ).apply {
                gravity = Gravity.CENTER
                topMargin = dp(15)
            }
        )
    }

    private fun addNotification(
        appName: String,
        message: String,
        time: String
    ) {

        emptyMessage.visibility = View.GONE

        val card = LiquidGlassView(
            context = context,
            blurRadius = 12f,
            glassOpacity = 55,
            cornerRadius = 23f
        )

        val cardContent = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(12), dp(15), dp(12))
        }

        val topRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val appTitle = TextView(context).apply {
            text = appName
            textSize = 15f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        }

        val timeText = TextView(context).apply {
            text = time
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.END
        }

        topRow.addView(
            appTitle,
            LinearLayout.LayoutParams(0, dp(25), 1f)
        )

        topRow.addView(timeText)

        val messageText = TextView(context).apply {
            text = message
            textSize = 14f
            setTextColor(white)
        }

        cardContent.addView(topRow)
        cardContent.addView(messageText)

        card.addView(
            cardContent,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            )
        )

        notificationsList.addView(
            card,
            LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dp(90)
            ).apply {
                bottomMargin = dp(10)
            }
        )
    }

    private fun createSmallButton(text: String): TextView {
        return TextView(context).apply {
            this.text = text
            textSize = 20f
            setTextColor(white)
            gravity = Gravity.CENTER
            background = roundedBackground(
                Color.argb(65, 255, 255, 255),
                50
            )
        }
    }

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(
                dp(1),
                Color.argb(65, 255, 255, 255)
            )
        }
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }
}
