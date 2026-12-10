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
        if (!$isAdmin) {
            $phone = authRequireApiToken();
            if (!authHasActivePlan($phone)) {
                $connection = authDatabase();
                $iconReference = '%/media/serve/' . $id;
                $stmt = $connection->prepare(
                    'SELECT 1 FROM Method WHERE isPublish = 1 AND icon LIKE ? LIMIT 1'
                );
                $stmt->bind_param('s', $iconReference);
                $stmt->execute();
                $isPublishedMethodIcon = $stmt->get_result()->fetch_row() !== null;
                $stmt->close();
                $connection->close();
                if (!$isPublishedMethodIcon) {
                    http_response_code(403);
                    exit();
                }
            }
        }

        $connection = authDatabase();
        $stmt = $connection->prepare('SELECT fileName, mimeType FROM MediaAssets WHERE id = ? LIMIT 1');
        $stmt->bind_param('s', $id);
        $stmt->execute();
        $asset = $stmt->get_result()->fetch_assoc();
        $stmt->close();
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
