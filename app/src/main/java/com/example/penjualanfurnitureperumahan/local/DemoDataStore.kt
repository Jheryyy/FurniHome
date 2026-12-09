package com.example.penjualanfurnitureperumahan.local

import com.example.penjualanfurnitureperumahan.model.AdminDashboardStats
import com.example.penjualanfurnitureperumahan.model.AdminFurnitureRequest
import com.example.penjualanfurnitureperumahan.model.AdminPromoRequest
import com.example.penjualanfurnitureperumahan.model.CartItem
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.example.penjualanfurnitureperumahan.model.Order
import com.example.penjualanfurnitureperumahan.model.Promo
import com.example.penjualanfurnitureperumahan.model.Review
import com.example.penjualanfurnitureperumahan.utils.Constants
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DemoDataStore {

    val furnitureList = mutableListOf(
        Furniture(
            id = 1,
            name = "Sofa Minimalis Chesterfield 3 Seater",
            category = "Sofa",
            price = 4500000,
            dimensions = "210 x 85 x 85 cm",
            material = "Rangka Kayu Mahoni & Fabric Velvet Halus",
            stock = 8,
            description = "Sofa tamu elegan bergaya Chesterfield modern, cocok untuk ruang keluarga perumahan minimalis. Busa density tinggi anti-kempes bergaransi 5 tahun.",
            imageUrl = "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80",
            galleryUrls = listOf(
                "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80",
                "https://images.unsplash.com/photo-1540574163026-643ea20ade25?auto=format&fit=crop&w=800&q=80"
            ),
            variants = listOf("Emerald Velvet", "Warm Taupe", "Charcoal Grey"),
            isBundle = false,
            houseType = "Tipe 36",
            ratingAvg = 4.9,
            reviewCount = 2
        ),
        Furniture(
            id = 2,
            name = "Meja Makan Scandinavia 6 Kursi",
            category = "Meja",
            price = 5800000,
            dimensions = "160 x 90 x 75 cm",
            material = "Kayu Jati Solid Finishing Natural Doff",
            stock = 5,
            description = "Satu set meja makan kayu jati berkualitas premium dengan 6 kursi berlapis bantalan empuk. Tahan gores dan ramah lingkungan.",
            imageUrl = "https://images.unsplash.com/photo-1617806118233-18e1de247200?auto=format&fit=crop&w=800&q=80",
            galleryUrls = listOf(
                "https://images.unsplash.com/photo-1617806118233-18e1de247200?auto=format&fit=crop&w=800&q=80",
                "https://images.unsplash.com/photo-1577140917170-285929fb55b7?auto=format&fit=crop&w=800&q=80"
            ),
            variants = listOf("Natural Jati", "Walnut Gelap"),
            isBundle = false,
            houseType = "Tipe 45",
            ratingAvg = 4.8,
            reviewCount = 1
        ),
        Furniture(
            id = 3,
            name = "Lemari Pakaian Sliding 3 Pintu Modern",
            category = "Lemari",
            price = 6200000,
            dimensions = "180 x 60 x 210 cm",
            material = "MDF Solid Grade A & Kaca Cermin Full Bevel",
            stock = 4,
            description = "Lemari pakaian sliding modern hemat tempat untuk kamar tidur perumahan. Dilengkapi gantungan baju ganda, laci berkunci, dan rak kompartemen luas.",
            imageUrl = "https://images.unsplash.com/photo-1595428774223-ef52624120d2?auto=format&fit=crop&w=800&q=80",
            galleryUrls = listOf("https://images.unsplash.com/photo-1595428774223-ef52624120d2?auto=format&fit=crop&w=800&q=80"),
            variants = listOf("Putih Ivory", "Oak Natural", "Espresso Brown"),
            isBundle = false,
            houseType = "Tipe 45",
            ratingAvg = 4.9,
            reviewCount = 1
        ),
        Furniture(
            id = 4,
            name = "Kasur Springbed Orthopedic King Size",
            category = "Kasur",
            price = 7500000,
            dimensions = "180 x 200 x 32 cm",
            material = "Pocket Spring & Natural Latex Anti-Alergi",
            stock = 6,
            description = "Kasur kesehatan orthopedic dirancang untuk menopang tulang belakang secara sempurna. Dilengkapi kain rajut jacquard sejuk dan anti-tungau.",
            imageUrl = "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=800&q=80",
            galleryUrls = listOf(
                "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=800&q=80",
                "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=800&q=80"
            ),
            variants = listOf("Firm Orthopedic", "Medium Plush"),
            isBundle = false,
            houseType = "Tipe 60",
            ratingAvg = 5.0,
            reviewCount = 1
        ),
        Furniture(
            id = 5,
            name = "Sofa L-Shape Recliner Santai",
            category = "Sofa",
            price = 5900000,
            dimensions = "240 x 150 x 90 cm",
            material = "Kulit Sintetis Premium & Rangka Besi Baja",
            stock = 7,
            description = "Sofa sudut berbentuk L sangat cocok untuk sudut ruang tamu perumahan. Sandaran kaki dapat diatur untuk relaksasi maksimal.",
            imageUrl = "https://images.unsplash.com/photo-1493663284031-b7e3aefcae8e?auto=format&fit=crop&w=800&q=80",
            galleryUrls = listOf("https://images.unsplash.com/photo-1493663284031-b7e3aefcae8e?auto=format&fit=crop&w=800&q=80"),
            variants = listOf("Cream Leather", "Mocca Brown", "Slate Grey"),
            isBundle = false,
            houseType = "Tipe 45",
            ratingAvg = 4.8,
            reviewCount = 1
        ),
        Furniture(
            id = 6,
            name = "Meja Kerja Ergonomis Minimalis",
            category = "Meja",
            price = 1850000,
            dimensions = "120 x 60 x 75 cm",
            material = "Kayu Pinus Solid & Kaki Besi Powder Coating",
            stock = 12,
            description = "Meja kerja dan belajar untuk ruang kerja rumah modern (WFH). Dilengkapi lubang manajemen kabel dan rak samping buku.",
            imageUrl = "https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?auto=format&fit=crop&w=800&q=80",
            galleryUrls = listOf("https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?auto=format&fit=crop&w=800&q=80"),
            variants = listOf("Maple + Putih", "Walnut + Hitam"),
            isBundle = false,
            houseType = "Tipe 36",
            ratingAvg = 4.7,
            reviewCount = 1
        ),
        Furniture(
            id = 7,
            name = "Lemari Buffet TV Minimalis Japandi",
            category = "Lemari",
            price = 2750000,
            dimensions = "160 x 40 x 50 cm",
            material = "Kayu Sungkai Solid & Aksen Anyaman Rotan",
            stock = 9,
            description = "Bufet TV aesthetic perpaduan Jepang dan Skandinavia (Japandi). Mampu menampung TV hingga 65 inch dan perangkat elektronik.",
            imageUrl = "https://images.unsplash.com/photo-1538688525198-9b88f6f53126?auto=format&fit=crop&w=800&q=80",
            galleryUrls = listOf("https://images.unsplash.com/photo-1538688525198-9b88f6f53126?auto=format&fit=crop&w=800&q=80"),
            variants = listOf("Natural Rotan", "Teak Dark"),
            isBundle = false,
            houseType = "Tipe 36",
            ratingAvg = 4.9,
            reviewCount = 1
        ),
        Furniture(
            id = 8,
            name = "Kasur Busa Memory Foam Queen Size",
            category = "Kasur",
            price = 4200000,
            dimensions = "160 x 200 x 25 cm",
            material = "High Density Memory Foam & Bamboo Cover",
            stock = 10,
            description = "Kasur busa inovatif menyerap gerakan tubuh, bebas per tidak bersuara, dengan sirkulasi udara optimal.",
            imageUrl = "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=800&q=80",
            galleryUrls = listOf("https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=800&q=80"),
            variants = listOf("Bamboo White", "Cool Grey"),
            isBundle = false,
            houseType = "Tipe 36",
            ratingAvg = 4.8,
            reviewCount = 1
        ),
        Furniture(
            id = 9,
            name = "Paket Ruang Tamu Hemat Tipe 36 (Sofa + Bufet TV)",
            category = "Paket Rumah",
            price = 6500000,
            dimensions = "210 x 160 x 85 cm",
            material = "Kayu Mahoni, Sungkai Solid & Velvet Premium",
            stock = 5,
            description = "Paket bundling spesial penghuni rumah Tipe 36: Sofa 3 Seater plus Bufet TV Japandi dengan harga lebih hemat Rp 750.000 serta gratis perakitan.",
            imageUrl = "https://images.unsplash.com/photo-1586023492125-27b2c045efd7?auto=format&fit=crop&w=800&q=80",
            galleryUrls = listOf(
                "https://images.unsplash.com/photo-1586023492125-27b2c045efd7?auto=format&fit=crop&w=800&q=80",
                "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80"
            ),
            variants = listOf("Paket Warm Japandi", "Paket Modern Grey"),
            isBundle = true,
            houseType = "Tipe 36",
            ratingAvg = 5.0,
            reviewCount = 1
        ),
        Furniture(
            id = 10,
            name = "Paket Kamar Utama Tipe 45/60 (Kasur King + Lemari Sliding)",
            category = "Paket Rumah",
            price = 12400000,
            dimensions = "360 x 200 x 210 cm",
            material = "Pocket Spring Latex & MDF Grade A",
            stock = 4,
            description = "Paket isi kamar tidur utama lengkap: Kasur Orthopedic King Size + Lemari Pakaian Sliding 3 Pintu. Hemat Rp 1.300.000 khusus warga perumahan.",
            imageUrl = "https://images.unsplash.com/photo-1616594039964-ae9021a400a0?auto=format&fit=crop&w=800&q=80",
            galleryUrls = listOf(
                "https://images.unsplash.com/photo-1616594039964-ae9021a400a0?auto=format&fit=crop&w=800&q=80",
                "https://images.unsplash.com/photo-1595428774223-ef52624120d2?auto=format&fit=crop&w=800&q=80"
            ),
            variants = listOf("Ivory Suite", "Oak Suite"),
            isBundle = true,
            houseType = "Tipe 45",
            ratingAvg = 4.9,
            reviewCount = 1
        )
    )

    val promos = mutableListOf(
        Promo(
            id = 1,
            code = "CLUSTERBARU",
            title = "Diskon Penghuni Baru 10% (Maks Rp 500.000)",
            discountType = "percent",
            discountValue = 10,
            maxDiscount = 500000,
            minPurchase = 1500000,
            isActive = 1
        ),
        Promo(
            id = 2,
            code = "RUMAHBARU",
            title = "Cashback Isi Rumah 15% (Maks Rp 750.000)",
            discountType = "percent",
            discountValue = 15,
            maxDiscount = 750000,
            minPurchase = 5000000,
            isActive = 1
        ),
        Promo(
            id = 3,
            code = "GRATISRAKIT",
            title = "Potongan Langsung Rp 200.000 Semua Produk",
            discountType = "fixed",
            discountValue = 200000,
            maxDiscount = 200000,
            minPurchase = 2000000,
            isActive = 1
        )
    )

    val reviews = mutableListOf(
        Review(
            id = 1,
            userId = 1,
            furnitureId = 1,
            orderId = "ORD-20261120-001",
            userName = "Budi Santoso (Blok D2)",
            rating = 5,
            comment = "Sofanya empuk banget, pas di ruang tamu tipe 36. Teknisi perakitan juga sangat rapi dan sopan.",
            date = "20 Nov 2026"
        ),
        Review(
            id = 2,
            userId = 1,
            furnitureId = 1,
            orderId = null,
            userName = "Siti Rahma (Blok A5)",
            rating = 5,
            comment = "Warna velvet-nya mewah dan pengiriman cepat ke cluster.",
            date = "22 Nov 2026"
        ),
        Review(
            id = 3,
            userId = 1,
            furnitureId = 2,
            orderId = null,
            userName = "Hendra Wijaya (Blok C1)",
            rating = 5,
            comment = "Kayu jatinya kokoh dan finishing halus, cocok buat keluarga besar.",
            date = "23 Nov 2026"
        ),
        Review(
            id = 4,
            userId = 1,
            furnitureId = 3,
            orderId = null,
            userName = "Dewi Lestari (Blok B8)",
            rating = 5,
            comment = "Pintu sliding enteng banget, hemat ruang untuk kamar utama.",
            date = "24 Nov 2026"
        ),
        Review(
            id = 5,
            userId = 1,
            furnitureId = 4,
            orderId = null,
            userName = "Andi Pratama (Blok E3)",
            rating = 5,
            comment = "Tidur jadi lebih nyenyak, tulang punggung nyaman.",
            date = "25 Nov 2026"
        ),
        Review(
            id = 6,
            userId = 1,
            furnitureId = 9,
            orderId = null,
            userName = "Rina Kusuma (Blok F4)",
            rating = 5,
            comment = "Paket ruang tamu tipe 36 sangat worth it, ukuran pas banget!",
            date = "26 Nov 2026"
        )
    )

    val orders = mutableListOf(
        Order(
            id = "ORD-20261120-001",
            userId = 1,
            customerName = "Budi Santoso",
            phone = "081234567890",
            shippingAddress = "Perumahan Griya Indah Asri Blok D2 No. 15, RT 04/RW 09, Cibinong, Bogor",
            paymentMethod = Constants.PAYMENT_TRANSFER,
            deliveryDate = "21 Nov 2026",
            deliverySlot = "Pagi (09:00 - 12:00)",
            deliveryNotes = "Pagar coklat, kabari satpam cluster",
            totalAmount = 4500000,
            status = Constants.STATUS_SELESAI,
            date = "20 Nov 2026, 14:30",
            items = listOf(
                CartItem(
                    id = 1,
                    furniture = furnitureList[0],
                    quantity = 1,
                    variant = "Emerald Velvet"
                )
            )
        ),
        Order(
            id = "ORD-20261121-002",
            userId = 1,
            customerName = "Budi Santoso",
            phone = "081234567890",
            shippingAddress = "Perumahan Griya Indah Asri Blok D2 No. 15, RT 04/RW 09, Cibinong, Bogor",
            paymentMethod = Constants.PAYMENT_COD,
            deliveryDate = "22 Nov 2026",
            deliverySlot = "Siang (13:00 - 17:00)",
            deliveryNotes = "Sekalian rakit di kamar utama lantai 2",
            totalAmount = 6200000,
            status = Constants.STATUS_DIKIRIM,
            date = "21 Nov 2026, 09:15",
            items = listOf(
                CartItem(
                    id = 3,
                    furniture = furnitureList[2],
                    quantity = 1,
                    variant = "Putih Ivory"
                )
            )
        ),
        Order(
            id = "ORD-20261122-003",
            userId = 1,
            customerName = "Budi Santoso",
            phone = "081234567890",
            shippingAddress = "Perumahan Griya Indah Asri Blok D2 No. 15, RT 04/RW 09, Cibinong, Bogor",
            paymentMethod = Constants.PAYMENT_TRANSFER,
            deliveryDate = "24 Nov 2026",
            deliverySlot = "Pagi (09:00 - 12:00)",
            promoCode = "CLUSTERBARU",
            discountAmount = 500000,
            totalAmount = 5300000,
            status = Constants.STATUS_DIPROSES,
            date = "22 Nov 2026, 16:45",
            items = listOf(
                CartItem(
                    id = 2,
                    furniture = furnitureList[1],
                    quantity = 1,
                    variant = "Natural Jati"
                )
            )
        )
    )

    fun filterFurniture(
        category: String?,
        searchQuery: String?,
        houseType: String? = null,
        sort: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null
    ): List<Furniture> {
        var filtered = furnitureList.toList()
        if (!category.isNullOrBlank() && !category.equals("Semua", ignoreCase = true)) {
            filtered = if (category.equals("Paket Rumah", ignoreCase = true)) {
                filtered.filter { it.category.equals("Paket Rumah", ignoreCase = true) || it.isBundle }
            } else {
                filtered.filter { it.category.equals(category, ignoreCase = true) }
            }
        }
        if (!houseType.isNullOrBlank() && !houseType.equals("Semua Tipe", ignoreCase = true)) {
            filtered = filtered.filter {
                it.houseType.equals(houseType, ignoreCase = true) ||
                    it.houseType.equals("Semua Tipe", ignoreCase = true)
            }
        }
        if (minPrice != null && minPrice > 0) {
            filtered = filtered.filter { it.price >= minPrice }
        }
        if (maxPrice != null && maxPrice > 0) {
            filtered = filtered.filter { it.price <= maxPrice }
        }
        if (!searchQuery.isNullOrBlank()) {
            filtered = filtered.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                    it.description.contains(searchQuery, ignoreCase = true) ||
                    it.material.contains(searchQuery, ignoreCase = true) ||
                    it.houseType.contains(searchQuery, ignoreCase = true)
            }
        }
        return when (sort) {
            "price_asc" -> filtered.sortedBy { it.price }
            "price_desc" -> filtered.sortedByDescending { it.price }
            "rating" -> filtered.sortedByDescending { it.ratingAvg }
            "newest" -> filtered.sortedByDescending { it.id }
            else -> filtered.sortedWith(compareByDescending<Furniture> { it.isBundle }.thenBy { it.id })
        }
    }

    fun validatePromo(code: String, subtotal: Long): Result<Promo> {
        val clean = code.trim().uppercase(Locale.getDefault())
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("Masukkan kode promo terlebih dahulu."))
        val promo = promos.firstOrNull { it.code.equals(clean, ignoreCase = true) && it.isActive == 1 }
            ?: return Result.failure(IllegalArgumentException("Kode promo '$clean' tidak ditemukan atau sudah berakhir."))
        if (subtotal < promo.minPurchase) {
            return Result.failure(IllegalArgumentException("Minimal belanja untuk promo $clean belum terpenuhi."))
        }
        val discount = if (promo.discountType == "percent") {
            val raw = (subtotal * promo.discountValue) / 100L
            if (promo.maxDiscount > 0) minOf(raw, promo.maxDiscount) else raw
        } else {
            minOf(subtotal, promo.discountValue)
        }
        return Result.success(promo.copy(discountAmount = discount))
    }

    fun createDemoOrder(
        userId: Int,
        customerName: String,
        phone: String,
        address: String,
        paymentMethod: String,
        deliveryDate: String?,
        deliverySlot: String?,
        deliveryNotes: String?,
        promoCode: String?,
        subtotal: Long,
        items: List<CartItem>
    ): Order {
        val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
        val orderId = "ORD-${System.currentTimeMillis().toString().takeLast(8)}"
        var discount = 0L
        var validCode: String? = null
        if (!promoCode.isNullOrBlank()) {
            validatePromo(promoCode, subtotal).onSuccess {
                discount = it.discountAmount
                validCode = it.code
            }
        }
        val finalTotal = maxOf(0L, subtotal - discount)
        val order = Order(
            id = orderId,
            userId = userId,
            customerName = customerName,
            phone = phone,
            shippingAddress = address,
            paymentMethod = paymentMethod,
            deliveryDate = deliveryDate,
            deliverySlot = deliverySlot,
            deliveryNotes = deliveryNotes,
            promoCode = validCode,
            discountAmount = discount,
            totalAmount = finalTotal,
            status = Constants.STATUS_PENDING,
            date = dateFormat.format(Date()),
            items = items
        )
        orders.add(0, order)
        // Decrement demo stock
        items.forEach { ci ->
            val idx = furnitureList.indexOfFirst { it.id == ci.furniture.id }
            if (idx >= 0) {
                val f = furnitureList[idx]
                furnitureList[idx] = f.copy(stock = maxOf(0, f.stock - ci.quantity))
            }
        }
        return order
    }

    fun updateOrderStatus(orderId: String, newStatus: String): Boolean {
        val idx = orders.indexOfFirst { it.id == orderId }
        if (idx < 0) return false
        val current = orders[idx]
        if (newStatus == Constants.STATUS_DIBATALKAN && current.status != Constants.STATUS_DIBATALKAN) {
            current.items.forEach { ci ->
                val fIdx = furnitureList.indexOfFirst { it.id == ci.furniture.id }
                if (fIdx >= 0) {
                    val f = furnitureList[fIdx]
                    furnitureList[fIdx] = f.copy(stock = f.stock + ci.quantity)
                }
            }
        }
        orders[idx] = current.copy(status = newStatus)
        return true
    }

    fun updatePaymentProof(orderId: String, proofUrl: String): Boolean {
        val idx = orders.indexOfFirst { it.id == orderId }
        if (idx < 0) return false
        orders[idx] = orders[idx].copy(paymentProofUrl = proofUrl)
        return true
    }

    fun getReviewsFor(furnitureId: Int): List<Review> =
        reviews.filter { it.furnitureId == furnitureId }

    fun addDemoReview(userId: Int, userName: String, furnitureId: Int, orderId: String?, rating: Int, comment: String): Pair<Double, Int> {
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())
        reviews.add(
            0,
            Review(
                id = (reviews.maxOfOrNull { it.id } ?: 0) + 1,
                userId = userId,
                furnitureId = furnitureId,
                orderId = orderId,
                userName = userName,
                rating = rating,
                comment = comment,
                date = dateStr
            )
        )
        val itemReviews = getReviewsFor(furnitureId)
        val avg = if (itemReviews.isNotEmpty()) {
            kotlin.math.round((itemReviews.sumOf { it.rating }.toDouble() / itemReviews.size) * 10.0) / 10.0
        } else 5.0
        val count = itemReviews.size
        val idx = furnitureList.indexOfFirst { it.id == furnitureId }
        if (idx >= 0) {
            furnitureList[idx] = furnitureList[idx].copy(ratingAvg = avg, reviewCount = count)
        }
        return Pair(avg, count)
    }

    fun saveDemoFurniture(req: AdminFurnitureRequest): Furniture {
        val gallery = req.galleryUrls.ifEmpty {
            listOf(req.imageUrl.ifBlank { "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80" })
        }
        val mainImg = req.imageUrl.ifBlank { gallery.first() }
        return if (req.id > 0) {
            val idx = furnitureList.indexOfFirst { it.id == req.id }
            val existing = if (idx >= 0) furnitureList[idx] else null
            val updated = Furniture(
                id = req.id,
                name = req.name,
                category = req.category,
                price = req.price,
                dimensions = req.dimensions.ifBlank { "-" },
                material = req.material.ifBlank { "-" },
                stock = req.stock,
                description = req.description,
                imageUrl = mainImg,
                galleryUrls = gallery,
                variants = req.variants,
                isBundle = req.isBundle,
                houseType = req.houseType.ifBlank { "Semua Tipe" },
                ratingAvg = existing?.ratingAvg ?: 5.0,
                reviewCount = existing?.reviewCount ?: 0
            )
            if (idx >= 0) furnitureList[idx] = updated else furnitureList.add(0, updated)
            updated
        } else {
            val newId = (furnitureList.maxOfOrNull { it.id } ?: 0) + 1
            val created = Furniture(
                id = newId,
                name = req.name,
                category = req.category,
                price = req.price,
                dimensions = req.dimensions.ifBlank { "-" },
                material = req.material.ifBlank { "-" },
                stock = req.stock,
                description = req.description,
                imageUrl = mainImg,
                galleryUrls = gallery,
                variants = req.variants,
                isBundle = req.isBundle,
                houseType = req.houseType.ifBlank { "Semua Tipe" },
                ratingAvg = 5.0,
                reviewCount = 0
            )
            furnitureList.add(0, created)
            created
        }
    }

    fun deleteDemoFurniture(id: Int): Boolean = furnitureList.removeAll { it.id == id }

    fun updateDemoStock(id: Int, stock: Int): Furniture? {
        val idx = furnitureList.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val updated = furnitureList[idx].copy(stock = maxOf(0, stock))
        furnitureList[idx] = updated
        return updated
    }

    fun saveDemoPromo(req: AdminPromoRequest): Promo {
        val cleanCode = req.code.trim().uppercase(Locale.getDefault())
        val idx = promos.indexOfFirst { (req.id > 0 && it.id == req.id) || it.code.equals(cleanCode, ignoreCase = true) }
        val newId = if (idx >= 0) promos[idx].id else ((promos.maxOfOrNull { it.id } ?: 0) + 1)
        val saved = Promo(
            id = newId,
            code = cleanCode,
            title = req.title,
            discountType = req.discountType,
            discountValue = req.discountValue,
            maxDiscount = req.maxDiscount,
            minPurchase = req.minPurchase,
            isActive = req.isActive
        )
        if (idx >= 0) promos[idx] = saved else promos.add(0, saved)
        return saved
    }

    fun toggleDemoPromo(id: Int, code: String) {
        val idx = promos.indexOfFirst { (id > 0 && it.id == id) || it.code.equals(code, ignoreCase = true) }
        if (idx >= 0) {
            val p = promos[idx]
            promos[idx] = p.copy(isActive = if (p.isActive == 1) 0 else 1)
        }
    }

    fun deleteDemoPromo(id: Int, code: String) {
        promos.removeAll { (id > 0 && it.id == id) || it.code.equals(code, ignoreCase = true) }
    }

    fun computeDashboardStats(): AdminDashboardStats {
        val lowStock = furnitureList.filter { it.stock <= 5 }.sortedBy { it.stock }
        val pending = orders.count { it.status == Constants.STATUS_PENDING }
        val active = orders.count {
            it.status == Constants.STATUS_PENDING ||
                it.status == Constants.STATUS_DIPROSES ||
                it.status == Constants.STATUS_DIKIRIM
        }
        val completed = orders.count { it.status == Constants.STATUS_SELESAI }
        val revenue = orders.filter { it.status != Constants.STATUS_DIBATALKAN }.sumOf { it.totalAmount }
        return AdminDashboardStats(
            totalUsers = 12,
            totalFurniture = furnitureList.size,
            lowStockCount = lowStock.size,
            totalOrders = orders.size,
            pendingOrders = pending,
            activeOrders = active,
            completedOrders = completed,
            totalRevenue = revenue,
            activePromos = promos.count { it.isActive == 1 },
            lowStockItems = lowStock
        )
    }
}
