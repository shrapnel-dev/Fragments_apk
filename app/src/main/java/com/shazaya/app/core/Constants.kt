package com.shazaya.app.core

object Constants {
    const val DATABASE_NAME = "shazaya.db"
    const val CHANNEL_DOWNLOADS = "shazaya_downloads"
    const val CHANNEL_PLAYBACK = "shazaya_playback"
    const val NOTIFICATION_DOWNLOAD_ID = 1001
    const val NOTIFICATION_PLAYBACK_ID = 1002

    const val MAX_PARALLEL_DOWNLOADS = 3
    const val MAX_RETRIES = 3

    const val WORK_NAME_PREFIX = "shazaya_download_"
    const val CLEANUP_WORK_NAME = "shazaya_cleanup"

    const val VAULT_DIR = "vault"
    const val TMP_DIR = "tmp"
    const val COOKIES_FILE = "cookies.txt"
    const val NOMEDIA = ".nomedia"

    const val VAULT_PREFS = "vault_prefs"
    const val SETTINGS_PREFS = "settings_prefs"
    const val LOCK_TIMEOUT_MS = 30_000L

    const val KEY_INPUT_URL = "input_url"
    const val KEY_INPUT_TITLE = "input_title"
    const val KEY_INPUT_FORMAT = "input_format"
    const val KEY_INPUT_AUDIO_ONLY = "input_audio_only"
    const val KEY_INPUT_SUBTITLE = "input_subtitle"
    const val KEY_INPUT_DEST = "input_dest"
    const val KEY_INPUT_DB_ID = "input_db_id"
    const val KEY_INPUT_TYPE = "input_type"

    const val SOURCE_URL = "https://github.com/shazaya/shazaya"

    val SUPPORTED_MEDIA_EXTENSIONS = listOf(
        ".m3u8", ".mpd", ".mp4", ".webm", ".m4a", ".mp3", ".mkv",
        ".pdf", ".jpg", ".jpeg", ".png", ".gif", ".webp", ".torrent"
    )
}
