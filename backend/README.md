# Backend API Penjualan Furniture Perumahan v2.0 (Laragon)

Folder ini berisi backend **PHP 8+ & MySQL** untuk aplikasi Android **FurniHome** serta **Console Admin Web**.

---

## Struktur Folder Backend

```
backend/
├── config/
│   └── database.php             # Koneksi PDO MySQL (localhost, root, furniture_db)
├── helpers/
│   └── response.php             # CORS, JSON helper, Bearer/X-Api-Token auth, formatter
├── uploads/                     # Lokasi file upload bukti transfer & gambar produk
├── admin_dashboard.php          # GET ringkasan statistik & stok menipis untuk Admin Android
├── admin_furniture.php          # POST CRUD katalog & update stok untuk Admin Android
├── admin_promo.php              # GET/POST kelola kode promo untuk Admin Android
├── check_promo.php              # GET daftar promo / POST validasi kode promo
├── create_order.php             # POST buat pesanan (validasi stok, harga, promo di server)
├── database.sql                 # Schema & seed data lengkap v2.0
├── get_furniture.php            # GET katalog (kategori, search, house_type, sort, min/max price)
├── get_orders.php               # GET riwayat pesanan pengguna (Bearer token)
├── index.php                    # Console Admin Web (CRUD Produk, Kelola Order, Promo) & API Docs
├── login.php                    # POST login & generate api_token
├── register.php                 # POST daftar akun baru & generate api_token
├── reviews.php                  # GET ulasan produk / POST kirim ulasan
├── setup_db.php                 # Setup & migrasi database aman (support ?reset=1)
├── update_order_status.php      # POST ubah status (otomatis kembalikan stok jika Dibatalkan)
├── update_profile.php           # POST perbarui profil & alamat perumahan
├── upload_payment_proof.php     # POST upload bukti transfer bank
└── wishlist.php                 # GET/POST favorit pengguna
```

---

## Cara Memasang / Memperbarui di Laragon

1. Salin isi folder `backend/` ke `C:\laragon\www\furniture_api\`.
2. Jalankan Laragon → **Start All** (Apache & MySQL).
3. Buka browser ke `http://localhost/furniture_api/setup_db.php?redirect=1` (atau klik **Update / Setup Database Aman** di `http://localhost/furniture_api/`).
   - Untuk reset total ke data awal: buka `http://localhost/furniture_api/setup_db.php?reset=1&redirect=1`.

---

## Akun Demo

| Role | Email | Password |
|---|---|---|
| **User / Penghuni** | `budi@example.com` | `password123` |
| **Admin Web** | `admin@furnihome.id` | `admin123` |

## Kode Promo Demo
- `CLUSTERBARU` — Diskon 10% (Maks Rp 500.000, min belanja Rp 1.500.000)
- `RUMAHBARU` — Cashback 15% (Maks Rp 750.000, min belanja Rp 5.000.000)
- `GRATISRAKIT` — Potongan langsung Rp 200.000 (min belanja Rp 2.000.000)
