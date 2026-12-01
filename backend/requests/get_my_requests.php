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
        service_requests.id AS request_id,
        categories.name AS category,
        service_requests.title,
        service_requests.description,
        service_requests.address,
        service_requests.status,
        service_requests.created_at
    FROM service_requests
    JOIN categories
        ON service_requests.category_id = categories.id
    WHERE service_requests.client_id = ?
    ORDER BY service_requests.created_at DESC
");

$stmt->execute([$client_id]);

$requests = $stmt->fetchAll();

echo json_encode([
    "requests" => $requests
]);
