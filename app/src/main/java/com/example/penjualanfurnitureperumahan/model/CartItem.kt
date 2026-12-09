package com.example.penjualanfurnitureperumahan.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class CartItem(
    @SerializedName("id")
    val id: Int,
    @SerializedName("furniture")
    val furniture: Furniture,
    @SerializedName("quantity")
    var quantity: Int,
    @SerializedName("variant")
    val variant: String? = null
) : Serializable {
    val subtotal: Long
        get() = furniture.price * quantity

    val itemKey: String
        get() = "${furniture.id}_${variant.orEmpty()}"
}
