package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoCommonDistance {

    public String getLatitudeDistance() {
        return latitudeDistance;
    }

    public void setLatitudeDistance(String latitudeDistance) {
        this.latitudeDistance = latitudeDistance;
    }

    public String getLongitudeDistance() {
        return longitudeDistance;
    }

    public void setLongitudeDistance(String longitudeDistance) {
        this.longitudeDistance = longitudeDistance;
    }

    public String getLatitudeOtherDistance() {
        return latitudeOtherDistance;
    }

    public void setLatitudeOtherDistance(String latitudeOtherDistance) {
        this.latitudeOtherDistance = latitudeOtherDistance;
    }

    public String getLaongitudeOtherDistance() {
        return laongitudeOtherDistance;
    }

    public void setLaongitudeOtherDistance(String laongitudeOtherDistance) {
        this.laongitudeOtherDistance = laongitudeOtherDistance;
    }

    public String getRangeAdmin() {
        return rangeAdmin;
    }

    public void setRangeAdmin(String rangeAdmin) {
        this.rangeAdmin = rangeAdmin;
    }

    public String getRangeOther() {
        return rangeOther;
    }

    public void setRangeOther(String rangeOther) {
        this.rangeOther = rangeOther;
    }

    @SerializedName("latitude_distance")
    private String latitudeDistance;

    @SerializedName("longitude_distance")
    private String longitudeDistance;

    @SerializedName("latitude_other_distance")
    private String latitudeOtherDistance;

    @SerializedName("laongitude_other_distance")
    private String laongitudeOtherDistance;

    @SerializedName("range_admin")
    private String rangeAdmin;

    @SerializedName("range_other")
    private String rangeOther;
}
