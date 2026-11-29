
package com.pineroalarcondemian.ios26android.ui

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class AppLibraryView(context: Context) : FrameLayout(context) {

    private data class AppItem(
        val name: String,
        val packageName: String,
        val icon: android.graphics.drawable.Drawable,
        val category: String
    )

    private val packageManager = context.packageManager
    private val apps = mutableListOf<AppItem>()

    private lateinit var searchBar: EditText
    private lateinit var appContainer: LinearLayout
    private lateinit var emptyMessage: TextView

    private val columns = 4

    init {
        setBackgroundColor(Color.rgb(20, 20, 25))

        buildInterface()
        loadApplications()
        renderApplications("")
    }

    private fun buildInterface() {

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(25), dp(18), dp(15))
        }

        addView(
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
            text = "Biblioteca"
            textSize = 28f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        val refreshButton = TextView(context).apply {
            text = "↻"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setOnClickListener {
                loadApplications()
                renderApplications(searchBar.text.toString())
            }
        }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, dp(50), 1f)
        )

        header.addView(
            refreshButton,
            LinearLayout.LayoutParams(dp(45), dp(45))
        )

        content.addView(header)

        // Buscador

        searchBar = EditText(context).apply {
            hint = "Buscar aplicaciones"
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            singleLine = true
            setPadding(dp(16), 0, dp(16), 0)
            background = rounded(
                Color.rgb(55, 55, 65),
                18
            )
        }

        content.addView(
            searchBar,
            LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dp(50)
            ).apply {
                topMargin = dp(12)
                bottomMargin = dp(18)
            }
        )

        // Lista desplazable

        val scroll = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
        }

        appContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        emptyMessage = TextView(context).apply {
            text = "No se encontraron aplicaciones"
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            visibility = View.GONE
            setPadding(0, dp(35), 0, dp(35))
        }

        appContainer.addView(emptyMessage)
        scroll.addView(appContainer)

        content.addView(
            scroll,
            LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        // Buscar mientras se escribe

        searchBar.addTextChangedListener(
            object : TextWatcher {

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
                    renderApplications(s.toString())
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )
    }

    // Cargar aplicaciones instaladas

    private fun loadApplications() {

        apps.clear()

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val activities = packageManager.queryIntentActivities(
            intent,
            PackageManager.MATCH_ALL
        )

        activities
            .distinctBy { it.activityInfo.packageName }
            .forEach { resolveInfo ->

                val packageName =
                    resolveInfo.activityInfo.packageName

                // No mostrar la propia biblioteca

                if (packageName == context.packageName) {
                    return@forEach
                }

                try {
                    val name = resolveInfo.loadLabel(
                        packageManager
                    ).toString()

                    val icon = resolveInfo.loadIcon(
                        packageManager
                    )

                    val appInfo = packageManager.getApplicationInfo(
                        packageName,
                        0
                    )

                    apps.add(
                        AppItem(
                            name = name,
                            packageName = packageName,
                            icon = icon,
                            category = getCategory(appInfo)
                        )
                    )

                } catch (_: Exception) {
                    // Ignorar aplicaciones que ya no estén disponibles
                }
            }

        apps.sortBy { it.name.lowercase() }
    }

    // Clasificar aplicaciones

    private fun getCategory(info: ApplicationInfo): String {

        return when (info.category) {

            ApplicationInfo.CATEGORY_GAME ->
                "Juegos"

            ApplicationInfo.CATEGORY_SOCIAL ->
                "Redes sociales"

            ApplicationInfo.CATEGORY_PRODUCTIVITY ->
                "Productividad"

            ApplicationInfo.CATEGORY_AUDIO ->
                "Audio"

            ApplicationInfo.CATEGORY_VIDEO ->
                "Vídeo"

            ApplicationInfo.CATEGORY_IMAGE ->
                "Fotografía"

            ApplicationInfo.CATEGORY_MAPS ->
                "Mapas"

            ApplicationInfo.CATEGORY_NEWS ->
                "Noticias"

            else ->
                "Otras aplicaciones"
        }
    }

    // Mostrar aplicaciones

    private fun renderApplications(query: String) {

        appContainer.removeAllViews()
        appContainer.addView(emptyMessage)

        val filtered = apps.filter {
            it.name.contains(query, ignoreCase = true)
        }

        if (filtered.isEmpty()) {
            emptyMessage.visibility = View.VISIBLE
            return
        }

        emptyMessage.visibility = View.GONE

        val grouped = filtered.groupBy { it.category }

        val categoryOrder = listOf(
            "Juegos",
            "Redes sociales",
            "Productividad",
            "Fotografía",
            "Vídeo",
            "Audio",
            "Mapas",
            "Noticias",
            "Otras aplicaciones"
        )

        categoryOrder.forEach { category ->

            val categoryApps = grouped[category] ?: return@forEach

            addCategoryTitle(category)

            var currentRow: LinearLayout? = null

            categoryApps.forEachIndexed { index, app ->

                if (index % columns == 0) {

                    currentRow = LinearLayout(context).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.TOP
                    }

                    appContainer.addView(
                        currentRow,
                        LinearLayout.LayoutParams(
                            LayoutParams.MATCH_PARENT,
                            LayoutParams.WRAP_CONTENT
                        )
                    )
                }

                currentRow?.addView(
                    createAppIcon(app),
                    LinearLayout.LayoutParams(
                        0,
                        dp(105),
                        1f
                    )
                )
            }

            // Completar la última fila

            val remainder = categoryApps.size % columns

            if (remainder != 0) {
                repeat(columns - remainder) {
                    currentRow?.addView(
                        View(context),
                        LinearLayout.LayoutParams(
                            0,
                            dp(105),
                            1f
                        )
                    )
                }
            }
        }
    }

    private fun addCategoryTitle(category: String) {

        val title = TextView(context).apply {
            text = category
            textSize = 19f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(15), 0, dp(12))
        }

        appContainer.addView(title)
    }

    // Icono y nombre de aplicación

    private fun createAppIcon(app: AppItem): View {

        val item = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(3), dp(5), dp(3), dp(5))

            isClickable = true
            isFocusable = true

            setOnClickListener {
                openApplication(app.packageName)
            }
        }

        val icon = ImageView(context).apply {
            setImageDrawable(app.icon)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        item.addView(
            icon,
            LinearLayout.LayoutParams(
                dp(52),
                dp(52)
            )
        )

        val name = TextView(context).apply {
            text = app.name
            textSize = 11f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
        }

        item.addView(
            name,
            LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dp(35)
            )
        )

        return item
    }

    // Abrir aplicación

    private fun openApplication(packageName: String) {

        try {
            val launchIntent =
                packageManager.getLaunchIntentForPackage(packageName)

            if (launchIntent != null) {
                context.startActivity(launchIntent)
            }
        } catch (_: Exception) {
            // La aplicación no se pudo abrir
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
                Color.argb(35, 255, 255, 255)
            )
        }
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }
}
