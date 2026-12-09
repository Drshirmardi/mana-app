<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 5/22/20
 * Time: 2:39 AM
 */

class MethodController
{
    private $db;

    /**
     * MethodController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }

    //----------------FOR CLIENT----------------
    public function getAllForClient()
    {
        $sql = "SELECT * FROM `Method` WHERE `isPublish` LIKE 1";
        $response = $this->db->query($sql, array());

        return $response;
    }


    //----------------FOR PANEL----------------
    public function getAllForPanel()
    {
        $sql = "SELECT * FROM `Method`";
        $response = $this->db->query($sql, array());

        return $response;
    }

    public function findById($id)
    {
        $sql = "SELECT * FROM `Method` WHERE `id` LIKE :id";
        $data = array('id' => $id);
        return $this->db->first($sql, $data);
    }

    public function deleteMethod()
    {
        $methodId = $_POST['method'];
        $sql = "DELETE FROM `Method` WHERE `id` LIKE :id";
        $data = array('id' => $methodId);

        $this->db->delete($sql, $data);

        if (mysqli_error($this->db->getConnection())) {
            echo mysqli_error($this->db->getConnection());
        } else {
            echo 1;
        }
    }

    public function insertNewMethod()
    {
        $postData = json_decode($_POST['data']);
        $sql = "INSERT INTO `Method` (`nameFa`, `nameEn`, `guideFa`, `guideEn`, `moreDetialsFa`, `moreDetailsEn`, `price`, `isPremium`, `icon`, `sku`) 
                VALUES (:nameFa, :nameEn, :guideFa, :guideEn, :moreDetailsFa, :moreDetailsEn, :price, :isPremium, :image, :sku)";

        $res = $this->db->insert($sql, $postData);

        if ($res) {
            echo mysqli_insert_id($this->db->getConnection());
        } else {
            echo 'خطا :‌ ' . mysqli_error($this->db->getConnection());
        }
    }

    public function update()
    {
        $postData = json_decode($_POST['data'], true);

        if ($postData['image'] != '') {
            $sql = 'UPDATE `Method` SET `nameFa`=:nameFa,`nameEn`=:nameEn, `guideFa`=:guideFa,
                    `guideEn`=:guideEn, `moreDetailsEn`=:moreDetailsEn,`moreDetailsFa`=:moreDetailsFa,
                    `price`=:price,`isPremium`=:isPremium,`sku`=:sku, `icon`=:image, `isPublish`= 0
                    WHERE `id` LIKE :methodId';
        } else {
            $sql = 'UPDATE `Method` SET `nameFa`=:nameFa,`nameEn`=:nameEn, `guideFa`=:guideFa,
                    `guideEn`=:guideEn,`moreDetailsFa`=:moreDetailsFa,
                    `moreDetailsEn`=:moreDetailsEn, `price`=:price,`isPremium`=:isPremium,
                    `sku`=:sku, `isPublish`= 0 WHERE `id` LIKE :methodId';
        }
        $this->db->update($sql, $postData);

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
        } else {
            echo '1';
        }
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