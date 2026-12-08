<?php

require_once __DIR__ . "/../config/connexion.php";

header("Content-Type: application/json; charset=UTF-8");

$provider_id = filter_input(INPUT_GET, "provider_id", FILTER_VALIDATE_INT);

if (!$provider_id || $provider_id <= 0) {
    http_response_code(400);
    echo json_encode([
        "message" => "Identifiant du prestataire invalide."
    ]);
    exit;
}

try {
    // Vérifier que le prestataire existe
    $check = $pdo->prepare("
        SELECT id
        FROM users
        WHERE id = ? AND role = 'provider'
    ");
    $check->execute([$provider_id]);

    if (!$check->fetch()) {
        http_response_code(404);
        echo json_encode([
            "message" => "Prestataire introuvable."
        ]);
        exit;
    }

    // Récupérer les réservations du prestataire
    $stmt = $pdo->prepare("
        SELECT
            b.id AS booking_id,
            sr.title AS request_title,
            sr.description,
            sr.address,
            c.full_name AS client_name,
            c.phone AS client_phone,
            o.price,
            b.scheduled_date,
            b.status,
            b.created_at

        FROM bookings b

        INNER JOIN offers o
            ON b.offer_id = o.id
            AND b.request_id = o.request_id

        INNER JOIN service_requests sr
            ON b.request_id = sr.id

        INNER JOIN users c
            ON sr.client_id = c.id

        WHERE o.provider_id = ?

        ORDER BY b.created_at DESC
    ");

    $stmt->execute([$provider_id]);

    echo json_encode([
        "message" => "Réservations récupérées avec succès.",
        "bookings" => $stmt->fetchAll()
    ], JSON_UNESCAPED_UNICODE);

} catch (PDOException $e) {
    http_response_code(500);

    echo json_encode([
        "message" => "Erreur lors de la récupération des réservations."
    ]);
}
