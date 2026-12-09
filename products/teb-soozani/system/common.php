<?php

function br()
{
    echo "<br>";
}

function getFullUrl($serverProtocol)
{
    if (strpos($serverProtocol, 'https'))
        return 'https://' . $_SERVER['HTTP_HOST'] . $_SERVER['REQUEST_URI'];
    else
        return 'http://' . $_SERVER['HTTP_HOST'] . $_SERVER['REQUEST_URI'];
}

function getRequestedUri()
{
    return $_SERVER['REQUEST_URI'];
}

function isUser($firebaseToken, $email = null)
{
    if ($email != '')
        $query = "SELECT * FROM `Users` WHERE `firebaseToken` LIKE :firebaseToken OR `email` LIKE :email";
    else
        $query = "SELECT * FROM `Users` WHERE `firebaseToken` LIKE :firebaseToken";
    $data = array(
        'firebaseToken' => $firebaseToken,
        'email' => $email);
    $db = Db::getInstance();
    $user = $db->first($query, $data);

    if (is_array($user) && !empty($user)) {
        return true;
    } else {
        return false;
    }
}

function customEcho($arr)
{
    echo json_encode($arr, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);
}


function stringToJsonArray($str)
{
    if ($str == '-')
        return '["-"]';
    if ($str == '')
        return '["-"]';

    $response = array();
    $splitStr = explode("//", $str);
    foreach ($splitStr as $item) {
        array_push($response, $item);
    }

    return json_encode($response);
}

function jsonArrayToString($arr)
{
    $response = '';

    if (is_array(json_decode($arr, true))) {
        if (count(json_decode($arr, true)) == 0)
            return '';

        for ($i = 0; $i < count(json_decode($arr)); $i++) {
            $item = json_decode($arr)[$i];
            if ($i == count(json_decode($arr)) - 1){
                $response .= $item;
            } else {
                $response .= $item;
                $response .= '//';
            }
        }
        return $response;
    }
    return '';
}