<?php

class Db
{
    private $connection;
    private static $db;

    public static function getInstance($options = null)
    {
        if (self::$db == null) {
            self::$db = new Db($options);
        }

        return self::$db;
    }

    public function __construct($option = null)
    {
        if ($option == null) {
            global $config;
            $servername = $config['db']['name'];
            $user = $config['db']['user'];
            $pass = $config['db']['pass'];
            $db = $config['db']['db'];
            $port = isset($config['db']['port']) ? (int) $config['db']['port'] : 3306;
        } else {
            $servername = $option['name'];
            $user = $option['user'];
            $pass = $option['pass'];
            $db = $option['db'];
            $port = isset($option['port']) ? (int) $option['port'] : 3306;
        }

        $this->connection = mysqli_connect($servername, $user, $pass, $db, $port);
        if ($this->connection->connect_error) {
            echo "connection failed : " . $this->connection->connect_error;
            exit();
        }
        $this->connection->query("SET NAMES 'utf8'");

    }

    public function getConnection()
    {
        return $this->connection;
    }

    public function delete($sql, $data = null)
    {
        if ($this->safeQuery($sql, $data) == true) {
            return true;
        } else {
            return false;
        }
    }

    public function first($sql, $data = array())
    {
        $records = $this->query($sql, $data);
        if ($records == null)
            return null;

        if (!$records) {
            echo "Query : " . $sql . "failed because : " . mysqli_error($this->connection);
            exit();
        }
        return $records[0];
    }

    public function insert($sql, $data = array())
    {
        $id = $result = $this->safeQuery($sql, $data);

        if (!$id) {
//            echo "Query : " . $sql . "failed because : " . mysqli_error($this->connection);
            return false;
            exit();
        }

        return $id;
    }

    public function update($sql, $data = array())
    {
        $affectedRows = $result = $this->safeQuery($sql, $data);

        if (!$affectedRows) {
            echo "Query : " . $sql . "failed because : " . mysqli_error($this->connection);
            exit();
        }

        return $affectedRows;
    }

    public function query($sql, $data = array())
    {
        $result = $this->safeQuery($sql, $data);
        $records = array();

        if (!$result) {
            echo "Query : " . $sql . "failed because : " . mysqli_error($this->connection);
            exit();
        }

        if (!empty($records) && $records = $result->num_rows == 0)
            return null;


        while ($row = $result->fetch_assoc()) {
            $records[] = $row;
        }
        return $records;

    }

    public function close()
    {
        $this->connection->close();
    }

    private function safeQuery(&$sql, $data)
    {
        foreach ($data as $key => $value) {
            $value = $this->connection->real_escape_string($value);
            $value = "'$value'";

            $sql = str_replace(":$key", $value, $sql);
        }
        return $this->connection->query($sql);
    }
}
