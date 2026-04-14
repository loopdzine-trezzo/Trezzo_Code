package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoUpdateName;

import java.util.List;

public class ModelUpdateName {

    @SerializedName("data")
    List<RepoUpdateName> data;

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private int status;

    public void setData(List<RepoUpdateName> data){
        this.data = data;
    }

    public List<RepoUpdateName> getData(){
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
