package com.memelab.editor.text

import android.graphics.Typeface

/** Central place for editor font presets. Add future font choices here. */
object FontManager {
    const val DEFAULT_FONT_FAMILY = "sans-serif-black"

    fun defaultTypeface(): Typeface =
        Typeface.create(DEFAULT_FONT_FAMILY, Typeface.BOLD)
}
