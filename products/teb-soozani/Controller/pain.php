<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 4/19/20
 * Time: 12:02 PM
 */

class PainController
{
    private $db;

    /**
     * PainController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }

    public function showPainsOfCategory($type = null)
    {
        if ($type == null) {
            $data = json_decode(base64_decode($_REQUEST['data']), true);
            $catId = $data['catId'];
        } else {
            $catId = $type;
        }
        if ($type == null)
            $sql = "SELECT * FROM `Pain` WHERE `catId` LIKE :catId AND `isPublish` LIKE 1";
        else
            $sql = "SELECT * FROM `Pain` WHERE `catId` LIKE :catId";
        $extra = array(
            'catId' => $catId
        );
        $response = $this->db->query($sql, $extra);

//        for ($i = 0; $i < count($response); $i++) {
//            $imagesUrl = json_decode($response[$i]['imagesUrl'], 1);
//            $imagesTitle = json_decode($response[$i]['imagesTitle'], 1);
//
//
//            if (is_array($imagesUrl)) {
//                for ($j = 0; $j < count($imagesUrl); $j++) {
//                    if (isset($imagesTitle[$j]) && isset($imagesUrl[$j])) {
//                        $response[$i]['imageInfo'][$j]['title'] = $imagesTitle[$j];
//                        $response[$i]['imageInfo'][$j]['url'] = $imagesUrl[$j];
//                    }
//                }
//                unset($response[$i]['imagesUrl']);
//                unset($response[$i]['imagesTitle']);
//            }
//        }

        if ($type == null)
            customEcho($response);
        else
            return $response;
    }


    public function returnAll()
    {
        $sql = "SELECT * FROM `Pain` WHERE `isPublish` LIKE 1";
        $response = $this->db->query($sql, array());

//        for ($i = 0; $i < count($response); $i++) {
//            $imagesUrl = json_decode($response[$i]['imagesUrl'], 1);
//            $imagesTitle = json_decode($response[$i]['imagesTitle'], 1);
//
//
//            for ($j = 0; $j < count($imagesUrl); $j++) {
//                $response[$i]['imageInfo'][$j]['title'] = $imagesTitle[$j];
//                $response[$i]['imageInfo'][$j]['url'] = $imagesUrl[$j];
//            }
//            unset($response[$i]['imagesUrl']);
//            unset($response[$i]['imagesTitle']);
//        }

        return $response;
    }

    public function insertNewPain()
    {
        $postData = $_POST['data'];

        $sql = "INSERT INTO `Pain` 
                (`catId`, `titleFa`,`titleEn`,`treatmentFa`,`treatmentEn`, `treatment`,`descriptionFa`,`descriptionEn`) 
                VALUES (:catId, :titleFa, :titleEn, :treatmentFa, :treatmentEn, :treatment, :descriptionFa, :descriptionEn)";

        $res = $this->db->insert($sql, $postData);

        if ($res) {
            echo 'با موفقیت ذخیره شد';
        } else {
            echo "خطایی رخ داده :\n" . mysqli_error($this->db->getConnection());
        }
    }

    public function uploadImages()
    {
        $response = array();

        /* Getting file name */
        foreach ($_FILES as $filename) {

            /* Location */
            $location = "upload/" . $filename['name'];
            $uploadOk = 1;
            $imageFileType = pathinfo($location, PATHINFO_EXTENSION);

            /* Valid Extensions */
            $valid_extensions = array("jpg", "jpeg", "png");
            /* Check file extension */
            if (!in_array(strtolower($imageFileType), $valid_extensions)) {
                $uploadOk = 0;
            }

            if ($uploadOk == 0) {
                array_push($response, '0');
            } else {
                /* Upload file */
                if (move_uploaded_file($filename['tmp_name'], $location)) {
                    array_push($response, "https://mana-app.ir/products/teb-soozani/" . $location);
                } else {
                    array_push($response, '0');
                }
            }

        }
        customEcho($response);
    }

    public function deletePain()
    {
        $id = $_POST['data'];
        $sql = "DELETE FROM `Pain` WHERE `id` LIKE :id";
        $data = array('id' => $id);
        $this->db->delete($sql, $data);

        if (mysqli_error($this->db->getConnection())) {
            echo mysqli_error($this->db->getConnection());
        } else {
            echo 'با موفقیت حذف شد';
        }
    }

    public function findById($painId)
    {
        $sql = 'SELECT * FROM `Pain` WHERE `id` LIKE :id';
        $data = array('id' => $painId);
        return $this->db->first($sql, $data);
    }

    function updatePain()
    {
        $postData = $_POST['data'];
        $painId = $_POST['painId'];

        $sql = "UPDATE `Pain` SET `titleFa`=:titleFa,`titleEn`=:titleEn,`descriptionFa`=:descriptionFa,
                  `descriptionEn`=:descriptionEn,`treatmentFa`=:treatmentFa,`treatmentEn`=:treatmentEn, 
                  `treatment`=:treatment, `isPublish`=0 WHERE `id` LIKE :painId";

        $postData['painId'] = $painId;
        $this->db->update($sql, $postData);

        if (!mysqli_error($this->db->getConnection())) {
            echo 'با موفقیت به روزرسانی شد';
//            $this->setUnpublishCategory($painId);
        } else {
            echo "خطایی رخ داده :\n" . mysqli_error($this->db->getConnection());
        }
    }

    private function setUnpublishCategory($painId)
    {
        $sql = "SELECT `catId` FROM `Pain` WHERE `id` LIKE :painId";
        $data = array('painId' => $painId);
        $catId = $this->db->first($sql, $data)['catId'];

        if (mysqli_error($this->db->getConnection())) {
            echo "خطایی رخ داده :\n" . mysqli_error($this->db->getConnection());
            exit();
        }

        $sql = "UPDATE `Category` SET `isPublish`=0 WHERE `id` LIKE :catId";
        $data = array('catId' => $catId);
        $this->db->update($sql, $data);

        if (mysqli_error($this->db->getConnection())) {
            echo "خطایی رخ داده :\n" . mysqli_error($this->db->getConnection());
        } else {
            echo 'با موفقیت به روزرسانی شد';
        }
    }


    public function returnTreatment()
    {
        $postData = $_POST['data'];
        $sql = "SELECT `treatment` FROM `Pain` WHERE `id` LIKE :id";
        $data = array('id' => $postData);
        $res = $this->db->first($sql, $data);
        customEcho($res['treatment']);
    }
}