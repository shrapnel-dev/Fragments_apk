package com.shazaya.app.data.prefs

import android.content.Context
import com.shazaya.app.core.Constants
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CookieStore @Inject constructor(private val context: Context) {

    private val cookiesFile: File
        get() = File(context.filesDir, Constants.COOKIES_FILE)

    fun hasCookies(): Boolean = cookiesFile.exists() && cookiesFile.length() > 0

    fun cookiesPath(): String? = if (hasCookies()) cookiesFile.absolutePath else null

    fun importFrom(source: File): Boolean = try {
        source.copyTo(cookiesFile, overwrite = true)
        true
    } catch (_: Exception) {
        false
    }

    fun clear() {
        cookiesFile.delete()
    }

    fun readContent(): String? = if (hasCookies()) {
        try {
            cookiesFile.readText()
        } catch (_: Exception) {
            null
        }
    } else null
}
