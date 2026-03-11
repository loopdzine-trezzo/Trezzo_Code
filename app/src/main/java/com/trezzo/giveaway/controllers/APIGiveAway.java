package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelGiveawayContest;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;
import com.trezzo.giveaway.repository.RepoGiveawayContest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIGiveAway {
    Call<ModelGiveawayContest> call;



    public interface AuthResponseCallback {

        void onError(String errorCode);

        void onSuccess(List<RepoGiveawayContest> modifiedList);
    }

    public void getapigiveaway(final String savetypeDecision,APIGiveAway.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().giveawaycontestlist1();
        call.enqueue(new Callback<ModelGiveawayContest>() {
            @Override
            public void onResponse(Call<ModelGiveawayContest> call, Response<ModelGiveawayContest> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelGiveawayContest modelGiveawayContest = response.body();
                    if (modelGiveawayContest.getStatus() == Appconfig.TAG_SUCCESS) {

                        // Default to "0" if null
                        String safeSaveType = (savetypeDecision == null) ? "0" : savetypeDecision;

                        List<RepoGiveawayContest> modifiedList = Optional.ofNullable(response.body().getData())
                                .orElseGet(ArrayList::new)
                                .stream()
                                // Filter only if safeSaveType is "1"
                                //.filter(item -> !(safeSaveType.equals("1") && "6".equals(item.getGiveawayType())))

                                // Filter out unwanted giveaway types
                                .filter(item -> {
                                    // Exclude type "6" if safeSaveType is "1"
                                    if ("1".equals(safeSaveType) && "6".equals(item.getGiveawayType())) {
                                        return false;
                                    }
                                    // Exclude type "7" always
                                    //return !"7".equals(item.getGiveawayType());
                                    // Exclude types "7" and "11"
                                    return !"15".equals(item.getGiveawayType()) && !"11".equals(item.getGiveawayType());

                                })

                                .collect(Collectors.toList());

                        callback.onSuccess(modifiedList);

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