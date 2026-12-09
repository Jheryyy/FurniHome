package com.example.penjualanfurnitureperumahan.repository

import com.example.penjualanfurnitureperumahan.local.DemoDataStore
import com.example.penjualanfurnitureperumahan.model.AdminDashboardStats
import com.example.penjualanfurnitureperumahan.model.AdminFurnitureRequest
import com.example.penjualanfurnitureperumahan.model.AdminPromoRequest
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.example.penjualanfurnitureperumahan.model.Order
import com.example.penjualanfurnitureperumahan.model.Promo
import com.example.penjualanfurnitureperumahan.model.UpdateOrderStatusRequest
import com.example.penjualanfurnitureperumahan.network.ApiService
import com.example.penjualanfurnitureperumahan.utils.NetworkUtils
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AdminRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {

    suspend fun getDashboardStats(): Resource<AdminDashboardStats> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.getAdminDashboard()
                val body = response.body()
                if (response.isSuccessful && body?.success == true && body.data != null) {
                    return@withContext Resource.Success(body.data)
                }
                if (response.code() in 400..499) {
                    return@withContext Resource.Error(
                        body?.message ?: NetworkUtils.parseErrorMessage(response, "Akses admin ditolak.")
                    )
                }
            } catch (_: Exception) {
                // Fallback
            }
        }
        Resource.Success(DemoDataStore.computeDashboardStats())
    }

    suspend fun getAllOrders(): Resource<List<Order>> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.getOrders(userId = 0)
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
                    return@withContext Resource.Success(body.message ?: "Status diubah menjadi $status")
                }
                return@withContext Resource.Error(
                    body?.message ?: NetworkUtils.parseErrorMessage(response, "Gagal mengubah status.")
                )
            } catch (_: Exception) {
                // Fallback
            }
        }
        return@withContext if (DemoDataStore.updateOrderStatus(orderId, status)) {
            Resource.Success("Status pesanan $orderId berhasil diubah menjadi $status")
        } else {
            Resource.Error("Pesanan tidak ditemukan")
        }
    }

    suspend fun getCatalog(): Resource<List<Furniture>> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.getFurniture()
                if (response.isSuccessful && response.body()?.success == true) {
                    return@withContext Resource.Success(response.body()?.data ?: emptyList())
                }
            } catch (_: Exception) {
                // Fallback
            }
        }
        Resource.Success(DemoDataStore.furnitureList.toList())
    }

    suspend fun saveFurniture(request: AdminFurnitureRequest): Resource<String> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.manageAdminFurniture(request)
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    DemoDataStore.saveDemoFurniture(request)
                    return@withContext Resource.Success(body.message ?: "Produk disimpan")
                }
                return@withContext Resource.Error(
                    body?.message ?: NetworkUtils.parseErrorMessage(response, "Gagal menyimpan produk.")
                )
            } catch (_: Exception) {
                // Fallback
            }
        }
        val saved = DemoDataStore.saveDemoFurniture(request)
        Resource.Success("Produk '${saved.name}' berhasil disimpan (Demo)")
    }

    suspend fun deleteFurniture(id: Int): Resource<String> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.manageAdminFurniture(AdminFurnitureRequest(action = "delete", id = id))
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    DemoDataStore.deleteDemoFurniture(id)
                    return@withContext Resource.Success(body.message ?: "Produk dihapus")
                }
                return@withContext Resource.Error(
                    body?.message ?: NetworkUtils.parseErrorMessage(response, "Gagal menghapus produk.")
                )
            } catch (_: Exception) {
                // Fallback
            }
        }
        DemoDataStore.deleteDemoFurniture(id)
        Resource.Success("Produk #$id dihapus (Demo)")
    }

    suspend fun updateStock(id: Int, newStock: Int): Resource<String> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.manageAdminFurniture(
                    AdminFurnitureRequest(action = "update_stock", id = id, stock = newStock)
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    DemoDataStore.updateDemoStock(id, newStock)
                    return@withContext Resource.Success(body.message ?: "Stok diperbarui")
                }
                return@withContext Resource.Error(
                    body?.message ?: NetworkUtils.parseErrorMessage(response, "Gagal mengubah stok.")
                )
            } catch (_: Exception) {
                // Fallback
            }
        }
        DemoDataStore.updateDemoStock(id, newStock)
        Resource.Success("Stok diperbarui menjadi $newStock unit (Demo)")
    }

    suspend fun getAllPromos(): Resource<List<Promo>> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.getAdminPromos()
                if (response.isSuccessful && response.body()?.success == true) {
                    return@withContext Resource.Success(response.body()?.data ?: emptyList())
                }
            } catch (_: Exception) {
                // Fallback
            }
        }
        Resource.Success(DemoDataStore.promos.toList())
    }

    suspend fun savePromo(request: AdminPromoRequest): Resource<String> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.manageAdminPromo(request)
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    DemoDataStore.saveDemoPromo(request)
                    return@withContext Resource.Success(body.message ?: "Promo disimpan")
                }
                return@withContext Resource.Error(
                    body?.message ?: NetworkUtils.parseErrorMessage(response, "Gagal menyimpan promo.")
                )
            } catch (_: Exception) {
                // Fallback
            }
        }
        DemoDataStore.saveDemoPromo(request)
        Resource.Success("Promo ${request.code.uppercase()} berhasil disimpan (Demo)")
    }

    suspend fun togglePromo(promo: Promo): Resource<String> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.manageAdminPromo(
                    AdminPromoRequest(action = "toggle", id = promo.id, code = promo.code)
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    DemoDataStore.toggleDemoPromo(promo.id, promo.code)
                    return@withContext Resource.Success(body.message ?: "Status promo diperbarui")
                }
                return@withContext Resource.Error(
                    body?.message ?: NetworkUtils.parseErrorMessage(response, "Gagal mengubah status promo.")
                )
            } catch (_: Exception) {
                // Fallback
            }
        }
        DemoDataStore.toggleDemoPromo(promo.id, promo.code)
        Resource.Success("Status promo ${promo.code} diperbarui (Demo)")
    }

    suspend fun deletePromo(promo: Promo): Resource<String> = withContext(Dispatchers.IO) {
        if (!sessionManager.isDemoMode()) {
            try {
                val response = apiService.manageAdminPromo(
                    AdminPromoRequest(action = "delete", id = promo.id, code = promo.code)
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    DemoDataStore.deleteDemoPromo(promo.id, promo.code)
                    return@withContext Resource.Success(body.message ?: "Promo dihapus")
                }
                return@withContext Resource.Error(
                    body?.message ?: NetworkUtils.parseErrorMessage(response, "Gagal menghapus promo.")
                )
            } catch (_: Exception) {
                // Fallback
            }
        }
        DemoDataStore.deleteDemoPromo(promo.id, promo.code)
        Resource.Success("Promo ${promo.code} dihapus (Demo)")
    }
}
