package com.example.penjualanfurnitureperumahan.repository

import com.example.penjualanfurnitureperumahan.local.DemoDataStore
import com.example.penjualanfurnitureperumahan.model.CartItem
import com.example.penjualanfurnitureperumahan.model.CheckPromoRequest
import com.example.penjualanfurnitureperumahan.model.CreateOrderRequest
import com.example.penjualanfurnitureperumahan.model.Order
import com.example.penjualanfurnitureperumahan.model.OrderItemRequest
import com.example.penjualanfurnitureperumahan.model.Promo
import com.example.penjualanfurnitureperumahan.model.UpdateOrderStatusRequest
import com.example.penjualanfurnitureperumahan.model.UploadProofBase64Request
import com.example.penjualanfurnitureperumahan.network.ApiService
import com.example.penjualanfurnitureperumahan.utils.NetworkUtils
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OrderRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {

    suspend fun getPromos(): Resource<List<Promo>> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.getPromos()
                if (response.isSuccessful && response.body()?.success == true) {
                    return@withContext Resource.Success(response.body()?.data ?: emptyList())
                }
            } catch (_: Exception) {
                // Fallback
            }
        }
        Resource.Success(DemoDataStore.promos.filter { it.isActive == 1 })
    }

    suspend fun checkPromo(code: String, subtotal: Long): Resource<Promo> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.checkPromo(CheckPromoRequest(code.trim().uppercase(), subtotal))
                val body = response.body()
                if (response.isSuccessful && body?.success == true && body.data != null) {
                    return@withContext Resource.Success(body.data)
                }
                return@withContext Resource.Error(
                    body?.message ?: NetworkUtils.parseErrorMessage(response, "Kode promo tidak valid.")
                )
            } catch (_: Exception) {
                // Fallback offline validation
            }
        }

        val res = DemoDataStore.validatePromo(code, subtotal)
        res.fold(
            onSuccess = { Resource.Success(it) },
            onFailure = { Resource.Error(it.message ?: "Kode promo tidak valid.") }
        )
    }

    suspend fun createOrder(
        userId: Int,
        customerName: String,
        phone: String,
        address: String,
        paymentMethod: String,
        deliveryDate: String? = null,
        deliverySlot: String? = null,
        deliveryNotes: String? = null,
        promoCode: String? = null,
        totalAmount: Long,
        items: List<CartItem>
    ): Resource<String> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val reqItems = items.map {
                    OrderItemRequest(
                        furnitureId = it.furniture.id,
                        name = it.furniture.name,
                        variant = it.variant,
                        quantity = it.quantity,
                        price = it.furniture.price
                    )
                }
                val req = CreateOrderRequest(
                    userId = userId,
                    customerName = customerName,
                    phone = phone,
                    shippingAddress = address,
                    paymentMethod = paymentMethod,
                    deliveryDate = deliveryDate,
                    deliverySlot = deliverySlot,
                    deliveryNotes = deliveryNotes,
                    promoCode = promoCode?.takeIf { it.isNotBlank() },
                    totalAmount = totalAmount,
                    items = reqItems
                )
                val response = apiService.createOrder(req)
                val body = response.body()
                if (response.isSuccessful && body?.success == true && !body.orderId.isNullOrBlank()) {
                    return@withContext Resource.Success(body.orderId)
                }
                if (response.code() in 400..499) {
                    return@withContext Resource.Error(
                        body?.message ?: NetworkUtils.parseErrorMessage(response, "Gagal membuat pesanan.")
                    )
                }
            } catch (_: Exception) {
                // Fallback to demo store when server offline
            }
        }

        val subtotal = items.sumOf { it.subtotal }
        val created = DemoDataStore.createDemoOrder(
            userId = userId,
            customerName = customerName,
            phone = phone,
            address = address,
            paymentMethod = paymentMethod,
            deliveryDate = deliveryDate,
            deliverySlot = deliverySlot,
            deliveryNotes = deliveryNotes,
            promoCode = promoCode,
            subtotal = subtotal,
            items = items
        )
        Resource.Success(created.id)
    }

    suspend fun getOrders(userId: Int? = null): Resource<List<Order>> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.getOrders(userId)
                if (response.isSuccessful && response.body()?.success == true) {
                    return@withContext Resource.Success(response.body()?.data ?: emptyList())
                }
            } catch (_: Exception) {
                // Fallback
            }
        }
        Resource.Success(DemoDataStore.orders.toList())
    }

    suspend fun updateOrderStatus(orderId: String, status: String): Resource<String> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.updateOrderStatus(UpdateOrderStatusRequest(orderId, status))
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    DemoDataStore.updateOrderStatus(orderId, status)
                    return@withContext Resource.Success(body.message ?: "Status diperbarui menjadi $status")
                }
                return@withContext Resource.Error(
                    body?.message ?: NetworkUtils.parseErrorMessage(response, "Gagal mengubah status pesanan.")
                )
            } catch (_: Exception) {
                // Fallback offline update
            }
        }
        val ok = DemoDataStore.updateOrderStatus(orderId, status)
        if (ok) {
            Resource.Success("Status pesanan $orderId diubah menjadi $status")
        } else {
            Resource.Error("Pesanan tidak ditemukan")
        }
    }

    suspend fun uploadPaymentProof(orderId: String, imageBase64: String): Resource<String> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.uploadPaymentProof(UploadProofBase64Request(orderId, imageBase64))
                val body = response.body()
                if (response.isSuccessful && body?.success == true && body.data != null) {
                    DemoDataStore.updatePaymentProof(orderId, body.data.paymentProofUrl)
                    return@withContext Resource.Success(body.data.paymentProofUrl)
                }
                return@withContext Resource.Error(
                    body?.message ?: NetworkUtils.parseErrorMessage(response, "Gagal mengunggah bukti transfer.")
                )
            } catch (_: Exception) {
                // Fallback demo save
            }
        }
        val demoProofUrl = "demo://uploaded_proof_$orderId"
        DemoDataStore.updatePaymentProof(orderId, demoProofUrl)
        Resource.Success(demoProofUrl)
    }
}
