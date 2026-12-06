package com.novelreader.model

/** A novel in the user's library. Mock data until the fetch engine exists. */
data class Novel(
    val id: String,
    val title: String,
    val author: String,
    val sourceUrl: String,
    val chapters: List<Chapter>,
    val lastReadChapterIndex: Int = 0,
    val lastReadPosition: Float = 0f,   // 0..1 within the chapter
) {
    val unreadCount: Int get() = chapters.count { !it.isRead }
    val progress: Float
        get() = if (chapters.isEmpty()) 0f
        else (lastReadChapterIndex + lastReadPosition) / chapters.size
}

data class Chapter(
    val index: Int,
    val title: String,
    val body: List<String>,      // paragraphs
    val isRead: Boolean = false,
    val isDownloaded: Boolean = false,
)

data class Bookmark(
    val chapterIndex: Int,
    val position: Float,
    val label: String,
)

enum class ReaderTheme { PAPER, NIGHT, SEPIA }

data class ReaderSettings(
    val fontSizeSp: Int = 18,
    val lineHeightEm: Float = 1.7f,
    val theme: ReaderTheme = ReaderTheme.PAPER,
    val useSerif: Boolean = true,
)

object MockData {
    private val sampleParagraphs = listOf(
        "The rain had not stopped for three days, and the streets of the old quarter had turned to rivers of slate.",
        "She stood by the window of the tea house, watching the lamplighters move slowly from door to door.",
        "Nobody in the city spoke of the letter anymore. Yet every shopkeeper seemed to know its contents.",
        "When the bell at the harbour finally rang, she set down her cup and went out without her coat.",
        "The road to the north was closed. That, at least, was what the notices said.",
    )

    val novels: List<Novel> = listOf(
        Novel(
            id = "n1",
            title = "Rivers of Slate",
            author = "Sample Author",
            sourceUrl = "https://example.com/rivers-of-slate",
            chapters = (1..40).map { i ->
                Chapter(
                    index = i,
                    title = "Chapter $i",
                    body = sampleParagraphs,
                    isRead = i <= 12,
                    isDownloaded = i <= 15,
                )
            },
            lastReadChapterIndex = 12,
            lastReadPosition = 0.4f,
        ),
        Novel(
            id = "n2",
            title = "The Lamplighter's Road",
            author = "Sample Author",
            sourceUrl = "https://example.com/lamplighter",
            chapters = (1..88).map { i ->
                Chapter(i, "Chapter $i", sampleParagraphs, isRead = i <= 88, isDownloaded = false)
            },
            lastReadChapterIndex = 87,
            lastReadPosition = 1f,
        ),
        Novel(
            id = "n3",
            title = "Quiet Harbour",
            author = "Sample Author",
            sourceUrl = "https://example.com/quiet-harbour",
            chapters = (1..6).map { i ->
                Chapter(i, "Chapter $i", sampleParagraphs, isRead = false, isDownloaded = false)
            },
        ),
    )
}
