package com.novelreader.engine

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Downloads a chapter page and extracts its text.
 * Only http(s) URLs are accepted. No cookies, no credentials,
 * and the request identifies itself with a generic client name.
 */
class ChapterFetcher(
    private val client: OkHttpClient = defaultClient(),
) {

    sealed interface Result {
        data class Ok(val chapter: ExtractedChapter) : Result
        data class Failed(val reason: String) : Result
    }

    suspend fun fetch(url: String): Result = withContext(Dispatchers.IO) {
        if (!(url.startsWith("https://") || url.startsWith("http://"))) {
            return@withContext Result.Failed("الرابط يجب أن يبدأ بـ http أو https")
        }
        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "NovelReader/0.1")
                .header("Accept", "text/html,application/xhtml+xml")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.Failed("خطأ من الخادم: ${response.code}")
                }
                val contentType = response.header("Content-Type").orEmpty()
                if (contentType.isNotEmpty() && !contentType.contains("html", ignoreCase = true)) {
                    return@withContext Result.Failed("الصفحة ليست نصاً بصيغة HTML")
                }
                val body = response.body?.string()
                    ?: return@withContext Result.Failed("الصفحة فارغة")
                val chapter = ChapterExtractor.extract(body, url)
                if (chapter.paragraphs.isEmpty()) {
                    Result.Failed("لم يُعثر على نص للفصل في هذه الصفحة")
                } else {
                    Result.Ok(chapter)
                }
            }
        } catch (e: IOException) {
            Result.Failed("تعذر الاتصال: ${e.message ?: "خطأ في الشبكة"}")
        }
    }

    companion object {
        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }
}
