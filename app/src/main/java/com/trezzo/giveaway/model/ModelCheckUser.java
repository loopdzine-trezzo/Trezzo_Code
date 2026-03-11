package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoCheckUser;

public class ModelCheckUser {
    @SerializedName("data")
    private RepoCheckUser repoCheckUser;

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private int status;

    @SerializedName("is_first_time")
    private int isfirsttime;

    public void setData(RepoCheckUser repoCheckUser){
        this.repoCheckUser = repoCheckUser;
    }

    public RepoCheckUser getData(){
        return repoCheckUser;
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
