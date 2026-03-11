package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelUpdatePDF;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIFollowRequest {

    Call<ModelUpdatePDF> call;



    public interface AuthResponseCallback {

        void onSuccess();
        void onError(String errorCode);
    }


    public void sendfollowRequest(String followerId,String followingId, APIFollowRequest.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().followRequest(followerId, followingId);
        call.enqueue(new Callback<ModelUpdatePDF>() {
            @Override
            public void onResponse(Call<ModelUpdatePDF> call, Response<ModelUpdatePDF> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelUpdatePDF modelPackageUpdate = response.body();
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
            public void onFailure(Call<ModelUpdatePDF> call, Throwable t) {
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