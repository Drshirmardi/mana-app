<?php

function mediaStoreUpload($upload)
{
    global $config;
    $root = isset($config['media']['private_dir']) ? $config['media']['private_dir'] : '';
    $documentRoot = isset($config['media']['document_root'])
        ? realpath($config['media']['document_root'])
        : (isset($_SERVER['DOCUMENT_ROOT']) ? realpath($_SERVER['DOCUMENT_ROOT']) : false);
    if ($root === '' || !isset($upload['error'], $upload['tmp_name'])
        || $upload['error'] !== UPLOAD_ERR_OK || !is_uploaded_file($upload['tmp_name'])
        || (int) $upload['size'] > 15728640) {
        return false;
    }

    $mime = (new finfo(FILEINFO_MIME_TYPE))->file($upload['tmp_name']);
    $extensions = array('image/jpeg' => 'jpg', 'image/png' => 'png');
    if (!isset($extensions[$mime]) || @getimagesize($upload['tmp_name']) === false) {
        return false;
    }

    if (!is_dir($root) && !mkdir($root, 0700, true)) {
        return false;
    }
    $root = realpath($root);
    if ($root === false || !$documentRoot || $root === $documentRoot
        || strpos($root, $documentRoot . DIRECTORY_SEPARATOR) === 0) {
        return false;
    }

    $id = bin2hex(random_bytes(16));
    $fileName = $id . '.' . $extensions[$mime];
    $path = $root . DIRECTORY_SEPARATOR . $fileName;
    if (!move_uploaded_file($upload['tmp_name'], $path)) {
        return false;
    }
    @chmod($path, 0600);

    try {
        $connection = authDatabase();
        $stmt = $connection->prepare(
            'INSERT INTO MediaAssets (id, fileName, mimeType, createdAt) VALUES (?, ?, ?, UTC_TIMESTAMP())'
        );
        $stmt->bind_param('sss', $id, $fileName, $mime);
        $stmt->execute();
        $stmt->close();
        $connection->close();
    } catch (Throwable $e) {
        @unlink($path);
        error_log('[Mana Media] Upload registration failed: ' . get_class($e));
        return false;
    }

    global $config;
    return rtrim($config['media']['public_base_url'], '/') . '/media/serve/' . $id;
}
