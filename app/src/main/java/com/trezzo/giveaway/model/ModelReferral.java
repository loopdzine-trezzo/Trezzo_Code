package com.trezzo.giveaway.model;


import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoReferral;

import java.util.List;

public class ModelReferral {

    @SerializedName("data")
    private List<RepoReferral> data;

    @SerializedName("message")
    private String message;

    @SerializedName("status")
    private int status;

    @SerializedName("total_records")
    private String totalRecord;

    @SerializedName("total_pages")
    private String totalPage;

    @SerializedName("total_myreferal_count")
    private String totalMyreferalCount;


    public void setData(List<RepoReferral> data){
        this.data = data;
    }

    public List<RepoReferral> getData(){
        return data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getTotalRecord() {
        return totalRecord;
    }

    public void setTotalRecord(String totalRecord) {
        this.totalRecord = totalRecord;
    }

    public String getTotalPage() {
        return totalPage;
    }

    public void setTotalPage(String totalPage) {
        this.totalPage = totalPage;
    }

    public String getTotalMyreferalCount() {
        return totalMyreferalCount;
    }

    public void setTotalMyreferalCount(String totalMyreferalCount) {
        this.totalMyreferalCount = totalMyreferalCount;
    }

}
