<?php

require_once __DIR__ . "/../config/connexion.php";

header("Content-Type: application/json");

$data = json_decode(file_get_contents("php://input"), true);

$booking_id = $data["booking_id"] ?? null;
$status = $data["status"] ?? null;

$allowed_statuses = [
    "in_progress",
    "completed",
    "cancelled"
];

if (!$booking_id || !$status) {
    http_response_code(400);
    echo json_encode([
        "message" => "Champs obligatoires manquants."
    ]);
    exit;
}

if (!in_array($status, $allowed_statuses)) {
    http_response_code(400);
    echo json_encode([
        "message" => "Statut invalide."
    ]);
    exit;
}

$stmt = $pdo->prepare("
    SELECT status
    FROM bookings
    WHERE id = ?
");

$stmt->execute([$booking_id]);
$booking = $stmt->fetch();

if (!$booking) {
    http_response_code(404);
    echo json_encode([
        "message" => "Réservation introuvable."
    ]);
    exit;
}

if ($booking["status"] == "completed" || $booking["status"] == "cancelled") {
    http_response_code(400);
    echo json_encode([
        "message" => "Cette réservation est déjà terminée."
    ]);
    exit;
}

$stmt = $pdo->prepare("
    UPDATE bookings
    SET status = ?
    WHERE id = ?
");

$stmt->execute([$status, $booking_id]);

echo json_encode([
    "message" => "Statut de réservation mis à jour avec succès.",
    "booking_id" => $booking_id,
    "status" => $status
]);
