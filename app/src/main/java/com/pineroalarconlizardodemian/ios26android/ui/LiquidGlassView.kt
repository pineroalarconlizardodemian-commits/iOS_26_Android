
package com.pineroalarcondemian.ios26android.ui

import android.content.Context
import android.graphics.Color
import android.graphics.RenderEffect
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.View
import android.widget.FrameLayout

class LiquidGlassView @JvmOverloads constructor(
    context: Context,
    private val blurRadius: Float = 18f,
    private val glassOpacity: Int = 65,
    private val cornerRadius: Float = 30f
) : FrameLayout(context) {

    init {
        clipToOutline = true
        elevation = 8f

        background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = cornerRadius * resources.displayMetrics.density
            setColor(Color.argb(glassOpacity, 255, 255, 255))
            setStroke(
                resources.displayMetrics.density.toInt().coerceAtLeast(1),
                Color.argb(110, 255, 255, 255)
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            setRenderEffect(
                RenderEffect.createBlurEffect(
                    blurRadius,
                    blurRadius,
                    Shader.TileMode.CLAMP
                )
            )
        }

        val highlight = View(context).apply {
            isClickable = false
            isFocusable = false

            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    Color.argb(65, 255, 255, 255),
                    Color.argb(0, 255, 255, 255)
                )
            ).apply {
                cornerRadius = cornerRadius *
                    resources.displayMetrics.density
            }
        }

        addView(
            highlight,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
        )
    }

    fun setGlassOpacity(opacity: Int) {
        val safeOpacity = opacity.coerceIn(0, 255)

        background = GradientDrawable().apply {
            cornerRadius = cornerRadius *
                resources.displayMetrics.density

            setColor(
                Color.argb(safeOpacity, 255, 255, 255)
            )

            setStroke(
                resources.displayMetrics.density.toInt().coerceAtLeast(1),
                Color.argb(110, 255, 255, 255)
            )
        }
    }
}
