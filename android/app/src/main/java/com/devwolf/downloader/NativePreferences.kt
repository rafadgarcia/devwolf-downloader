package com.devwolf.downloader

import android.content.Context

/**
 * Preferências dos Ajustes que o Android aplica sozinho, mesmo com a interface fechada.
 * A interface envia os valores pela ponte (`setNativePreferences`) ao abrir e a cada mudança.
 */
object NativePreferences {
    private const val PREFS = "devwolf_features"
    private const val KEY_AUTO_UPDATE_ENGINES = "auto_update_engines"
    private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
    private const val KEY_MAX_CONCURRENT_DOWNLOADS = "max_concurrent_downloads"
    private const val KEY_ALBUM_NAME = "album_name"

    const val MIN_CONCURRENT_DOWNLOADS = 1
    const val DEFAULT_CONCURRENT_DOWNLOADS = 2
    const val MAX_CONCURRENT_DOWNLOADS_LIMIT = 3
    const val DEFAULT_ALBUM_NAME = MediaStoreHelper.ALBUM_NAME
    private const val MAX_ALBUM_NAME_LENGTH = 48

    private val INVALID_ALBUM_CHARS = Regex("""[/\\:*?"<>|\p{Cntrl}]""")

    /** Normaliza o nome da pasta na Galeria, impedindo path traversal ou caracteres inválidos. */
    fun sanitizeAlbumName(raw: String?): String {
        if (raw.isNullOrBlank()) return DEFAULT_ALBUM_NAME
        val cleaned = raw
            .replace("..", " ")
            .replace(INVALID_ALBUM_CHARS, " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .trim('.')
            .take(MAX_ALBUM_NAME_LENGTH)
            .trim()
        return cleaned.ifBlank { DEFAULT_ALBUM_NAME }
    }

    /** Limita a concorrência configurada ao intervalo seguro [1..3]. */
    fun clampConcurrency(value: Int): Int =
        value.coerceIn(MIN_CONCURRENT_DOWNLOADS, MAX_CONCURRENT_DOWNLOADS_LIMIT)

    /** Atualização automática do yt-dlp (padrão: ligada, igual à interface). */
    fun autoUpdateEngines(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_AUTO_UPDATE_ENGINES, true)

    /** Aviso de download concluído (padrão: ligado). O aviso de progresso é exigido pelo Android. */
    fun notificationsEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_NOTIFICATIONS_ENABLED, true)

    /** Quantidade máxima de downloads simultâneos (padrão: 2, intervalo 1..3). */
    fun maxConcurrentDownloads(context: Context): Int =
        clampConcurrency(
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getInt(KEY_MAX_CONCURRENT_DOWNLOADS, DEFAULT_CONCURRENT_DOWNLOADS),
        )

    /** Nome da pasta na Galeria onde as mídias são salvas (padrão: "Devwolf Downloader"). */
    fun albumName(context: Context): String =
        sanitizeAlbumName(
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_ALBUM_NAME, DEFAULT_ALBUM_NAME),
        )

    fun save(
        context: Context,
        autoUpdateEngines: Boolean,
        notificationsEnabled: Boolean,
        maxConcurrentDownloads: Int? = null,
        albumName: String? = null,
    ) {
        val editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_AUTO_UPDATE_ENGINES, autoUpdateEngines)
            .putBoolean(KEY_NOTIFICATIONS_ENABLED, notificationsEnabled)
        if (maxConcurrentDownloads != null) {
            editor.putInt(KEY_MAX_CONCURRENT_DOWNLOADS, clampConcurrency(maxConcurrentDownloads))
        }
        if (albumName != null) {
            editor.putString(KEY_ALBUM_NAME, sanitizeAlbumName(albumName))
        }
        editor.apply()
    }
}
