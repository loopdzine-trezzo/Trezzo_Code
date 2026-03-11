package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoProfile;

public class ModelProfile {
    @SerializedName("data")
    private RepoProfile repoMyProfile;

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private int status;

    public void setData(RepoProfile repoMyProfile){
        this.repoMyProfile = repoMyProfile;
    }

    public RepoProfile getData(){
        return repoMyProfile;
    }

    public void setMessage(String message){
        this.message = message;
    }

    public String getMessage(){
        return message;
    }

    public void setStatus(int status){
        this.status = status;
    }

    public int getStatus(){
        return status;
    }
}
