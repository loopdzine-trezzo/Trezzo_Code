package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;
import com.trezzo.giveaway.repository.RepoCheckGiveaway;
import com.trezzo.giveaway.repository.RepoGiveawayContest;

import java.util.List;


public class ModelCheckGiveaway {

    @SerializedName("status")
    private int status;

    @SerializedName("message")
    private String message;

    @SerializedName("is_first_time")
    private int isFirstTime;

    @SerializedName("is_active_contest")
    private int isActiveContest;

    @SerializedName("special_value")
    private GiveawayValue specialValue;

    @SerializedName("regular_value")
    private GiveawayValue regularValue;

    @SerializedName("giveaway_id")
    private String giveawayId;


    // Getters and Setters

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getIsFirstTime() {
        return isFirstTime;
    }

    public void setIsFirstTime(int isFirstTime) {
        this.isFirstTime = isFirstTime;
    }

    public int getIsActiveContest() {
        return isActiveContest;
    }

    public void setIsActiveContest(int isActiveContest) {
        this.isActiveContest = isActiveContest;
    }

    public GiveawayValue getSpecialValue() {
        return specialValue;
    }

    public void setSpecialValue(GiveawayValue specialValue) {
        this.specialValue = specialValue;
    }

    public GiveawayValue getRegularValue() {
        return regularValue;
    }

    public void setRegularValue(GiveawayValue regularValue) {
        this.regularValue = regularValue;
    }

    public String getGiveawayId() {
        return giveawayId;
    }

    public void setGiveawayId(String giveawayId) {
        this.giveawayId = giveawayId;
    }
}
