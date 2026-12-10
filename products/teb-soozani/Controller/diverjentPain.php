<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 6/3/20
 * Time: 9:09 PM
 */

class DiverjentPainController
{

    private $db;

    /**
     * DiverjentPainsController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }


    //--------------------FOR PANEL----------------------
    public function returnAll()
    {
        $sql = "SELECT * FROM `DiverjentPains`";
        return $this->db->query($sql, array());
    }

    public function findById($painId)
    {
        $sql = "SELECT * FROM `DiverjentPains` WHERE `id` LIKE :id";
        $data = array('id' => $painId);
        return $this->db->first($sql, $data);
    }

    public function insertNew()
    {
        $postData = json_decode($_POST['data'], true);
        $nameFa = $postData['nameFa'];
        $nameEn = $postData['nameEn'];
        $diverjentId = $postData['diverjentId'];
        $icon = $postData['image'];
        $isPremium = $postData['isPremium'];
        $price = $postData['price'];
        $sku = $postData['sku'];

        $sql = "INSERT INTO `DiverjentPains`
                (`nameFa`, `nameEn`, `diverjentId`, `icon`, `isPremium`, `price`, `sku`)
                VALUES
                (:nameFa,:nameEn,:diverjentId,:icon,:isPremium,:price,:sku)";
        $data = array(
            "nameFa" => $nameFa,
            "nameEn" => $nameEn,
            "diverjentId" => $diverjentId,
            "icon" => $icon,
            "isPremium" => $isPremium,
            "price" => $price,
            "sku" => $sku
        );
        $this->db->insert($sql, $data);

        if (!mysqli_error($this->db->getConnection()))
            echo '1';
        else
            echo mysqli_error($this->db->getConnection());
    }

    public function update()
    {
        $postData = json_decode($_POST['data'], true);
        $id = $postData['id'];
        $nameFa = $postData['nameFa'];
        $nameEn = $postData['nameEn'];
        $diverjentId = $postData['diverjentId'];
        $icon = $postData['icon'];
        $isPremium = $postData['isPremium'];
        $price = $postData['price'];
        $sku = $postData['sku'];

        $sql = "UPDATE `DiverjentPains`
                SET `nameFa`=:nameFa, `nameEn`=:nameEn, `diverjentId`=:diverjentId, `icon`=:icon,
                    `isPremium`=:isPremium, `price`=:price, `sku`=:sku WHERE `id` LIKE :id";
        $data = array(
            "id" => $id,
            "nameFa" => $nameFa,
            "nameEn" => $nameEn,
            "diverjentId" => $diverjentId,
            "icon" => $icon,
            "isPremium" => $isPremium,
            "price" => $price,
            "sku" => $sku
        );
        $this->db->update($sql, $data);

        if (!mysqli_error($this->db->getConnection()))
            echo '1';
        else
            echo mysqli_error($this->db->getConnection());
    }

    public function delete()
    {
        $id = $_POST['data'];
        $sql = "DELETE FROM `DiverjentPains` WHERE `id` LIKE :id";
        $data = array("id" => $id);
        $this->db->delete($sql, $data);


        if (!mysqli_error($this->db->getConnection()))
            echo '1';
        else
            echo mysqli_error($this->db->getConnection());
    }

    public function upload()
    {
        echo isset($_FILES['file']) && ($url = mediaStoreUpload($_FILES['file'])) ? $url : 0;
    }
}
