package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoCheckGiveaway {

    public RepoCheckGiveaway(String id, String first_prize_value, String first_user_limit, String first_creator_winning_value, String prize_value, String user_limit, String creator_winning_value) {
        this.id = id;
        this.first_prize_value = first_prize_value;
        this.first_user_limit = first_user_limit;
        this.first_creator_winning_value = first_creator_winning_value;
        this.prize_value = prize_value;
        this.user_limit = user_limit;
        this.creator_winning_value = creator_winning_value;
    }

    @SerializedName("id")
    String id;

    @SerializedName("first_prize_value")
    String first_prize_value;

    @SerializedName("first_user_limit")
    String first_user_limit;

    @SerializedName("first_creator_winning_value")
    String first_creator_winning_value;

    @SerializedName("prize_value")
    String prize_value;

    @SerializedName("user_limit")
    String user_limit;

    @SerializedName("creator_winning_value")
    String creator_winning_value;



    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFirst_prize_value() {
        return first_prize_value;
    }

    public void setFirst_prize_value(String first_prize_value) {
        this.first_prize_value = first_prize_value;
    }

    public String getFirst_user_limit() {
        return first_user_limit;
    }

    public void setFirst_user_limit(String first_user_limit) {
        this.first_user_limit = first_user_limit;
    }

    public String getFirst_creator_winning_value() {
        return first_creator_winning_value;
    }

    public void setFirst_creator_winning_value(String first_creator_winning_value) {
        this.first_creator_winning_value = first_creator_winning_value;
    }

    public String getPrize_value() {
        return prize_value;
    }

    public void setPrize_value(String prize_value) {
        this.prize_value = prize_value;
    }

    public String getUser_limit() {
        return user_limit;
    }

    public void setUser_limit(String user_limit) {
        this.user_limit = user_limit;
    }

    public String getCreator_winning_value() {
        return creator_winning_value;
    }

    public void setCreator_winning_value(String creator_winning_value) {
        this.creator_winning_value = creator_winning_value;
    }


}
