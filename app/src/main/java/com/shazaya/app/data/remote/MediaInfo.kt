package com.shazaya.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MediaInfo(
    val title: String = "",
    val thumbnail: String = "",
    val durationSeconds: Long = 0,
    val uploader: String = "",
    val extractor: String = "",
    val webpageUrl: String = "",
    val formats: List<Format> = emptyList(),
    val subtitleTracks: List<SubtitleTrack> = emptyList()
)

@Serializable
data class Format(
    @SerialName("format_id") val id: String = "",
    val label: String = "",
    val ext: String = "mp4",
    val resolution: String = "",
    @SerialName("filesize") val fileSize: Long? = null,
    @SerialName("filesize_approx") val fileSizeApprox: Long? = null,
    val vcodec: String? = null,
    val acodec: String? = null,
    val height: Int? = null,
    val width: Int? = null,
    val tbr: Double? = null
) {
    val isAudioOnly: Boolean
        get() = vcodec == "none" || (height == null && acodec != null && acodec != "none")

    val effectiveSize: Long?
        get() = fileSize ?: fileSizeApprox ?: tbr?.let {
            (it * 1000.0 / 8.0).toLong()
        }
}

@Serializable
data class SubtitleTrack(
    val language: String,
    val url: String,
    val ext: String = "vtt"
)
