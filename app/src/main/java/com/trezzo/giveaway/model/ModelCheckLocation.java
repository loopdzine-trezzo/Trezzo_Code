package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoCheckLocation;
import com.trezzo.giveaway.repository.RepoCommonData;

public class ModelCheckLocation {

    @SerializedName("data")
    private RepoCheckLocation repoCheckLocation;

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private int status;

    public void setData(RepoCheckLocation repoCheckLocation){
        this.repoCheckLocation = repoCheckLocation;
    }

    public RepoCheckLocation getData(){
        return repoCheckLocation;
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