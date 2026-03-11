package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelDeductTicket;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApiDeductTicket {
    Call<ModelDeductTicket> call;

    public interface AuthResponseCallback {
        void onSuccess(String responseCode);
        void onError(String responseCode,String message);
    }

    public void getDeductResponse(String userid, String ticket, ApiDeductTicket.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().deductTicket(userid,ticket);
        call.enqueue(new Callback<ModelDeductTicket>() {
            @Override
            public void onResponse(Call<ModelDeductTicket> call, Response<ModelDeductTicket> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelDeductTicket modelJoinGiveAway = response.body();
                    if (modelJoinGiveAway.getStatus() == Appconfig.TAG_SUCCESS) {
                        callback.onSuccess("200");
                    } else {
                        callback.onError("400",response.body().getMessage());
                    }
                } else {
                    callback.onError("401","");
                }
            }

            @Override
            public void onFailure(Call<ModelDeductTicket> call, Throwable t) {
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
