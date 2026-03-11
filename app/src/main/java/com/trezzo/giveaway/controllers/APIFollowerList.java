package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelFollowers;
import com.trezzo.giveaway.repository.RepoFollowers;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIFollowerList {

    Call<ModelFollowers> call;

    public interface AuthResponseCallback {

        void onError(String errorCode);

        void onSuccess(List<RepoFollowers> modifiedList, String totalRecord, int totalPage);
    }

    public void getFolloweList(String userId, int currentPage,APIFollowerList.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().myfollowers(userId,String.valueOf(currentPage));
        call.enqueue(new Callback<ModelFollowers>() {
            @Override
            public void onResponse(Call<ModelFollowers> call, Response<ModelFollowers> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelFollowers modelFollowers = response.body();
                    if (modelFollowers.getStatus() == Appconfig.TAG_SUCCESS) {

                        List<RepoFollowers> modifiedList = Optional.ofNullable(response.body().getData())
                                .orElseGet(ArrayList::new)
                                .stream()
                                .collect(Collectors.toList());

                        // Send winnerFlag along with the data
                        callback.onSuccess(modifiedList,modelFollowers.getTotalRecord(), Integer.parseInt(modelFollowers.getTotalPage()));


                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelFollowers> call, Throwable t) {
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
