package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoFollowers {

    @SerializedName("user_id")
    private String userID;

    @SerializedName("user_name")
    private String userName;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("i_follow_back")
    private String ifollowBack;


    public RepoFollowers(String userID, String userName, String createdAt, String ifollowBack) {
        this.userID = userID;
        this.userName = userName;
        this.createdAt = createdAt;
        this.ifollowBack = ifollowBack;
    }


    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getIfollowBack() {
        return ifollowBack;
    }

    public void setIfollowBack(String ifollowBack) {
        this.ifollowBack = ifollowBack;
    }




}
