<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 4/21/20
 * Time: 3:00 PM
 */
require_once './system/loader.php';
if (!isset($_SESSION['isLoggedIn'])) {
    header('Location: ../admin-panel/loginForm');
}
if (!isset($_GET['type']))
    exit();
if ($_GET['type'] == 'view' && !isset($_GET['painId']))
    exit();

$type = $_GET['type'];
$painId = '';
$catId = '';

$titleFa = '';
$titleEn = '';
$publicSignsFa = '';
$publicSignsEn = '';
$specificSignsEn = '';
$specificSignsFa = '';
$treatments = array();
$painTreatments = '[]';

if ($type == 'view') {
    $painId = $_GET['painId'];

    require_once './Controller/disharmony.php';
    $disharmonyPainController = new DisharmonyController();
    $pain = $disharmonyPainController->findById($painId);

    $titleFa = $pain['nameFa'];
    $titleEn = $pain['nameEn'];
    $treatment = $pain['treatment'];
    $publicSignsFa = jsonArrayToString($pain['publicSignsFa']);
    $publicSignsEn = jsonArrayToString($pain['publicSignsEn']);
    $specificSignsFa = jsonArrayToString($pain['specificSignsFa']);
    $specificSignsEn = jsonArrayToString($pain['specificSignsEn']);
    $painTreatments = $pain['treatment'];
}


require_once './Controller/treatment.php';
$treatController = new TreatmentController();
$treatments = $treatController->returnAll();

?>

<html>
<head>
  <meta http-equiv="X-UA-Compatible" content="IE=Edge">
  <meta charset="UTF-8">
  <meta name="viewport"
        content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0">
  <meta http-equiv="X-UA-Compatible" content="ie=edge">
  <link href="../css/bootstrap.css" rel="stylesheet">
  <link href="../css/main-style.css" rel="stylesheet">
  <link href="../css/tang-pain-details-style.css" rel="stylesheet">
  <link href="../css/psycho-pain-details-style.css" rel="stylesheet">
  <link href="../css/disharmony-pain-details-style.css" rel="stylesheet">
  <script src="../js/jquery-3.4.1.js"></script>
  <script src="../js/bootstrap.js"></script>
  <script src="../js/main-script.js"></script>
  <script src="../js/disharmony-pain-details-script.js"></script>
  <title>جزئیات دیس هارمونی</title>
</head>
<body onload="loadTreatments('<?= $type ?>', '<?= $painId ?>'); ">

<div id="div-dash-container">

  <div id="div-dash-header">
    <button onclick="doBack()" class="btn-back">بازگشت</button>
    <label id="lbl-header-title">جزئیات آیتم</label>

    <button class="btn-save" id="btn-save"
            onclick="saveNew('<?= $type ?>', '<?= $painId ?>')"></button>
    <button class="btn-delete" onclick="deletePain(<?= $painId ?>)"></button>
  </div>

  <div id="progressContainer">
    <div id="progress"></div>
  </div>

  <div id="div-container-details" style="height: auto;">

    <div class="col-md-4 div-third1" style="margin: 16px 8px 0 8px; direction: ltr">
      <div class="input-container" style="margin-top: 16px">
        <label for="edtPublicSignsEn">Public Signs (En)</label>
        <textarea id="edtPublicSignsEn"><?= $publicSignsEn ?></textarea>
      </div>

      <div class="input-container" style="margin-top: 16px">
        <label for="edtSpecificSignsEn">Specific Signs (En)</label>
        <textarea id="edtSpecificSignsEn"><?= $specificSignsEn ?></textarea>
      </div>
    </div>

    <div class="col-md-4 div-third1" style="margin: 16px 8px 8px 8px">

      <div class="input-container" style="margin-top: 16px">
        <label for="edtPublicSignsFa">علائم عمومی (فارسی)</label>
        <textarea id="edtPublicSignsFa"><?= $publicSignsFa ?></textarea>
      </div>

      <div class="input-container" style="margin-top: 16px">
        <label for="edtSpecificSignsFa">علائم اختصاصی (فارسی)</label>
        <textarea id="edtSpecificSignsFa"><?= $specificSignsFa ?></textarea>
      </div>
    </div>

    <div id="container" class="col-md-3 div-third1" style="box-shadow: none; margin-top: 24px">
      <div class="input-container">
        <label for="edtTitleFa">عنوان فارسی</label>
        <input type="text" class="input-name" id="edtTitleFa" value="<?= $titleFa ?>" style="margin-right: 16px">
        <br>
        <br>
        <label for="edtTitleEn">English name</label>
        <input type="text" class="input-name" id="edtTitleEn" value="<?= $titleEn ?>">
      </div>

      <div class="input-container" style="margin-top: 16px">
        <label for="selectImage">درمان</label>

        <select name="" id="selectImage" class="img-selector">
            <?
            foreach ($treatments as $treatment) { ?>
              <option><?= $treatment['title'] ?></option>
            <? } ?>
        </select>

        <button type="submit" id="btnAdd" onclick="addTreatment()">افزودن</button>

        <ul id="ulTreatment">
            <? for ($i = 0; $i < count(json_decode($painTreatments, true)); $i++) {
                $treatment = json_decode($painTreatments, true)[$i];
                $image = json_decode($treatment['imageUrls'], true); ?>
              <li id="item<?= $i ?>" style="direction: rtl">
                <p><?= $treatment['title'] ?></p>
                <div style="position:relative;">
                  <img class="img-treatment-item" id="itemImg0" src="<?= str_replace(' ', '%20', $image[0]) ?>">
                  <img class="img-treatment-item" id="itemImg1" src="<?= str_replace(' ', '%20', $image[1]) ?>">
                  <img class="img-treatment-item" id="itemImg2" src="<?= str_replace(' ', '%20', $image[2]) ?>">
                  <br><br>
                  <button class="btn-remove-treatment" id="btnRemoveTreatment" onclick="removeTreatment(this)">
                    حذف
                  </button>
                </div>
              </li>
            <? } ?>
        </ul>
      </div>
    </div>
  </div>

  <div class="alpha">
    <div class="loader"></div>
  </div>


</div>
</body>
</html>
