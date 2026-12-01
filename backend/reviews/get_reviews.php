<?php

require_once __DIR__ . "/../config/connexion.php";

header("Content-Type: application/json");

$provider_id = $_GET["provider_id"] ?? null;

if (!$provider_id) {
    http_response_code(400);
    echo json_encode([
        "message" => "provider_id est obligatoire."
    ]);
    exit;
}

$stmt = $pdo->prepare("
    SELECT
        reviews.id AS review_id,
        users.full_name AS client_name,
        reviews.rating,
        reviews.comment,
        reviews.created_at
    FROM reviews
    JOIN users
        ON reviews.client_id = users.id
    WHERE reviews.provider_id = ?
    ORDER BY reviews.created_at DESC
");

$stmt->execute([$provider_id]);

$reviews = $stmt->fetchAll();

echo json_encode([
    "reviews" => $reviews
]);
