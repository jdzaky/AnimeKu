package com.example.animeku

import android.content.Context
import android.content.SharedPreferences

object UserManager {
    private const val PREF_NAME = "user_prefs"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USERNAME = "username"

    private lateinit var sharedPreferences: SharedPreferences

    fun init(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun login(userId: String, username: String) {
        with(sharedPreferences.edit()) {
            putString(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            apply()
        }
    }

    fun logout() {
        with(sharedPreferences.edit()) {
            clear()
            apply()
        }
        // Removed SimklAuth.logout() since we're using local SQLite database
    }

    fun isLoggedIn(): Boolean {
        return getCurrentUserId().isNotEmpty()
    }

    fun getCurrentUserId(): String {
        return sharedPreferences.getString(KEY_USER_ID, "") ?: ""
    }

    fun getCurrentUsername(): String {
        return sharedPreferences.getString(KEY_USERNAME, "") ?: ""
    }
}