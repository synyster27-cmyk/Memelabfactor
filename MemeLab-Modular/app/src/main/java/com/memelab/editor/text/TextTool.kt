
package com.memelab.editor.text

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import com.memelab.editor.CaptionItem

/**
 * A lightweight text editor shown as a bottom sheet.
 * Creates or edits the existing CaptionItem without requiring changes
 * to CanvasElements.kt.
 */
object TextTool {

    fun show(
        activity: Activity,
        existing: CaptionItem? = null,
        onApply: (CaptionItem) -> Unit
    ) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val density = activity.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val content = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(20))
            background = GradientDrawable().apply {
                setColor(Color.rgb(30, 30, 30))
                cornerRadii = floatArrayOf(
                    dp(22).toFloat(), dp(22).toFloat(),
                    dp(22).toFloat(), dp(22).toFloat(),
                    0f, 0f, 0f, 0f
                )
            }
        }

        content.addView(TextView(activity).apply {
            text = if (existing == null) "Add text" else "Edit text"
            textSize = 20f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })

        val input = EditText(activity).apply {
            setSingleLine(false)
            minLines = 2
            maxLines = 4
            textSize = 18f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            hint = "Type your text"
            setText(existing?.text.orEmpty())
        }

        content.addView(input, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(14)
        })

        content.addView(TextView(activity).apply {
            text = "Text size"
            textSize = 14f
            setTextColor(Color.LTGRAY)
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(16)
        })

        val sizeSlider = SeekBar(activity).apply {
            max = 200
            progress = (((existing?.scale ?: 1f) - 0.5f) * 100f)
                .toInt().coerceIn(0, 200)
        }

        content.addView(sizeSlider)

        val buttons = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
        }

        buttons.addView(Button(activity).apply {
            text = "Cancel"
            setOnClickListener {
                dialog.dismiss()
            }
        })

        buttons.addView(Button(activity).apply {
            text = "Apply"

            setOnClickListener {
                val value = input.text.toString()

                if (value.isBlank()) {
                    input.error = "Enter some text"
                    return@setOnClickListener
                }

                val scale = 0.5f + sizeSlider.progress / 100f

                val result = existing?.copy(
                    text = value,
                    scale = scale
                ) ?: CaptionItem(
                    text = value,
                    color = Color.WHITE,
                    xRatio = 0.5f,
                    yRatio = 0.5f,
                    scale = scale
                )

                onApply(result)
                dialog.dismiss()
            }
        })

        content.addView(buttons, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(12)
        })

        dialog.setContentView(content)
        dialog.show()

        dialog.window?.apply {
            setBackgroundDrawableResource(
                android.R.color.transparent
            )
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.BOTTOM)
        }
    }
}
