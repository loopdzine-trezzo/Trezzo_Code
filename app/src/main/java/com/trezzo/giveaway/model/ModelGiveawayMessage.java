package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoGiveawayEnquiry;

import java.util.List;

public class ModelGiveawayMessage {

    @SerializedName("data")
    private List<RepoGiveawayEnquiry> data;

    @SerializedName("message")
    private String message;

    @SerializedName("is_selfi_updated")
    private String idVerify;

    @SerializedName("status")
    private int status;

    public void setData(List<RepoGiveawayEnquiry> data){
        this.data = data;
    }

    public List<RepoGiveawayEnquiry> getData(){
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

    public String getIdVerify() {
        return idVerify;
    }

    public void setIdVerify(String idVerify) {
        this.idVerify = idVerify;
    }


}
