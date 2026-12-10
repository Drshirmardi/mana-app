<?php

/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 4/18/20
 * Time: 6:05 PM
 */
class BazaarPayController
{

    public function check()
    {
        http_response_code(410);
        customEcho(array('status' => 'Error', 'message' => 'payment provider is not configured'));
    }

}
