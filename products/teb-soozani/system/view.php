<?php

class View
{

    public static function render($filePath, $content)
    {
        require_once $filePath;
    }
}