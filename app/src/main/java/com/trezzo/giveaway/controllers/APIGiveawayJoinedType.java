package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelGiveawayContest;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIGiveawayJoinedType {

    Call<ModelGiveawayContest> call;



    public interface AuthResponseCallback {

        void onError(String errorCode);

        void onSuccess(List<RepoGiveawayContest> modifiedList, int totalpages, String totalCount);
    }

    public void getapigiveawayType15(final String savetypeDecision, String saveUserID,int currentPage,APIGiveawayJoinedType.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().joinedGiveaway(saveUserID,String.valueOf(currentPage));
        call.enqueue(new Callback<ModelGiveawayContest>() {
            @Override
            public void onResponse(Call<ModelGiveawayContest> call, Response<ModelGiveawayContest> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelGiveawayContest modelGiveawayContest = response.body();
                    if (modelGiveawayContest.getStatus() == Appconfig.TAG_SUCCESS) {

                        // Default to "0" if null
                        String safeSaveType = (savetypeDecision == null) ? "0" : savetypeDecision;

                        // Get the data list safely
                        List<RepoGiveawayContest> modifiedList = Optional.ofNullable(response.body().getData())
                                .orElseGet(ArrayList::new);

                        // Apply both filters:
                        // 1. Exclude giveawayType == 6 if safeSaveType == "1"
                        // 2. Only include contestType == 7
                        List<RepoGiveawayContest> filteredList = modifiedList.stream()
                                .filter(item -> !(safeSaveType.equals("1") && "6".equals(item.getGiveawayType())))
                                .filter(item ->
                                        "15".equals(item.getGiveawayType()) ||"16".equals(item.getGiveawayType()) ||
                                                "18".equals(item.getGiveawayType())||
                                                "17".equals(item.getGiveawayType())||
                                                "19".equals(item.getGiveawayType()) || "20".equals(item.getGiveawayType()))
                                .collect(Collectors.toList());

                        // Collections.shuffle(filteredList); // 🔀 randomize order

                        if (filteredList.isEmpty()) {
                            callback.onError("404"); // No contest_type 7 found
                        } else {
                            callback.onSuccess(filteredList,modelGiveawayContest.getTotalpages(), modelGiveawayContest.getTotalCount());
                        }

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

