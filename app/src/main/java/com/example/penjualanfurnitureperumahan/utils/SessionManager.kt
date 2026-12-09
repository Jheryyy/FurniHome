package com.example.penjualanfurnitureperumahan.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.penjualanfurnitureperumahan.model.User

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    fun saveUserSession(user: User, isDemoMode: Boolean = false) {
        prefs.edit()
            .putBoolean(Constants.KEY_IS_LOGGED_IN, true)
            .putBoolean(Constants.KEY_IS_DEMO_MODE, isDemoMode)
            .putInt(Constants.KEY_USER_ID, user.id)
            .putString(Constants.KEY_USER_NAME, user.name)
            .putString(Constants.KEY_USER_EMAIL, user.email)
            .putString(Constants.KEY_USER_PHONE, user.phone)
            .putString(Constants.KEY_USER_ADDRESS, user.housingAddress)
            .putString(Constants.KEY_USER_ROLE, user.role)
            .putString(Constants.KEY_USER_TOKEN, user.token)
            .apply()
    }

    fun updateUserProfile(user: User) {
        prefs.edit()
            .putString(Constants.KEY_USER_NAME, user.name)
            .putString(Constants.KEY_USER_PHONE, user.phone)
            .putString(Constants.KEY_USER_ADDRESS, user.housingAddress)
            .apply()
    }

    fun getUser(): User? {
        if (!isLoggedIn()) return null
        return User(
            id = prefs.getInt(Constants.KEY_USER_ID, 0),
            name = prefs.getString(Constants.KEY_USER_NAME, "") ?: "",
            email = prefs.getString(Constants.KEY_USER_EMAIL, "") ?: "",
            phone = prefs.getString(Constants.KEY_USER_PHONE, "") ?: "",
            housingAddress = prefs.getString(Constants.KEY_USER_ADDRESS, "") ?: "",
            role = prefs.getString(Constants.KEY_USER_ROLE, "user") ?: "user",
            token = prefs.getString(Constants.KEY_USER_TOKEN, "") ?: ""
        )
    }

    fun getToken(): String {
        return prefs.getString(Constants.KEY_USER_TOKEN, "") ?: ""
    }

    fun isDemoMode(): Boolean {
        return prefs.getBoolean(Constants.KEY_IS_DEMO_MODE, false)
    }

    fun isLoggedIn(): Boolean {
        val loggedFlag = prefs.getBoolean(Constants.KEY_IS_LOGGED_IN, false)
        if (!loggedFlag) return false
        return isDemoMode() || getToken().isNotBlank()
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}
