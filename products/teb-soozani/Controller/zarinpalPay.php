<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 7/4/20
 * Time: 2:04 PM
 */

class ZarinpalPayController
{
    private $db;

    public function __construct()
    {
        $this->db = Db::getInstance();
    }


    public function addNewPay()
    {
       $conn = new mysqli("localhost", "manaappi_teb", "#]lbDWe!e?rf", "manaappi_acupuncture");

        if(!$conn) {
            echo "PHP & MySQL Connection: Error! " . $conn->errno . ' - ' . $conn->error;
            exit;
        } else {
            $sku_=$_POST["sku"];
            $mobile_=$_POST["mobile"];

            $price_=$_POST["price"];
            $refId_=$_POST["refId"];
            $purchaseState_=$_POST["purchaseState"];


            
            $stmt = $conn->prepare("INSERT INTO ZarinpalPurchaces(sku, mobile, price, purchaseTime, purchaseState, refId) VALUES (?, ?, ?, ?, ?, ?)");

            $sku = $sku_;
            $mobile = $mobile_;

            $price = $price_;

            $purchaseTime =date('Y-m-d H:i:s');

            $purchaseState = $purchaseState_;
            $refId =$refId_;
            $stmt->bind_param("ssssss", $sku, $mobile, $price, $purchaseTime, $purchaseState, $refId);
            $stmt->execute();

            echo "Success";
        }


    }

   public function check()
    {
      $conn = new mysqli("localhost", "manaappi_teb", "#]lbDWe!e?rf", "manaappi_acupuncture");

        if(!$conn) {
            echo "PHP & MySQL Connection: Error! " . $conn->errno . ' - ' . $conn->error;
            exit;
        } else {
            $sku=$_POST["sku"];
            $mobile=$_POST["mobile"];


            $sql="select * from ZarinpalPurchaces where sku like '$sku' and  mobile like '$mobile'";

            $res= $conn->query($sql);

            $mobile_="Not Purchased";

            while($row=$res->fetch_assoc()){


                $mobile_="Purchased";
            }

            echo''.$mobile_.'';


        }
    }

}