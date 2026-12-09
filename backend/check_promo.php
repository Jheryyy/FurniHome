<?php
// backend/check_promo.php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/helpers/response.php';

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    // Kembalikan daftar promo aktif untuk info pengguna
    $database = new Database();
    $db = $database->getConnection();
    if ($db === null) {
        sendJsonResponse(500, false, "Koneksi database belum siap.", []);
    }
    $stmt = $db->query("SELECT code, title, discount_type, discount_value, max_discount, min_purchase FROM promos WHERE is_active = 1 ORDER BY id ASC");
    sendJsonResponse(200, true, "Daftar promo aktif", $stmt->fetchAll());
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendJsonResponse(405, false, "Method tidak diizinkan.");
}

$input = getJsonInput();
$code = strtoupper(trim($input['code'] ?? ''));
$subtotal = isset($input['subtotal']) ? (int)$input['subtotal'] : 0;

if (empty($code)) {
    sendJsonResponse(400, false, "Masukkan kode promo terlebih dahulu.");
}

$database = new Database();
$db = $database->getConnection();
if ($db === null) {
    sendJsonResponse(500, false, "Koneksi database belum siap.");
}

try {
    $stmt = $db->prepare("SELECT * FROM promos WHERE UPPER(code) = :code AND is_active = 1 LIMIT 1");
    $stmt->execute([':code' => $code]);
    $promo = $stmt->fetch();

    if (!$promo) {
        sendJsonResponse(404, false, "Kode promo '{$code}' tidak ditemukan atau sudah berakhir.");
    }

    $minPurchase = (int)$promo['min_purchase'];
    if ($subtotal < $minPurchase) {
        $formattedMin = number_format($minPurchase, 0, ',', '.');
        sendJsonResponse(400, false, "Minimal belanja untuk promo {$code} adalah Rp {$formattedMin}.");
    }

    $discount = 0;
    if ($promo['discount_type'] === 'percent') {
        $discount = (int)floor($subtotal * ((int)$promo['discount_value']) / 100);
        $maxDisc = (int)$promo['max_discount'];
        if ($maxDisc > 0 && $discount > $maxDisc) {
            $discount = $maxDisc;
        }
    } else {
        $discount = min($subtotal, (int)$promo['discount_value']);
    }

    sendJsonResponse(200, true, "Kode promo {$code} berhasil diterapkan!", [
        'code' => (string)$promo['code'],
        'title' => (string)$promo['title'],
        'discount_amount' => $discount
    ]);
} catch (PDOException $e) {
    sendJsonResponse(500, false, "Gagal memeriksa kode promo: " . $e->getMessage());
}
