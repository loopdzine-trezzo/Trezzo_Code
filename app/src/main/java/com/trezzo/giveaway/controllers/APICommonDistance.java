package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelCommonDistance;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APICommonDistance {

    Call<ModelCommonDistance> call;


    public interface AuthResponseCallback {
        void onSuccess(String latitudeDistance, String longitudeDistance, String latitudeOtherDistance, String longitudeOtherDistance, String rangeAdmin, String rangeOther);
        void onError(String errorCode);
    }

    public void getcommonDistance(APICommonDistance.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().commonDistance();
        call.enqueue(new Callback<ModelCommonDistance>() {
            @Override
            public void onResponse(Call<ModelCommonDistance> call, Response<ModelCommonDistance> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelCommonDistance modelCommonData = response.body();
                    if (modelCommonData.getStatus() == Appconfig.TAG_SUCCESS) {
                        callback.onSuccess(modelCommonData.getData().getLatitudeDistance(),modelCommonData.getData().getLongitudeDistance(),modelCommonData.getData().getLatitudeOtherDistance(),modelCommonData.getData().getLaongitudeOtherDistance(),modelCommonData.getData().getRangeAdmin(),modelCommonData.getData().getRangeOther());

                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelCommonDistance> call, Throwable t) {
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