package com.memelab.editor.text

import android.app.Activity
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.memelab.editor.CaptionItem
import java.io.File

private const val BG = 0xFF121212
private const val CANVAS_BG = 0xFF1A1A1A
private const val CARD_BG = 0xFF242424
private const val ACCENT = 0xFF9B6BFF

private data class FontChoice(
    val name: String,
    val family: String,
    val custom: Boolean = false
)

private val presetChoices = listOf(
    FontChoice("Black", "sans-serif-black"),
    FontChoice("Condensed", "sans-serif-condensed"),
    FontChoice("Medium", "sans-serif-medium"),
    FontChoice("Regular", "sans-serif"),
    FontChoice("Light", "sans-serif-light"),
    FontChoice("Serif", "serif"),
    FontChoice("Mono", "monospace"),
    FontChoice("Cursive", "cursive")
)

object TextTool {

    fun show(
        activity: Activity,
        existing: CaptionItem? = null,
        defaultColor: Int = AndroidColor.WHITE,
        onFillColorChanged: ((Int) -> Unit)? = null,
        onApply: (CaptionItem) -> Unit
    ) {

        val root = activity.findViewById<ViewGroup>(
            android.R.id.content
        ) ?: return

        val initial = existing?.copy() ?: CaptionItem(
            text = "",
            color = defaultColor,
            xRatio = 0.5f,
            yRatio = 0.5f
        )

        val overlay = FrameLayout(activity).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(AndroidColor.BLACK)
            elevation = 1000f
        }

        val composeView = ComposeView(activity).apply {

            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnDetachedFromWindow
            )

            setContent {

                val dialogTheme = darkColorScheme(
                    primary = Color(ACCENT),
                    background = Color(BG),
                    surface = Color(CARD_BG)
                )

                MaterialTheme(colorScheme = dialogTheme) {

                    TextEditorScreen(
                        activity = activity,
                        initial = initial,
                        onCancel = {
                            root.removeView(overlay)
                        },
                        onApply = { result ->

                            onFillColorChanged?.invoke(result.color)

                            onApply(result)

                            root.removeView(overlay)
                        }
                    )
                }
            }
        }

        overlay.addView(
            composeView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        root.addView(overlay)
    }
}

@Composable
private fun TextEditorScreen(
    activity: Activity,
    initial: CaptionItem,
    onCancel: () -> Unit,
    onApply: (CaptionItem) -> Unit
) {

    var text by remember {
        mutableStateOf(initial.text)
    }

    var fillColor by remember {
        mutableIntStateOf(initial.color)
    }

    var outlineColor by remember {
        mutableIntStateOf(initial.outlineColor)
    }

    var fontSize by remember {
        mutableFloatStateOf(
            initial.fontSizeSp.coerceIn(12f, 72f)
        )
    }

    var bold by remember {
        mutableStateOf(initial.bold)
    }

    var italic by remember {
        mutableStateOf(initial.italic)
    }

    var outlineEnabled by remember {
        mutableStateOf(initial.outlineEnabled)
    }

    var outlineWidth by remember {
        mutableFloatStateOf(
            initial.outlineWidth.coerceIn(0.02f, 0.35f)
        )
    }

    var fontFamily by remember {
        mutableStateOf(initial.fontFamily)
    }

    var activeColor by remember {
        mutableStateOf(true)
    }

    var hue by remember {
        mutableFloatStateOf(0f)
    }

    var selectedTab by remember {
        mutableStateOf("App Fonts")
    }

    val importedFonts = remember {
        mutableStateListOf<FontChoice>().apply {

            val directory = File(activity.filesDir, "fonts")
            directory.mkdirs()

            directory.listFiles()?.forEach { file ->

                if (
                    file.extension.lowercase() in
                    listOf("ttf", "otf")
                ) {

                    add(
                        FontChoice(
                            file.nameWithoutExtension,
                            file.absolutePath,
                            true
                        )
                    )
                }
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->

        if (uri != null) {

            try {

                val directory = File(activity.filesDir, "fonts")
                directory.mkdirs()

                val extension = when {
                    uri.toString().contains(".otf", true) -> "otf"
                    else -> "ttf"
                }

                val destination = File(
                    directory,
                    "font_${System.currentTimeMillis()}.$extension"
                )

                activity.contentResolver.openInputStream(uri)?.use { input ->

                    destination.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                if (
                    destination.exists() &&
                    destination.length() > 0
                ) {

                    val choice = FontChoice(
                        destination.nameWithoutExtension,
                        destination.absolutePath,
                        true
                    )

                    importedFonts.add(choice)

                    fontFamily = choice.family

                    selectedTab = "My Fonts"
                }

            } catch (_: Exception) {
            }
        }
    }

    val displayedFonts = when (selectedTab) {

        "Favorites" -> listOf(
            presetChoices[0],
            presetChoices[1],
            presetChoices[5]
        )

        "My Fonts" -> importedFonts.toList()

        else -> presetChoices
    }

    val colors = listOf(
        AndroidColor.WHITE,
        AndroidColor.BLACK,
        AndroidColor.RED,
        AndroidColor.YELLOW,
        AndroidColor.GREEN,
        AndroidColor.CYAN,
        AndroidColor.MAGENTA,
        AndroidColor.BLUE,
        AndroidColor.rgb(255, 140, 0),
        AndroidColor.rgb(255, 105, 180),
        AndroidColor.rgb(128, 0, 255),
        AndroidColor.GRAY
    )

    fun updateCurrentColor(value: Int) {

        if (activeColor) {
            fillColor = value
        } else {
            outlineColor = value
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(BG))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {

        // HEADER

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "‹",
                color = Color.White,
                fontSize = 32.sp,
                modifier = Modifier
                    .clickable {
                        onCancel()
                    }
                    .padding(end = 16.dp)
            )

            Text(
                text = "Edit Text",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(ACCENT),
                modifier = Modifier
                    .size(38.dp)
                    .clickable {

                        if (text.isNotBlank()) {

                            onApply(
                                initial.copy(
                                    text = text,
                                    color = fillColor,
                                    fontFamily = fontFamily,
                                    fontSizeSp = fontSize,
                                    bold = bold,
                                    italic = italic,
                                    outlineEnabled = outlineEnabled,
                                    outlineColor = outlineColor,
                                    outlineWidth = outlineWidth
                                )
                            )
                        }
                    }
            ) {

                Box(contentAlignment = Alignment.Center) {

                    Text(
                        "✓",
                        color = Color.White,
                        fontSize = 21.sp
                    )
                }
            }
        }

        // LIVE PREVIEW

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f)
                .background(Color(CANVAS_BG))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {

            val previewFamily = composeFontFamily(fontFamily)

            Box(contentAlignment = Alignment.Center) {

                if (outlineEnabled) {

                    Text(
                        text = text.ifBlank { "Your text" },
                        style = TextStyle(
                            fontSize = fontSize.sp,
                            fontWeight = if (bold) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            },
                            fontStyle = if (italic) {
                                FontStyle.Italic
                            } else {
                                FontStyle.Normal
                            },
                            fontFamily = previewFamily,
                            color = Color(outlineColor),
                            drawStyle = Stroke(
                                width = outlineWidth * fontSize
                            )
                        )
                    )
                }

                BasicTextField(
                    value = text,
                    onValueChange = {
                        text = it
                    },
                    textStyle = TextStyle(
                        color = Color(fillColor),
                        fontSize = fontSize.sp,
                        fontWeight = if (bold) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        },
                        fontStyle = if (italic) {
                            FontStyle.Italic
                        } else {
                            FontStyle.Normal
                        },
                        fontFamily = previewFamily
                    ),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->

                        Box(
                            contentAlignment = Alignment.Center
                        ) {

                            if (text.isEmpty()) {

                                Text(
                                    "Type your text...",
                                    color = Color.Gray,
                                    fontSize = 22.sp
                                )
                            }

                            innerTextField()
                        }
                    }
                )
            }
        }

        // COMPACT STYLE CONTROLS

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(BG))
                .padding(
                    horizontal = 12.dp,
                    vertical = 4.dp
                )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                ColorControlButton(
                    label = "T",
                    color = fillColor,
                    selected = activeColor,
                    onClick = {
                        activeColor = true
                    }
                )

                Spacer(Modifier.width(8.dp))

                ColorControlButton(
                    label = "T",
                    color = outlineColor,
                    selected = !activeColor,
                    outlined = true,
                    onClick = {
                        activeColor = false
                    }
                )

                Spacer(Modifier.width(10.dp))

                FilterChip(
                    selected = bold,
                    onClick = {
                        bold = !bold
                    },
                    label = {
                        Text("B", fontSize = 12.sp)
                    },
                    modifier = Modifier.height(32.dp)
                )

                Spacer(Modifier.width(4.dp))

                FilterChip(
                    selected = italic,
                    onClick = {
                        italic = !italic
                    },
                    label = {
                        Text("I", fontSize = 12.sp)
                    },
                    modifier = Modifier.height(32.dp)
                )

                Spacer(Modifier.width(4.dp))

                FilterChip(
                    selected = outlineEnabled,
                    onClick = {
                        outlineEnabled = !outlineEnabled
                    },
                    label = {
                        Text("Outline", fontSize = 11.sp)
                    },
                    modifier = Modifier.height(32.dp)
                )
            }

            Spacer(Modifier.height(5.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically
            ) {

                colors.forEach { color ->

                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(color))
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.65f),
                                CircleShape
                            )
                            .clickable {
                                updateCurrentColor(color)
                            }
                    )
                }
            }

            Row(
                modifier = Modifier.height(32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "Color",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    modifier = Modifier.width(54.dp)
                )

                Slider(
                    value = hue,
                    onValueChange = { value ->

                        hue = value

                        val hsv = floatArrayOf(
                            value,
                            1f,
                            1f
                        )

                        updateCurrentColor(
                            AndroidColor.HSVToColor(hsv)
                        )
                    },
                    valueRange = 0f..360f,
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp)
                )
            }

            Row(
                modifier = Modifier.height(32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "Size ${fontSize.toInt()}",
                    color = Color.White,
                    fontSize = 11.sp,
                    modifier = Modifier.width(65.dp)
                )

                Slider(
                    value = fontSize,
                    onValueChange = {
                        fontSize = it
                    },
                    valueRange = 12f..72f,
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp)
                )
            }

            if (outlineEnabled) {

                Row(
                    modifier = Modifier.height(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        "Stroke",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        modifier = Modifier.width(65.dp)
                    )

                    Slider(
                        value = outlineWidth,
                        onValueChange = {
                            outlineWidth = it
                        },
                        valueRange = 0.02f..0.35f,
                        modifier = Modifier
                            .weight(1f)
                            .height(30.dp)
                    )
                }
            }
        }

        // COMPACT FONT DRAWER

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.75f)
                .background(Color(BG))
                .padding(horizontal = 10.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                listOf(
                    "Favorites",
                    "App Fonts",
                    "My Fonts"
                ).forEach { tab ->

                    val selected = selectedTab == tab

                    Text(
                        text = tab,
                        color = if (selected) {
                            Color.White
                        } else {
                            Color.LightGray
                        },
                        fontSize = 11.sp,
                        fontWeight = if (selected) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        },
                        modifier = Modifier
                            .padding(end = 13.dp)
                            .clickable {
                                selectedTab = tab
                            }
                    )
                }

                Spacer(Modifier.weight(1f))

                Text(
                    "+ Import",
                    color = Color(ACCENT),
                    fontSize = 11.sp,
                    modifier = Modifier.clickable {

                        launcher.launch(
                            arrayOf(
                                "font/ttf",
                                "font/otf",
                                "application/octet-stream",
                                "*/*"
                            )
                        )
                    }
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                items(displayedFonts) { choice ->

                    val selected = fontFamily == choice.family

                    Column(
                        modifier = Modifier
                            .height(62.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(CARD_BG))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) {
                                    Color(ACCENT)
                                } else {
                                    Color.DarkGray
                                },
                                shape = RoundedCornerShape(9.dp)
                            )
                            .clickable {
                                fontFamily = choice.family
                            }
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text(
                            "ABC",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = composeFontFamily(choice.family)
                        )

                        Text(
                            choice.name,
                            color = Color.LightGray,
                            fontSize = 9.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorControlButton(
    label: String,
    color: Int,
    selected: Boolean,
    outlined: Boolean = false,
    onClick: () -> Unit
) {

    Surface(
        modifier = Modifier
            .size(34.dp)
            .clickable {
                onClick()
            },
        shape = CircleShape,
        color = Color(color),
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) {
                Color(ACCENT)
            } else {
                Color.White
            }
        )
    ) {

        Box(contentAlignment = Alignment.Center) {

            Text(
                label,
                color = if (outlined) {
                    Color.White
                } else {
                    Color.Black
                },
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun composeFontFamily(family: String): FontFamily {

    return try {

        val file = File(family)

        if (file.exists()) {

            FontFamily(Font(file))

        } else {

            FontFamily(
                Typeface.create(
                    family,
                    Typeface.NORMAL
                )
            )
        }

    } catch (_: Exception) {

        FontFamily.SansSerif
    }
}