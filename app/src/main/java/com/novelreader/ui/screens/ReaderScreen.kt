package com.novelreader.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novelreader.model.Chapter
import com.novelreader.model.ReaderSettings
import com.novelreader.model.ReaderTheme
import com.novelreader.ui.theme.NightBackground
import com.novelreader.ui.theme.NightInk
import com.novelreader.ui.theme.PaperBackground
import com.novelreader.ui.theme.PaperInk
import com.novelreader.ui.theme.SepiaBackground
import com.novelreader.ui.theme.SepiaInk

/**
 * Reader. Tap the middle of the text to show or hide controls.
 * Reading background and text colours come from [settings] and
 * do not change the app-wide theme.
 */
@Composable
fun ReaderScreen(
    chapter: Chapter,
    initialScroll: Float,
    settings: ReaderSettings,
    isBookmarked: Boolean,
    onSettingsChange: (ReaderSettings) -> Unit,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onPrevious: (() -> Unit)?,
    onNext: (() -> Unit)?,
) {
    var controlsVisible by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    LaunchedEffect(chapter.index) {
        // Restores the saved position (an approximation by paragraph for now).
        val target = (initialScroll * chapter.body.size).toInt().coerceIn(0, chapter.body.lastIndex.coerceAtLeast(0))
        listState.scrollToItem(target)
    }

    val (bg, ink) = readerColors(settings.theme)
    val textStyle = TextStyle(
        fontFamily = if (settings.useSerif) FontFamily.Serif else FontFamily.SansSerif,
        fontSize = settings.fontSizeSp.sp,
        lineHeight = (settings.fontSizeSp * settings.lineHeightEm).sp,
        color = ink,
        textAlign = TextAlign.Start,
    )

    Box(modifier = Modifier.fillMaxSize().background(bg)) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { controlsVisible = !controlsVisible },
            contentPadding = PaddingValues(
                start = 22.dp, end = 22.dp,
                top = 72.dp, bottom = 120.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            itemsIndexed(chapter.body) { _, paragraph ->
                Text(text = paragraph, style = textStyle, modifier = Modifier.fillMaxWidth())
            }
        }

        // Top bar: back, chapter title, bookmark.
        AnimatedVisibility(visible = controlsVisible, modifier = Modifier.align(Alignment.TopCenter)) {
            Surface(color = bg.copy(alpha = 0.96f), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.statusBarsPadding().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع", tint = ink)
                    }
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = ink,
                        modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                        maxLines = 1,
                    )
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "علامة مرجعية",
                            tint = ink,
                        )
                    }
                }
            }
        }

        // Bottom bar: chapter navigation and reading settings.
        AnimatedVisibility(visible = controlsVisible, modifier = Modifier.align(Alignment.BottomCenter)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg.copy(alpha = 0.96f))
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                if (showSettings) {
                    ReaderSettingsPanel(settings, ink, onSettingsChange)
                    Spacer(Modifier.height(8.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterChip(
                        selected = false,
                        onClick = { if (onPrevious != null) onPrevious() },
                        enabled = onPrevious != null,
                        label = { Text("السابق") },
                    )
                    IconButton(onClick = { showSettings = !showSettings }) {
                        Icon(Icons.Filled.Settings, contentDescription = "إعدادات القراءة", tint = ink)
                    }
                    FilterChip(
                        selected = false,
                        onClick = { if (onNext != null) onNext() },
                        enabled = onNext != null,
                        label = { Text("التالي") },
                    )
                }
            }
        }
    }
}

@Composable
private fun ReaderSettingsPanel(
    settings: ReaderSettings,
    ink: Color,
    onChange: (ReaderSettings) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReaderTheme.entries.forEach { t ->
                FilterChip(
                    selected = settings.theme == t,
                    onClick = { onChange(settings.copy(theme = t)) },
                    label = { Text(themeLabel(t)) },
                )
            }
        }
        Text("حجم الخط: ${settings.fontSizeSp}", color = ink, style = MaterialTheme.typography.labelMedium)
        Slider(
            value = settings.fontSizeSp.toFloat(),
            onValueChange = { onChange(settings.copy(fontSizeSp = it.toInt())) },
            valueRange = 14f..28f,
            steps = 13,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = settings.useSerif,
                onClick = { onChange(settings.copy(useSerif = true)) },
                label = { Text("خط مقروء") },
            )
            FilterChip(
                selected = !settings.useSerif,
                onClick = { onChange(settings.copy(useSerif = false)) },
                label = { Text("خط بسيط") },
            )
        }
    }
}

private fun themeLabel(t: ReaderTheme) = when (t) {
    ReaderTheme.PAPER -> "ورق"
    ReaderTheme.SEPIA -> "بني"
    ReaderTheme.NIGHT -> "ليلي"
}

/** Background and text colours for each reader theme. */
private fun readerColors(t: ReaderTheme): Pair<Color, Color> = when (t) {
    ReaderTheme.PAPER -> PaperBackground to PaperInk
    ReaderTheme.SEPIA -> SepiaBackground to SepiaInk
    ReaderTheme.NIGHT -> NightBackground to NightInk
}
