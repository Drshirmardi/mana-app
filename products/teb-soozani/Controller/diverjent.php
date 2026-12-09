<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 6/4/20
 * Time: 12:59 PM
 */

class DiverjentController
{
    private $db;

    /**
     * DiverjentController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }


    //-------------------FOR PANEL-----------------
    public function returnAll()
    {
        $sql = "SELECT * FROM `Diverjent`";
        return $this->db->query($sql, array());
    }

    public function insertNew()
    {
        $postData = json_decode($_POST['data'], true);
        $name = $postData['diverjentName'];
        $sourceFa = $postData['sourceFa'];
        $sourceEn = $postData['sourceEn'];
        $accessPoint = json_encode($postData['accessPoints']);
        $focusPoint = json_encode($postData['focusPoints']);
        $returnPoint = json_encode($postData['returnPoints']);

        $sql = "INSERT INTO `Diverjent`
                (`name`, `sourceFa`, `sourceEn`, `accessPoint`, `focusPoint`, `returnPoint`)
                VALUES
                (:diverjentName,:sourceFa,:sourceEn,:accessPoint,:focusPoint,:returnPoint)";
        $data = array(
            "diverjentName" => $name,
            "sourceFa" => $sourceFa,
            "sourceEn" => $sourceEn,
            "accessPoint" => $accessPoint,
            "focusPoint" => $focusPoint,
            "returnPoint" => $returnPoint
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
        $name = $postData['diverjentName'];
        $sourceFa = $postData['sourceFa'];
        $sourceEn = $postData['sourceEn'];
        $focusPoint = json_encode($postData['focusPoints']);
        $returnPoint = json_encode($postData['returnPoints']);
        $accessPoint = json_encode($postData['accessPoints']);

        $sql = "UPDATE `Diverjent`
                SET `name`=:diverjentName, `sourceFa`=:sourceFa, `sourceEn`=:sourceEn, `focusPoint`=:focusPoint,
                    `returnPoint`=:returnPoint, `accessPoint`=:accessPoint WHERE `name` LIKE :id";
        $data = array(
            "id" => $id,
            "diverjentName" => $name,
            "sourceFa" => $sourceFa,
            "sourceEn" => $sourceEn,
            "focusPoint" => $focusPoint,
            "returnPoint" => $returnPoint,
            "accessPoint" => $accessPoint
        );

        $this->db->update($sql, $data);

        if (!mysqli_error($this->db->getConnection()))
            echo '1';
        else
            echo mysqli_error($this->db->getConnection());
    }

    public function findByName()
    {
        $diverjentName = $_POST['data'];
        $sql = "SELECT `accessPoint`,`returnPoint`,`focusPoint` FROM `Diverjent` WHERE `name` LIKE :diverjentName";
        $data = array('diverjentName' => $diverjentName);

        $response = $this->db->first($sql, $data);
        customEcho($response);
    }
}