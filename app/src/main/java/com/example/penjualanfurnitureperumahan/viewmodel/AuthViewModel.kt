package com.example.penjualanfurnitureperumahan.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.penjualanfurnitureperumahan.model.User
import com.example.penjualanfurnitureperumahan.repository.UserRepository
import com.example.penjualanfurnitureperumahan.utils.Resource
import kotlinx.coroutines.launch

class AuthViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _loginState = MutableLiveData<Resource<User>>()
    val loginState: LiveData<Resource<User>> = _loginState

    private val _registerState = MutableLiveData<Resource<User>>()
    val registerState: LiveData<Resource<User>> = _registerState

    private val _updateProfileState = MutableLiveData<Resource<User>?>()
    val updateProfileState: LiveData<Resource<User>?> = _updateProfileState

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _loginState.value = Resource.Error("Email dan password tidak boleh kosong")
            return
        }
        _loginState.value = Resource.Loading()
        viewModelScope.launch {
            _loginState.value = userRepository.login(email, pass)
        }
    }

    fun loginDemo(asAdmin: Boolean) {
        _loginState.value = Resource.Loading()
        _loginState.value = userRepository.loginDemo(asAdmin)
    }

    fun register(name: String, email: String, pass: String, phone: String, address: String) {
        if (name.isBlank() || email.isBlank() || pass.isBlank() || phone.isBlank() || address.isBlank()) {
            _registerState.value = Resource.Error("Harap isi semua kolom formulir pendaftaran")
            return
        }
        _registerState.value = Resource.Loading()
        viewModelScope.launch {
            _registerState.value = userRepository.register(name, email, pass, phone, address)
        }
    }

    fun updateProfile(
        name: String,
        phone: String,
        housingAddress: String,
        currentPassword: String? = null,
        newPassword: String? = null
    ) {
        if (name.isBlank() || phone.isBlank() || housingAddress.isBlank()) {
            _updateProfileState.value = Resource.Error("Nama, nomor HP, dan alamat wajib diisi")
            return
        }
        _updateProfileState.value = Resource.Loading()
        viewModelScope.launch {
            _updateProfileState.value = userRepository.updateProfile(
                name = name,
                phone = phone,
                housingAddress = housingAddress,
                currentPassword = currentPassword,
                newPassword = newPassword
            )
        }
    }

    fun resetUpdateProfileState() {
        _updateProfileState.value = null
    }

    fun isLoggedIn(): Boolean = userRepository.isLoggedIn()

    fun isDemoMode(): Boolean = userRepository.isDemoMode()

    fun isAdmin(): Boolean = userRepository.isAdmin()

    fun getCurrentUser(): User? = userRepository.getCurrentUser()

    fun logout() = userRepository.logout()
}
