<?php
require_once './Controller/method.php';
$methodController = new MethodController();
$methods = $methodController->getAllForPanel();
?>

<html>
<head>
  <meta charset="UTF-8"/>
  <meta
      name="viewport"
      content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0"
  />
  <meta http-equiv="X-UA-Compatible" content="ie=edge"/>
  <link href="../css/main-style.css" rel="stylesheet"/>
  <link href="../css/method-style.css" rel="stylesheet"/>
  <script src="../js/jquery-3.4.1.js"></script>
  <script src="../js/method-script.js"></script>
  <title>متدها</title>
</head>
<body>
<div id="div-dash-container">
  <div id="div-dash-header">
    <button id="btn-settings" onclick="showSettings()">تنظیمات</button>
    <button id="btn-images-management" onclick="showImageManager()">مدیریت عکس ها</button>
    <label id="lbl-header-title">متد ها</label>
    <button id="btn-publish" onclick="publishContents()">انتشار و به روزرسانی محتوا</button>
    <p id="lbl-not-publish">موارد ستاره دار تغییر داشته و منتشر نشده اند</p>
  </div>
  <div id="div-container-cats">

      <? foreach ($methods as $method) {
          $href = '#';
          if ($method['id'] == 1)
              $href = "./tangs?type=view&method=" . $method['id'];
          elseif ($method['id'] == 2)
              $href = "./psychoTypes?type=view&method=" . $method['id'];
          elseif ($method['id'] == 3)
              $href = "./diverjentPains?type=view&method=" . $method['id'];
          elseif ($method['id'] == 4)
              $href = "./shortcutPains?type=view&method=" . $method['id'];
          elseif ($method['id'] == 5)
              $href = "./disharmonyPains?type=view&method=" . $method['id'];
          ?>
        <a href="<?= $href ?>">
          <div class="div-normal-item">
            <img src="../image/star.png" style="<?
            if ($method['isPublish'] == 1)
                echo 'display : none';
            ?>" class="img-star">
            <img src="../image/premium.png" style="<?
            if ($method['isPremium'] == 0)
                echo 'display : none';
            ?>" class="img-star">
            <br>
            <img src="<?= $method['icon'] ?>" class="img-category">
            <br>
            <p class="lbl-category"><? if (strlen($method['nameFa']) < 25) echo $method['nameFa'];
                else echo mb_substr($method['nameFa'], 0, 24, "UTF-8") . ' ...'; ?></p>

          </div>
        </a>
      <? } ?>

    <!--        <a href="./tangs?type=new">-->
    <!--            <div class="div-plus-item">-->
    <!--                <br>-->
    <!--                +-->
    <!--                <br>-->
    <!--                Add Item-->
    <!--            </div>-->
    <!--        </a>-->
  </div>
</div>
</body>
</html>
