package com.memelab.editor.text

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.memelab.editor.CaptionItem
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object TextRenderer {

    fun textSizePx(
        caption: CaptionItem,
        viewWidth: Int,
        viewHeight: Int
    ): Float {
        return minOf(viewWidth, viewHeight)
            .let { (it * 0.068f).coerceIn(34f, 84f) } *
            caption.scale
    }

    fun bounds(
        caption: CaptionItem,
        viewWidth: Int,
        viewHeight: Int,
        paint: Paint
    ): RectF {
        val size = textSizePx(caption, viewWidth, viewHeight)

        paint.typeface = FontManager.defaultTypeface()
        paint.textSize = size

        val measuredWidth = paint.measureText(caption.text)
            .coerceAtLeast(size)

        val padX = size * 0.65f
        val padY = size * 0.85f

        val halfWidth = measuredWidth / 2f + padX
        val halfHeight = size + padY

        val radians = Math.toRadians(
            caption.rotationDeg.toDouble()
        )

        val cosA = abs(cos(radians)).toFloat()
        val sinA = abs(sin(radians)).toFloat()

        val rotatedWidth =
            halfWidth * cosA + halfHeight * sinA

        val rotatedHeight =
            halfWidth * sinA + halfHeight * cosA

        val cx = viewWidth * caption.xRatio
        val cy = viewHeight * caption.yRatio

        return RectF(
            cx - rotatedWidth,
            cy - rotatedHeight,
            cx + rotatedWidth,
            cy + rotatedHeight
        )
    }

    fun draw(
        canvas: Canvas,
        caption: CaptionItem,
        viewWidth: Int,
        viewHeight: Int,
        paint: Paint
    ) {
        val cx = viewWidth * caption.xRatio
        val cy = viewHeight * caption.yRatio

        val size = textSizePx(
            caption,
            viewWidth,
            viewHeight
        )

        val alpha = (
            caption.opacity.coerceIn(0f, 1f) * 255f
        ).toInt()

        canvas.save()

        canvas.rotate(
            caption.rotationDeg,
            cx,
            cy
        )

        paint.xfermode = null
        paint.alpha = alpha
        paint.typeface = FontManager.defaultTypeface()
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = size

        // Black outline
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = (size * 0.14f).coerceAtLeast(5f)
        paint.color = Color.BLACK

        canvas.drawText(
            caption.text,
            cx,
            cy,
            paint
        )

        // Main text
        paint.style = Paint.Style.FILL
        paint.color = caption.color

        canvas.drawText(
            caption.text,
            cx,
            cy,
            paint
        )

        canvas.restore()

        paint.textAlign = Paint.Align.LEFT
        paint.style = Paint.Style.FILL
        paint.alpha = 255
        paint.xfermode = null
    }
}