package com.example.penjualanfurnitureperumahan.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String?,
    @SerializedName("data")
    val data: T? = null
)

data class LoginResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String?,
    @SerializedName("token")
    val token: String? = null,
    @SerializedName("user")
    val user: User? = null
)

data class OrderResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String?,
    @SerializedName("order_id")
    val orderId: String? = null,
    @SerializedName("total_amount")
    val totalAmount: Long? = null,
    @SerializedName("discount_amount")
    val discountAmount: Long? = null
)

data class LoginRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

data class RegisterRequest(
    @SerializedName("name")
    val name: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("phone")
    val phone: String,
    @SerializedName("housing_address")
    val housingAddress: String
)

data class UpdateProfileRequest(
    @SerializedName("name")
    val name: String,
    @SerializedName("phone")
    val phone: String,
    @SerializedName("housing_address")
    val housingAddress: String,
    @SerializedName("current_password")
    val currentPassword: String? = null,
    @SerializedName("new_password")
    val newPassword: String? = null
)

data class CreateOrderRequest(
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("customer_name")
    val customerName: String,
    @SerializedName("phone")
    val phone: String,
    @SerializedName("shipping_address")
    val shippingAddress: String,
    @SerializedName("payment_method")
    val paymentMethod: String,
    @SerializedName("delivery_date")
    val deliveryDate: String? = null,
    @SerializedName("delivery_slot")
    val deliverySlot: String? = null,
    @SerializedName("delivery_notes")
    val deliveryNotes: String? = null,
    @SerializedName("promo_code")
    val promoCode: String? = null,
    @SerializedName("total_amount")
    val totalAmount: Long,
    @SerializedName("items")
    val items: List<OrderItemRequest>
)

data class OrderItemRequest(
    @SerializedName("furniture_id")
    val furnitureId: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("variant")
    val variant: String? = null,
    @SerializedName("quantity")
    val quantity: Int,
    @SerializedName("price")
    val price: Long
)

data class UpdateOrderStatusRequest(
    @SerializedName("order_id")
    val orderId: String,
    @SerializedName("status")
    val status: String
)

data class OrderStatusResult(
    @SerializedName("order_id")
    val orderId: String,
    @SerializedName("status")
    val status: String
)

data class CheckPromoRequest(
    @SerializedName("code")
    val code: String,
    @SerializedName("subtotal")
    val subtotal: Long
)

data class WishlistToggleRequest(
    @SerializedName("furniture_id")
    val furnitureId: Int
)

data class WishlistToggleResult(
    @SerializedName("is_favorite")
    val isFavorite: Boolean,
    @SerializedName("furniture_id")
    val furnitureId: Int
)

data class SubmitReviewRequest(
    @SerializedName("furniture_id")
    val furnitureId: Int,
    @SerializedName("order_id")
    val orderId: String? = null,
    @SerializedName("rating")
    val rating: Int,
    @SerializedName("comment")
    val comment: String
)

data class SubmitReviewResult(
    @SerializedName("rating_avg")
    val ratingAvg: Double,
    @SerializedName("review_count")
    val reviewCount: Int
)

data class UploadProofBase64Request(
    @SerializedName("order_id")
    val orderId: String,
    @SerializedName("image_base64")
    val imageBase64: String
)

data class UploadProofResult(
    @SerializedName("order_id")
    val orderId: String,
    @SerializedName("payment_proof_url")
    val paymentProofUrl: String
)
