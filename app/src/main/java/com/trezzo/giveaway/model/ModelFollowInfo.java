package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;

public class ModelFollowInfo {


    public String getFollowingCount() {
        return followingCount;
    }

    public void setFollowingCount(String followingCount) {
        this.followingCount = followingCount;
    }

    public String getFollowerCount() {
        return followerCount;
    }

    public void setFollowerCount(String followerCount) {
        this.followerCount = followerCount;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    @SerializedName("following_count")
    private String followingCount;

    @SerializedName("follower_count")
    private String followerCount;


    @SerializedName("user_name")
    private String userName;

    @SerializedName("status")
    private int status;
}
