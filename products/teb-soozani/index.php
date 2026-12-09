<?php
require_once 'system/loader.php';

//for online host
$uri = str_replace('/products/teb-soozani/', '/', getRequestedUri());
$parts = explode('/', $uri);
$lastPart = explode('?', $parts[2]);

$controller = $parts[1];
//method name from controlle
if (count($lastPart) > 1) {
    $method = $lastPart[0];
} else {
    $method = $parts[2];
}

//parameters
$params = array();
for ($i = 3; $i < count($parts); $i++) {
    $params[] = $parts[$i];
}

//php file directory
$classPath = 'Controller/' . $controller . '.php';
require_once "$classPath";

//class name
$controller = str_replace("-", "", $controller);
$className = ucfirst($controller) . 'Controller';
$className = implode('-', array_map('ucfirst', explode('-', $className)));

//instance from class
$classInstance = new $className;
//execute method with parameters
call_user_func_array(array($classInstance, $method), array($params));
