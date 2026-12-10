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
$durationDays = 365;
$enabled = 1;
$db = Db::getInstance();
$setting = $db->first('SELECT * FROM `BillingConf`', array());

if (is_array($setting) && isset($setting['price'])) {
    $price = $setting['price'];
    $durationDays = isset($setting['durationDays']) ? $setting['durationDays'] : 365;
    $enabled = isset($setting['enabled']) ? (int) $setting['enabled'] : 1;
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

    <div class="container-edt-header-rtl">
      <label class="input-label">مدت اعتبار (روز):</label>&nbsp;
      <input type="number" min="1" max="3650" class="edt-header" id="edtDuration" value="<?= (int) $durationDays ?>"/>
    </div>

    <label><input type="checkbox" id="chkPlanEnabled" <?= $enabled ? 'checked' : '' ?>> پلن فعال باشد</label>
    <p>خرید تا انتخاب و اتصال درگاه پرداخت غیرفعال است.</p>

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
