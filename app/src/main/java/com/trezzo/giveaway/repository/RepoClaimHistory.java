package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoClaimHistory {

    @SerializedName("log_date")
    private String logDate;

    @SerializedName("value_in")
    private String valueIn;

    @SerializedName("value")
    private String value;

    @SerializedName("log_comment")
    private String logComment;

    @SerializedName("log_link")
    private String logLink;

    @SerializedName("log_type")
    private String logType;

    @SerializedName("credit_debit")
    private String creditDebit;

    public RepoClaimHistory(String strlogType, String strvalue, String strvalueIn, String strcreditDebit, String strlogDate, String strlogLink, String strlogComment) {

        logType = strlogType;
        value = strvalue;
        valueIn = strvalueIn;
        creditDebit = strcreditDebit;
        logDate = strlogDate;
        logLink = strlogLink;
        logComment = strlogComment;

    }

    public void setLogDate(String logDate){
        this.logDate = logDate;
    }

    public String getLogDate(){
        return logDate;
    }

    public void setValueIn(String valueIn){
        this.valueIn = valueIn;
    }

    public String getValueIn(){
        return valueIn;
    }

    public void setValue(String value){
        this.value = value;
    }

    public String getValue(){
        return value;
    }

    public void setLogComment(String logComment){
        this.logComment = logComment;
    }

    public String getLogComment(){
        return logComment;
    }

    public void setLogLink(String logLink){
        this.logLink = logLink;
    }

    public String getLogLink(){
        return logLink;
    }

    public void setLogType(String logType){
        this.logType = logType;
    }

    public String getLogType(){
        return logType;
    }

    public void setCreditDebit(String creditDebit){
        this.creditDebit = creditDebit;
    }

    public String getCreditDebit(){
        return creditDebit;
    }
}