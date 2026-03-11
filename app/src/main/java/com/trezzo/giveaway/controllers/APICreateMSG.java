package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelRegistration;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APICreateMSG {
    Call<ModelRegistration> call;
    public interface AuthResponseCallback {
        void onResponse(String responseCode);
        void onError(String responseCode);
    }

    public void getCreateMessageResponse(String userId,String giveawayId,String commentType,String comment, String image, String extension, APICreateMSG.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().createComment(userId,giveawayId,commentType,comment, image, extension);
        call.enqueue(new Callback<ModelRegistration>() {
            @Override
            public void onResponse(Call<ModelRegistration> call, Response<ModelRegistration> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelRegistration modelRegistration = response.body();
                    if (modelRegistration.getStatus() == Appconfig.TAG_SUCCESS) {
                        callback.onResponse("200");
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
