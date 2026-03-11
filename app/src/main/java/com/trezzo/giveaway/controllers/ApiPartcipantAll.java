package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelParticipantAll;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;
import com.trezzo.giveaway.repository.RepoParticipantAll;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApiPartcipantAll {
    Call<ModelParticipantAll> call;

    public interface AuthResponseCallback {

        void onError(String errorCode);

        void onSuccess(List<RepoParticipantAll> modifiedList, int totalpages, String totalCount, String uniqueCount);
    }

    public void getparticipantAll(String uniqueId,String userId, int currentPage,ApiPartcipantAll.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().participantAll(uniqueId,userId,String.valueOf(currentPage));
        call.enqueue(new Callback<ModelParticipantAll>() {
            @Override
            public void onResponse(Call<ModelParticipantAll> call, Response<ModelParticipantAll> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelParticipantAll modelParticipantAll = response.body();
                    if (modelParticipantAll.getStatus() == Appconfig.TAG_SUCCESS) {

                        List<RepoParticipantAll> modifiedList = Optional.ofNullable(response.body().getData())
                                .orElseGet(ArrayList::new)
                                .stream()
                                .collect(Collectors.toList());

                        callback.onSuccess(modifiedList, modelParticipantAll.getTotalpages(), modelParticipantAll.getTotalCount(),modelParticipantAll.getUniqueUserCount());

                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelParticipantAll> call, Throwable t) {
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
