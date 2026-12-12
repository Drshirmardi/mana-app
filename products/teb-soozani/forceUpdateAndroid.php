<?php
header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store, no-cache, must-revalidate, max-age=0');

// Release policy is kept separate so it can be changed through cPanel File Manager.
$policy = require __DIR__ . '/system/app_update.php';
$currentVersionCode = 8;
$apkPath = __DIR__ . '/downloads/mana-app-latest.apk';
$releaseAvailable = is_file($apkPath) && filesize($apkPath) > 1024;
$mode = isset($policy['mode']) ? strtolower(trim($policy['mode'])) : 'optional';
if (!in_array($mode, array('optional', 'required', 'retired'), true)) {
    $mode = 'optional';
}

$updateUrl = isset($policy['updateUrl']) ? trim($policy['updateUrl']) : '';
$urlParts = parse_url($updateUrl);
$allowedHosts = array('mana-app.ir', 'www.mana-app.ir');
if (!$urlParts || !isset($urlParts['scheme'], $urlParts['host'])
    || strtolower($urlParts['scheme']) !== 'https'
    || !in_array(strtolower($urlParts['host']), $allowedHosts, true)
    || isset($urlParts['user']) || isset($urlParts['pass'])) {
    $updateUrl = 'https://www.mana-app.ir/products/teb-soozani/download.php';
}

// Never announce a downloadable release until its APK is present on the host.
if ($mode !== 'retired' && !$releaseAvailable) {
    $mode = 'optional';
}
$releaseVersionCode = $releaseAvailable && isset($policy['versionCode'])
    ? max($currentVersionCode, (int) $policy['versionCode'])
    : $currentVersionCode;
$releaseVersionName = $releaseAvailable && isset($policy['versionName'])
    ? (string) $policy['versionName']
    : '1.7-independent';
$force = $mode === 'required' || $mode === 'retired';

$data = array(
    'mode' => $mode,
    'forceEnable' => $force,
    'skipEnable' => !$force,
    'msgFa' => isset($policy['msgFa']) ? (string) $policy['msgFa'] : '',
    'msgEn' => isset($policy['msgEn']) ? (string) $policy['msgEn'] : '',
    'link' => $updateUrl,
    'lastVC' => $releaseVersionCode,
    'versionName' => $releaseVersionName
);

echo json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
