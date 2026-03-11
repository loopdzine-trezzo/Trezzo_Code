package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoRegisterUser;

public class ModelCreateGiveaway {

    @SerializedName("data")
    private RepoRegisterUser data;

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private int status;

    public void setData(RepoRegisterUser data){
        this.data = data;
    }

    public RepoRegisterUser getData(){
        return data;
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
