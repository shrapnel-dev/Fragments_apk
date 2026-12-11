package com.shazaya.app.data.remote

import com.shazaya.app.data.prefs.CookieStore
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CookieParser @Inject constructor(private val cookieStore: CookieStore) {

    data class Cookie(
        val domain: String,
        val includeSubdomains: Boolean,
        val path: String,
        val secure: Boolean,
        val name: String,
        val value: String
    )

    fun parseNetscape(content: String): List<Cookie> = content
        .lineSequence()
        .mapNotNull { line ->
            val cleaned = if (line.startsWith("#HttpOnly_")) line.removePrefix("#HttpOnly_") else line
            if (cleaned.isBlank() || cleaned.startsWith("#")) return@mapNotNull null
            val parts = cleaned.split("\t")
            if (parts.size < 7) return@mapNotNull null
            Cookie(
                domain = parts[0],
                includeSubdomains = parts[0].startsWith("."),
                path = parts[2],
                secure = parts[3] == "TRUE",
                name = parts[5],
                value = parts[6]
            )
        }
        .toList()

    fun toHeaderString(cookies: List<Cookie>, domain: String): String = cookies
        .filter { domain.removePrefix(".").endsWith(it.domain.removePrefix(".")) }
        .joinToString("; ") { "${it.name}=${it.value}" }

    fun importAndStore(content: String): Boolean {
        val parsed = parseNetscape(content)
        if (parsed.isEmpty()) return false
        return try {
            val temp = File.createTempFile("cookies", ".txt")
            temp.writeText(content)
            cookieStore.importFrom(temp)
        } catch (_: Exception) {
            false
        }
    }

    fun isStored(): Boolean = cookieStore.hasCookies()

    fun clear() = cookieStore.clear()
}
