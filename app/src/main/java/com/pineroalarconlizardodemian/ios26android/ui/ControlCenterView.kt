
package com.pineroalarcondemian.ios26android.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class ControlCenterView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private val white = Color.WHITE
    private val inactive = Color.argb(65, 255, 255, 255)
    private val active = Color.rgb(45, 125, 245)

    private val toggles = mutableMapOf<String, Boolean>()

    init {
        setBackgroundColor(Color.argb(135, 0, 0, 0))

        val glass = LiquidGlassView(
            context = context,
            blurRadius = 20f,
            glassOpacity = 75,
            cornerRadius = 35f
        )

        val glassParams = LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ).apply {
            setMargins(dp(12), dp(35), dp(12), dp(25))
        }

        addView(glass, glassParams)

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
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
            text = "Centro de control"
            textSize = 23f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        }

        val closeButton = TextView(context).apply {
            text = "✕"
            textSize = 21f
            setTextColor(white)
            gravity = Gravity.CENTER
            background = roundedBackground(
                Color.argb(65, 255, 255, 255),
                50f
            )
            setOnClickListener {
                visibility = View.GONE
            }
        }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, dp(48), 1f)
        )

        header.addView(
            closeButton,
            LinearLayout.LayoutParams(dp(42), dp(42))
        )

        content.addView(header)

        // Primera fila de controles

        content.addView(
            createToggleRow(
                listOf(
                    "Wi-Fi" to "◉",
                    "Bluetooth" to "ᛒ"
                )
            )
        )

        // Segunda fila de controles

        content.addView(
            createToggleRow(
                listOf(
                    "Avión" to "✈",
                    "Datos" to "⇅"
                )
            )
        )

        // Tercera fila

        content.addView(
            createToggleRow(
                listOf(
                    "Linterna" to "🔦",
                    "Ahorro" to "🔋"
                )
            )
        )

        // Brillo

        content.addView(createSectionTitle("Brillo"))

        content.addView(
            createSlider(
                "☀",
                75
            )
        )

        // Volumen

        content.addView(createSectionTitle("Volumen"))

        content.addView(
            createSlider(
                "♫",
                60
            )
        )

        // Reproductor multimedia

        content.addView(createSectionTitle("Reproducción"))

        val mediaCard = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = roundedBackground(
                Color.argb(75, 255, 255, 255),
                25f
            )
        }

        val mediaTitle = TextView(context).apply {
            text = "No se está reproduciendo nada"
            textSize = 15f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        }

        val mediaSubtitle = TextView(context).apply {
            text = "Conecta una aplicación de música"
            textSize = 12f
            setTextColor(Color.LTGRAY)
        }

        val mediaControls = TextView(context).apply {
            text = "  ⏮          ▶          ⏭  "
            textSize = 25f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(3))
        }

        mediaCard.addView(mediaTitle)
        mediaCard.addView(mediaSubtitle)
        mediaCard.addView(mediaControls)

        content.addView(
            mediaCard,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(115)
            ).apply {
                topMargin = dp(8)
            }
        )

        // Indicador inferior

        val indicator = View(context).apply {
            background = roundedBackground(
                white,
                50f
            )
        }

        content.addView(
            indicator,
            LinearLayout.LayoutParams(
                dp(110),
                dp(5)
            ).apply {
                gravity = Gravity.CENTER
                topMargin = dp(18)
            }
        )
    }

    private fun createToggleRow(
        items: List<Pair<String, String>>
    ): LinearLayout {

        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        items.forEach { item ->

            val name = item.first
            val symbol = item.second

            toggles[name] = false

            val button = TextView(context).apply {
                text = "$symbol\n$name"
                textSize = 16f
                setTextColor(white)
                gravity = Gravity.CENTER
                background = roundedBackground(
                    inactive,
                    25f
                )

                setOnClickListener {
                    val enabled = !(toggles[name] ?: false)
                    toggles[name] = enabled

                    background = roundedBackground(
                        if (enabled) active else inactive,
                        25f
                    )
                }
            }

            row.addView(
                button,
                LinearLayout.LayoutParams(
                    0,
                    dp(85),
                    1f
                ).apply {
                    setMargins(dp(4), dp(5), dp(4), dp(5))
                }
            )
        }

        return row
    }

    private fun createSectionTitle(
        text: String
    ): TextView {

        return TextView(context).apply {
            this.text = text
            textSize = 17f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(4), dp(12), 0, dp(5))
        }
    }

    private fun createSlider(
        symbol: String,
        initialValue: Int
    ): LinearLayout {

        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(5), dp(12), dp(5))
            background = roundedBackground(
                inactive,
                25f
            )
        }

        val icon = TextView(context).apply {
            text = symbol
            textSize = 23f
            setTextColor(white)
            gravity = Gravity.CENTER
        }

        val slider = SeekBar(context).apply {
            max = 100
            progress = initialValue
        }

        row.addView(
            icon,
            LinearLayout.LayoutParams(dp(40), dp(48))
        )

        row.addView(
            slider,
            LinearLayout.LayoutParams(
                0,
                dp(48),
                1f
            )
        )

        return row.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(60)
            ).apply {
                topMargin = dp(5)
            }
        }
    }

    private fun roundedBackground(
        color: Int,
        radius: Float
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius.toInt()).toFloat()
            setStroke(
                dp(1),
                Color.argb(65, 255, 255, 255)
            )
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
