package com.intermodular.vulnfollowup.android.data

import android.content.Context

// Guarda la sesión (token, usuario, rol y caducidad) en SharedPreferences,
// para no tener que hacer login cada vez que se abre la app mientras el token siga vivo.
class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    val token: String?
        get() = if (isLoggedIn()) prefs.getString(KEY_TOKEN, null) else null

    val username: String?
        get() = prefs.getString(KEY_USERNAME, null)

    val role: String?
        get() = prefs.getString(KEY_ROLE, null)

    fun save(token: String, username: String, role: String, expiresInSeconds: Long) {
        val expiresAt = System.currentTimeMillis() + expiresInSeconds * 1000
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USERNAME, username)
            .putString(KEY_ROLE, role)
            .putLong(KEY_EXPIRES_AT, expiresAt)
            .apply()
    }

    // El token dura 1 hora: si ya ha caducado, se trata como si no hubiera sesión
    fun isLoggedIn(): Boolean =
        prefs.contains(KEY_TOKEN) && System.currentTimeMillis() < prefs.getLong(KEY_EXPIRES_AT, 0)

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_TOKEN = "token"
        const val KEY_USERNAME = "username"
        const val KEY_ROLE = "role"
        const val KEY_EXPIRES_AT = "expires_at"
    }
}
