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

//clear this codes
$masterPoint['title'] = 'master';
$copplePoint['title'] = 'Copple';
$activing['title'] = 'Activing';
$attachmentPoints = array();

$diverjentName = '';
$painNameFa = '';
$painNameEn = '';
$painPrice = '';
$painSku = '';
$painIcon = '';
$shortcutId = '';

if ($type == 'view') {
    $painId = $_GET['painId'];

    require_once './Controller/shortcutPain.php';
    $shortcutPainController = new ShortcutPainController();
    $pain = $shortcutPainController->findById($painId);

    $painNameFa = $pain['nameFa'];
    $painNameEn = $pain['nameEn'];
    $painPrice = $pain['price'];
    $painSku = $pain['sku'];
    $painIcon = $pain['icon'];
    $shortcutId = $pain['sId'];
}

require_once './Controller/treatment.php';
$treatments = array();
$treatController = new TreatmentController();
$treatments = $treatController->returnAll();

require_once './Controller/shortcutExtra.php';
$shortcutExtraController = new ShortcutExtraController();
$shortcuts = $shortcutExtraController->returnAll();

$mainShortcut = null;
$masterPoint = array();
$copplePoint = array();
$activing = array();
foreach ($shortcuts as $shortcut) {
    if ($shortcut['id'] == $shortcutId) {
        $mainShortcut = $shortcut;
        $masterPoint = json_decode($mainShortcut['masterPoint'], true);
        $copplePoint = json_decode($mainShortcut['copplePoint'], true);
        $activing = json_decode($mainShortcut['activing'], true);
        $attachmentPoints = json_decode($mainShortcut['attachmentPoint'], true);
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
  <link href="../css/shortcut-details-style.css" rel="stylesheet">
  <script src="../js/jquery-3.4.1.js"></script>
  <script src="../js/bootstrap.js"></script>
  <script src="../js/main-script.js"></script>
  <script src="../js/shortcut-pains-details-script.js"></script>
  <title>جزئیات بیماری</title>
</head>
<body onload="onLoad(); loadPoints('<?= $type ?>','<?= $shortcutId ?>');">

<div id="div-dash-container" style="position: relative;">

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

    <div class="container-edt-header-rtl" style="width: 10%; padding-left: 0">
      <label class="header-label">درمان : </label>
      <select id="slcTreatment" class="edt-header" style="border: none;" onchange="treatmentChange(this)">
        <option value="انتخاب کنید">انتخاب کنید</option>
          <? foreach ($shortcuts as $item) { ?>
            <option style="color: black" value="<?= $item['nameFa'] ?>"><?= $item['nameFa'] ?></option>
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
            onclick="savePain('<?= $type ?>', '<?= $painId ?>')"></button>
    <button class="btn-delete" onclick="deletePain(<?= $painId ?>)"></button>
  </div>

  <div id="progressContainer">
    <div id="progress"></div>
  </div>

  <div id="div-container-details" style="position: relative;">

    <div class="div-half" style="background: none; box-shadow: none">

      <div class="input-container">
        <label for="edtDiverjentName">نام شورت کات اکسترا &nbsp;&nbsp; فارسی‌:</label>
        <input type="text" style="width: 28%;" name="" id="edtSENameFa" value="<?= $mainShortcut['nameFa'] ?>">
        <label for="edtDiverjentNameEn">&nbsp; &nbsp; En:</label>
        <input type="text" style="width: 28%;" name="" id="edtSENameEn" value="<?= $mainShortcut['nameEn'] ?>">
      </div>

      <div class="input-container" style="margin-top: 20px; direction: rtl">
        <label for="selectMaster">Master Point</label>

        <select name="" id="selectMaster" class="img-selector" onchange="masterChange(this)">
            <?
            foreach ($treatments as $treatment) { ?>
              <option value="<?= $treatment['title'] ?>"><?= $treatment['title'] ?></option>
            <? } ?>
        </select>

        <div id="divItemMaster" class="div-point-holder"
             style="display: <? if ($type == 'new') echo 'none'; ?>">
          <p><?= $masterPoint['title'] ?></p>
          <div>
            <img class="img-treatment-item" id="itemImg0" src="<?= json_decode($masterPoint['imageUrls'], true)[0] ?>">
            <img class="img-treatment-item" id="itemImg1" src="<?= json_decode($masterPoint['imageUrls'], true)[1] ?>">
            <img class="img-treatment-item" id="itemImg2" src="<?= json_decode($masterPoint['imageUrls'], true)[2] ?>">
          </div>
        </div>

      </div>

      <div class="input-container" style="margin-top: 20px; direction: rtl">
        <label for="selectCopple">Copple Point</label>

        <select name="" id="selectCopple" class="img-selector" onchange="coppleChange(this)">
            <?
            foreach ($treatments as $treatment) { ?>
              <option><?= $treatment['title'] ?></option>
            <? } ?>
        </select>

        <div id="divItemCopple" class="div-point-holder"
             style="display: <? if ($type == 'new') echo 'none'; ?>">
          <p><?= $copplePoint['title'] ?></p>
          <div>
            <img class="img-treatment-item" id="itemImg0" src="<?= json_decode($copplePoint['imageUrls'], true)[0] ?>">
            <img class="img-treatment-item" id="itemImg1" src="<?= json_decode($copplePoint['imageUrls'], true)[1] ?>">
            <img class="img-treatment-item" id="itemImg2" src="<?= json_decode($copplePoint['imageUrls'], true)[2] ?>">
          </div>
        </div>

      </div>

      <div class="input-container" style="margin-top: 20px; direction: rtl">
        <label for="selectActiving">Activing</label>

        <select name="" id="selectActiving" class="img-selector" onchange="activingChange(this)">
            <?
            foreach ($treatments as $treatment) { ?>
              <option><?= $treatment['title'] ?></option>
            <? } ?>
        </select>

        <div id="divItemActiving" class="div-point-holder"
             style="display: <? if ($type == 'new') echo 'none'; ?>">
          <p><?= $activing['title'] ?></p>
          <div>
            <img class="img-treatment-item" id="itemImg0" src="<?= json_decode($activing['imageUrls'], true)[0] ?>">
            <img class="img-treatment-item" id="itemImg1" src="<?= json_decode($activing['imageUrls'], true)[1] ?>">
            <img class="img-treatment-item" id="itemImg2" src="<?= json_decode($activing['imageUrls'], true)[2] ?>">
          </div>
        </div>

      </div>
    </div>

    <div class="div-half" style="height: 90%;margin: 16px;">

      <div class="input-container" style="height: 100%;margin-top: 8px; direction: ltr">
        <label for="selectAttachment">Attachment Points</label>

        <select name="" id="selectAttachment" class="img-selector" style="width: 100%">
            <?
            foreach ($treatments as $treatment) { ?>
              <option><?= $treatment['title'] ?></option>
            <? } ?>
        </select>

        <button type="submit" id="btnAdd" onclick="addAttachmentPoint()">افزودن</button>

        <ul id="ulAttachmentPoint" style="height: auto;max-height: 70%">
            <? foreach ($attachmentPoints as $attachmentPoint) {
                $image = json_decode($attachmentPoint['imageUrls'], true); ?>
              <li>
                <p><?= $attachmentPoint['title'] ?></p>
                <div style="position: relative;">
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
  <button id="btnSaveDiverjent" onclick="saveShortcutExtra('<?= $type ?>', '<?= $shortcutId ?>')">ذخیره اطلاعات
    شورت کات اکسترا
  </button>


  <div class="alpha">
    <div class="loader"></div>
  </div>


</div>
</body>
</html>
