package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoCheckLocation {

    public String getLocationStatus() {
        return locationStatus;
    }

    public void setLocationStatus(String locationStatus) {
        this.locationStatus = locationStatus;
    }

    public String getLocationDistance1() {
        return locationDistance1;
    }

    public void setLocationDistance1(String locationDistance1) {
        this.locationDistance1 = locationDistance1;
    }

    public String getLocationDistance2() {
        return locationDistance2;
    }

    public void setLocationDistance2(String locationDistance2) {
        this.locationDistance2 = locationDistance2;
    }

    public RepoCheckLocation(String locationStatus, String locationDistance1, String locationDistance2) {
        this.locationStatus = locationStatus;
        this.locationDistance1 = locationDistance1;
        this.locationDistance2 = locationDistance2;
    }

    @SerializedName("location_status")
    private String locationStatus;

    @SerializedName("location_distance1")
    private String locationDistance1;

    @SerializedName("location_distance2")
    private String locationDistance2;
}
