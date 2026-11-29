package com.aadharshila.institute.data.local

import android.content.Context
import android.content.SharedPreferences
import com.aadharshila.institute.data.config.EnvConfig
import com.aadharshila.institute.data.model.Role
import com.aadharshila.institute.data.model.User
import com.google.gson.Gson
import java.util.concurrent.TimeUnit

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val PREF_NAME = "aadharshila_secure_session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_JSON = "user_json"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_SESSION_TIMESTAMP = "session_timestamp"
        private const val KEY_THEME_DARK = "theme_dark_mode"
    }

    fun saveSession(user: User) {
        val currentTime = System.currentTimeMillis()
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_USER_JSON, gson.toJson(user))
            .putString(KEY_USER_ROLE, user.role)
            .putLong(KEY_SESSION_TIMESTAMP, currentTime)
            .apply()
    }

    val isLoggedIn: Boolean
        get() {
            if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) return false

            val loginTimestamp = prefs.getLong(KEY_SESSION_TIMESTAMP, 0L)
            val maxSessionDurationMillis = TimeUnit.DAYS.toMillis(EnvConfig.sessionMaxDays.toLong())
            val current = System.currentTimeMillis()

            // Expire after 15 days per PRD Section 7.2
            if (current - loginTimestamp > maxSessionDurationMillis) {
                logout()
                return false
            }
            return true
        }

    val currentUser: User?
        get() {
            if (!isLoggedIn) return null
            val userJson = prefs.getString(KEY_USER_JSON, null) ?: return null
            return try {
                gson.fromJson(userJson, User::class.java)
            } catch (e: Exception) {
                null
            }
        }

    val currentRole: Role
        get() {
            val roleStr = prefs.getString(KEY_USER_ROLE, null)
            return Role.fromString(roleStr)
        }

    fun logout() {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, false)
            .remove(KEY_USER_JSON)
            .remove(KEY_USER_ROLE)
            .remove(KEY_SESSION_TIMESTAMP)
            .apply()
    }

    var isDarkMode: Boolean
        get() = prefs.getBoolean(KEY_THEME_DARK, false)
        set(value) = prefs.edit().putBoolean(KEY_THEME_DARK, value).apply()
}
