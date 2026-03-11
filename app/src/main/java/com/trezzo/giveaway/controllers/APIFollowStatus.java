package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelFollowStatus;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIFollowStatus {

    Call<ModelFollowStatus> call;



    public interface AuthResponseCallback {

        void onSuccess(String isFollowing);
        void onError(String errorCode);
    }


    public void checkfollowRequest(String followerId,String followingId, APIFollowStatus.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().checkFollowStatus(followerId, followingId);
        call.enqueue(new Callback<ModelFollowStatus>() {
            @Override
            public void onResponse(Call<ModelFollowStatus> call, Response<ModelFollowStatus> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelFollowStatus modelPackageUpdate = response.body();
                    if (modelPackageUpdate.getStatus() == Appconfig.TAG_SUCCESS) {
                        callback.onSuccess(modelPackageUpdate.getIsFollowing());
                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelFollowStatus> call, Throwable t) {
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