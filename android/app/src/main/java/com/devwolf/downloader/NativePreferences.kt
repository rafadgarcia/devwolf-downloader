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

    /** Atualização automática do yt-dlp (padrão: ligada, igual à interface). */
    fun autoUpdateEngines(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_AUTO_UPDATE_ENGINES, true)

    /** Aviso de download concluído (padrão: ligado). O aviso de progresso é exigido pelo Android. */
    fun notificationsEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_NOTIFICATIONS_ENABLED, true)

    fun save(context: Context, autoUpdateEngines: Boolean, notificationsEnabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_AUTO_UPDATE_ENGINES, autoUpdateEngines)
            .putBoolean(KEY_NOTIFICATIONS_ENABLED, notificationsEnabled)
            .apply()
    }
}
