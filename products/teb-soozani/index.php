<?php
$manaRequestStartedAt = microtime(true);
require_once 'system/loader.php';
require_once 'system/auth.php';
require_once 'system/media.php';

$path = parse_url(getRequestedUri(), PHP_URL_PATH);
$path = str_replace('/products/teb-soozani/', '/', $path);
$parts = array_values(array_filter(explode('/', trim($path, '/')), 'strlen'));
$controller = isset($parts[0]) ? $parts[0] : '';
$method = isset($parts[1]) ? $parts[1] : '';
$method = explode('?', $method, 2)[0];
$route = $controller . '/' . $method;

if (in_array($route, array('data/showAll', 'data/showMethod', 'billing/access', 'media/serve'), true)) {
    register_shutdown_function(function () use ($route, $manaRequestStartedAt) {
        $durationMs = (int) round((microtime(true) - $manaRequestStartedAt) * 1000);
        if ($durationMs < 1500) return;
        $safeRoute = preg_replace('/[^a-zA-Z0-9_\/-]/', '', $route);
        error_log(sprintf(
            '[Mana Slow API] route=%s status=%d duration_ms=%d peak_bytes=%d',
            $safeRoute,
            http_response_code(),
            $durationMs,
            memory_get_peak_usage(true)
        ));
    });
}

if ($controller === '' || $method === '') {
    http_response_code(404);
    exit();
}

if ($controller === 'admin' && $method === 'login') {
    // The admin login establishes the web session used by the panel.
} elseif ($controller === 'admin-panel' && $method === 'loginForm') {
    // The login form is public so administrators can establish a session.
} elseif (in_array($route, array(
    'data/showAll',
    'data/showMethod',
    'data/getConf',
    'category/showAll',
    'pain/showPainsOfCategory',
    'billing/access',
    'billing/checkout',
    'billing/payment-status',
    'media/serve',
    'auth/logout'
), true)) {
    if ($controller === 'media' && !empty($_SESSION['isLoggedIn'])) {
        $authenticatedPhone = null;
    } else {
        $authenticatedPhone = authRequireApiToken();
    }
} elseif (!in_array($route, array('billing/gateway-webhook', 'billing/return'), true)) {
    if (empty($_SESSION['isLoggedIn'])) {
        header('Location: ../admin-panel/loginForm');
        exit();
    }
}

if (isset($authenticatedPhone) && is_string($authenticatedPhone)) {
    $GLOBALS['mana_authenticated_phone'] = $authenticatedPhone;
}

if (session_status() === PHP_SESSION_ACTIVE
    && !in_array($route, array('admin/login', 'admin-panel/loginForm'), true)) {
    session_write_close();
}

$methodAliases = array(
    'billing/gateway-webhook' => 'gatewayWebhook',
    'billing/payment-status' => 'paymentStatus',
    'billing/return' => 'returnPage'
);
if (isset($methodAliases[$route])) $method = $methodAliases[$route];

//parameters
$params = array();
for ($i = 2; $i < count($parts); $i++) {
    $params[] = $parts[$i];
}

//php file directory
$controllerFile = $controller === 'category' ? 'tang' : $controller;
$classPath = __DIR__ . '/Controller/' . $controllerFile . '.php';
if (!is_file($classPath)) {
    http_response_code(404);
    exit();
}
require_once $classPath;

//class name
$controllerFile = str_replace("-", "", $controllerFile);
$className = ucfirst($controllerFile) . 'Controller';
$className = implode('-', array_map('ucfirst', explode('-', $className)));

//instance from class
$classInstance = new $className;
if (!is_callable(array($classInstance, $method))) {
    http_response_code(404);
    exit();
}
//execute method with parameters
call_user_func_array(array($classInstance, $method), array($params));
