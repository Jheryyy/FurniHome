<?php
// backend/admin_furniture.php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/helpers/response.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendJsonResponse(405, false, "Method tidak diizinkan. Gunakan POST.");
}

$database = new Database();
$db = $database->getConnection();

if ($db === null) {
    sendJsonResponse(500, false, "Koneksi database belum siap.");
}

$authUser = getAuthenticatedUser($db);
if ($authUser === null || ($authUser['role'] ?? 'user') !== 'admin') {
    sendJsonResponse(403, false, "Akses ditolak. Hanya Admin yang dapat mengelola katalog.");
}

$input = getJsonInput();
$action = strtolower(trim((string)($input['action'] ?? 'save')));
$id = (int)($input['id'] ?? 0);

try {
    if ($action === 'delete') {
        if ($id <= 0) {
            sendJsonResponse(400, false, "ID produk wajib disertakan untuk menghapus.");
        }
        $stmt = $db->prepare("DELETE FROM furnitures WHERE id = :id");
        $stmt->execute([':id' => $id]);
        if ($stmt->rowCount() === 0) {
            sendJsonResponse(404, false, "Produk #{$id} tidak ditemukan.");
        }
        sendJsonResponse(200, true, "Produk #{$id} berhasil dihapus.");
    }

    if ($action === 'update_stock') {
        $stock = max(0, (int)($input['stock'] ?? 0));
        if ($id <= 0) {
            sendJsonResponse(400, false, "ID produk tidak valid.");
        }
        $stmt = $db->prepare("UPDATE furnitures SET stock = :stock WHERE id = :id");
        $stmt->execute([':stock' => $stock, ':id' => $id]);

        $fetch = $db->prepare("SELECT * FROM furnitures WHERE id = :id LIMIT 1");
        $fetch->execute([':id' => $id]);
        $row = $fetch->fetch();
        if (!$row) {
            sendJsonResponse(404, false, "Produk tidak ditemukan.");
        }
        sendJsonResponse(200, true, "Stok produk diperbarui menjadi {$stock} unit.", formatFurnitureRow($row));
    }

    // Create / Update furniture
    $name = trim((string)($input['name'] ?? ''));
    $category = trim((string)($input['category'] ?? 'Sofa'));
    $price = (int)($input['price'] ?? 0);
    $dimensions = trim((string)($input['dimensions'] ?? '-'));
    $material = trim((string)($input['material'] ?? '-'));
    $stock = max(0, (int)($input['stock'] ?? 0));
    $description = trim((string)($input['description'] ?? ''));
    $imageUrl = trim((string)($input['image_url'] ?? ''));
    $houseType = trim((string)($input['house_type'] ?? 'Semua Tipe'));
    $isBundle = !empty($input['is_bundle']) ? 1 : 0;

    if ($name === '' || $price <= 0) {
        sendJsonResponse(400, false, "Nama produk dan harga harus diisi dengan benar.");
    }

    if ($imageUrl === '') {
        $imageUrl = 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80';
    }

    $galleryInput = $input['gallery_urls'] ?? [];
    if (is_string($galleryInput)) {
        $galleryArr = array_values(array_filter(array_map('trim', preg_split('/[\r\n,]+/', $galleryInput))));
    } elseif (is_array($galleryInput)) {
        $galleryArr = array_values(array_filter(array_map('trim', array_map('strval', $galleryInput))));
    } else {
        $galleryArr = [];
    }
    if (!in_array($imageUrl, $galleryArr, true)) {
        array_unshift($galleryArr, $imageUrl);
    }
    $galleryJson = json_encode($galleryArr, JSON_UNESCAPED_UNICODE);

    $variantsInput = $input['variants'] ?? [];
    if (is_string($variantsInput)) {
        $variantsArr = array_values(array_filter(array_map('trim', explode(',', $variantsInput))));
    } elseif (is_array($variantsInput)) {
        $variantsArr = array_values(array_filter(array_map('trim', array_map('strval', $variantsInput))));
    } else {
        $variantsArr = [];
    }
    $variantsJson = json_encode($variantsArr, JSON_UNESCAPED_UNICODE);

    if ($id > 0) {
        $stmt = $db->prepare("
            UPDATE furnitures
            SET name = :name, category = :category, price = :price, dimensions = :dimensions,
                material = :material, stock = :stock, description = :description,
                image_url = :image_url, gallery_urls = :gallery_urls, variants = :variants,
                is_bundle = :is_bundle, house_type = :house_type
            WHERE id = :id
        ");
        $stmt->execute([
            ':name' => $name,
            ':category' => $category,
            ':price' => $price,
            ':dimensions' => $dimensions,
            ':material' => $material,
            ':stock' => $stock,
            ':description' => $description,
            ':image_url' => $imageUrl,
            ':gallery_urls' => $galleryJson,
            ':variants' => $variantsJson,
            ':is_bundle' => $isBundle,
            ':house_type' => $houseType,
            ':id' => $id
        ]);
        $targetId = $id;
        $msg = "Produk '{$name}' berhasil diperbarui.";
    } else {
        $stmt = $db->prepare("
            INSERT INTO furnitures (name, category, price, dimensions, material, stock, description, image_url, gallery_urls, variants, is_bundle, house_type)
            VALUES (:name, :category, :price, :dimensions, :material, :stock, :description, :image_url, :gallery_urls, :variants, :is_bundle, :house_type)
        ");
        $stmt->execute([
            ':name' => $name,
            ':category' => $category,
            ':price' => $price,
            ':dimensions' => $dimensions,
            ':material' => $material,
            ':stock' => $stock,
            ':description' => $description,
            ':image_url' => $imageUrl,
            ':gallery_urls' => $galleryJson,
            ':variants' => $variantsJson,
            ':is_bundle' => $isBundle,
            ':house_type' => $houseType
        ]);
        $targetId = (int)$db->lastInsertId();
        $msg = "Produk baru '{$name}' berhasil ditambahkan.";
    }

    $fetch = $db->prepare("SELECT * FROM furnitures WHERE id = :id LIMIT 1");
    $fetch->execute([':id' => $targetId]);
    $row = $fetch->fetch();

    sendJsonResponse(200, true, $msg, $row ? formatFurnitureRow($row) : null);
} catch (PDOException $e) {
    sendJsonResponse(500, false, "Gagal memproses data produk: " . $e->getMessage());
}
