package com.novelreader.engine

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/** Result of extracting one chapter page. */
data class ExtractedChapter(
    val title: String,
    val paragraphs: List<String>,
    val nextUrl: String?,
)

/**
 * Pulls readable chapter text out of an arbitrary HTML page.
 *
 * Strategy:
 * 1. Drop non-content elements (scripts, navigation, comments, forms).
 * 2. Pick the content container with the most text among known candidates
 *    (article, main, role=main, and elements whose id/class looks like content).
 * 3. Take paragraph text from that container. If there are no <p> tags,
 *    fall back to splitting the container's text on line breaks.
 * 4. Look for a "next chapter" link.
 */
object ChapterExtractor {

    private val noiseSelector = listOf(
        "script", "style", "noscript", "iframe", "svg", "form", "button",
        "nav", "header", "footer", "aside", "menu",
        "[class*=comment]", "[id*=comment]", "[class*=share]", "[class*=ad-]",
        "[class*=advert]", "[id*=sidebar]", "[class*=sidebar]",
    ).joinToString(",")

    private val candidateSelector = listOf(
        "article", "main", "[role=main]",
        "[id*=content]", "[class*=content]",
        "[id*=chapter]", "[class*=chapter]",
        "[id*=text]", "[class*=text]",
        "[id*=entry]", "[class*=entry]",
    ).joinToString(",")

    private val nextWords = listOf("next", "التالي", "الفصل التالي", "التالى", "»", "›")
    private const val MIN_PARAGRAPH_CHARS = 2

    fun extract(html: String, baseUrl: String): ExtractedChapter {
        val doc = Jsoup.parse(html, baseUrl)
        val title = findTitle(doc)
        val nextUrl = findNextUrl(doc, baseUrl)

        doc.select(noiseSelector).remove()
        val container = pickContainer(doc)
        val paragraphs = paragraphsOf(container)

        return ExtractedChapter(title = title, paragraphs = paragraphs, nextUrl = nextUrl)
    }

    private fun findTitle(doc: Document): String {
        val h1 = doc.selectFirst("h1")?.text()?.trim()
        if (!h1.isNullOrBlank()) return h1
        return doc.title().trim().ifBlank { "فصل بدون عنوان" }
    }

    private fun pickContainer(doc: Document): Element {
        val candidates = doc.select(candidateSelector)
            .filter { it.text().length > 200 }
        val best = candidates.maxByOrNull { textLength(it) }
        return best ?: doc.body()
    }

    private fun textLength(e: Element): Int = e.text().length

    private fun paragraphsOf(container: Element): List<String> {
        val fromP = container.select("p")
            .map { cleanText(it.text()) }
            .filter { it.length >= MIN_PARAGRAPH_CHARS }

        if (fromP.isNotEmpty()) return fromP

        // Fallback: split the raw text on line breaks.
        return container.wholeText()
            .split('\n')
            .map { cleanText(it) }
            .filter { it.length >= MIN_PARAGRAPH_CHARS }
    }

    private fun cleanText(s: String): String =
        s.replace(' ', ' ').replace(Regex("\\s+"), " ").trim()

    private fun findNextUrl(doc: Document, baseUrl: String): String? {
        doc.select("link[rel~=(?i)^next$], a[rel~=(?i)^next$]").firstOrNull()?.let { el ->
            // absUrl resolves relative links against the page URL.
            val href = el.absUrl("href")
            if (href.isNotBlank()) return href
        }
        doc.select("a[href]").firstOrNull { a ->
            val text = a.text().trim()
            nextWords.any { w -> text.equals(w, ignoreCase = true) || text.contains(w) }
        }?.let { a ->
            val href = a.absUrl("href")
            if (href.isNotBlank()) return href
        }
        return null
    }
}
