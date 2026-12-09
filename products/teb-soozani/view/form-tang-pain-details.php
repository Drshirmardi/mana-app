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
if ($_GET['type'] == 'new' && !isset($_GET['catId']))
    exit();
if ($_GET['type'] == 'view' && !isset($_GET['painId']))
    exit();


$type = $_GET['type'];
$painId = '';
$catId = '';

$titleFa = '';
$titleEn = '';
$treatmentFa = '';
$treatmentEn = '';
$descriptionFa = '';
$descriptionEn = '';
$imageTitles = array();
$imageUrls = array();
$painTreatments = array();

if ($type == 'new') {
    $catId = $_GET['catId'];
} elseif ($type == 'view') {
    $painId = $_GET['painId'];

    require_once './Controller/pain.php';
    $painController = new PainController();
    $pain = $painController->findById($painId);

    $titleFa = $pain['titleFa'];
    $titleEn = $pain['titleEn'];
    $treatmentFa = $pain['treatmentFa'];
    $treatmentEn = $pain['treatmentEn'];
    $descriptionFa = $pain['descriptionFa'];
    $descriptionEn = $pain['descriptionEn'];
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
  <link href="../css/main-style.css" rel="stylesheet">
  <link href="../css/bootstrap.css" rel="stylesheet">
  <link href="../css/tang-pain-details-style.css" rel="stylesheet">
  <script src="../js/jquery-3.4.1.js"></script>
  <script src="../js/bootstrap.js"></script>
  <script src="../js/main-script.js"></script>
  <script src="../js/tang-pain-details-script.js"></script>
  <title>جزئیات بیماری</title>
</head>
<body onload="onLoadPage('<?= $type ?>'); loadTreatments('<?= $type ?>', '<?= $painId ?>')">

<div id="div-dash-container">

  <div id="div-dash-header">
    <button onclick="doBack()" class="btn-back">بازگشت</button>
    <label id="lbl-header-title">جزئیات آیتم</label>

    <button class="btn-save" id="btn-save"
            onclick="saveNew('<?= $type ?>', '<?= $catId ?>', '<?= $painId ?>')"></button>
    <button class="btn-delete" onclick="deletePain(<?= $painId ?>)"></button>
  </div>

  <div id="div-container-details">

    <div class="col-md-4 div-third">
      <div class="div-title" style="direction: ltr; ">
        <p class="lbl-title">Title:</p>
        <input type="text" class="edt-title" id="edtTitleEn" value="<?= $titleEn ?>">
      </div>
      <br>
      <div class="div-title" style="direction: ltr;margin-top: 16px">
        <p class="lbl-title">Treatment:</p>
        <textarea class="edt-title" id="edtTreatmentEn"
                  style="resize:none;height: auto; min-height: 102px"><?= $treatmentEn ?></textarea>
      </div>
      <br>
      <div class="div-title" style="direction: ltr;margin-top: 16px">
        <p class="lbl-title">Description:</p>
        <textarea class="edt-title" id="edtDescEn"
                  style="resize:none;height: auto; min-height: 102px"><?= $descriptionEn ?></textarea>
      </div>
    </div>

    <div class="col-md-4 div-third">
      <div class="div-title" style="direction: rtl">
        <p class="lbl-title">عنوان:</p>
        <input type="text" class="edt-title" id="edtTitleFa" value="<?= $titleFa ?>">
      </div>
      <br>
      <div class="div-title" style="direction: rtl;margin-top: 16px">
        <p class="lbl-title">روش درمان:</p>
        <textarea class="edt-title" id="edtTreatmentFa"
                  style="resize:none;height: auto; min-height: 102px"><?= $treatmentFa ?></textarea>
      </div>
      <br>
      <div class="div-title" style="direction: rtl;margin-top: 16px">
        <p class="lbl-title">توضیحات:</p>
        <textarea class="edt-title" id="edtDescFa"
                  style="resize:none;height: auto; min-height: 102px"><?= $descriptionFa ?></textarea>
      </div>
    </div>

    <div class="col-md-3 div-third" id="container">
      <div class="input-container">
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
              <li id="item<?= $i ?>">
                <p style="margin: 0"><?= $treatment['title'] ?></p>
                <div style="position:relative;">
                  <img class="img-treatment-item" id="itemImg0" src="<?= str_replace(' ', '%20', $image[0]) ?>">
                  <img class="img-treatment-item" id="itemImg1" src="<?= str_replace(' ', '%20', $image[1]) ?>">
                  <img class="img-treatment-item" id="itemImg2" src="<?= str_replace(' ', '%20', $image[2]) ?>">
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


  <div id="progressContainer">
    <div id="progress"></div>
  </div>

  <div class="alpha">
    <div class="loader"></div>
  </div>

</div>
</body>
</html>
