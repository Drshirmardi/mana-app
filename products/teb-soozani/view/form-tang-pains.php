<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 4/21/20
 * Time: 1:41 AM
 */

require_once './system/loader.php';
if (!isset($_SESSION['isLoggedIn'])) {
    header('Location: ../admin-panel/loginForm');
}
if (!isset($_GET['type'])) {
    exit();
}
$pains = array();
$catId = '';
$icon = '';
$type = $_GET['type'];
if ($type == 'new') {
    $nameFa = '';
    $nameEn = '';
    $price = '';
    $sku = '';
} else {
    $catId = $_GET['catId'];

    require_once './Controller/tang.php';
    require_once './Controller/pain.php';

    $catController = new TangController();
    $mainCategory = $catController->findById($catId);
    $nameEn = $mainCategory['nameEn'];
    $nameFa = $mainCategory['nameFa'];
    $price = $mainCategory['price'];
    $sku = $mainCategory['sku'];
    $icon = $mainCategory['icon'];

    $painController = new PainController();
    $pains = $painController->showPainsOfCategory($catId);
}
?>
<html>
<head>
  <meta charset="UTF-8">
  <meta name="viewport"
        content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0">
  <meta http-equiv="X-UA-Compatible" content="ie=edge">
  <link href="../css/main-style.css" rel="stylesheet">
  <link href="../css/tang-pains-style.css" rel="stylesheet">
  <script src="../js/jquery-3.4.1.js"></script>
  <script src="../js/main-script.js"></script>
  <script src="../js/tang-pains-script.js"></script>
  <title>جزئیات دسته بندی</title>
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
      <input type="file" value="+" id="file-plus" onchange="previewImage()"/>
    </div>

    <div class="container-edt-header-rtl" style="width: 5%">
      <label class="header-label" style="margin-top: 0">
        <input type="checkbox" <? if ($type !== 'new')
            if (!$mainCategory['isPremium']) echo 'checked' ?> id="chk-free" style="margin-top: 12px">&nbsp;رایگان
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

    <button class="btn-save" id="btnSave" onclick="saveAll('<?= $type ?>','<?= $catId ?>')"></button>
    <button class="btn-delete" onclick="deleteCategory(<?= $catId ?>)"></button>
  </div>

  <div id="div-container-pains">

      <? $i = 0;
      foreach ($pains as $pain) {
          $painId = $pain['id'] ?>
        <a href="./tangPainDetails?type=view&painId=<?= $painId ?>">
          <div id="divNormalPain<?= $i ?>" class="div-norman-pain">

            <div class="div-container-lbl">
              <label class="lbl-pain-title"><?= $pain['titleFa'] ?></label>
              <span class="lbl-pain-desc"><? if (strlen($pain['descriptionFa']) > 200)
                      echo substr($pain['descriptionFa'], 0, 200) . ' ...';
                  else
                      echo $pain['descriptionFa']; ?></span>
            </div>
            <img src="../image/blue_ribbon.png" id="ribbon<?= $i ?>" class="img-blue-ribbon">
          </div>
        </a>
          <? $i++;
      } ?>

    <a href="<?
    if ($catId == '') echo '#';
    else echo "./tangPainDetails?type=new&catId=$catId"
    ?>" style="text-decoration: none">
      <div class="div-add-pain" onclick="newPain(<?= $catId ?>)">
        <br>
        <label id="lbl-add-item">+ اضافه کردن آیتم جدید</label>
      </div>
    </a>

  </div>

  <div class="alpha">
    <div class="loader"></div>
  </div>

</div>
</body>
</html>
