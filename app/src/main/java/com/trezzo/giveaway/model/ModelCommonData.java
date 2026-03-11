package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoCommonData;

public class ModelCommonData {

    @SerializedName("data")
    private RepoCommonData repoMyProfile;

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private int status;

    public void setData(RepoCommonData repoMyProfile){
        this.repoMyProfile = repoMyProfile;
    }

    public RepoCommonData getData(){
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