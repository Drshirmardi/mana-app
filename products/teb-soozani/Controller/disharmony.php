<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 6/21/20
 * Time: 11:21 PM
 */

class DisharmonyController
{
    private $db;

    /**
     * DisharmonyController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }


    //-------------FOR PANEL------------------
    public function returnAll()
    {
        $sql = "SELECT * FROM `Disharmony`";
        $response = $this->db->query($sql, array());

        return $response;
    }

    public function findById($painId)
    {
        $sql = "SELECT * FROM `Disharmony` WHERE `id` LIKE :painId";
        $data = array('painId' => $painId);
        $response = $this->db->first($sql, $data);

        return $response;
    }

    public function insertNewPain()
    {
        $postData = json_decode($_POST['data'], true);
        $nameFa = $postData['nameFa'];
        $nameEn = $postData['nameEn'];
        $specificSignsFa = stringToJsonArray($postData['specificSignsFa']);
        $specificSignsEn = stringToJsonArray($postData['specificSignsEn']);
        $publicSignsFa = stringToJsonArray($postData['publicSignsFa']);
        $publicSignsEn = stringToJsonArray($postData['publicSignsEn']);
        $treatment = json_encode($postData['treatment']);

        $sql = "INSERT INTO `Disharmony`
                (`nameFa`, `nameEn`, `publicSignsFa`, `publicSignsEn`, `specificSignsFa`, `specificSignsEn`, `treatment`)
                VALUES
                (:nameFa,:nameEn,:specificSignsFa,:specificSignsEn,:publicSignsFa,:publicSignsEn,:treatment)";
        $data = array(
            'nameFa' => $nameFa,
            'nameEn' => $nameEn,
            'specificSignsFa' => $specificSignsFa,
            'specificSignsEn' => $specificSignsEn,
            'publicSignsFa' => $publicSignsFa,
            'publicSignsEn' => $publicSignsEn,
            'treatment' => $treatment
        );
        $this->db->insert($sql, $data);


        if (!mysqli_error($this->db->getConnection()))
            echo '1';
        else
            echo mysqli_error($this->db->getConnection());
    }

    public function updatePain()
    {
        $postData = json_decode($_POST['data'], true);
        $id = $_POST['id'];
        $nameFa = $postData['nameFa'];
        $nameEn = $postData['nameEn'];
        $specificSignsFa = stringToJsonArray($postData['specificSignsFa']);
        $specificSignsEn = stringToJsonArray($postData['specificSignsEn']);
        $publicSignsFa = stringToJsonArray($postData['publicSignsFa']);
        $publicSignsEn = stringToJsonArray($postData['publicSignsEn']);
        $treatment = json_encode($postData['treatment']);

        $sql = "UPDATE `Disharmony` SET
                `nameFa` = :nameFa, `nameEn` = :nameEn, `publicSignsFa` = :publicSignsFa, 
                        `publicSignsEn` = :publicSignsEn, `specificSignsFa` = :specificSignsFa,
                        `specificSignsEn` = :specificSignsEn, `treatment` = :treatment WHERE `id` LIKE :id";
        $data = array(
            'id' => $id,
            'nameFa' => $nameFa,
            'nameEn' => $nameEn,
            'specificSignsFa' => $specificSignsFa,
            'specificSignsEn' => $specificSignsEn,
            'publicSignsFa' => $publicSignsFa,
            'publicSignsEn' => $publicSignsEn,
            'treatment' => $treatment
        );
        $this->db->update($sql, $data);


        if (!mysqli_error($this->db->getConnection()))
            echo '1';
        else
            echo mysqli_error($this->db->getConnection());
    }

    public function deletePain()
    {
        $postData = $_POST['data'];
        $sql = "DELETE FROM `Disharmony` WHERE `id` LIKE :id";
        $data = array('id' => $postData);
        $this->db->delete($sql, $data);

        if (mysqli_error($this->db->getConnection()))
            echo mysqli_error($this->db->getConnection());
        else
            echo '1';
    }

    public function returnTreatment()
    {
        $postData = $_POST['data'];
        $sql = "SELECT `treatment` FROM `Disharmony` WHERE `id` LIKE :id";
        $data = array('id' => $postData);
        $res = $this->db->first($sql, $data);
        customEcho($res['treatment']);
    }
}