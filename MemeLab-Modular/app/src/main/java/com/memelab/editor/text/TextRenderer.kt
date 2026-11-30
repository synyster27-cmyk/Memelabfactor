package com.memelab.editor.text

import android.graphics.Canvas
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

        val base = minOf(viewWidth, viewHeight) *
            (caption.fontSizeSp / 420f)

        return base.coerceIn(12f, 150f) *
            caption.scale
    }

    private fun configurePaint(
        caption: CaptionItem,
        paint: Paint,
        size: Float
    ) {
        paint.typeface = FontManager.getTypeface(
            caption.fontFamily,
            caption.bold,
            caption.italic
        )

        paint.textSize = size
        paint.textAlign = Paint.Align.CENTER
        paint.isAntiAlias = true
    }

    private fun getLines(text: String): List<String> {
        return text.split("\n").ifEmpty {
            listOf("")
        }
    }

    fun bounds(
        caption: CaptionItem,
        viewWidth: Int,
        viewHeight: Int,
        paint: Paint
    ): RectF {

        val size = textSizePx(
            caption,
            viewWidth,
            viewHeight
        )

        configurePaint(caption, paint, size)

        val lines = getLines(caption.text)

        val maxWidth = lines.maxOfOrNull {
            paint.measureText(it)
        } ?: size

        val metrics = paint.fontMetrics
        val lineHeight = metrics.descent - metrics.ascent

        val halfWidth = maxWidth / 2f + size * 0.65f
        val halfHeight =
            (lineHeight * lines.size) / 2f + size * 0.45f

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

        val lines = getLines(caption.text)

        val alpha = (
            caption.opacity.coerceIn(0f, 1f) * 255f
        ).toInt()

        configurePaint(caption, paint, size)

        val metrics = paint.fontMetrics
        val lineHeight = metrics.descent - metrics.ascent

        val firstBaseline =
            cy -
                ((lines.size - 1) * lineHeight / 2f) -
                ((metrics.ascent + metrics.descent) / 2f)

        canvas.save()

        canvas.rotate(
            caption.rotationDeg,
            cx,
            cy
        )

        paint.alpha = alpha
        paint.xfermode = null

        if (caption.outlineEnabled) {

            paint.style = Paint.Style.STROKE

            paint.strokeJoin = Paint.Join.ROUND
            paint.strokeCap = Paint.Cap.ROUND

            paint.strokeWidth = (
                size * caption.outlineWidth
            ).coerceIn(0f, size * 0.5f)

            paint.color = caption.outlineColor

            lines.forEachIndexed { index, line ->

                canvas.drawText(
                    line,
                    cx,
                    firstBaseline + index * lineHeight,
                    paint
                )
            }
        }

        paint.style = Paint.Style.FILL
        paint.color = caption.color

        lines.forEachIndexed { index, line ->

            canvas.drawText(
                line,
                cx,
                firstBaseline + index * lineHeight,
                paint
            )
        }

        canvas.restore()

        paint.textAlign = Paint.Align.LEFT
        paint.style = Paint.Style.FILL
        paint.alpha = 255
        paint.xfermode = null
    }
}