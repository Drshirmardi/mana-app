<?php

/**
 * Created by PhpStorm.
 * User: zahra
 * Date: 4/19/20
 * Time: 5:46 PM
 */
class AdminPanelController
{

    /**
     * AdminPanel constructor.
     */
    public function __construct()
    {
    }

    public function loginForm()
    {
        View::render('./view/form-login.php', null);
    }

    public function methodForm()
    {
        View::render('./view/form-method.php', null);
    }

    public function tangs()
    {
        View::render('./view/form-tangs.php', null);
    }

    public function psychoTypes()
    {
        View::render('./view/form-psychotypes.php', null);
    }

    public function psychoTypePains()
    {
        View::render('./view/form-psychotype-pains.php', null);
    }

    public function psychoPainDetails() {
        View::render('./view/form-psychotype-pain-details.php', null);
    }

    public function tangDetails()
    {
        View::render('./view/form-tang-pains.php', null);
    }

    public function tangPainDetails()
    {
        View::render('./view/form-tang-pain-details.php', null);
    }

    public function settingsForm()
    {
        View::render('./view/form-settings.php', null);
    }

    public function imagesManagerForm()
    {
        View::render('./view/form-images-manager.php', null);
    }

    public function diverjentPains() {
        View::render('./view/form-diverjent-pains.php', null);
    }

    public function diverjentPainDetails() {
        View::render('./view/form-diverjent-details.php', null);
    }

    public function shortcutPains() {
        View::render('./view/form-shortcut-pains.php', null);
    }

    public function shortcutPainDetails() {
        View::render('./view/form-shortcut-details.php', null);
    }

    public function DisharmonyPains() {
        View::render('./view/form-disharmony-pains.php', null);
    }

    public function DisharmonyPainDetails() {
        View::render('./view/form-disharmony-pain-details.php', null);
    }
}