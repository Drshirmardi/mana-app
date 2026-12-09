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
$signsFa = '';
$signsEn = '';
$treatments = array();
$painTreatments = '';

if ($type == 'new') {
    $catId = $_GET['catId'];
} elseif ($type == 'view') {
    $painId = $_GET['painId'];

    require_once './Controller/psychotypePain.php';
    $psychotypePainController = new PsychotypePainController();
    $pain = $psychotypePainController->findById($painId);

    $titleFa = $pain['titleFa'];
    $titleEn = $pain['titleEn'];
    $treatment = $pain['treatment'];
    $signsFa = jsonArrayToString($pain['signsFa']);
    $signsEn = jsonArrayToString($pain['signsEn']);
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
  <script src="../js/jquery-3.4.1.js"></script>
  <script src="../js/bootstrap.js"></script>
  <script src="../js/main-script.js"></script>
  <script src="../js/psycho-pain-details-script.js"></script>
  <title>جزئیات بیماری</title>
</head>
<body onload="loadTreatments('<?= $type ?>', '<?= $painId ?>'); ">

<div id="div-dash-container">

  <div id="div-dash-header">
    <button onclick="doBack()" class="btn-back">بازگشت</button>
    <label id="lbl-header-title">جزئیات آیتم</label>

    <button class="btn-save" id="btn-save"
            onclick="saveNew('<?= $type ?>', '<?= $catId ?>', '<?= $painId ?>')"></button>
    <button class="btn-delete" onclick="deletePain(<?= $painId ?>)"></button>
  </div>

  <div id="progressContainer">
    <div id="progress"></div>
  </div>

  <div id="div-container-details">

    <div class="col-md-4 div-third1" style="margin: 16px 8px 0 8px; direction: ltr">
      <div class="input-container">
        <label for="edtTitleEn">Title (En)</label>
        <input type="text" name="" id="edtTitleEn" value="<?= $titleEn ?>">
      </div>

      <div class="input-container" style="margin-top: 16px">
        <label for="edtSignsEn">Signs (En)</label>
        <textarea id="edtSignsEn"><?= $signsEn ?></textarea>
      </div>
    </div>

    <div class="col-md-4 div-third1" style="margin: 16px 8px 8px 8px">
      <div class="input-container">
        <label for="edtTitleFa">عنوان فارسی</label>
        <input type="text" name="" id="edtTitleFa" value="<?= $titleFa ?>">
      </div>

      <div class="input-container" style="margin-top: 16px">
        <label for="edtSignsFa">علائم (فارسی)</label>
        <textarea id="edtSignsFa"><?= $signsFa ?></textarea>
      </div>
    </div>

    <div id="container" class="col-md-3 div-third1">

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

  <div class="alpha">
    <div class="loader"></div>
  </div>


</div>
</body>
</html>
