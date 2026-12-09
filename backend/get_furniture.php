<?php
// backend/get_furniture.php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/helpers/response.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendJsonResponse(405, false, "Method tidak diizinkan. Gunakan GET.");
}

$category = trim($_GET['category'] ?? '');
$search = trim($_GET['search'] ?? '');
$houseType = trim($_GET['house_type'] ?? '');
$sort = trim($_GET['sort'] ?? 'default');
$minPrice = isset($_GET['min_price']) && $_GET['min_price'] !== '' ? (int)$_GET['min_price'] : null;
$maxPrice = isset($_GET['max_price']) && $_GET['max_price'] !== '' ? (int)$_GET['max_price'] : null;

$database = new Database();
$db = $database->getConnection();

if ($db === null) {
    sendJsonResponse(500, false, "Koneksi database belum siap. Buka http://localhost/furniture_api/ untuk setup otomatis.", []);
}

try {
    $sql = "SELECT id, name, category, price, dimensions, material, stock, description, image_url, gallery_urls, variants, is_bundle, house_type, rating_avg, review_count FROM furnitures WHERE 1=1";
    $params = [];

    if (!empty($category) && strcasecmp($category, "Semua") !== 0) {
        if (strcasecmp($category, "Paket Rumah") === 0) {
            $sql .= " AND (LOWER(category) = 'paket rumah' OR is_bundle = 1)";
        } else {
            $sql .= " AND LOWER(category) = LOWER(:category)";
            $params[':category'] = $category;
        }
    }

    if (!empty($houseType) && strcasecmp($houseType, "Semua Tipe") !== 0) {
        $sql .= " AND (LOWER(house_type) = LOWER(:house_type) OR LOWER(house_type) = 'semua tipe')";
        $params[':house_type'] = $houseType;
    }

    if ($minPrice !== null && $minPrice > 0) {
        $sql .= " AND price >= :min_price";
        $params[':min_price'] = $minPrice;
    }

    if ($maxPrice !== null && $maxPrice > 0) {
        $sql .= " AND price <= :max_price";
        $params[':max_price'] = $maxPrice;
    }

    if (!empty($search)) {
        $sql .= " AND (name LIKE :search_name OR description LIKE :search_desc OR material LIKE :search_mat OR house_type LIKE :search_house)";
        $searchTerm = '%' . $search . '%';
        $params[':search_name'] = $searchTerm;
        $params[':search_desc'] = $searchTerm;
        $params[':search_mat'] = $searchTerm;
        $params[':search_house'] = $searchTerm;
    }

    $orderBy = match ($sort) {
        'price_asc' => "price ASC, id ASC",
        'price_desc' => "price DESC, id ASC",
        'rating' => "rating_avg DESC, review_count DESC, id ASC",
        'newest' => "id DESC",
        default => "is_bundle DESC, id ASC"
    };
    $sql .= " ORDER BY {$orderBy}";

    $stmt = $db->prepare($sql);
    $stmt->execute($params);
    $rows = $stmt->fetchAll();

    $furnitureList = array_map('formatFurnitureRow', $rows);

    sendJsonResponse(200, true, "Data furnitur berhasil diambil", $furnitureList);
} catch (PDOException $e) {
    sendJsonResponse(500, false, "Gagal mengambil data furnitur: " . $e->getMessage(), []);
}
