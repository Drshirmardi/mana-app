<?php
header('Content-Type: application/json'); 

$data = array(
    "forceEnable"=>true,
    "skipEnable"=>false,
    "msgFa"=>"لطفا برنامه خود را بروزرسانی کنید",
    "msgEn"=>"Please update your app.",
    "link"=>"http://google.com",
    "lastVC"=>1
    
);
echo json_encode($data);

?>