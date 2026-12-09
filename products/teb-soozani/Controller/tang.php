<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 4/19/20
 * Time: 10:59 AM
 */

class TangController
{
    private $db;

    /**
     * TangController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }

    public function showAll()
    {
        $sql = 'SELECT * FROM `Category` WHERE `isPublish` LIKE 1';
        $response = $this->db->query($sql);

        customEcho($response);
    }

    public function returnAll($type = null)
    {
        if ($type == 'all')
            $sql = 'SELECT * FROM `Category`';
        else
            $sql = 'SELECT * FROM `Category` WHERE `isPublish` LIKE 1';
        $response = $this->db->query($sql);

        return $response;
    }

    public function findById($catId)
    {
        $sql = "SELECT * FROM `Category` WHERE `id` LIKE :catId";
        $data = array("catId" => $catId);
        $response = $this->db->first($sql, $data);

        return $response;
    }

    public function deleteCategory()
    {
        $catId = $_POST['catId'];
        $sql = 'DELETE FROM `Category` WHERE `id` LIKE :catId';
        $data = array('catId' => $catId);
        $response = $this->db->delete($sql, $data);

        if ($response) {
            echo 'با موفقیت حذف شد';
        } else {
            echo "خطا \n" . mysqli_error($this->db->getConnection());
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

    public function insertNewCat()
    {
        $postData = json_decode($_POST['data']);
        $sql = "INSERT INTO `Category` (`nameFa`, `nameEn`, `price`, `isPremium`, `icon`, `sku`) 
                VALUES (:nameFa, :nameEn, :price, :isPremium, :image, :sku)";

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
            $sql = 'UPDATE `Category` SET `nameFa`=:nameFa,`nameEn`=:nameEn,`price`=:price,`isPremium`=:isPremium,
              `sku`=:sku, `icon`=:image, `isPublish`= 0 WHERE `id` LIKE :catId';
        } else {
            $sql = 'UPDATE `Category` SET `nameFa`=:nameFa,`nameEn`=:nameEn,`price`=:price,`isPremium`=:isPremium,
              `sku`=:sku, `isPublish`= 0 WHERE `id` LIKE :catId';
        }
        $this->db->update($sql, $postData);

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
        } else {
            echo '1';
        }
    }
}