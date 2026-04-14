package com.trezzo.giveaway.repository;

import com.google.gson.annotations.SerializedName;

public class RepoGiveawayContest {

    public RepoGiveawayContest(String giveawayName, String giveawayType, String giveawayPdf, String giveawayStartdate, String giveawayEnddate, String giveawayServerdate, String giveawayDiffsecond, String giveawayId, String contestStatus, String winType, String winHint, String teamName1, String teamName2, String teamImage1, String teamImage2, String winInviter, String pageTitle, String pageLink, String pageImage, String language, String channelType, String winTitle, String statusDone, String totalUniqueJoined, String isFirstTime, String selfiImage, String isSelfiUpdated, String giveawayImage, String creatorWinAmount, String joinedCountSpcl, String prizeAmount, String userLimit,String conditions,String category, String latitude, String longitude, String distanceKm,String visitorLimit, String visitorJoined) {
        this.giveawayName = giveawayName;
        this.giveawayType = giveawayType;
        this.giveawayPdf = giveawayPdf;
        this.giveawayStartdate = giveawayStartdate;
        this.giveawayEnddate = giveawayEnddate;
        this.giveawayServerdate = giveawayServerdate;
        this.giveawayDiffsecond = giveawayDiffsecond;
        this.giveawayId = giveawayId;
        this.contestStatus = contestStatus;
        this. winType = winType;
        this.winHint = winHint;
        this.teamName1 = teamName1;
        this.teamName2 =  teamName2;
        this.teamImage1 = teamImage1;
        this.teamImage2 = teamImage2;
        this.winInviter = winInviter;
        this.pageTitle = pageTitle;
        this.pageLink = pageLink;
        this.pageImage = pageImage;
        this.language = language;
        this.channelType = channelType;
        this.winTitle = winTitle;
        this.statusDone = statusDone;
        this.totalUniqueJoined = totalUniqueJoined;
        this.isFirstTime =  isFirstTime;
        this.selfiImage = selfiImage;
        this.isSelfiUpdated = isSelfiUpdated;
        this.giveawayImage = giveawayImage;
        this.creatorWinAmount = creatorWinAmount;
        this.joinedCountSpcl = joinedCountSpcl;
        this.prizeAmount = prizeAmount;
        this.userLimit = userLimit;
        this.conditions = conditions;
        this.category = category;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distanceKm = distanceKm;
        this.visitorLimit =  visitorLimit;
        this.visitorJoined = visitorJoined;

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

    @SerializedName("server_date")
    private String giveawayServerdate;

    @SerializedName("difference_seconds")
    private String giveawayDiffsecond;

    @SerializedName("contest_status")
    private String contestStatus;

    public String getWinType() {
        return winType;
    }

    public void setWinType(String winType) {
        this.winType = winType;
    }

    @SerializedName("win_type")
    private String winType;

    @SerializedName("hint")
    private String winHint;

    public String getTeamName1() {
        return teamName1;
    }

    public void setTeamName1(String teamName1) {
        this.teamName1 = teamName1;
    }

    public String getTeamName2() {
        return teamName2;
    }

    public void setTeamName2(String teamName2) {
        this.teamName2 = teamName2;
    }

    public String getTeamImage1() {
        return teamImage1;
    }

    public void setTeamImage1(String teamImage1) {
        this.teamImage1 = teamImage1;
    }

    public String getTeamImage2() {
        return teamImage2;
    }

    public void setTeamImage2(String teamImage2) {
        this.teamImage2 = teamImage2;
    }

    @SerializedName("team_one")
    private String teamName1;

    @SerializedName("team_two")
    private String teamName2;

    @SerializedName("team_one_image")
    private String teamImage1;

    @SerializedName("team_two_image")
    private String teamImage2;

    public String getWinInviter() {
        return winInviter;
    }

    public void setWinInviter(String winInviter) {
        this.winInviter = winInviter;
    }

    @SerializedName("inviter")
    private String winInviter;

    public String getTotalJoined() {
        return totalJoined;
    }

    public void setTotalJoined(String totalJoined) {
        this.totalJoined = totalJoined;
    }

    @SerializedName("total_joined_users")
    private String totalJoined;

    public String getPrizeAmount() {
        return prizeAmount;
    }

    public void setPrizeAmount(String prizeAmount) {
        this.prizeAmount = prizeAmount;
    }

    @SerializedName("prize_amount")
    private String prizeAmount;

    public String getGiveawayImage() {
        return giveawayImage;
    }

    public void setGiveawayImage(String giveawayImage) {
        this.giveawayImage = giveawayImage;
    }

    @SerializedName("giveaway_image")
    private String giveawayImage;

    public String getTotalUniqueJoined() {
        return totalUniqueJoined;
    }

    public void setTotalUniqueJoined(String totalUniqueJoined) {
        this.totalUniqueJoined = totalUniqueJoined;
    }


    public String getCreatorWinAmount() {
        return creatorWinAmount;
    }

    public void setCreatorWinAmount(String creatorWinAmount) {
        this.creatorWinAmount = creatorWinAmount;
    }

    @SerializedName("creator_winning_amount")
    private String creatorWinAmount;
    @SerializedName("total_unique_users_joined")
    private String totalUniqueJoined;

    public String getContestTypeNine() {
        return contestTypeNine;
    }

    public void setContestTypeNine(String contestTypeNine) {
        this.contestTypeNine = contestTypeNine;
    }


    @SerializedName("prize_value")
    private String contestTypeNine;


    public String getPageTitle() {
        return pageTitle;
    }

    public void setPageTitle(String pageTitle) {
        this.pageTitle = pageTitle;
    }

    public String getPageLink() {
        return pageLink;
    }

    public void setPageLink(String pageLink) {
        this.pageLink = pageLink;
    }

    public String getPageImage() {
        return pageImage;
    }

    public void setPageImage(String pageImage) {
        this.pageImage = pageImage;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    @SerializedName("page_title")
    private String pageTitle;

    @SerializedName("channel_link")
    private String pageLink;

    @SerializedName("channel_image")
    private String pageImage;

    @SerializedName("language")
    private String language;

    public String getChannelType() {
        return channelType;
    }

    public void setChannelType(String channelType) {
        this.channelType = channelType;
    }

    @SerializedName("channel_type")
    private String channelType;

    public String getWinTitle() {
        return winTitle;
    }

    public void setWinTitle(String winTitle) {
        this.winTitle = winTitle;
    }

    @SerializedName("title")
    private String winTitle;


    public String getCreatedbyid() {
        return createdbyid;
    }

    public void setCreatedbyid(String createdbyid) {
        this.createdbyid = createdbyid;
    }

    @SerializedName("created_by_id")
    private String createdbyid;

    public String getVerified() {
        return verified;
    }

    public void setVerified(String verified) {
        this.verified = verified;
    }

    @SerializedName("verified")
    private String verified;

    public String getPostlink() {
        return postlink;
    }

    public void setPostlink(String postlink) {
        this.postlink = postlink;
    }

    @SerializedName("postlink")
    private String postlink;

    public String getUserLimit() {
        return userLimit;
    }

    public void setUserLimit(String userLimit) {
        this.userLimit = userLimit;
    }

    @SerializedName("user_limit")
    private String userLimit;

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getWinningCode() {
        return winningCode;
    }

    public void setWinningCode(String winningCode) {
        this.winningCode = winningCode;
    }

    public String getWinnerAvailable() {
        return winnerAvailable;
    }

    public void setWinnerAvailable(String winnerAvailable) {
        this.winnerAvailable = winnerAvailable;
    }

    public String getResultPublished() {
        return resultPublished;
    }

    public void setResultPublished(String resultPublished) {
        this.resultPublished = resultPublished;
    }

    @SerializedName("password")
    private String password;


    @SerializedName("winning_code")
    private String winningCode;

    @SerializedName("winner_available")
    private String winnerAvailable;

    @SerializedName("result_published")
    private String resultPublished;


    public String getStatusDone() {
        return statusDone;
    }

    public void setStatusDone(String statusDone) {
        this.statusDone = statusDone;
    }

    @SerializedName("reward_done")
    private String statusDone;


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

    public String getJoinedCountSpcl() {
        return joinedCountSpcl;
    }

    public void setJoinedCountSpcl(String joinedCountSpcl) {
        this.joinedCountSpcl = joinedCountSpcl;
    }

    @SerializedName("joined_count")
    private String joinedCountSpcl;


    public String getConditions() {
        return conditions;
    }

    public void setConditions(String conditions) {
        this.conditions = conditions;
    }

    @SerializedName("conditions")
    private String conditions;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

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

    public String getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(String distanceKm) {
        this.distanceKm = distanceKm;
    }

    @SerializedName("category")
    private String category;

    @SerializedName("latitude")
    private String latitude;

    @SerializedName("longitude")
    private String longitude;

    @SerializedName("distance_km")
    private String distanceKm;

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









    public String getWinHint() {
        return winHint;
    }

    public void setWinHint(String winHint) {
        this.winHint = winHint;
    }

    public String getContestStatus() {
        return contestStatus;
    }

    public void setContestStatus(String contestStatus) {
        this.contestStatus = contestStatus;
    }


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

    public String getGiveawayServerdate() {
        return giveawayServerdate;
    }

    public void setGiveawayServerdate(String giveawayServerdate) {
        this.giveawayServerdate = giveawayServerdate;
    }

    public String getGiveawayDiffsecond() {
        return giveawayDiffsecond;
    }

    public void setGiveawayDiffsecond(String giveawayDiffsecond) {
        this.giveawayDiffsecond = giveawayDiffsecond;
    }


}
