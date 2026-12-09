<?php
// backend/index.php
declare(strict_types=1);

session_start();
require_once __DIR__ . '/config/database.php';

if (empty($_SESSION['csrf_token'])) {
    $_SESSION['csrf_token'] = bin2hex(random_bytes(24));
}

$dbHelper = new Database();
$db = $dbHelper->getConnection();
$dbConnected = ($db !== null);

$flashSuccess = '';
$flashError = '';

if (isset($_GET['setup']) && $_GET['setup'] === 'success') {
    $flashSuccess = "Database <b>furniture_db</b> dan seluruh tabel v2.0 berhasil diinisialisasi!";
}

$isAdminLoggedIn = !empty($_SESSION['admin_user']) && (($_SESSION['admin_user']['role'] ?? '') === 'admin');
$activeTab = $_GET['tab'] ?? ($_POST['active_tab'] ?? 'overview');

function esc(string $val): string {
    return htmlspecialchars($val, ENT_QUOTES, 'UTF-8');
}

function getWebBaseUrl(): string {
    $scheme = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off') ? 'https' : 'http';
    $host = $_SERVER['HTTP_HOST'] ?? 'localhost';
    $dir = rtrim(str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'] ?? '')), '/');
    return "{$scheme}://{$host}{$dir}";
}

if ($_SERVER['REQUEST_METHOD'] === 'POST' && $dbConnected) {
    $postedCsrf = $_POST['csrf_token'] ?? '';
    if (!hash_equals($_SESSION['csrf_token'], $postedCsrf)) {
        $flashError = "Token keamanan tidak valid. Muat ulang halaman.";
    } else {
        $action = $_POST['action'] ?? '';

        if ($action === 'admin_login') {
            $email = trim($_POST['email'] ?? '');
            $password = trim($_POST['password'] ?? '');
            $stmt = $db->prepare("SELECT id, name, email, password, role FROM users WHERE email = :email LIMIT 1");
            $stmt->execute([':email' => $email]);
            $user = $stmt->fetch();
            $validPwd = $user && (password_verify($password, $user['password']) || $password === $user['password']);
            if ($validPwd && ($user['role'] ?? '') === 'admin') {
                $_SESSION['admin_user'] = [
                    'id' => (int)$user['id'],
                    'name' => $user['name'],
                    'email' => $user['email'],
                    'role' => $user['role']
                ];
                $isAdminLoggedIn = true;
                $activeTab = 'orders';
                $flashSuccess = "Selamat datang Admin <b>" . esc($user['name']) . "</b>!";
            } else {
                $flashError = "Email/kata sandi salah atau akun bukan Admin.";
            }
        } elseif ($action === 'admin_logout') {
            unset($_SESSION['admin_user']);
            $isAdminLoggedIn = false;
            $activeTab = 'overview';
            $flashSuccess = "Berhasil keluar dari sesi Admin.";
        } elseif ($isAdminLoggedIn) {
            try {
                if ($action === 'save_furniture') {
                    $activeTab = 'catalog';
                    $fid = (int)($_POST['furniture_id'] ?? 0);
                    $name = trim($_POST['name'] ?? '');
                    $category = trim($_POST['category'] ?? 'Sofa');
                    $price = (int)($_POST['price'] ?? 0);
                    $dimensions = trim($_POST['dimensions'] ?? '');
                    $material = trim($_POST['material'] ?? '');
                    $stock = max(0, (int)($_POST['stock'] ?? 0));
                    $description = trim($_POST['description'] ?? '');
                    $imageUrl = trim($_POST['image_url'] ?? '');
                    $houseType = trim($_POST['house_type'] ?? 'Semua Tipe');
                    $isBundle = isset($_POST['is_bundle']) ? 1 : 0;

                    $variantsRaw = trim($_POST['variants'] ?? '');
                    $variantsArr = array_values(array_filter(array_map('trim', explode(',', $variantsRaw))));
                    $variantsJson = json_encode($variantsArr, JSON_UNESCAPED_UNICODE);

                    // Upload gambar lokal jika ada file dipilih
                    if (isset($_FILES['image_file']) && $_FILES['image_file']['error'] === UPLOAD_ERR_OK) {
                        $ext = strtolower(pathinfo($_FILES['image_file']['name'], PATHINFO_EXTENSION));
                        if (in_array($ext, ['jpg', 'jpeg', 'png', 'webp'], true)) {
                            $dir = __DIR__ . '/uploads/furniture';
                            if (!is_dir($dir)) {
                                mkdir($dir, 0775, true);
                            }
                            $fname = 'furn_' . time() . '_' . bin2hex(random_bytes(3)) . '.' . $ext;
                            if (move_uploaded_file($_FILES['image_file']['tmp_name'], $dir . '/' . $fname)) {
                                $imageUrl = getWebBaseUrl() . '/uploads/furniture/' . $fname;
                            }
                        }
                    }

                    if ($imageUrl === '') {
                        $imageUrl = 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80';
                    }

                    $galleryRaw = trim($_POST['gallery_urls'] ?? '');
                    $galleryArr = array_values(array_filter(array_map('trim', preg_split('/[\r\n,]+/', $galleryRaw))));
                    if (!in_array($imageUrl, $galleryArr, true)) {
                        array_unshift($galleryArr, $imageUrl);
                    }
                    $galleryJson = json_encode($galleryArr, JSON_UNESCAPED_UNICODE);

                    if ($name === '' || $price <= 0) {
                        $flashError = "Nama produk dan harga harus diisi dengan benar.";
                    } elseif ($fid > 0) {
                        $stmt = $db->prepare("
                            UPDATE furnitures
                            SET name = :name, category = :category, price = :price, dimensions = :dimensions,
                                material = :material, stock = :stock, description = :description,
                                image_url = :image_url, gallery_urls = :gallery_urls, variants = :variants,
                                is_bundle = :is_bundle, house_type = :house_type
                            WHERE id = :id
                        ");
                        $stmt->execute([
                            ':name' => $name, ':category' => $category, ':price' => $price,
                            ':dimensions' => $dimensions, ':material' => $material, ':stock' => $stock,
                            ':description' => $description, ':image_url' => $imageUrl,
                            ':gallery_urls' => $galleryJson, ':variants' => $variantsJson,
                            ':is_bundle' => $isBundle, ':house_type' => $houseType, ':id' => $fid
                        ]);
                        $flashSuccess = "Produk <b>" . esc($name) . "</b> berhasil diperbarui.";
                    } else {
                        $stmt = $db->prepare("
                            INSERT INTO furnitures (name, category, price, dimensions, material, stock, description, image_url, gallery_urls, variants, is_bundle, house_type)
                            VALUES (:name, :category, :price, :dimensions, :material, :stock, :description, :image_url, :gallery_urls, :variants, :is_bundle, :house_type)
                        ");
                        $stmt->execute([
                            ':name' => $name, ':category' => $category, ':price' => $price,
                            ':dimensions' => $dimensions, ':material' => $material, ':stock' => $stock,
                            ':description' => $description, ':image_url' => $imageUrl,
                            ':gallery_urls' => $galleryJson, ':variants' => $variantsJson,
                            ':is_bundle' => $isBundle, ':house_type' => $houseType
                        ]);
                        $flashSuccess = "Produk baru <b>" . esc($name) . "</b> berhasil ditambahkan ke katalog.";
                    }
                } elseif ($action === 'delete_furniture') {
                    $activeTab = 'catalog';
                    $fid = (int)($_POST['furniture_id'] ?? 0);
                    $stmt = $db->prepare("DELETE FROM furnitures WHERE id = :id");
                    $stmt->execute([':id' => $fid]);
                    $flashSuccess = "Produk #{$fid} berhasil dihapus.";
                } elseif ($action === 'update_order_status') {
                    $activeTab = 'orders';
                    $oid = trim($_POST['order_id'] ?? '');
                    $newStatus = trim($_POST['status'] ?? '');
                    $allowed = ['Pending', 'Diproses', 'Dikirim', 'Selesai', 'Dibatalkan'];
                    if (in_array($newStatus, $allowed, true) && $oid !== '') {
                        $db->beginTransaction();
                        $cur = $db->prepare("SELECT status FROM orders WHERE id = :id FOR UPDATE");
                        $cur->execute([':id' => $oid]);
                        $row = $cur->fetch();
                        if ($row) {
                            $oldStatus = $row['status'];
                            $upd = $db->prepare("UPDATE orders SET status = :status WHERE id = :id");
                            $upd->execute([':status' => $newStatus, ':id' => $oid]);
                            if ($newStatus === 'Dibatalkan' && $oldStatus !== 'Dibatalkan') {
                                $itemsStmt = $db->prepare("SELECT furniture_id, quantity FROM order_items WHERE order_id = :oid");
                                $itemsStmt->execute([':oid' => $oid]);
                                $rest = $db->prepare("UPDATE furnitures SET stock = stock + :qty WHERE id = :fid");
                                foreach ($itemsStmt->fetchAll() as $oi) {
                                    $rest->execute([':qty' => (int)$oi['quantity'], ':fid' => (int)$oi['furniture_id']]);
                                }
                            }
                            $db->commit();
                            $flashSuccess = "Status pesanan <b>" . esc($oid) . "</b> diubah menjadi <b>" . esc($newStatus) . "</b>.";
                        } else {
                            $db->rollBack();
                            $flashError = "Pesanan tidak ditemukan.";
                        }
                    }
                } elseif ($action === 'save_promo') {
                    $activeTab = 'promos';
                    $code = strtoupper(trim($_POST['code'] ?? ''));
                    $title = trim($_POST['title'] ?? '');
                    $type = ($_POST['discount_type'] ?? 'percent') === 'fixed' ? 'fixed' : 'percent';
                    $value = max(1, (int)($_POST['discount_value'] ?? 0));
                    $maxDisc = max(0, (int)($_POST['max_discount'] ?? 0));
                    $minPurch = max(0, (int)($_POST['min_purchase'] ?? 0));
                    if ($code !== '' && $title !== '') {
                        $stmt = $db->prepare("
                            INSERT INTO promos (code, title, discount_type, discount_value, max_discount, min_purchase, is_active)
                            VALUES (:code, :title, :type, :val, :maxd, :minp, 1)
                            ON DUPLICATE KEY UPDATE title = VALUES(title), discount_type = VALUES(discount_type),
                                discount_value = VALUES(discount_value), max_discount = VALUES(max_discount),
                                min_purchase = VALUES(min_purchase), is_active = 1
                        ");
                        $stmt->execute([
                            ':code' => $code, ':title' => $title, ':type' => $type,
                            ':val' => $value, ':maxd' => $maxDisc, ':minp' => $minPurch
                        ]);
                        $flashSuccess = "Kode promo <b>" . esc($code) . "</b> berhasil disimpan.";
                    }
                } elseif ($action === 'toggle_promo') {
                    $activeTab = 'promos';
                    $pid = (int)($_POST['promo_id'] ?? 0);
                    $db->prepare("UPDATE promos SET is_active = 1 - is_active WHERE id = :id")->execute([':id' => $pid]);
                    $flashSuccess = "Status promo berhasil diperbarui.";
                }
            } catch (Exception $e) {
                if ($db->inTransaction()) {
                    $db->rollBack();
                }
                $flashError = "Terjadi kesalahan: " . esc($e->getMessage());
            }
        }
    }
}

$userCount = 0;
$furnitureCount = 0;
$orderCount = 0;
$pendingOrderCount = 0;
$furnitures = [];
$orders = [];
$promos = [];
$editingFurniture = null;

if ($dbConnected) {
    try {
        $userCount = (int)$db->query("SELECT COUNT(*) FROM users")->fetchColumn();
        $furnitureCount = (int)$db->query("SELECT COUNT(*) FROM furnitures")->fetchColumn();
        $orderCount = (int)$db->query("SELECT COUNT(*) FROM orders")->fetchColumn();
        $pendingOrderCount = (int)$db->query("SELECT COUNT(*) FROM orders WHERE status = 'Pending'")->fetchColumn();
        $furnitures = $db->query("SELECT * FROM furnitures ORDER BY id DESC")->fetchAll();
        $orders = $db->query("SELECT * FROM orders ORDER BY created_at DESC")->fetchAll();
        $promos = $db->query("SELECT * FROM promos ORDER BY id DESC")->fetchAll();

        if (isset($_GET['edit_id']) && $isAdminLoggedIn) {
            $editStmt = $db->prepare("SELECT * FROM furnitures WHERE id = :id LIMIT 1");
            $editStmt->execute([':id' => (int)$_GET['edit_id']]);
            $editingFurniture = $editStmt->fetch() ?: null;
            if ($editingFurniture) {
                $activeTab = 'catalog';
            }
        }
    } catch (Exception $e) {
        $dbConnected = false;
    }
}

$localIp = gethostbyname(gethostname());
$editVariantsStr = '';
$editGalleryStr = '';
if ($editingFurniture) {
    $vArr = json_decode((string)($editingFurniture['variants'] ?? '[]'), true);
    if (is_array($vArr)) $editVariantsStr = implode(', ', $vArr);
    $gArr = json_decode((string)($editingFurniture['gallery_urls'] ?? '[]'), true);
    if (is_array($gArr)) $editGalleryStr = implode("\n", $gArr);
}
?>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>FurniHome v2.0 - Admin Console &amp; REST API</title>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <style>
        :root {
            --primary: #795548;
            --primary-dark: #4B2C20;
            --primary-light: #F4ECE9;
            --accent: #C77800;
            --success: #2E7D32;
            --warning: #ED6C02;
            --danger: #D32F2F;
            --bg: #F5EFE8;
            --surface: #FFFFFF;
            --text-main: #2A2421;
            --text-muted: #6D645E;
            --border: #E3DBD2;
            --radius: 14px;
        }
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: 'Plus Jakarta Sans', system-ui, sans-serif; }
        body { background: var(--bg); color: var(--text-main); padding: 24px; line-height: 1.5; }
        .container { max-width: 1180px; margin: 0 auto; }
        .header {
            background: linear-gradient(135deg, var(--primary-dark) 0%, var(--primary) 100%);
            color: white; padding: 28px 32px; border-radius: var(--radius); margin-bottom: 20px;
            display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px;
            box-shadow: 0 10px 25px -5px rgba(75, 44, 32, 0.25);
        }
        .header h1 { font-size: 24px; font-weight: 700; margin-bottom: 4px; }
        .header p { color: #EFEBE9; font-size: 13px; }
        .alert { padding: 14px 18px; border-radius: 10px; margin-bottom: 18px; font-size: 14px; font-weight: 500; }
        .alert-success { background: #E8F5E9; color: var(--success); border-left: 4px solid var(--success); }
        .alert-error { background: #FFEBEE; color: var(--danger); border-left: 4px solid var(--danger); }
        .tabs { display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 20px; }
        .tab-btn {
            text-decoration: none; padding: 10px 18px; border-radius: 99px; font-size: 13px; font-weight: 600;
            background: var(--surface); color: var(--text-muted); border: 1px solid var(--border);
        }
        .tab-btn.active { background: var(--primary); color: white; border-color: var(--primary); }
        .grid-stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); gap: 14px; margin-bottom: 20px; }
        .card-stat { background: var(--surface); padding: 18px; border-radius: var(--radius); border: 1px solid var(--border); }
        .card-stat .title { font-size: 12px; color: var(--text-muted); text-transform: uppercase; font-weight: 600; }
        .card-stat .value { font-size: 22px; font-weight: 700; margin-top: 6px; color: var(--primary-dark); }
        .card-main { background: var(--surface); padding: 22px; border-radius: var(--radius); border: 1px solid var(--border); margin-bottom: 20px; }
        .card-main h2 { font-size: 18px; margin-bottom: 14px; color: var(--primary-dark); }
        .btn {
            display: inline-block; padding: 9px 16px; border-radius: 8px; border: none; cursor: pointer;
            font-size: 13px; font-weight: 600; text-decoration: none;
        }
        .btn-primary { background: var(--primary); color: white; }
        .btn-danger { background: var(--danger); color: white; }
        .btn-outline { background: transparent; border: 1px solid var(--border); color: var(--text-main); }
        .btn-sm { padding: 6px 10px; font-size: 12px; }
        .badge { display: inline-block; padding: 3px 9px; border-radius: 99px; font-size: 11px; font-weight: 700; }
        .badge-online { background: #E8F5E9; color: var(--success); }
        .badge-offline { background: #FFEBEE; color: var(--danger); }
        .badge-Pending { background: #FFF3E0; color: #E65100; }
        .badge-Diproses { background: #E1F5FE; color: #0277BD; }
        .badge-Dikirim { background: #EDE7F6; color: #512DA8; }
        .badge-Selesai { background: #E8F5E9; color: #2E7D32; }
        .badge-Dibatalkan { background: #FFEBEE; color: #B71C1C; }
        .form-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(230px, 1fr)); gap: 12px; }
        label { display: block; font-size: 12px; font-weight: 600; color: var(--text-muted); margin-bottom: 4px; }
        input[type=text], input[type=number], input[type=email], input[type=password], select, textarea {
            width: 100%; padding: 9px 12px; border: 1px solid var(--border); border-radius: 8px; font-size: 13px; background: #FFFDFB;
        }
        table { width: 100%; border-collapse: collapse; font-size: 13px; }
        th, td { padding: 10px 12px; border-bottom: 1px solid var(--border); text-align: left; vertical-align: middle; }
        th { background: #FAF7F4; color: var(--text-muted); font-size: 12px; font-weight: 700; }
        .table-responsive { overflow-x: auto; }
        .thumb { width: 52px; height: 52px; object-fit: cover; border-radius: 8px; border: 1px solid var(--border); }
        code { background: #F1F5F9; padding: 2px 6px; border-radius: 4px; font-size: 12px; color: #B45309; }
        .endpoint-row { display: flex; justify-content: space-between; align-items: center; padding: 10px 0; border-bottom: 1px solid var(--border); flex-wrap: wrap; gap: 8px; }
        .method { display: inline-block; padding: 2px 8px; border-radius: 6px; font-size: 11px; font-weight: 700; margin-right: 8px; }
        .method-get { background: #E0F2FE; color: #0369A1; }
        .method-post { background: #FEF3C7; color: #B45309; }
    </style>
</head>
<body>
<div class="container">
    <div class="header">
        <div>
            <h1>FurniHome v2.0 — Console Admin &amp; REST API</h1>
            <p>Manajemen Katalog Furnitur Perumahan, Pesanan Masuk, Promo, &amp; Backend Laragon</p>
        </div>
        <div>
            <?php if ($isAdminLoggedIn): ?>
                <form method="post" style="display:inline;">
                    <input type="hidden" name="csrf_token" value="<?= esc($_SESSION['csrf_token']) ?>">
                    <input type="hidden" name="action" value="admin_logout">
                    <span style="font-size:13px; margin-right:10px;">Admin: <b><?= esc($_SESSION['admin_user']['name']) ?></b></span>
                    <button type="submit" class="btn btn-outline" style="color:white; border-color:rgba(255,255,255,0.4);">Keluar Admin</button>
                </form>
            <?php else: ?>
                <a href="?tab=login" class="btn" style="background:rgba(255,255,255,0.2); color:white;">Login Admin Web</a>
            <?php endif; ?>
        </div>
    </div>

    <?php if ($flashSuccess !== ''): ?>
        <div class="alert alert-success"><?= $flashSuccess ?></div>
    <?php endif; ?>
    <?php if ($flashError !== ''): ?>
        <div class="alert alert-error"><?= $flashError ?></div>
    <?php endif; ?>

    <div class="grid-stats">
        <div class="card-stat">
            <div class="title">Database MySQL</div>
            <div class="value">
                <span class="badge <?= $dbConnected ? 'badge-online' : 'badge-offline' ?>">
                    <?= $dbConnected ? 'ONLINE (furniture_db)' : 'OFFLINE' ?>
                </span>
            </div>
        </div>
        <div class="card-stat">
            <div class="title">Total Produk &amp; Paket</div>
            <div class="value"><?= $furnitureCount ?> Item</div>
        </div>
        <div class="card-stat">
            <div class="title">Pesanan (Pending: <?= $pendingOrderCount ?>)</div>
            <div class="value"><?= $orderCount ?> Pesanan</div>
        </div>
        <div class="card-stat">
            <div class="title">Akun Terdaftar</div>
            <div class="value"><?= $userCount ?> Akun</div>
        </div>
    </div>

    <div class="tabs">
        <a href="?tab=overview" class="tab-btn <?= $activeTab === 'overview' ? 'active' : '' ?>">Overview &amp; API</a>
        <a href="?tab=orders" class="tab-btn <?= $activeTab === 'orders' ? 'active' : '' ?>">Kelola Pesanan (<?= $orderCount ?>)</a>
        <a href="?tab=catalog" class="tab-btn <?= $activeTab === 'catalog' ? 'active' : '' ?>">Kelola Katalog (<?= $furnitureCount ?>)</a>
        <a href="?tab=promos" class="tab-btn <?= $activeTab === 'promos' ? 'active' : '' ?>">Kode Promo (<?= count($promos) ?>)</a>
    </div>

    <?php if (!$isAdminLoggedIn && in_array($activeTab, ['orders', 'catalog', 'promos', 'login'], true)): ?>
        <div class="card-main" style="max-width:460px;">
            <h2>Masuk Panel Admin FurniHome</h2>
            <p style="font-size:13px; color:var(--text-muted); margin-bottom:14px;">
                Login admin diperlukan untuk mengubah katalog produk, memproses pesanan, dan mengatur kode promo.<br>
                Demo Admin: <code>admin@furnihome.id</code> / <code>admin123</code>
            </p>
            <form method="post">
                <input type="hidden" name="csrf_token" value="<?= esc($_SESSION['csrf_token']) ?>">
                <input type="hidden" name="action" value="admin_login">
                <div style="margin-bottom:12px;">
                    <label>Email Admin</label>
                    <input type="email" name="email" value="admin@furnihome.id" required>
                </div>
                <div style="margin-bottom:16px;">
                    <label>Kata Sandi</label>
                    <input type="password" name="password" value="admin123" required>
                </div>
                <button type="submit" class="btn btn-primary">Masuk Dashboard Admin</button>
            </form>
        </div>

    <?php elseif ($activeTab === 'orders' && $isAdminLoggedIn): ?>
        <div class="card-main">
            <h2>Daftar Pesanan Penghuni Perumahan</h2>
            <div class="table-responsive">
                <table>
                    <thead>
                        <tr>
                            <th>Order ID &amp; Tanggal</th>
                            <th>Penghuni &amp; Alamat</th>
                            <th>Jadwal Kirim &amp; Rakit</th>
                            <th>Pembayaran &amp; Bukti</th>
                            <th>Total</th>
                            <th>Status &amp; Aksi</th>
                        </tr>
                    </thead>
                    <tbody>
                    <?php foreach ($orders as $o): ?>
                        <tr>
                            <td>
                                <b><?= esc($o['id']) ?></b><br>
                                <span style="font-size:11px; color:var(--text-muted);"><?= esc($o['date']) ?></span>
                            </td>
                            <td>
                                <b><?= esc($o['customer_name']) ?></b> (<?= esc($o['phone']) ?>)<br>
                                <span style="font-size:12px; color:var(--text-muted);"><?= esc($o['shipping_address']) ?></span>
                                <?php if (!empty($o['delivery_notes'])): ?>
                                    <br><span style="font-size:11px; color:#92400E;">Catatan: <?= esc($o['delivery_notes']) ?></span>
                                <?php endif; ?>
                            </td>
                            <td>
                                <?= !empty($o['delivery_date']) ? esc($o['delivery_date']) : '-' ?><br>
                                <span style="font-size:11px; color:var(--text-muted);"><?= esc((string)($o['delivery_slot'] ?? '-')) ?></span>
                            </td>
                            <td>
                                <?= esc($o['payment_method']) ?>
                                <?php if (!empty($o['promo_code'])): ?>
                                    <br><span style="font-size:11px; color:var(--success);">Promo: <?= esc($o['promo_code']) ?> (-Rp <?= number_format((float)$o['discount_amount'], 0, ',', '.') ?>)</span>
                                <?php endif; ?>
                                <?php if (!empty($o['payment_proof_url'])): ?>
                                    <br><a href="<?= esc($o['payment_proof_url']) ?>" target="_blank" style="font-size:11px; color:var(--primary); font-weight:700;">Lihat Bukti Transfer</a>
                                <?php endif; ?>
                            </td>
                            <td style="font-weight:700; color:var(--accent);">Rp <?= number_format((float)$o['total_amount'], 0, ',', '.') ?></td>
                            <td>
                                <span class="badge badge-<?= esc($o['status']) ?>"><?= esc($o['status']) ?></span>
                                <form method="post" style="margin-top:6px; display:flex; gap:4px;">
                                    <input type="hidden" name="csrf_token" value="<?= esc($_SESSION['csrf_token']) ?>">
                                    <input type="hidden" name="action" value="update_order_status">
                                    <input type="hidden" name="order_id" value="<?= esc($o['id']) ?>">
                                    <select name="status" style="padding:4px 6px; font-size:12px; width:auto;">
                                        <?php foreach (['Pending', 'Diproses', 'Dikirim', 'Selesai', 'Dibatalkan'] as $st): ?>
                                            <option value="<?= $st ?>" <?= $o['status'] === $st ? 'selected' : '' ?>><?= $st ?></option>
                                        <?php endforeach; ?>
                                    </select>
                                    <button type="submit" class="btn btn-primary btn-sm">Simpan</button>
                                </form>
                            </td>
                        </tr>
                    <?php endforeach; ?>
                    </tbody>
                </table>
            </div>
        </div>

    <?php elseif ($activeTab === 'catalog' && $isAdminLoggedIn): ?>
        <div class="card-main">
            <h2><?= $editingFurniture ? 'Edit Produk #' . (int)$editingFurniture['id'] : 'Tambah Produk / Paket Furnitur Baru' ?></h2>
            <form method="post" enctype="multipart/form-data">
                <input type="hidden" name="csrf_token" value="<?= esc($_SESSION['csrf_token']) ?>">
                <input type="hidden" name="action" value="save_furniture">
                <input type="hidden" name="furniture_id" value="<?= $editingFurniture ? (int)$editingFurniture['id'] : 0 ?>">
                <div class="form-grid">
                    <div>
                        <label>Nama Produk / Paket</label>
                        <input type="text" name="name" value="<?= esc((string)($editingFurniture['name'] ?? '')) ?>" required>
                    </div>
                    <div>
                        <label>Kategori</label>
                        <select name="category">
                            <?php foreach (['Sofa', 'Meja', 'Lemari', 'Kasur', 'Paket Rumah'] as $cat): ?>
                                <option value="<?= $cat ?>" <?= ($editingFurniture['category'] ?? '') === $cat ? 'selected' : '' ?>><?= $cat ?></option>
                            <?php endforeach; ?>
                        </select>
                    </div>
                    <div>
                        <label>Tipe Rumah Cocok</label>
                        <select name="house_type">
                            <?php foreach (['Semua Tipe', 'Tipe 36', 'Tipe 45', 'Tipe 60'] as $ht): ?>
                                <option value="<?= $ht ?>" <?= ($editingFurniture['house_type'] ?? '') === $ht ? 'selected' : '' ?>><?= $ht ?></option>
                            <?php endforeach; ?>
                        </select>
                    </div>
                    <div>
                        <label>Harga (Rp)</label>
                        <input type="number" name="price" value="<?= (int)($editingFurniture['price'] ?? 0) ?>" required>
                    </div>
                    <div>
                        <label>Stok (Unit)</label>
                        <input type="number" name="stock" value="<?= (int)($editingFurniture['stock'] ?? 5) ?>" required>
                    </div>
                    <div>
                        <label>Dimensi (contoh: 210 x 85 x 85 cm)</label>
                        <input type="text" name="dimensions" value="<?= esc((string)($editingFurniture['dimensions'] ?? '180 x 80 x 85 cm')) ?>" required>
                    </div>
                    <div>
                        <label>Material</label>
                        <input type="text" name="material" value="<?= esc((string)($editingFurniture['material'] ?? '')) ?>" required>
                    </div>
                    <div>
                        <label>Varian Warna/Bahan (pisahkan koma)</label>
                        <input type="text" name="variants" placeholder="Warm Taupe, Charcoal Grey" value="<?= esc($editVariantsStr) ?>">
                    </div>
                    <div>
                        <label>URL Gambar Utama</label>
                        <input type="text" name="image_url" value="<?= esc((string)($editingFurniture['image_url'] ?? '')) ?>">
                    </div>
                    <div>
                        <label>Atau Upload Gambar Lokal</label>
                        <input type="file" name="image_file" accept=".jpg,.jpeg,.png,.webp">
                    </div>
                </div>
                <div style="margin-top:12px;">
                    <label>Deskripsi Produk</label>
                    <textarea name="description" rows="2" required><?= esc((string)($editingFurniture['description'] ?? '')) ?></textarea>
                </div>
                <div style="margin-top:12px;">
                    <label>URL Galeri Tambahan (1 URL per baris, opsional)</label>
                    <textarea name="gallery_urls" rows="2"><?= esc($editGalleryStr) ?></textarea>
                </div>
                <div style="margin-top:12px; display:flex; align-items:center; gap:14px;">
                    <label style="display:flex; align-items:center; gap:6px; margin:0;">
                        <input type="checkbox" name="is_bundle" <?= !empty($editingFurniture['is_bundle']) ? 'checked' : '' ?>> Tandai sebagai Paket Bundling Perumahan
                    </label>
                    <button type="submit" class="btn btn-primary"><?= $editingFurniture ? 'Simpan Perubahan' : 'Tambah Produk' ?></button>
                    <?php if ($editingFurniture): ?>
                        <a href="?tab=catalog" class="btn btn-outline">Batal Edit</a>
                    <?php endif; ?>
                </div>
            </form>
        </div>

        <div class="card-main">
            <h2>Daftar Katalog Furnitur</h2>
            <div class="table-responsive">
                <table>
                    <thead>
                        <tr>
                            <th>Foto</th>
                            <th>Produk</th>
                            <th>Kategori &amp; Tipe</th>
                            <th>Harga</th>
                            <th>Stok</th>
                            <th>Aksi</th>
                        </tr>
                    </thead>
                    <tbody>
                    <?php foreach ($furnitures as $f): ?>
                        <tr>
                            <td><img src="<?= esc($f['image_url']) ?>" class="thumb" alt=""></td>
                            <td>
                                <b><?= esc($f['name']) ?></b><br>
                                <span style="font-size:11px; color:var(--text-muted);"><?= esc($f['dimensions']) ?> | <?= esc($f['material']) ?></span>
                            </td>
                            <td>
                                <?= esc($f['category']) ?><br>
                                <span style="font-size:11px; color:var(--primary);"><?= esc((string)($f['house_type'] ?? 'Semua Tipe')) ?></span>
                            </td>
                            <td style="font-weight:700;">Rp <?= number_format((float)$f['price'], 0, ',', '.') ?></td>
                            <td><?= (int)$f['stock'] ?> unit</td>
                            <td style="white-space:nowrap;">
                                <a href="?tab=catalog&edit_id=<?= (int)$f['id'] ?>" class="btn btn-outline btn-sm">Edit</a>
                                <form method="post" style="display:inline;" onsubmit="return confirm('Hapus produk ini?')">
                                    <input type="hidden" name="csrf_token" value="<?= esc($_SESSION['csrf_token']) ?>">
                                    <input type="hidden" name="action" value="delete_furniture">
                                    <input type="hidden" name="furniture_id" value="<?= (int)$f['id'] ?>">
                                    <button type="submit" class="btn btn-danger btn-sm">Hapus</button>
                                </form>
                            </td>
                        </tr>
                    <?php endforeach; ?>
                    </tbody>
                </table>
            </div>
        </div>

    <?php elseif ($activeTab === 'promos' && $isAdminLoggedIn): ?>
        <div class="card-main">
            <h2>Tambah / Perbarui Kode Promo Penghuni</h2>
            <form method="post">
                <input type="hidden" name="csrf_token" value="<?= esc($_SESSION['csrf_token']) ?>">
                <input type="hidden" name="action" value="save_promo">
                <div class="form-grid">
                    <div>
                        <label>Kode Promo</label>
                        <input type="text" name="code" placeholder="CONTOH: HEMAT10" required>
                    </div>
                    <div>
                        <label>Judul Promo</label>
                        <input type="text" name="title" placeholder="Diskon 10% Penghuni Cluster" required>
                    </div>
                    <div>
                        <label>Tipe Potongan</label>
                        <select name="discount_type">
                            <option value="percent">Persentase (%)</option>
                            <option value="fixed">Nominal Tetap (Rp)</option>
                        </select>
                    </div>
                    <div>
                        <label>Nilai Diskon (% atau Rp)</label>
                        <input type="number" name="discount_value" value="10" required>
                    </div>
                    <div>
                        <label>Maksimal Diskon (Rp)</label>
                        <input type="number" name="max_discount" value="500000">
                    </div>
                    <div>
                        <label>Minimal Belanja (Rp)</label>
                        <input type="number" name="min_purchase" value="1500000">
                    </div>
                </div>
                <button type="submit" class="btn btn-primary" style="margin-top:14px;">Simpan Kode Promo</button>
            </form>
        </div>
        <div class="card-main">
            <h2>Daftar Promo Perumahan</h2>
            <div class="table-responsive">
                <table>
                    <thead>
                        <tr><th>Kode</th><th>Judul</th><th>Potongan</th><th>Min Belanja</th><th>Status</th><th>Aksi</th></tr>
                    </thead>
                    <tbody>
                    <?php foreach ($promos as $p): ?>
                        <tr>
                            <td><code><?= esc($p['code']) ?></code></td>
                            <td><?= esc($p['title']) ?></td>
                            <td>
                                <?= $p['discount_type'] === 'percent'
                                    ? (int)$p['discount_value'] . '% (maks Rp ' . number_format((float)$p['max_discount'], 0, ',', '.') . ')'
                                    : 'Rp ' . number_format((float)$p['discount_value'], 0, ',', '.') ?>
                            </td>
                            <td>Rp <?= number_format((float)$p['min_purchase'], 0, ',', '.') ?></td>
                            <td><span class="badge <?= $p['is_active'] ? 'badge-online' : 'badge-offline' ?>"><?= $p['is_active'] ? 'Aktif' : 'Nonaktif' ?></span></td>
                            <td>
                                <form method="post">
                                    <input type="hidden" name="csrf_token" value="<?= esc($_SESSION['csrf_token']) ?>">
                                    <input type="hidden" name="action" value="toggle_promo">
                                    <input type="hidden" name="promo_id" value="<?= (int)$p['id'] ?>">
                                    <button type="submit" class="btn btn-outline btn-sm"><?= $p['is_active'] ? 'Nonaktifkan' : 'Aktifkan' ?></button>
                                </form>
                            </td>
                        </tr>
                    <?php endforeach; ?>
                    </tbody>
                </table>
            </div>
        </div>

    <?php else: ?>
        <div class="card-main">
            <h2>Inisialisasi &amp; Migrasi Database</h2>
            <p style="font-size:13px; color:var(--text-muted); margin-bottom:14px;">
                Jalankan setup/migrasi aman untuk memperbarui schema <code>furniture_db</code> v2.0 (tabel <code>wishlists</code>, <code>reviews</code>, <code>promos</code>, serta kolom jadwal rakit &amp; bukti transfer).
            </p>
            <a href="setup_db.php?redirect=1" class="btn btn-primary">Update / Setup Database Aman</a>
            <a href="setup_db.php?reset=1&redirect=1" class="btn btn-outline" style="margin-left:8px;" onclick="return confirm('Reset total akan menghapus data pesanan yang ada. Lanjutkan?')">Reset Data Awal</a>
        </div>

        <div class="card-main">
            <h2>Konfigurasi Koneksi Android (Laragon)</h2>
            <ul style="font-size:13px; margin-left:18px; line-height:1.9;">
                <li><b>Android Emulator:</b> <code>http://10.0.2.2/furniture_api/</code></li>
                <li><b>HP Fisik (1 Wi-Fi):</b> <code>http://<?= esc($localIp) ?>/furniture_api/</code> (bisa langsung diatur dari menu <b>Pengaturan</b> di aplikasi Android!)</li>
                <li><b>Akun Demo User:</b> <code>budi@example.com</code> / <code>password123</code></li>
                <li><b>Akun Demo Admin Web:</b> <code>admin@furnihome.id</code> / <code>admin123</code></li>
            </ul>
        </div>

        <div class="card-main">
            <h2>Daftar REST API Endpoints v2.0</h2>
            <?php
            $endpoints = [
                ['GET', '/get_furniture.php', 'Katalog furnitur & paket rumah (?category, ?search, ?house_type, ?sort, ?min_price, ?max_price)', 'get_furniture.php'],
                ['POST', '/login.php', 'Login user & menghasilkan API token', null],
                ['POST', '/register.php', 'Registrasi penghuni baru & menghasilkan API token', null],
                ['POST', '/update_profile.php', 'Update profil & alamat perumahan (Bearer token)', null],
                ['POST', '/create_order.php', 'Buat pesanan baru dengan validasi stok/harga/promo server-side (Bearer token)', null],
                ['GET', '/get_orders.php', 'Riwayat pesanan pengguna beserta jadwal & bukti bayar (Bearer token)', null],
                ['POST', '/update_order_status.php', 'Ubah status & otomatis kembalikan stok jika Dibatalkan (Bearer token)', null],
                ['POST', '/upload_payment_proof.php', 'Upload foto bukti transfer bank (multipart/base64, Bearer token)', null],
                ['GET/POST', '/wishlist.php', 'Ambil atau toggle produk favorit pengguna (Bearer token)', null],
                ['GET/POST', '/reviews.php', 'Ambil ulasan produk atau kirim ulasan penghuni (POST butuh Bearer token)', 'reviews.php?furniture_id=1'],
                ['GET/POST', '/check_promo.php', 'Lihat daftar promo aktif atau validasi kode promo', 'check_promo.php'],
            ];
            foreach ($endpoints as [$method, $path, $desc, $link]): ?>
                <div class="endpoint-row">
                    <div>
                        <span class="method <?= $method === 'GET' ? 'method-get' : 'method-post' ?>"><?= $method ?></span>
                        <code><?= $path ?></code>
                        <span style="font-size:12px; color:var(--text-muted); margin-left:8px;"><?= $desc ?></span>
                    </div>
                    <?php if ($link): ?>
                        <a href="<?= $link ?>" target="_blank" class="btn btn-outline btn-sm">Tes JSON</a>
                    <?php endif; ?>
                </div>
            <?php endforeach; ?>
        </div>
    <?php endif; ?>
</div>
</body>
</html>
