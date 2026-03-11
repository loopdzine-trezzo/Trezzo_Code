package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoRegisterUser {

    @SerializedName("email_id")
    private String emailId;

    @SerializedName("kyc_status")
    private String kycStatus;

    @SerializedName("country")
    private String country;

    @SerializedName("user_status")
    private String userStatus;

    @SerializedName("invitation_code")
    private String invitationCode;

    @SerializedName("device_id")
    private String deviceId;

    @SerializedName("profile_photo")
    private String profilePhoto;

    @SerializedName("user_name")
    private String userName;

    @SerializedName("latitude")
    private String latitude;

    @SerializedName("mobile_no")
    private String mobileNo;

    @SerializedName("invited_by")
    private Object invitedBy;

    @SerializedName("team_name")
    private String teamName;

    @SerializedName("prime_coins")
    private String primeCoins;

    @SerializedName("prime_coinsInr")
    private String primeCoinsInr;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("state")
    private String state;

    @SerializedName("created_date")
    private String createdDate;

    @SerializedName("longitude")
    private String longitude;

    @SerializedName("valid_user")
    private String validUser;

    @SerializedName("ticket_balance")
    private String ticketBalance;

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public String getKycStatus() {
        return kycStatus;
    }

    public void setKycStatus(String kycStatus) {
        this.kycStatus = kycStatus;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getUserStatus() {
        return userStatus;
    }

    public void setUserStatus(String userStatus) {
        this.userStatus = userStatus;
    }

    public String getInvitationCode() {
        return invitationCode;
    }

    public void setInvitationCode(String invitationCode) {
        this.invitationCode = invitationCode;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getProfilePhoto() {
        return profilePhoto;
    }

    public void setProfilePhoto(String profilePhoto) {
        this.profilePhoto = profilePhoto;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public Object getInvitedBy() {
        return invitedBy;
    }

    public void setInvitedBy(Object invitedBy) {
        this.invitedBy = invitedBy;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getPrimeCoins() {
        return primeCoins;
    }

    public void setPrimeCoins(String primeCoins) {
        this.primeCoins = primeCoins;
    }

    public String getPrimeCoinsInr() {
        return primeCoinsInr;
    }

    public void setPrimeCoinsInr(String primeCoinsInr) {
        this.primeCoinsInr = primeCoinsInr;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getValidUser() {
        return validUser;
    }

    public void setValidUser(String validUser) {
        this.validUser = validUser;
    }

    public String getTicketBalance() {
        return ticketBalance;
    }

    public void setTicketBalance(String ticketBalance) {
        this.ticketBalance = ticketBalance;
    }
}
