package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoParticipantAll {

    public String getPlayId() {
        return playId;
    }

    public void setPlayId(String playId) {
        this.playId = playId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPredictionCode() {
        return predictionCode;
    }

    public void setPredictionCode(String predictionCode) {
        this.predictionCode = predictionCode;
    }

    public RepoParticipantAll(String playId, String userId, String userName, String predictionCode, String isWinner, String winningValue) {
        this.playId = playId;
        this.userId = userId;
        this.userName = userName;
        this.predictionCode = predictionCode;
        this.isWinner = isWinner;
        this.winningValue = winningValue;
    }

    @SerializedName("play_id")
    private String playId;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("user_name")
    private String userName;

    @SerializedName("prediction_code")
    private String predictionCode;

    public String getIsWinner() {
        return isWinner;
    }

    public void setIsWinner(String isWinner) {
        this.isWinner = isWinner;
    }

    @SerializedName("is_winner")
    private String isWinner;

    @SerializedName("winning_value")
    private String winningValue;

    public String getWinningValue() {
        return winningValue;
    }

    public void setWinningValue(String winningValue) {
        this.winningValue = winningValue;
    }




}
