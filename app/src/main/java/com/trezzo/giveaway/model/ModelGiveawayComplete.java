package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoGiveawayComplete;

import java.util.List;

public class ModelGiveawayComplete {

    @SerializedName("data")
    private List<RepoGiveawayComplete> data;

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private int status;

    @SerializedName("total_count")
    private String totalCount;

    public int getTotalpages() {
        return totalpages;
    }

    public void setTotalpages(int totalpages) {
        this.totalpages = totalpages;
    }

    @SerializedName("total_pages")
    private int totalpages;


    public void setData(List<RepoGiveawayComplete> data){
        this.data = data;
    }

    public List<RepoGiveawayComplete> getData(){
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

    public String getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(String totalCount) {
        this.totalCount = totalCount;
    }
}