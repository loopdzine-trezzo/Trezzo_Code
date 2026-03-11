package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoGiveawayByLink;
import com.trezzo.giveaway.repository.RepoGiveawayContest;

public class ModelGiveawayByLink {

    @SerializedName("data")
    private RepoGiveawayByLink data;
    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private int status;


    public void setData(RepoGiveawayByLink data){
        this.data = data;
    }

    public RepoGiveawayByLink getData(){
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
