
package com.pineroalarcondemian.ios26android.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView

data class LockScreenStyle(
    val font: String = "sans-serif",
    val color: Int = Color.WHITE,
    val size: Float = 64f,
    val weight: Int = 400,
    val opacity: Int = 100,
    val spacing: Float = 0f,
    val height: Float = 1f,
    val clockStyle: String = "normal",
    val glass: Boolean = true,
    val expanded: Boolean = false
)

class LockScreenEditorView(
    context: Context,
    private val onClose: () -> Unit = {},
    private val onApply: (LockScreenStyle) -> Unit = {}
) : FrameLayout(context) {

    private val preferences = context.getSharedPreferences(
        "lock_screen_style",
        Context.MODE_PRIVATE
    )

    private var selectedFont = "sans-serif"
    private var selectedColor = Color.WHITE
    private var selectedSize = 64f
    private var selectedWeight = 400
    private var selectedOpacity = 100
    private var selectedSpacing = 0f
    private var selectedHeight = 1f
    private var selectedClockStyle = "normal"
    private var glassEnabled = true
    private var expandedEnabled = false

    private lateinit var preview: TextView

    init {
        loadStyle()
        buildEditor()
        updatePreview()
    }

    private fun loadStyle() {
        selectedFont = preferences.getString(
            "font", "sans-serif"
        ) ?: "sans-serif"

        selectedColor = preferences.getInt("color", Color.WHITE)
        selectedSize = preferences.getFloat("size", 64f)
        selectedWeight = preferences.getInt("weight", 400)
        selectedOpacity = preferences.getInt("opacity", 100)
        selectedSpacing = preferences.getFloat("spacing", 0f)
        selectedHeight = preferences.getFloat("height", 1f)

        selectedClockStyle = preferences.getString(
            "clockStyle", "normal"
        ) ?: "normal"

        glassEnabled = preferences.getBoolean("glass", true)
        expandedEnabled = preferences.getBoolean("expanded", false)
    }

    private fun buildEditor() {
        setBackgroundColor(Color.argb(175, 0, 0, 0))

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(20), dp(22), dp(20))
            background = rounded(Color.rgb(35, 35, 42), 30)
        }

        addView(
            card,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            ).apply {
                setMargins(dp(16), dp(25), dp(16), dp(25))
            }
        )

        val title = TextView(context).apply {
            text = "Personalizar reloj"
            textSize = 23f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        card.addView(title)
        card.addView(space(15))

        val scroll = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
        }

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        card.addView(
            scroll,
            LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        scroll.addView(content)

        // Vista previa

        content.addView(section("Vista previa"))

        preview = TextView(context).apply {
            text = "9:41"
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(18), dp(10), dp(18))
        }

        content.addView(
            preview,
            LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dp(145)
            ).apply {
                topMargin = dp(10)
                bottomMargin = dp(20)
            }
        )

        // Familias tipográficas

        content.addView(section("Tipo de fuente"))

        addOption(content, "San Francisco / Normal") {
            selectedFont = "sans-serif"
            updatePreview()
        }

        addOption(content, "Redondeada") {
            selectedFont = "sans-serif-rounded"
            updatePreview()
        }

        addOption(content, "Condensada") {
            selectedFont = "sans-serif-condensed"
            updatePreview()
        }

        addOption(content, "Serif") {
            selectedFont = "serif"
            updatePreview()
        }

        addOption(content, "Monoespaciada") {
            selectedFont = "monospace"
            updatePreview()
        }

        content.addView(space(15))

        // Estilo del reloj

        content.addView(section("Estilo del reloj"))

        addOption(content, "Normal") {
            selectedClockStyle = "normal"
            updatePreview()
        }

        addOption(content, "Digital") {
            selectedClockStyle = "digital"
            updatePreview()
        }

        addOption(content, "Minimalista") {
            selectedClockStyle = "minimal"
            updatePreview()
        }

        content.addView(space(15))

        // Grosor

        content.addView(section("Grosor de la fuente"))

        val weightLabel = addSlider(
            content,
            "Grosor",
            100,
            selectedWeight - 100
        ) { progress ->
            selectedWeight = 100 + progress * 8
            updatePreview()
        }

        content.addView(space(15))

        // Tamaño

        content.addView(section("Tamaño del reloj"))

        addSlider(
            content,
            "Tamaño",
            100,
            (selectedSize - 32f).toInt()
        ) { progress ->
            selectedSize = 32f + progress
            updatePreview()
        }

        content.addView(space(15))

        // Color

        content.addView(section("Color del reloj"))

        val colors = listOf(
            Color.WHITE,
            Color.BLACK,
            Color.rgb(100, 190, 255),
            Color.rgb(255, 150, 190),
            Color.rgb(190, 150, 255),
            Color.rgb(255, 210, 100),
            Color.rgb(130, 255, 180),
            Color.rgb(255, 110, 90)
        )

        val colorRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        colors.forEach { color ->
            val colorButton = View(context).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(color)
                    setStroke(
                        dp(2),
                        if (selectedColor == color) {
                            Color.CYAN
                        } else {
                            Color.LTGRAY
                        }
                    )
                }

                setOnClickListener {
                    selectedColor = color
                    updatePreview()
                }
            }

            colorRow.addView(
                colorButton,
                LinearLayout.LayoutParams(
                    dp(29),
                    dp(29)
                ).apply {
                    setMargins(dp(4), dp(8), dp(4), dp(8))
                }
            )
        }

        content.addView(colorRow)

        content.addView(space(15))

        // Transparencia

        content.addView(section("Transparencia"))

        addSlider(
            content,
            "Opacidad",
            100,
            selectedOpacity
        ) { progress ->
            selectedOpacity = progress
            updatePreview()
        }

        content.addView(space(15))

        // Separación

        content.addView(section("Separación entre números"))

        addSlider(
            content,
            "Espaciado",
            20,
            (selectedSpacing * 10).toInt() + 10
        ) { progress ->
            selectedSpacing = (progress - 10) / 10f
            updatePreview()
        }

        content.addView(space(15))

        // Altura

        content.addView(section("Altura de los números"))

        addSlider(
            content,
            "Altura",
            100,
            ((selectedHeight - 0.5f) * 100).toInt()
        ) { progress ->
            selectedHeight = 0.5f + progress / 100f
            updatePreview()
        }

        content.addView(space(15))

        // Liquid Glass

        content.addView(section("Efectos"))

        val glassSwitch = android.widget.Switch(context).apply {
            text = "Efecto Liquid Glass"
            textSize = 16f
            setTextColor(Color.WHITE)
            isChecked = glassEnabled

            setOnCheckedChangeListener { _, checked ->
                glassEnabled = checked
                updatePreview()
            }
        }

        content.addView(glassSwitch)

        val expandedSwitch = android.widget.Switch(context).apply {
            text = "Reloj expandido"
            textSize = 16f
            setTextColor(Color.WHITE)
            isChecked = expandedEnabled

            setOnCheckedChangeListener { _, checked ->
                expandedEnabled = checked
                updatePreview()
            }
        }

        content.addView(expandedSwitch)
        content.addView(space(20))

        // Botones

        val saveButton = Button(context).apply {
            text = "Guardar cambios"

            setOnClickListener {
                saveStyle()
                onApply(getStyle())
                visibility = View.GONE
                onClose()
            }
        }

        content.addView(
            saveButton,
            LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dp(50)
            )
        )

        val cancelButton = Button(context).apply {
            text = "Cancelar"

            setOnClickListener {
                visibility = View.GONE
                onClose()
            }
        }

        content.addView(
            cancelButton,
            LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dp(48)
            )
        )
    }

    private fun addSlider(
        parent: LinearLayout,
        label: String,
        max: Int,
        initial: Int,
        onChange: (Int) -> Unit
    ): TextView {

        val valueLabel = TextView(context).apply {
            text = "$label: $initial"
            textSize = 13f
            setTextColor(Color.LTGRAY)
        }

        parent.addView(valueLabel)

        val seekBar = SeekBar(context).apply {
            this.max = max
            progress = initial.coerceIn(0, max)

            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        valueLabel.text = "$label: $progress"
                        onChange(progress)
                    }

                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}

                    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                }
            )
        }

        parent.addView(seekBar)

        return valueLabel
    }

    private fun addOption(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(context).apply {
            text = label
            setOnClickListener(action)
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dp(44)
            ).apply {
                bottomMargin = dp(3)
            }
        )
    }

    private fun updatePreview() {
        if (!::preview.isInitialized) return

        val displayColor = Color.argb(
            (selectedOpacity * 255 / 100).coerceIn(0, 255),
            Color.red(selectedColor),
            Color.green(selectedColor),
            Color.blue(selectedColor)
        )

        preview.text = when (selectedClockStyle) {
            "digital" -> "09:41"
            "minimal" -> "9 41"
            else -> "9:41"
        }

        preview.textSize = selectedSize
        preview.setTextColor(displayColor)

        preview.typeface = Typeface.create(
            selectedFont,
            selectedWeight.coerceIn(100, 900),
            false
        )

        preview.letterSpacing = selectedSpacing
        preview.scaleY = selectedHeight *
            if (expandedEnabled) 1.15f else 1f

        preview.background = rounded(
            if (glassEnabled) {
                Color.argb(65, 255, 255, 255)
            } else {
                Color.rgb(55, 55, 65)
            },
            24
        )
    }

    private fun saveStyle() {
        preferences.edit()
            .putString("font", selectedFont)
            .putInt("color", selectedColor)
            .putFloat("size", selectedSize)
            .putInt("weight", selectedWeight)
            .putInt("opacity", selectedOpacity)
            .putFloat("spacing", selectedSpacing)
            .putFloat("height", selectedHeight)
            .putString("clockStyle", selectedClockStyle)
            .putBoolean("glass", glassEnabled)
            .putBoolean("expanded", expandedEnabled)
            .apply()
    }

    fun getStyle(): LockScreenStyle {
        return LockScreenStyle(
            font = selectedFont,
            color = selectedColor,
            size = selectedSize,
            weight = selectedWeight,
            opacity = selectedOpacity,
            spacing = selectedSpacing,
            height = selectedHeight,
            clockStyle = selectedClockStyle,
            glass = glassEnabled,
            expanded = expandedEnabled
        )
    }

    private fun section(title: String): TextView {
        return TextView(context).apply {
            text = title
            textSize = 17f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun space(height: Int): View {
        return View(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                1,
                dp(height)
            )
        }
    }

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(
                dp(1),
                Color.argb(55, 255, 255, 255)
            )
        }
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }
}
