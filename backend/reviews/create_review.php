<?php

require_once __DIR__ . "/../config/connexion.php";

header("Content-Type: application/json");

$data = json_decode(file_get_contents("php://input"), true);

$booking_id = $data["booking_id"] ?? null;
$client_id = $data["client_id"] ?? null;
$rating = $data["rating"] ?? null;
$comment = $data["comment"] ?? null;

if (!$booking_id || !$client_id || !$rating) {
    http_response_code(400);
    echo json_encode(["message" => "Champs obligatoires manquants."]);
    exit;
}

if (!is_numeric($rating) || $rating < 1 || $rating > 5) {
    http_response_code(400);
    echo json_encode(["message" => "La note doit être entre 1 et 5."]);
    exit;
}


$stmt = $pdo->prepare("
    SELECT
        service_requests.client_id,
        offers.provider_id,
        bookings.status
    FROM bookings
    JOIN service_requests ON bookings.request_id = service_requests.id
    JOIN offers ON bookings.offer_id = offers.id
    WHERE bookings.id = ?
");


$stmt->execute([$booking_id]);
$booking = $stmt->fetch();

if (!$booking) {
    http_response_code(404);
    echo json_encode(["message" => "Réservation introuvable."]);
    exit;
}

if ($booking["client_id"] != $client_id) {
    http_response_code(403);
    echo json_encode(["message" => "Vous n'êtes pas autorisé à noter cette réservation."]);
    exit;
}

if ($booking["status"] != "completed") {
    http_response_code(400);
    echo json_encode(["message" => "Vous pouvez noter uniquement une réservation terminée."]);
    exit;
}

$stmt = $pdo->prepare("
    INSERT INTO reviews (booking_id, client_id, provider_id, rating, comment)
    VALUES (?, ?, ?, ?, ?)
");

try {
    $stmt->execute([
        $booking_id,
        $client_id,
        $booking["provider_id"],
        $rating,
        $comment
    ]);

    echo json_encode([
        "message" => "Avis ajouté avec succès."
    ]);

} catch (PDOException $e) {
    if ($e->getCode() == "23000") {
        http_response_code(409);
        echo json_encode(["message" => "Cette réservation a déjà été évaluée."]);
    } else {
        http_response_code(500);
        echo json_encode(["message" => "Erreur lors de l'ajout de l'avis."]);
    }
}
