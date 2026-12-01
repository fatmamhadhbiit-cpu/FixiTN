<?php

require_once __DIR__ . "/../config/connexion.php";

header("Content-Type: application/json");

$provider_id = $_GET["provider_id"] ?? null;

if (!$provider_id) {
    http_response_code(400);
    echo json_encode(["message" => "provider_id est obligatoire."]);
    exit;
}

$stmt = $pdo->prepare("
    SELECT
        service_requests.id AS request_id,
        service_requests.title,
        service_requests.description,
        service_requests.address,
        service_requests.created_at,
        request_providers.status
    FROM request_providers
    JOIN service_requests
        ON request_providers.request_id = service_requests.id
    WHERE request_providers.provider_id = ?
    ORDER BY service_requests.created_at DESC
");

$stmt->execute([$provider_id]);

$requests = $stmt->fetchAll();

echo json_encode([
    "requests" => $requests
]);
