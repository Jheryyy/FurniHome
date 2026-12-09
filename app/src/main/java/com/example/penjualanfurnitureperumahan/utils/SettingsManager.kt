package com.example.penjualanfurnitureperumahan.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.security.MessageDigest

class SettingsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(Constants.PREF_SETTINGS, Context.MODE_PRIVATE)

    fun getThemeMode(): String {
        return prefs.getString(Constants.KEY_THEME_MODE, Constants.THEME_SYSTEM) ?: Constants.THEME_SYSTEM
    }

    fun setThemeMode(mode: String) {
        prefs.edit().putString(Constants.KEY_THEME_MODE, mode).apply()
        applyTheme(mode)
    }

    fun applyTheme(mode: String = getThemeMode()) {
        val nightMode = when (mode) {
            Constants.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            Constants.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }

    fun getLanguage(): String {
        return prefs.getString(Constants.KEY_LANGUAGE, Constants.LANG_ID) ?: Constants.LANG_ID
    }

    fun setLanguage(langCode: String) {
        prefs.edit().putString(Constants.KEY_LANGUAGE, langCode).apply()
        applyLanguage(langCode)
    }

    fun applyLanguage(langCode: String = getLanguage()) {
        val tag = if (langCode == Constants.LANG_EN) "en" else "id"
        val locales = LocaleListCompat.forLanguageTags(tag)
        if (AppCompatDelegate.getApplicationLocales() != locales) {
            AppCompatDelegate.setApplicationLocales(locales)
        }
    }

    fun isOrderNotifEnabled(): Boolean {
        return prefs.getBoolean(Constants.KEY_NOTIF_ORDERS, true)
    }

    fun setOrderNotifEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(Constants.KEY_NOTIF_ORDERS, enabled).apply()
    }

    fun isPromoNotifEnabled(): Boolean {
        return prefs.getBoolean(Constants.KEY_NOTIF_PROMO, true)
    }

    fun setPromoNotifEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(Constants.KEY_NOTIF_PROMO, enabled).apply()
    }

    fun getDefaultBaseUrl(): String {
        return if (NetworkUtils.isEmulator()) Constants.BASE_URL else Constants.LAN_BASE_URL
    }

    fun getBaseUrl(): String {
        val defaultUrl = getDefaultBaseUrl()
        val raw = prefs.getString(Constants.KEY_CUSTOM_BASE_URL, null)?.trim()
        val url = when {
            raw.isNullOrBlank() -> defaultUrl
            raw == Constants.BASE_URL && !NetworkUtils.isEmulator() -> Constants.LAN_BASE_URL
            else -> raw
        }
        return if (url.endsWith("/")) url else "$url/"
    }

    fun setBaseUrl(url: String) {
        val trimmed = url.trim()
        val normalized = when {
            trimmed.isBlank() -> getDefaultBaseUrl()
            !trimmed.startsWith("http://") && !trimmed.startsWith("https://") -> "http://$trimmed"
            else -> trimmed
        }
        val finalUrl = if (normalized.endsWith("/")) normalized else "$normalized/"
        prefs.edit().putString(Constants.KEY_CUSTOM_BASE_URL, finalUrl).apply()
    }

    fun hasPin(): Boolean {
        return !prefs.getString(Constants.KEY_APP_PIN_HASH, null).isNullOrBlank()
    }

    fun isPinEnabled(): Boolean {
        return prefs.getBoolean(Constants.KEY_APP_PIN_ENABLED, false) && hasPin()
    }

    fun savePin(pin: String) {
        val hash = Companion.hashPin(pin)
        prefs.edit()
            .putString(Constants.KEY_APP_PIN_HASH, hash)
            .putBoolean(Constants.KEY_APP_PIN_ENABLED, true)
            .apply()
    }

    fun verifyPin(pin: String): Boolean {
        val savedHash = prefs.getString(Constants.KEY_APP_PIN_HASH, null) ?: return false
        return savedHash == Companion.hashPin(pin)
    }

    fun disablePin() {
        prefs.edit()
            .remove(Constants.KEY_APP_PIN_HASH)
            .putBoolean(Constants.KEY_APP_PIN_ENABLED, false)
            .apply()
    }

    fun applyAll() {
        applyTheme()
        applyLanguage()
    }

    companion object {
        fun isValidPinFormat(pin: String): Boolean =
            pin.length == 6 && pin.all { it.isDigit() }

        fun hashPin(pin: String): String {
            val bytes = MessageDigest.getInstance("SHA-256")
                .digest("FurniHomePin::$pin".toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
