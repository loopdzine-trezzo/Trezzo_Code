package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelCheckUser;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APICheckUser {

    Call<ModelCheckUser> call;

    public interface AuthResponseCallback {
        void onSuccess(String responseCode, String userId,String inviteCode, String userName, String emailId, String specialBuy);
        void onError(String responseCode);
    }

    public void getAuthResponse(String emailId, AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().checkuseremail(emailId);
        call.enqueue(new Callback<ModelCheckUser>() {
            @Override
            public void onResponse(Call<ModelCheckUser> call, Response<ModelCheckUser> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelCheckUser modelCheckUser = response.body();
                    if (modelCheckUser.getStatus() == Appconfig.TAG_SUCCESS) {
                       callback.onSuccess("200",modelCheckUser.getData().getUserId(),modelCheckUser.getData().getInviteCode(),modelCheckUser.getData().getUserName(),modelCheckUser.getData().getEmailId(),modelCheckUser.getData().getSpecialBuy());
                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelCheckUser> call, Throwable t) {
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
