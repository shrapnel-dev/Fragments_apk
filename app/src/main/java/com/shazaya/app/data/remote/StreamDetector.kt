package com.shazaya.app.data.remote

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StreamDetector @Inject constructor() {

    data class DetectedStream(
        val url: String,
        val type: String,
        val label: String
    )

    suspend fun detect(url: String): List<DetectedStream> = withContext(Dispatchers.IO) {
        val results = LinkedHashMap<String, DetectedStream>()
        try {
            val doc = Jsoup.connect(url)
                .userAgent(
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 " +
                        "(KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36"
                )
                .followRedirects(true)
                .timeout(15_000)
                .get()
            val html = doc.html()
            regexMatches(html).forEach { results.putIfAbsent(it.url, it) }
            doc.select("[src]").forEach { el ->
                classify(el.absUrl("src"))?.let { results.putIfAbsent(it.url, it) }
            }
            doc.select("[href]").forEach { el ->
                classify(el.absUrl("href"))?.let { results.putIfAbsent(it.url, it) }
            }
            doc.select("video source, audio source").forEach { el ->
                classify(el.absUrl("src"))?.let { results.putIfAbsent(it.url, it) }
            }
        } catch (_: Exception) {
        }
        results.values.toList()
    }

    private fun regexMatches(html: String): List<DetectedStream> {
        val found = mutableListOf<DetectedStream>()
        STREAM_PATTERNS.forEach { pattern ->
            val matcher = pattern.matcher(html)
            while (matcher.find()) {
                val candidate = matcher.group(1) ?: continue
                classify(candidate)?.let { found.add(it) }
            }
        }
        return found
    }

    private fun classify(rawUrl: String): DetectedStream? {
        val url = rawUrl.replace("\\/", "/").trim()
        if (url.isBlank() || url.startsWith("data:")) return null
        val lower = url.lowercase()
        return when {
            lower.contains(".m3u8") -> DetectedStream(url, "hls", "HLS (m3u8)")
            lower.contains(".mpd") -> DetectedStream(url, "dash", "DASH (mpd)")
            lower.contains(".mp4") -> DetectedStream(url, "video", "MP4")
            lower.contains(".webm") -> DetectedStream(url, "video", "WebM")
            lower.contains(".mkv") -> DetectedStream(url, "video", "MKV")
            lower.contains(".m4a") -> DetectedStream(url, "audio", "M4A")
            lower.contains(".mp3") -> DetectedStream(url, "audio", "MP3")
            lower.contains(".pdf") -> DetectedStream(url, "document", "PDF")
            lower.contains(".jpg") || lower.contains(".jpeg") || lower.contains(".png") ->
                DetectedStream(url, "image", "Image")
            else -> null
        }
    }

    companion object {
        private val STREAM_PATTERNS = listOf(
            Pattern.compile("(https?:)?//[^\\s'\"<>]+\\.m3u8[^\\s'\"<>]*"),
            Pattern.compile("(https?:)?//[^\\s'\"<>]+\\.mpd[^\\s'\"<>]*"),
            Pattern.compile("(https?:)?//[^\\s'\"<>]+\\.mp4[^\\s'\"<>]*"),
            Pattern.compile("(https?:)?//[^\\s'\"<>]+\\.webm[^\\s'\"<>]*")
        )
    }
}
