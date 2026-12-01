<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "../config/connexion.php";

$data = json_decode(file_get_contents("php://input"), true);

if (!is_array($data)) {
    $data = $_POST;
}

if (
    empty($data["user_id"]) ||
    empty($data["category_id"])
) {
    http_response_code(400);
    echo json_encode([
        "message" => "User ID et catégorie obligatoires."
    ]);
    exit;
}

$user_id = (int) $data["user_id"];
$category_id = (int) $data["category_id"];
$description = trim($data["description"] ?? "");
$experience = isset($data["experience"])
    ? (int) $data["experience"]
    : null;
$address = trim($data["address"] ?? "");
$city = trim($data["city"] ?? "");

try {

    $checkUser = $pdo->prepare(
        "SELECT id FROM users WHERE id = ? AND role = 'provider'"
    );
    $checkUser->execute([$user_id]);

    if (!$checkUser->fetch()) {
        http_response_code(404);
        echo json_encode([
            "message" => "Prestataire introuvable."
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

    $checkProfile = $pdo->prepare(
        "SELECT id FROM provider_profiles WHERE user_id = ?"
    );
    $checkProfile->execute([$user_id]);

    if ($checkProfile->fetch()) {
        http_response_code(409);
        echo json_encode([
            "message" => "Profil déjà créé."
        ]);
        exit;
    }

    $sql = "INSERT INTO provider_profiles
            (user_id, category_id, description, experience, address, city)
            VALUES (?, ?, ?, ?, ?, ?)";

    $stmt = $pdo->prepare($sql);
    $stmt->execute([
        $user_id,
        $category_id,
        $description,
        $experience,
        $address,
        $city
    ]);

    http_response_code(201);
    echo json_encode([
        "message" => "Profil prestataire créé avec succès."
    ]);

} catch (PDOException $e) {

    http_response_code(500);
    echo json_encode([
        "message" => "Erreur lors de la création du profil."
    ]);
}

?>
