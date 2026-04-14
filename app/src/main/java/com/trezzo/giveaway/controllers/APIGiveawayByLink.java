package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelGiveawayByLink;
import com.trezzo.giveaway.repository.RepoGiveawayByLink;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIGiveawayByLink {

    Call<ModelGiveawayByLink> call;

    String giveawayId, giveawayName, giveawayType, giveawayPdf, giveawayStartDate, giveawayServerDate, giveawayEndDate, giveawayWinType, giveawayWinHint, winInviter, team1Name, team2Name, team1Image, team2Image,
            joinedCount, contestTypeNine, pageTitle, pageImage, pageLink, language, channelType, winTitle, createdbyID,
            verified, postLink, isFirstTime, uniquejoinedCount, isSelfie, isSelfieImg,giveawayImage,
            creatorWinAmount,resultPublished,giveawayPassword,winnerCode,winnerAvailable,statusDone,joinedCountSpcl,userLimit;

    public interface AuthResponseCallback {



        void onSuccess(List<RepoGiveawayByLink> modifiedList,String giveawayId, String giveawayName,
                       String giveawayType, String giveawayPdf, String giveawayStartDate,
                       String giveawayServerDate, String giveawayEndDate, String giveawayWinType,
                       String giveawayWinHint, String winInviter, String team1Name, String team2Name,
                       String team1Image, String team2Image, String joinedCount, String contestTypeNine,
                       String pageTitle, String pageImage, String pageLink, String language, String channelType,
                       String winTitle, String createdbyID, String verified, String postLink, String isFirstTime,
                       String uniquejoinedCount, String isSelfie, String isSelfieImg, String giveawayImage,
                       String creatorWinAmount, String resultPublished,String giveawayPassword, String winnerCode,
                       String winnerAvailable, String statusDone, String joinedCountSpcl, String userLimit);


        void onError(String errorCode);
    }

    public void getgiveawayByLink(String channelLink, APIGiveawayByLink.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().giveawayByLink(channelLink);
        call.enqueue(new Callback<ModelGiveawayByLink>() {
            @Override
            public void onResponse(Call<ModelGiveawayByLink> call, Response<ModelGiveawayByLink> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelGiveawayByLink modelCheckGiveaway = response.body();
                    if (modelCheckGiveaway.getStatus() == Appconfig.TAG_SUCCESS) {

                        RepoGiveawayByLink giveaway = modelCheckGiveaway.getData();
                        List<RepoGiveawayByLink> modifiedList = new ArrayList<>();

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


                        }

                        callback.onSuccess(modifiedList,giveawayId, giveawayName, giveawayType, giveawayPdf, giveawayStartDate, giveawayServerDate, giveawayEndDate, giveawayWinType, giveawayWinHint, winInviter, team1Name, team2Name, team1Image, team2Image,
                                joinedCount, contestTypeNine, pageTitle, pageImage, pageLink, language, channelType, winTitle, createdbyID,
                                verified, postLink, isFirstTime, uniquejoinedCount, isSelfie, isSelfieImg,giveawayImage,creatorWinAmount,resultPublished,giveawayPassword,
                                winnerCode,winnerAvailable,statusDone,joinedCountSpcl,userLimit);

                    } else {

                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelGiveawayByLink> call, Throwable t) {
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
