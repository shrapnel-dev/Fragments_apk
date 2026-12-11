package com.shazaya.app.browser

import com.shazaya.app.core.Constants

object StreamInterceptor {

    data class InterceptedStream(
        val url: String,
        val type: String
    )

    fun classify(url: String): InterceptedStream? {
        if (url.startsWith("data:") || url.startsWith("blob:")) return null
        val lower = url.lowercase()
        return when {
            lower.contains(".m3u8") -> InterceptedStream(url, "hls")
            lower.contains(".mpd") -> InterceptedStream(url, "dash")
            lower.contains(".mp4") -> InterceptedStream(url, "video")
            lower.contains(".webm") -> InterceptedStream(url, "video")
            lower.contains(".mkv") -> InterceptedStream(url, "video")
            lower.contains(".m4a") -> InterceptedStream(url, "audio")
            lower.contains(".mp3") -> InterceptedStream(url, "audio")
            lower.contains(".pdf") -> InterceptedStream(url, "document")
            lower.contains(".jpg") || lower.contains(".jpeg") ||
                lower.contains(".png") || lower.contains(".webp") ->
                InterceptedStream(url, "image")
            else -> null
        }
    }
}
