package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelReferral;
import com.trezzo.giveaway.repository.RepoReferral;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIReferrals {
    Call<ModelReferral> call;

    public interface AuthResponseCallback {

        void onError(String errorCode);

        void onSuccess(List<RepoReferral> modifiedList, String totalMyRefferal, String totalRecord, int totalPage);
    }

    public void getreferral(String userId, int currentPage,APIReferrals.AuthResponseCallback callback) {



        call = APIClient.getInstance().getApi().referrallist(userId,String.valueOf(currentPage));
        call.enqueue(new Callback<ModelReferral>() {
            @Override
            public void onResponse(Call<ModelReferral> call, Response<ModelReferral> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelReferral modelReferral = response.body();
                    if (modelReferral.getStatus() == Appconfig.TAG_SUCCESS) {

                        List<RepoReferral> modifiedList = Optional.ofNullable(response.body().getData())
                                .orElseGet(ArrayList::new)
                                .stream()
                                .collect(Collectors.toList());

                        callback.onSuccess(modifiedList,modelReferral.getTotalMyreferalCount(),modelReferral.getTotalRecord(), Integer.parseInt(modelReferral.getTotalPage()));
                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelReferral> call, Throwable t) {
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