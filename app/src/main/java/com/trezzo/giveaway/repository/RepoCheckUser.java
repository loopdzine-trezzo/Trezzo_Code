package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoCheckUser {

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @SerializedName("user_id")
    private String userId;

    @SerializedName("invitation_code")
    private String inviteCode;

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    @SerializedName("email_id")
    private String emailId;

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    @SerializedName("user_name")
    private String userName;

    public String getSpecialBuy() {
        return specialBuy;
    }

    public void setSpecialBuy(String specialBuy) {
        this.specialBuy = specialBuy;
    }

    @SerializedName("special_buy")
    private String specialBuy;

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }
}
