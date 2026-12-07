package com.example.individualproject

import android.content.Context
class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("session", Context.MODE_PRIVATE)

    fun saveUser(user: User) {
        prefs.edit()
            .putInt("userId", user.id)
            .apply()
    }

    fun getUserId(): Int {
        return prefs.getInt("userId", -1)
    }

    fun isLoggedIn(): Boolean {
        return getUserId() != -1
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
