<?php

function manaContentSnapshotDirectory()
{
    global $config;
    $base = isset($config['media']['private_dir']) ? $config['media']['private_dir'] : '';
    $documentRoot = isset($config['media']['document_root']) ? realpath($config['media']['document_root']) : false;
    $privateRoot = $base === '' ? false : realpath($base);
    if (!$privateRoot || !$documentRoot || $privateRoot === $documentRoot
        || strpos($privateRoot, $documentRoot . DIRECTORY_SEPARATOR) === 0) return null;
    return rtrim($privateRoot, DIRECTORY_SEPARATOR) . DIRECTORY_SEPARATOR . 'content-cache';
}

function manaContentSnapshotPath()
{
    $directory = manaContentSnapshotDirectory();
    return $directory === null ? null : $directory . DIRECTORY_SEPARATOR . 'published.json';
}

function manaContentSnapshotPendingPath()
{
    $directory = manaContentSnapshotDirectory();
    return $directory === null ? null : $directory . DIRECTORY_SEPARATOR . 'rebuild.pending';
}

function manaContentSnapshotPublishLockPath()
{
    $directory = manaContentSnapshotDirectory();
    return $directory === null ? null : $directory . DIRECTORY_SEPARATOR . 'publish.lock';
}

function manaMarkContentSnapshotPending()
{
    $directory = manaContentSnapshotDirectory();
    $pending = manaContentSnapshotPendingPath();
    $lockPath = manaContentSnapshotPublishLockPath();
    if ($directory === null || $pending === null || $lockPath === null) return false;
    if (!is_dir($directory) && !@mkdir($directory, 0700, true)) return false;
    $lock = @fopen($lockPath, 'c');
    if ($lock === false || !flock($lock, LOCK_EX)) {
        if (is_resource($lock)) fclose($lock);
        return false;
    }
    try {
        $marker = gmdate('Y-m-d H:i:s') . ':' . bin2hex(random_bytes(8));
        return @file_put_contents($pending, $marker, LOCK_EX) !== false;
    } finally {
        flock($lock, LOCK_UN);
        fclose($lock);
    }
}

function manaActivateContentSnapshot($temporaryPath, $snapshotPath, $pendingAtStart, $contentVersion)
{
    $pendingPath = manaContentSnapshotPendingPath();
    $lockPath = manaContentSnapshotPublishLockPath();
    if ($pendingPath === null || $lockPath === null) {
        @unlink($temporaryPath);
        throw new RuntimeException('content publish lock unavailable');
    }
    $lock = @fopen($lockPath, 'c');
    if ($lock === false || !flock($lock, LOCK_EX)) {
        if (is_resource($lock)) fclose($lock);
        @unlink($temporaryPath);
        throw new RuntimeException('content publish lock unavailable');
    }
    try {
        clearstatcache(true, $pendingPath);
        $pendingNow = is_file($pendingPath) ? @file_get_contents($pendingPath) : null;
        if ($pendingNow !== $pendingAtStart) {
            @unlink($temporaryPath);
            return array('status' => 'superseded');
        }
        if (!@rename($temporaryPath, $snapshotPath)) {
            @unlink($temporaryPath);
            throw new RuntimeException('content snapshot activation failed');
        }
        if ($pendingAtStart !== null && $pendingNow === $pendingAtStart && is_file($pendingPath)) {
            @unlink($pendingPath);
        }
        return array('status' => 'ready', 'content_version' => $contentVersion);
    } finally {
        flock($lock, LOCK_UN);
        fclose($lock);
    }
}

function manaReadPublishedContentSnapshot()
{
    $path = manaContentSnapshotPath();
    $pending = manaContentSnapshotPendingPath();
    if ($path === null || $pending === null || !is_file($path)) return null;
    $contents = @file_get_contents($path);
    $snapshot = $contents === false ? null : json_decode($contents, true);
    if (!is_array($snapshot) || empty($snapshot['content_version']) || !isset($snapshot['content']['methods'])) {
        return null;
    }
    return $snapshot;
}

function manaPublishedContentMediaIds($content)
{
    $json = json_encode($content, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_INVALID_UTF8_SUBSTITUTE);
    if ($json === false) throw new RuntimeException('content media scan failed');
    preg_match_all(
        '~https://(?:www\\.)?mana-app\\.ir/products/teb-soozani/media/serve/([a-f0-9]{32})~',
        $json,
        $matches
    );
    return array_values(array_unique($matches[1]));
}

function manaValidatePublishedContentMedia($ids, $assets, $privateDirectory)
{
    if (count($ids) === 0) return 0;
    $root = $privateDirectory === '' ? false : realpath($privateDirectory);
    if (!$root || !is_dir($root)) throw new RuntimeException('private media directory unavailable');
    $byId = array();
    foreach ($assets as $asset) {
        if (isset($asset['id'], $asset['fileName'])) $byId[(string) $asset['id']] = $asset['fileName'];
    }
    foreach ($ids as $id) {
        if (!isset($byId[$id]) || !preg_match('/^[a-f0-9]{32}\\.(jpg|png)$/D', $byId[$id])) {
            throw new RuntimeException('published media asset missing');
        }
        $path = realpath($root . DIRECTORY_SEPARATOR . $byId[$id]);
        if (!$path || strpos($path, $root . DIRECTORY_SEPARATOR) !== 0 || !is_file($path)) {
            throw new RuntimeException('published media file missing');
        }
    }
    return count($ids);
}

function manaContentVersion($content)
{
    $versionContent = function_exists('authUnlockPremiumData')
        ? authUnlockPremiumData($content)
        : $content;
    if (isset($versionContent['methods']) && is_array($versionContent['methods'])) {
        foreach ($versionContent['methods'] as &$method) {
            if (is_array($method)) unset($method['date']);
        }
        unset($method);
    }
    $json = json_encode($versionContent, JSON_UNESCAPED_UNICODE | JSON_INVALID_UTF8_SUBSTITUTE);
    return $json === false ? null : hash('sha256', $json);
}

function manaPublishedContentVersion()
{
    $snapshot = manaReadPublishedContentSnapshot();
    return $snapshot === null ? null : $snapshot['content_version'];
}
