<?php
// backend/reviews.php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/helpers/response.php';

$database = new Database();
$db = $database->getConnection();

if ($db === null) {
    sendJsonResponse(500, false, "Koneksi database belum siap.");
}

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $furnitureId = isset($_GET['furniture_id']) ? (int)$_GET['furniture_id'] : 0;
    if ($furnitureId <= 0) {
        sendJsonResponse(400, false, "Parameter furniture_id wajib diisi.", []);
    }

    try {
        $stmt = $db->prepare("
            SELECT id, user_id, furniture_id, order_id, user_name, rating, comment,
                   DATE_FORMAT(created_at, '%d %b %Y') AS review_date
            FROM reviews
            WHERE furniture_id = :fid
            ORDER BY created_at DESC
        ");
        $stmt->execute([':fid' => $furnitureId]);
        $rows = $stmt->fetchAll();

        $reviews = array_map(static function (array $r): array {
            return [
                'id' => (int)$r['id'],
                'user_id' => (int)$r['user_id'],
                'furniture_id' => (int)$r['furniture_id'],
                'order_id' => $r['order_id'] !== null ? (string)$r['order_id'] : null,
                'user_name' => (string)$r['user_name'],
                'rating' => (int)$r['rating'],
                'comment' => (string)$r['comment'],
                'date' => (string)($r['review_date'] ?? '')
            ];
        }, $rows);

        sendJsonResponse(200, true, "Ulasan penghuni berhasil diambil", $reviews);
    } catch (PDOException $e) {
        sendJsonResponse(500, false, "Gagal mengambil ulasan: " . $e->getMessage(), []);
    }
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $authUser = getAuthenticatedUser($db);
    if ($authUser === null) {
        sendJsonResponse(401, false, "Sesi tidak valid. Silakan login terlebih dahulu.");
    }

    $input = getJsonInput();
    $furnitureId = (int)($input['furniture_id'] ?? 0);
    $orderId = trim((string)($input['order_id'] ?? ''));
    $rating = (int)($input['rating'] ?? 5);
    $comment = trim((string)($input['comment'] ?? ''));

    if ($furnitureId <= 0 || $rating < 1 || $rating > 5 || empty($comment)) {
        sendJsonResponse(400, false, "Pilih rating 1-5 bintang dan tulis ulasan Anda.");
    }

    try {
        $db->beginTransaction();

        // Hindari duplikasi ulasan untuk order & produk yang sama
        if ($orderId !== '') {
            $dup = $db->prepare("SELECT id FROM reviews WHERE user_id = :uid AND furniture_id = :fid AND order_id = :oid LIMIT 1");
            $dup->execute([':uid' => (int)$authUser['id'], ':fid' => $furnitureId, ':oid' => $orderId]);
            if ($dup->fetch()) {
                $db->rollBack();
                sendJsonResponse(409, false, "Anda sudah memberikan ulasan untuk produk pada pesanan ini.");
            }
        }

        $ins = $db->prepare("
            INSERT INTO reviews (user_id, furniture_id, order_id, user_name, rating, comment)
            VALUES (:uid, :fid, :oid, :uname, :rating, :comment)
        ");
        $ins->execute([
            ':uid' => (int)$authUser['id'],
            ':fid' => $furnitureId,
            ':oid' => $orderId !== '' ? $orderId : null,
            ':uname' => (string)$authUser['name'],
            ':rating' => $rating,
            ':comment' => $comment
        ]);

        // Hitung ulang rata-rata rating produk
        $agg = $db->prepare("SELECT ROUND(AVG(rating), 1) AS avg_rating, COUNT(*) AS total_reviews FROM reviews WHERE furniture_id = :fid");
        $agg->execute([':fid' => $furnitureId]);
        $stats = $agg->fetch();

        $upd = $db->prepare("UPDATE furnitures SET rating_avg = :avg, review_count = :cnt WHERE id = :fid");
        $upd->execute([
            ':avg' => (float)($stats['avg_rating'] ?? 5.0),
            ':cnt' => (int)($stats['total_reviews'] ?? 1),
            ':fid' => $furnitureId
        ]);

        $db->commit();
        sendJsonResponse(200, true, "Terima kasih! Ulasan Anda berhasil disimpan.", [
            'rating_avg' => (float)($stats['avg_rating'] ?? 5.0),
            'review_count' => (int)($stats['total_reviews'] ?? 1)
        ]);
    } catch (PDOException $e) {
        if ($db->inTransaction()) {
            $db->rollBack();
        }
        sendJsonResponse(500, false, "Gagal menyimpan ulasan: " . $e->getMessage());
    }
}

sendJsonResponse(405, false, "Method tidak diizinkan.");
