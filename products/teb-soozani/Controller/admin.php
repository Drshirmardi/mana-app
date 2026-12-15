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
        global $config;
        require_once __DIR__ . '/../system/auth.php';
        $user = isset($_POST['user']) && is_string($_POST['user']) ? $_POST['user'] : '';
        $pass = isset($_POST['pass']) && is_string($_POST['pass']) ? $_POST['pass'] : '';
        $admin = isset($config['admin']) ? $config['admin'] : array();
        $connection = $this->db->getConnection();
        $connection->begin_transaction();
        $allowed = authTakeRateLimit(
            $connection,
            'admin-ip:' . (isset($_SERVER['REMOTE_ADDR']) ? $_SERVER['REMOTE_ADDR'] : 'unknown'),
            10,
            900
        );
        $connection->commit();

        if ($allowed && isset($admin['username'], $admin['password_hash'])
            && hash_equals($admin['username'], $user)
            && password_verify($pass, $admin['password_hash'])) {
            session_regenerate_id(true);
            $_SESSION['isLoggedIn'] = true;

            header('location: ../admin-panel/methodForm');
        } else {
            $msg = 'شما مجاز به ورود نمی باشید';
            header('location: ../admin-panel/loginForm?msg=' . $msg);
        }
    }

    public function publishContents()
    {
        require_once __DIR__ . '/../system/content_snapshot.php';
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

        if (!manaMarkContentSnapshotPending()) {
            error_log('[Mana Content] Published data but could not queue snapshot rebuild');
            http_response_code(500);
            echo '0';
            return;
        }
        echo '1';
    }
}
