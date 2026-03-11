package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelParticipantOwn;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;
import com.trezzo.giveaway.repository.RepoParticipantOwn;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApiPartcipantOwn {
    Call<ModelParticipantOwn> call;

    public interface AuthResponseCallback {

        void onError(String errorCode);

        void onSuccess(List<RepoParticipantOwn> modifiedList, int totalpages, String totalCount, String winnerFlag, String winnerUserId);
    }

    public void getparticipantOwn(String uniqueId,String userId, int currentPage,ApiPartcipantOwn.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().participantOwn(uniqueId,userId,String.valueOf(currentPage));
        call.enqueue(new Callback<ModelParticipantOwn>() {
            @Override
            public void onResponse(Call<ModelParticipantOwn> call, Response<ModelParticipantOwn> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelParticipantOwn modelParticipantOwn = response.body();
                    if (modelParticipantOwn.getStatus() == Appconfig.TAG_SUCCESS) {

                        List<RepoParticipantOwn> modifiedList = Optional.ofNullable(response.body().getData())
                                .orElseGet(ArrayList::new)
                                .stream()
                                .collect(Collectors.toList());
                        // ✅ Check if any participant is a winner

                      //  callback.onSuccess(modifiedList, modelParticipantOwn.getTotalpages(), modelParticipantOwn.getTotalCount());

                        String winnerFlag = modifiedList.stream()
                                .anyMatch(item -> "1".equals(item.getIsWinner())) ? "1" : "0";

                        // Get the userId of the winner (first match)
                        String winnerUserId = modifiedList.stream()
                                .filter(item -> "1".equals(item.getIsWinner()))
                                .map(RepoParticipantOwn::getUserId)
                                .findFirst()
                                .orElse("0"); // default if no winner found


                        // Send winnerFlag along with the data
                        callback.onSuccess(modifiedList, modelParticipantOwn.getTotalpages(), modelParticipantOwn.getTotalCount(), winnerFlag,winnerUserId);


                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelParticipantOwn> call, Throwable t) {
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
