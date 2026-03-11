package com.trezzo.giveaway.controllers;


import com.trezzo.giveaway.model.GiveawayValue;
import com.trezzo.giveaway.model.ModelCheckGiveaway;
import com.trezzo.giveaway.repository.RepoCheckGiveaway;
import com.trezzo.giveaway.retrofit.APIClient;
import com.trezzo.giveaway.retrofit.Appconfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class APICheckGiveaway {

    Call<ModelCheckGiveaway> call;

    private String giveawayId;
    private String prizeSplValue, userSplLimit, creatorSplValue,prizeValue, userLimit, creatorValue;

    public interface AuthResponseCallback {

        void onSuccess(int isFirstTime,
                       int isActiveContest,
                       String giveawayId,
                       String prizeSplValue,
                       String userSplLimit,
                       String creatorSplValue,
                       String prizeValue,
                       String userLimit,
                       String creatorValue);

        void onError(String errorCode,
                     int isFirstTime,
                     int isActiveContest,
                     String giveawayId,
                     String prizeSplValue,
                     String userSplLimit,
                     String creatorSplValue,
                     String prizeValue,
                     String userLimit,
                     String creatorValue);
    }

    public void getgiveawayList(String userId, String channelLink, AuthResponseCallback callback) {

        call = APIClient.getInstance().getApi().checkGiveaway(userId, channelLink);

        call.enqueue(new Callback<ModelCheckGiveaway>() {
            @Override
            public void onResponse(Call<ModelCheckGiveaway> call, Response<ModelCheckGiveaway> response) {

                if (response.isSuccessful() && response.body() != null) {

                    ModelCheckGiveaway model = response.body();

                    GiveawayValue special = model.getSpecialValue();
                    GiveawayValue regular = model.getRegularValue();

                    giveawayId = model.getGiveawayId();

                    // Special (First Time) Values
                    if (special != null) {
                        prizeSplValue = special.getPrizeValue();
                        userSplLimit = special.getUserLimit();
                        creatorSplValue = special.getCreatorWinningValue();
                    } else {
                        prizeSplValue = "0";
                        userSplLimit = "0";
                        creatorSplValue = "0";
                    }

                    // Regular Values
                    if (regular != null) {
                        prizeValue = regular.getPrizeValue();
                        userLimit = regular.getUserLimit();
                        creatorValue = regular.getCreatorWinningValue();
                    } else {
                        prizeValue = "0";
                        userLimit = "0";
                        creatorValue = "0";
                    }

                    if (model.getStatus() == Appconfig.TAG_SUCCESS) {

                        callback.onSuccess(
                                model.getIsFirstTime(),
                                model.getIsActiveContest(),
                                giveawayId,
                                prizeSplValue,
                                userSplLimit,
                                creatorSplValue,
                                prizeValue,
                                userLimit,
                                creatorValue
                        );

                    } else {

                        callback.onError(
                                "400",
                                model.getIsFirstTime(),
                                model.getIsActiveContest(),
                                giveawayId,
                                prizeSplValue,
                                userSplLimit,
                                creatorSplValue,
                                prizeValue,
                                userLimit,
                                creatorValue
                        );
                    }

                } else {
                    callback.onError("401", 0, 0, "0",
                            "0", "0", "0",
                            "0", "0", "0");
                }
            }

            @Override
            public void onFailure(Call<ModelCheckGiveaway> call, Throwable t) {
                callback.onError("500", 0, 0, "0",
                        "0", "0", "0",
                        "0", "0", "0");
            }
        });
    }

    public void cancelCall() {
        if (call != null && !call.isCanceled()) {
            call.cancel();
        }
    }
}
