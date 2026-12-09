<?php
$conn = new mysqli("localhost", "manaappi_teb", "#]lbDWe!e?rf", "manaappi_acupuncture");
if(!$conn) {
    echo "PHP & MySQL Connection: Error! " . $conn->errno . ' - ' . $conn->error;
    exit;
} else {

    $phone_=$_POST["phone"];
    $code_=$_POST["code"];


    $sql="select * from Login where phone like '$phone_' and  code like '$code_'";

    $res=$conn->query($sql);


    $code_Sqli=0;
    while($row=$res->fetch_assoc()){

        $code_Sqli=$row["code"];
        $exiredate=$row["expire"];
        
    }


    if ($code_Sqli!=0) {
        $date_now =date('Y-m-d H:i:s');
        $date_expire = date('Y-m-d H:i:s', strtotime('+2 minutes', strtotime($exiredate)));

        if ($date_now > $date_expire) {
            echo'{"status":"fail","message":"expire"}';
        } else {
            echo'{"status":"success","message":'.$code_Sqli.'}';
        }
    }else{
        echo'{"status":"fail","message":"wrong"}';
    }


}
