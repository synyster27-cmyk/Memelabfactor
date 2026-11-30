package com.memelab.editor

import android.graphics.Bitmap

internal sealed interface CanvasElement {
    var visible: Boolean
    var opacity: Float
    fun cloneItem(): CanvasElement
}

internal data class ImageLayer(
    var bitmap: Bitmap,
    val originalBitmap: Bitmap,
    var xRatio: Float,
    var yRatio: Float,
    var userScale: Float = 1.0f,
    var rotationDeg: Float = 0f,
    override var visible: Boolean = true,
    override var opacity: Float = 1.0f,
    val label: String = "Photo"
) : CanvasElement {
    override fun cloneItem(): CanvasElement = copy(
        bitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true),
        originalBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true)
    )
}

internal data class PaintLayer(
    var bitmap: Bitmap,
    override var visible: Boolean = true,
    override var opacity: Float = 1.0f,
    val label: String = "Draw"
) : CanvasElement {
    override fun cloneItem(): CanvasElement = copy(
        bitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
    )
}

internal data class CaptionItem(
    var text: String,
    var color: Int,
    var xRatio: Float,
    var yRatio: Float,
    var scale: Float = 1.0f,
    override var visible: Boolean = true,
    override var opacity: Float = 1.0f,
    var rotationDeg: Float = 0f
) : CanvasElement {
    override fun cloneItem(): CanvasElement = copy()
}