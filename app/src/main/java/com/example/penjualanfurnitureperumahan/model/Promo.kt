package com.example.penjualanfurnitureperumahan.model

import com.google.gson.annotations.SerializedName

data class Promo(
    @SerializedName("id")
    val id: Int = 0,
    @SerializedName("code")
    val code: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("discount_type")
    val discountType: String = "percent",
    @SerializedName("discount_value")
    val discountValue: Long = 0,
    @SerializedName("max_discount")
    val maxDiscount: Long = 0,
    @SerializedName("min_purchase")
    val minPurchase: Long = 0,
    @SerializedName("discount_amount")
    val discountAmount: Long = 0,
    @SerializedName("is_active")
    val isActive: Int = 1
)
