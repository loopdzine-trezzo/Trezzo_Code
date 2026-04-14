package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelUpdateQR;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.http.Field;

public class APIUpdateOfferId {

    Call<ModelUpdateQR> call;

    public interface AuthResponseCallback {

        void onSuccess();
        void onError(String errorCode);
    }

    public void getupdateOfferId (String packagedata,String customerName,String businessName,String visitsRequired,
                                  String minAmount,String rewardValue,String phoneNo,String emailId,String currentVisits, APIUpdateOfferId.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().updateOfferId(packagedata,customerName,businessName,visitsRequired,minAmount,rewardValue,phoneNo,emailId,currentVisits);
        call.enqueue(new Callback<ModelUpdateQR>() {
            @Override
            public void onResponse(Call<ModelUpdateQR> call, Response<ModelUpdateQR> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelUpdateQR modelPackageUpdate = response.body();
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
            public void onFailure(Call<ModelUpdateQR> call, Throwable t) {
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