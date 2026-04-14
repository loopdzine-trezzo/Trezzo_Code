package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelUpdateQR;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIUpdateQRCode {

    Call<ModelUpdateQR> call;

    public interface AuthResponseCallback {

        void onSuccess();
        void onError(String errorCode);
    }


    public void getupdateQRCode( String packagedata, APIUpdateQRCode.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().updateQRCode(packagedata);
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