package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelClaimHistory;
import com.trezzo.giveaway.model.ModelReferral;
import com.trezzo.giveaway.repository.RepoClaimHistory;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIClaimHistory {
    Call<ModelClaimHistory> call;

    public interface AuthResponseCallback {

        void onError(String errorCode);

        void onSuccess(List<RepoClaimHistory> modifiedList,String totalRecord, int totalPage);
    }

    public void getcalimhistory(String userId, int currentPage,APIClaimHistory.AuthResponseCallback callback) {



        call = APIClient.getInstance().getApi().claimHistory(userId,String.valueOf(currentPage));
        call.enqueue(new Callback<ModelClaimHistory>() {
            @Override
            public void onResponse(Call<ModelClaimHistory> call, Response<ModelClaimHistory> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelClaimHistory modelClaimHistory = response.body();
                    if (modelClaimHistory.getStatus() == Appconfig.TAG_SUCCESS) {

                        List<RepoClaimHistory> modifiedList = Optional.ofNullable(response.body().getData())
                                .orElseGet(ArrayList::new)
                                .stream()
                                .collect(Collectors.toList());

                        callback.onSuccess(modifiedList,modelClaimHistory.getTotalRecord(), Integer.parseInt(modelClaimHistory.getTotalPage()));
                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelClaimHistory> call, Throwable t) {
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