<?php
/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 4/19/20
 * Time: 5:52 PM
 */
?>
<html>
<head>
  <meta charset="UTF-8">
  <meta name="viewport"
        content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0">
  <meta http-equiv="X-UA-Compatible" content="ie=edge">
  <link href="../css/main-style.css" rel="stylesheet">
  <link href="../css/login-style.css" rel="stylesheet">
  <title>ورود به پنل مدیریت</title>
</head>
<body>
<form method="post" action="../admin/login" id="frm-login">
  <p id="lbl-top">ورود به پنل ادمین</p>
  <div class="container-edt-login">
    <label>user : </label>
    <input type="text" class="edt-login" name="user"/>
  </div>
  <br>
  <div class="container-edt-login">
    <label>pass : </label>
    <input type="password" class="edt-login" name="pass"/>
  </div>
  <br>
  <p class="lbl-login-error"><? if (isset($_GET['msg'])) echo $_GET['msg']; ?></p>
  <input type="submit" id="btn-login" value="ورود"/>
</form>
</body>
</html>