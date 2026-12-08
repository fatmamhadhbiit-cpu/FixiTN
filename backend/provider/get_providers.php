<?php

require_once __DIR__ . "/../config/connexion.php";

header("Content-Type: application/json; charset=UTF-8");

$category_id = isset($_GET["category_id"]) ? (int) $_GET["category_id"] : 0;

if ($category_id <= 0) {
    http_response_code(400);
    echo json_encode(["message" => "category_id est obligatoire."]);
    exit;
}

$stmt = $pdo->prepare("
    SELECT
        u.id,
        u.full_name,
        pp.description,
        pp.experience,
        pp.city,
        ROUND(AVG(r.rating), 1) AS avg_rating,
        COUNT(r.id) AS reviews_count
    FROM provider_profiles pp
    JOIN users u ON u.id = pp.user_id
    LEFT JOIN reviews r ON r.provider_id = u.id
    WHERE pp.category_id = ? AND u.role = 'provider'
    GROUP BY u.id, u.full_name, pp.description, pp.experience, pp.city
    ORDER BY avg_rating DESC, pp.experience DESC
");

$stmt->execute([$category_id]);

echo json_encode([
    "providers" => $stmt->fetchAll()
]);
