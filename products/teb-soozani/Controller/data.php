<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 4/20/20
 * Time: 3:47 PM
 */

class DataController
{
    private $db;

    /**
     * DataController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }

    public function showAll()
    {
        require_once './Controller/tang.php';
        require_once './Controller/pain.php';
        require_once './Controller/method.php';

        $response = array();
        $methodController = new MethodController();
        $catController = new TangController();
        $painController = new PainController();

//        $response['category'] = $catController->returnAll();
//        $response['pains'] = $painController->returnAll();

        $response['methods'] = $methodController->getAllForClient();
        for ($i = 0; $i < count($response['methods']); $i++) {
            $item = $response['methods'][$i];

            switch ($item['id']) {
                case 1:
                    $response['methods'][$i]['tangCats'] = $this->getTangData();
                    break;

                case 2:
                    $response['methods'][$i]['psychotypeCats'] = $this->getPsychotype();
                    break;

                case 3:
                    $response['methods'][$i]['diverjentPains'] = $this->getDiverjentData();
                    break;

                case 4:
                    $response['methods'][$i]['shortcutExtraPains'] = $this->getShortcutData();
                    break;

                case 5:
                    $response['methods'][$i]['disharmonyPains'] = $this->getDisharmonyData();
                    break;
            }
        }

        customEcho($response);
    }

    public function getConf()
    {
        $sql = 'SELECT * FROM `BillingConf`';
        $response = $this->db->query($sql, array());

        customEcho($response);
    }

    public function changeSetting()
    {
        $data = $_POST['data'];

        $sql = 'SELECT * FROM `BillingConf`';
        $settings = $this->db->first($sql, array());

        if (is_array($settings)) {
            $sql = "UPDATE `BillingConf` SET `price`=:price , `sku`=:sku WHERE 1";
            $this->db->update($sql, $data);
        } else {
            $sql = 'INSERT INTO `BillingConf` (`price`, `sku`) VALUES (:price, :sku)';
            $this->db->insert($sql, $data);
        }

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
        } else {
            echo '1';
        }

    }

    private function getTangData()
    {
        //find tang categories
        $sql = "SELECT * FROM `Category` WHERE `isPublish` LIKE 1";
        $tangCats = $this->db->query($sql, array());

        //find pains of each category
        for ($i = 0; $i < count($tangCats); $i++) {
            $item = $tangCats[$i];

            $sql = "SELECT * FROM `Pain` WHERE `catId` LIKE :catId AND `isPublish` LIKE 1";
            $data = array("catId" => $item['id']);

            $pains = $this->db->query($sql, $data);

            for ($j = 0; $j < count($pains); $j++) {
                $pains[$j]['treatment'] = json_decode($pains[$j]['treatment'], true);

                $treatments = $pains[$j]['treatment'];
                for ($k = 0; $k < count($treatments); $k++) {
                    $pains[$j]['treatment'][$k]['imageUrls'] = json_decode($treatments[$k]['imageUrls']);
                }

            }
            $tangCats[$i]['tangPains'] = $pains;
        }
//        for ($i = 0; $i < count($tangCats); $i++) {
//            $item = $tangCats[$i];
//
//            $sql = "SELECT * FROM `Pain` WHERE `catId` LIKE :catId AND `isPublish` LIKE 1";
//            $data = array("catId" => $item['id']);
//            $pains = $this->db->query($sql, $data);
//
//            for ($j = 0; $j < count($pains); $j++) {
//                $pains[$j]['imagesUrl'] = json_decode($pains[$j]['imagesUrl'], true);
//                $pains[$j]['imagesTitle'] = json_decode($pains[$j]['imagesTitle'], true);
//            }
//
//            $tangCats[$i]['tangPains'] = $pains;
//        }

        return $tangCats;
    }

    private function getPsychotype()
    {
        //find psychotype categories
        $sql = "SELECT * FROM `Psychotype` WHERE `isPublish` LIKE 1";
        $psychoTypes = $this->db->query($sql, array());

        //find pains of each category
        for ($i = 0; $i < count($psychoTypes); $i++) {
            $item = $psychoTypes[$i];

            $psychoTypes[$i]['subjectiveFa'] = json_decode($psychoTypes[$i]['subjectiveFa'], true);
            $psychoTypes[$i]['subjectiveEn'] = json_decode($psychoTypes[$i]['subjectiveEn'], true);
            $psychoTypes[$i]['objectiveFa'] = json_decode($psychoTypes[$i]['objectiveFa'], true);
            $psychoTypes[$i]['objectiveEn'] = json_decode($psychoTypes[$i]['objectiveEn'], true);

            $sql = "SELECT * FROM `PsychoPains` WHERE `pId` LIKE :pId AND `isPublish` LIKE 1";
            $data = array("pId" => $item['id']);

            $pains = $this->db->query($sql, $data);

            for ($j = 0; $j < count($pains); $j++) {
                $pains[$j]['signsFa'] = json_decode($pains[$j]['signsFa'], true);
                $pains[$j]['signsEn'] = json_decode($pains[$j]['signsEn'], true);
                $pains[$j]['treatment'] = json_decode($pains[$j]['treatment'], true);

                $treatments = $pains[$j]['treatment'];
                for ($k = 0; $k < count($treatments); $k++) {
                    $pains[$j]['treatment'][$k]['imageUrls'] = json_decode($treatments[$k]['imageUrls']);
                }


            }
            $psychoTypes[$i]['psychoPains'] = $pains;
        }

        return $psychoTypes;
    }

    private function getDiverjentData()
    {
        //find diverjent pains
        $sql = "SELECT * FROM `DiverjentPains` WHERE `isPublish` LIKE 1";
        $diverjentPains = $this->db->query($sql, array());

        //find pains of each category
        for ($i = 0; $i < count($diverjentPains); $i++) {
            $item = $diverjentPains[$i];

            $sql = "SELECT * FROM `Diverjent` WHERE `name` LIKE :diverjnetName AND `isPublish` LIKE 1";
            $data = array("diverjnetName" => $item['diverjentId']);
            $diverjentDetails = $this->db->first($sql, $data);

            $diverjentDetails['accessPoint'] = json_decode($diverjentDetails['accessPoint']);
            $diverjentDetails['focusPoint'] = json_decode($diverjentDetails['focusPoint']);
            $diverjentDetails['returnPoint'] = json_decode($diverjentDetails['returnPoint']);

            if (count($diverjentDetails['accessPoint']) > 0) {
                for ($j = 0; $j < count($diverjentDetails['accessPoint']); $j++) {
                    $treatment = json_decode(json_encode($diverjentDetails['accessPoint'][$j]), true);

                    $diverjentDetails['accessPoint'][$j] = json_decode(json_encode($diverjentDetails['accessPoint'][$j]), true);
                    $diverjentDetails['accessPoint'][$j]['imageUrls'] = json_decode($treatment['imageUrls'], true);
                }
            }

            if (count($diverjentDetails['returnPoint']) > 0) {
                for ($j = 0; $j < count($diverjentDetails['returnPoint']); $j++) {
                    $treatment = json_decode(json_encode($diverjentDetails['returnPoint'][$j]), true);

                    $diverjentDetails['returnPoint'][$j] = json_decode(json_encode($diverjentDetails['returnPoint'][$j]), true);
                    $diverjentDetails['returnPoint'][$j]['imageUrls'] = json_decode($treatment['imageUrls'], true);
                }
            }

            if (count($diverjentDetails['focusPoint']) > 0) {
                for ($j = 0; $j < count($diverjentDetails['focusPoint']); $j++) {
                    $treatment = json_decode(json_encode($diverjentDetails['focusPoint'][$j]), true);

                    $diverjentDetails['focusPoint'][$j] = json_decode(json_encode($diverjentDetails['focusPoint'][$j]), true);
                    $diverjentDetails['focusPoint'][$j]['imageUrls'] = json_decode($treatment['imageUrls'], true);
                }
            }

            $diverjentPains[$i]['diverjentDetails'] = $diverjentDetails;
        }
        return $diverjentPains;
    }

    private function getShortcutData()
    {
        //find shortcut pains
        $sql = "SELECT * FROM `ShortcutPains` WHERE `isPublish` LIKE 1";
        $shortcutPains = $this->db->query($sql, array());

        //find pains of each category
        for ($i = 0; $i < count($shortcutPains); $i++) {
            $item = $shortcutPains[$i];

            $sql = "SELECT * FROM `ShortcutExtra` WHERE `id` LIKE :sId AND `isPublish` LIKE 1";
            $data = array("sId" => $item['sId']);
            $shortcutDetails = $this->db->first($sql, $data);

            $shortcutDetails['masterPoint'] = json_decode($shortcutDetails['masterPoint'], true);
            $shortcutDetails['copplePoint'] = json_decode($shortcutDetails['copplePoint'], true);
            $shortcutDetails['activing'] = json_decode($shortcutDetails['activing'], true);
            $shortcutDetails['attachmentPoint'] = json_decode($shortcutDetails['attachmentPoint']);

            if (count(json_decode($shortcutDetails['masterPoint']['imageUrls'])) > 0) {
                $shortcutDetails['masterPoint']['imageUrls'] = json_decode($shortcutDetails['masterPoint']['imageUrls'], true);
            }

            if (count(json_decode($shortcutDetails['copplePoint']['imageUrls'])) > 0) {
                $shortcutDetails['copplePoint']['imageUrls'] = json_decode($shortcutDetails['copplePoint']['imageUrls'], true);
            }

            if (count(json_decode($shortcutDetails['activing']['imageUrls'])) > 0) {
                $shortcutDetails['activing']['imageUrls'] = json_decode($shortcutDetails['activing']['imageUrls'], true);
            }

            if (count($shortcutDetails['attachmentPoint']) > 0) {
                for ($j = 0; $j < count($shortcutDetails['attachmentPoint']); $j++) {
                    $treatment = json_decode(json_encode($shortcutDetails['attachmentPoint'][$j]), true);

                    $shortcutDetails['attachmentPoint'][$j] = json_decode(json_encode($shortcutDetails['attachmentPoint'][$j]), true);
                    $shortcutDetails['attachmentPoint'][$j]['imageUrls'] = json_decode($treatment['imageUrls'], true);
                }
            }

            $shortcutPains[$i]['shortcutDetails'] = $shortcutDetails;
        }
        return $shortcutPains;
    }

    private function getDisharmonyData()
    {
        //find pains
        $sql = "SELECT * FROM `Disharmony` WHERE `isPublish` LIKE 1";
        $disharmonies = $this->db->query($sql, array());

        for ($i = 0; $i < count($disharmonies); $i++) {
            $item = $disharmonies[$i];

            $disharmonies[$i]['publicSignsFa'] = json_decode($item['publicSignsFa'], true);
            $disharmonies[$i]['publicSignsEn'] = json_decode($item['publicSignsEn'], true);
            $disharmonies[$i]['specificSignsFa'] = json_decode($item['specificSignsFa'], true);
            $disharmonies[$i]['specificSignsEn'] = json_decode($item['specificSignsEn'], true);

            $disharmonies[$i]['treatment'] = json_decode($disharmonies[$i]['treatment'], true);
            for ($j = 0; $j < count(json_decode($item['treatment'], true)); $j++) {
                $images = json_decode($item['treatment'], true)[$j]['imageUrls'];

                $images = json_decode($images, true);
                $disharmonies[$i]['treatment'][$j]['imageUrls'] = $images;
            }
        }

        return $disharmonies;
    }
}