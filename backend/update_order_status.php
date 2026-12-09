<?php
// backend/update_order_status.php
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

$input = getJsonInput();
$orderId = trim($input['order_id'] ?? '');
$newStatus = trim($input['status'] ?? '');

$validStatuses = ['Pending', 'Diproses', 'Dikirim', 'Selesai', 'Dibatalkan'];

if (empty($orderId) || empty($newStatus)) {
    sendJsonResponse(400, false, "Parameter order_id dan status wajib disertakan.");
}

if (!in_array($newStatus, $validStatuses, true)) {
    sendJsonResponse(400, false, "Status tidak valid. Status yang diizinkan: " . implode(', ', $validStatuses));
}

try {
    $db->beginTransaction();

    $check = $db->prepare("SELECT id, user_id, status FROM orders WHERE id = :id FOR UPDATE");
    $check->execute([':id' => $orderId]);
    $order = $check->fetch();

    if (!$order) {
        $db->rollBack();
        sendJsonResponse(404, false, "Pesanan {$orderId} tidak ditemukan!");
    }

    $isAdmin = (($authUser['role'] ?? 'user') === 'admin');
    $isOwner = ((int)$order['user_id'] === (int)$authUser['id']);

    if (!$isAdmin && !$isOwner) {
        $db->rollBack();
        sendJsonResponse(403, false, "Anda tidak memiliki izin mengubah pesanan ini.");
    }

    $currentStatus = (string)$order['status'];

    // User biasa hanya boleh membatalkan saat Pending, atau menyelesaikan saat Dikirim
    if (!$isAdmin) {
        $allowedUserAction =
            ($currentStatus === 'Pending' && $newStatus === 'Dibatalkan') ||
            ($currentStatus === 'Dikirim' && $newStatus === 'Selesai');

        if (!$allowedUserAction) {
            $db->rollBack();
            sendJsonResponse(403, false, "Perubahan status dari '{$currentStatus}' ke '{$newStatus}' hanya dapat dilakukan oleh admin.");
        }
    }

    if ($currentStatus === $newStatus) {
        $db->commit();
        sendJsonResponse(200, true, "Status pesanan sudah {$newStatus}.", [
            'order_id' => $orderId,
            'status' => $newStatus
        ]);
    }

    $stmt = $db->prepare("UPDATE orders SET status = :status WHERE id = :id");
    $stmt->execute([
        ':status' => $newStatus,
        ':id' => $orderId
    ]);

    // Kembalikan stok jika pesanan dibatalkan dari status aktif
    if ($newStatus === 'Dibatalkan' && $currentStatus !== 'Dibatalkan') {
        $itemsStmt = $db->prepare("SELECT furniture_id, quantity FROM order_items WHERE order_id = :order_id");
        $itemsStmt->execute([':order_id' => $orderId]);
        $orderItems = $itemsStmt->fetchAll();

        $restoreStmt = $db->prepare("UPDATE furnitures SET stock = stock + :qty WHERE id = :fid");
        foreach ($orderItems as $oi) {
            if ((int)$oi['furniture_id'] > 0) {
                $restoreStmt->execute([
                    ':qty' => (int)$oi['quantity'],
                    ':fid' => (int)$oi['furniture_id']
                ]);
            }
        }
    }

    $db->commit();

    sendJsonResponse(200, true, "Status pesanan {$orderId} berhasil diubah menjadi {$newStatus}!", [
        'order_id' => $orderId,
        'status' => $newStatus
    ]);
} catch (PDOException $e) {
    if ($db->inTransaction()) {
        $db->rollBack();
    }
    sendJsonResponse(500, false, "Gagal mengubah status: " . $e->getMessage());
}
