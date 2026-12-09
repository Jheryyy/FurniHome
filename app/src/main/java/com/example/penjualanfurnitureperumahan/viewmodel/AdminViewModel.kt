package com.example.penjualanfurnitureperumahan.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.penjualanfurnitureperumahan.model.AdminDashboardStats
import com.example.penjualanfurnitureperumahan.model.AdminFurnitureRequest
import com.example.penjualanfurnitureperumahan.model.AdminPromoRequest
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.example.penjualanfurnitureperumahan.model.Order
import com.example.penjualanfurnitureperumahan.model.Promo
import com.example.penjualanfurnitureperumahan.repository.AdminRepository
import com.example.penjualanfurnitureperumahan.utils.Resource
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: AdminRepository) : ViewModel() {

    private val _dashboardState = MutableLiveData<Resource<AdminDashboardStats>>()
    val dashboardState: LiveData<Resource<AdminDashboardStats>> = _dashboardState

    private val _ordersState = MutableLiveData<Resource<List<Order>>>()
    val ordersState: LiveData<Resource<List<Order>>> = _ordersState

    private val _catalogState = MutableLiveData<Resource<List<Furniture>>>()
    val catalogState: LiveData<Resource<List<Furniture>>> = _catalogState

    private val _promosState = MutableLiveData<Resource<List<Promo>>>()
    val promosState: LiveData<Resource<List<Promo>>> = _promosState

    private val _actionResult = MutableLiveData<Resource<String>?>()
    val actionResult: LiveData<Resource<String>?> = _actionResult

    fun loadAll() {
        loadDashboard()
        loadOrders()
        loadCatalog()
        loadPromos()
    }

    fun loadDashboard() {
        _dashboardState.value = Resource.Loading()
        viewModelScope.launch {
            _dashboardState.value = repository.getDashboardStats()
        }
    }

    fun loadOrders() {
        _ordersState.value = Resource.Loading()
        viewModelScope.launch {
            _ordersState.value = repository.getAllOrders()
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        _actionResult.value = Resource.Loading()
        viewModelScope.launch {
            val res = repository.updateOrderStatus(orderId, newStatus)
            _actionResult.value = res
            if (res is Resource.Success) {
                loadOrders()
                loadDashboard()
                loadCatalog()
            }
        }
    }

    fun loadCatalog() {
        _catalogState.value = Resource.Loading()
        viewModelScope.launch {
            _catalogState.value = repository.getCatalog()
        }
    }

    fun saveFurniture(request: AdminFurnitureRequest) {
        _actionResult.value = Resource.Loading()
        viewModelScope.launch {
            val res = repository.saveFurniture(request)
            _actionResult.value = res
            if (res is Resource.Success) {
                loadCatalog()
                loadDashboard()
            }
        }
    }

    fun deleteFurniture(id: Int) {
        _actionResult.value = Resource.Loading()
        viewModelScope.launch {
            val res = repository.deleteFurniture(id)
            _actionResult.value = res
            if (res is Resource.Success) {
                loadCatalog()
                loadDashboard()
            }
        }
    }

    fun updateStock(id: Int, newStock: Int) {
        _actionResult.value = Resource.Loading()
        viewModelScope.launch {
            val res = repository.updateStock(id, newStock)
            _actionResult.value = res
            if (res is Resource.Success) {
                loadCatalog()
                loadDashboard()
            }
        }
    }

    fun loadPromos() {
        _promosState.value = Resource.Loading()
        viewModelScope.launch {
            _promosState.value = repository.getAllPromos()
        }
    }

    fun savePromo(request: AdminPromoRequest) {
        _actionResult.value = Resource.Loading()
        viewModelScope.launch {
            val res = repository.savePromo(request)
            _actionResult.value = res
            if (res is Resource.Success) {
                loadPromos()
                loadDashboard()
            }
        }
    }

    fun togglePromo(promo: Promo) {
        _actionResult.value = Resource.Loading()
        viewModelScope.launch {
            val res = repository.togglePromo(promo)
            _actionResult.value = res
            if (res is Resource.Success) {
                loadPromos()
                loadDashboard()
            }
        }
    }

    fun deletePromo(promo: Promo) {
        _actionResult.value = Resource.Loading()
        viewModelScope.launch {
            val res = repository.deletePromo(promo)
            _actionResult.value = res
            if (res is Resource.Success) {
                loadPromos()
                loadDashboard()
            }
        }
    }

    fun resetActionResult() {
        _actionResult.value = null
    }
}
