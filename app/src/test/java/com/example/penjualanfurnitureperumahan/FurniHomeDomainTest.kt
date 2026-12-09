package com.example.penjualanfurnitureperumahan

import com.example.penjualanfurnitureperumahan.local.DemoDataStore
import com.example.penjualanfurnitureperumahan.model.AdminFurnitureRequest
import com.example.penjualanfurnitureperumahan.model.AdminPromoRequest
import com.example.penjualanfurnitureperumahan.model.CartItem
import com.example.penjualanfurnitureperumahan.network.ApiClient
import com.example.penjualanfurnitureperumahan.utils.Constants
import com.example.penjualanfurnitureperumahan.utils.SettingsManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FurniHomeDomainTest {

    @Test
    fun filterFurniture_supportsHouseTypeBundleAndSorting() {
        val bundles = DemoDataStore.filterFurniture("Paket Rumah", null)
        assertTrue(bundles.isNotEmpty())
        assertTrue(bundles.all { it.isBundle || it.category == "Paket Rumah" })

        val tipe36 = DemoDataStore.filterFurniture("Semua", null, houseType = "Tipe 36")
        assertTrue(tipe36.isNotEmpty())
        assertTrue(tipe36.all { it.houseType == "Tipe 36" || it.houseType == "Semua Tipe" })

        val priceAsc = DemoDataStore.filterFurniture("Semua", null, sort = "price_asc")
        for (i in 1 until priceAsc.size) {
            assertTrue(priceAsc[i - 1].price <= priceAsc[i].price)
        }
    }

    @Test
    fun validatePromo_calculatesPercentCapAndRejectsUnderMinPurchase() {
        val valid = DemoDataStore.validatePromo("clusterbaru", 6_000_000L)
        assertTrue(valid.isSuccess)
        assertEquals(500_000L, valid.getOrNull()?.discountAmount)

        val underMin = DemoDataStore.validatePromo("RUMAHBARU", 2_000_000L)
        assertTrue(underMin.isFailure)

        val unknown = DemoDataStore.validatePromo("TIDAKADA", 5_000_000L)
        assertTrue(unknown.isFailure)
    }

    @Test
    fun cartItem_variantKeySeparatesSameProductWithDifferentVariants() {
        val sofa = DemoDataStore.furnitureList.first()
        val itemA = CartItem(id = sofa.id, furniture = sofa, quantity = 2, variant = "Emerald Velvet")
        val itemB = CartItem(id = sofa.id, furniture = sofa, quantity = 1, variant = "Warm Taupe")

        assertEquals(sofa.price * 2, itemA.subtotal)
        assertFalse(itemA.itemKey == itemB.itemKey)
    }

    @Test
    fun orderCreationAndCancellation_adjustsAndRestoresStock() {
        val target = DemoDataStore.furnitureList.first { it.id == 6 }
        val initialStock = target.stock
        val cartItem = CartItem(id = target.id, furniture = target, quantity = 2, variant = "Maple + Putih")

        val order = DemoDataStore.createDemoOrder(
            userId = 1,
            customerName = "Test User",
            phone = "081234567890",
            address = "Blok A1",
            paymentMethod = Constants.PAYMENT_TRANSFER,
            deliveryDate = "02 Des 2026",
            deliverySlot = "Pagi (09:00 - 12:00)",
            deliveryNotes = null,
            promoCode = "GRATISRAKIT",
            subtotal = cartItem.subtotal,
            items = listOf(cartItem)
        )

        val afterCreateStock = DemoDataStore.furnitureList.first { it.id == 6 }.stock
        assertEquals(initialStock - 2, afterCreateStock)
        assertEquals(200_000L, order.discountAmount)

        val updated = DemoDataStore.updateOrderStatus(order.id, Constants.STATUS_DIBATALKAN)
        assertTrue(updated)
        val afterCancelStock = DemoDataStore.furnitureList.first { it.id == 6 }.stock
        assertEquals(initialStock, afterCancelStock)
    }

    @Test
    fun adminCrud_canCreateDeleteFurnitureAndPromo() {
        val created = DemoDataStore.saveDemoFurniture(
            AdminFurnitureRequest(
                action = "save",
                name = "Kursi Teras Test",
                category = "Sofa",
                price = 950_000L,
                dimensions = "70 x 70 x 80 cm",
                material = "Rotan Sintetis",
                stock = 3,
                houseType = "Tipe 36"
            )
        )
        assertTrue(DemoDataStore.furnitureList.any { it.id == created.id })

        val stats = DemoDataStore.computeDashboardStats()
        assertTrue(stats.lowStockItems.any { it.id == created.id })

        assertTrue(DemoDataStore.deleteDemoFurniture(created.id))

        val savedPromo = DemoDataStore.saveDemoPromo(
            AdminPromoRequest(
                action = "save",
                code = "TESTPROMO",
                title = "Promo Test",
                discountType = "fixed",
                discountValue = 100_000L,
                minPurchase = 500_000L
            )
        )
        assertEquals("TESTPROMO", savedPromo.code)
        DemoDataStore.toggleDemoPromo(savedPromo.id, savedPromo.code)
        assertEquals(0, DemoDataStore.promos.first { it.code == "TESTPROMO" }.isActive)
        DemoDataStore.deleteDemoPromo(savedPromo.id, savedPromo.code)
        assertFalse(DemoDataStore.promos.any { it.code == "TESTPROMO" })
    }

    @Test
    fun pinHelper_validatesSixDigitsAndProducesConsistentHash() {
        assertTrue(SettingsManager.isValidPinFormat("123456"))
        assertFalse(SettingsManager.isValidPinFormat("12345"))
        assertFalse(SettingsManager.isValidPinFormat("12a456"))

        val hash1 = SettingsManager.hashPin("123456")
        val hash2 = SettingsManager.hashPin("123456")
        val hashOther = SettingsManager.hashPin("654321")
        assertEquals(64, hash1.length)
        assertEquals(hash1, hash2)
        assertNotEquals(hash1, hashOther)
    }

    @Test
    fun apiClient_buildsDistinctFailoverCandidates() {
        val candidates = ApiClient.buildCandidateBaseUrls(Constants.LAN_BASE_URL)
        assertEquals(Constants.LAN_BASE_URL, candidates.first())
        assertTrue(candidates.contains(Constants.LOCALHOST_BASE_URL))
        assertTrue(candidates.contains(Constants.BASE_URL))
        assertEquals(candidates.distinct().size, candidates.size)
    }
}
