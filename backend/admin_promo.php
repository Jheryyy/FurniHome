<?php
// backend/admin_promo.php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/helpers/response.php';

$database = new Database();
$db = $database->getConnection();

if ($db === null) {
    sendJsonResponse(500, false, "Koneksi database belum siap.");
}

$authUser = getAuthenticatedUser($db);
if ($authUser === null || ($authUser['role'] ?? 'user') !== 'admin') {
    sendJsonResponse(403, false, "Akses ditolak. Hanya Admin yang dapat mengelola promo.");
}

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    try {
        $stmt = $db->query("
            SELECT id, code, title, discount_type, discount_value, max_discount, min_purchase, is_active
            FROM promos
            ORDER BY id DESC
        ");
        $rows = array_map(static function (array $p): array {
            return [
                'id' => (int)$p['id'],
                'code' => (string)$p['code'],
                'title' => (string)$p['title'],
                'discount_type' => (string)$p['discount_type'],
                'discount_value' => (int)$p['discount_value'],
                'max_discount' => (int)$p['max_discount'],
                'min_purchase' => (int)$p['min_purchase'],
                'is_active' => (int)$p['is_active']
            ];
        }, $stmt->fetchAll());
        sendJsonResponse(200, true, "Daftar semua promo berhasil diambil", $rows);
    } catch (PDOException $e) {
        sendJsonResponse(500, false, "Gagal mengambil daftar promo: " . $e->getMessage(), []);
    }
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendJsonResponse(405, false, "Method tidak diizinkan.");
}

$input = getJsonInput();
$action = strtolower(trim((string)($input['action'] ?? 'save')));
$id = (int)($input['id'] ?? 0);
$code = strtoupper(trim((string)($input['code'] ?? '')));

try {
    if ($action === 'toggle') {
        if ($id > 0) {
            $stmt = $db->prepare("UPDATE promos SET is_active = 1 - is_active WHERE id = :id");
            $stmt->execute([':id' => $id]);
        } elseif ($code !== '') {
            $stmt = $db->prepare("UPDATE promos SET is_active = 1 - is_active WHERE UPPER(code) = :code");
            $stmt->execute([':code' => $code]);
        } else {
            sendJsonResponse(400, false, "ID atau kode promo wajib disertakan.");
        }
        sendJsonResponse(200, true, "Status promo berhasil diperbarui.");
    }

    if ($action === 'delete') {
        if ($id > 0) {
            $stmt = $db->prepare("DELETE FROM promos WHERE id = :id");
            $stmt->execute([':id' => $id]);
        } elseif ($code !== '') {
            $stmt = $db->prepare("DELETE FROM promos WHERE UPPER(code) = :code");
            $stmt->execute([':code' => $code]);
        } else {
            sendJsonResponse(400, false, "ID atau kode promo wajib disertakan.");
        }
        sendJsonResponse(200, true, "Promo berhasil dihapus.");
    }

    // Save (insert or update)
    $title = trim((string)($input['title'] ?? ''));
    $discountType = (($input['discount_type'] ?? 'percent') === 'fixed') ? 'fixed' : 'percent';
    $discountValue = max(1, (int)($input['discount_value'] ?? 0));
    $maxDiscount = max(0, (int)($input['max_discount'] ?? 0));
    $minPurchase = max(0, (int)($input['min_purchase'] ?? 0));
    $isActive = isset($input['is_active']) ? ((int)$input['is_active'] ? 1 : 0) : 1;

    if ($code === '' || $title === '') {
        sendJsonResponse(400, false, "Kode promo dan judul promo wajib diisi.");
    }

    if ($id > 0) {
        $stmt = $db->prepare("
            UPDATE promos
            SET code = :code, title = :title, discount_type = :type, discount_value = :val,
                max_discount = :maxd, min_purchase = :minp, is_active = :active
            WHERE id = :id
        ");
        $stmt->execute([
            ':code' => $code,
            ':title' => $title,
            ':type' => $discountType,
            ':val' => $discountValue,
            ':maxd' => $maxDiscount,
            ':minp' => $minPurchase,
            ':active' => $isActive,
            ':id' => $id
        ]);
    } else {
        $stmt = $db->prepare("
            INSERT INTO promos (code, title, discount_type, discount_value, max_discount, min_purchase, is_active)
            VALUES (:code, :title, :type, :val, :maxd, :minp, :active)
            ON DUPLICATE KEY UPDATE
                title = VALUES(title), discount_type = VALUES(discount_type),
                discount_value = VALUES(discount_value), max_discount = VALUES(max_discount),
                min_purchase = VALUES(min_purchase), is_active = VALUES(is_active)
        ");
        $stmt->execute([
            ':code' => $code,
            ':title' => $title,
            ':type' => $discountType,
            ':val' => $discountValue,
            ':maxd' => $maxDiscount,
            ':minp' => $minPurchase,
            ':active' => $isActive
        ]);
    }

    sendJsonResponse(200, true, "Promo {$code} berhasil disimpan!", [
        'code' => $code,
        'title' => $title,
        'discount_type' => $discountType,
        'discount_value' => $discountValue,
        'max_discount' => $maxDiscount,
        'min_purchase' => $minPurchase,
        'is_active' => $isActive
    ]);
} catch (PDOException $e) {
    sendJsonResponse(500, false, "Gagal mengelola promo: " . $e->getMessage());
}
