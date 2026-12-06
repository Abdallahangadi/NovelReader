package com.novelreader.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChapterExtractorTest {

    private val base = "https://example.com/novel/chapter-2"

    @Test
    fun extractsParagraphsFromArticleAndIgnoresNoise() {
        val html = """
            <html><head><title>Site | Chapter 2</title></head>
            <body>
              <nav><a href="/">Home</a><p>menu text that should be dropped</p></nav>
              <article>
                <h1>Chapter 2: The Harbour</h1>
                <p>${"The bell rang across the water and everyone turned to look. ".repeat(3)}</p>
                <p>${"She ran toward the docks without waiting for anyone else. ".repeat(3)}</p>
                <div class="comments"><p>Great chapter!</p></div>
              </article>
              <footer><p>copyright footer</p></footer>
            </body></html>
        """.trimIndent()

        val result = ChapterExtractor.extract(html, base)

        assertEquals("Chapter 2: The Harbour", result.title)
        assertEquals(2, result.paragraphs.size)
        assertTrue(result.paragraphs.all { it.startsWith("The bell") || it.startsWith("She ran") })
    }

    @Test
    fun fallsBackToBodyWhenNoContentContainer() {
        val html = """
            <html><body>
              <p>${"First paragraph of the chapter with enough text to count. ".repeat(2)}</p>
              <p>${"Second paragraph follows here and also has content. ".repeat(2)}</p>
            </body></html>
        """.trimIndent()

        val result = ChapterExtractor.extract(html, base)

        assertEquals(2, result.paragraphs.size)
    }

    @Test
    fun findsNextLinkFromRelAttribute() {
        val html = """
            <html><body>
              <article><p>${"Some text for the chapter body that is long enough. ".repeat(4)}</p></article>
              <link rel="next" href="/novel/chapter-3">
            </body></html>
        """.trimIndent()

        val result = ChapterExtractor.extract(html, base)

        assertEquals("https://example.com/novel/chapter-3", result.nextUrl)
    }

    @Test
    fun findsNextLinkFromArabicText() {
        val html = """
            <html><body>
              <article><p>${"نص الفصل الثاني طويل بما يكفي ليُعد محتوى حقيقياً. ".repeat(4)}</p></article>
              <a href="/novel/chapter-3">الفصل التالي</a>
            </body></html>
        """.trimIndent()

        val result = ChapterExtractor.extract(html, base)

        assertEquals("https://example.com/novel/chapter-3", result.nextUrl)
    }

    @Test
    fun noNextLinkReturnsNull() {
        val html = "<html><body><article><p>${"Only paragraph here, long enough to count. ".repeat(4)}</p></article></body></html>"

        assertNull(ChapterExtractor.extract(html, base).nextUrl)
    }

    @Test
    fun collapsesWhitespaceAndNonBreakingSpaces() {
        val html = "<html><body><article><p>Hello \n   world   again, this is a test paragraph.</p></article></body></html>"

        val result = ChapterExtractor.extract(html, base)

        assertEquals("Hello world again, this is a test paragraph.", result.paragraphs.first())
    }
}
