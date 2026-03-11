package com.trezzo.giveaway.controllers;



import com.trezzo.giveaway.model.ModelFirebaseData;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIFirebase {

    Call<ModelFirebaseData> call;


    public interface AuthResponseCallback {
        void onSuccess(String responseCode, String loginAuth, String notifyAlert, String alertTitle, String alertContent, String registrationBlock);
        void onError(String errorCode);
    }

    public void getsignupBlock(AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().firebaseData();
        call.enqueue(new Callback<ModelFirebaseData>() {
            @Override
            public void onResponse(Call<ModelFirebaseData> call, Response<ModelFirebaseData> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelFirebaseData modelFirebaseData = response.body();
                    if (modelFirebaseData.getStatus() == Appconfig.TAG_SUCCESS) {
                        callback.onSuccess("200",modelFirebaseData.getData().getLoginAuth(),modelFirebaseData.getData().getNotifyAlert(),modelFirebaseData.getData().getAlertTitle(),modelFirebaseData.getData().getAlertContent(),modelFirebaseData.getData().getRegistrationBlock());

                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelFirebaseData> call, Throwable t) {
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
