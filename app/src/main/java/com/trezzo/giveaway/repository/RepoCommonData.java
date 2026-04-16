package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoCommonData {

    @SerializedName("share_value")
    private String shareValue;

    @SerializedName("share_threshold")
    private String shareThreshold;

    @SerializedName("actual_threshold")
    private String actualThreshold;

    @SerializedName("referral_threshold")
    private String referralThreshold;

    @SerializedName("d_referal_commision")
    private String referralCommision;

    @SerializedName("id_referal_commision")
    private String idreferralCommision;

    @SerializedName("referal_upi")
    private String referalUpi;

    @SerializedName("referal_upi_first")
    private String referalupifirst;

    @SerializedName("firebase")
    private String firebasetrigger;

    @SerializedName("update_min")
    private String updateMinimum;

    @SerializedName("update_max")
    private String updateMaximum;

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    @SerializedName("distance")
    private String distance;

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    @SerializedName("latitude")
    private String latitude;


    @SerializedName("longitude")
    private String longitude;

    public String getCreatorRange() {
        return creatorRange;
    }

    public void setCreatorRange(String creatorRange) {
        this.creatorRange = creatorRange;
    }

    public String getWinnerRange() {
        return winnerRange;
    }

    public void setWinnerRange(String winnerRange) {
        this.winnerRange = winnerRange;
    }

    public String getWinnerOther() {
        return winnerOther;
    }

    public void setWinnerOther(String winnerOther) {
        this.winnerOther = winnerOther;
    }

    public String getCreatorOther() {
        return creatorOther;
    }

    public void setCreatorOther(String creatorOther) {
        this.creatorOther = creatorOther;
    }

    @SerializedName("creator_range")
    private String creatorRange;

    @SerializedName("winner_range")
    private String winnerRange;

    @SerializedName("winner_other")
    private String winnerOther;

    @SerializedName("creator_other")
    private String creatorOther;



    public String getShareValue() {
        return shareValue;
    }

    public void setShareValue(String shareValue) {
        this.shareValue = shareValue;
    }

    public String getShareThreshold() {
        return shareThreshold;
    }

    public void setShareThreshold(String shareThreshold) {
        this.shareThreshold = shareThreshold;
    }

    public String getActualThreshold() {
        return actualThreshold;
    }

    public void setActualThreshold(String actualThreshold) {
        this.actualThreshold = actualThreshold;
    }

    public String getReferralThreshold() {
        return referralThreshold;
    }

    public void setReferralThreshold(String referralThreshold) {
        this.referralThreshold = referralThreshold;
    }

    public String getReferralCommision() {
        return referralCommision;
    }

    public void setReferralCommision(String referralCommision) {
        this.referralCommision = referralCommision;
    }

    public String getIdreferralCommision() {
        return idreferralCommision;
    }

    public void setIdreferralCommision(String idreferralCommision) {
        this.idreferralCommision = idreferralCommision;
    }

    public String getReferalUpi() {
        return referalUpi;
    }

    public void setReferalUpi(String referalUpi) {
        this.referalUpi = referalUpi;
    }

    public String getFirebasetrigger() {
        return firebasetrigger;
    }

    public void setFirebasetrigger(String firebasetrigger) {
        this.firebasetrigger = firebasetrigger;
    }

    public String getUpdateMinimum() {
        return updateMinimum;
    }

    public void setUpdateMinimum(String updateMinimum) {
        this.updateMinimum = updateMinimum;
    }

    public String getUpdateMaximum() {
        return updateMaximum;
    }

    public void setUpdateMaximum(String updateMaximum) {
        this.updateMaximum = updateMaximum;
    }

    public String getReferalupifirst() {
        return referalupifirst;
    }

    public void setReferalupifirst(String referalupifirst) {
        this.referalupifirst = referalupifirst;
    }


}
