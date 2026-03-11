package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;

public class ModelJoinGiveAway {

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private int status;


    public String getCredited() {
        return credited;
    }

    public void setCredited(String credited) {
        this.credited = credited;
    }

    @SerializedName("credited")
    private String credited;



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
