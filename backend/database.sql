-- ==============================================================
-- DATABASE: furniture_db (v2.0)
-- Sistem Penjualan Furniture Perumahan (Backend API Laragon)
-- ==============================================================

CREATE DATABASE IF NOT EXISTS `furniture_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `furniture_db`;

-- --------------------------------------------------------
-- 1. Struktur Tabel `users`
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `users` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL,
  `email` VARCHAR(150) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `phone` VARCHAR(30) NOT NULL,
  `housing_address` TEXT NOT NULL,
  `role` ENUM('user', 'admin') NOT NULL DEFAULT 'user',
  `api_token` VARCHAR(128) NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 2. Struktur Tabel `furnitures`
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `furnitures` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(200) NOT NULL,
  `category` VARCHAR(50) NOT NULL,
  `price` BIGINT NOT NULL,
  `dimensions` VARCHAR(100) NOT NULL,
  `material` VARCHAR(200) NOT NULL,
  `stock` INT NOT NULL DEFAULT 0,
  `description` TEXT NOT NULL,
  `image_url` TEXT NOT NULL,
  `gallery_urls` TEXT NULL,
  `variants` TEXT NULL,
  `is_bundle` TINYINT(1) NOT NULL DEFAULT 0,
  `house_type` VARCHAR(50) NULL DEFAULT 'Semua Tipe',
  `rating_avg` DECIMAL(2,1) NOT NULL DEFAULT 4.9,
  `review_count` INT NOT NULL DEFAULT 0,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_category` (`category`),
  INDEX `idx_house_type` (`house_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 3. Struktur Tabel `orders`
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `orders` (
  `id` VARCHAR(50) PRIMARY KEY,
  `user_id` INT NOT NULL,
  `customer_name` VARCHAR(100) NOT NULL,
  `phone` VARCHAR(30) NOT NULL,
  `shipping_address` TEXT NOT NULL,
  `payment_method` VARCHAR(80) NOT NULL,
  `delivery_date` VARCHAR(50) NULL,
  `delivery_slot` VARCHAR(50) NULL,
  `delivery_notes` TEXT NULL,
  `promo_code` VARCHAR(50) NULL,
  `discount_amount` BIGINT NOT NULL DEFAULT 0,
  `total_amount` BIGINT NOT NULL,
  `payment_proof_url` TEXT NULL,
  `status` ENUM('Pending', 'Diproses', 'Dikirim', 'Selesai', 'Dibatalkan') DEFAULT 'Pending',
  `date` VARCHAR(50) NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 4. Struktur Tabel `order_items`
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `order_items` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `order_id` VARCHAR(50) NOT NULL,
  `furniture_id` INT NOT NULL,
  `name` VARCHAR(200) NOT NULL,
  `variant` VARCHAR(100) NULL,
  `quantity` INT NOT NULL DEFAULT 1,
  `price` BIGINT NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_order_id` (`order_id`),
  CONSTRAINT `fk_order_items_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 5. Struktur Tabel `wishlists`
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `wishlists` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `user_id` INT NOT NULL,
  `furniture_id` INT NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY `uq_user_furniture` (`user_id`, `furniture_id`),
  INDEX `idx_wishlist_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 6. Struktur Tabel `reviews`
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `reviews` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `user_id` INT NOT NULL,
  `furniture_id` INT NOT NULL,
  `order_id` VARCHAR(50) NULL,
  `user_name` VARCHAR(100) NOT NULL,
  `rating` TINYINT NOT NULL DEFAULT 5,
  `comment` TEXT NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_reviews_furniture` (`furniture_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 7. Struktur Tabel `promos`
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `promos` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `code` VARCHAR(50) NOT NULL UNIQUE,
  `title` VARCHAR(150) NOT NULL,
  `discount_type` ENUM('percent', 'fixed') NOT NULL DEFAULT 'percent',
  `discount_value` BIGINT NOT NULL,
  `max_discount` BIGINT NOT NULL DEFAULT 0,
  `min_purchase` BIGINT NOT NULL DEFAULT 0,
  `is_active` TINYINT(1) NOT NULL DEFAULT 1,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- SEED DATA AWAL
-- --------------------------------------------------------

-- 1. User Demo & Admin Demo
-- Password user demo (password123) & admin (admin123)
INSERT INTO `users` (`id`, `name`, `email`, `password`, `phone`, `housing_address`, `role`) VALUES
(1, 'Budi Santoso', 'budi@example.com', 'password123', '081234567890', 'Perumahan Griya Indah Asri Blok D2 No. 15, RT 04/RW 09, Cibinong, Bogor', 'user'),
(2, 'Admin FurniHome', 'admin@furnihome.id', 'admin123', '081200009999', 'Kantor Pemasaran FurniHome Perumahan Griya Indah Asri', 'admin')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `role` = VALUES(`role`);

-- 2. Katalog Furnitur & Paket Bundling Perumahan
INSERT INTO `furnitures` (`id`, `name`, `category`, `price`, `dimensions`, `material`, `stock`, `description`, `image_url`, `gallery_urls`, `variants`, `is_bundle`, `house_type`, `rating_avg`, `review_count`) VALUES
(1, 'Sofa Minimalis Chesterfield 3 Seater', 'Sofa', 4500000, '210 x 85 x 85 cm', 'Rangka Kayu Mahoni & Fabric Velvet Halus', 8, 'Sofa tamu elegan bergaya Chesterfield modern, cocok untuk ruang keluarga perumahan minimalis. Busa density tinggi anti-kempes bergaransi 5 tahun.', 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80', '["https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80","https://images.unsplash.com/photo-1540574163026-643ea20ade25?auto=format&fit=crop&w=800&q=80"]', '["Emerald Velvet","Warm Taupe","Charcoal Grey"]', 0, 'Tipe 36', 4.9, 2),
(2, 'Meja Makan Scandinavia 6 Kursi', 'Meja', 5800000, '160 x 90 x 75 cm', 'Kayu Jati Solid Finishing Natural Doff', 5, 'Satu set meja makan kayu jati berkualitas premium dengan 6 kursi berlapis bantalan empuk. Tahan gores dan ramah lingkungan.', 'https://images.unsplash.com/photo-1617806118233-18e1de247200?auto=format&fit=crop&w=800&q=80', '["https://images.unsplash.com/photo-1617806118233-18e1de247200?auto=format&fit=crop&w=800&q=80","https://images.unsplash.com/photo-1577140917170-285929fb55b7?auto=format&fit=crop&w=800&q=80"]', '["Natural Jati","Walnut Gelap"]', 0, 'Tipe 45', 4.8, 1),
(3, 'Lemari Pakaian Sliding 3 Pintu Modern', 'Lemari', 6200000, '180 x 60 x 210 cm', 'MDF Solid Grade A & Kaca Cermin Full Bevel', 4, 'Lemari pakaian sliding modern hemat tempat untuk kamar tidur perumahan. Dilengkapi gantungan baju ganda, laci berkunci, dan rak kompartemen luas.', 'https://images.unsplash.com/photo-1595428774223-ef52624120d2?auto=format&fit=crop&w=800&q=80', '["https://images.unsplash.com/photo-1595428774223-ef52624120d2?auto=format&fit=crop&w=800&q=80"]', '["Putih Ivory","Oak Natural","Espresso Brown"]', 0, 'Tipe 45', 4.9, 1),
(4, 'Kasur Springbed Orthopedic King Size', 'Kasur', 7500000, '180 x 200 x 32 cm', 'Pocket Spring & Natural Latex Anti-Alergi', 6, 'Kasur kesehatan orthopedic dirancang untuk menopang tulang belakang secara sempurna. Dilengkapi kain rajut jacquard sejuk dan anti-tungau.', 'https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=800&q=80', '["https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=800&q=80","https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=800&q=80"]', '["Firm Orthopedic","Medium Plush"]', 0, 'Tipe 60', 5.0, 1),
(5, 'Sofa L-Shape Recliner Santai', 'Sofa', 5900000, '240 x 150 x 90 cm', 'Kulit Sintetis Premium & Rangka Besi Baja', 7, 'Sofa sudut berbentuk L sangat cocok untuk sudut ruang tamu perumahan. Sandaran kaki dapat diatur untuk relaksasi maksimal.', 'https://images.unsplash.com/photo-1493663284031-b7e3aefcae8e?auto=format&fit=crop&w=800&q=80', '["https://images.unsplash.com/photo-1493663284031-b7e3aefcae8e?auto=format&fit=crop&w=800&q=80"]', '["Cream Leather","Mocca Brown","Slate Grey"]', 0, 'Tipe 45', 4.8, 1),
(6, 'Meja Kerja Ergonomis Minimalis', 'Meja', 1850000, '120 x 60 x 75 cm', 'Kayu Pinus Solid & Kaki Besi Powder Coating', 12, 'Meja kerja dan belajar untuk ruang kerja rumah modern (WFH). Dilengkapi lubang manajemen kabel dan rak samping buku.', 'https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?auto=format&fit=crop&w=800&q=80', '["https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?auto=format&fit=crop&w=800&q=80"]', '["Maple + Putih","Walnut + Hitam"]', 0, 'Tipe 36', 4.7, 1),
(7, 'Lemari Buffet TV Minimalis Japandi', 'Lemari', 2750000, '160 x 40 x 50 cm', 'Kayu Sungkai Solid & Aksen Anyaman Rotan', 9, 'Bufet TV aesthetic perpaduan Jepang dan Skandinavia (Japandi). Mampu menampung TV hingga 65 inch dan perangkat elektronik.', 'https://images.unsplash.com/photo-1538688525198-9b88f6f53126?auto=format&fit=crop&w=800&q=80', '["https://images.unsplash.com/photo-1538688525198-9b88f6f53126?auto=format&fit=crop&w=800&q=80"]', '["Natural Rotan","Teak Dark"]', 0, 'Tipe 36', 4.9, 1),
(8, 'Kasur Busa Memory Foam Queen Size', 'Kasur', 4200000, '160 x 200 x 25 cm', 'High Density Memory Foam & Bamboo Cover', 10, 'Kasur busa inovatif menyerap gerakan tubuh, bebas per tidak bersuara, dengan sirkulasi udara optimal.', 'https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=800&q=80', '["https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=800&q=80"]', '["Bamboo White","Cool Grey"]', 0, 'Tipe 36', 4.8, 1),
(9, 'Paket Ruang Tamu Hemat Tipe 36 (Sofa + Bufet TV)', 'Paket Rumah', 6500000, '210 x 160 x 85 cm', 'Kayu Mahoni, Sungkai Solid & Velvet Premium', 5, 'Paket bundling spesial penghuni rumah Tipe 36: Sofa 3 Seater plus Bufet TV Japandi dengan harga lebih hemat Rp 750.000 serta gratis perakitan.', 'https://images.unsplash.com/photo-1586023492125-27b2c045efd7?auto=format&fit=crop&w=800&q=80', '["https://images.unsplash.com/photo-1586023492125-27b2c045efd7?auto=format&fit=crop&w=800&q=80","https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80"]', '["Paket Warm Japandi","Paket Modern Grey"]', 1, 'Tipe 36', 5.0, 1),
(10, 'Paket Kamar Utama Tipe 45/60 (Kasur King + Lemari Sliding)', 'Paket Rumah', 12400000, '360 x 200 x 210 cm', 'Pocket Spring Latex & MDF Grade A', 4, 'Paket isi kamar tidur utama lengkap: Kasur Orthopedic King Size + Lemari Pakaian Sliding 3 Pintu. Hemat Rp 1.300.000 khusus warga perumahan.', 'https://images.unsplash.com/photo-1616594039964-ae9021a400a0?auto=format&fit=crop&w=800&q=80', '["https://images.unsplash.com/photo-1616594039964-ae9021a400a0?auto=format&fit=crop&w=800&q=80","https://images.unsplash.com/photo-1595428774223-ef52624120d2?auto=format&fit=crop&w=800&q=80"]', '["Ivory Suite","Oak Suite"]', 1, 'Tipe 45', 4.9, 1)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `category` = VALUES(`category`), `price` = VALUES(`price`), `stock` = VALUES(`stock`), `gallery_urls` = VALUES(`gallery_urls`), `variants` = VALUES(`variants`), `is_bundle` = VALUES(`is_bundle`), `house_type` = VALUES(`house_type`);

-- 3. Pesanan Sampel
INSERT INTO `orders` (`id`, `user_id`, `customer_name`, `phone`, `shipping_address`, `payment_method`, `delivery_date`, `delivery_slot`, `delivery_notes`, `promo_code`, `discount_amount`, `total_amount`, `status`, `date`) VALUES
('ORD-20261120-001', 1, 'Budi Santoso', '081234567890', 'Perumahan Griya Indah Asri Blok D2 No. 15, RT 04/RW 09, Cibinong, Bogor', 'Transfer Bank (BCA / Mandiri / BRI)', '21 Nov 2026', 'Pagi (09:00 - 12:00)', 'Pagar coklat, kabari satpam cluster', NULL, 0, 4500000, 'Selesai', '20 Nov 2026, 14:30'),
('ORD-20261121-002', 1, 'Budi Santoso', '081234567890', 'Perumahan Griya Indah Asri Blok D2 No. 15, RT 04/RW 09, Cibinong, Bogor', 'Cash on Delivery (Bayar di Tempat)', '22 Nov 2026', 'Siang (13:00 - 17:00)', 'Sekalian rakit di kamar utama lantai 2', NULL, 0, 6200000, 'Dikirim', '21 Nov 2026, 09:15'),
('ORD-20261122-003', 1, 'Budi Santoso', '081234567890', 'Perumahan Griya Indah Asri Blok D2 No. 15, RT 04/RW 09, Cibinong, Bogor', 'Transfer Bank (BCA / Mandiri / BRI)', '24 Nov 2026', 'Pagi (09:00 - 12:00)', '', 'CLUSTERBARU', 500000, 5300000, 'Diproses', '22 Nov 2026, 16:45')
ON DUPLICATE KEY UPDATE `status` = VALUES(`status`);

-- 4. Item Pesanan Sampel
INSERT INTO `order_items` (`order_id`, `furniture_id`, `name`, `variant`, `quantity`, `price`) VALUES
('ORD-20261120-001', 1, 'Sofa Minimalis Chesterfield 3 Seater', 'Emerald Velvet', 1, 4500000),
('ORD-20261121-002', 3, 'Lemari Pakaian Sliding 3 Pintu Modern', 'Putih Ivory', 1, 6200000),
('ORD-20261122-003', 2, 'Meja Makan Scandinavia 6 Kursi', 'Natural Jati', 1, 5800000);

-- 5. Promo Khusus Penghuni Perumahan
INSERT INTO `promos` (`code`, `title`, `discount_type`, `discount_value`, `max_discount`, `min_purchase`, `is_active`) VALUES
('CLUSTERBARU', 'Diskon Penghuni Baru 10% (Maks Rp 500.000)', 'percent', 10, 500000, 1500000, 1),
('RUMAHBARU', 'Cashback Isi Rumah 15% (Maks Rp 750.000)', 'percent', 15, 750000, 5000000, 1),
('GRATISRAKIT', 'Potongan Langsung Rp 200.000 Semua Produk', 'fixed', 200000, 200000, 2000000, 1)
ON DUPLICATE KEY UPDATE `title` = VALUES(`title`), `is_active` = VALUES(`is_active`);

-- 6. Ulasan Sampel Penghuni
INSERT INTO `reviews` (`user_id`, `furniture_id`, `order_id`, `user_name`, `rating`, `comment`) VALUES
(1, 1, 'ORD-20261120-001', 'Budi Santoso (Blok D2)', 5, 'Sofanya empuk banget, pas di ruang tamu tipe 36. Teknisi perakitan juga sangat rapi dan sopan.'),
(1, 1, NULL, 'Siti Rahma (Blok A5)', 5, 'Warna velvet-nya mewah dan pengiriman cepat ke cluster.'),
(1, 2, NULL, 'Hendra Wijaya (Blok C1)', 5, 'Kayu jatinya kokoh dan finishing halus, cocok buat keluarga besar.'),
(1, 3, NULL, 'Dewi Lestari (Blok B8)', 5, 'Pintu sliding enteng banget, hemat ruang untuk kamar utama.'),
(1, 4, NULL, 'Andi Pratama (Blok E3)', 5, 'Tidur jadi lebih nyenyak, tulang punggung nyaman.'),
(1, 9, NULL, 'Rina Kusuma (Blok F4)', 5, 'Paket ruang tamu tipe 36 sangat worth it, ukuran pas banget!');
