package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelRegistration;
import com.trezzo.giveaway.model.ModelUpdateName;
import com.trezzo.giveaway.model.ModelUpdateProfile;
import com.trezzo.giveaway.repository.RepoUpdateName;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApiUpdateName {

    Call<ModelUpdateName> call;

    public interface AuthResponseCallback {

        void onSuccess(String userID, String userName, String inviteCode, String emailID);
        void onError(String errorCode);
    }


    public void getUpdateName(String userId,String userName, ApiUpdateName.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().updateName(userId,userName);
        call.enqueue(new Callback<ModelUpdateName>() {
            @Override
            public void onResponse(Call<ModelUpdateName> call, Response<ModelUpdateName> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelUpdateName modelPackageUpdate = response.body();
                    if (modelPackageUpdate.getStatus() == Appconfig.TAG_SUCCESS) {
                        List<RepoUpdateName> users = modelPackageUpdate.getData();


                        if (users != null && !users.isEmpty()) {
                            RepoUpdateName user = users.get(0);

                            callback.onSuccess(
                                    String.valueOf(user.getUserId()),
                                    user.getUserName(),
                                    user.getInvitationCode(),
                                    user.getEmialID()
                            );
                        }

                        } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelUpdateName> call, Throwable t) {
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