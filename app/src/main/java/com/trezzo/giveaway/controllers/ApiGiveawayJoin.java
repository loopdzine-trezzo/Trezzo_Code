package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelJoinGiveAway;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApiGiveawayJoin {

    Call<ModelJoinGiveAway> call;

    public interface AuthResponseCallback {
        void onSuccess(String responseCode, String Credited);
        void onError(String responseCode,String message);
    }

    public void getJoinResponse(String id,String userid, String predictioncode,String visitorValue, ApiGiveawayJoin.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().joingiveaway(id,userid,predictioncode,visitorValue);
        call.enqueue(new Callback<ModelJoinGiveAway>() {
            @Override
            public void onResponse(Call<ModelJoinGiveAway> call, Response<ModelJoinGiveAway> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelJoinGiveAway modelJoinGiveAway = response.body();
                    if (modelJoinGiveAway.getStatus() == Appconfig.TAG_SUCCESS) {
                        callback.onSuccess("200",response.body().getCredited());
                    } else {
                        callback.onError("400",response.body().getMessage());
                    }
                } else {
                    callback.onError("401","");
                }
            }

            @Override
            public void onFailure(Call<ModelJoinGiveAway> call, Throwable t) {
                callback.onError("500","");
            }
        });
    }

    public void cancelCall() {
        if (call != null && !call.isCanceled()) {
            call.cancel();
        }
    }
}