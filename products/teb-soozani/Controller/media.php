<?php

class MediaController
{
    public function serve($params)
    {
        global $config;
        $id = isset($params[0]) ? $params[0] : '';
        if (!preg_match('/^[a-f0-9]{32}$/D', $id)) {
            http_response_code(404);
            exit();
        }

        $isAdmin = !empty($_SESSION['isLoggedIn']);
        $phone = $isAdmin ? null : authRequestPhone();
        $connection = authDatabase();
        $hasActivePlan = false;
        if ($isAdmin) {
            $stmt = $connection->prepare('SELECT fileName, mimeType FROM MediaAssets WHERE id = ? LIMIT 1');
            $stmt->bind_param('s', $id);
        } else {
            $stmt = $connection->prepare(
                'SELECT m.fileName, m.mimeType,
                        CASE WHEN e.phone IS NULL THEN 0 ELSE 1 END AS hasActivePlan
                 FROM MediaAssets m
                 LEFT JOIN AppEntitlements e
                   ON e.phone = ? AND e.startsAt <= UTC_TIMESTAMP() AND e.expiresAt > UTC_TIMESTAMP()
                 WHERE m.id = ? LIMIT 1'
            );
            $stmt->bind_param('ss', $phone, $id);
        }
        $stmt->execute();
        $asset = $stmt->get_result()->fetch_assoc();
        $stmt->close();
        if (!$isAdmin && $asset) $hasActivePlan = (int) $asset['hasActivePlan'] === 1;

        if (!$isAdmin && !$hasActivePlan) {
            $iconReference = '%/media/serve/' . $id;
            $stmt = $connection->prepare(
                'SELECT 1 FROM Method WHERE isPublish = 1 AND icon LIKE ? LIMIT 1'
            );
            $stmt->bind_param('s', $iconReference);
            $stmt->execute();
            $isPublishedMethodIcon = $stmt->get_result()->fetch_row() !== null;
            $stmt->close();
            if (!$isPublishedMethodIcon) {
                $connection->close();
                http_response_code(403);
                exit();
            }
        }
        $connection->close();
        if (!$asset || !preg_match('/^[a-f0-9]{32}\.(jpg|png)$/D', $asset['fileName'])) {
            http_response_code(404);
            exit();
        }

        $root = realpath($config['media']['private_dir']);
        $path = $root ? realpath($root . DIRECTORY_SEPARATOR . $asset['fileName']) : false;
        if (!$root || !$path || strpos($path, $root . DIRECTORY_SEPARATOR) !== 0 || !is_file($path)) {
            http_response_code(404);
            exit();
        }

        header('Content-Type: ' . $asset['mimeType']);
        header('Content-Length: ' . filesize($path));
        header('Cache-Control: private, no-store');
        header('X-Content-Type-Options: nosniff');
        readfile($path);
    }
}
