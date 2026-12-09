<?php
// backend/register.php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/helpers/response.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendJsonResponse(405, false, "Method tidak diizinkan. Gunakan POST.");
}

$input = getJsonInput();
$name = trim($input['name'] ?? '');
$email = trim($input['email'] ?? '');
$password = trim($input['password'] ?? '');
$phone = trim($input['phone'] ?? '');
$housingAddress = trim($input['housing_address'] ?? '');

if (empty($name) || empty($email) || empty($password) || empty($phone) || empty($housingAddress)) {
    sendJsonResponse(400, false, "Semua data (nama, email, password, nomor telepon, alamat perumahan) wajib diisi!");
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    sendJsonResponse(400, false, "Format email tidak valid!");
}

if (strlen($password) < 6) {
    sendJsonResponse(400, false, "Kata sandi minimal 6 karakter!");
}

$database = new Database();
$db = $database->getConnection();

if ($db === null) {
    sendJsonResponse(500, false, "Koneksi database belum siap. Buka http://localhost/furniture_api/ untuk setup otomatis.");
}

try {
    $checkStmt = $db->prepare("SELECT id FROM users WHERE email = :email LIMIT 1");
    $checkStmt->execute([':email' => $email]);
    if ($checkStmt->fetch()) {
        sendJsonResponse(409, false, "Email sudah digunakan! Silakan gunakan email lain atau login.");
    }

    $hashedPassword = password_hash($password, PASSWORD_BCRYPT);
    $token = bin2hex(random_bytes(32));

    $insertStmt = $db->prepare("
        INSERT INTO users (name, email, password, phone, housing_address, role, api_token)
        VALUES (:name, :email, :password, :phone, :housing_address, 'user', :api_token)
    ");
    $insertStmt->execute([
        ':name' => $name,
        ':email' => $email,
        ':password' => $hashedPassword,
        ':phone' => $phone,
        ':housing_address' => $housingAddress,
        ':api_token' => $token
    ]);

    $newId = (int)$db->lastInsertId();

    $userData = [
        'id' => $newId,
        'name' => $name,
        'email' => $email,
        'phone' => $phone,
        'housing_address' => $housingAddress,
        'role' => 'user',
        'token' => $token
    ];

    sendJsonResponse(200, true, "Registrasi akun perumahan berhasil! Selamat datang.", $userData, [
        'token' => $token
    ]);
} catch (PDOException $e) {
    sendJsonResponse(500, false, "Gagal mendaftarkan akun: " . $e->getMessage());
}
