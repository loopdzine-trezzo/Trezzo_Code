package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoCommonDistance;

public class ModelCommonDistance {

    @SerializedName("data")
    private RepoCommonDistance repoMyProfile;

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private int status;

    public void setData(RepoCommonDistance repoMyProfile){
        this.repoMyProfile = repoMyProfile;
    }

    public RepoCommonDistance getData(){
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