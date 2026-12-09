package com.example.penjualanfurnitureperumahan.repository

import com.example.penjualanfurnitureperumahan.local.DemoDataStore
import com.example.penjualanfurnitureperumahan.local.LocalDatabaseHelper
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.example.penjualanfurnitureperumahan.model.Review
import com.example.penjualanfurnitureperumahan.model.SubmitReviewRequest
import com.example.penjualanfurnitureperumahan.model.SubmitReviewResult
import com.example.penjualanfurnitureperumahan.model.WishlistToggleRequest
import com.example.penjualanfurnitureperumahan.network.ApiService
import com.example.penjualanfurnitureperumahan.utils.NetworkUtils
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FurnitureRepository(
    private val apiService: ApiService,
    private val localDb: LocalDatabaseHelper,
    private val sessionManager: SessionManager
) {

    suspend fun getFurnitureList(
        category: String?,
        searchQuery: String?,
        houseType: String? = null,
        sort: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null
    ): Resource<List<Furniture>> = withContext(Dispatchers.IO) {
        if (sessionManager.isDemoMode()) {
            return@withContext Resource.Success(
                DemoDataStore.filterFurniture(category, searchQuery, houseType, sort, minPrice, maxPrice)
            )
        }

        try {
            val apiCategory = if (category == "Semua" || category.isNullOrBlank()) null else category
            val apiSearch = if (searchQuery.isNullOrBlank()) null else searchQuery
            val apiHouseType = if (houseType == "Semua Tipe" || houseType.isNullOrBlank()) null else houseType
            val apiSort = if (sort == "default" || sort.isNullOrBlank()) null else sort

            val response = apiService.getFurniture(
                category = apiCategory,
                search = apiSearch,
                houseType = apiHouseType,
                sort = apiSort,
                minPrice = minPrice,
                maxPrice = maxPrice
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val list = response.body()?.data ?: emptyList()
                return@withContext Resource.Success(list)
            }
            Resource.Success(
                DemoDataStore.filterFurniture(category, searchQuery, houseType, sort, minPrice, maxPrice)
            )
        } catch (_: Exception) {
            Resource.Success(
                DemoDataStore.filterFurniture(category, searchQuery, houseType, sort, minPrice, maxPrice)
            )
        }
    }

    suspend fun getWishlist(): Resource<List<Furniture>> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode() && sessionManager.getToken().isNotBlank()) {
            try {
                val response = apiService.getWishlist()
                if (response.isSuccessful && response.body()?.success == true) {
                    val items = response.body()?.data ?: emptyList()
                    localDb.replaceWishlist(items)
                    return@withContext Resource.Success(items)
                }
            } catch (_: Exception) {
                // Fall back to local SQLite wishlist
            }
        }
        Resource.Success(localDb.getWishlistItems())
    }

    fun isWishlisted(furnitureId: Int): Boolean = localDb.isWishlisted(furnitureId)

    suspend fun toggleWishlist(furniture: Furniture): Resource<Boolean> = withContext(Dispatchers.IO) {
        val currentlySaved = localDb.isWishlisted(furniture.id)
        val newLocalState = !currentlySaved
        if (newLocalState) {
            localDb.upsertWishlistItem(furniture)
        } else {
            localDb.removeWishlistItem(furniture.id)
        }

        if (!sessionManager.isDemoMode() && sessionManager.getToken().isNotBlank()) {
            try {
                val response = apiService.toggleWishlist(WishlistToggleRequest(furniture.id))
                val body = response.body()
                if (response.isSuccessful && body?.success == true && body.data != null) {
                    val serverState = body.data.isFavorite
                    if (serverState) {
                        localDb.upsertWishlistItem(furniture)
                    } else {
                        localDb.removeWishlistItem(furniture.id)
                    }
                    return@withContext Resource.Success(serverState)
                }
            } catch (_: Exception) {
                // Keep local SQLite state
            }
        }
        Resource.Success(newLocalState)
    }

    suspend fun getReviews(furnitureId: Int): Resource<List<Review>> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.getReviews(furnitureId)
                if (response.isSuccessful && response.body()?.success == true) {
                    return@withContext Resource.Success(response.body()?.data ?: emptyList())
                }
            } catch (_: Exception) {
                // Fallback
            }
        }
        Resource.Success(DemoDataStore.getReviewsFor(furnitureId))
    }

    suspend fun submitReview(
        furnitureId: Int,
        orderId: String? = null,
        rating: Int,
        comment: String
    ): Resource<SubmitReviewResult> = withContext(Dispatchers.IO) {
        if (comment.isBlank()) {
            return@withContext Resource.Error("Tulis ulasan Anda terlebih dahulu.")
        }
        val user = sessionManager.getUser()
        if (!sessionManager.isDemoMode() && sessionManager.getToken().isNotBlank()) {
            try {
                val response = apiService.submitReview(
                    SubmitReviewRequest(
                        furnitureId = furnitureId,
                        orderId = orderId,
                        rating = rating,
                        comment = comment
                    )
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true && body.data != null) {
                    return@withContext Resource.Success(body.data)
                }
                return@withContext Resource.Error(
                    body?.message ?: NetworkUtils.parseErrorMessage(response, "Gagal mengirim ulasan.")
                )
            } catch (_: Exception) {
                // Fall back to demo review store if offline
            }
        }

        val (avg, cnt) = DemoDataStore.addDemoReview(
            userId = user?.id ?: 1,
            userName = user?.name ?: "Penghuni Cluster",
            furnitureId = furnitureId,
            orderId = orderId,
            rating = rating,
            comment = comment
        )
        Resource.Success(SubmitReviewResult(avg, cnt))
    }
}
