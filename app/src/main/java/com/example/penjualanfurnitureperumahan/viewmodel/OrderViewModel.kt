package com.example.penjualanfurnitureperumahan.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.penjualanfurnitureperumahan.model.CartItem
import com.example.penjualanfurnitureperumahan.model.Order
import com.example.penjualanfurnitureperumahan.model.Promo
import com.example.penjualanfurnitureperumahan.repository.OrderRepository
import com.example.penjualanfurnitureperumahan.utils.Resource
import kotlinx.coroutines.launch

class OrderViewModel(private val repository: OrderRepository) : ViewModel() {

    private val _ordersState = MutableLiveData<Resource<List<Order>>>()
    val ordersState: LiveData<Resource<List<Order>>> = _ordersState

    private val _createOrderState = MutableLiveData<Resource<String>?>()
    val createOrderState: LiveData<Resource<String>?> = _createOrderState

    private val _promosState = MutableLiveData<Resource<List<Promo>>>()
    val promosState: LiveData<Resource<List<Promo>>> = _promosState

    private val _promoCheckState = MutableLiveData<Resource<Promo>?>()
    val promoCheckState: LiveData<Resource<Promo>?> = _promoCheckState

    private val _updateStatusState = MutableLiveData<Resource<String>?>()
    val updateStatusState: LiveData<Resource<String>?> = _updateStatusState

    private val _uploadProofState = MutableLiveData<Resource<String>?>()
    val uploadProofState: LiveData<Resource<String>?> = _uploadProofState

    fun loadOrders(userId: Int? = null) {
        _ordersState.value = Resource.Loading()
        viewModelScope.launch {
            _ordersState.value = repository.getOrders(userId)
        }
    }

    fun loadPromos() {
        _promosState.value = Resource.Loading()
        viewModelScope.launch {
            _promosState.value = repository.getPromos()
        }
    }

    fun checkPromo(code: String, subtotal: Long) {
        if (code.isBlank()) {
            _promoCheckState.value = Resource.Error("Masukkan kode promo terlebih dahulu")
            return
        }
        _promoCheckState.value = Resource.Loading()
        viewModelScope.launch {
            _promoCheckState.value = repository.checkPromo(code, subtotal)
        }
    }

    fun clearPromoCheck() {
        _promoCheckState.value = null
    }

    fun createOrder(
        userId: Int,
        name: String,
        phone: String,
        address: String,
        paymentMethod: String,
        deliveryDate: String? = null,
        deliverySlot: String? = null,
        deliveryNotes: String? = null,
        promoCode: String? = null,
        totalAmount: Long,
        items: List<CartItem>
    ) {
        if (address.isBlank()) {
            _createOrderState.value = Resource.Error("Alamat pengiriman perumahan tidak boleh kosong")
            return
        }
        if (items.isEmpty()) {
            _createOrderState.value = Resource.Error("Keranjang belanja kosong")
            return
        }
        _createOrderState.value = Resource.Loading()
        viewModelScope.launch {
            _createOrderState.value = repository.createOrder(
                userId = userId,
                customerName = name,
                phone = phone,
                address = address,
                paymentMethod = paymentMethod,
                deliveryDate = deliveryDate,
                deliverySlot = deliverySlot,
                deliveryNotes = deliveryNotes,
                promoCode = promoCode,
                totalAmount = totalAmount,
                items = items
            )
        }
    }

    fun updateOrderStatus(orderId: String, status: String) {
        _updateStatusState.value = Resource.Loading()
        viewModelScope.launch {
            _updateStatusState.value = repository.updateOrderStatus(orderId, status)
        }
    }

    fun uploadPaymentProof(orderId: String, imageBase64: String) {
        _uploadProofState.value = Resource.Loading()
        viewModelScope.launch {
            _uploadProofState.value = repository.uploadPaymentProof(orderId, imageBase64)
        }
    }

    fun resetCreateOrderState() {
        _createOrderState.value = null
    }

    fun resetActionStates() {
        _updateStatusState.value = null
        _uploadProofState.value = null
    }
}
