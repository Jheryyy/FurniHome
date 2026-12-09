package com.example.penjualanfurnitureperumahan.utils

import android.os.Build
import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.Response

object NetworkUtils {
    private val gson = Gson()

    fun isEmulator(): Boolean {
        val fingerprint = Build.FINGERPRINT.orEmpty()
        val model = Build.MODEL.orEmpty()
        val manufacturer = Build.MANUFACTURER.orEmpty()
        val brand = Build.BRAND.orEmpty()
        val device = Build.DEVICE.orEmpty()
        val product = Build.PRODUCT.orEmpty()

        return fingerprint.startsWith("generic") ||
            fingerprint.startsWith("unknown") ||
            model.contains("google_sdk") ||
            model.contains("Emulator") ||
            model.contains("Android SDK built for x86") ||
            manufacturer.contains("Genymotion") ||
            (brand.startsWith("generic") && device.startsWith("generic")) ||
            product == "google_sdk" ||
            product.contains("sdk_gphone") ||
            product.contains("vbox86p") ||
            product.contains("emulator")
    }

    fun parseErrorMessage(response: Response<*>, fallback: String): String {
        return try {
            val raw = response.errorBody()?.string()
            if (!raw.isNullOrBlank()) {
                val json = gson.fromJson(raw, JsonObject::class.java)
                val msg = json?.get("message")?.asString
                if (!msg.isNullOrBlank()) return msg
            }
            fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
