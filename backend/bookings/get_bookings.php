<?php

require_once __DIR__ . "/../config/connexion.php";

header("Content-Type: application/json");

$client_id = $_GET["client_id"] ?? null;

if (!$client_id) {
    http_response_code(400);
    echo json_encode([
        "message" => "client_id est obligatoire."
    ]);
    exit;
}

$stmt = $pdo->prepare("
    SELECT
        bookings.id AS booking_id,
        service_requests.title AS request_title,
        users.full_name AS provider_name,
        offers.price,
        bookings.scheduled_date,
        bookings.status,
        bookings.created_at
    FROM bookings
    JOIN service_requests
        ON bookings.request_id = service_requests.id
    JOIN offers
        ON bookings.offer_id = offers.id
    JOIN users
        ON offers.provider_id = users.id
    WHERE service_requests.client_id = ?
    ORDER BY bookings.created_at DESC
");

$stmt->execute([$client_id]);

$bookings = $stmt->fetchAll();

echo json_encode([
    "bookings" => $bookings
]);
