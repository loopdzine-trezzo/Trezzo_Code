package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoParticipantAll;

import java.util.List;

public class ModelParticipantAll {

    @SerializedName("data")
    private List<RepoParticipantAll> data;

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private int status;

    @SerializedName("total_count")
    private String totalCount;

    public String getUniqueUserCount() {
        return uniqueUserCount;
    }

    public void setUniqueUserCount(String uniqueUserCount) {
        this.uniqueUserCount = uniqueUserCount;
    }

    @SerializedName("unique_user_count")
    private String uniqueUserCount;



    public int getTotalpages() {
        return totalpages;
    }

    public void setTotalpages(int totalpages) {
        this.totalpages = totalpages;
    }

    @SerializedName("total_pages")
    private int totalpages;


    public void setData(List<RepoParticipantAll> data) {
        this.data = data;
    }

    public List<RepoParticipantAll> getData() {
        return data;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getStatus() {
        return status;
    }

    public String getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(String totalCount) {
        this.totalCount = totalCount;
    }


}