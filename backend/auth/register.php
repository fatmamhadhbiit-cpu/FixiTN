<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "../config/connexion.php";

$data = json_decode(file_get_contents("php://input"), true);

if (
    empty($data["full_name"]) ||
    empty($data["email"]) ||
    empty($data["password"]) ||
    empty($data["role"])
) {
    http_response_code(400);
    echo json_encode(["message" => "Tous les champs obligatoires doivent être remplis."]);
    exit;
}

$full_name = trim($data["full_name"]);
$email = trim($data["email"]);
$password = $data["password"];
$phone = $data["phone"] ?? null;
$role = $data["role"];

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    http_response_code(400);
    echo json_encode(["message" => "Adresse email invalide."]);
    exit;
}

if (!in_array($role, ["client", "provider"], true)) {
    http_response_code(400);
    echo json_encode(["message" => "Rôle invalide."]);
    exit;
}

if (strlen($password) < 8) {
    http_response_code(400);
    echo json_encode(["message" => "Le mot de passe doit contenir au moins 8 caractères."]);
    exit;
}

try {
    $check = $pdo->prepare("SELECT id FROM users WHERE email = ?");
    $check->execute([$email]);

    if ($check->fetch()) {
        http_response_code(409);
        echo json_encode(["message" => "Cette adresse email existe déjà."]);
        exit;
    }

    $hashed_password = password_hash($password, PASSWORD_DEFAULT);

    $sql = "INSERT INTO users (full_name, email, password, phone, role)
            VALUES (?, ?, ?, ?, ?)";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        $full_name,
        $email,
        $hashed_password,
        $phone,
        $role
    ]);

    http_response_code(201);

    echo json_encode([
        "message" => "Inscription réussie.",
        "user_id" => $pdo->lastInsertId(),
        "role" => $role
    ]);

} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode(["message" => "Une erreur est survenue lors de l'inscription."]);
}

?>
