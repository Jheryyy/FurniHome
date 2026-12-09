<?php
// backend/upload_payment_proof.php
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
if ($authUser === null) {
    sendJsonResponse(401, false, "Sesi tidak valid. Silakan login kembali.");
}

$orderId = trim($_POST['order_id'] ?? '');
$jsonInput = [];
if (empty($orderId)) {
    $jsonInput = getJsonInput();
    $orderId = trim($jsonInput['order_id'] ?? '');
}

if (empty($orderId)) {
    sendJsonResponse(400, false, "Parameter order_id wajib disertakan.");
}

$check = $db->prepare("SELECT id, user_id FROM orders WHERE id = :id LIMIT 1");
$check->execute([':id' => $orderId]);
$order = $check->fetch();

if (!$order) {
    sendJsonResponse(404, false, "Pesanan {$orderId} tidak ditemukan.");
}

if ((int)$order['user_id'] !== (int)$authUser['id'] && ($authUser['role'] ?? 'user') !== 'admin') {
    sendJsonResponse(403, false, "Anda tidak memiliki izin mengunggah bukti untuk pesanan ini.");
}

$uploadDir = __DIR__ . '/uploads/proofs';
if (!is_dir($uploadDir)) {
    mkdir($uploadDir, 0775, true);
}

$allowedExts = ['jpg', 'jpeg', 'png', 'webp'];
$fileName = null;

if (isset($_FILES['proof_image']) && $_FILES['proof_image']['error'] === UPLOAD_ERR_OK) {
    $tmpPath = $_FILES['proof_image']['tmp_name'];
    $origName = $_FILES['proof_image']['name'] ?? 'proof.jpg';
    $ext = strtolower(pathinfo($origName, PATHINFO_EXTENSION));
    if (!in_array($ext, $allowedExts, true)) {
        sendJsonResponse(400, false, "Format file harus JPG, PNG, atau WEBP.");
    }
    if (filesize($tmpPath) > 5 * 1024 * 1024) {
        sendJsonResponse(400, false, "Ukuran file maksimal 5 MB.");
    }
    $imageInfo = @getimagesize($tmpPath);
    if ($imageInfo === false) {
        sendJsonResponse(400, false, "File bukan gambar yang valid.");
    }

    $safeOrder = preg_replace('/[^A-Za-z0-9_-]/', '', $orderId);
    $fileName = "proof_{$safeOrder}_" . time() . "." . $ext;
    $destPath = $uploadDir . '/' . $fileName;

    if (!move_uploaded_file($tmpPath, $destPath)) {
        sendJsonResponse(500, false, "Gagal menyimpan file bukti transfer.");
    }
} elseif (!empty($jsonInput['image_base64'])) {
    $base64 = (string)$jsonInput['image_base64'];
    if (preg_match('/^data:image\/(\w+);base64,/', $base64, $matches)) {
        $ext = strtolower($matches[1]);
        $base64 = substr($base64, strpos($base64, ',') + 1);
    } else {
        $ext = 'jpg';
    }
    if ($ext === 'jpeg') {
        $ext = 'jpg';
    }
    if (!in_array($ext, $allowedExts, true)) {
        sendJsonResponse(400, false, "Format gambar tidak didukung.");
    }
    $binary = base64_decode($base64, true);
    if ($binary === false || strlen($binary) > 5 * 1024 * 1024) {
        sendJsonResponse(400, false, "Data gambar tidak valid atau melebihi 5 MB.");
    }

    $safeOrder = preg_replace('/[^A-Za-z0-9_-]/', '', $orderId);
    $fileName = "proof_{$safeOrder}_" . time() . "." . $ext;
    file_put_contents($uploadDir . '/' . $fileName, $binary);
} else {
    sendJsonResponse(400, false, "Pilih gambar bukti transfer terlebih dahulu.");
}

$proofUrl = getApiBaseUrl() . '/uploads/proofs/' . $fileName;

try {
    $updateStmt = $db->prepare("UPDATE orders SET payment_proof_url = :url WHERE id = :id");
    $updateStmt->execute([
        ':url' => $proofUrl,
        ':id' => $orderId
    ]);

    sendJsonResponse(200, true, "Bukti transfer berhasil diunggah! Menunggu verifikasi admin.", [
        'order_id' => $orderId,
        'payment_proof_url' => $proofUrl
    ]);
} catch (PDOException $e) {
    sendJsonResponse(500, false, "Gagal menyimpan bukti transfer: " . $e->getMessage());
}
