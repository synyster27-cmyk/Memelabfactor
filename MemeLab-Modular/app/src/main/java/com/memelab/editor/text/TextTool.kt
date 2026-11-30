package com.memelab.editor.text

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import com.memelab.editor.CaptionItem

object TextTool {

    private val colors = listOf(
        Color.WHITE,
        Color.BLACK,
        Color.YELLOW,
        Color.RED,
        Color.GREEN,
        Color.CYAN,
        Color.MAGENTA,
        Color.rgb(255, 140, 0)
    )

    fun show(
        activity: Activity,
        existing: CaptionItem? = null,
        defaultColor: Int = Color.WHITE,
        onApply: (CaptionItem) -> Unit
    ) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val density = activity.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        var selectedColor = existing?.color ?: defaultColor

        fun roundedBackground(
            color: Int,
            radius: Int = 14
        ) = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(20))
            background = roundedBackground(Color.rgb(30, 30, 34), 22)
        }

        val scroll = ScrollView(activity).apply {
            isFillViewport = true
            addView(root)
        }

        // Header
        root.addView(TextView(activity).apply {
            text = if (existing == null) "Add Text" else "Edit Text"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })

        root.addView(TextView(activity).apply {
            text = "Create and customize your caption"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(4), 0, dp(16))
        })

        // Live preview
        val preview = TextView(activity).apply {
            text = existing?.text ?: "Your text"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(selectedColor)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(12), dp(20), dp(12), dp(20))
            background = roundedBackground(Color.rgb(48, 48, 54), 14)
            minHeight = dp(90)
        }

        root.addView(
            preview,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // Text input
        root.addView(sectionTitle(activity, "TEXT"))

        val input = EditText(activity).apply {
            setText(existing?.text.orEmpty())
            hint = "Type your caption..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            textSize = 17f
            minLines = 2
            maxLines = 4
            gravity = Gravity.TOP
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = roundedBackground(Color.rgb(48, 48, 54), 12)
        }

        root.addView(
            input,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        input.addTextChangedListener(
            object : android.text.TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    preview.text = s?.toString()?.ifBlank {
                        "Your text"
                    }
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) {}
            }
        )

        // Color selection
        root.addView(sectionTitle(activity, "TEXT COLOR"))

        val colorRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val colorViews = mutableListOf<View>()

        fun updateColorSelection() {
            colors.forEachIndexed { index, color ->
                val swatch = colorViews[index]
                swatch.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(color)
                    setStroke(
                        dp(if (color == selectedColor) 3 else 1),
                        if (color == selectedColor) {
                            Color.rgb(80, 170, 255)
                        } else {
                            Color.GRAY
                        }
                    )
                }
            }

            preview.setTextColor(selectedColor)
        }

        colors.forEach { color ->
            val swatch = View(activity).apply {
                background = roundedBackground(color, 50)
                setOnClickListener {
                    selectedColor = color
                    updateColorSelection()
                }
            }

            colorViews.add(swatch)

            colorRow.addView(
                swatch,
                LinearLayout.LayoutParams(
                    dp(30),
                    dp(30)
                ).apply {
                    marginEnd = dp(9)
                }
            )
        }

        root.addView(colorRow)
        updateColorSelection()

        // Text size
        root.addView(sectionTitle(activity, "TEXT SIZE"))

        val sizeLabel = TextView(activity).apply {
            setTextColor(Color.WHITE)
            textSize = 14f
        }

        val sizeSlider = SeekBar(activity).apply {
            max = 150
            progress = (
                ((existing?.scale ?: 1f).coerceIn(0.5f, 2f) - 0.5f) * 100
            ).toInt()
        }

        fun updateSize() {
            val scale = 0.5f + sizeSlider.progress / 100f
            sizeLabel.text = "${(scale * 100).toInt()}%"
            preview.textSize = 27f * scale
        }

        sizeSlider.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    updateSize()
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            }
        )

        root.addView(sizeLabel)
        root.addView(sizeSlider)
        updateSize()

        // Buttons
        val buttons = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            setPadding(0, dp(20), 0, 0)
        }

        val cancelButton = Button(activity).apply {
            text = "Cancel"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener {
                dialog.dismiss()
            }
        }

        val applyButton = Button(activity).apply {
            text = "Apply"
            setTextColor(Color.WHITE)
            background = roundedBackground(
                Color.rgb(45, 125, 230),
                12
            )

            setOnClickListener {
                val value = input.text.toString().trim()

                if (value.isBlank()) {
                    input.error = "Enter some text"
                    return@setOnClickListener
                }

                val scale = 0.5f + sizeSlider.progress / 100f

                val result = existing?.copy(
                    text = value,
                    color = selectedColor,
                    scale = scale
                ) ?: CaptionItem(
                    text = value,
                    color = selectedColor,
                    xRatio = 0.5f,
                    yRatio = 0.5f,
                    scale = scale
                )

                onApply(result)
                dialog.dismiss()
            }
        }

        buttons.addView(cancelButton)
        buttons.addView(
            applyButton,
            LinearLayout.LayoutParams(
                dp(110),
                dp(48)
            ).apply {
                marginStart = dp(8)
            }
        )

        root.addView(buttons)

        dialog.setContentView(scroll)
        dialog.show()

        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.BOTTOM)
            setSoftInputMode(
                android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            )
        }
    }

    private fun sectionTitle(
        activity: Activity,
        title: String
    ): TextView {
        return TextView(activity).apply {
            text = title
            textSize = 12f
            letterSpacing = 0.08f
            setTextColor(Color.LTGRAY)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 20, 0, 8)
        }
    }
}