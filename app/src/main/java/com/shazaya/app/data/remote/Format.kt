package com.shazaya.app.data.remote

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object FormatFactory {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun fromYtDlpFormatId(id: String, ext: String, height: Int?, size: Long?): Format = Format(
        id = id,
        label = height?.let { "${it}p" } ?: ext.uppercase(),
        ext = ext,
        resolution = height?.let { "${it}p" } ?: "",
        fileSize = size,
        height = height
    )

    fun qualityLabel(format: Format): String = when {
        format.height != null && format.height >= 2160 -> "4K"
        format.height != null && format.height >= 1440 -> "1440p"
        format.height != null -> "${format.height}p"
        format.isAudioOnly -> format.ext.uppercase()
        else -> format.label.ifBlank { format.ext.uppercase() }
    }

    fun parseYtDlpDuration(value: kotlinx.serialization.json.JsonElement?): Long = try {
        value?.jsonPrimitive?.content?.toDoubleOrNull()?.toLong() ?: 0
    } catch (_: Exception) {
        0
    }

    fun extractFormats(root: JsonObject): List<Format> = try {
        val arr = root["formats"]?.jsonArray ?: return emptyList()
        arr.mapNotNull { element ->
            runCatching {
                json.decodeFromJsonElement(Format.serializer(), element.jsonObject)
            }.getOrNull()
        }.filter { it.id.isNotBlank() }
    } catch (_: Exception) {
        emptyList()
    }
}
