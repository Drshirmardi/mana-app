<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 5/30/20
 * Time: 10:49 AM
 */

class PsychotypePainController
{

    private $db;

    /**
     * PsychotypePainsController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }


    //---------------FOR PANEL---------------

    public function showPainsOfCategory($catId)
    {
        $sql = "SELECT * FROM `PsychoPains` WHERE `pId` LIKE :pId";
        $data = array('pId' => $catId);
        return $this->db->query($sql, $data);
    }

    public function findById($painId)
    {
        $sql = "SELECT * FROM `PsychoPains` WHERE `id` LIKE :id";
        $data = array('id' => $painId);
        return $this->db->first($sql, $data);
    }

    public function insertNewPain()
    {
        $postData = json_decode($_POST['data'], true);
        $catId = $postData['catId'];
        $titleFa = $postData['titleFa'];
        $titleEn = $postData['titleEn'];
        $signsFa = stringToJsonArray($postData['signsFa']);
        $signsEn = stringToJsonArray($postData['signsEn']);
        $treatment = json_encode($postData['treatment']);

        $sql = "INSERT INTO `PsychoPains` (`pId`,`titleFa`,`titleEn`,`signsFa`,`signsEn`,`treatment`)
                VALUES (:catId ,:titleFa ,:titleEn ,:signsFa ,:signsEn ,:treatment)";
        $data = array(
            'catId'=>$catId,
            'titleFa' => $titleFa,
            'titleEn' => $titleEn,
            'signsFa' => $signsFa,
            'signsEn' => $signsEn,
            'treatment' => $treatment
        );
        $this->db->insert($sql, $data);

        if (mysqli_error($this->db->getConnection()))
            echo mysqli_error($this->db->getConnection());
        else
            echo '1';
    }

    public function returnTreatment()
    {
        $postData = $_POST['data'];
        $sql = "SELECT `treatment` FROM `PsychoPains` WHERE `id` LIKE :id";
        $data = array('id' => $postData);
        $res = $this->db->first($sql, $data);
        customEcho($res['treatment']);
    }

    public function updatePain()
    {
        $postData = $_POST['data'];
        $id = json_decode($_POST['painId'], true);
        $titleFa = $postData['titleFa'];
        $titleEn = $postData['titleEn'];
        $signsFa = stringToJsonArray($postData['signsFa']);
        $signsEn = stringToJsonArray($postData['signsEn']);
        $treatment = json_encode($postData['treatment']);

        $sql = "UPDATE `PsychoPains` SET `titleFa`=:titleFa,`titleEn`=:titleEn,
                         `signsFa`=:signsFa,`signsEn`=:signsEn,`treatment`=:treatment WHERE `id` LIKE :id";
        $data = array(
            'id' => $id,
            'titleFa' => $titleFa,
            'titleEn' => $titleEn,
            'signsFa' => $signsFa,
            'signsEn' => $signsEn,
            'treatment' => $treatment
        );
        $this->db->update($sql, $data);

        if (mysqli_error($this->db->getConnection()))
            echo mysqli_error($this->db->getConnection());
        else
            echo '1';

    }

    public function deletePain()
    {
        $postData = $_POST['data'];
        $sql = "DELETE FROM `PsychoPains` WHERE `id` LIKE :id";
        $data = array('id' => $postData);
        $this->db->delete($sql, $data);

        if (mysqli_error($this->db->getConnection()))
            echo mysqli_error($this->db->getConnection());
        else
            echo '1';

    }
}