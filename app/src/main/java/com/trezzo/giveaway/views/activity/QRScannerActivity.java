package com.trezzo.giveaway.views.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.budiyev.android.codescanner.CodeScanner;
import com.budiyev.android.codescanner.CodeScannerView;
import com.budiyev.android.codescanner.DecodeCallback;
import com.google.zxing.Result;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.controllers.APICheckGiveaway;
import com.trezzo.giveaway.controllers.APIFollowStatus;
import com.trezzo.giveaway.controllers.APIGiveawayByLink;
import com.trezzo.giveaway.controllers.APIGiveawayByUserId;
import com.trezzo.giveaway.databinding.ActivityJoinedGiveawayBinding;
import com.trezzo.giveaway.databinding.ActivityQrscannerBinding;
import com.trezzo.giveaway.helper.AESHelper;
import com.trezzo.giveaway.repository.RepoCheckGiveaway;
import com.trezzo.giveaway.repository.RepoGiveawayByLink;
import com.trezzo.giveaway.repository.RepoGiveawayByUserId;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.views.activity.creategiveaway.CreateGiveawayActivity;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivity;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivityCompleted;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class QRScannerActivity extends AppCompatActivity {

    ActivityQrscannerBinding binding;

    private CodeScanner mCodeScanner;






    String saveduserID,giveawayalertData,joinedSpcl,totalJoinedCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQrscannerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SharedPreferences sharedPrefUser = getApplicationContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPrefUser.getString("userid", "");

        Intent intent = getIntent();
        giveawayalertData = intent.getStringExtra("giveawayalert");
        joinedSpcl = intent.getStringExtra("joinedSpcl");
        totalJoinedCount = intent.getStringExtra("totalJoinedCount");





       // CodeScannerView scannerView = findViewById(R.id.scanner_view);




        mCodeScanner = new CodeScanner(this, binding.scannerView);
        mCodeScanner.setDecodeCallback(new DecodeCallback() {
            @Override
            public void onDecoded(@NonNull final Result result) {
                runOnUiThread(new Runnable() {
                    @RequiresApi(api = Build.VERSION_CODES.O)
                    @Override
                    public void run() {
                       // qrText.setText("QR Code Scanning...");

                        String qrCopy = result.getText();
                        if(qrCopy.contains("https://mytrezzo.com/")){



                            String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
                            String decrypted;
                            String decryptValue = qrCopy.replace("https://mytrezzo.com/giveaway/","").replace("_","/").replace("@","+");

                            try {
                                decrypted = AESHelper.decrypt(decryptValue, key);

                            } catch (Exception e) {
                                e.printStackTrace();
                                return;
                            }

                            String[] parts = decrypted.split("/");

                            if (parts.length < 4) {
                                Log.e("DEEPLINK", "Invalid decrypted parts");
                                return;
                            }

                            String shopType = parts[0];   // "shop" or "shops"
                            String number = parts[1];
                            String accessName = parts[2];
                            String accessDate = parts[3];
                            String accessVisitor= parts[4];

                            try {
                                SimpleDateFormat format = new SimpleDateFormat(
                                        "dd-MM-yyyy HH:mm:ss",
                                        Locale.getDefault()
                                );

                                Date givenDate = format.parse(accessDate);
                                Date currentDate = new Date();

                                long diffMillis = currentDate.getTime() - givenDate.getTime();
                                long diffMinutes = diffMillis / (60 * 1000);

                                if (diffMinutes <= 1) {

                                    binding.progressCircular.setVisibility(View.VISIBLE);
                                    callGiveawayUserId(number,accessDate,accessVisitor);

                                } else {

                                    Intent intent = new Intent(getApplicationContext(), OwnGiveaway.class);
                                    intent.putExtra("creatorID", number);
                                    intent.putExtra("chooseTab", "0");
                                    startActivity(intent);
                                    finish();

                                }

                            } catch (Exception e) {
                                e.printStackTrace();


                            }
                        }else{

                            if (qrCopy.contains("play.google.com")) {

                                binding.progressCircular.setVisibility(View.VISIBLE);
                                checkGiveawayLive(saveduserID,"trezzo-1@ybl");

                            }else{

                                Uri uri = Uri.parse(qrCopy);
                                String paValue = uri.getQueryParameter("pa");
                                binding.progressCircular.setVisibility(View.VISIBLE);
                                checkGiveawayLive(saveduserID,paValue);

                            }


                        }


//                        Intent intent = new Intent(getApplicationContext(), CreateGiveawayActivity.class);
//                        intent.putExtra("createType", "18");
//                        intent.putExtra("upiID", paValue);
//                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        startActivity(intent);

                    }
                });
            }
        });
        binding.scannerView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mCodeScanner.startPreview();
            }
        });

        binding.alerdeepexceed.alertDeepexceedClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alerdeepexceed.alertDeepexceed.setVisibility(View.GONE);
            }
        });

        if ("1".equals(giveawayalertData)) {
            binding.alerdeepexceed.alertDeepexceed.setVisibility(View.VISIBLE);
        } else {
            binding.alerdeepexceed.alertDeepexceed.setVisibility(View.GONE);
        }

        binding.alerdeepexceed.notificationContent.setText("Only "+joinedSpcl+" out of "+totalJoinedCount+" participants (50%) can join via the link. To participate in this giveaway, visit the shop and scan the QR code!");

    }

    private void checkGiveawayLive(String saveduserID, String channelLink) {


        APICheckGiveaway apiCheckGiveaway = new APICheckGiveaway();
        apiCheckGiveaway.getgiveawayList(saveduserID, channelLink, new APICheckGiveaway.AuthResponseCallback() {


            @Override
            public void onSuccess(int isFirstTime, int isActiveContest, String giveawayId, String prizeSplValue, String userSplLimit, String creatorSplValue, String prizeValue, String userLimit, String creatorValue) {

                binding.progressCircular.setVisibility(View.GONE);

                if(isActiveContest == 1){
                    callGiveawayData(giveawayId);
                }else{
                    Intent intent = new Intent(getApplicationContext(), CreateGiveawayActivity.class);
                    intent.putExtra("createType", "18");
                    intent.putExtra("upiID", channelLink);
                    intent.putExtra("firstTime", String.valueOf(isFirstTime));

                    intent.putExtra("prizeSplValue", prizeSplValue);
                    intent.putExtra("userSplLimit", userSplLimit);
                    intent.putExtra("creatorSplValue", creatorSplValue);

                    intent.putExtra("prizeValue", prizeValue);
                    intent.putExtra("userLimit", userLimit);
                    intent.putExtra("creatorValue", creatorValue);
                    startActivity(intent);
                    finish();
                }

            }

            @Override
            public void onError(String errorCode, int isFirstTime, int isActiveContest, String giveawayId, String prizeSplValue, String userSplLimit, String creatorSplValue, String prizeValue, String userLimit, String creatorValue) {
                callGiveawayData(giveawayId);
            }
        });

    }

    private void callGiveawayData(String giveawayId) {

        APIGiveawayByLink apiGiveawayByLink = new APIGiveawayByLink();
        apiGiveawayByLink.getgiveawayByLink(giveawayId, new APIGiveawayByLink.AuthResponseCallback() {


            @Override
            public void onSuccess(List<RepoGiveawayByLink> modifiedList, String giveawayId, String giveawayName, String giveawayType, String giveawayPdf, String giveawayStartDate, String giveawayServerDate, String giveawayEndDate, String giveawayWinType, String giveawayWinHint, String winInviter, String team1Name, String team2Name, String team1Image, String team2Image, String joinedCount, String contestTypeNine, String pageTitle, String pageImage, String pageLink, String language, String channelType, String winTitle, String createdbyID, String verified, String postLink, String isFirstTime, String uniquejoinedCount, String isSelfie, String isSelfieImg, String giveawayImage, String creatorWinAmount, String resultPublished, String giveawayPassword, String winnerCode, String winnerAvailable, String statusDone, String joinedCountSpcl, String userLimit) {

//                if(resultPublished.equals("0")){

                if(giveawayType.equals("18")){


                    Intent intent = new Intent(getApplicationContext(), DetailActivity.class);
                    intent.putExtra("giveawayId", giveawayId);
                    intent.putExtra("giveawayName", giveawayName);
                    intent.putExtra("giveawayType",giveawayType);
                    intent.putExtra("giveawayPdf", giveawayPdf);
                    intent.putExtra("giveawayStartDate", giveawayStartDate);
                    intent.putExtra("giveawayServerDate", giveawayServerDate);
                    intent.putExtra("giveawayEndDate", giveawayEndDate);
                    intent.putExtra("giveawayWinType", giveawayWinType);
                    intent.putExtra("giveawayWinHint", giveawayWinHint);
                    intent.putExtra("winInviter", winInviter);

                    intent.putExtra("team1Name", team1Name);
                    intent.putExtra("team2Name", team2Name);
                    intent.putExtra("team1Image", team1Image);
                    intent.putExtra("team2Image", team2Image);
                    intent.putExtra("joinedCount", joinedCount);

                    intent.putExtra("contestTypeNine", contestTypeNine);

                    intent.putExtra("pageTitle", pageTitle);
                    intent.putExtra("pageImage",pageImage);
                    intent.putExtra("pageLink", pageLink);
                    intent.putExtra("language", language);
                    intent.putExtra("channelType", channelType);

                    intent.putExtra("winTitle", winTitle);
                    intent.putExtra("createdbyID", createdbyID);
                    intent.putExtra("verified", verified);
                    intent.putExtra("postLink", postLink);
                    intent.putExtra("isFirstTime", isFirstTime);
                    intent.putExtra("uniquejoinedCount", uniquejoinedCount);
                    intent.putExtra("isSelfie", isSelfie);
                    intent.putExtra("isSelfieImg", isSelfieImg);
                    intent.putExtra("giveawayImage", giveawayImage);
                    intent.putExtra("creatorWinAmount", creatorWinAmount);
                    intent.putExtra("joinedCountSpcl", joinedCountSpcl);
                    intent.putExtra("qrClick", "1");
                    intent.putExtra("userLimit", userLimit);
                    startActivity(intent);
                    finish();

                }else{
                    binding.giveawayNofound.setVisibility(View.VISIBLE);
                    binding.progressCircular.setVisibility(View.GONE);
                }



            }


            @Override
            public void onError(String errorCode) {

                binding.giveawayNofound.setVisibility(View.VISIBLE);
                binding.progressCircular.setVisibility(View.GONE);
            }


        });


    }

    private void callGiveawayUserId(String userId, String accessDate, String accessVisitor) {

        APIGiveawayByUserId apiGiveawayByUserId = new APIGiveawayByUserId();
        apiGiveawayByUserId.getgiveawayByUserId(userId, new APIGiveawayByUserId.AuthResponseCallback() {


            @Override
            public void onSuccess(List<RepoGiveawayByUserId> modifiedList, String giveawayId, String giveawayName, String giveawayType, String giveawayPdf, String giveawayStartDate, String giveawayServerDate, String giveawayEndDate, String giveawayWinType, String giveawayWinHint, String winInviter, String team1Name, String team2Name, String team1Image, String team2Image, String joinedCount, String contestTypeNine, String pageTitle, String pageImage, String pageLink, String language, String channelType, String winTitle, String createdbyID, String verified, String postLink, String isFirstTime, String uniquejoinedCount, String isSelfie, String isSelfieImg, String giveawayImage, String creatorWinAmount, String resultPublished, String giveawayPassword, String winnerCode, String winnerAvailable, String statusDone, String joinedCountSpcl, String userLimit, String conditions, String distancekm,String latitude, String longitude,String visitorLimit,String visitorJoined) {

//                if(resultPublished.equals("0")){

                if(giveawayType.equals("20")){


                    Intent intent = new Intent(getApplicationContext(), DetailActivity.class);
                    intent.putExtra("giveawayId", giveawayId);
                    intent.putExtra("giveawayName", giveawayName);
                    intent.putExtra("giveawayType",giveawayType);
                    intent.putExtra("giveawayPdf", giveawayPdf);
                    intent.putExtra("giveawayStartDate", giveawayStartDate);
                    intent.putExtra("giveawayServerDate", giveawayServerDate);
                    intent.putExtra("giveawayEndDate", giveawayEndDate);
                    intent.putExtra("giveawayWinType", giveawayWinType);
                    intent.putExtra("giveawayWinHint", giveawayWinHint);
                    intent.putExtra("winInviter", winInviter);

                    intent.putExtra("team1Name", team1Name);
                    intent.putExtra("team2Name", team2Name);
                    intent.putExtra("team1Image", team1Image);
                    intent.putExtra("team2Image", team2Image);
                    intent.putExtra("joinedCount", joinedCount);

                    intent.putExtra("contestTypeNine", contestTypeNine);

                    intent.putExtra("pageTitle", pageTitle);
                    intent.putExtra("pageImage",pageImage);
                    intent.putExtra("pageLink", pageLink);
                    intent.putExtra("language", language);
                    intent.putExtra("channelType", channelType);

                    intent.putExtra("winTitle", winTitle);
                    intent.putExtra("createdbyID", createdbyID);
                    intent.putExtra("verified", verified);
                    intent.putExtra("postLink", postLink);
                    intent.putExtra("isFirstTime", isFirstTime);
                    intent.putExtra("uniquejoinedCount", uniquejoinedCount);
                    intent.putExtra("isSelfie", isSelfie);
                    intent.putExtra("isSelfieImg", isSelfieImg);
                    intent.putExtra("giveawayImage", giveawayImage);
                    intent.putExtra("creatorWinAmount", creatorWinAmount);
                    intent.putExtra("joinedCountSpcl", joinedCountSpcl);
                    intent.putExtra("qrClick", "1");
                    intent.putExtra("userLimit", userLimit);
                    intent.putExtra("conditions", conditions);
                    intent.putExtra("distanceKm", distancekm);
                    intent.putExtra("latitude", latitude);
                    intent.putExtra("longitude", longitude);
                    intent.putExtra("accessDate", accessDate);
                    intent.putExtra("qrClicked", "1");
                    intent.putExtra("visitor_limit", visitorLimit);
                    intent.putExtra("visitor_joined", visitorJoined);
                    intent.putExtra("accessVisitor", accessVisitor);

                    startActivity(intent);
                    finish();

                }else{
                    finish();
                }



            }


            @Override
            public void onError(String errorCode) {

               binding.giveawayNofound.setVisibility(View.VISIBLE);
               binding.progressCircular.setVisibility(View.GONE);
            }


        });


    }

    @Override
    protected void onResume() {
        super.onResume();
        mCodeScanner.startPreview();
        binding.qrScanTxt.setText("Scan QR code from\nany shop to join free Giveaways");



    }

    @Override
    protected void onPause() {
        mCodeScanner.releaseResources();
        super.onPause();
    }
}