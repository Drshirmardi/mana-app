<?php

/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 5/22/20
 * Time: 12:40 AM
 */
class PsychoTypeController
{

    private $db;

    /**
     * PsychoTypeController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }

    //---------------WEB SERVICES---------------
    public function getAll()
    {
        $sql = "SELECT * FROM `Psychotype` WHERE `isPublish` LIKE 1";
        $response = $this->db->query($sql, array());

        customEcho($response);
    }


    //---------------FOR PANEL---------------
    public function returnAll()
    {
        $sql = "SELECT * FROM `Psychotype`";
        $response = $this->db->query($sql, array());

        return $response;
    }

    public function findById($catId)
    {
        $sql = "SELECT * FROM `Psychotype` WHERE `id` LIKE :id";
        $data = array('id' => $catId);
        return $this->db->first($sql, $data);
    }

    public function deletePsychotype()
    {
        $catId = $_POST['catId'];
        $sql = "DELETE FROM `Psychotype` WHERE `id` LIKE :id";
        $data = array('id' => $catId);
        $this->db->delete($sql, $data);

        if (mysqli_error($this->db->getConnection())) {
            echo mysqli_error($this->db->getConnection());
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

    public function insertNewCat()
    {
        $postData = json_decode($_POST['data'], true);

        $postData['subjectiveFa'] = stringToJsonArray($postData['subjectiveFa']);
        $postData['subjectiveEn'] = stringToJsonArray($postData['subjectiveEn']);
        $postData['objectiveFa'] = stringToJsonArray($postData['objectiveFa']);
        $postData['objectiveEn'] = stringToJsonArray($postData['objectiveEn']);

        $sql = "INSERT INTO `Psychotype` (`nameFa`, `nameEn`, `descriptionFa`, `descriptionEn`,
                          `subjectiveFa`, `subjectiveEn`, `objectiveFa`, `objectiveEn`,
                          `price`, `isPremium`, `icon`, `sku`) 
                VALUES (:nameFa, :nameEn, :descriptionFa, :descriptionEn,
                        :subjectiveFa, :subjectiveEn, :objectiveFa, :objectiveEn,
                        :price, :isPremium, :image, :sku)";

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

        $postData['subjectiveFa'] = stringToJsonArray($postData['subjectiveFa']);
        $postData['subjectiveEn'] = stringToJsonArray($postData['subjectiveEn']);
        $postData['objectiveFa'] = stringToJsonArray($postData['objectiveFa']);
        $postData['objectiveEn'] = stringToJsonArray($postData['objectiveEn']);

        if ($postData['image'] != '') {
            $sql = 'UPDATE `Psychotype` SET `nameFa`=:nameFa,`nameEn`=:nameEn,
                        `descriptionFa`=:descriptionFa, `descriptionEn`=:descriptionEn,
                        `subjectiveFa`=:subjectiveFa, `subjectiveEn`=:subjectiveEn,
                        `objectiveFa`=:objectiveFa, `objectiveEn`=:objectiveEn,  
                        `price`=:price,`isPremium`=:isPremium,
              `sku`=:sku, `icon`=:image, `isPublish`= 0 WHERE `id` LIKE :catId';
        } else {
            $sql = 'UPDATE `Psychotype` SET `nameFa`=:nameFa,`nameEn`=:nameEn,
                        `descriptionFa`=:descriptionFa, `descriptionEn`=:descriptionEn,
                        `subjectiveFa`=:subjectiveFa, `subjectiveEn`=:subjectiveEn,
                        `objectiveFa`=:objectiveFa, `objectiveEn`=:objectiveEn, 
                        `price`=:price,`isPremium`=:isPremium,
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