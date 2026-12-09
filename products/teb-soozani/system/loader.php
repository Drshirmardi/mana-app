<?php
ini_set('session.cookie_httponly', 1);
session_start();
date_default_timezone_set('Asia/Tehran');

global $config;
require_once './system/jdatetime.class.php';
require_once './system/common.php';
require_once './system/config.php';
require_once './system/db.php';
require_once './system/view.php';

