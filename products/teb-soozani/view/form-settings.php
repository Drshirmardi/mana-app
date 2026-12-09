<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 4/29/20
 * Time: 1:23 AM
 */
require_once './system/loader.php';
if (!isset($_SESSION['isLoggedIn'])) {
    header('Location: ../admin-panel/loginForm');
}

$price = '';
$sku = '';
$db = Db::getInstance();
$setting = $db->first('SELECT * FROM `BillingConf`', array());

if (is_array($setting) && isset($setting['price']) && isset($setting['sku'])) {
    $price = $setting['price'];
    $sku = $setting['sku'];
}
?>
<html>
<head>
  <meta charset="UTF-8">
  <meta name="viewport"
        content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0">
  <meta http-equiv="X-UA-Compatible" content="ie=edge">
  <link href="../css/main-style.css" rel="stylesheet">
  <link href="../css/settings-style.css" rel="stylesheet">
  <script src="../js/jquery-3.4.1.js"></script>
  <script src="../js/main-script.js"></script>
  <script src="../js/settings-script.js"></script>
  <title>تنظیمات برنامه</title>
</head>
<body>
<div id="div-dash-container">

  <div id="div-dash-header">
    <button onclick="doBack()" class="btn-back">بازگشت</button>
    <p class="header-label">تنظیمات</p>
  </div>

  <div class="div-container-settings">

    <div class="container-edt-header-rtl">
      <label class="input-label">هزینه نرم افزار (عدد):</label>&nbsp;
      <input type="text" class="edt-header" id="edtPrice" value="<?= $price ?>"/>
    </div>

    <div class="container-edt-header-ltr">
      <label class="input-label">sku:</label>&nbsp;
      <input type="text" class="edt-header" id="edtSku" value="<?= $sku ?>"/>
    </div>

    <p id="lbl-desc">این تغییرات مستقیما اعمال خواهد شد و پس از اولین اجرای اپ توسط کاربر و اتصال به نت بروز خواهد
      شد</p>

    <button id="btnSaveSettings" onclick="saveSettings()">Save</button>
  </div>

  <div class="alpha">
    <div class="loader"></div>
  </div>
</div>
</body>
</html>
