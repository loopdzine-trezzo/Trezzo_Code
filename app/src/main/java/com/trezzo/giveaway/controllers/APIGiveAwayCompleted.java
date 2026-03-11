package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelGiveawayComplete;
import com.trezzo.giveaway.repository.RepoGiveawayComplete;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIGiveAwayCompleted {
    Call<ModelGiveawayComplete> call;

    public interface AuthResponseCallback {

        void onError(String errorCode);

        void onSuccess(List<RepoGiveawayComplete> modifiedList,int totalpages, String totalCount);
    }

    public void getapigiveawaycomplete(String filter,int currentPage, APIGiveAwayCompleted.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().giveawaycomplete(filter,String.valueOf(currentPage));
        call.enqueue(new Callback<ModelGiveawayComplete>() {
            @Override
            public void onResponse(Call<ModelGiveawayComplete> call, Response<ModelGiveawayComplete> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelGiveawayComplete modelGiveawayContest = response.body();
                    if (modelGiveawayContest.getStatus() == Appconfig.TAG_SUCCESS) {

                        List<RepoGiveawayComplete> modifiedList = Optional.ofNullable(response.body().getData())
                                .orElseGet(ArrayList::new)
                                .stream()
                                .collect(Collectors.toList());

                        callback.onSuccess(modifiedList,modelGiveawayContest.getTotalpages(), modelGiveawayContest.getTotalCount());

                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelGiveawayComplete> call, Throwable t) {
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