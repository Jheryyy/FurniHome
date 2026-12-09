package com.example.penjualanfurnitureperumahan.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.penjualanfurnitureperumahan.databinding.ActivityEditProfileBinding
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.viewmodel.AuthViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private val viewModel: AuthViewModel by viewModels { ViewModelFactory(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarEditProfile.setNavigationOnClickListener { finish() }

        val user = viewModel.getCurrentUser()
        if (user != null) {
            binding.etEditName.setText(user.name)
            binding.etEditPhone.setText(user.phone)
            binding.etEditAddress.setText(user.housingAddress)
        }

        binding.btnSaveProfile.setOnClickListener {
            val name = binding.etEditName.text?.toString()?.trim() ?: ""
            val phone = binding.etEditPhone.text?.toString()?.trim() ?: ""
            val address = binding.etEditAddress.text?.toString()?.trim() ?: ""
            val curPwd = binding.etEditCurrentPassword.text?.toString()?.trim()
            val newPwd = binding.etEditNewPassword.text?.toString()?.trim()
            viewModel.updateProfile(name, phone, address, curPwd, newPwd)
        }

        viewModel.updateProfileState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressEditProfile.visibility = View.VISIBLE
                    binding.btnSaveProfile.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressEditProfile.visibility = View.GONE
                    binding.btnSaveProfile.isEnabled = true
                    Toast.makeText(this, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    viewModel.resetUpdateProfileState()
                    finish()
                }
                is Resource.Error -> {
                    binding.progressEditProfile.visibility = View.GONE
                    binding.btnSaveProfile.isEnabled = true
                    Toast.makeText(this, resource.message ?: "Gagal memperbarui profil", Toast.LENGTH_LONG).show()
                    viewModel.resetUpdateProfileState()
                }
                null -> {}
            }
        }
    }
}
