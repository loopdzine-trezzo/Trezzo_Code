package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoGiveawayComplete {

    public RepoGiveawayComplete(String giveawayName, String giveawayType, String giveawayPdf, String giveawayStartdate, String giveawayEnddate, String giveawayPassword, String giveawayWinCode, String giveawayId, String winnerAvailable, String winType, String teamOne, String teamTwo, String teamOneImage, String teamTwoImage, String resultPublished, String winInviter, String statusDone, String isFirstTime, String giveawayImage, String  creatorWinAmount,String joinedCountSpcl, String conditions,String visitorLimit, String visitorJoined, String promoterType) {
        this.giveawayName = giveawayName;
        this.giveawayType = giveawayType;
        this.giveawayPdf = giveawayPdf;
        this.giveawayStartdate = giveawayStartdate;
        this.giveawayEnddate = giveawayEnddate;
        this.giveawayPassword = giveawayPassword;
        this.giveawayWinCode = giveawayWinCode;
        this.giveawayId = giveawayId;
        this.winnerAvailable = winnerAvailable;
        this.winType = winType;
        this.teamOne = teamOne;
        this.teamTwo = teamTwo;
        this.teamOneImage =  teamOneImage;
        this.teamTwoImage = teamTwoImage;
        this.resultPublished = resultPublished;
        this.winInviter = winInviter;
        this.statusDone = statusDone;
        this.isFirstTime = isFirstTime;
        this.giveawayImage = giveawayImage;
        this.creatorWinAmount = creatorWinAmount;
        this.joinedCountSpcl = joinedCountSpcl;
        this.conditions = conditions;
        this.visitorLimit =  visitorLimit;
        this.visitorJoined = visitorJoined;
        this.promoterType = promoterType;

    }

    public String getGiveawayId() {
        return giveawayId;
    }

    public void setGiveawayId(String giveawayId) {
        this.giveawayId = giveawayId;
    }

    @SerializedName("id")
    private String giveawayId;
    @SerializedName("name")
    private String giveawayName;

    @SerializedName("contest_type")
    private String giveawayType;

    @SerializedName("pdf_file")
    private String giveawayPdf;

    @SerializedName("start_date")
    private String giveawayStartdate;

    @SerializedName("end_date")
    private String giveawayEnddate;

    @SerializedName("password")
    private String giveawayPassword;

    @SerializedName("winning_code")
    private String giveawayWinCode;


    @SerializedName("winner_available")
    private String winnerAvailable;


    public String getWinType() {
        return winType;
    }

    public void setWinType(String winType) {
        this.winType = winType;
    }

    @SerializedName("win_type")
    private String winType;

    public String getPromoterType() {
        return promoterType;
    }

    public void setPromoterType(String promoterType) {
        this.promoterType = promoterType;
    }

    @SerializedName("hint")
    private String promoterType;

    @SerializedName("inviter")
    private String winInviter;

    public String getPrizeValue() {
        return prizeValue;
    }

    public void setPrizeValue(String prizeValue) {
        this.prizeValue = prizeValue;
    }

    @SerializedName("prize_value")
    private String prizeValue;

    public String getWinInviter() {
        return winInviter;
    }

    public void setWinInviter(String winInviter) {
        this.winInviter = winInviter;
    }


    public String getTeamOne() {
        return teamOne;
    }

    public void setTeamOne(String teamOne) {
        this.teamOne = teamOne;
    }

    public String getTeamTwo() {
        return teamTwo;
    }

    public void setTeamTwo(String teamTwo) {
        this.teamTwo = teamTwo;
    }

    public String getTeamOneImage() {
        return teamOneImage;
    }

    public void setTeamOneImage(String teamOneImage) {
        this.teamOneImage = teamOneImage;
    }

    public String getTeamTwoImage() {
        return teamTwoImage;
    }

    public void setTeamTwoImage(String teamTwoImage) {
        this.teamTwoImage = teamTwoImage;
    }

    public String getResultPublished() {
        return resultPublished;
    }

    public void setResultPublished(String resultPublished) {
        this.resultPublished = resultPublished;
    }

    @SerializedName("team_one")
    private String teamOne;

    @SerializedName("team_two")
    private String teamTwo;

    @SerializedName("team_one_image")
    private String teamOneImage;

    @SerializedName("team_two_image")
    private String teamTwoImage;

    @SerializedName("result_published")
    private String resultPublished;

    public String getGiveawayName() {
        return giveawayName;
    }

    public void setGiveawayName(String giveawayName) {
        this.giveawayName = giveawayName;
    }

    public String getGiveawayType() {
        return giveawayType;
    }

    public void setGiveawayType(String giveawayType) {
        this.giveawayType = giveawayType;
    }

    public String getGiveawayPdf() {
        return giveawayPdf;
    }

    public void setGiveawayPdf(String giveawayPdf) {
        this.giveawayPdf = giveawayPdf;
    }

    public String getGiveawayStartdate() {
        return giveawayStartdate;
    }

    public void setGiveawayStartdate(String giveawayStartdate) {
        this.giveawayStartdate = giveawayStartdate;
    }

    public String getGiveawayEnddate() {
        return giveawayEnddate;
    }

    public void setGiveawayEnddate(String giveawayEnddate) {
        this.giveawayEnddate = giveawayEnddate;
    }

    public String getGiveawayPassword() {
        return giveawayPassword;
    }

    public void setGiveawayPassword(String giveawayPassword) {
        this.giveawayPassword = giveawayPassword;
    }

    public String getGiveawayWinCode() {
        return giveawayWinCode;
    }

    public void setGiveawayWinCode(String giveawayWinCode) {
        this.giveawayWinCode = giveawayWinCode;
    }

    public String getWinnerAvailable() {
        return winnerAvailable;
    }

    public void setWinnerAvailable(String winnerAvailable) {
        this.winnerAvailable = winnerAvailable;
    }

    public String getChannelImage() {
        return channelImage;
    }

    public void setChannelImage(String channelImage) {
        this.channelImage = channelImage;
    }

    @SerializedName("channel_image")
    private String channelImage;


    public String getVerified() {
        return verified;
    }

    public void setVerified(String verified) {
        this.verified = verified;
    }

    @SerializedName("verified")
    private String verified;

    public String getChanneltitle() {
        return channeltitle;
    }

    public void setChanneltitle(String channeltitle) {
        this.channeltitle = channeltitle;
    }

    @SerializedName("title")
    private String channeltitle;

    public String getChannelType() {
        return channelType;
    }

    public void setChannelType(String channelType) {
        this.channelType = channelType;
    }

    @SerializedName("channel_type")
    private String channelType;

    public String getChannelLink() {
        return channelLink;
    }

    public void setChannelLink(String channelLink) {
        this.channelLink = channelLink;
    }

    @SerializedName("channel_link")
    private String channelLink;

    public String getCreatedbyId() {
        return createdbyId;
    }

    public void setCreatedbyId(String createdbyId) {
        this.createdbyId = createdbyId;
    }

    @SerializedName("created_by_id")
    private String createdbyId;

    public String getStatusDone() {
        return statusDone;
    }

    public void setStatusDone(String statusDone) {
        this.statusDone = statusDone;
    }

    @SerializedName("reward_done")
    private String statusDone;

    public String getPostLink() {
        return postLink;
    }

    public void setPostLink(String postLink) {
        this.postLink = postLink;
    }

    @SerializedName("postlink")
    private String postLink;


    public String getIsFirstTime() {
        return isFirstTime;
    }

    public void setIsFirstTime(String isFirstTime) {
        this.isFirstTime = isFirstTime;
    }

    @SerializedName("is_first_time")
    private String isFirstTime;

    public String getIsSelfiUpdated() {
        return isSelfiUpdated;
    }

    public void setIsSelfiUpdated(String isSelfiUpdated) {
        this.isSelfiUpdated = isSelfiUpdated;
    }

    public String getSelfiImage() {
        return selfiImage;
    }

    public void setSelfiImage(String selfiImage) {
        this.selfiImage = selfiImage;
    }

    @SerializedName("is_selfi_updated")
    private String isSelfiUpdated;

    @SerializedName("selfi_image")
    private String selfiImage;

    public String getGiveawayImage() {
        return giveawayImage;
    }

    public void setGiveawayImage(String giveawayImage) {
        this.giveawayImage = giveawayImage;
    }

    @SerializedName("giveaway_image")
    private String giveawayImage;

    public String getConditions() {
        return conditions;
    }

    public void setConditions(String conditions) {
        this.conditions = conditions;
    }

    @SerializedName("conditions")
    private String conditions;

    public String getCreatorWinAmount() {
        return creatorWinAmount;
    }

    public void setCreatorWinAmount(String creatorWinAmount) {
        this.creatorWinAmount = creatorWinAmount;
    }

    @SerializedName("creator_winning_amount")
    private String creatorWinAmount;

    public String getJoinedCountSpcl() {
        return joinedCountSpcl;
    }

    public void setJoinedCountSpcl(String joinedCountSpcl) {
        this.joinedCountSpcl = joinedCountSpcl;
    }

    @SerializedName("joined_count")
    private String joinedCountSpcl;

    public String getVisitorLimit() {
        return visitorLimit;
    }

    public void setVisitorLimit(String visitorLimit) {
        this.visitorLimit = visitorLimit;
    }

    public String getVisitorJoined() {
        return visitorJoined;
    }

    public void setVisitorJoined(String visitorJoined) {
        this.visitorJoined = visitorJoined;
    }

    @SerializedName("visitor_limit")
    private String visitorLimit;

    @SerializedName("visitor_joined")
    private String visitorJoined;



}
