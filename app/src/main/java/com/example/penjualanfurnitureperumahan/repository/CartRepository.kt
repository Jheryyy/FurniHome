package com.example.penjualanfurnitureperumahan.repository

import android.content.Context
import com.example.penjualanfurnitureperumahan.local.LocalDatabaseHelper
import com.example.penjualanfurnitureperumahan.model.CartItem
import com.example.penjualanfurnitureperumahan.model.Furniture
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CartRepository private constructor(context: Context? = null) {

    private var dbHelper: LocalDatabaseHelper? = context?.applicationContext?.let {
        LocalDatabaseHelper.getInstance(it)
    }

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    init {
        dbHelper?.let {
            _cartItems.value = it.getCartItems()
        }
    }

    fun bindDatabase(context: Context) {
        if (dbHelper == null) {
            val helper = LocalDatabaseHelper.getInstance(context.applicationContext)
            dbHelper = helper
            val saved = helper.getCartItems()
            if (saved.isNotEmpty() && _cartItems.value.isEmpty()) {
                _cartItems.value = saved
            }
        }
    }

    fun addToCart(furniture: Furniture, quantity: Int = 1, variant: String? = null) {
        val chosenVariant = variant?.takeIf { it.isNotBlank() } ?: furniture.variants.firstOrNull()
        val key = "${furniture.id}_${chosenVariant.orEmpty()}"
        val currentList = _cartItems.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.itemKey == key }

        val updatedItem: CartItem
        if (existingIndex >= 0) {
            val existingItem = currentList[existingIndex]
            val newQty = minOf(maxOf(1, furniture.stock), existingItem.quantity + quantity)
            updatedItem = existingItem.copy(furniture = furniture, quantity = newQty)
            currentList[existingIndex] = updatedItem
        } else {
            val safeQty = if (furniture.stock > 0) minOf(quantity, furniture.stock) else quantity
            updatedItem = CartItem(
                id = furniture.id,
                furniture = furniture,
                quantity = maxOf(1, safeQty),
                variant = chosenVariant
            )
            currentList.add(updatedItem)
        }
        _cartItems.value = currentList
        dbHelper?.upsertCartItem(updatedItem)
    }

    fun increaseQuantity(itemKey: String) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.itemKey == itemKey }
        if (index >= 0) {
            val item = currentList[index]
            if (item.quantity < item.furniture.stock) {
                val updated = item.copy(quantity = item.quantity + 1)
                currentList[index] = updated
                _cartItems.value = currentList
                dbHelper?.upsertCartItem(updated)
            }
        }
    }

    fun decreaseQuantity(itemKey: String) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.itemKey == itemKey }
        if (index >= 0) {
            val item = currentList[index]
            if (item.quantity > 1) {
                val updated = item.copy(quantity = item.quantity - 1)
                currentList[index] = updated
                _cartItems.value = currentList
                dbHelper?.upsertCartItem(updated)
            } else {
                currentList.removeAt(index)
                _cartItems.value = currentList
                dbHelper?.deleteCartItem(itemKey)
            }
        }
    }

    fun removeItem(itemKey: String) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.itemKey == itemKey }
        if (index >= 0) {
            currentList.removeAt(index)
            _cartItems.value = currentList
            dbHelper?.deleteCartItem(itemKey)
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        dbHelper?.clearCart()
    }

    fun getSubtotal(): Long = _cartItems.value.sumOf { it.subtotal }

    companion object {
        @Volatile
        private var instance: CartRepository? = null

        fun getInstance(context: Context? = null): CartRepository {
            val current = instance
            if (current != null) {
                if (context != null) current.bindDatabase(context)
                return current
            }
            return synchronized(this) {
                val existing = instance
                if (existing != null) {
                    if (context != null) existing.bindDatabase(context)
                    existing
                } else {
                    CartRepository(context).also { instance = it }
                }
            }
        }
    }
}
