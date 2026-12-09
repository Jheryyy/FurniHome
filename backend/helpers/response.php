<?php
// backend/helpers/response.php
declare(strict_types=1);

// Set header CORS agar bisa diakses dari emulator Android, device fisik, maupun web browser
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Max-Age: 3600");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Api-Token, X-Requested-With");

// Handle preflight OPTIONS request
if (isset($_SERVER['REQUEST_METHOD']) && $_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit;
}

/**
 * Mengirimkan response JSON standar
 */
function sendJsonResponse(int $statusCode, bool $success, string $message, $data = null, array $extra = []): void {
    http_response_code($statusCode);
    $response = [
        'success' => $success,
        'message' => $message,
    ];

    if ($data !== null) {
        $response['data'] = $data;
    }

    foreach ($extra as $key => $val) {
        $response[$key] = $val;
    }

    echo json_encode($response, JSON_UNESCAPED_UNICODE | JSON_PRETTY_PRINT);
    exit;
}

/**
 * Membaca payload JSON dari body request (Retrofit @Body) atau dari $_POST form
 */
function getJsonInput(): array {
    $rawInput = file_get_contents("php://input");
    if (!empty($rawInput)) {
        $decoded = json_decode($rawInput, true);
        if (is_array($decoded)) {
            return $decoded;
        }
    }
    return $_POST ?: [];
}

/**
 * Mengambil token autentikasi dari header Authorization Bearer atau X-Api-Token
 */
function getBearerToken(): ?string {
    $headers = [];
    if (function_exists('apache_request_headers')) {
        $rawHeaders = apache_request_headers();
        if (is_array($rawHeaders)) {
            $headers = array_change_key_case($rawHeaders, CASE_LOWER);
        }
    }

    $auth = $headers['authorization']
        ?? ($_SERVER['HTTP_AUTHORIZATION'] ?? ($_SERVER['REDIRECT_HTTP_AUTHORIZATION'] ?? ''));

    if (!empty($auth) && preg_match('/Bearer\s+(.+)/i', $auth, $matches)) {
        return trim($matches[1]);
    }

    $xToken = $headers['x-api-token'] ?? ($_SERVER['HTTP_X_API_TOKEN'] ?? '');
    if (!empty($xToken)) {
        return trim($xToken);
    }

    return null;
}

/**
 * Mencari user yang sedang login berdasarkan token (jika ada)
 */
function getAuthenticatedUser(PDO $db): ?array {
    $token = getBearerToken();
    if (empty($token)) {
        return null;
    }

    $stmt = $db->prepare("SELECT id, name, email, phone, housing_address, role FROM users WHERE api_token = :token LIMIT 1");
    $stmt->execute([':token' => $token]);
    $user = $stmt->fetch();
    return $user ?: null;
}

/**
 * Menghasilkan URL base API saat ini untuk link file upload
 */
function getApiBaseUrl(): string {
    $scheme = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off') ? 'https' : 'http';
    $host = $_SERVER['HTTP_HOST'] ?? 'localhost';
    $scriptDir = rtrim(str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'] ?? '')), '/');
    return "{$scheme}://{$host}{$scriptDir}";
}

/**
 * Memformat baris furniture DB menjadi payload JSON seragam
 */
function formatFurnitureRow(array $row): array {
    $gallery = [];
    if (!empty($row['gallery_urls'])) {
        $decodedGallery = json_decode((string)$row['gallery_urls'], true);
        if (is_array($decodedGallery)) {
            $gallery = array_values(array_filter(array_map('strval', $decodedGallery)));
        }
    }
    if (empty($gallery) && !empty($row['image_url'])) {
        $gallery = [(string)$row['image_url']];
    }

    $variants = [];
    if (!empty($row['variants'])) {
        $decodedVariants = json_decode((string)$row['variants'], true);
        if (is_array($decodedVariants)) {
            $variants = array_values(array_filter(array_map('strval', $decodedVariants)));
        }
    }

    return [
        'id'           => (int)$row['id'],
        'name'         => (string)$row['name'],
        'category'     => (string)$row['category'],
        'price'        => (int)$row['price'],
        'dimensions'   => (string)$row['dimensions'],
        'material'     => (string)$row['material'],
        'stock'        => (int)$row['stock'],
        'description'  => (string)$row['description'],
        'image_url'    => (string)$row['image_url'],
        'gallery_urls' => $gallery,
        'variants'     => $variants,
        'is_bundle'    => ((int)($row['is_bundle'] ?? 0)) === 1,
        'house_type'   => (string)($row['house_type'] ?? 'Semua Tipe'),
        'rating_avg'   => (float)($row['rating_avg'] ?? 4.9),
        'review_count' => (int)($row['review_count'] ?? 0)
    ];
}
