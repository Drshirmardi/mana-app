<?php

/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 4/23/20
 * Time: 1:23 PM
 */
class AdminController
{
    private $db;

    /**
     * AdminController constructor.
     */
    public function __construct()
    {
        $this->db = Db::getInstance();
    }

    public function login()
    {
        $user = $_POST['user'];
        $pass = $_POST['pass'];

        if (($user == 'admin' && $pass == '123') ||
            ($user == 'doctor-shirmardi' && $pass == '09129375298')) {
            $_SESSION['isLoggedIn'] = true;

            header('location: ../admin-panel/methodForm');
        } else {
            $msg = 'شما مجاز به ورود نمی باشید';
            header('location: ../admin-panel/loginForm?msg=' . $msg);
        }
    }

    public function publishContents()
    {
        $sql = "UPDATE `Category` SET `isPublish`='1' WHERE 1";
        $this->db->update($sql, array());

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
            exit();
        }

        $sql = "UPDATE `Pain` SET `isPublish`='1' WHERE 1";
        $this->db->update($sql, array());

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
            exit();
        }

        $today = date("Y-m-d-h:i:s");
        $sql = "UPDATE `Method` SET `isPublish`='1',`date`='$today' WHERE 1";
        $this->db->update($sql, array());

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
            exit();
        }

        $sql = "UPDATE `Psychotype` SET `isPublish`='1' WHERE 1";
        $this->db->update($sql, array());

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
            exit();
        }

        $sql = "UPDATE `PsychoPains` SET `isPublish`='1' WHERE 1";
        $this->db->update($sql, array());

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
            exit();
        }

        $sql = "UPDATE `DiverjentPains` SET `isPublish`='1' WHERE 1";
        $this->db->update($sql, array());

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
            exit();
        }

        $sql = "UPDATE `Diverjent` SET `isPublish`='1' WHERE 1";
        $this->db->update($sql, array());

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
            exit();
        }

        $sql = "UPDATE `ShortcutExtra` SET `isPublish`='1' WHERE 1";
        $this->db->update($sql, array());

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
            exit();
        }

        $sql = "UPDATE `ShortcutPains` SET `isPublish`='1' WHERE 1";
        $this->db->update($sql, array());

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
            exit();
        }

        $sql = "UPDATE `Disharmony` SET `isPublish`='1' WHERE 1";
        $this->db->update($sql, array());

        if (mysqli_error($this->db->getConnection())) {
            echo '0';
            exit();
        }

        echo '1';
    }
}