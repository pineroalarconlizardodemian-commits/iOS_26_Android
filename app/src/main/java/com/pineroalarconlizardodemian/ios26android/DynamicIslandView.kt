
package com.pineroalarconlizardodemian.ios26android

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView

class DynamicIslandView(
    context: Context,
    private val openControlCenter: () -> Unit
) : LinearLayout(context) {

    private var expanded = false

    private val title = TextView(context)
    private val detail = TextView(context)

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        setPadding(25, 12, 25, 12)

        background = GradientDrawable().apply {
            setColor(Color.BLACK)
            cornerRadius = 100f
        }

        elevation = 15f

        title.text = "●   iOS 26"
        title.textSize = 14f
        title.setTextColor(Color.WHITE)
        title.typeface = Typeface.DEFAULT_BOLD
        title.gravity = Gravity.CENTER

        detail.text = "Dynamic Island"
        detail.textSize = 12f
        detail.setTextColor(Color.LTGRAY
        )
        detail.gravity = Gravity.CENTER

        addView(title)

        setOnClickListener {
            toggleIsland()
        }

        setOnLongClickListener {
            openControlCenter()
            true
        }
    }

    private fun toggleIsland() {

        expanded = !expanded

        if (expanded) {
            if (detail.parent == null) {
                addView(detail)
            }

            animate()
                .scaleX(1.08f)
                .scaleY(1.08f)
                .setDuration(220)
                .setInterpolator(DecelerateInterpolator())
                .start()

            title.text = "●   Actividad"
            detail.text = "Toca para abrir Centro de control"

        } else {

            removeView(detail)

            animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220)
                .start()

            title.text = "●   iOS 26"
        }
    }

    fun showActivity(
        activity: String,
        description: String
    ) {
        title.text = activity
        detail.text = description

        if (detail.parent == null) {
            addView(detail)
        }

        expanded = true
    }
}
