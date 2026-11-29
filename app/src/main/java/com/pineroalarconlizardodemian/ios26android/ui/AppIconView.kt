
package com.pineroalarcondemian.ios26android.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class AppIconView(
    context: Context,
    private val appName: String,
    private val appIcon: android.graphics.drawable.Drawable,
    private val onAppClick: () -> Unit
) : LinearLayout(context) {

    private val iconSize = dp(64)

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        setPadding(dp(3), dp(4), dp(3), dp(4))
        isClickable = true
        isFocusable = true

        createIcon()
        createLabel()

        setOnClickListener {
            animate()
                .scaleX(0.88f)
                .scaleY(0.88f)
                .setDuration(90)
                .withEndAction {
                    animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(130)
                        .start()

                    onAppClick()
                }
                .start()
        }
    }

    private fun createIcon() {
        val iconContainer = FrameLayout(context).apply {
            layoutParams = LayoutParams(iconSize, iconSize)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(16).toFloat()
                setColor(Color.WHITE)
            }
            clipToOutline = true
            elevation = dp(4).toFloat()
        }

        val image = ImageView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
            setImageDrawable(appIcon)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = appName
        }

        iconContainer.addView(image)
        addView(iconContainer)
    }

    private fun createLabel() {
        val label = TextView(context).apply {
            layoutParams = LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(5)
            }

            text = appName
            textSize = 11f
            setTextColor(Color.WHITE)
            typeface = Typeface.create(
                "sans-serif-medium",
                Typeface.NORMAL
            )
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setShadowLayer(3f, 0f, 1f, Color.BLACK)
        }

        addView(label)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    fun setIconSize(sizeDp: Int) {
        val size = dp(sizeDp)
        val iconContainer = getChildAt(0) as? FrameLayout ?: return

        iconContainer.layoutParams = iconContainer.layoutParams.apply {
            width = size
            height = size
        }

        requestLayout()
    }

    fun setLabelVisible(visible: Boolean) {
        getChildAt(1)?.visibility =
            if (visible) View.VISIBLE else View.GONE
    }
}
