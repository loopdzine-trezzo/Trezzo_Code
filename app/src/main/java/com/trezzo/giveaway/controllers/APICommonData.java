package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelCommonData;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APICommonData {

    Call<ModelCommonData> call;


    public interface AuthResponseCallback {
        void onSuccess(String shareValue, String shareThreshold, String actualThreshold, String referralThreshold, String referralCommision, String idreferralCommision, String referalUpi, String firebasetrigger, String updateMinimum, String updateMaximum,String referalupiFirst,String distance, String latitude, String longitude, String creatorRange, String creatorOther, String winnerRange, String winnerOther);
        void onError(String errorCode);
    }

    public void getcommonData(APICommonData.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().commonData();
        call.enqueue(new Callback<ModelCommonData>() {
            @Override
            public void onResponse(Call<ModelCommonData> call, Response<ModelCommonData> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelCommonData modelCommonData = response.body();
                    if (modelCommonData.getStatus() == Appconfig.TAG_SUCCESS) {
                        callback.onSuccess(modelCommonData.getData().getShareValue(),modelCommonData.getData().getShareThreshold(),modelCommonData.getData().getActualThreshold(),modelCommonData.getData().getReferralThreshold(),modelCommonData.getData().getReferralCommision(),modelCommonData.getData().getIdreferralCommision(),modelCommonData.getData().getReferalUpi(),modelCommonData.getData().getFirebasetrigger(),modelCommonData.getData().getUpdateMinimum(),modelCommonData.getData().getUpdateMaximum(),modelCommonData.getData().getReferalupifirst(),modelCommonData.getData().getDistance(),modelCommonData.getData().getLatitude(),modelCommonData.getData().getLongitude(),modelCommonData.getData().getCreatorRange(),modelCommonData.getData().getCreatorOther(),modelCommonData.getData().getWinnerRange(),modelCommonData.getData().getWinnerOther());

                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelCommonData> call, Throwable t) {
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
