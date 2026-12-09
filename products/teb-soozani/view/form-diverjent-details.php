<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 6/4/20
 * Time: 12:49 PM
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

$diverjentName = '';
$painNameFa = '';
$painNameEn = '';
$painPrice = '';
$painSku = '';
$painIcon = '';
$diverjentId = '';

if ($type == 'view') {
    $painId = $_GET['painId'];

    require_once './Controller/diverjentPain.php';
    $diverjentPainController = new DiverjentPainController();
    $pain = $diverjentPainController->findById($painId);

    $painNameFa = $pain['nameFa'];
    $painNameEn = $pain['nameEn'];
    $painPrice = $pain['price'];
    $painSku = $pain['sku'];
    $painIcon = $pain['icon'];
    $diverjentId = $pain['diverjentId'];
}

require_once './Controller/treatment.php';
$treatments = array();
$treatController = new TreatmentController();
$treatments = $treatController->returnAll();

require_once './Controller/diverjent.php';
$diverjentController = new DiverjentController();
$diverjents = $diverjentController->returnAll();

$mainDiverjent = null;
$focusPoints = array();
$accessPoints = array();
$returnPoints = array();
foreach ($diverjents as $diverjent) {
    if ($diverjent['name'] == $diverjentId) {
        $mainDiverjent = $diverjent;
        $focusPoints = json_decode($mainDiverjent['focusPoint'], true);
        $accessPoints = json_decode($mainDiverjent['accessPoint'], true);
        $returnPoints = json_decode($mainDiverjent['returnPoint'], true);
    }
}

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
  <link href="../css/diverjent-details-style.css" rel="stylesheet">
  <script src="../js/jquery-3.4.1.js"></script>
  <script src="../js/bootstrap.js"></script>
  <script src="../js/main-script.js"></script>
  <script src="../js/diverjent-pains-details-script.js"></script>
  <script src="../js/diverjent-script.js"></script>
  <title>جزئیات بیماری</title>
</head>
<body
    onload="onLoad();loadDiverjentByName('<?= $type ?>', '<?= $diverjentId ?>');setDiverjentSelector('<?= $diverjentId ?>')">

<div id="div-dash-container">

  <div id="div-dash-header">
    <button onclick="doBack()" class="btn-back">بازگشت</button>
    <div class="container-edt-header-rtl" style="width: 14%">
      <label class="header-label">نام فارسی : </label>
      <input type="text" id="edtNameFa" class="edt-header" style="width:54% ;border: none;" value="<?= $painNameFa ?>"/>
    </div>

    <div class="container-edt-header-ltr" style="width: 16%">
      <label class="header-label-ltr">English name : </label>
      <input type="text" id="edtNameEn" class="edt-header" style="width: 44%; border: none;"
             value="<?= $painNameEn ?>"/>
    </div>

    <div class="container-edt-header-rtl" style="width: 8%; padding-left: 0">
      <label class="header-label">درمان : </label>
      <select id="slcTreatment" class="edt-header" style="border: none;">
          <? foreach ($diverjents as $diverjent) { ?>
            <option style="color: black" value="<?= $diverjent['name'] ?>"><?= $diverjent['name'] ?></option>
          <? } ?>
      </select>
    </div>

    <div class="container-edt-header-rtl" style="width: 7%">
      <label class="header-label" style="display: inline-block;margin-top: 9px">تصویر : </label>
      <img id="img-plus" style="background-image: url('<?= $painIcon ?>')"/>
      <input type="file" id="file-plus" style="margin-right: 40px;" onchange="previewImage()"/>
    </div>

    <div class="container-edt-header-rtl" style="width: 6%">
      <label class="header-label" style="margin-top: 0">
        <input type="checkbox" <? if ($type !== 'new')
            if (!$pain['isPremium']) echo 'checked' ?> id="chk-free" style="margin-top: 12px">&nbsp;رایگان
      </label>
    </div>

    <div class="container-edt-header-rtl" style="width: 9%;">
      <label class="header-label">قیمت : </label>
      <input type="number" class="edt-header" id="edtPrice" style="width: 40%" value="<?= $painPrice ?>"/>
    </div>

    <div class="container-edt-header-ltr" style="width: 11%">
      <label class="header-label-ltr">sku : </label>
      <input type="text" class="edt-header" id="edtSku" style="width: 55%;border: none;" value="<?= $painSku ?>"/>
    </div>

    <button class="btn-save" id="btn-save"
            onclick="saveNew('<?= $type ?>', '<?= $painId ?>')"></button>
    <button class="btn-delete" onclick="deletePain(<?= $painId ?>)"></button>
  </div>

  <div id="progressContainer">
    <div id="progress"></div>
  </div>

  <div id="div-container-details">
    <div class="div-third2">
      <div class="input-container">
        <label for="edtDiverjentName">نام دایورجنت</label>
        <input type="text" name="" id="edtDiverjentName" value="<?= $mainDiverjent['name'] ?>">
      </div>

      <div class="input-container" style="margin-top: 20px;">
        <label style="float: left;" for="selectFocus">Focus Points</label>

        <select name="" id="selectFocus" class="img-selector">
            <?
            foreach ($treatments as $treatment) { ?>
              <option><?= $treatment['title'] ?></option>
            <? } ?>
        </select>

        <button type="submit" id="btnAdd" onclick="addFocusPoint()">افزودن</button>

        <ul id="ulFocusPoint">
            <? foreach ($focusPoints as $focusPoint) {
                $image = json_decode($focusPoint['imageUrls'], true); ?>
              <li>
                <p><?= $focusPoint['title'] ?></p>
                <div style="position:relative;">
                  <img class="img-treatment-item" id="itemImg0" src="<?= str_replace(' ', '%20', $image[0]) ?>">
                  <img class="img-treatment-item" id="itemImg1" src="<?= str_replace(' ', '%20', $image[1]) ?>">
                  <img class="img-treatment-item" id="itemImg2" src="<?= str_replace(' ', '%20', $image[2]) ?>">
                  <br><br>
                  <button class="btn-remove-treatment" id="btnRemoveFocus" onclick="removeFocus(this)">
                    حذف
                  </button>
                </div>
              </li>
            <? } ?>
        </ul>
      </div>
    </div>

    <div class="div-third2" style="margin: 16px">

      <div class="input-container">
        <label for="edtSourceFa">منشاء فارسی</label>
        <input type="text" name="" id="edtSourceFa" value="<?= $mainDiverjent['sourceFa'] ?>">
      </div>

      <div class="input-container" style="margin-top: 20px;">
        <label for="selectImage" style="float: left;">Return Points</label>

        <select name="" id="selectReturn" class="img-selector">
            <?
            foreach ($treatments as $treatment) { ?>
              <option><?= $treatment['title'] ?></option>
            <? } ?>
        </select>

        <button type="submit" id="btnAdd" onclick="addReturnPoint()">افزودن</button>

        <ul id="ulReturnPoint">
            <? foreach ($returnPoints as $returnPoint) {
                $image = json_decode($returnPoint['imageUrls'], true); ?>
              <li>
                <p><?= $returnPoint['title'] ?></p>
                <div style="position:relative;">
                  <img class="img-treatment-item" id="itemImg0" src="<?= str_replace(' ', '%20', $image[0]) ?>">
                  <img class="img-treatment-item" id="itemImg1" src="<?= str_replace(' ', '%20', $image[1]) ?>">
                  <img class="img-treatment-item" id="itemImg2" src="<?= str_replace(' ', '%20', $image[2]) ?>">
                  <br><br>
                  <button class="btn-remove-treatment" id="btnRemoveFocus" onclick="removeReturn(this)">
                    حذف
                  </button>
                </div>
              </li>
            <? } ?>
        </ul>
      </div>
      <button id="btnSaveDiverjent" onclick="saveDiverjent('<?= $type ?>', '<?= $diverjentId ?>')">ذخیره اطلاعات
        دایورجنت
      </button>
    </div>

    <div class="div-third2" style="direction: ltr">
      <div class="input-container">
        <label for="edtTitleEn">Source (En)</label>
        <input type="text" name="" id="edtTitleEn" value="<?= $mainDiverjent['sourceEn'] ?>">
      </div>

      <div class="input-container" style="margin-top: 20px; direction: rtl">
        <label for="selectAccess" style="float:left;">Access Points</label>

        <select name="" id="selectAccess" class="img-selector">
            <?
            foreach ($treatments as $treatment) { ?>
              <option><?= $treatment['title'] ?></option>
            <? } ?>
        </select>

        <button type="submit" id="btnAdd" onclick="addAccessPoint()">افزودن</button>

        <ul id="ulAccessPoint">
            <? foreach ($accessPoints as $accessPoint) {
                $image = json_decode($accessPoint['imageUrls'], true); ?>
              <li>
                <p><?= $accessPoint['title'] ?></p>
                <div style="position:relative;">
                  <img class="img-treatment-item" id="itemImg0" src="<?= str_replace(' ', '%20', $image[0]) ?>">
                  <img class="img-treatment-item" id="itemImg1" src="<?= str_replace(' ', '%20', $image[1]) ?>">
                  <img class="img-treatment-item" id="itemImg2" src="<?= str_replace(' ', '%20', $image[2]) ?>">
                  <br><br>
                  <button class="btn-remove-treatment" id="btnRemoveFocus" onclick="removeAccess(this)">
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
