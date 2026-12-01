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
        offers.id AS offer_id,
        offers.request_id,
        service_requests.title AS request_title,
        users.full_name AS provider_name,
        offers.price,
        offers.message,
        offers.status,
        offers.created_at
    FROM offers
    JOIN service_requests
        ON offers.request_id = service_requests.id
    JOIN users
        ON offers.provider_id = users.id
    WHERE service_requests.client_id = ?
    ORDER BY offers.created_at DESC
");

$stmt->execute([$client_id]);

$offers = $stmt->fetchAll();

echo json_encode([
    "offers" => $offers
]);
