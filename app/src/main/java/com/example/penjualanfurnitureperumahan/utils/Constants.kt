package com.example.penjualanfurnitureperumahan.utils

object Constants {
    const val BASE_URL = "http://10.0.2.2/furniture_api/"
    const val LAN_BASE_URL = "http://192.168.100.32/furniture_api/"
    const val LOCALHOST_BASE_URL = "http://127.0.0.1/furniture_api/"
    const val PREF_NAME = "furniture_user_pref"
    const val PREF_SETTINGS = "furniture_settings_pref"

    const val KEY_IS_LOGGED_IN = "is_logged_in"
    const val KEY_IS_DEMO_MODE = "is_demo_mode"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_NAME = "user_name"
    const val KEY_USER_EMAIL = "user_email"
    const val KEY_USER_PHONE = "user_phone"
    const val KEY_USER_ADDRESS = "user_address"
    const val KEY_USER_ROLE = "user_role"
    const val KEY_USER_TOKEN = "user_token"

    // Settings keys
    const val KEY_THEME_MODE = "theme_mode"
    const val KEY_LANGUAGE = "language_code"
    const val KEY_NOTIF_ORDERS = "notif_orders"
    const val KEY_NOTIF_PROMO = "notif_promo"
    const val KEY_CUSTOM_BASE_URL = "custom_base_url"
    const val KEY_APP_PIN_ENABLED = "app_pin_enabled"
    const val KEY_APP_PIN_HASH = "app_pin_hash"

    const val THEME_SYSTEM = "system"
    const val THEME_LIGHT = "light"
    const val THEME_DARK = "dark"

    const val LANG_ID = "id"
    const val LANG_EN = "en"

    val CATEGORIES = listOf("Semua", "Sofa", "Meja", "Lemari", "Kasur", "Paket Rumah")
    val HOUSE_TYPES = listOf("Semua Tipe", "Tipe 36", "Tipe 45", "Tipe 60")

    const val STATUS_PENDING = "Pending"
    const val STATUS_DIPROSES = "Diproses"
    const val STATUS_DIKIRIM = "Dikirim"
    const val STATUS_SELESAI = "Selesai"
    const val STATUS_DIBATALKAN = "Dibatalkan"

    const val PAYMENT_TRANSFER = "Transfer Bank (BCA / Mandiri / BRI)"
    const val PAYMENT_COD = "Cash on Delivery (Bayar di Tempat)"
}
