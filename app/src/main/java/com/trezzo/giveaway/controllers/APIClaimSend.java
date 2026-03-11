package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelClaimSend;
import com.trezzo.giveaway.model.ModelRegistration;
import com.trezzo.giveaway.model.ModelUpdatePDF;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIClaimSend {

    Call<ModelClaimSend> call;

    public interface AuthResponseCallback {

        void onSuccess();
        void onError(String errorCode);
    }


    public void sendClaim(String userId,String amount,String transId,String comment, APIClaimSend.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().claimSend(userId,amount,transId,comment);
        call.enqueue(new Callback<ModelClaimSend>() {
            @Override
            public void onResponse(Call<ModelClaimSend> call, Response<ModelClaimSend> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelClaimSend modelPackageUpdate = response.body();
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
            public void onFailure(Call<ModelClaimSend> call, Throwable t) {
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