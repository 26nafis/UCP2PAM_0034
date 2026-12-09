package com.example.ternakku.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSession(
    val token: String? = null,
    val userId: String? = null,
    val username: String? = null,
    val email: String? = null
) {
    val isLoggedIn: Boolean get() = !token.isNullOrBlank()
}

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _session = MutableStateFlow(loadSession())
    val session: StateFlow<UserSession> = _session.asStateFlow()

    private val _baseUrl = MutableStateFlow(
        prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
    )
    val baseUrl: StateFlow<String> = _baseUrl.asStateFlow()

    private fun loadSession(): UserSession {
        return UserSession(
            token = prefs.getString(KEY_TOKEN, null),
            userId = prefs.getString(KEY_USER_ID, null),
            username = prefs.getString(KEY_USERNAME, null),
            email = prefs.getString(KEY_EMAIL, null)
        )
    }

    fun saveSession(token: String, userId: String, username: String, email: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USERNAME, username)
            .putString(KEY_EMAIL, email)
            .apply()
        _session.value = UserSession(token, userId, username, email)
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USERNAME)
            .remove(KEY_EMAIL)
            .apply()
        _session.value = UserSession()
    }

    fun getBaseUrl(): String = _baseUrl.value

    fun setBaseUrl(url: String) {
        val normalized = normalizeUrl(url)
        prefs.edit().putString(KEY_BASE_URL, normalized).apply()
        _baseUrl.value = normalized
    }

    private fun normalizeUrl(raw: String): String {
        var trimmed = raw.trim()
        if (trimmed.isEmpty()) return DEFAULT_BASE_URL
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            trimmed = "http://$trimmed"
        }
        if (!trimmed.endsWith("/")) {
            trimmed = "$trimmed/"
        }
        return trimmed
    }

    companion object {
        private const val PREFS_NAME = "ternakku_session_prefs"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_BASE_URL = "api_base_url"

        // 10.0.2.2 mengarah ke localhost komputer host dari Android Emulator
        const val DEFAULT_BASE_URL = "http://10.0.2.2:3000/api/v1/"
    }
}
