<?php
// backend/setup_db.php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';

header("Access-Control-Allow-Origin: *");
$isCli = (php_sapi_name() === 'cli');

$dbHelper = new Database();
$rawConn = $dbHelper->getRawConnection();

if ($rawConn === null) {
    $msg = "Gagal terhubung ke MySQL server! Pastikan Laragon / MySQL Service sudah dijalankan (Start All di Laragon).";
    if ($isCli) {
        fwrite(STDERR, "ERROR: {$msg}\n");
        exit(1);
    } else {
        header('Content-Type: application/json; charset=UTF-8');
        http_response_code(500);
        echo json_encode(['success' => false, 'message' => $msg], JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);
        exit;
    }
}

function ensureColumn(PDO $conn, string $table, string $column, string $definition): void {
    $stmt = $conn->prepare("SHOW COLUMNS FROM `{$table}` LIKE :col");
    $stmt->execute([':col' => $column]);
    if (!$stmt->fetch()) {
        $conn->exec("ALTER TABLE `{$table}` ADD COLUMN `{$column}` {$definition}");
    }
}

try {
    $sqlFile = __DIR__ . '/database.sql';
    if (!file_exists($sqlFile)) {
        throw new RuntimeException("File database.sql tidak ditemukan di: " . $sqlFile);
    }

    if (isset($_GET['reset']) && $_GET['reset'] === '1') {
        $rawConn->exec("DROP DATABASE IF EXISTS `furniture_db`");
    }

    $sqlContent = file_get_contents($sqlFile);

    // Hilangkan komentar SQL
    $lines = explode("\n", $sqlContent);
    $cleanedSql = "";
    foreach ($lines as $line) {
        $trimmed = trim($line);
        if ($trimmed === '' || str_starts_with($trimmed, '--') || str_starts_with($trimmed, '/*')) {
            continue;
        }
        $cleanedSql .= $line . "\n";
    }

    // Pisahkan berdasarkan semicolon
    $statements = array_filter(array_map('trim', explode(';', $cleanedSql)));

    $executedCount = 0;
    foreach ($statements as $stmt) {
        if (!empty($stmt)) {
            $rawConn->exec($stmt);
            $executedCount++;
        }
    }

    // Migrasi kolom aman untuk database versi v1 yang sudah ada sebelumnya
    $conn = $dbHelper->getConnection();
    if ($conn !== null) {
        ensureColumn($conn, 'users', 'role', "ENUM('user', 'admin') NOT NULL DEFAULT 'user'");
        ensureColumn($conn, 'users', 'api_token', "VARCHAR(128) NULL");

        ensureColumn($conn, 'furnitures', 'gallery_urls', "TEXT NULL");
        ensureColumn($conn, 'furnitures', 'variants', "TEXT NULL");
        ensureColumn($conn, 'furnitures', 'is_bundle', "TINYINT(1) NOT NULL DEFAULT 0");
        ensureColumn($conn, 'furnitures', 'house_type', "VARCHAR(50) NULL DEFAULT 'Semua Tipe'");
        ensureColumn($conn, 'furnitures', 'rating_avg', "DECIMAL(2,1) NOT NULL DEFAULT 4.9");
        ensureColumn($conn, 'furnitures', 'review_count', "INT NOT NULL DEFAULT 0");

        ensureColumn($conn, 'orders', 'delivery_date', "VARCHAR(50) NULL");
        ensureColumn($conn, 'orders', 'delivery_slot', "VARCHAR(50) NULL");
        ensureColumn($conn, 'orders', 'delivery_notes', "TEXT NULL");
        ensureColumn($conn, 'orders', 'promo_code', "VARCHAR(50) NULL");
        ensureColumn($conn, 'orders', 'discount_amount', "BIGINT NOT NULL DEFAULT 0");
        ensureColumn($conn, 'orders', 'payment_proof_url', "TEXT NULL");

        ensureColumn($conn, 'order_items', 'variant', "VARCHAR(100) NULL");

        // Pastikan direktori upload siap
        $uploadDirs = [
            __DIR__ . '/uploads/proofs',
            __DIR__ . '/uploads/furniture'
        ];
        foreach ($uploadDirs as $dir) {
            if (!is_dir($dir)) {
                @mkdir($dir, 0775, true);
            }
        }
    }

    $successMsg = "Database 'furniture_db' v2.0 berhasil dibuat/diperbarui! ({$executedCount} query dieksekusi).";

    if ($isCli) {
        echo "SUKSES: {$successMsg}\n";
    } else {
        if (isset($_GET['redirect']) && $_GET['redirect'] === '1') {
            header("Location: index.php?setup=success");
            exit;
        }

        header('Content-Type: application/json; charset=UTF-8');
        echo json_encode([
            'success' => true,
            'message' => $successMsg,
            'database' => 'furniture_db',
            'queries_executed' => $executedCount,
            'timestamp' => date('Y-m-d H:i:s')
        ], JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);
    }

} catch (Exception $e) {
    $errorMsg = "Gagal inisialisasi database: " . $e->getMessage();
    if ($isCli) {
        fwrite(STDERR, "ERROR: {$errorMsg}\n");
        exit(1);
    } else {
        header('Content-Type: application/json; charset=UTF-8');
        http_response_code(500);
        echo json_encode(['success' => false, 'message' => $errorMsg], JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);
    }
}
