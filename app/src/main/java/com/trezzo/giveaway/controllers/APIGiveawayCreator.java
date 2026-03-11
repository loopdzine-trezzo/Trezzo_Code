package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelGiveawayContest;
import com.trezzo.giveaway.model.ModelParticipantOwn;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.repository.RepoParticipantOwn;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIGiveawayCreator {

    Call<ModelGiveawayContest> call;

    public interface AuthResponseCallback {

        void onError(String errorCode);

        void onSuccess(List<RepoGiveawayContest> modifiedList, int totalpages, String totalCount);
    }

    public void getCreatorList(String contestType, int currentPage,APIGiveawayCreator.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().giveawayCreator(contestType,String.valueOf(currentPage));
        call.enqueue(new Callback<ModelGiveawayContest>() {
            @Override
            public void onResponse(Call<ModelGiveawayContest> call, Response<ModelGiveawayContest> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelGiveawayContest modelGiveawayContest = response.body();
                    if (modelGiveawayContest.getStatus() == Appconfig.TAG_SUCCESS) {

                        List<RepoGiveawayContest> modifiedList = Optional.ofNullable(response.body().getData())
                                .orElseGet(ArrayList::new)
                                .stream()
                                .collect(Collectors.toList());


                        // Send winnerFlag along with the data
                        callback.onSuccess(modifiedList, modelGiveawayContest.getTotalpages(), modelGiveawayContest.getTotalCount());


                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelGiveawayContest> call, Throwable t) {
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
