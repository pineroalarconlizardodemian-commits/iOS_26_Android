
package com.pineroalarcondemian.ios26android.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

class EditHomeScreenView(
    context: Context,
    private val onDone: () -> Unit
) : LinearLayout(context) {

    private val preferences = context.getSharedPreferences(
        "home_screen_editor",
        Context.MODE_PRIVATE
    )

    private var iconSize = preferences.getInt("icon_size", 64)
    private var columns = preferences.getInt("columns", 4)
    private var labelsVisible = preferences.getBoolean("labels", true)
    private var widgetsEnabled = preferences.getBoolean("widgets", true)
    private var glassEnabled = preferences.getBoolean("glass", true)

    private val white = Color.WHITE

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(20), dp(24), dp(20), dp(20))

        background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.rgb(35, 38, 55),
                Color.rgb(12, 14, 25)
            )
        ).apply {
            cornerRadius = dp(28).toFloat()
        }

        createHeader()
        createIconSizeOption()
        createColumnsOption()
        createSwitchOptions()
        createDoneButton()
    }

    private fun createHeader() {
        addView(TextView(context).apply {
            text = "Personalizar pantalla"
            textSize = 23f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }, matchWidth())
        
        addView(TextView(context).apply {
            text = "Organiza tu pantalla de inicio"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(22))
        }, matchWidth())
    }

    private fun createIconSizeOption() {
        addSectionTitle("Tamaño de los iconos")

        val valueText = TextView(context).apply {
            text = "${iconSize} dp"
            textSize = 14f
            setTextColor(white)
        }

        addView(valueText, matchWidth())

        val slider = SeekBar(context).apply {
            max = 48
            progress = (iconSize - 48).coerceIn(0, 48)

            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        iconSize = 48 + progress
                        valueText.text = "${iconSize} dp"
                        saveSettings()
                    }

                    override fun onStartTrackingTouch(
                        seekBar: SeekBar?
                    ) {}

                    override fun onStopTrackingTouch(
                        seekBar: SeekBar?
                    ) {}
                }
            )
        }

        addView(slider, matchWidth())
        addSpacing(16)
    }

    private fun createColumnsOption() {
        addSectionTitle("Columnas de aplicaciones")

        val options = listOf(3, 4, 5, 6)

        val row = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
        }

        options.forEach { number ->
            val button = Button(context).apply {
                text = number.toString()
                textSize = 15f
                setTextColor(white)
                background = roundedBackground(
                    if (columns == number)
                        Color.rgb(65, 125, 255)
                    else
                        Color.rgb(55, 58, 75)
                )

                setOnClickListener {
                    columns = number
                    saveSettings()
                    recreateView()
                }
            }

            val params = LayoutParams(0, dp(45), 1f)
            params.setMargins(dp(4), 0, dp(4), 0)
            row.addView(button, params)
        }

        addView(row, matchWidth())
        addSpacing(20)
    }

    private fun createSwitchOptions() {
        addSectionTitle("Opciones")

        addSwitch(
            "Mostrar nombres",
            labelsVisible
        ) {
            labelsVisible = it
            saveSettings()
        }

        addSwitch(
            "Mostrar widgets",
            widgetsEnabled
        ) {
            widgetsEnabled = it
            saveSettings()
        }

        addSwitch(
            "Estilo Liquid Glass",
            glassEnabled
        ) {
            glassEnabled = it
            saveSettings()
        }
    }

    private fun addSwitch(
        title: String,
        initialValue: Boolean,
        onChanged: (Boolean) -> Unit
    ) {
        val row = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(9), 0, dp(9))
        }

        val label = TextView(context).apply {
            text = title
            textSize = 15f
            setTextColor(white)
        }

        val toggle = Switch(context).apply {
            isChecked = initialValue
            setOnCheckedChangeListener { _, checked ->
                onChanged(checked)
            }
        }

        row.addView(
            label,
            LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        )
        row.addView(toggle)

        addView(row, matchWidth())
    }

    private fun createDoneButton() {
        val button = Button(context).apply {
            text = "Listo"
            textSize = 16f
            setTextColor(Color.WHITE)
            background = roundedBackground(
                Color.rgb(55, 125, 255)
            )

            setOnClickListener {
                saveSettings()
                onDone()
            }
        }

        val params = matchWidth()
        params.topMargin = dp(24)
        addView(button, params)
    }

    private fun createSectionTitle(title: String) {
        addSectionTitle(title)
    }

    private fun addSectionTitle(title: String) {
        addView(TextView(context).apply {
            text = title
            textSize = 16f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(8), 0, dp(9))
        }, matchWidth())
    }

    private fun saveSettings() {
        preferences.edit()
            .putInt("icon_size", iconSize)
            .putInt("columns", columns)
            .putBoolean("labels", labelsVisible)
            .putBoolean("widgets", widgetsEnabled)
            .putBoolean("glass", glassEnabled)
            .apply()
    }

    private fun recreateView() {
        removeAllViews()
        createHeader()
        createIconSizeOption()
        createColumnsOption()
        createSwitchOptions()
        createDoneButton()
    }

    private fun roundedBackground(color: Int) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(16).toFloat()
        }

    private fun matchWidth() =
        LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.WRAP_CONTENT
        )

    private fun addSpacing(size: Int) {
        addView(View(context), LayoutParams(1, dp(size)))
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
