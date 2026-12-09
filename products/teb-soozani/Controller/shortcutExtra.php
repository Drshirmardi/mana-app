<?php


class ShortcutExtraController
{

    private $db;

    /**
     * ShortcutExtraController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }

    public function returnAll()
    {
        $sql = "SELECT * FROM `ShortcutExtra`";
        $response = $this->db->query($sql, array());

        return $response;
    }

    public function findById()
    {
        $id = $_POST['data'];
        $sql = "SELECT * FROM `ShortcutExtra` WHERE `id` LIKE :id";
        $data = array('id' => $id);
        $response = $this->db->first($sql, $data);

        customEcho($response);
    }

    public function insertNew()
    {
        $postData = json_decode($_POST['data'], true);
        $nameFa = $postData['nameFa'];
        $nameEn = $postData['nameEn'];
        $masterPoint = $postData['masterPoint'];
        $copplePoint = $postData['copplePoint'];
        $activing = $postData['activing'];
        $attachmentPoint = $postData['attachmentPoint'];

        $sql = "INSERT INTO `ShortcutExtra` 
                (`nameFa`, `nameEn`, `masterPoint`, `copplePoint`, `activing`, `attachmentPoint`, `isPublish`)
                VALUES 
                (:nameFa, :nameEn, :masterPoint, :copplePoint, :activing, :attachmentPoint, 0)";
        $data = array(
            'nameFa' => $nameFa,
            'nameEn' => $nameEn,
            'masterPoint' => json_encode($masterPoint),
            'copplePoint' => json_encode($copplePoint),
            'activing' => json_encode($activing),
            'attachmentPoint' => $attachmentPoint,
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
        $masterPoint = $postData['masterPoint'];
        $copplePoint = $postData['copplePoint'];
        $activing = $postData['activing'];
        $attachmentPoint = $postData['attachmentPoint'];

        $sql = "UPDATE `ShortcutExtra` 
                SET `nameFa` = :nameFa, `nameEn` = :nameEn, `masterPoint` = :masterPoint
                    , `copplePoint` = :copplePoint, `activing` = :activing,
                    `attachmentPoint` = :attachmentPoint, `isPublish` = 0 WHERE `id` LIKE :id";
        $data = array(
            'id' => $id,
            'nameFa' => $nameFa,
            'nameEn' => $nameEn,
            'masterPoint' => json_encode($masterPoint),
            'copplePoint' => json_encode($copplePoint),
            'activing' => json_encode($activing),
            'attachmentPoint' => $attachmentPoint,
        );
        $this->db->update($sql, $data);

        if (!mysqli_error($this->db->getConnection()))
            echo '1';
        else
            echo mysqli_error($this->db->getConnection());
    }

    public function findByTitle()
    {
        $title = $_POST['data'];

        $sql = "SELECT * FROM `ShortcutExtra` WHERE `nameFa` LIKE :title";
        $data = array('title' => $title);
        $response = $this->db->first($sql, $data);

        customEcho($response);
    }
}