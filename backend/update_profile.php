<?php
// backend/update_profile.php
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
    sendJsonResponse(401, false, "Sesi tidak valid. Silakan login ulang.");
}

$input = getJsonInput();
$name = trim($input['name'] ?? '');
$phone = trim($input['phone'] ?? '');
$housingAddress = trim($input['housing_address'] ?? '');
$newPassword = trim($input['new_password'] ?? '');
$currentPassword = trim($input['current_password'] ?? '');

if (empty($name) || empty($phone) || empty($housingAddress)) {
    sendJsonResponse(400, false, "Nama, nomor telepon, dan alamat perumahan wajib diisi.");
}

try {
    if (!empty($newPassword)) {
        if (strlen($newPassword) < 6) {
            sendJsonResponse(400, false, "Kata sandi baru minimal 6 karakter.");
        }
        $pwdStmt = $db->prepare("SELECT password FROM users WHERE id = :id LIMIT 1");
        $pwdStmt->execute([':id' => (int)$authUser['id']]);
        $row = $pwdStmt->fetch();
        if (!$row || (!password_verify($currentPassword, $row['password']) && $currentPassword !== $row['password'])) {
            sendJsonResponse(400, false, "Kata sandi saat ini tidak cocok.");
        }

        $hashedNew = password_hash($newPassword, PASSWORD_BCRYPT);
        $stmt = $db->prepare("UPDATE users SET name = :name, phone = :phone, housing_address = :address, password = :password WHERE id = :id");
        $stmt->execute([
            ':name' => $name,
            ':phone' => $phone,
            ':address' => $housingAddress,
            ':password' => $hashedNew,
            ':id' => (int)$authUser['id']
        ]);
    } else {
        $stmt = $db->prepare("UPDATE users SET name = :name, phone = :phone, housing_address = :address WHERE id = :id");
        $stmt->execute([
            ':name' => $name,
            ':phone' => $phone,
            ':address' => $housingAddress,
            ':id' => (int)$authUser['id']
        ]);
    }

    $token = getBearerToken() ?? '';
    $updatedUser = [
        'id' => (int)$authUser['id'],
        'name' => $name,
        'email' => (string)$authUser['email'],
        'phone' => $phone,
        'housing_address' => $housingAddress,
        'role' => (string)$authUser['role'],
        'token' => $token
    ];

    sendJsonResponse(200, true, "Profil penghuni berhasil diperbarui!", $updatedUser);
} catch (PDOException $e) {
    sendJsonResponse(500, false, "Gagal memperbarui profil: " . $e->getMessage());
}
