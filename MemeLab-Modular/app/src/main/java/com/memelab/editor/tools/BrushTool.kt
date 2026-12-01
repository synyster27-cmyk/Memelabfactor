package com.memelab.editor.tools

import android.graphics.BlurMaskFilter
import android.graphics.Color
import android.graphics.Paint
import com.memelab.editor.BrushStyle

object BrushTool {

    data class StrokeAppearance(
        val alpha: Int,
        val blurRadius: Float
    )

    fun configure(
        paint: Paint,
        style: BrushStyle,
        color: Int,
        baseWidth: Float,
        eraser: Boolean,
        eraserOpacity: Int = 100,
        eraserHardness: Int = 100
    ): StrokeAppearance {

        paint.reset()
        paint.isAntiAlias = true
        paint.isDither = true
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = baseWidth.coerceAtLeast(1f)
        paint.xfermode = null

        if (eraser) {
            val alpha = (eraserOpacity.coerceIn(0, 100) * 255) / 100
            val softness = 100 - eraserHardness.coerceIn(0, 100)
            val blur = baseWidth * softness / 100f * 0.5f

            paint.color = Color.WHITE
            paint.alpha = alpha

            paint.maskFilter = if (blur > 0.5f) {
                BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL)
            } else {
                null
            }

            return StrokeAppearance(alpha, blur)
        }

        val alpha: Int
        val blur: Float

        when (style) {
            BrushStyle.PEN -> {
                alpha = 255
                blur = 0f
            }

            BrushStyle.MARKER -> {
                alpha = 135
                blur = baseWidth * 0.12f
                paint.strokeWidth = baseWidth * 1.35f
            }

            BrushStyle.AIRBRUSH -> {
                alpha = 78
                blur = baseWidth * 0.65f
                paint.strokeWidth = baseWidth * 1.45f
            }
        }

        paint.color = color
        paint.alpha = alpha

        paint.maskFilter = if (blur > 0.5f) {
            BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL)
        } else {
            null
        }

        return StrokeAppearance(alpha, blur)
    }
}