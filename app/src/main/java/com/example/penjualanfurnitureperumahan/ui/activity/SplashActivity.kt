package com.example.penjualanfurnitureperumahan.ui.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.penjualanfurnitureperumahan.MainActivity
import com.example.penjualanfurnitureperumahan.databinding.ActivitySplashBinding
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import com.example.penjualanfurnitureperumahan.utils.SettingsManager

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Handler(Looper.getMainLooper()).postDelayed({
            navigateNext()
        }, 1200)
    }

    private fun navigateNext() {
        val sessionManager = SessionManager(this)
        val settingsManager = SettingsManager(this)

        val intent = when {
            !sessionManager.isLoggedIn() -> Intent(this, LoginActivity::class.java)
            settingsManager.isPinEnabled() -> Intent(this, PinLockActivity::class.java).apply {
                putExtra(PinLockActivity.EXTRA_MODE, PinLockActivity.MODE_LAUNCH)
            }
            sessionManager.getUser()?.role.equals("admin", ignoreCase = true) ->
                Intent(this, AdminDashboardActivity::class.java)
            else -> Intent(this, MainActivity::class.java)
        }

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
