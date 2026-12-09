package com.example.penjualanfurnitureperumahan.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.penjualanfurnitureperumahan.MainActivity
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.ActivityPinLockBinding
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import com.example.penjualanfurnitureperumahan.utils.SettingsManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PinLockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPinLockBinding
    private lateinit var settingsManager: SettingsManager
    private lateinit var sessionManager: SessionManager

    private var mode: String = MODE_RESUME
    private var stage: Int = STAGE_ENTER
    private var firstEnteredPin: String = ""
    private val currentInput = StringBuilder()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPinLockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.pinRoot) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left + 24, bars.top + 16, bars.right + 24, bars.bottom + 16)
            insets
        }

        settingsManager = SettingsManager(this)
        sessionManager = SessionManager(this)
        mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_RESUME

        configureInitialStage()
        setupKeypad()
        setupActions()
        updateDots()
    }

    private fun configureInitialStage() {
        val isManagementMode = mode == MODE_CREATE || mode == MODE_CHANGE || mode == MODE_DISABLE
        binding.btnPinClose.visibility = if (isManagementMode) View.VISIBLE else View.INVISIBLE
        binding.tvForgotPin.visibility = if (isManagementMode) View.GONE else View.VISIBLE

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isManagementMode) {
                    setResult(RESULT_CANCELED)
                    finish()
                }
                // Block back press during unlock modes
            }
        })

        stage = when (mode) {
            MODE_CREATE -> STAGE_NEW_PIN
            MODE_CHANGE -> STAGE_VERIFY_OLD
            MODE_DISABLE -> STAGE_VERIFY_DISABLE
            else -> STAGE_UNLOCK
        }
        updateHeaderText()
    }

    private fun updateHeaderText() {
        binding.tvPinError.text = ""
        when (stage) {
            STAGE_UNLOCK -> {
                val userName = sessionManager.getUser()?.name ?: "Pengguna"
                binding.tvPinTitle.text = "Masukkan PIN Keamanan"
                binding.tvPinSubtitle.text = "Halo $userName, masukkan 6 digit PIN Anda"
            }
            STAGE_VERIFY_OLD -> {
                binding.tvPinTitle.text = "Verifikasi PIN Saat Ini"
                binding.tvPinSubtitle.text = "Masukkan PIN lama sebelum membuat PIN baru"
            }
            STAGE_VERIFY_DISABLE -> {
                binding.tvPinTitle.text = "Nonaktifkan Kunci PIN"
                binding.tvPinSubtitle.text = "Masukkan 6 digit PIN Anda untuk menonaktifkan"
            }
            STAGE_NEW_PIN -> {
                binding.tvPinTitle.text = "Buat PIN Baru"
                binding.tvPinSubtitle.text = "Masukkan 6 digit angka yang mudah Anda ingat"
            }
            STAGE_CONFIRM_PIN -> {
                binding.tvPinTitle.text = "Konfirmasi PIN Baru"
                binding.tvPinSubtitle.text = "Masukkan ulang 6 digit PIN yang sama"
            }
        }
    }

    private fun setupKeypad() {
        val digitButtons = listOf(
            binding.btnKey0 to '0',
            binding.btnKey1 to '1',
            binding.btnKey2 to '2',
            binding.btnKey3 to '3',
            binding.btnKey4 to '4',
            binding.btnKey5 to '5',
            binding.btnKey6 to '6',
            binding.btnKey7 to '7',
            binding.btnKey8 to '8',
            binding.btnKey9 to '9'
        )
        digitButtons.forEach { (btn, ch) ->
            btn.setOnClickListener { onDigitPressed(ch) }
        }

        binding.btnKeyBackspace.setOnClickListener {
            if (currentInput.isNotEmpty()) {
                currentInput.deleteCharAt(currentInput.length - 1)
                binding.tvPinError.text = ""
                updateDots()
            }
        }

        binding.btnKeyClear.setOnClickListener {
            currentInput.clear()
            binding.tvPinError.text = ""
            updateDots()
        }
    }

    private fun setupActions() {
        binding.btnPinClose.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        binding.tvForgotPin.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Lupa PIN Keamanan?")
                .setMessage("Untuk keamanan akun, Anda perlu keluar dan masuk ulang dengan email serta kata sandi. Kunci PIN akan diatur ulang.")
                .setPositiveButton("Keluar & Masuk Ulang") { _, _ ->
                    settingsManager.disablePin()
                    sessionManager.logout()
                    val intent = Intent(this, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun onDigitPressed(digit: Char) {
        if (currentInput.length >= PIN_LENGTH) return
        currentInput.append(digit)
        binding.tvPinError.text = ""
        updateDots()

        if (currentInput.length == PIN_LENGTH) {
            handlePinComplete(currentInput.toString())
        }
    }

    private fun handlePinComplete(entered: String) {
        when (stage) {
            STAGE_UNLOCK -> {
                if (settingsManager.verifyPin(entered)) {
                    if (mode == MODE_LAUNCH) {
                        val user = sessionManager.getUser()
                        val target = if (user?.role.equals("admin", ignoreCase = true)) {
                            AdminDashboardActivity::class.java
                        } else {
                            MainActivity::class.java
                        }
                        startActivity(
                            Intent(this, target).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                        )
                    } else {
                        setResult(RESULT_OK)
                    }
                    finish()
                } else {
                    showWrongPin("PIN salah. Silakan coba lagi.")
                }
            }
            STAGE_VERIFY_OLD -> {
                if (settingsManager.verifyPin(entered)) {
                    currentInput.clear()
                    stage = STAGE_NEW_PIN
                    updateHeaderText()
                    updateDots()
                } else {
                    showWrongPin("PIN saat ini tidak sesuai.")
                }
            }
            STAGE_VERIFY_DISABLE -> {
                if (settingsManager.verifyPin(entered)) {
                    settingsManager.disablePin()
                    Toast.makeText(this, "Kunci PIN dinonaktifkan", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    showWrongPin("PIN salah. Gagal menonaktifkan.")
                }
            }
            STAGE_NEW_PIN -> {
                firstEnteredPin = entered
                currentInput.clear()
                stage = STAGE_CONFIRM_PIN
                updateHeaderText()
                updateDots()
            }
            STAGE_CONFIRM_PIN -> {
                if (entered == firstEnteredPin) {
                    settingsManager.savePin(entered)
                    Toast.makeText(this, "PIN keamanan berhasil disimpan", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    firstEnteredPin = ""
                    currentInput.clear()
                    stage = STAGE_NEW_PIN
                    updateHeaderText()
                    updateDots()
                    binding.tvPinError.text = "Konfirmasi PIN tidak cocok. Silakan ulangi."
                }
            }
        }
    }

    private fun showWrongPin(message: String) {
        currentInput.clear()
        updateDots()
        binding.tvPinError.text = message
        binding.layoutPinDots.animate()
            .translationX(16f)
            .setDuration(55)
            .withEndAction {
                binding.layoutPinDots.animate()
                    .translationX(-16f)
                    .setDuration(55)
                    .withEndAction {
                        binding.layoutPinDots.animate().translationX(0f).setDuration(55).start()
                    }
                    .start()
            }
            .start()
    }

    private fun updateDots() {
        val dots = listOf(
            binding.pinDot1,
            binding.pinDot2,
            binding.pinDot3,
            binding.pinDot4,
            binding.pinDot5,
            binding.pinDot6
        )
        dots.forEachIndexed { idx, view ->
            view.setBackgroundResource(
                if (idx < currentInput.length) R.drawable.bg_pin_dot_filled
                else R.drawable.bg_pin_dot_empty
            )
        }
    }

    companion object {
        const val EXTRA_MODE = "extra_pin_mode"
        const val MODE_LAUNCH = "launch"
        const val MODE_RESUME = "resume"
        const val MODE_CREATE = "create"
        const val MODE_CHANGE = "change"
        const val MODE_DISABLE = "disable"

        private const val PIN_LENGTH = 6
        private const val STAGE_ENTER = 0
        private const val STAGE_UNLOCK = 1
        private const val STAGE_VERIFY_OLD = 2
        private const val STAGE_VERIFY_DISABLE = 3
        private const val STAGE_NEW_PIN = 4
        private const val STAGE_CONFIRM_PIN = 5
    }
}
