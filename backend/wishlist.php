<?php
// backend/wishlist.php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/helpers/response.php';

$database = new Database();
$db = $database->getConnection();

if ($db === null) {
    sendJsonResponse(500, false, "Koneksi database belum siap.");
}

$authUser = getAuthenticatedUser($db);
if ($authUser === null) {
    sendJsonResponse(401, false, "Sesi tidak valid. Silakan login terlebih dahulu.");
}

$userId = (int)$authUser['id'];

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    try {
        $stmt = $db->prepare("
            SELECT f.id, f.name, f.category, f.price, f.dimensions, f.material, f.stock,
                   f.description, f.image_url, f.gallery_urls, f.variants, f.is_bundle,
                   f.house_type, f.rating_avg, f.review_count
            FROM wishlists w
            INNER JOIN furnitures f ON w.furniture_id = f.id
            WHERE w.user_id = :user_id
            ORDER BY w.created_at DESC
        ");
        $stmt->execute([':user_id' => $userId]);
        $rows = $stmt->fetchAll();
        $list = array_map('formatFurnitureRow', $rows);
        sendJsonResponse(200, true, "Daftar favorit berhasil diambil", $list);
    } catch (PDOException $e) {
        sendJsonResponse(500, false, "Gagal mengambil wishlist: " . $e->getMessage(), []);
    }
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $input = getJsonInput();
    $furnitureId = (int)($input['furniture_id'] ?? 0);

    if ($furnitureId <= 0) {
        sendJsonResponse(400, false, "ID furnitur tidak valid.");
    }

    try {
        $check = $db->prepare("SELECT id FROM wishlists WHERE user_id = :uid AND furniture_id = :fid LIMIT 1");
        $check->execute([':uid' => $userId, ':fid' => $furnitureId]);
        $existing = $check->fetch();

        if ($existing) {
            $del = $db->prepare("DELETE FROM wishlists WHERE id = :id");
            $del->execute([':id' => (int)$existing['id']]);
            sendJsonResponse(200, true, "Dihapus dari favorit.", ['is_favorite' => false, 'furniture_id' => $furnitureId]);
        } else {
            $ins = $db->prepare("INSERT INTO wishlists (user_id, furniture_id) VALUES (:uid, :fid)");
            $ins->execute([':uid' => $userId, ':fid' => $furnitureId]);
            sendJsonResponse(200, true, "Disimpan ke favorit.", ['is_favorite' => true, 'furniture_id' => $furnitureId]);
        }
    } catch (PDOException $e) {
        sendJsonResponse(500, false, "Gagal memperbarui favorit: " . $e->getMessage());
    }
}

sendJsonResponse(405, false, "Method tidak diizinkan.");
