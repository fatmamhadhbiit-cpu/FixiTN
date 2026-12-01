<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "../config/connexion.php";

$data = json_decode(file_get_contents("php://input"), true);

if (!is_array($data)) {
    $data = $_POST;
}

if (empty($data["offer_id"]) || empty($data["scheduled_date"])) {
    http_response_code(400);
    echo json_encode([
        "message" => "Offre et date de réservation obligatoires."
    ]);
    exit;
}

$offer_id = (int) $data["offer_id"];
$scheduled_date = $data["scheduled_date"];

try {

    $pdo->beginTransaction();

    $sql = "SELECT o.id, o.request_id, o.status,
                   sr.status AS request_status
            FROM offers o
            INNER JOIN service_requests sr
            ON sr.id = o.request_id
            WHERE o.id = ?
            FOR UPDATE";

    $stmt = $pdo->prepare($sql);
    $stmt->execute([$offer_id]);

    $offer = $stmt->fetch();

    if (!$offer || $offer["status"] != "pending"
        || $offer["request_status"] != "open") {

        $pdo->rollBack();

        http_response_code(400);
        echo json_encode([
            "message" => "Offre non disponible."
        ]);
        exit;
    }

    $checkBooking = $pdo->prepare(
        "SELECT id FROM bookings WHERE request_id = ?"
    );
    $checkBooking->execute([$offer["request_id"]]);

    if ($checkBooking->fetch()) {
        $pdo->rollBack();

        http_response_code(409);
        echo json_encode([
            "message" => "Cette demande possède déjà une réservation."
        ]);
        exit;
    }

    $updateOffer = $pdo->prepare(
        "UPDATE offers SET status = 'accepted' WHERE id = ?"
    );
    $updateOffer->execute([$offer_id]);

    $rejectOthers = $pdo->prepare(
        "UPDATE offers
         SET status = 'rejected'
         WHERE request_id = ? AND id != ?"
    );
    $rejectOthers->execute([
        $offer["request_id"],
        $offer_id
    ]);

    $updateRequestProviders = $pdo->prepare(
        "UPDATE request_providers
         SET status = 'rejected'
         WHERE request_id = ? AND provider_id != (
             SELECT provider_id FROM offers WHERE id = ?
         )"
    );
    $updateRequestProviders->execute([
        $offer["request_id"],
        $offer_id
    ]);

    $updateRequestProvider = $pdo->prepare(
        "UPDATE request_providers
         SET status = 'offered'
         WHERE request_id = ?
         AND provider_id = (
             SELECT provider_id FROM offers WHERE id = ?
         )"
    );
    $updateRequestProvider->execute([
        $offer["request_id"],
        $offer_id
    ]);

    $insertBooking = $pdo->prepare(
        "INSERT INTO bookings (request_id, offer_id, scheduled_date)
         VALUES (?, ?, ?)"
    );

    $insertBooking->execute([
        $offer["request_id"],
        $offer_id,
        $scheduled_date
    ]);
    $booking_id = $pdo->lastInsertId();

    $updateRequest = $pdo->prepare(
        "UPDATE service_requests SET status = 'booked' WHERE id = ?"
    );
    $updateRequest->execute([$offer["request_id"]]);


    $pdo->commit();

    http_response_code(201);

    echo json_encode([
        "message" => "Offre acceptée et réservation créée avec succès.",
        "booking_id" => $booking_id,
        "offer_id" => $offer_id,
        "status" => "confirmed"
    ]);

} catch (PDOException $e) {

    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }

    http_response_code(500);
    echo json_encode([
        "message" => "Erreur lors de la création de la réservation."
    ]);
}

?>
