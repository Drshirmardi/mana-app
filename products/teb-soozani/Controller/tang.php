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
        require_once __DIR__ . '/../system/auth.php';
        $sql = 'SELECT * FROM `Category` WHERE `isPublish` LIKE 1';
        $response = $this->db->query($sql);
        $phone = authRequestPhone();
        $hasActivePlan = authPlanStatus($this->db->getConnection(), $phone) !== null;
        $response = $hasActivePlan
            ? authUnlockPremiumData($response)
            : authRedactPremiumData($response);
        $response = authStripLegacyPurchaseFields($response);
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
        echo isset($_FILES['file']) && ($url = mediaStoreUpload($_FILES['file'])) ? $url : 0;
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
