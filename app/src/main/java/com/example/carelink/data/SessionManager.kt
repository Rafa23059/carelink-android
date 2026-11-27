package com.example.carelink.data

import android.content.Context

class SessionManager(context: Context) {// creates saving and clearing the logged-in user session
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(user: User) { // Saves the logged-in user's ID, role and name
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putInt(KEY_USER_ID, user.id)
            .putString(KEY_ROLE, user.role)
            .putString(KEY_NAME, user.name)
            .apply()
    }

    fun clearSession() { // Clears the session when the user logs out
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_LOGGED_IN, false)
    fun userId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun role(): String = prefs.getString(KEY_ROLE, "") ?: ""
    fun name(): String = prefs.getString(KEY_NAME, "Guest") ?: "Guest"

    companion object {
        private const val PREFS_NAME = "carelink_session"
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_ROLE = "role"
        private const val KEY_NAME = "name"
    }
}
