package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelRegistration;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIRegister {
    Call<ModelRegistration> call;
    public interface AuthResponseCallback {
        void onResponse(String responseCode,String userId, String inviteCode, String userName,String emailId);
        void onError(String responseCode);
    }

    public void getRegisterResponse(String emailId,String userName, String inviteCode,String deviceId, String latitude,String longitude,String state, String country, APIRegister.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().registerApi("",emailId,userName,userName,inviteCode,deviceId,latitude,longitude,state,country);
        call.enqueue(new Callback<ModelRegistration>() {
            @Override
            public void onResponse(Call<ModelRegistration> call, Response<ModelRegistration> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelRegistration modelRegistration = response.body();
                    if (modelRegistration.getStatus() == Appconfig.TAG_SUCCESS) {
                        callback.onResponse("200",modelRegistration.getData().getUserId(),modelRegistration.getData().getInvitationCode(),modelRegistration.getData().getUserName(),modelRegistration.getData().getEmailId());
                    } else {

                        callback.onError(modelRegistration.getMessage());
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelRegistration> call, Throwable t) {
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
