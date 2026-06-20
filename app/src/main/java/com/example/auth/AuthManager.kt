package com.example.auth

import android.content.Context
import android.content.SharedPreferences

class AuthManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("is_logged_in", false)
        set(value) = prefs.edit().putBoolean("is_logged_in", value).apply()

    var username: String?
        get() = prefs.getString("username", null)
        set(value) = prefs.edit().putString("username", value).apply()

    var isPro: Boolean
        get() = prefs.getBoolean("is_pro", false)
        set(value) = prefs.edit().putBoolean("is_pro", value).apply()

    fun login(user: String) {
        isLoggedIn = true
        username = user
    }

    fun logout() {
        isLoggedIn = false
        username = null
    }
}
