package com.novelreader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.novelreader.model.MockData
import com.novelreader.model.Novel
import com.novelreader.model.ReaderSettings
import com.novelreader.ui.screens.ChapterListScreen
import com.novelreader.ui.screens.LibraryScreen
import com.novelreader.ui.screens.ReaderScreen
import com.novelreader.ui.theme.NovelReaderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NovelReaderTheme {
                Surface(modifier = Modifier) { AppNavigation() }
            }
        }
    }
}

/**
 * Minimal navigation for the design stage: library -> chapters -> reader.
 * Replaced by Navigation Compose once the data layer exists.
 */
@androidx.compose.runtime.Composable
private fun AppNavigation() {
    val novels = remember { MockData.novels }
    var openNovelId by rememberSaveable { mutableStateOf<String?>(null) }
    var openChapterIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var readerSettings by remember { mutableStateOf(ReaderSettings()) }
    var bookmarked by remember { mutableStateOf(false) }

    val novel: Novel? = novels.firstOrNull { it.id == openNovelId }
    val chapter = novel?.chapters?.getOrNull((openChapterIndex ?: -1))

    when {
        novel != null && chapter != null -> ReaderScreen(
            chapter = chapter,
            initialScroll = if (chapter.index - 1 == novel.lastReadChapterIndex) novel.lastReadPosition else 0f,
            settings = readerSettings,
            isBookmarked = bookmarked,
            onSettingsChange = { readerSettings = it },
            onBack = { openChapterIndex = null },
            onToggleBookmark = { bookmarked = !bookmarked },
            onPrevious = if (openChapterIndex!! > 0) ({ openChapterIndex = openChapterIndex!! - 1 }) else null,
            onNext = if (openChapterIndex!! < novel.chapters.lastIndex) ({ openChapterIndex = openChapterIndex!! + 1 }) else null,
        )
        novel != null -> ChapterListScreen(
            novel = novel,
            onBack = { openNovelId = null },
            onOpenChapter = { openChapterIndex = it.index - 1 },
        )
        else -> LibraryScreen(
            novels = novels,
            onOpenNovel = { openNovelId = it.id },
        )
    }
}
