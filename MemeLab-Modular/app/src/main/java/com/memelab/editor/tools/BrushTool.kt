package com.memelab.editor.tools

import android.graphics.BlurMaskFilter
import android.graphics.Color
import android.graphics.Paint
import com.memelab.editor.BrushStyle

/** Applies the existing brush/eraser stroke appearance to the canvas stroke paint. */
object BrushTool {
    data class StrokeAppearance(val alpha: Int, val blurRadius: Float)

    fun configure(
        paint: Paint, style: BrushStyle, color: Int, baseWidth: Float, eraser: Boolean
    ): StrokeAppearance {
        val alpha: Int
        val blur: Float
        paint.xfermode = null
        if (eraser) {
            alpha = 255
            blur = baseWidth * 0.15f
            paint.color = Color.WHITE
            paint.strokeWidth = baseWidth
        } else {
            paint.color = color
            when (style) {
                BrushStyle.PEN -> { alpha = 255; blur = 0f; paint.strokeWidth = baseWidth }
                BrushStyle.MARKER -> { alpha = 135; blur = baseWidth * 0.12f; paint.strokeWidth = baseWidth * 1.35f }
                BrushStyle.AIRBRUSH -> { alpha = 78; blur = baseWidth * 0.65f; paint.strokeWidth = baseWidth * 1.45f }
            }
        }
        paint.maskFilter = if (blur > 0.5f) BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL) else null
        return StrokeAppearance(alpha, blur)
    }
}
