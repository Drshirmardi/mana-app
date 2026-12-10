<?php

class AuthController
{
    public function logout()
    {
        require_once __DIR__ . '/../system/auth.php';
        $token = authBearerToken();
        if ($token === null) {
            http_response_code(401);
            authJson('fail', 'unauthorized');
        }

        $tokenHash = hash('sha256', $token);
        $connection = authDatabase();
        $stmt = $connection->prepare(
            'UPDATE ApiTokens SET revokedAt = UTC_TIMESTAMP()
             WHERE tokenHash = ? AND revokedAt IS NULL'
        );
        $stmt->bind_param('s', $tokenHash);
        $stmt->execute();
        $stmt->close();
        $connection->close();
        authJson('success', 'logged out');
    }
}
