<?php
//اتصال به دیتابیس
$conn = new mysqli("localhost", "manaappi_teb", "#]lbDWe!e?rf", "manaappi_acupuncture");
if(!$conn) {
    echo "PHP & MySQL Connection: Error! " . $conn->errno . ' - ' . $conn->error;
    exit;
} else {
    echo "PHP & MySQL Connection: Ok!<br>";
}

return $conn;
