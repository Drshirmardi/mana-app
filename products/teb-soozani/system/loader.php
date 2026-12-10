<?php
ini_set('session.cookie_httponly', 1);
ini_set('session.use_strict_mode', 1);
session_set_cookie_params(array(
    'httponly' => true,
    'secure' => !empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off',
    'samesite' => 'Lax'
));
session_start();
date_default_timezone_set('Asia/Tehran');

global $config;
require_once './system/jdatetime.class.php';
require_once './system/common.php';
require_once './system/config.php';
require_once './system/db.php';
require_once './system/view.php';

