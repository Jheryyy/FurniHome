package com.example.penjualanfurnitureperumahan.network

import com.example.penjualanfurnitureperumahan.model.AdminDashboardStats
import com.example.penjualanfurnitureperumahan.model.AdminFurnitureRequest
import com.example.penjualanfurnitureperumahan.model.AdminPromoRequest
import com.example.penjualanfurnitureperumahan.model.ApiResponse
import com.example.penjualanfurnitureperumahan.model.CheckPromoRequest
import com.example.penjualanfurnitureperumahan.model.CreateOrderRequest
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.example.penjualanfurnitureperumahan.model.LoginRequest
import com.example.penjualanfurnitureperumahan.model.LoginResponse
import com.example.penjualanfurnitureperumahan.model.Order
import com.example.penjualanfurnitureperumahan.model.OrderResponse
import com.example.penjualanfurnitureperumahan.model.OrderStatusResult
import com.example.penjualanfurnitureperumahan.model.Promo
import com.example.penjualanfurnitureperumahan.model.RegisterRequest
import com.example.penjualanfurnitureperumahan.model.Review
import com.example.penjualanfurnitureperumahan.model.SubmitReviewRequest
import com.example.penjualanfurnitureperumahan.model.SubmitReviewResult
import com.example.penjualanfurnitureperumahan.model.UpdateOrderStatusRequest
import com.example.penjualanfurnitureperumahan.model.UpdateProfileRequest
import com.example.penjualanfurnitureperumahan.model.UploadProofBase64Request
import com.example.penjualanfurnitureperumahan.model.UploadProofResult
import com.example.penjualanfurnitureperumahan.model.User
import com.example.penjualanfurnitureperumahan.model.WishlistToggleRequest
import com.example.penjualanfurnitureperumahan.model.WishlistToggleResult
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    @POST("login.php")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("register.php")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<User>>

    @POST("update_profile.php")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Response<ApiResponse<User>>

    @GET("get_furniture.php")
    suspend fun getFurniture(
        @Query("category") category: String? = null,
        @Query("search") search: String? = null,
        @Query("house_type") houseType: String? = null,
        @Query("sort") sort: String? = null,
        @Query("min_price") minPrice: Long? = null,
        @Query("max_price") maxPrice: Long? = null
    ): Response<ApiResponse<List<Furniture>>>

    @GET("check_promo.php")
    suspend fun getPromos(): Response<ApiResponse<List<Promo>>>

    @POST("check_promo.php")
    suspend fun checkPromo(
        @Body request: CheckPromoRequest
    ): Response<ApiResponse<Promo>>

    @POST("create_order.php")
    suspend fun createOrder(
        @Body request: CreateOrderRequest
    ): Response<OrderResponse>

    @GET("get_orders.php")
    suspend fun getOrders(
        @Query("user_id") userId: Int? = null
    ): Response<ApiResponse<List<Order>>>

    @POST("update_order_status.php")
    suspend fun updateOrderStatus(
        @Body request: UpdateOrderStatusRequest
    ): Response<ApiResponse<OrderStatusResult>>

    @POST("upload_payment_proof.php")
    suspend fun uploadPaymentProof(
        @Body request: UploadProofBase64Request
    ): Response<ApiResponse<UploadProofResult>>

    @GET("wishlist.php")
    suspend fun getWishlist(): Response<ApiResponse<List<Furniture>>>

    @POST("wishlist.php")
    suspend fun toggleWishlist(
        @Body request: WishlistToggleRequest
    ): Response<ApiResponse<WishlistToggleResult>>

    @GET("reviews.php")
    suspend fun getReviews(
        @Query("furniture_id") furnitureId: Int
    ): Response<ApiResponse<List<Review>>>

    @POST("reviews.php")
    suspend fun submitReview(
        @Body request: SubmitReviewRequest
    ): Response<ApiResponse<SubmitReviewResult>>

    @GET("admin_dashboard.php")
    suspend fun getAdminDashboard(): Response<ApiResponse<AdminDashboardStats>>

    @POST("admin_furniture.php")
    suspend fun manageAdminFurniture(
        @Body request: AdminFurnitureRequest
    ): Response<ApiResponse<Furniture>>

    @GET("admin_promo.php")
    suspend fun getAdminPromos(): Response<ApiResponse<List<Promo>>>

    @POST("admin_promo.php")
    suspend fun manageAdminPromo(
        @Body request: AdminPromoRequest
    ): Response<ApiResponse<Promo>>
}
