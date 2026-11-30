<?php

require_once __DIR__ . "/../config/connexion.php";

header("Content-Type: application/json");

$data = json_decode(file_get_contents("php://input"), true);

$request_id = $data["request_id"] ?? null;
$provider_id = $data["provider_id"] ?? null;

if (!$request_id || !$provider_id) {
    http_response_code(400);
    echo json_encode(["message" => "Champs obligatoires manquants."]);
    exit;
}

$stmt = $pdo->prepare("
    SELECT status
    FROM request_providers
    WHERE request_id = ? AND provider_id = ?
");

$stmt->execute([$request_id, $provider_id]);
$request = $stmt->fetch();

if (!$request) {
    http_response_code(404);
    echo json_encode(["message" => "Demande introuvable pour ce prestataire."]);
    exit;
}

if ($request["status"] != "pending") {
    http_response_code(400);
    echo json_encode(["message" => "Cette demande ne peut pas être refusée."]);
    exit;
}

$stmt = $pdo->prepare("
    UPDATE request_providers
    SET status = 'rejected'
    WHERE request_id = ? AND provider_id = ?
");

$stmt->execute([$request_id, $provider_id]);

echo json_encode([
    "message" => "Demande refusée avec succès."
]);
