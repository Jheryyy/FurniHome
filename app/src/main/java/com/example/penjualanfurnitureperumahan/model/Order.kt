package com.example.penjualanfurnitureperumahan.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Order(
    @SerializedName("id")
    val id: String,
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
    @SerializedName("discount_amount")
    val discountAmount: Long = 0,
    @SerializedName("total_amount")
    val totalAmount: Long,
    @SerializedName("payment_proof_url")
    val paymentProofUrl: String? = null,
    @SerializedName("status")
    val status: String,
    @SerializedName("date")
    val date: String,
    @SerializedName("items")
    val items: List<CartItem> = emptyList()
) : Serializable
