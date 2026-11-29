
package com.pineroalarconlizardodemian.ios26android

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.text.Editable
import android.text.TextWatcher
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var root: LinearLayout
    private lateinit var appContainer: LinearLayout
    private lateinit var searchInput: EditText
    private lateinit var apps: List<AppEntry>

    private var libraryVisible = false

    private val backgroundColor = Color.rgb(20, 19, 37)
    private val panelColor = Color.rgb(42, 39, 62)
    private val accentColor = Color.rgb(185, 167, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        apps = LauncherApps.getInstalledApps(this)

        showHomeScreen()
    }

    private fun showHomeScreen() {

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(18, 35, 18, 20)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(43, 37, 75),
                    backgroundColor,
                    Color.rgb(25, 28, 48)
                )
            )
        }

        val clock = TextView(this).apply {
            text = SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            ).format(Date())

            textSize = 64f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.create(
                "sans-serif-light",
                Typeface.NORMAL
            )
        }

        root.addView(
            clock,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        val date = TextView(this).apply {
            text = SimpleDateFormat(
                "EEEE, d 'de' MMMM",
                Locale("es", "MX")
            ).format(Date())

            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }

        root.addView(date)

        addSpace(root, 35)

        val island = TextView(this).apply {
            text = "●   iOS 26 Android"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(25, 15, 25, 15)
            background = roundedBackground(
                Color.BLACK,
                45f
            )
        }

        root.addView(island)

        addSpace(root, 35)

        val title = TextView(this).apply {
            text = "Aplicaciones"
            textSize = 21f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.START
        }

        root.addView(title)

        addSpace(root, 12)

        searchInput = EditText(this).apply {
            hint = "Buscar aplicaciones..."
            textSize = 15f
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(18, 12, 18, 12)
            background = roundedBackground(
                panelColor,
                28f
            )
        }

        root.addView(
            searchInput,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                52
            )
        )

        addSpace(root, 15)

        val scroll = ScrollView(this)

        appContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(appContainer)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        searchInput.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                showApps(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(10, 12, 10, 12)
            background = roundedBackground(
                Color.argb(150, 90, 85, 115),
                35f
            )
        }

        root.addView(
            dock,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                85
            )
        )

        val dockApps = apps.take(4)

        for (app in dockApps) {
            val icon = ImageView(this).apply {
                setImageDrawable(app.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(8, 5, 8, 5)
                setOnClickListener {
                    launchApp(app.packageName)
                }
            }

            dock.addView(
                icon,
                LinearLayout.LayoutParams(
                    0,
                    65,
                    1f
                )
            )
        }

        showApps("")

        setContentView(root)
    }

    private fun showApps(query: String) {

        appContainer.removeAllViews()

        val filteredApps = apps.filter {
            it.label.contains(
                query,
                ignoreCase = true
            )
        }

        if (filteredApps.isEmpty()) {
            val empty = TextView(this).apply {
                text = "No se encontraron aplicaciones"
                textSize = 15f
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER
                setPadding(10, 30, 10, 30)
            }

            appContainer.addView(empty)
            return
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        for ((index, app) in filteredApps.withIndex()) {

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(5, 12, 5, 12)
            }

            val icon = ImageView(this).apply {
                setImageDrawable(app.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            item.addView(
                icon,
                LinearLayout.LayoutParams(55, 55)
            )

            val label = TextView(this).apply {
                text = app.label
                textSize = 11f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }

            item.addView(
                label,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )

            item.setOnClickListener {
                launchApp(app.packageName)
            }

            row.addView(
                item,
                LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                )
            )

            if ((index + 1) % 4 == 0) {
                appContainer.addView(row)

                val newRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }

                // La fila siguiente se crea después de añadir la actual.
                // Se conserva en la variable row mediante el bloque inferior.
            }
        }

        val remainder = filteredApps.size % 4

        if (remainder != 0) {
            appContainer.addView(row)
        }
    }

    private fun launchApp(packageName: String) {
        try {
            val intent = packageManager
                .getLaunchIntentForPackage(packageName)

            if (intent != null) {
                startActivity(intent)
            } else {
                Toast.makeText(
                    this,
                    "No se puede abrir esta aplicación",
                    Toast.LENGTH_SHORT
                ).show()
            }

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "No se pudo abrir la aplicación",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun roundedBackground(
        color: Int,
        radius: Float
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
        }
    }

    private fun addSpace(
        layout: LinearLayout,
        height: Int
    ) {
        layout.addView(
            View(this),
            LinearLayout.LayoutParams(
                1,
                height
            )
        )
    }
}
