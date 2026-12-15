<?php
if (PHP_SAPI !== 'cli') {
    http_response_code(404);
    exit();
}

chdir(dirname(__DIR__));
require_once __DIR__ . '/../system/loader.php';
require_once __DIR__ . '/../system/auth.php';
require_once __DIR__ . '/../system/content_snapshot.php';
require_once __DIR__ . '/../Controller/data.php';

if (session_status() === PHP_SESSION_ACTIVE) session_write_close();

$directory = manaContentSnapshotDirectory();
$pendingPath = manaContentSnapshotPendingPath();
$snapshotPath = manaContentSnapshotPath();
if ($directory === null || $pendingPath === null || $snapshotPath === null) {
    fwrite(STDERR, "content cache path is not configured\n");
    exit(1);
}
if (!is_dir($directory) && !@mkdir($directory, 0700, true)) {
    fwrite(STDERR, "cannot create private content cache directory\n");
    exit(1);
}

if (!is_file($pendingPath) && is_file($snapshotPath)) {
    echo "content snapshot is current\n";
    exit(0);
}

$lock = @fopen($directory . DIRECTORY_SEPARATOR . 'build.lock', 'c');
if ($lock === false || !flock($lock, LOCK_EX | LOCK_NB)) {
    if (is_resource($lock)) fclose($lock);
    fwrite(STDERR, "another content snapshot build is running\n");
    exit(1);
}

try {
    $pendingAtStart = is_file($pendingPath) ? @file_get_contents($pendingPath) : null;
    $controller = new DataController();
    $content = $controller->buildPublishedContentSnapshot();
    $controller->assertPublishedContentMediaAvailable($content);
    $contentVersion = manaContentVersion($content);
    if ($contentVersion === null) throw new RuntimeException('content version encoding failed');

    $snapshot = json_encode(array(
        'content_version' => $contentVersion,
        'content' => $content
    ), JSON_UNESCAPED_UNICODE | JSON_INVALID_UTF8_SUBSTITUTE);
    if ($snapshot === false) throw new RuntimeException('snapshot JSON encoding failed');

    $temporary = $directory . DIRECTORY_SEPARATOR . 'published.' . bin2hex(random_bytes(8)) . '.tmp';
    if (@file_put_contents($temporary, $snapshot, LOCK_EX) === false) {
        throw new RuntimeException('content snapshot write failed');
    }
    @chmod($temporary, 0600);

    $activation = manaActivateContentSnapshot($temporary, $snapshotPath, $pendingAtStart, $contentVersion);
    if ($activation['status'] === 'superseded') {
        echo "new publish detected; rebuild remains pending\n";
    } else {
        echo json_encode($activation);
        echo "\n";
    }
} catch (Throwable $error) {
    if (isset($temporary) && is_file($temporary)) @unlink($temporary);
    error_log('[Mana Content] Snapshot build failed: ' . get_class($error));
    fwrite(STDERR, "content snapshot build failed\n");
    exit(1);
} finally {
    flock($lock, LOCK_UN);
    fclose($lock);
}
