package com.trezzo.giveaway.model;

import com.google.gson.annotations.SerializedName;

public class GiveawayValue {

    @SerializedName("prize_value")
    private String prizeValue;

    @SerializedName("user_limit")
    private String userLimit;

    @SerializedName("creator_winning_value")
    private String creatorWinningValue;

    public String getPrizeValue() {
        return prizeValue;
    }

    public void setPrizeValue(String prizeValue) {
        this.prizeValue = prizeValue;
    }

    public String getUserLimit() {
        return userLimit;
    }

    public void setUserLimit(String userLimit) {
        this.userLimit = userLimit;
    }

    public String getCreatorWinningValue() {
        return creatorWinningValue;
    }

    public void setCreatorWinningValue(String creatorWinningValue) {
        this.creatorWinningValue = creatorWinningValue;
    }
}
