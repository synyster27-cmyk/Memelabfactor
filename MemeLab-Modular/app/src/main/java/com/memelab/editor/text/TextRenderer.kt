package com.memelab.editor.text

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.memelab.editor.CaptionItem

/** Canvas rendering and hit-box measurement for text layers. */
object TextRenderer {
    fun textSizePx(caption: CaptionItem, viewWidth: Int, viewHeight: Int): Float =
        ((minOf(viewWidth, viewHeight) * 0.068f).coerceIn(34f, 84f)) * caption.scale

    fun bounds(caption: CaptionItem, viewWidth: Int, viewHeight: Int, paint: Paint): RectF {
        val size = textSizePx(caption, viewWidth, viewHeight)
        paint.typeface = FontManager.defaultTypeface()
        paint.textSize = size
        val measuredWidth = paint.measureText(caption.text).coerceAtLeast(size)
        val cx = viewWidth * caption.xRatio
        val cy = viewHeight * caption.yRatio
        val padX = size * 0.65f
        val padY = size * 0.85f
        return RectF(cx - measuredWidth / 2f - padX, cy - size - padY,
            cx + measuredWidth / 2f + padX, cy + padY)
    }

    fun draw(canvas: Canvas, caption: CaptionItem, viewWidth: Int, viewHeight: Int, paint: Paint) {
        val cx = viewWidth * caption.xRatio
        val cy = viewHeight * caption.yRatio
        val size = textSizePx(caption, viewWidth, viewHeight)
        val alpha = (caption.opacity.coerceIn(0f, 1f) * 255f).toInt()
        paint.xfermode = null
        paint.alpha = alpha
        paint.typeface = FontManager.defaultTypeface()
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = size
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = (size * 0.14f).coerceAtLeast(5f)
        paint.color = Color.argb(alpha, 0, 0, 0)
        canvas.drawText(caption.text, cx, cy, paint)
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(alpha, Color.red(caption.color), Color.green(caption.color), Color.blue(caption.color))
        canvas.drawText(caption.text, cx, cy, paint)
        paint.textAlign = Paint.Align.LEFT
        paint.alpha = 255
    }
}
