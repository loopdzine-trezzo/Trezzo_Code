package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelProfile;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIProfile {
    Call<ModelProfile> call;
    public interface AuthResponseCallback {

        void onSuccess(String userName, String userEmail, String specialBuy, String testValue, String availableBalance,String claimStatus, String tickerBalance, String transfer_percentage);
        void onError(String errorCode);
    }

    public void getprofileResponse(String userId, APIProfile.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().myprofileApi(userId);
        call.enqueue(new Callback<ModelProfile>() {
            @Override
            public void onResponse(Call<ModelProfile> call, Response<ModelProfile> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelProfile modelProfile = response.body();
                    if (modelProfile.getStatus() == Appconfig.TAG_SUCCESS) {
                        callback.onSuccess(modelProfile.getData().getUserName(),modelProfile.getData().getEmailId(),modelProfile.getData().getSpecialBuy(),modelProfile.getData().getTestValue(),modelProfile.getData().getPrimeCoinsInr(),modelProfile.getData().getClaimStatus(),modelProfile.getData().getTicketBalance(),modelProfile.getData().getTransferPercentage());
                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelProfile> call, Throwable t) {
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