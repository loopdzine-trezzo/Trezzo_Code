package com.trezzo.giveaway.controllers;


import com.trezzo.giveaway.model.ModelGiveawayByUserId;
import com.trezzo.giveaway.repository.RepoGiveawayByUserId;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIGiveawayByUserId {

    Call<ModelGiveawayByUserId> call;

    String giveawayId, giveawayName, giveawayType, giveawayPdf, giveawayStartDate, giveawayServerDate, giveawayEndDate, giveawayWinType, giveawayWinHint, winInviter, team1Name, team2Name, team1Image, team2Image,
            joinedCount, contestTypeNine, pageTitle, pageImage, pageLink, language, channelType, winTitle, createdbyID,
            verified, postLink, isFirstTime, uniquejoinedCount, isSelfie, isSelfieImg,giveawayImage,
            creatorWinAmount,resultPublished,giveawayPassword,winnerCode,winnerAvailable,statusDone,joinedCountSpcl,userLimit,conditions,distancekm,latitude,longitude,visitorLimit,visitorJoined;

    public interface AuthResponseCallback {



        void onSuccess(List<RepoGiveawayByUserId> modifiedList, String giveawayId, String giveawayName,
                       String giveawayType, String giveawayPdf, String giveawayStartDate,
                       String giveawayServerDate, String giveawayEndDate, String giveawayWinType,
                       String giveawayWinHint, String winInviter, String team1Name, String team2Name,
                       String team1Image, String team2Image, String joinedCount, String contestTypeNine,
                       String pageTitle, String pageImage, String pageLink, String language, String channelType,
                       String winTitle, String createdbyID, String verified, String postLink, String isFirstTime,
                       String uniquejoinedCount, String isSelfie, String isSelfieImg, String giveawayImage,
                       String creatorWinAmount, String resultPublished, String giveawayPassword, String winnerCode,
                       String winnerAvailable, String statusDone, String joinedCountSpcl, String userLimit, String conditions,String distancekm,String latitude, String longitude,String visitorLimit, String visitorJoined);


        void onError(String errorCode);
    }

    public void getgiveawayByUserId(String userId, APIGiveawayByUserId.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().giveawayByUserId(userId);
        call.enqueue(new Callback<ModelGiveawayByUserId>() {
            @Override
            public void onResponse(Call<ModelGiveawayByUserId> call, Response<ModelGiveawayByUserId> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelGiveawayByUserId modelCheckGiveaway = response.body();
                    if (modelCheckGiveaway.getStatus() == Appconfig.TAG_SUCCESS) {

                        RepoGiveawayByUserId giveaway = modelCheckGiveaway.getData();
                        List<RepoGiveawayByUserId> modifiedList = new ArrayList<>();

//                        if (giveaway != null) {
//
//                        }

                        if (giveaway != null) {

                            modifiedList.add(giveaway);

                            giveawayId = giveaway.getGiveawayId();
                            giveawayName = giveaway.getGiveawayName();
                            giveawayType = giveaway.getGiveawayType();
                            giveawayPdf = giveaway.getGiveawayPdf();
                            giveawayStartDate = giveaway.getGiveawayStartdate();
                            giveawayServerDate = giveaway.getGiveawayServerdate();
                            giveawayEndDate = giveaway.getGiveawayEnddate();
                            giveawayWinType = giveaway.getGiveawayType();
                            giveawayWinHint = giveaway.getWinHint();
                            winInviter = giveaway.getWinInviter();

                            team1Name = giveaway.getTeamName1();
                            team2Name = giveaway.getTeamName2();
                            team1Image = giveaway.getTeamImage1();
                            team2Image = giveaway.getTeamImage2();
                            joinedCount = giveaway.getTotalJoined();

                            contestTypeNine = giveaway.getContestTypeNine();

                            pageTitle = giveaway.getPageTitle();
                            pageImage = giveaway.getPageImage();
                            pageLink = giveaway.getPageLink();
                            language = giveaway.getLanguage();
                            channelType = giveaway.getChannelType();

                            winTitle = giveaway.getWinTitle();
                            createdbyID = giveaway.getCreatedbyid();
                            verified = giveaway.getVerified();
                            postLink = giveaway.getPostlink();
                            isFirstTime = giveaway.getIsFirstTime();
                            uniquejoinedCount = giveaway.getTotalUniqueJoined();
                            isSelfie = giveaway.getIsSelfiUpdated();
                            isSelfieImg = giveaway.getSelfiImage();
                            giveawayImage =  giveaway.getGiveawayImage();
                            creatorWinAmount =  giveaway.getCreatorWinAmount();
                            resultPublished = giveaway.getResultPublished();

                            giveawayPassword = giveaway.getPassword();
                            winnerCode = giveaway.getWinningCode();
                            winnerAvailable = giveaway.getWinnerAvailable();
                            statusDone = giveaway.getStatusDone();
                            joinedCountSpcl = giveaway.getJoinedCountSpcl();
                            userLimit = giveaway.getUserLimit();
                            conditions = giveaway.getConditions();
                            distancekm = giveaway.getDistanceKm();
                            latitude = giveaway.getLatitude();
                            longitude = giveaway.getLongitude();
                            visitorLimit = giveaway.getVisitorLimit();
                            visitorJoined = giveaway.getVisitorJoined();


                        }

                        callback.onSuccess(modifiedList,giveawayId, giveawayName, giveawayType, giveawayPdf, giveawayStartDate, giveawayServerDate, giveawayEndDate, giveawayWinType, giveawayWinHint, winInviter, team1Name, team2Name, team1Image, team2Image,
                                joinedCount, contestTypeNine, pageTitle, pageImage, pageLink, language, channelType, winTitle, createdbyID,
                                verified, postLink, isFirstTime, uniquejoinedCount, isSelfie, isSelfieImg,giveawayImage,creatorWinAmount,resultPublished,giveawayPassword,
                                winnerCode,winnerAvailable,statusDone,joinedCountSpcl,userLimit,conditions,distancekm,latitude,longitude,visitorLimit,visitorJoined);

                    } else {

                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelGiveawayByUserId> call, Throwable t) {
                callback.onError("500");
            }
        });
    }

    public void cancelCall() {
        if (call != null && !call.isCanceled()) {
            call.cancel();
        }
    }

}
