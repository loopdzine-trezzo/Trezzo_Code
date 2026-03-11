package com.trezzo.giveaway.controllers;


import com.trezzo.giveaway.model.ModelFollowing;
import com.trezzo.giveaway.repository.RepoFollowing;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIFollowingList {

    Call<ModelFollowing> call;

    public interface AuthResponseCallback {

        void onError(String errorCode);

        void onSuccess(List<RepoFollowing> modifiedList, String totalRecord, int totalPage);
    }

    public void getFollowingList(String userId, int currentPage,APIFollowingList.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().myfollowing(userId,String.valueOf(currentPage));
        call.enqueue(new Callback<ModelFollowing>() {
            @Override
            public void onResponse(Call<ModelFollowing> call, Response<ModelFollowing> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelFollowing modelFollowing = response.body();
                    if (modelFollowing.getStatus() == Appconfig.TAG_SUCCESS) {

                        List<RepoFollowing> modifiedList = Optional.ofNullable(response.body().getData())
                                .orElseGet(ArrayList::new)
                                .stream()
                                .collect(Collectors.toList());

                        // Send winnerFlag along with the data
                        callback.onSuccess(modifiedList,modelFollowing.getTotalRecord(), Integer.parseInt(modelFollowing.getTotalPage()));


                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelFollowing> call, Throwable t) {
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