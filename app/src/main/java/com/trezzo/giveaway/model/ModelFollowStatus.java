package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;

public class ModelFollowStatus {


    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getIsFollowing() {
        return isFollowing;
    }

    public void setIsFollowing(String isFollowing) {
        this.isFollowing = isFollowing;
    }

    @SerializedName("is_following")
    private String isFollowing;

    @SerializedName("status")
    private int status;

}
