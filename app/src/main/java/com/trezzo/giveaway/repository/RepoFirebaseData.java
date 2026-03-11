package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoFirebaseData {

    @SerializedName("loginauth")
    private String loginAuth;

    @SerializedName("notifyalert")
    private String notifyAlert;

    @SerializedName("alerttitle")
    private String alertTitle;

    @SerializedName("alertcontent")
    private String alertContent;

    @SerializedName("registrationblock")
    private String registrationBlock;

    public String getLoginAuth() {
        return loginAuth;
    }

    public void setLoginAuth(String loginAuth) {
        this.loginAuth = loginAuth;
    }

    public String getNotifyAlert() {
        return notifyAlert;
    }

    public void setNotifyAlert(String notifyAlert) {
        this.notifyAlert = notifyAlert;
    }

    public String getAlertTitle() {
        return alertTitle;
    }

    public void setAlertTitle(String alertTitle) {
        this.alertTitle = alertTitle;
    }

    public String getAlertContent() {
        return alertContent;
    }

    public void setAlertContent(String alertContent) {
        this.alertContent = alertContent;
    }

    public String getRegistrationBlock() {
        return registrationBlock;
    }

    public void setRegistrationBlock(String registrationBlock) {
        this.registrationBlock = registrationBlock;
    }

}
