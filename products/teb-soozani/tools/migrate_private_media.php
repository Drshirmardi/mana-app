<?php
if (PHP_SAPI !== 'cli') {
    http_response_code(404);
    exit();
}

require_once __DIR__ . '/../system/config.php';
require_once __DIR__ . '/../system/auth.php';

$apply = in_array('--apply', $argv, true);
$sourceRoot = realpath(__DIR__ . '/../upload');
$documentRoot = isset($config['media']['document_root']) ? realpath($config['media']['document_root']) : false;
$privateRoot = isset($config['media']['private_dir']) ? $config['media']['private_dir'] : '';
if (!$sourceRoot) {
    fwrite(STDERR, "The existing upload directory is required for the media migration.\n");
    exit(1);
}
if ($apply && (!$documentRoot || $privateRoot === '')) {
    fwrite(STDERR, "Configure the website document root and private media directory before applying the migration.\n");
    exit(1);
}

// PHP 7.4 does not throw on failed MySQLi writes by default.
mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);
try {
    $db = authDatabase();
} catch (Throwable $e) {
    error_log('[Mana Media Migration] Database connection failed: ' . get_class($e));
    fwrite(STDERR, "Could not connect to the configured database; no changes were made.\n");
    exit(1);
}
$dbName = $db->real_escape_string($config['db']['db']);
$columns = $db->query("SELECT c.TABLE_NAME, c.COLUMN_NAME, t.ENGINE FROM information_schema.COLUMNS c
    JOIN information_schema.TABLES t ON t.TABLE_SCHEMA = c.TABLE_SCHEMA AND t.TABLE_NAME = c.TABLE_NAME
    WHERE c.TABLE_SCHEMA = '{$dbName}' AND c.DATA_TYPE IN
    ('char','varchar','tinytext','text','mediumtext','longtext')");
$references = array();
// Stop at the JSON escape before a closing quote, while allowing spaces in filenames.
$refPattern = '~(?:https?://[^/\s"\']+)?(?:/products/teb-soozani)?/upload/([^/\x5c\t\r\n"\'\]\)]+)~i';
while ($column = $columns->fetch_assoc()) {
    $table = str_replace('`', '``', $column['TABLE_NAME']);
    $field = str_replace('`', '``', $column['COLUMN_NAME']);
    $sql = "SELECT DISTINCT `{$field}` AS value FROM `{$table}` WHERE `{$field}` LIKE '%upload/%'";
    $values = $db->query($sql);
    while ($row = $values->fetch_assoc()) {
        if (!preg_match_all($refPattern, $row['value'], $matches)) continue;
        if ($apply && $column['ENGINE'] !== 'InnoDB') {
            fwrite(STDERR, "Cannot roll back writes to " . $column['TABLE_NAME'] . "; no database changes.\n");
            exit(1);
        }
        foreach ($matches[1] as $encodedName) {
            $name = rawurldecode($encodedName);
            if ($name !== basename($name) || !preg_match('/^[A-Za-z0-9._ -]+\.(jpg|jpeg|png)$/iD', $name)) {
                fwrite(STDERR, "Unsupported filename in " . $column['TABLE_NAME'] . "." . $column['COLUMN_NAME']
                    . ": " . json_encode($name, JSON_UNESCAPED_UNICODE | JSON_INVALID_UTF8_SUBSTITUTE) . "; no database changes.\n");
                exit(1);
            }
            $path = $sourceRoot . DIRECTORY_SEPARATOR . $name;
            if (!is_file($path)) {
                fwrite(STDERR, "Missing file in " . $column['TABLE_NAME'] . "." . $column['COLUMN_NAME']
                    . ": " . json_encode($name) . "; no database changes.\n");
                exit(1);
            }
            $references[$column['TABLE_NAME'] . "\0" . $column['COLUMN_NAME'] . "\0" . $row['value']] = array(
                'table' => $column['TABLE_NAME'], 'field' => $column['COLUMN_NAME'],
                'value' => $row['value'], 'names' => array_merge(
                    isset($references[$column['TABLE_NAME'] . "\0" . $column['COLUMN_NAME'] . "\0" . $row['value']]['names'])
                        ? $references[$column['TABLE_NAME'] . "\0" . $column['COLUMN_NAME'] . "\0" . $row['value']]['names'] : array(),
                    array($name)
                )
            );
        }
    }
}

if (!$apply) {
    $names = array();
    foreach ($references as $reference) $names = array_merge($names, $reference['names']);
    echo json_encode(array('mode' => 'dry-run', 'database_values' => count($references), 'files' => count(array_unique($names)))) . PHP_EOL;
    $db->close();
    exit(0);
}

$privateReal = realpath($privateRoot);
if ($privateReal && ($privateReal === $documentRoot || strpos($privateReal, $documentRoot . DIRECTORY_SEPARATOR) === 0)) {
    fwrite(STDERR, "media.private_dir must be outside the website document root.\n");
    exit(1);
}
if (!$privateReal && !mkdir($privateRoot, 0700, true)) {
    fwrite(STDERR, "Could not create the private media directory.\n");
    exit(1);
}
$privateReal = realpath($privateRoot);
if (!$privateReal || $privateReal === $documentRoot || strpos($privateReal, $documentRoot . DIRECTORY_SEPARATOR) === 0) {
    fwrite(STDERR, "media.private_dir must be outside the website document root.\n");
    exit(1);
}

$assets = array();
$created = array();
try {
    $db->query("SET SESSION sql_mode = CONCAT_WS(',', NULLIF(@@SESSION.sql_mode, ''), 'STRICT_ALL_TABLES')");
    foreach ($references as $reference) {
        foreach (array_unique($reference['names']) as $name) {
            if (isset($assets[$name])) continue;
            $mime = (new finfo(FILEINFO_MIME_TYPE))->file($sourceRoot . DIRECTORY_SEPARATOR . $name);
            if (!in_array($mime, array('image/jpeg', 'image/png'), true)) {
                throw new RuntimeException('Unsupported image type');
            }
            $id = bin2hex(random_bytes(16));
            $extension = $mime === 'image/png' ? 'png' : 'jpg';
            $fileName = $id . '.' . $extension;
            $destination = $privateReal . DIRECTORY_SEPARATOR . $fileName;
            $created[] = $destination;
            if (!copy($sourceRoot . DIRECTORY_SEPARATOR . $name, $destination)
                || !hash_equals(hash_file('sha256', $sourceRoot . DIRECTORY_SEPARATOR . $name), hash_file('sha256', $destination))) {
                throw new RuntimeException('Media copy verification failed');
            }
            if (!chmod($destination, 0600)) {
                throw new RuntimeException('Could not set private file permissions');
            }
            $assets[$name] = array('id' => $id, 'fileName' => $fileName, 'mimeType' => $mime);
        }
    }

    $db->begin_transaction();
    $engine = $db->query("SELECT ENGINE FROM information_schema.TABLES
        WHERE TABLE_SCHEMA = '{$dbName}' AND TABLE_NAME = 'MediaAssets'")->fetch_assoc();
    if (!$engine || $engine['ENGINE'] !== 'InnoDB') {
        throw new RuntimeException('MediaAssets must use InnoDB');
    }
    $insert = $db->prepare('INSERT INTO MediaAssets (id, fileName, mimeType, createdAt) VALUES (?, ?, ?, UTC_TIMESTAMP())');
    foreach ($assets as $asset) {
        $insert->bind_param('sss', $asset['id'], $asset['fileName'], $asset['mimeType']);
        $insert->execute();
    }
    $insert->close();

    $updated = 0;
    foreach ($references as $reference) {
        $value = $reference['value'];
        $replacement = preg_replace_callback($refPattern, function ($match) use ($assets, $config) {
            $name = rawurldecode($match[1]);
            return rtrim($config['media']['public_base_url'], '/') . '/media/serve/' . $assets[$name]['id'];
        }, $value);
        $table = str_replace('`', '``', $reference['table']);
        $field = str_replace('`', '``', $reference['field']);
        $update = $db->prepare("UPDATE `{$table}` SET `{$field}` = ? WHERE `{$field}` = ?");
        $update->bind_param('ss', $replacement, $value);
        $update->execute();
        if ($update->affected_rows === 0) {
            throw new RuntimeException('A legacy media reference changed during migration');
        }
        $updated += $update->affected_rows;
        $update->close();
    }
    $db->commit();
    echo json_encode(array('mode' => 'applied', 'database_values' => count($references), 'assets' => count($assets), 'rows_updated' => $updated)) . PHP_EOL;
} catch (Throwable $e) {
    try { $db->rollback(); } catch (Throwable $ignored) {}
    foreach ($created as $path) @unlink($path);
    error_log('[Mana Media Migration] Failed: ' . get_class($e));
    fwrite(STDERR, "Media migration failed; database changes were rolled back.\n");
    exit(1);
}
$db->close();
