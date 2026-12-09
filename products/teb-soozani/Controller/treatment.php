<?php

/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 5/26/20
 * Time: 11:45 AM
 */
class TreatmentController
{

    private $db;

    /**
     * TreatmentController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }

    public function saveNew()
    {
        $postData = $_POST['data'];

        $sql = "INSERT INTO `Treatment` (`title`, `imageUrls`) VALUES (:title, :imageUrls)";
        $data = array(
            'title' => $postData['title'],
            'imageUrls' => $postData['imageUrls'],
        );
        $this->db->insert($sql, $data);

        if (mysqli_error($this->db->getConnection())) {
            echo mysqli_error($this->db->getConnection());
        } else {
            echo 1;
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

    public function returnAll()
    {
        $sql = "SELECT * FROM `Treatment`";
        $response = $this->db->query($sql, array());
        return $response;
    }

    function update()
    {
        $postData = $_POST['data'];
        $sql = "UPDATE `Treatment` SET `imageUrls`=:imageUrls, `title`=:title WHERE `id` LIKE :id";
        $data = array(
            'id' => $postData['id'],
            'title' => $postData['title'],
            'imageUrls' => $postData['imageUrls']
        );
        $this->db->update($sql, $data);

        if (mysqli_error($this->db->getConnection())) {
            echo mysqli_error($this->db->getConnection());
        } else {
            echo '1';
        }
    }

    function findByTitle()
    {
        $postData = $_POST['data'];
        $sql = "SELECT * FROM `Treatment` WHERE `title` LIKE :title";
        $data = array('title' => $postData);

        customEcho($this->db->first($sql, $data));
    }
}