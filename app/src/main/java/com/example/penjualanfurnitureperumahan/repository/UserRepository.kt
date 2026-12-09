package com.example.penjualanfurnitureperumahan.repository

import com.example.penjualanfurnitureperumahan.model.LoginRequest
import com.example.penjualanfurnitureperumahan.model.RegisterRequest
import com.example.penjualanfurnitureperumahan.model.UpdateProfileRequest
import com.example.penjualanfurnitureperumahan.model.User
import com.example.penjualanfurnitureperumahan.network.ApiService
import com.example.penjualanfurnitureperumahan.utils.NetworkUtils
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {

    suspend fun login(email: String, pass: String): Resource<User> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.login(LoginRequest(email, pass))
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.user != null) {
                val token = body.token ?: body.user.token
                val userWithToken = body.user.copy(token = token)
                sessionManager.saveUserSession(userWithToken, isDemoMode = false)
                return@withContext Resource.Success(userWithToken)
            }
            val serverMsg = body?.message ?: NetworkUtils.parseErrorMessage(
                response,
                "Email atau kata sandi salah."
            )
            Resource.Error(serverMsg)
        } catch (e: Exception) {
            // If backend Laragon offline, allow known demo credentials seamlessly
            when {
                email.equals("admin@furnihome.id", ignoreCase = true) && pass == "admin123" -> {
                    loginDemo(asAdmin = true)
                }
                email.equals("budi@example.com", ignoreCase = true) && pass == "password123" -> {
                    loginDemo(asAdmin = false)
                }
                else -> {
                    Resource.Error("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
                }
            }
        }
    }

    fun loginDemo(asAdmin: Boolean): Resource<User> {
        val demoUser = if (asAdmin) {
            User(
                id = 2,
                name = "Admin FurniHome",
                email = "admin@furnihome.id",
                phone = "081200009999",
                housingAddress = "Kantor Pemasaran FurniHome Perumahan Griya Indah Asri",
                role = "admin",
                token = "demo-admin-token"
            )
        } else {
            User(
                id = 1,
                name = "Budi Santoso",
                email = "budi@example.com",
                phone = "081234567890",
                housingAddress = "Perumahan Griya Indah Asri Blok D2 No. 15, RT 04/RW 09, Cibinong, Bogor",
                role = "user",
                token = "demo-user-token"
            )
        }
        sessionManager.saveUserSession(demoUser, isDemoMode = true)
        return Resource.Success(demoUser)
    }

    suspend fun register(
        name: String,
        email: String,
        pass: String,
        phone: String,
        address: String
    ): Resource<User> = withContext(Dispatchers.IO) {
        try {
            val req = RegisterRequest(name, email, pass, phone, address)
            val response = apiService.register(req)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                sessionManager.saveUserSession(body.data, isDemoMode = false)
                return@withContext Resource.Success(body.data)
            }
            val serverMsg = body?.message ?: NetworkUtils.parseErrorMessage(
                response,
                "Pendaftaran gagal. Periksa data Anda."
            )
            Resource.Error(serverMsg)
        } catch (e: Exception) {
            val demoUser = User(
                id = (100..999).random(),
                name = name,
                email = email,
                phone = phone,
                housingAddress = address,
                role = "user",
                token = "demo-registered-token"
            )
            sessionManager.saveUserSession(demoUser, isDemoMode = true)
            Resource.Success(demoUser)
        }
    }

    suspend fun updateProfile(
        name: String,
        phone: String,
        housingAddress: String,
        currentPassword: String? = null,
        newPassword: String? = null
    ): Resource<User> = withContext(Dispatchers.IO) {
        val current = sessionManager.getUser()
            ?: return@withContext Resource.Error("Sesi login tidak ditemukan.")

        if (sessionManager.isDemoMode()) {
            val updated = current.copy(name = name, phone = phone, housingAddress = housingAddress)
            sessionManager.updateUserProfile(updated)
            return@withContext Resource.Success(updated)
        }

        try {
            val req = UpdateProfileRequest(
                name = name,
                phone = phone,
                housingAddress = housingAddress,
                currentPassword = currentPassword?.takeIf { it.isNotBlank() },
                newPassword = newPassword?.takeIf { it.isNotBlank() }
            )
            val response = apiService.updateProfile(req)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                sessionManager.updateUserProfile(body.data)
                return@withContext Resource.Success(body.data)
            }
            Resource.Error(
                body?.message ?: NetworkUtils.parseErrorMessage(response, "Gagal memperbarui profil.")
            )
        } catch (e: Exception) {
            Resource.Error("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Error jaringan"}")
        }
    }

    fun getCurrentUser(): User? = sessionManager.getUser()

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    fun isDemoMode(): Boolean = sessionManager.isDemoMode()

    fun isAdmin(): Boolean = sessionManager.getUser()?.role.equals("admin", ignoreCase = true)

    fun logout() = sessionManager.logout()
}
