package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoFollowing {

    @SerializedName("user_id")
    private String userID;

    @SerializedName("user_name")
    private String userName;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("is_following_back")
    private String isfollowBack;


    public RepoFollowing(String userID, String userName, String createdAt, String isfollowBack) {
        this.userID = userID;
        this.userName = userName;
        this.createdAt = createdAt;
        this.isfollowBack = isfollowBack;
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

    public String getIsfollowBack() {
        return isfollowBack;
    }

    public void setIsfollowBack(String isfollowBack) {
        this.isfollowBack = isfollowBack;
    }




}
