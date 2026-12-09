package com.example.penjualanfurnitureperumahan.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Review(
    @SerializedName("id")
    val id: Int,
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("furniture_id")
    val furnitureId: Int,
    @SerializedName("order_id")
    val orderId: String? = null,
    @SerializedName("user_name")
    val userName: String,
    @SerializedName("rating")
    val rating: Int,
    @SerializedName("comment")
    val comment: String,
    @SerializedName("date")
    val date: String = ""
) : Serializable
