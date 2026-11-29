
package com.pineroalarcondemian.ios26android.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.pineroalarcondemian.ios26android.ui.ControlCenterView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeScreenView(context: Context) : FrameLayout(context) {

    private val columns = 4
    private val maxApps = 32

    private var startX = 0f
    private var startY = 0f

    private val controlCenter = ControlCenterView(context)

    init {
        setBackground(
            GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(35, 48, 85),
                    Color.rgb(15, 20, 45),
                    Color.BLACK
                )
            )
        )

        buildHomeScreen()

        controlCenter.visibility = View.GONE

        addView(
            controlCenter,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
        )

        controlCenter.elevation = dp(30).toFloat()
    }

    private fun buildHomeScreen() {

        val mainLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(45), dp(15), dp(20))
        }

        val clock = TextView(context).apply {
            text = SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            ).format(Date())

            textSize = 42f
            setTextColor(Color.WHITE)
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

            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        mainLayout.addView(clock)
        mainLayout.addView(date)

        val spacer = View(context)

        mainLayout.addView(
            spacer,
            LinearLayout.LayoutParams(1, dp(35))
        )

        val scrollView = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
        }

        val appGrid = GridLayout(context).apply {
            columnCount = columns
            alignmentMode = GridLayout.ALIGN_BOUNDS
        }

        val apps = getLaunchableApps()

        apps.take(maxApps).forEachIndexed { index, app ->

            val appView = createAppIcon(
                app.first,
                app.second
            )

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(105)
                columnSpec = GridLayout.spec(
                    index % columns,
                    1f
                )
                rowSpec = GridLayout.spec(
                    index / columns
                )
                setMargins(dp(3), dp(5), dp(3), dp(5))
            }

            appGrid.addView(appView, params)
        }

        scrollView.addView(appGrid)

        mainLayout.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        // Indicador de páginas

        val pageIndicator = TextView(context).apply {
            text = "●  ○  ○"
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
        }

        mainLayout.addView(pageIndicator)

        // Dock inferior

        val dock = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8))

            background = GradientDrawable().apply {
                setColor(Color.argb(65, 255, 255, 255))
                cornerRadius = dp(30).toFloat()
                setStroke(
                    dp(1),
                    Color.argb(90, 255, 255, 255)
                )
            }
        }

        apps.take(4).forEach { app ->

            val icon = ImageView(context).apply {
                setImageDrawable(app.second)
                scaleType = ImageView.ScaleType.FIT_CENTER

                setOnClickListener {
                    openApp(app.first)
                }
            }

            dock.addView(
                icon,
                LinearLayout.LayoutParams(
                    0,
                    dp(52),
                    1f
                ).apply {
                    setMargins(dp(7), 0, dp(7), 0)
                }
            )
        }

        mainLayout.addView(
            dock,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(75)
            )
        )

        addView(
            mainLayout,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
        )
    }

    private fun getLaunchableApps(): List<Pair<String, android.graphics.drawable.Drawable>> {

        val result = mutableListOf<Pair<String, android.graphics.drawable.Drawable>>()

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val activities = context.packageManager
            .queryIntentActivities(intent, 0)
            .distinctBy { it.activityInfo.packageName }
            .sortedBy {
                it.loadLabel(context.packageManager).toString()
                    .lowercase(Locale.getDefault())
            }

        activities.forEach { activity ->

            val packageName = activity.activityInfo.packageName
            val label = activity.loadLabel(
                context.packageManager
            ).toString()

            val icon = activity.loadIcon(
                context.packageManager
            )

            result.add(
                Pair(packageName, icon)
            )
        }

        return result
    }

    private fun createAppIcon(
        packageName: String,
        drawable: android.graphics.drawable.Drawable
    ): View {

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        val icon = ImageView(context).apply {
            setImageDrawable(drawable)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        val label = TextView(context).apply {
            text = try {
                context.packageManager.getApplicationLabel(
                    context.packageManager.getApplicationInfo(
                        packageName,
                        0
                    )
                ).toString()
            } catch (e: Exception) {
                packageName
            }

            textSize = 11f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            maxLines = 1
        }

        container.addView(
            icon,
            LinearLayout.LayoutParams(dp(53), dp(53))
        )

        container.addView(
            label,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(27)
            )
        )

        container.setOnClickListener {
            openApp(packageName)
        }

        return container
    }

    private fun openApp(packageName: String) {

        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(packageName)

        if (launchIntent != null) {
            context.startActivity(launchIntent)
        }
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                startX = event.x
                startY = event.y
            }

            MotionEvent.ACTION_UP -> {
                val deltaX = event.x - startX
                val deltaY = event.y - startY

                val startedAtTopRight =
                    startX > width * 0.70f &&
                    startY < dp(100)

                if (
                    startedAtTopRight &&
                    deltaY > dp(65) &&
                    kotlin.math.abs(deltaX) < dp(100)
                ) {
                    controlCenter.visibility = View.VISIBLE
                    return true
                }
            }
        }

        return super.dispatchTouchEvent(event)
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }
}
