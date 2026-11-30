<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "../config/connexion.php";

$data = json_decode(file_get_contents("php://input"), true);

if (empty($data["email"]) || empty($data["password"])) {
    http_response_code(400);
    echo json_encode([
        "message" => "Email et mot de passe obligatoires."
    ]);
    exit;
}

$email = trim($data["email"]);
$password = $data["password"];

try {

    $sql = "SELECT id, full_name, email, password, role
            FROM users
            WHERE email = ?";

    $stmt = $pdo->prepare($sql);
    $stmt->execute([$email]);

    $user = $stmt->fetch();

    if (!$user || !password_verify($password, $user["password"])) {
        http_response_code(401);
        echo json_encode([
            "message" => "Email ou mot de passe incorrect."
        ]);
        exit;
    }

    http_response_code(200);

    echo json_encode([
        "message" => "Connexion réussie.",
        "user" => [
            "id" => $user["id"],
            "full_name" => $user["full_name"],
            "email" => $user["email"],
            "role" => $user["role"]
        ]
    ]);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "message" => "Erreur lors de la connexion."
    ]);
}

?>
