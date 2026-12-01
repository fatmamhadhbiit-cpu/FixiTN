<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "../config/connexion.php";

$data = json_decode(file_get_contents("php://input"), true);

if (!is_array($data)) {
    $data = $_POST;
}

if (
    empty($data["client_id"]) ||
    empty($data["category_id"]) ||
    empty($data["title"])
) {
    http_response_code(400);
    echo json_encode([
        "message" => "Client, catégorie et titre obligatoires."
    ]);
    exit;
}

$client_id = (int) $data["client_id"];
$category_id = (int) $data["category_id"];
$title = trim($data["title"]);
$description = trim($data["description"] ?? "");
$address = trim($data["address"] ?? "");

try {

    $checkClient = $pdo->prepare(
        "SELECT id FROM users WHERE id = ? AND role = 'client'"
    );
    $checkClient->execute([$client_id]);

    if (!$checkClient->fetch()) {
        http_response_code(404);
        echo json_encode([
            "message" => "Client introuvable."
        ]);
        exit;
    }

    $checkCategory = $pdo->prepare(
        "SELECT id FROM categories WHERE id = ?"
    );
    $checkCategory->execute([$category_id]);

    if (!$checkCategory->fetch()) {
        http_response_code(404);
        echo json_encode([
            "message" => "Catégorie introuvable."
        ]);
        exit;
    }

    $sql = "INSERT INTO service_requests
            (client_id, category_id, title, description, address)
            VALUES (?, ?, ?, ?, ?)";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        $client_id,
        $category_id,
        $title,
        $description,
        $address
    ]);

    http_response_code(201);

    echo json_encode([
        "message" => "Demande créée avec succès.",
        "request_id" => $pdo->lastInsertId(),
        "status" => "open"
    ]);

} catch (PDOException $e) {

    http_response_code(500);
    echo json_encode([
        "message" => "Erreur lors de la création de la demande."
    ]);
}

?>
