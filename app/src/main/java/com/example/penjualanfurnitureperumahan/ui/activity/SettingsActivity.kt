package com.example.penjualanfurnitureperumahan.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.ActivitySettingsBinding
import com.example.penjualanfurnitureperumahan.local.LocalDatabaseHelper
import com.example.penjualanfurnitureperumahan.network.ApiClient
import com.example.penjualanfurnitureperumahan.repository.CartRepository
import com.example.penjualanfurnitureperumahan.utils.Constants
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import com.example.penjualanfurnitureperumahan.utils.SettingsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var settingsManager: SettingsManager

    private val pinActivityLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        updatePinUiState()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        settingsManager = SettingsManager(this)
        binding.toolbarSettings.setNavigationOnClickListener { finish() }

        loadInitialValues()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        updatePinUiState()
    }

    private fun loadInitialValues() {
        when (settingsManager.getThemeMode()) {
            Constants.THEME_LIGHT -> binding.chipThemeLight.isChecked = true
            Constants.THEME_DARK -> binding.chipThemeDark.isChecked = true
            else -> binding.chipThemeSystem.isChecked = true
        }

        if (settingsManager.getLanguage() == Constants.LANG_EN) {
            binding.chipLangEn.isChecked = true
        } else {
            binding.chipLangId.isChecked = true
        }

        binding.swNotifOrders.isChecked = settingsManager.isOrderNotifEnabled()
        binding.swNotifPromo.isChecked = settingsManager.isPromoNotifEnabled()

        val isAdmin = SessionManager(this).getUser()?.role.equals("admin", ignoreCase = true)
        binding.cardServerBackend.visibility = if (isAdmin) View.VISIBLE else View.GONE
        if (isAdmin) {
            binding.etServerBaseUrl.setText(settingsManager.getBaseUrl())
        }

        updatePinUiState()
    }

    private fun updatePinUiState() {
        val pinActive = settingsManager.isPinEnabled()
        binding.swAppPin.setOnCheckedChangeListener(null)
        binding.swAppPin.isChecked = pinActive
        binding.swAppPin.setOnCheckedChangeListener { _, isChecked ->
            val mode = if (isChecked) PinLockActivity.MODE_CREATE else PinLockActivity.MODE_DISABLE
            pinActivityLauncher.launch(
                Intent(this, PinLockActivity::class.java).putExtra(PinLockActivity.EXTRA_MODE, mode)
            )
        }

        binding.btnChangePin.visibility = if (pinActive) View.VISIBLE else View.GONE
        binding.tvPinStatus.text = if (pinActive) {
            "Kunci PIN aktif. Aplikasi akan meminta 6 digit PIN saat dibuka."
        } else {
            "PIN belum aktif. Aktifkan untuk keamanan tambahan."
        }
        binding.tvPinStatus.setTextColor(
            ContextCompat.getColor(
                this,
                if (pinActive) R.color.status_selesai_text else R.color.text_secondary
            )
        )
    }

    private fun setupListeners() {
        binding.chipGroupTheme.setOnCheckedStateChangeListener { _, checkedIds ->
            val selected = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val mode = when (selected) {
                R.id.chipThemeLight -> Constants.THEME_LIGHT
                R.id.chipThemeDark -> Constants.THEME_DARK
                else -> Constants.THEME_SYSTEM
            }
            if (mode != settingsManager.getThemeMode()) {
                settingsManager.setThemeMode(mode)
            }
        }

        binding.chipGroupLanguage.setOnCheckedStateChangeListener { _, checkedIds ->
            val selected = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val lang = if (selected == R.id.chipLangEn) Constants.LANG_EN else Constants.LANG_ID
            if (lang != settingsManager.getLanguage()) {
                settingsManager.setLanguage(lang)
            }
        }

        binding.btnChangePin.setOnClickListener {
            pinActivityLauncher.launch(
                Intent(this, PinLockActivity::class.java)
                    .putExtra(PinLockActivity.EXTRA_MODE, PinLockActivity.MODE_CHANGE)
            )
        }

        binding.swNotifOrders.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.setOrderNotifEnabled(isChecked)
        }

        binding.swNotifPromo.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.setPromoNotifEnabled(isChecked)
        }

        binding.chipPresetLan.setOnClickListener {
            binding.etServerBaseUrl.setText(Constants.LAN_BASE_URL)
        }

        binding.chipPresetEmulator.setOnClickListener {
            binding.etServerBaseUrl.setText(Constants.BASE_URL)
        }

        binding.chipPresetLocalhost.setOnClickListener {
            binding.etServerBaseUrl.setText(Constants.LOCALHOST_BASE_URL)
        }

        binding.btnSaveServerUrl.setOnClickListener {
            val rawUrl = binding.etServerBaseUrl.text?.toString()?.trim() ?: ""
            settingsManager.setBaseUrl(rawUrl)
            ApiClient.reset()
            binding.etServerBaseUrl.setText(settingsManager.getBaseUrl())
            Toast.makeText(this, "URL server disimpan: ${settingsManager.getBaseUrl()}", Toast.LENGTH_SHORT).show()
        }

        binding.btnTestConnection.setOnClickListener {
            val rawUrl = binding.etServerBaseUrl.text?.toString()?.trim() ?: ""
            settingsManager.setBaseUrl(rawUrl)
            ApiClient.reset()
            testServerConnection(settingsManager.getBaseUrl())
        }

        binding.btnClearLocalCart.setOnClickListener {
            CartRepository.getInstance(this).clearCart()
            Toast.makeText(this, "Keranjang lokal berhasil dibersihkan", Toast.LENGTH_SHORT).show()
        }

        binding.btnClearLocalWishlist.setOnClickListener {
            LocalDatabaseHelper.getInstance(this).replaceWishlist(emptyList())
            Toast.makeText(this, "Wishlist lokal berhasil dibersihkan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun testServerConnection(baseUrl: String) {
        binding.tvConnectionStatus.visibility = View.VISIBLE
        binding.tvConnectionStatus.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        binding.tvConnectionStatus.text = "Menguji koneksi ke ${baseUrl}get_furniture.php..."
        binding.btnTestConnection.isEnabled = false

        lifecycleScope.launch {
            val resultText: Pair<Boolean, String> = withContext(Dispatchers.IO) {
                val start = System.currentTimeMillis()
                try {
                    val client = OkHttpClient.Builder()
                        .connectTimeout(5, TimeUnit.SECONDS)
                        .readTimeout(5, TimeUnit.SECONDS)
                        .build()
                    val req = Request.Builder().url("${baseUrl}get_furniture.php").get().build()
                    client.newCall(req).execute().use { resp ->
                        val ms = System.currentTimeMillis() - start
                        if (resp.isSuccessful) {
                            Pair(true, "Terhubung ke API (HTTP ${resp.code} • ${ms} ms)")
                        } else {
                            Pair(false, "Server merespons HTTP ${resp.code} (${ms} ms)")
                        }
                    }
                } catch (e: Exception) {
                    Pair(false, "Tidak terjangkau: ${e.localizedMessage ?: "Server tidak merespons"}")
                }
            }
            binding.btnTestConnection.isEnabled = true
            binding.tvConnectionStatus.text = resultText.second
            binding.tvConnectionStatus.setTextColor(
                ContextCompat.getColor(
                    this@SettingsActivity,
                    if (resultText.first) R.color.status_selesai_text else R.color.error
                )
            )
        }
    }
}
