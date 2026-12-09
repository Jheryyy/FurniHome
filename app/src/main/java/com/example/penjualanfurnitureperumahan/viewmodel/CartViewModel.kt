package com.example.penjualanfurnitureperumahan.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.penjualanfurnitureperumahan.model.CartItem
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.example.penjualanfurnitureperumahan.repository.CartRepository
import kotlinx.coroutines.launch

class CartViewModel(private val repository: CartRepository) : ViewModel() {

    private val _cartItems = MutableLiveData<List<CartItem>>()
    val cartItems: LiveData<List<CartItem>> = _cartItems

    private val _subtotal = MutableLiveData<Long>(0)
    val subtotal: LiveData<Long> = _subtotal

    init {
        viewModelScope.launch {
            repository.cartItems.collect { items ->
                _cartItems.value = items
                _subtotal.value = repository.getSubtotal()
            }
        }
    }

    fun addToCart(furniture: Furniture, quantity: Int = 1, variant: String? = null) {
        repository.addToCart(furniture, quantity, variant)
    }

    fun increaseQuantity(itemKey: String) {
        repository.increaseQuantity(itemKey)
    }

    fun decreaseQuantity(itemKey: String) {
        repository.decreaseQuantity(itemKey)
    }

    fun removeItem(itemKey: String) {
        repository.removeItem(itemKey)
    }

    fun clearCart() {
        repository.clearCart()
    }
}
