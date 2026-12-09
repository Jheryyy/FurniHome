<?php
// backend/get_orders.php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/helpers/response.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendJsonResponse(405, false, "Method tidak diizinkan. Gunakan GET.");
}

$database = new Database();
$db = $database->getConnection();

if ($db === null) {
    sendJsonResponse(500, false, "Koneksi database belum siap. Buka http://localhost/furniture_api/ untuk setup otomatis.", []);
}

$authUser = getAuthenticatedUser($db);
if ($authUser === null) {
    sendJsonResponse(401, false, "Sesi tidak valid. Silakan login terlebih dahulu.", []);
}

$requestedUserId = isset($_GET['user_id']) ? (int)$_GET['user_id'] : 0;
$isAdmin = (($authUser['role'] ?? 'user') === 'admin');
$targetUserId = $isAdmin && $requestedUserId === 0 ? 0 : (int)$authUser['id'];

try {
    if ($targetUserId > 0) {
        $orderStmt = $db->prepare("
            SELECT id, user_id, customer_name, phone, shipping_address, payment_method,
                   delivery_date, delivery_slot, delivery_notes, promo_code, discount_amount,
                   total_amount, payment_proof_url, status, date, created_at
            FROM orders
            WHERE user_id = :user_id
            ORDER BY created_at DESC
        ");
        $orderStmt->execute([':user_id' => $targetUserId]);
    } else {
        $orderStmt = $db->query("
            SELECT id, user_id, customer_name, phone, shipping_address, payment_method,
                   delivery_date, delivery_slot, delivery_notes, promo_code, discount_amount,
                   total_amount, payment_proof_url, status, date, created_at
            FROM orders
            ORDER BY created_at DESC
        ");
    }

    $orders = $orderStmt->fetchAll();

    if (empty($orders)) {
        sendJsonResponse(200, true, "Belum ada pesanan.", []);
    }

    $itemStmt = $db->prepare("
        SELECT 
            oi.id AS item_id,
            oi.order_id,
            oi.furniture_id,
            oi.name AS item_name,
            oi.variant,
            oi.quantity,
            oi.price AS item_price,
            f.name AS furniture_name,
            f.category,
            f.dimensions,
            f.material,
            f.stock,
            f.description,
            f.image_url,
            f.gallery_urls,
            f.variants,
            f.is_bundle,
            f.house_type,
            f.rating_avg,
            f.review_count
        FROM order_items oi
        LEFT JOIN furnitures f ON oi.furniture_id = f.id
        WHERE oi.order_id = :order_id
        ORDER BY oi.id ASC
    ");

    $resultOrders = [];

    foreach ($orders as $order) {
        $itemStmt->execute([':order_id' => $order['id']]);
        $rawItems = $itemStmt->fetchAll();

        $cartItems = [];
        foreach ($rawItems as $it) {
            $furnRow = [
                'id' => (int)($it['furniture_id'] ?: $it['item_id']),
                'name' => (string)($it['furniture_name'] ?: $it['item_name']),
                'category' => (string)($it['category'] ?: 'Furniture'),
                'price' => (int)($it['item_price'] ?: 0),
                'dimensions' => (string)($it['dimensions'] ?: '-'),
                'material' => (string)($it['material'] ?: '-'),
                'stock' => (int)($it['stock'] ?: 0),
                'description' => (string)($it['description'] ?: $it['item_name']),
                'image_url' => (string)($it['image_url'] ?: 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80'),
                'gallery_urls' => $it['gallery_urls'] ?? null,
                'variants' => $it['variants'] ?? null,
                'is_bundle' => $it['is_bundle'] ?? 0,
                'house_type' => $it['house_type'] ?? 'Semua Tipe',
                'rating_avg' => $it['rating_avg'] ?? 4.9,
                'review_count' => $it['review_count'] ?? 0
            ];

            $cartItems[] = [
                'id' => (int)$it['item_id'],
                'furniture' => formatFurnitureRow($furnRow),
                'variant' => $it['variant'] !== null ? (string)$it['variant'] : null,
                'quantity' => (int)$it['quantity']
            ];
        }

        $resultOrders[] = [
            'id' => (string)$order['id'],
            'user_id' => (int)$order['user_id'],
            'customer_name' => (string)$order['customer_name'],
            'phone' => (string)$order['phone'],
            'shipping_address' => (string)$order['shipping_address'],
            'payment_method' => (string)$order['payment_method'],
            'delivery_date' => $order['delivery_date'] !== null ? (string)$order['delivery_date'] : null,
            'delivery_slot' => $order['delivery_slot'] !== null ? (string)$order['delivery_slot'] : null,
            'delivery_notes' => $order['delivery_notes'] !== null ? (string)$order['delivery_notes'] : null,
            'promo_code' => $order['promo_code'] !== null ? (string)$order['promo_code'] : null,
            'discount_amount' => (int)($order['discount_amount'] ?? 0),
            'total_amount' => (int)$order['total_amount'],
            'payment_proof_url' => $order['payment_proof_url'] !== null ? (string)$order['payment_proof_url'] : null,
            'status' => (string)$order['status'],
            'date' => (string)$order['date'],
            'items' => $cartItems
        ];
    }

    sendJsonResponse(200, true, "Data pesanan berhasil diambil", $resultOrders);
} catch (PDOException $e) {
    sendJsonResponse(500, false, "Gagal mengambil data pesanan: " . $e->getMessage(), []);
}
