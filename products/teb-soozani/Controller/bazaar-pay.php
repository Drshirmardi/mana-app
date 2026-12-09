<?php

/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 4/18/20
 * Time: 6:05 PM
 */
class BazaarPayController
{

    private $db;

    /**
     * BazaarPayController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }

    public function check()
    {
        $data = json_decode(base64_decode($_REQUEST['data']), true);

        $package = $data['packageName'];
        $product = $data['productId'];
        $tokenId = $data['tokenId'];

        $refCode = 'wJWBfp06ytBJlNKVLlycgr14lyxe1Y';
        $clientId = 'ojlTpDGYRpaaNhqUxeb515htxDEgCI1WvTfImTFg';
        $clientSecret = 'c2PjeNU1p5p1G1HBBUMNrpIYvU2SKjj6w3m1RdaVUCMiQa2gMlZqaWcLuRxT';

        $url = 'https://pardakht.cafebazaar.ir/devapi/v2/auth/token/';
        $data = array('grant_type' => 'refresh_token', 'client_id' => $clientId, 'client_secret' => $clientSecret, 'refresh_token' => $refCode);

        // Create a connection
        $ch = curl_init($url);

        // Form data string
        $postString = http_build_query($data, '', '&');

        // Setting our options
        curl_setopt($ch, CURLOPT_POST, 1);
        curl_setopt($ch, CURLOPT_POSTFIELDS, $postString);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);

        // Get the response
        $response = curl_exec($ch);

        $jsonResponse = json_decode($response, true);

        $access_token = $jsonResponse['access_token'];

        // new method
        $result = @file_get_contents("https://pardakht.cafebazaar.ir/devapi/v2/api/validate/$package/inapp/$product/purchases/$tokenId/?access_token=$access_token");

        if (!$result) {
            $response = array(
                'status' => 'Error',
                'message' => 'خطا در داده های دریافتی',
                'consumptionState' => '',
                'purchaseState' => '',
                'purchaseTime' => '',
            );
            customEcho($response);
            exit();
        }
        $response = array(
            'status' => '',
            'message' => '',
            'consumptionState' => '',
            'purchaseState' => '',
            'purchaseTime' => '',
        );

        if (isset($result['error'])) {
            $response['status'] = 'Error';
            $response['message'] = $result['error_description'];
        } else {
            $response = array(
                'status' => 'Success',
                'message' => 'نتیجه خرید',
                'consumptionState' => json_decode($result, true)['consumptionState'],
                'purchaseState' => json_decode($result, true)['purchaseState'],
                'purchaseTime' => json_decode($result, true)['purchaseTime'],
            );
        }

        customEcho($response);

        $result = json_decode($result, true);
        $this->saveToDB($result, $product, $tokenId);
    }

    private function saveToDB($result, $product, $tokenId)
    {
        $consumptionState = $result['consumptionState'];
        $purchaseState = $result['purchaseState'];
        $developerPayload = $result['developerPayload'];
        $purchaseTime = $result['purchaseTime'];

        $sql = "INSERT INTO `BazaarPurchaces` 
  (`productId`,`purchaseToken`,`consumptionState`,`purchaseState`,`developerPayload`,`purchaseTime`) 
  VALUES (:productId, :purchaseToken, :consumptionState, :purchaseState, :developerPayload, :purchaseTime)";
        $data = array(
            'productId' => $product,
            'purchaseToken' => $tokenId,
            'consumptionState' => $consumptionState,
            'purchaseState' => $purchaseState,
            'developerPayload' => $developerPayload,
            'purchaseTime' => $purchaseTime,
        );
        $this->db->insert($sql, $data);

        if (mysqli_error($this->db->getConnection())) {
            exit();
        }
    }


}