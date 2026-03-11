package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoReferral {

    @SerializedName("email_id")
    private String emailId;

    @SerializedName("profile_photo")
    private String profilePhoto;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("user_name")
    private String userName;

    @SerializedName("mobile_no")
    private String mobileNo;

    public String getValidUser() {
        return validUser;
    }

    public void setValidUser(String validUser) {
        this.validUser = validUser;
    }

    @SerializedName("valid_user")
    private String validUser;

    @SerializedName("referral_count")
    private String referralCount;

    public RepoReferral(String struserId, String strmobileNo, String struserName, String stremailId, String strprofilePhoto, String validUser, String referralCount) {

        this.userId = struserId;
        this.mobileNo = strmobileNo;
        this.userName = struserName;
        this.emailId = stremailId;
        this.profilePhoto = strprofilePhoto;
        this.validUser = validUser;
        this.referralCount = referralCount;

    }

    public void setEmailId(String emailId){
        this.emailId = emailId;
    }

    public String getEmailId(){
        return emailId;
    }

    public void setProfilePhoto(String profilePhoto){
        this.profilePhoto = profilePhoto;
    }

    public String getProfilePhoto(){
        return profilePhoto;
    }

    public void setUserId(String userId){
        this.userId = userId;
    }

    public String getUserId(){
        return userId;
    }

    public void setUserName(String userName){
        this.userName = userName;
    }

    public String getUserName(){
        return userName;
    }

    public void setMobileNo(String mobileNo){
        this.mobileNo = mobileNo;
    }

    public String getMobileNo(){
        return mobileNo;
    }

    public String getReferralCount() {
        return referralCount;
    }

    public void setReferralCount(String referralCount) {
        this.referralCount = referralCount;
    }


}
