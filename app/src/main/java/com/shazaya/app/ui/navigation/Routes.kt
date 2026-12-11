package com.shazaya.app.ui.navigation

import android.net.Uri

object Routes {
    const val HOME = "home"
    const val ANALYZE = "analyze/{url}"
    const val QUEUE = "queue"
    const val HISTORY = "history"
    const val VAULT = "vault"
    const val VAULT_LOCK = "vault_lock"
    const val BROWSER = "browser?url={url}"
    const val TORRENT = "torrent"
    const val SETTINGS = "settings"
    const val COOKIES = "cookies"
    const val ABOUT = "about"
    const val PLAYER = "player/{path}"

    fun analyze(url: String) = "analyze/${Uri.encode(url)}"
    fun browser(url: String? = null): String =
        if (url.isNullOrBlank()) "browser?url=" else "browser?url=${Uri.encode(url)}"

    fun player(path: String) = "player/${Uri.encode(path)}"
}
