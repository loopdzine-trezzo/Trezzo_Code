package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelCreateGiveaway;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APICreateGiveawaySuper {
    Call<ModelCreateGiveaway> call;

    public interface AuthResponseCallback {
        void onResponse(String responseCode);
        void onError(String responseCode);
    }

    public void createGiveawaySuper(String userId, String giveawayName,String endDate, String language, String prizeAmount, String channelType, String channelLink, String winningNumber, String pdfPassword, String pdfFile, String verified,String title, String postLink, String condition,String channelImage, String contestType,String isFirstTime,String resultType,String userLimit,String creatorWinning,String shopImage,String shopImageExt,String latitude, String longitude,String category,String visitorLimit,String hintGmail, APICreateGiveawaySpecial.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().createGiveawaySuper(userId,giveawayName,endDate,language,prizeAmount,channelType,channelLink,winningNumber,pdfPassword,pdfFile, verified, title, postLink, condition,"",contestType,isFirstTime, resultType, userLimit, creatorWinning,shopImage,shopImageExt,latitude,longitude,category,visitorLimit,hintGmail);
        call.enqueue(new Callback<ModelCreateGiveaway>() {
            @Override
            public void onResponse(Call<ModelCreateGiveaway> call, Response<ModelCreateGiveaway> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelCreateGiveaway modelCreateGiveaway = response.body();
                    if (modelCreateGiveaway.getStatus() == Appconfig.TAG_SUCCESS) {
                        callback.onResponse("200");
                    } else {

                        callback.onError(modelCreateGiveaway.getMessage());
                    }
                } else {
                    callback.onError("400");
                }
            }

            @Override
            public void onFailure(Call<ModelCreateGiveaway> call, Throwable t) {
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
