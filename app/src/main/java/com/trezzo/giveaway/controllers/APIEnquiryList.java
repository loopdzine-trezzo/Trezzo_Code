package com.trezzo.giveaway.controllers;

import com.trezzo.giveaway.model.ModelGiveawayMessage;
import com.trezzo.giveaway.repository.RepoGiveawayEnquiry;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APIEnquiryList {
    Call<ModelGiveawayMessage> call;

    public interface AuthResponseCallback {

        void onError(String errorCode);

        void onSuccess(List<RepoGiveawayEnquiry> modifiedList, String idVerify);
    }

    public void getmessageList(String giveawayID, APIEnquiryList.AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().messageList(giveawayID);
        call.enqueue(new Callback<ModelGiveawayMessage>() {
            @Override
            public void onResponse(Call<ModelGiveawayMessage> call, Response<ModelGiveawayMessage> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ModelGiveawayMessage modelGiveawayMessage = response.body();
                    if (modelGiveawayMessage.getStatus() == Appconfig.TAG_SUCCESS) {

                        List<RepoGiveawayEnquiry> modifiedList = Optional.ofNullable(response.body().getData())
                                .orElseGet(ArrayList::new)
                                .stream()
                                .collect(Collectors.toList());

                        callback.onSuccess(modifiedList,modelGiveawayMessage.getIdVerify());

                    } else {
                        callback.onError("400");
                    }
                } else {
                    callback.onError("401");
                }
            }

            @Override
            public void onFailure(Call<ModelGiveawayMessage> call, Throwable t) {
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
