<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "../config/connexion.php";

$data = json_decode(file_get_contents("php://input"), true);

if (!is_array($data)) {
    $data = $_POST;
}

if (
    empty($data["request_id"]) ||
    empty($data["provider_id"]) ||
    !isset($data["price"]) ||
    !is_numeric($data["price"]) ||
    $data["price"] <= 0
) {
    http_response_code(400);
    echo json_encode([
        "message" => "Demande, prestataire et prix obligatoires."
    ]);
    exit;
}

$request_id = (int) $data["request_id"];
$provider_id = (int) $data["provider_id"];
$price = (float) $data["price"];
$message = trim($data["message"] ?? "");

try {

    $check = $pdo->prepare(
        "SELECT rp.id
         FROM request_providers rp
         INNER JOIN service_requests sr
         ON sr.id = rp.request_id
         WHERE rp.request_id = ?
         AND rp.provider_id = ?
         AND rp.status = 'pending'
         AND sr.status = 'open'"
    );

    $check->execute([$request_id, $provider_id]);

    if (!$check->fetch()) {
        http_response_code(404);
        echo json_encode([
            "message" => "Demande non disponible pour ce prestataire."
        ]);
        exit;
    }

    $pdo->beginTransaction();

    $sql = "INSERT INTO offers
            (request_id, provider_id, price, message)
            VALUES (?, ?, ?, ?)";

    $stmt = $pdo->prepare($sql);
    $stmt->execute([
        $request_id,
        $provider_id,
        $price,
        $message
    ]);

    $update = $pdo->prepare(
        "UPDATE request_providers
         SET status = 'offered'
         WHERE request_id = ? AND provider_id = ?"
    );

    $update->execute([$request_id, $provider_id]);

    $pdo->commit();

    http_response_code(201);

    echo json_encode([
        "message" => "Offre envoyée avec succès.",
        "offer_id" => $pdo->lastInsertId(),
        "price" => $price,
        "status" => "pending"
    ]);

} catch (PDOException $e) {

    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }

    if ($e->getCode() == "23000") {
        http_response_code(409);
        echo json_encode([
            "message" => "Une offre existe déjà pour cette demande."
        ]);
    } else {
        http_response_code(500);
        echo json_encode([
            "message" => "Erreur lors de l'envoi de l'offre."
        ]);
    }
}

?>
