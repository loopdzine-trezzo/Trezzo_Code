package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelUpdateProfile;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApiUpdateProfile {

    Call<ModelUpdateProfile> call;

    public interface AuthResponseCallback {

        void onSuccess();
        void onError(String errorCode);
    }


    public void getUpdateProfile(String userId,String specialBuy,String claimStatus, ApiUpdateProfile.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().updateProfile(userId,specialBuy,claimStatus);
        call.enqueue(new Callback<ModelUpdateProfile>() {
            @Override
            public void onResponse(Call<ModelUpdateProfile> call, Response<ModelUpdateProfile> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelUpdateProfile modelPackageUpdate = response.body();
                    if (modelPackageUpdate.getStatus() == Appconfig.TAG_SUCCESS) {
                        callback.onSuccess();
                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelUpdateProfile> call, Throwable t) {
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