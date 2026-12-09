<?php
// backend/create_order.php
declare(strict_types=1);

require_once __DIR__ . '/config/database.php';
require_once __DIR__ . '/helpers/response.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendJsonResponse(405, false, 'Method tidak diizinkan. Gunakan POST.', null, ['order_id' => null]);
}

$database = new Database();
$db = $database->getConnection();

if ($db === null) {
    sendJsonResponse(500, false, 'Koneksi database belum siap. Buka http://localhost/furniture_api/ untuk setup otomatis.', null, ['order_id' => null]);
}

$authUser = getAuthenticatedUser($db);
if ($authUser === null) {
    sendJsonResponse(401, false, 'Sesi berakhir atau tidak terautentikasi. Silakan login kembali.', null, ['order_id' => null]);
}

$input = getJsonInput();

$userId = (int)$authUser['id'];
$customerName = trim($input['customer_name'] ?? $authUser['name']);
$phone = trim($input['phone'] ?? $authUser['phone']);
$shippingAddress = trim($input['shipping_address'] ?? '');
$paymentMethod = trim($input['payment_method'] ?? 'Transfer Bank (BCA / Mandiri / BRI)');
$deliveryDate = trim($input['delivery_date'] ?? '');
$deliverySlot = trim($input['delivery_slot'] ?? '');
$deliveryNotes = trim($input['delivery_notes'] ?? '');
$promoCode = strtoupper(trim($input['promo_code'] ?? ''));
$items = $input['items'] ?? [];

if (empty($customerName) || empty($shippingAddress) || empty($items) || !is_array($items)) {
    sendJsonResponse(400, false, 'Data pesanan tidak lengkap (nama, alamat pengiriman, dan item pesanan wajib ada).', null, ['order_id' => null]);
}

try {
    $db->beginTransaction();

    // Kunci & validasi stok serta harga resmi dari tabel furnitures
    $selectFurnStmt = $db->prepare("SELECT id, name, price, stock FROM furnitures WHERE id = :id FOR UPDATE");
    $validatedItems = [];
    $subtotal = 0;

    foreach ($items as $item) {
        $furnitureId = (int)($item['furniture_id'] ?? 0);
        $quantity = (int)($item['quantity'] ?? 1);
        $variant = trim((string)($item['variant'] ?? ''));

        if ($furnitureId <= 0 || $quantity <= 0) {
            throw new RuntimeException("Item pesanan tidak valid.");
        }

        $selectFurnStmt->execute([':id' => $furnitureId]);
        $furn = $selectFurnStmt->fetch();

        if (!$furn) {
            throw new RuntimeException("Produk furnitur (ID #{$furnitureId}) tidak ditemukan di katalog.");
        }

        $availableStock = (int)$furn['stock'];
        if ($availableStock < $quantity) {
            throw new RuntimeException("Stok '{$furn['name']}' tersisa {$availableStock} unit (permintaan {$quantity} unit).");
        }

        $officialPrice = (int)$furn['price'];
        $subtotal += $officialPrice * $quantity;

        $validatedItems[] = [
            'furniture_id' => $furnitureId,
            'name' => (string)$furn['name'],
            'variant' => $variant !== '' ? $variant : null,
            'quantity' => $quantity,
            'price' => $officialPrice
        ];
    }

    // Validasi promo di server jika ada
    $discountAmount = 0;
    $appliedPromoCode = null;
    if ($promoCode !== '') {
        $promoStmt = $db->prepare("SELECT * FROM promos WHERE UPPER(code) = :code AND is_active = 1 LIMIT 1");
        $promoStmt->execute([':code' => $promoCode]);
        $promo = $promoStmt->fetch();
        if (!$promo) {
            throw new RuntimeException("Kode promo '{$promoCode}' tidak valid atau sudah nonaktif.");
        }
        if ($subtotal < (int)$promo['min_purchase']) {
            throw new RuntimeException("Belanja belum memenuhi minimal pembelian untuk promo {$promoCode}.");
        }
        if ($promo['discount_type'] === 'percent') {
            $discountAmount = (int)floor($subtotal * ((int)$promo['discount_value']) / 100);
            $maxDisc = (int)$promo['max_discount'];
            if ($maxDisc > 0 && $discountAmount > $maxDisc) {
                $discountAmount = $maxDisc;
            }
        } else {
            $discountAmount = min($subtotal, (int)$promo['discount_value']);
        }
        $appliedPromoCode = (string)$promo['code'];
    }

    $finalTotal = max(0, $subtotal - $discountAmount);

    // Format tanggal Indonesia
    $bulanIndo = [
        1 => 'Jan', 2 => 'Feb', 3 => 'Mar', 4 => 'Apr', 5 => 'Mei', 6 => 'Jun',
        7 => 'Jul', 8 => 'Agu', 9 => 'Sep', 10 => 'Okt', 11 => 'Nov', 12 => 'Des'
    ];
    $monthNum = (int)date('n');
    $dateString = date('d ') . ($bulanIndo[$monthNum] ?? date('M')) . date(' Y, H:i');

    $randomPart = strtoupper(substr(bin2hex(random_bytes(3)), 0, 5));
    $orderId = "ORD-" . date('Ymd') . "-" . $randomPart;

    $orderStmt = $db->prepare("
        INSERT INTO orders (
            id, user_id, customer_name, phone, shipping_address, payment_method,
            delivery_date, delivery_slot, delivery_notes, promo_code, discount_amount,
            total_amount, status, date
        ) VALUES (
            :id, :user_id, :customer_name, :phone, :shipping_address, :payment_method,
            :delivery_date, :delivery_slot, :delivery_notes, :promo_code, :discount_amount,
            :total_amount, 'Pending', :date
        )
    ");
    $orderStmt->execute([
        ':id' => $orderId,
        ':user_id' => $userId,
        ':customer_name' => $customerName,
        ':phone' => $phone,
        ':shipping_address' => $shippingAddress,
        ':payment_method' => $paymentMethod,
        ':delivery_date' => $deliveryDate !== '' ? $deliveryDate : null,
        ':delivery_slot' => $deliverySlot !== '' ? $deliverySlot : null,
        ':delivery_notes' => $deliveryNotes !== '' ? $deliveryNotes : null,
        ':promo_code' => $appliedPromoCode,
        ':discount_amount' => $discountAmount,
        ':total_amount' => $finalTotal,
        ':date' => $dateString
    ]);

    $itemStmt = $db->prepare("
        INSERT INTO order_items (order_id, furniture_id, name, variant, quantity, price)
        VALUES (:order_id, :furniture_id, :name, :variant, :quantity, :price)
    ");

    $stockStmt = $db->prepare("
        UPDATE furnitures SET stock = stock - :quantity WHERE id = :furniture_id
    ");

    foreach ($validatedItems as $vItem) {
        $itemStmt->execute([
            ':order_id' => $orderId,
            ':furniture_id' => $vItem['furniture_id'],
            ':name' => $vItem['name'],
            ':variant' => $vItem['variant'],
            ':quantity' => $vItem['quantity'],
            ':price' => $vItem['price']
        ]);

        $stockStmt->execute([
            ':quantity' => $vItem['quantity'],
            ':furniture_id' => $vItem['furniture_id']
        ]);
    }

    $db->commit();

    sendJsonResponse(200, true, 'Pesanan furnitur berhasil dibuat! Tim kami akan segera memproses pengiriman ke rumah Anda.', null, [
        'order_id' => $orderId,
        'total_amount' => $finalTotal,
        'discount_amount' => $discountAmount
    ]);
} catch (RuntimeException $e) {
    if ($db->inTransaction()) {
        $db->rollBack();
    }
    sendJsonResponse(400, false, $e->getMessage(), null, ['order_id' => null]);
} catch (Exception $e) {
    if ($db->inTransaction()) {
        $db->rollBack();
    }
    sendJsonResponse(500, false, 'Gagal membuat pesanan: ' . $e->getMessage(), null, ['order_id' => null]);
}
