package com.example.penjualanfurnitureperumahan.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Furniture(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("price")
    val price: Long,
    @SerializedName("dimensions")
    val dimensions: String,
    @SerializedName("material")
    val material: String,
    @SerializedName("stock")
    val stock: Int,
    @SerializedName("description")
    val description: String,
    @SerializedName("image_url")
    val imageUrl: String,
    @SerializedName("gallery_urls")
    val galleryUrls: List<String> = emptyList(),
    @SerializedName("variants")
    val variants: List<String> = emptyList(),
    @SerializedName("is_bundle")
    val isBundle: Boolean = false,
    @SerializedName("house_type")
    val houseType: String = "Semua Tipe",
    @SerializedName("rating_avg")
    val ratingAvg: Double = 4.9,
    @SerializedName("review_count")
    val reviewCount: Int = 0
) : Serializable
