
package com.pineroalarconlizardodemian.ios26android

import android.app.Activity
import android.app.Dialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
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
    private lateinit var dock: LinearLayout
    private lateinit var clockView: TextView
    private lateinit var dateView: TextView

    private lateinit var apps: List<AppEntry>

    private val backgroundColor = Color.rgb(20, 19, 37)
    private val panelColor = Color.rgb(42, 39, 62)
    private val accentColor = Color.rgb(185, 167, 255)

    private val clockHandler = Handler(Looper.getMainLooper())

    private val clockRunnable = object : Runnable {
        override fun run() {
            updateClock()
            clockHandler.postDelayed(this, 1000)
        }
    }

    private val controlCenterReceiver =
        object : BroadcastReceiver() {

            override fun onReceive(
                context: Context?,
                intent: Intent?
            ) {
                if (
                    intent?.action ==
                    "com.pineroalarconlizardodemian.ios26android.OPEN_CONTROL_CENTER"
                ) {
                    showControlCenter()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        apps = LauncherApps.getInstalledApps(this)

        val filter = IntentFilter(
            "com.pineroalarconlizardodemian.ios26android.OPEN_CONTROL_CENTER"
        )

        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(
                controlCenterReceiver,
                filter,
                Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(controlCenterReceiver, filter)
        }

        showHomeScreen()
    }

    override fun onResume() {
        super.onResume()

        clockHandler.removeCallbacks(clockRunnable)
        clockHandler.post(clockRunnable)

        // Actualizar las aplicaciones instaladas
        apps = LauncherApps.getInstalledApps(this)

        if (::appContainer.isInitialized) {
            showApps(searchInput.text.toString())
            updateDock()
        }

        // Iniciar Assistive Touch si tiene permiso
        if (Settings.canDrawOverlays(this)) {
            startAssistiveTouchService()
        }
    }

    override fun onPause() {
        super.onPause()
        clockHandler.removeCallbacks(clockRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()

        clockHandler.removeCallbacks(clockRunnable)

        try {
            unregisterReceiver(controlCenterReceiver)
        } catch (_: Exception) {
        }
    }

    // Reloj y fecha

    private fun updateClock() {

        val now = Date()

        if (::clockView.isInitialized) {
            clockView.text = SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            ).format(now)
        }

        if (::dateView.isInitialized) {
            dateView.text = SimpleDateFormat(
                "EEEE, d 'de' MMMM",
                Locale("es", "MX")
            ).format(now)
        }
    }

    // Pantalla principal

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

        clockView = TextView(this).apply {
            textSize = 64f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER

            typeface = Typeface.create(
                "sans-serif-light",
                Typeface.NORMAL
            )
        }

        root.addView(clockView)

        dateView = TextView(this).apply {
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }

        root.addView(dateView)

        updateClock()

        addSpace(root, 20)

        // Dynamic Island

        val islandContainer = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }

        val island = DynamicIslandView(this) {
            showControlCenter()
        }

        islandContainer.addView(
            island,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(islandContainer)

        addSpace(root, 22)

        // Título

        val title = TextView(this).apply {
            text = "Aplicaciones"
            textSize = 21f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.START
        }

        root.addView(title)

        addSpace(root, 12)

        // Buscador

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

        addSpace(root, 10)

        // Lista de aplicaciones

        val scroll = ScrollView(this).apply {
            isFillViewport = false
        }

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

        searchInput.addTextChangedListener(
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
                    showApps(s.toString())
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {}
            }
        )

        // Botón Assistive Touch

        val assistiveButton = createActionButton(
            "Activar Assistive Touch"
        ) {
            activateAssistiveTouch()
        }

        root.addView(
            assistiveButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                48
            )
        )

        addSpace(root, 10)

        // Dock

        dock = LinearLayout(this).apply {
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
                75
            )
        )

        updateDock()
        showApps("")

        setContentView(root)
    }

    // Actualizar el Dock

    private fun updateDock() {

        if (!::dock.isInitialized) return

        dock.removeAllViews()

        apps.take(4).forEach { app ->

            val icon = ImageView(this).apply {
                setImageDrawable(app.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(8, 5, 8, 5)
                contentDescription = app.label

                setOnClickListener {
                    launchApp(app.packageName)
                }
            }

            dock.addView(
                icon,
                LinearLayout.LayoutParams(
                    0,
                    60,
                    1f
                )
            )
        }
    }

    // Mostrar aplicaciones

    private fun showApps(query: String) {

        if (!::appContainer.isInitialized) return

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

        var row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        filteredApps.forEachIndexed { index, app ->

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(5, 12, 5, 12)
            }

            val icon = ImageView(this).apply {
                setImageDrawable(app.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = app.label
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
                ellipsize =
                    android.text.TextUtils.TruncateAt.END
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

                row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }
            }
        }

        if (row.childCount > 0) {
            appContainer.addView(row)
        }
    }

    // Centro de control

    private fun showControlCenter() {

        val dialog = Dialog(this)

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 35, 22, 25)

            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(49, 45, 75),
                    backgroundColor
                )
            ).apply {
                cornerRadius = 38f
            }
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(this).apply {
            text = "Centro de control"
            textSize = 27f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }

        content.addView(title)

        val subtitle = TextView(this).apply {
            text = "iOS 26 Android"
            textSize = 14f
            setTextColor(Color.LTGRAY)
        }

        content.addView(subtitle)

        addSpace(content, 22)

        // Wi-Fi y Bluetooth

        val row1 = LinearLayout(this)

        row1.addView(
            createControlTile(
                "Wi-Fi",
                Settings.ACTION_WIFI_SETTINGS
            ),
            LinearLayout.LayoutParams(0, 105, 1f)
        )

        row1.addView(
            createControlTile(
                "Bluetooth",
                Settings.ACTION_BLUETOOTH_SETTINGS
            ),
            LinearLayout.LayoutParams(0, 105, 1f)
        )

        content.addView(row1)

        addSpace(content, 12)

        // Modo avión y No molestar

        val row2 = LinearLayout(this)

        row2.addView(
            createControlTile(
                "Modo avión",
                Settings.ACTION_AIRPLANE_MODE_SETTINGS
            ),
            LinearLayout.LayoutParams(0, 105, 1f)
        )

        row2.addView(
            createControlTile(
                "No molestar",
                Settings.ACTION_ZEN_MODE_SETTINGS
            ),
            LinearLayout.LayoutParams(0, 105, 1f)
        )

        content.addView(row2)

        addSpace(content, 20)

        // Brillo de la ventana del launcher

        val brightnessTitle = TextView(this).apply {
            text = "☀  Brillo de esta pantalla"
            textSize = 17f
            setTextColor(Color.WHITE)
        }

        content.addView(brightnessTitle)

        val brightness = SeekBar(this).apply {
            max = 100
            progress = 75
        }

        content.addView(brightness)

        addSpace(content, 15)

        // Volumen real de multimedia

        val audioManager =
            getSystemService(AUDIO_SERVICE) as AudioManager

        val maxVolume = audioManager.getStreamMaxVolume(
            AudioManager.STREAM_MUSIC
        )

        val currentVolume = audioManager.getStreamVolume(
            AudioManager.STREAM_MUSIC
        )

        val volumeTitle = TextView(this).apply {
            text = "♫  Volumen multimedia"
            textSize = 17f
            setTextColor(Color.WHITE)
        }

        content.addView(volumeTitle)

        val volume = SeekBar(this).apply {
            max = maxVolume
            progress = currentVolume
        }

        volume.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        audioManager.setStreamVolume(
                            AudioManager.STREAM_MUSIC,
                            progress,
                            0
                        )
                    }
                }

                override fun onStartTrackingTouch(
                    seekBar: SeekBar?
                ) {}

                override fun onStopTrackingTouch(
                    seekBar: SeekBar?
                ) {}
            }
        )

        content.addView(volume)

        addSpace(content, 20)

        content.addView(
            createActionButton("Ajustes del dispositivo") {
                dialog.dismiss()
                openSettingsAction(Settings.ACTION_SETTINGS)
            }
        )

        addSpace(content, 10)

        content.addView(
            createActionButton("Cerrar") {
                dialog.dismiss()
            }
        )

        scroll.addView(content)
        panel.addView(scroll)

        dialog.setContentView(panel)
        dialog.show()

        dialog.window?.apply {

            addFlags(
                WindowManager.LayoutParams.FLAG_DIM_BEHIND
            )

            setBackgroundDrawableResource(
                android.R.color.transparent
            )

            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )

            setDimAmount(0.35f)
        }

        brightness.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {

                        val window = dialog.window ?: return

                        val params = window.attributes

                        params.screenBrightness =
                            0.01f + (progress / 100f) * 0.99f

                        window.attributes = params
                    }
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

    // Botones del Centro de control

    private fun createControlTile(
        name: String,
        settingsAction: String
    ): TextView {

        return TextView(this).apply {

            text = "●\n$name\nAbrir ajustes"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(8, 8, 8, 8)

            background = roundedBackground(
                accentColor,
                25f
            )

            setOnClickListener {
                openSettingsAction(settingsAction)
            }
        }
    }

    private fun openSettingsAction(action: String) {

        try {
            startActivity(Intent(action))
        } catch (_: Exception) {

            Toast.makeText(
                this,
                "No se pudo abrir este ajuste",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Botones generales

    private fun createActionButton(
        name: String,
        action: () -> Unit
    ): TextView {

        return TextView(this).apply {

            text = name
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(15, 15, 15, 15)

            background = roundedBackground(
                panelColor,
                25f
            )

            setOnClickListener {
                action()
            }
        }
    }

    // Activar Assistive Touch

    private fun activateAssistiveTouch() {

        if (!Settings.canDrawOverlays(this)) {

            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )

            startActivity(intent)

        } else {
            startAssistiveTouchService()
        }
    }

    private fun startAssistiveTouchService() {

        if (!Settings.canDrawOverlays(this)) return

        val intent = Intent(
           
