<?php

require_once __DIR__ . "/../config/connexion.php";

header("Content-Type: application/json");

$stmt = $pdo->query("
    SELECT id, name, description
    FROM categories
    ORDER BY name ASC
");

$categories = $stmt->fetchAll();

echo json_encode([
    "categories" => $categories
]);
