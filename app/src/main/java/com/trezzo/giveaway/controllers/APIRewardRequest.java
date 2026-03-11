package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelRegistration;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIRewardRequest {

    Call<ModelRegistration> call;

    public interface AuthResponseCallback {

        void onSuccess();
        void onError(String errorCode);
    }


    public void requestReward(String userId, APIRewardRequest.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().updaterewardstatus(userId);
        call.enqueue(new Callback<ModelRegistration>() {
            @Override
            public void onResponse(Call<ModelRegistration> call, Response<ModelRegistration> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelRegistration modelPackageUpdate = response.body();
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
            public void onFailure(Call<ModelRegistration> call, Throwable t) {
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