package com.example.penjualanfurnitureperumahan.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.penjualanfurnitureperumahan.local.LocalDatabaseHelper
import com.example.penjualanfurnitureperumahan.network.ApiClient
import com.example.penjualanfurnitureperumahan.repository.AdminRepository
import com.example.penjualanfurnitureperumahan.repository.CartRepository
import com.example.penjualanfurnitureperumahan.repository.FurnitureRepository
import com.example.penjualanfurnitureperumahan.repository.OrderRepository
import com.example.penjualanfurnitureperumahan.repository.UserRepository
import com.example.penjualanfurnitureperumahan.utils.SessionManager

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val appContext = context.applicationContext
        val apiService = ApiClient.getApiService(appContext)
        val sessionManager = SessionManager(appContext)
        val localDb = LocalDatabaseHelper.getInstance(appContext)

        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(UserRepository(apiService, sessionManager)) as T
            }
            modelClass.isAssignableFrom(FurnitureViewModel::class.java) -> {
                FurnitureViewModel(FurnitureRepository(apiService, localDb, sessionManager)) as T
            }
            modelClass.isAssignableFrom(CartViewModel::class.java) -> {
                CartViewModel(CartRepository.getInstance(appContext)) as T
            }
            modelClass.isAssignableFrom(OrderViewModel::class.java) -> {
                OrderViewModel(OrderRepository(apiService, sessionManager)) as T
            }
            modelClass.isAssignableFrom(AdminViewModel::class.java) -> {
                AdminViewModel(AdminRepository(apiService, sessionManager)) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
