<?php

require_once __DIR__ . "/../config/connexion.php";

header("Content-Type: application/json; charset=UTF-8");

$provider_id = isset($_GET["provider_id"]) ? (int) $_GET["provider_id"] : 0;

if ($provider_id <= 0) {
    http_response_code(400);
    echo json_encode(["message" => "provider_id est obligatoire."]);
    exit;
}

$stmt = $pdo->prepare("
    SELECT
        b.id AS booking_id,
        sr.title AS request_title,
        sr.address,
        c.full_name AS client_name,
        o.price,
        b.scheduled_date,
        b.status,
        b.created_at
    FROM bookings b
    JOIN offers o ON b.offer_id = o.id
    JOIN service_requests sr ON b.request_id = sr.id
    JOIN users c ON sr.client_id = c.id
    WHERE o.provider_id = ?
    ORDER BY b.created_at DESC
");

$stmt->execute([$provider_id]);

echo json_encode([
    "bookings" => $stmt->fetchAll()
]);
