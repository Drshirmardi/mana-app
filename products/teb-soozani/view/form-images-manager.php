<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 5/25/20
 * Time: 7:31 PM
 */
require_once './Controller/treatment.php';
$treatmentController = new TreatmentController();
$treatments = $treatmentController->returnAll();
?>
<html>
<head>
  <meta charset="UTF-8">
  <meta name="viewport"
        content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0">
  <meta http-equiv="X-UA-Compatible" content="ie=edge">
  <link href="../css/main-style.css" rel="stylesheet"/>
  <link href="../css/images-manager-style.css" rel="stylesheet"/>
  <script src="../js/jquery-3.4.1.js"></script>
  <script src="../js/main-script.js"></script>
  <script src="../js/images-manager-script.js"></script>
  <title>مدیریت عکس ها</title>
</head>
<body>
<div id="div-dash-container">
  <div id="div-container-cats">

    <ul class="ul-images">
        <? for ($i = 0; $i < count($treatments); $i++) {
            $treatment = $treatments[$i];
            $imagesUrl = $treatment['imageUrls'];
            ?>
          <li>
            <div class="div-treatment-item"
                 onclick='showTreatment(<?= $i ?>, <?= $treatment['id'] ?>, <?= json_encode($imagesUrl) ?>)'>
              <p id="lblTreatment<?= $i ?>" class="lbl-treatment-item"><?= $treatment['title'] ?></p>
              <img src="<?= json_decode($treatment['imageUrls'], true)[0] ?>" id="imgTreatment<?= $i ?>-1"
                   class="img-treatment-item">
              <img src="<?= json_decode($treatment['imageUrls'], true)[1] ?>" id="imgTreatment<?= $i ?>-2"
                   class="img-treatment-item">
              <img src="<?= json_decode($treatment['imageUrls'], true)[2] ?>" id="imgTreatment<?= $i ?>-3"
                   class="img-treatment-item">
            </div>
          </li>
        <? } ?>
    </ul>

    <div class="div-images-info">
      عنوان عکس : <input type="text" class="edt-title" id="edtTitle">
      <div style="margin-top: 50px">
        <div class="div-img-container">
          <img alt="" class="imgBox" id="img1">
          <input type="file" class="file" id="file1" onchange="previewImage(1)">
        </div>

        <div class="div-img-container">
          <img alt="" class="imgBox" id="img2">
          <input type="file" class="file" id="file2" onchange="previewImage(2)">
        </div>

        <div class="div-img-container">
          <img alt="" class="imgBox" id="img3">
          <input type="file" class="file" id="file3" onchange="previewImage(3)">
        </div>
      </div>

      <button id="btnSave" onclick="saveTreatment()">ذخیره</button>
    </div>

    <div id="div-dash-header">
      <button onclick="doBack()" class="btn-back">بازگشت</button>
      <label id="lbl-header-title">مدیریت عکس ها</label>
    </div>

    <div id="progressContainer">
      <div id="progress"></div>
    </div>

  </div>
</body>
</html>
