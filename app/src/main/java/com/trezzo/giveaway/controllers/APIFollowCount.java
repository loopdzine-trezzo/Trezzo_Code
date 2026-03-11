package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelFollowInfo;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIFollowCount {

    Call<ModelFollowInfo> call;



    public interface AuthResponseCallback {

        void onSuccess(String followingCount, String followerCount,String userName);
        void onError(String errorCode);
    }


    public void getFollowCount(String userId,APIFollowCount.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().userFollowCount(userId);
        call.enqueue(new Callback<ModelFollowInfo>() {
            @Override
            public void onResponse(Call<ModelFollowInfo> call, Response<ModelFollowInfo> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelFollowInfo modelFollowInfo = response.body();
                    if (modelFollowInfo.getStatus() == Appconfig.TAG_SUCCESS) {
                        callback.onSuccess(modelFollowInfo.getFollowingCount(),modelFollowInfo.getFollowerCount(),modelFollowInfo.getUserName());
                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelFollowInfo> call, Throwable t) {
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