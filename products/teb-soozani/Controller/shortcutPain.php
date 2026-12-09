<?php

/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 6/13/20
 * Time: 12:02 PM
 */
class ShortcutPainController
{

    private $db;

    /**
     * ShortcutPainController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }

    public function returnAll()
    {
        $sql = "SELECT * FROM `ShortcutPains`";
        $response = $this->db->query($sql, array());

        return $response;
    }

    public function findById($painId)
    {
        $sql = "SELECT * FROM `ShortcutPains` WHERE `id` LIKE :id";
        $data = array('id' => $painId);
        $response = $this->db->first($sql, $data);

        return $response;
    }

    public function delete()
    {
        $id = $_POST['data'];
        $sql = "DELETE FROM `ShortcutPains` WHERE `id` LIKE :id";
        $data = array('id' => $id);

        $this->db->delete($sql, $data);

        if (mysqli_error($this->db->getConnection()))
            echo "مشکلی رخ داده \n" . mysqli_error($this->db->getConnection());
        else
            echo '1';
    }

    public function insertNew()
    {
        $postData = json_decode($_POST['data'], true);
        $nameFa = $postData['nameFa'];
        $nameEn = $postData['nameEn'];
        $shortcutId = $postData['shortcutId'];
        $icon = $postData['image'];
        $isPremium = $postData['isPremium'];
        $price = $postData['price'];
        $sku = $postData['sku'];

        $sql = "INSERT INTO `ShortcutPains`
                (`nameFa`, `nameEn`, `sId`, `icon`, `isPremium`, `price`, `sku`)
                 VALUES
                (:nameFa,:nameEn,:sId,:icon,:isPremium,:price,:sku)";
        $data = array(
            "nameFa" => $nameFa,
            "nameEn" => $nameEn,
            "sId" => $shortcutId,
            "icon" => $icon,
            "isPremium" => $isPremium,
            "price" => $price,
            "sku" => $sku,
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
        $shortcutId = $postData['shortcutId'];
        $icon = $postData['image'];
        $isPremium = $postData['isPremium'];
        $price = $postData['price'];
        $sku = $postData['sku'];

        $sql = "UPDATE `ShortcutPains`
                SET `nameFa`=:nameFa, `nameEn`=:nameEn, `sId`=:sId, `icon`=:icon, 
                    `isPremium`=:isPremium, `price`=:price, `sku`=:sku WHERE `id` LIKE :id";
        $data = array(
            "id" => $id,
            "nameFa" => $nameFa,
            "nameEn" => $nameEn,
            "sId" => $shortcutId,
            "icon" => $icon,
            "isPremium" => $isPremium,
            "price" => $price,
            "sku" => $sku,
        );

        $this->db->insert($sql, $data);


        if (!mysqli_error($this->db->getConnection()))
            echo '1';
        else
            echo mysqli_error($this->db->getConnection());
    }


    public function upload()
    {
        /* Getting file name */
        $filename = $_FILES['file']['name'];

        /* Location */
        $location = "upload/" . $filename;
        $uploadOk = 1;
        $imageFileType = pathinfo($location, PATHINFO_EXTENSION);

        /* Valid Extensions */
        $valid_extensions = array("jpg", "jpeg", "png");
        /* Check file extension */
        if (!in_array(strtolower($imageFileType), $valid_extensions)) {
            $uploadOk = 0;
        }

        if ($uploadOk == 0) {
            echo 0;
        } else {
            /* Upload file */
            if (move_uploaded_file($_FILES['file']['tmp_name'], $location)) {
                echo $location;
            } else {
                echo 0;
            }
        }
    }
}