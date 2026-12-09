<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 6/3/20
 * Time: 9:07 PM
 */
require_once './system/loader.php';
if (!isset($_SESSION['isLoggedIn'])) {
    header('Location: ../admin-panel/loginForm');
}

$type = $_GET['type'];

$nameFa = '';
$nameEn = '';
$guideFa = '';
$guideEn = '';
$moreDetailsFa = '';
$moreDetailsEn = '';
$icon = '';
$isPremium = false;
$price = '';
$sku = '';
$mainMethod = array();
$methodId = '';

if ($type == 'view') {
    $methodId = $_GET['method'];
    require_once './Controller/method.php';
    $methodController = new MethodController();
    $mainMethod = $methodController->findById($methodId);

    $nameFa = $mainMethod['nameFa'];
    $nameEn = $mainMethod['nameEn'];
    $guideFa = $mainMethod['guideFa'];
    $guideEn = $mainMethod['guideEn'];
    $moreDetailsFa = $mainMethod['moreDetailsFa'];
    $moreDetailsEn = $mainMethod['moreDetailsEn'];
    $icon = $mainMethod['icon'];
    $isPremium = $mainMethod['isPremium'];
    $price = $mainMethod['price'];
    $sku = $mainMethod['sku'];
}

require_once './Controller/shortcutPain.php';
$catController = new ShortcutPainController();
$categories = $catController->returnAll();
?>

<html>
<head>
  <meta charset="UTF-8">
  <meta name="viewport"
        content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0">
  <meta http-equiv="X-UA-Compatible" content="ie=edge">
  <link href="../css/main-style.css" rel="stylesheet">
  <link href="../css/tang-style.css" rel="stylesheet">
  <script src="../js/jquery-3.4.1.js"></script>
  <script src="../js/main-script.js"></script>
  <script src="../js/diverjent-pains-script.js"></script>
  <title>بیماری های شورت کات اکسترا</title>
</head>
<body>
<div id="div-dash-container">
  <div id="div-dash-header">
    <button onclick="doBack()" class="btn-back">بازگشت</button>

    <div class="container-edt-header-rtl" style="width: 16%">
      <label class="header-label">نام فارسی : </label>
      <input type="text" id="edtNameFa" class="edt-header" value="<?= $nameFa ?>"/>
    </div>

    <div class="container-edt-header-ltr" style="width: 16%">
      <label class="header-label-ltr">English name : </label>
      <input type="text" id="edtNameEn" class="edt-header" value="<?= $nameEn ?>"/>
    </div>

    <div class="container-edt-header-rtl" style="width: 7%">
      <label class="header-label" style="display: inline-block;margin-top: 9px">تصویر : </label>
      <img id="img-plus" style="background-image: url('<?= $icon ?>')"/>
      <input type="file" id="file-plus" onchange="previewImage()"/>
    </div>

    <div class="container-edt-header-rtl" style="width: 5%">
      <label for="chk-free" class="header-label">
        <input type="checkbox" <? if ($type !== 'new')
            if (!$mainMethod['isPremium']) echo 'checked' ?> id="chk-free" style="margin-top: 6px">&nbsp;رایگان
      </label>
    </div>

    <div class="container-edt-header-rtl" style="width: 7%">
      <label class="header-label">قیمت : </label>
      <input type="number" class="edt-header" id="edtPrice" value="<?= $price ?>"/>
    </div>

    <div class="container-edt-header-ltr" style="width: 9%">
      <label class="header-label-ltr">sku : </label>
      <input type="text" class="edt-header" id="edtSku" value="<?= $sku ?>"/>
    </div>

    <button class="btn-save" id="btnSave" onclick="saveMethod('<?= $type ?>', '<?= $methodId ?>')"></button>
    <button class="btn-delete" id="btnDelete" onclick="deleteMethod(<?= $methodId ?>)"></button>
  </div>

  <div>
    <div class="div-guide-cats">
      <label for="edtGuideFa" class="lbl-guide">راهنمای متد شورت کات اکسترا :</label>
      <textarea id="edtGuideFa" class="edt-guide"><?= $guideFa ?></textarea>
      <br>
      <label for="edtGuide" class="lbl-guide" style="float: left;">Shortcut extra's guide :</label>
      <textarea id="edtGuideEn" class="edt-guide"><?= $guideEn ?></textarea>
      <br>
      <label for="edtMoreDetailsFa" class="lbl-guide">توضیحات بیشتر شورت کات اکسترا :</label>
      <textarea id="edtMoreDetailsFa" class="edt-guide"><?= $moreDetailsFa ?></textarea>
      <br>
      <label for="edtMoreDetailsEn" class="lbl-guide" style="float: left;">Shortcut extra's more details :</label>
      <textarea id="edtMoreDetailsEn" class="edt-guide"><?= $moreDetailsEn ?></textarea>
    </div>

    <div id="div-container-cats" class="div-70">

        <? if (is_array($categories)) {
            foreach ($categories as $category) { ?>
              <a href="./shortcutPainDetails?type=view&painId=<?= $category['id'] ?>">
                <div class="div-normal-item">
                  <img src="../image/star.png" style="<?
                  if ($category['isPublish'] == 1)
                      echo 'display : none';
                  ?>" class="img-star">
                  <img src="../image/premium.png" style="<?
                  if ($category['isPremium'] == 0)
                      echo 'display : none';
                  ?>" class="img-star">
                  <br>
                  <img src="<?= $category['icon'] ?>" class="img-category">
                  <br>
                  <p class="lbl-category"><? if (strlen($category['nameFa']) < 25) echo $category['nameFa'];
                      else echo mb_substr($category['nameFa'], 0, 24, "UTF-8") . ' ...'; ?></p>
                </div>
              </a>
            <? }
        } ?>

      <a href="./shortcutPainDetails?type=new">
        <div class="div-plus-item">
          <br>
          +
          <br>
          Add item
        </div>
      </a>
    </div>
  </div>

  <div class="alpha">
    <div class="loader"></div>
  </div>

</div>
</body>
</html>

