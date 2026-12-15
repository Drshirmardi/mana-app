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

    public function assertPublishedContentMediaAvailable($content)
    {
        $ids = manaPublishedContentMediaIds($content);
        if (count($ids) === 0) return;
        $parameters = array();
        $placeholders = array();
        foreach ($ids as $index => $id) {
            $key = 'asset_' . $index . '_';
            $placeholders[] = ':' . $key;
            $parameters[$key] = $id;
        }
        $sql = 'SELECT id, fileName FROM MediaAssets WHERE id IN ('
            . implode(',', $placeholders) . ')';
        $assets = $this->db->query($sql, $parameters);
        global $config;
        $privateDirectory = isset($config['media']['private_dir'])
            ? $config['media']['private_dir'] : '';
        manaValidatePublishedContentMedia($ids, $assets ?: array(), $privateDirectory);
    }

    public function showAll()
    {
        require_once __DIR__ . '/../system/auth.php';
        require_once __DIR__ . '/../system/content_snapshot.php';

        $phone = authRequestPhone();
        $hasActivePlan = authPlanStatus($this->db->getConnection(), $phone) !== null;
        $snapshot = manaReadPublishedContentSnapshot();
        $response = $snapshot !== null
            ? $snapshot['content']
            : $this->buildPublishedContentSnapshot();
        if (isset($_GET['catalog']) && $_GET['catalog'] === '1') {
            foreach ($response['methods'] as &$method) {
                $method['isPremium'] = 1;
            }
            unset($method);
            $this->sendContent(authStripLegacyPurchaseFields(authRedactPremiumData($response)));
            return;
        }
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

        $response = $hasActivePlan ? authUnlockPremiumData($response) : authRedactPremiumData($response);
        if ($hasActivePlan) {
            $response['content_version'] = $snapshot !== null
                ? $snapshot['content_version']
                : manaContentVersion($response);
        }
        $this->sendContent(authStripLegacyPurchaseFields($response));
    }

    /** Build the public catalog tree once for the scheduled content snapshot. */
    public function buildPublishedContentSnapshot()
    {
        require_once './Controller/method.php';
        $methodController = new MethodController();
        $response = array('methods' => $methodController->getAllForClient());
        for ($i = 0; $i < count($response['methods']); $i++) {
            switch ((int) $response['methods'][$i]['id']) {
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
        return authStripLegacyPurchaseFields($response);
    }

    private function sendContent($response)
    {
        header('Content-Type: application/json; charset=utf-8');
        header('Cache-Control: private, no-store');
        $json = json_encode($response, JSON_UNESCAPED_UNICODE | JSON_INVALID_UTF8_SUBSTITUTE);
        if ($json === false) {
            http_response_code(500);
            error_log('Mana content JSON encoding failed: ' . json_last_error_msg());
            echo '{"status":"fail"}';
            return;
        }
        echo $json;
    }

    public function showMethod($params)
    {
        require_once __DIR__ . '/../system/auth.php';
        require_once './Controller/method.php';

        authRequestPhone();
        $methodId = isset($params[0]) ? filter_var($params[0], FILTER_VALIDATE_INT) : false;
        if ($methodId === false || $methodId < 1 || $methodId > 5) {
            http_response_code(404);
            customEcho(array('status' => 'fail', 'message' => 'content not found'));
            return;
        }

        $methodController = new MethodController();
        $method = null;
        foreach ($methodController->getAllForClient() as $item) {
            if ((int) $item['id'] === $methodId) {
                $method = $item;
                break;
            }
        }
        if ($method === null) {
            http_response_code(404);
            customEcho(array('status' => 'fail', 'message' => 'content not found'));
            return;
        }

        switch ($methodId) {
            case 1:
                $method['tangCats'] = $this->getTangData();
                break;
            case 2:
                $method['psychotypeCats'] = $this->getPsychotype();
                break;
            case 3:
                $method['diverjentPains'] = $this->getDiverjentData();
                break;
            case 4:
                $method['shortcutExtraPains'] = $this->getShortcutData();
                break;
            case 5:
                $method['disharmonyPains'] = $this->getDisharmonyData();
                break;
        }

        $response = array('methods' => array($method));
        $phone = authRequestPhone();
        // Reuse the connection already used to assemble this section. Home
        // refreshes five sections independently, so an extra connection per
        // section adds avoidable load to the shared PHP/MySQL host.
        $hasActivePlan = authPlanStatus($this->db->getConnection(), $phone) !== null;
        $response = $hasActivePlan
            ? authUnlockPremiumData($response)
            : authRedactPremiumData($response);
        $response = authStripLegacyPurchaseFields($response);
        customEcho($response);
    }

    public function getConf()
    {
        require_once __DIR__ . '/../system/payment_gateway.php';
        $response = $this->db->query('SELECT price, durationDays, enabled FROM AppPlan WHERE id = 1', array());
        if ($response) {
            $amountRial = manaPaymentPlanAmount($response[0]['price']);
            $unit = isset($GLOBALS['config']['payment']['plan_price_unit'])
                ? strtoupper($GLOBALS['config']['payment']['plan_price_unit'])
                : null;
            $response[0]['priceUnit'] = $unit;
            $response[0]['priceIrr'] = $amountRial;
            $response[0]['currency'] = 'IRR';
            $response[0]['checkoutEnabled'] = (int) $response[0]['enabled'] === 1
                && (int) $response[0]['durationDays'] >= 1
                && (int) $response[0]['durationDays'] <= 3650
                && $amountRial !== null && manaPaymentCheckoutEnabled();
        }
        customEcho($response);
    }

    public function changeSetting()
    {
        $data = $_POST['data'];
        $price = isset($data['price']) ? trim((string) $data['price']) : '';
        $duration = isset($data['durationDays']) ? filter_var($data['durationDays'], FILTER_VALIDATE_INT) : false;
        $enabled = isset($data['enabled']) && (string) $data['enabled'] === '1' ? 1 : 0;
        if (!preg_match('/^[0-9]{1,12}$/D', $price) || $duration === false || $duration < 1 || $duration > 3650) {
            http_response_code(400);
            echo '0';
            return;
        }
        $sql = 'UPDATE AppPlan SET price = :price, durationDays = :durationDays, enabled = :enabled WHERE id = 1';
        $this->db->update($sql, array('price' => $price, 'durationDays' => $duration, 'enabled' => $enabled));
        echo mysqli_error($this->db->getConnection()) ? '0' : '1';

    }

    private function getTangData()
    {
        $sql = "SELECT * FROM `Category` WHERE `isPublish` LIKE 1 ORDER BY `id`";
        $tangCats = $this->db->query($sql, array());
        $pains = $this->queryPublishedByValues(
            'Pain',
            'catId',
            array_column($tangCats, 'id')
        );

        $painsByCategory = array();
        foreach ($pains as $pain) {
            $painsByCategory[(string) $pain['catId']][] = $pain;
        }

        foreach ($tangCats as $i => $category) {
            $categoryPains = isset($painsByCategory[(string) $category['id']])
                ? $painsByCategory[(string) $category['id']]
                : array();
            foreach ($categoryPains as $j => $pain) {
                $categoryPains[$j]['treatment'] = $this->decodeTreatmentList($pain['treatment']);
            }
            $tangCats[$i]['tangPains'] = $categoryPains;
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
        $sql = "SELECT * FROM `Psychotype` WHERE `isPublish` LIKE 1 ORDER BY `id`";
        $psychoTypes = $this->db->query($sql, array());
        $pains = $this->queryPublishedByValues(
            'PsychoPains',
            'pId',
            array_column($psychoTypes, 'id')
        );
        $painsByType = array();
        foreach ($pains as $pain) {
            $painsByType[(string) $pain['pId']][] = $pain;
        }

        foreach ($psychoTypes as $i => $type) {
            $psychoTypes[$i]['subjectiveFa'] = json_decode($type['subjectiveFa'], true);
            $psychoTypes[$i]['subjectiveEn'] = json_decode($type['subjectiveEn'], true);
            $psychoTypes[$i]['objectiveFa'] = json_decode($type['objectiveFa'], true);
            $psychoTypes[$i]['objectiveEn'] = json_decode($type['objectiveEn'], true);

            $typePains = isset($painsByType[(string) $type['id']])
                ? $painsByType[(string) $type['id']]
                : array();
            foreach ($typePains as $j => $pain) {
                $typePains[$j]['signsFa'] = json_decode($pain['signsFa'], true);
                $typePains[$j]['signsEn'] = json_decode($pain['signsEn'], true);
                $typePains[$j]['treatment'] = $this->decodeTreatmentList($pain['treatment']);
            }
            $psychoTypes[$i]['psychoPains'] = $typePains;
        }

        return $psychoTypes;
    }

    private function getDiverjentData()
    {
        $sql = "SELECT * FROM `DiverjentPains` WHERE `isPublish` LIKE 1 ORDER BY `id`";
        $diverjentPains = $this->db->query($sql, array());
        $details = $this->queryPublishedByValues(
            'Diverjent',
            'name',
            array_column($diverjentPains, 'diverjentId')
        );
        $detailsByName = array();
        foreach ($details as $detail) {
            $key = (string) $detail['name'];
            if (!isset($detailsByName[$key])) $detailsByName[$key] = $detail;
        }

        foreach ($diverjentPains as $i => $item) {
            $key = (string) $item['diverjentId'];
            if (!isset($detailsByName[$key])) {
                $diverjentPains[$i]['diverjentDetails'] = null;
                continue;
            }
            $diverjentDetails = $detailsByName[$key];
            foreach (array('accessPoint', 'focusPoint', 'returnPoint') as $field) {
                $diverjentDetails[$field] = $this->decodeTreatmentList($diverjentDetails[$field]);
            }

            $diverjentPains[$i]['diverjentDetails'] = $diverjentDetails;
        }
        return $diverjentPains;
    }

    private function getShortcutData()
    {
        $sql = "SELECT * FROM `ShortcutPains` WHERE `isPublish` LIKE 1 ORDER BY `id`";
        $shortcutPains = $this->db->query($sql, array());
        $details = $this->queryPublishedByValues(
            'ShortcutExtra',
            'id',
            array_column($shortcutPains, 'sId')
        );
        $detailsById = array();
        foreach ($details as $detail) {
            $key = (string) $detail['id'];
            if (!isset($detailsById[$key])) $detailsById[$key] = $detail;
        }

        foreach ($shortcutPains as $i => $item) {
            $key = (string) $item['sId'];
            if (!isset($detailsById[$key])) {
                $shortcutPains[$i]['shortcutDetails'] = null;
                continue;
            }
            $shortcutDetails = $detailsById[$key];

            foreach (array('masterPoint', 'copplePoint', 'activing') as $field) {
                $point = json_decode($shortcutDetails[$field] ?? '', true);
                if (is_array($point)) {
                    $point['imageUrls'] = $this->decodeImageUrls($point['imageUrls'] ?? null);
                }
                $shortcutDetails[$field] = is_array($point) ? $point : null;
            }
            $shortcutDetails['attachmentPoint'] = $this->decodeTreatmentList($shortcutDetails['attachmentPoint']);

            $shortcutPains[$i]['shortcutDetails'] = $shortcutDetails;
        }
        return $shortcutPains;
    }

    private function getDisharmonyData()
    {
        //find pains
        $sql = "SELECT * FROM `Disharmony` WHERE `isPublish` LIKE 1 ORDER BY `id`";
        $disharmonies = $this->db->query($sql, array());

        for ($i = 0; $i < count($disharmonies); $i++) {
            $item = $disharmonies[$i];

            $disharmonies[$i]['publicSignsFa'] = json_decode($item['publicSignsFa'], true);
            $disharmonies[$i]['publicSignsEn'] = json_decode($item['publicSignsEn'], true);
            $disharmonies[$i]['specificSignsFa'] = json_decode($item['specificSignsFa'], true);
            $disharmonies[$i]['specificSignsEn'] = json_decode($item['specificSignsEn'], true);

            $disharmonies[$i]['treatment'] = $this->decodeTreatmentList($item['treatment']);
        }

        return $disharmonies;
    }

    private function decodeTreatmentList($value)
    {
        $items = is_string($value) ? json_decode($value, true) : $value;
        $result = array();
        foreach (is_array($items) ? $items : array() as $item) {
            if (!is_array($item)) continue;
            $item['imageUrls'] = $this->decodeImageUrls($item['imageUrls'] ?? null);
            $result[] = $item;
        }
        return $result;
    }

    private function decodeImageUrls($value)
    {
        $urls = is_string($value) ? json_decode($value, true) : $value;
        return is_array($urls) ? array_values(array_filter($urls, 'is_string')) : array();
    }

    /**
     * Fetches related rows in one query instead of issuing one query per item.
     * Table and column names are supplied only by the fixed call sites above;
     * values still pass through the database wrapper's escaping.
     */
    private function queryPublishedByValues($table, $column, $values)
    {
        $values = array_values(array_unique(array_filter($values, function ($value) {
            return $value !== null && $value !== '';
        }), SORT_REGULAR));
        if (count($values) === 0) return array();

        $parameters = array();
        $placeholders = array();
        foreach ($values as $index => $value) {
            $name = sprintf('relatedValue%06d', $index);
            $placeholders[] = ':' . $name;
            $parameters[$name] = $value;
        }

        $sql = 'SELECT * FROM `' . $table . '` WHERE `' . $column . '` IN ('
            . implode(', ', $placeholders) . ') AND `isPublish` LIKE 1 ORDER BY `id`';
        return $this->db->query($sql, $parameters);
    }
}
