package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoUpdateName {

    public int getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getInvitationCode() {
        return invitationCode;
    }

    public String getEmialID() {
        return emialID;
    }

    public RepoUpdateName(int userId, String userName, String invitationCode, String emialID) {
        this.userId = userId;
        this.userName = userName;
        this.invitationCode = invitationCode;
        this.emialID = emialID;
    }

    @SerializedName("user_id")
    private int userId;

    @SerializedName("user_name")
    private String userName;

    @SerializedName("invitation_code")
    private String invitationCode;

    @SerializedName("email_id")
    private String emialID;



}
