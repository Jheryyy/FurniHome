package com.example.penjualanfurnitureperumahan.model

import com.google.gson.annotations.SerializedName

data class AdminDashboardStats(
    @SerializedName("total_users")
    val totalUsers: Int = 0,
    @SerializedName("total_furniture")
    val totalFurniture: Int = 0,
    @SerializedName("low_stock_count")
    val lowStockCount: Int = 0,
    @SerializedName("total_orders")
    val totalOrders: Int = 0,
    @SerializedName("pending_orders")
    val pendingOrders: Int = 0,
    @SerializedName("active_orders")
    val activeOrders: Int = 0,
    @SerializedName("completed_orders")
    val completedOrders: Int = 0,
    @SerializedName("total_revenue")
    val totalRevenue: Long = 0,
    @SerializedName("active_promos")
    val activePromos: Int = 0,
    @SerializedName("low_stock_items")
    val lowStockItems: List<Furniture> = emptyList()
)

data class AdminFurnitureRequest(
    @SerializedName("action")
    val action: String = "save",
    @SerializedName("id")
    val id: Int = 0,
    @SerializedName("name")
    val name: String = "",
    @SerializedName("category")
    val category: String = "Sofa",
    @SerializedName("price")
    val price: Long = 0,
    @SerializedName("dimensions")
    val dimensions: String = "",
    @SerializedName("material")
    val material: String = "",
    @SerializedName("stock")
    val stock: Int = 0,
    @SerializedName("description")
    val description: String = "",
    @SerializedName("image_url")
    val imageUrl: String = "",
    @SerializedName("gallery_urls")
    val galleryUrls: List<String> = emptyList(),
    @SerializedName("variants")
    val variants: List<String> = emptyList(),
    @SerializedName("is_bundle")
    val isBundle: Boolean = false,
    @SerializedName("house_type")
    val houseType: String = "Semua Tipe"
)

data class AdminPromoRequest(
    @SerializedName("action")
    val action: String = "save",
    @SerializedName("id")
    val id: Int = 0,
    @SerializedName("code")
    val code: String = "",
    @SerializedName("title")
    val title: String = "",
    @SerializedName("discount_type")
    val discountType: String = "percent",
    @SerializedName("discount_value")
    val discountValue: Long = 0,
    @SerializedName("max_discount")
    val maxDiscount: Long = 0,
    @SerializedName("min_purchase")
    val minPurchase: Long = 0,
    @SerializedName("is_active")
    val isActive: Int = 1
)
