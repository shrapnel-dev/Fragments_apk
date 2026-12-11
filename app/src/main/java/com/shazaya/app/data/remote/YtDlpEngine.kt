package com.shazaya.app.data.remote

import android.content.Context
import com.shazaya.app.data.prefs.CookieStore
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class YtDlpEngine @Inject constructor(
    private val context: Context,
    private val cookieStore: CookieStore
) {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    suspend fun analyze(url: String): Result<MediaInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val request = YoutubeDLRequest(url).apply {
                addOption("--dump-single-json")
                addOption("--no-warnings")
                addOption("--no-playlist")
                addOption("--socket-timeout", "15")
                cookieStore.cookiesPath()?.let { addOption("--cookies", it) }
            }
            val response = YoutubeDL.getInstance().execute(request)
            val root = json.parseToJsonElement(response.out).jsonObject
            parseMediaInfo(root, url)
        }
    }

    suspend fun download(
        url: String,
        formatId: String,
        audioOnly: Boolean,
        outputTemplate: String,
        subtitleUrl: String? = null,
        progressCallback: (progress: Float, etaSeconds: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val request = YoutubeDLRequest(url).apply {
                if (audioOnly) {
                    addOption("-x")
                    addOption("--audio-format", "mp3")
                    addOption("--audio-quality", "0")
                } else {
                    addOption("-f", formatId)
                }
                addOption("--no-mtime")
                addOption("--no-playlist")
                addOption("-o", outputTemplate)
                cookieStore.cookiesPath()?.let { addOption("--cookies", it) }
                if (subtitleUrl != null) {
                    addOption("--write-subs")
                    addOption("--sub-langs", "all")
                    addOption("--convert-subs", "srt")
                }
            }
            val response = YoutubeDL.getInstance().execute(request, progressCallback, null)
            extractOutputFile(response.out, outputTemplate)
        }
    }

    private fun parseMediaInfo(root: kotlinx.serialization.json.JsonObject, url: String): MediaInfo {
        val formats = FormatFactory.extractFormats(root)
        val duration = try {
            root["duration"]?.let { it.jsonPrimitive.content.toDoubleOrNull()?.toLong() } ?: 0
        } catch (_: Exception) {
            0
        }
        return MediaInfo(
            title = root["title"]?.jsonPrimitive?.content ?: "",
            thumbnail = root["thumbnail"]?.jsonPrimitive?.content ?: "",
            durationSeconds = duration,
            uploader = root["uploader"]?.jsonPrimitive?.content
                ?: root["channel"]?.jsonPrimitive?.content ?: "",
            extractor = root["extractor_key"]?.jsonPrimitive?.content ?: "",
            webpageUrl = root["webpage_url"]?.jsonPrimitive?.content ?: url,
            formats = formats,
            subtitleTracks = parseSubtitles(root)
        )
    }

    private fun parseSubtitles(root: kotlinx.serialization.json.JsonObject): List<SubtitleTrack> = try {
        val subs = root["subtitles"]?.jsonObject ?: return emptyList()
        subs.entries.flatMap { (lang, value) ->
            runCatching {
                value.jsonArray.mapNotNull { item ->
                    val obj = item.jsonObject
                    val ext = obj["ext"]?.jsonPrimitive?.content ?: return@mapNotNull null
                    if (ext == "vtt" || ext == "srt") {
                        SubtitleTrack(
                            language = lang,
                            url = obj["url"]?.jsonPrimitive?.content ?: "",
                            ext = ext
                        )
                    } else null
                }
            }.getOrDefault(emptyList())
        }
    } catch (_: Exception) {
        emptyList()
    }

    private fun extractOutputFile(stdout: String, template: String): File {
        val dirPath = template.substringBeforeLast("%(title)s").trimEnd('/')
        val dir = File(dirPath)
        if (dir.isDirectory) {
            val newest = dir.listFiles()?.filter { it.isFile }?.maxByOrNull { it.lastModified() }
            if (newest != null) return newest
        }
        val lastLine = stdout.lines().lastOrNull { it.isNotBlank() }?.trim()
        return File(lastLine ?: dirPath)
    }
}
