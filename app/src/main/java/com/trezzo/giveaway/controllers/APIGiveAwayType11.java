package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelGiveawayContest;
import com.trezzo.giveaway.repository.RepoGiveawayComplete;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIGiveAwayType11 {

    Call<ModelGiveawayContest> call;



    public interface AuthResponseCallback {

        void onError(String errorCode);

        void onSuccess(List<RepoGiveawayContest> modifiedList);
    }

    public void getapigiveawayType11(final String savetypeDecision, APIGiveAwayType11.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().giveawaycontesttype(savetypeDecision);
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

                            callback.onSuccess(modifiedList);


                    } else {
                        callback.onError("400"); // API status not success
                    }
                } else {
                    callback.onError("401"); // Response failed or empty
                }
            }

            @Override
            public void onFailure(Call<ModelGiveawayContest> call, Throwable t) {
                callback.onError("500"); // Network or server error
            }
        });
    }


}
