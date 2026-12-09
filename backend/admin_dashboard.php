<?php
// backend/admin_dashboard.php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/helpers/response.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendJsonResponse(405, false, "Method tidak diizinkan. Gunakan GET.");
}

$database = new Database();
$db = $database->getConnection();

if ($db === null) {
    sendJsonResponse(500, false, "Koneksi database belum siap.");
}

$authUser = getAuthenticatedUser($db);
if ($authUser === null || ($authUser['role'] ?? 'user') !== 'admin') {
    sendJsonResponse(403, false, "Akses ditolak. Hanya Admin yang dapat melihat dashboard.");
}

try {
    $totalUsers = (int)$db->query("SELECT COUNT(*) FROM users WHERE role = 'user'")->fetchColumn();
    $totalFurniture = (int)$db->query("SELECT COUNT(*) FROM furnitures")->fetchColumn();
    $lowStockCount = (int)$db->query("SELECT COUNT(*) FROM furnitures WHERE stock <= 5")->fetchColumn();
    $totalOrders = (int)$db->query("SELECT COUNT(*) FROM orders")->fetchColumn();
    $pendingOrders = (int)$db->query("SELECT COUNT(*) FROM orders WHERE status = 'Pending'")->fetchColumn();
    $activeOrders = (int)$db->query("SELECT COUNT(*) FROM orders WHERE status IN ('Pending', 'Diproses', 'Dikirim')")->fetchColumn();
    $completedOrders = (int)$db->query("SELECT COUNT(*) FROM orders WHERE status = 'Selesai'")->fetchColumn();
    $totalRevenue = (int)$db->query("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status != 'Dibatalkan'")->fetchColumn();
    $activePromos = (int)$db->query("SELECT COUNT(*) FROM promos WHERE is_active = 1")->fetchColumn();

    $lowStockStmt = $db->query("
        SELECT id, name, category, price, dimensions, material, stock, description,
               image_url, gallery_urls, variants, is_bundle, house_type, rating_avg, review_count
        FROM furnitures
        WHERE stock <= 5
        ORDER BY stock ASC, id ASC
    ");
    $lowStockItems = array_map('formatFurnitureRow', $lowStockStmt->fetchAll());

    sendJsonResponse(200, true, "Ringkasan dashboard admin berhasil diambil", [
        'total_users' => $totalUsers,
        'total_furniture' => $totalFurniture,
        'low_stock_count' => $lowStockCount,
        'total_orders' => $totalOrders,
        'pending_orders' => $pendingOrders,
        'active_orders' => $activeOrders,
        'completed_orders' => $completedOrders,
        'total_revenue' => $totalRevenue,
        'active_promos' => $activePromos,
        'low_stock_items' => $lowStockItems
    ]);
} catch (PDOException $e) {
    sendJsonResponse(500, false, "Gagal memuat ringkasan admin: " . $e->getMessage());
}
