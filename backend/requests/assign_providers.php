<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "../config/connexion.php";

$data = json_decode(file_get_contents("php://input"), true);

if (!is_array($data)) {
    $data = $_POST;
}

if (
    empty($data["request_id"]) ||
    empty($data["provider_ids"]) ||
    !is_array($data["provider_ids"])
) {
    http_response_code(400);
    echo json_encode([
        "message" => "Demande et prestataires obligatoires."
    ]);
    exit;
}

$request_id = (int) $data["request_id"];
$provider_ids = array_unique(array_map("intval", $data["provider_ids"]));

try {

    $checkRequest = $pdo->prepare(
        "SELECT id FROM service_requests WHERE id = ?"
    );
    $checkRequest->execute([$request_id]);

    if (!$checkRequest->fetch()) {
        http_response_code(404);
        echo json_encode([
            "message" => "Demande introuvable."
        ]);
        exit;
    }

    $checkProvider = $pdo->prepare(
        "SELECT id FROM users WHERE id = ? AND role = 'provider'"
    );

    $insert = $pdo->prepare(
        "INSERT INTO request_providers (request_id, provider_id)
         VALUES (?, ?)"
    );

    $pdo->beginTransaction();

    foreach ($provider_ids as $provider_id) {

        if ($provider_id <= 0) {
            throw new Exception("ID prestataire invalide.");
        }

        $checkProvider->execute([$provider_id]);

        if (!$checkProvider->fetch()) {
            throw new Exception("Prestataire introuvable : " . $provider_id);
        }

        $insert->execute([$request_id, $provider_id]);
    }

    $pdo->commit();

    http_response_code(201);

    echo json_encode([
        "message" => "Demande envoyée aux prestataires avec succès.",
        "request_id" => $request_id,
        "provider_ids" => array_values($provider_ids)
    ]);

} catch (Throwable $e) {

    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }

    if ($e instanceof PDOException && $e->getCode() == "23000") {
        http_response_code(409);
        echo json_encode([
            "message" => "Un prestataire est déjà associé à cette demande."
        ]);
    } else {
        http_response_code(400);
        echo json_encode([
            "message" => $e->getMessage()
        ]);
    }
}

?>
