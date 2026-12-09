<?php
// backend/login.php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/helpers/response.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendJsonResponse(405, false, "Method tidak diizinkan. Gunakan POST.");
}

$input = getJsonInput();
$email = trim($input['email'] ?? '');
$password = trim($input['password'] ?? '');

if (empty($email) || empty($password)) {
    sendJsonResponse(400, false, 'Email dan password wajib diisi!', null, ['user' => null]);
}

$database = new Database();
$db = $database->getConnection();

if ($db === null) {
    sendJsonResponse(500, false, 'Koneksi database belum siap. Buka http://localhost/furniture_api/ untuk setup otomatis.', null, ['user' => null]);
}

try {
    $stmt = $db->prepare("SELECT id, name, email, password, phone, housing_address, role FROM users WHERE email = :email LIMIT 1");
    $stmt->execute([':email' => $email]);
    $user = $stmt->fetch();

    if (!$user) {
        sendJsonResponse(401, false, 'Email tidak terdaftar!', null, ['user' => null]);
    }

    // Dukung password hash bcrypt dan plain text (untuk akun seed demo)
    $passwordValid = password_verify($password, $user['password']) || ($password === $user['password']);

    if (!$passwordValid) {
        sendJsonResponse(401, false, 'Password salah!', null, ['user' => null]);
    }

    // Buat & simpan API token baru
    $token = bin2hex(random_bytes(32));
    $tokenStmt = $db->prepare("UPDATE users SET api_token = :token WHERE id = :id");
    $tokenStmt->execute([
        ':token' => $token,
        ':id' => (int)$user['id']
    ]);

    sendJsonResponse(200, true, 'Login berhasil! Selamat datang ' . $user['name'], null, [
        'token' => $token,
        'user' => [
            'id' => (int)$user['id'],
            'name' => (string)$user['name'],
            'email' => (string)$user['email'],
            'phone' => (string)$user['phone'],
            'housing_address' => (string)$user['housing_address'],
            'role' => (string)($user['role'] ?? 'user'),
            'token' => $token
        ]
    ]);
} catch (PDOException $e) {
    sendJsonResponse(500, false, 'Terjadi kesalahan server: ' . $e->getMessage(), null, ['user' => null]);
}
