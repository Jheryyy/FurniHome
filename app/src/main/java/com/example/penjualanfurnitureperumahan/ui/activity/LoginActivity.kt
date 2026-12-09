package com.example.penjualanfurnitureperumahan.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.penjualanfurnitureperumahan.MainActivity
import com.example.penjualanfurnitureperumahan.databinding.ActivityLoginBinding
import com.example.penjualanfurnitureperumahan.model.User
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.utils.SettingsManager
import com.example.penjualanfurnitureperumahan.viewmodel.AuthViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels {
        ViewModelFactory(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (viewModel.isLoggedIn()) {
            navigateAfterLogin(viewModel.getCurrentUser())
            return
        }

        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.loginRoot) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener { submitLogin() }

        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitLogin()
                true
            } else {
                false
            }
        }

        binding.tvToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun submitLogin() {
        val email = binding.etEmail.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString()?.trim() ?: ""

        var hasError = false
        if (email.isBlank()) {
            binding.tilEmail.error = "Email wajib diisi"
            hasError = true
        } else {
            binding.tilEmail.error = null
        }

        if (password.isBlank()) {
            binding.tilPassword.error = "Kata sandi wajib diisi"
            hasError = true
        } else {
            binding.tilPassword.error = null
        }

        if (!hasError) {
            viewModel.login(email, password)
        }
    }

    private fun observeViewModel() {
        viewModel.loginState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBarLogin.visibility = View.VISIBLE
                    binding.btnLogin.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBarLogin.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    Toast.makeText(
                        this,
                        "Selamat datang, ${resource.data?.name ?: "Pengguna"}!",
                        Toast.LENGTH_SHORT
                    ).show()
                    navigateAfterLogin(resource.data)
                }
                is Resource.Error -> {
                    binding.progressBarLogin.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    Toast.makeText(
                        this,
                        resource.message ?: "Login gagal",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun navigateAfterLogin(user: User?) {
        val intent = if (SettingsManager(this).isPinEnabled()) {
            Intent(this, PinLockActivity::class.java).apply {
                putExtra(PinLockActivity.EXTRA_MODE, PinLockActivity.MODE_LAUNCH)
            }
        } else {
            val target = if (user?.role.equals("admin", ignoreCase = true)) {
                AdminDashboardActivity::class.java
            } else {
                MainActivity::class.java
            }
            Intent(this, target)
        }
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
