package com.trezzo.giveaway.views.fragment;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.trezzo.giveaway.R;
import com.trezzo.giveaway.adapter.AdapterGiveaway7;
import com.trezzo.giveaway.adapter.AdapterGiveawayCompleted;
import com.trezzo.giveaway.adapter.AdapterParticipantAll;
import com.trezzo.giveaway.controllers.APIGiveAwayCompleted;
import com.trezzo.giveaway.controllers.APIGiveAwayJoined;
import com.trezzo.giveaway.controllers.APIGiveAwayType15;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.databinding.FragmentCompletedBinding;
import com.trezzo.giveaway.repository.RepoGiveawayComplete;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.views.activity.JoinedGiveaway;
import com.trezzo.giveaway.views.activity.MainActivity;
import com.trezzo.giveaway.views.activity.QRScannerActivity;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivity;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivityCompleted;
import com.trezzo.giveaway.views.activity.detailpage.DetailStaticCompleted;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;


public class FragmentCompleted extends Fragment {
    private FragmentCompletedBinding binding;


    // ********* STRING DATA *********
    String saveduserID,predictionSave3,finalDate;
    private final Handler sliderHandler = new Handler();

    // ********* API CALL *********
    APIGiveAwayCompleted apiGiveAwayCompleted;

    int currentPage = 0,limitValue=0 ;
    boolean isLoading = false;

    String filterValue ="All";

    AdapterGiveawayCompleted adapterGiveaway;

    APIGiveAwayJoined apiGiveAwayJoined;

    public interface OnButtonClickListener {
        void onButtonClicked(String message, String condition);
    }

    private FragmentProfile.OnButtonClickListener callback;
    private ActivityResultLauncher<String> cameraPermissionLauncher;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            callback = (FragmentProfile.OnButtonClickListener) context; // attach to activity
        } catch (ClassCastException e) {
            throw new ClassCastException(context.toString()
                    + " must implement OnButtonClickListener");
        }
    }

    public FragmentCompleted(){
        // require a empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCompletedBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // ********* SHARED PREFERENCE *********
        SharedPreferences sharedPref = getContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");

        // ********* VIEW PAGER *********

        // ********* API CALL*********
        SharedPreferences sharedPref2 = getActivity().getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
        predictionSave3 = sharedPref2.getString("prediction3", "");
        finalDate = sharedPref2.getString("finalDate", "");

        checkDateAndShowToast(finalDate);




        binding.socialNetwork.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String url = "https://whatsapp.com/channel/0029Vb6d8FC4inohlpbvoW3U";
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                intent.setPackage("com.whatsapp"); // Forces opening in WhatsApp app if installed

                try {
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    // Fallback to browser if WhatsApp is not installed
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(browserIntent);
                }
            }
        });

        binding.staticComLayout.mainLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), DetailStaticCompleted.class);
                startActivity(intent);
            }
        });


        binding.socialNetwork.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDropDown(v);
            }
        });



        binding.filter1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Change button text color
                binding.filter1txt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.filter1.setBackgroundResource(R.drawable.circle_button_tab1);

                binding.filter2txt.setTextColor(Color.parseColor("#4d43fe"));
                binding.filter2.setBackgroundResource(R.drawable.circle_button_tab2);

                binding.filter3txt.setTextColor(Color.parseColor("#4d43fe"));
                binding.filter3.setBackgroundResource(R.drawable.circle_button_tab2);

                callApiGiveAway("",0);


                limitValue =0;
                filterValue="";
                currentPage = 0;
            }
        });

        binding.filter2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.filter2txt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.filter2.setBackgroundResource(R.drawable.circle_button_tab1);

                binding.filter1txt.setTextColor(Color.parseColor("#4d43fe"));
                binding.filter1.setBackgroundResource(R.drawable.circle_button_tab2);


                binding.filter3txt.setTextColor(Color.parseColor("#4d43fe"));
                binding.filter3.setBackgroundResource(R.drawable.circle_button_tab2);

                callApiGiveAway("All",0);

                filterValue="All";
                limitValue = 0;
                currentPage =0;
            }
        });

        binding.filter3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(getActivity(), JoinedGiveaway.class);
                startActivity(intent);
//
//                limitValue = 0;
//                currentPage =0;
            }
        });

        binding.rewardClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), MainActivity.class);
                intent.putExtra(MainActivity.EXTRA_NAV, R.id.nav_reward);
// safe flags so we reuse existing MainActivity if present
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);

            }
        });

        binding.qrClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(getActivity(),
                        Manifest.permission.CAMERA)
                        == PackageManager.PERMISSION_GRANTED) {

                    openCamera();

                } else {

                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
                }

            }
        });

        cameraPermissionLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.RequestPermission(),
                        isGranted -> {

                            if (isGranted) {

//                                Toast.makeText(getApplicationContext(),
//                                        "Camera Permission Granted ✅",
//                                        Toast.LENGTH_SHORT).show();

                                openCamera();

                            } else {

                                Toast.makeText(getActivity(), "Camera Permission Denied ❌", Toast.LENGTH_SHORT).show();
                            }
                        });


        binding.idNestedSV.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (v.getChildAt(v.getChildCount() - 1) != null) {
                    if ((scrollY >= (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) &&
                            scrollY > oldScrollY && !isLoading) {

                        String get = filterValue;
                        // Bottom reached
                        currentPage++;
                        // binding.pageLoadingTxt.setVisibility(View.VISIBLE);
                        //loadReferralPage(currentPage);
                        binding.progressCircular.setVisibility(View.VISIBLE);

                       // loadparticipantAll(giveawayId,saveduserID,currentPage);
                        callApiGiveAway(filterValue,currentPage);
                    }
                }
            }
        });

       callApiGiveAway("All", 0);
        return root;
    }




    private void checkDateAndShowToast(String dateString) {

        if (dateString == null || dateString.isEmpty()) {

            binding.staticComLayout.completedstatic.setVisibility(View.GONE);
        }else{

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);

            try {
                Date targetDate = sdf.parse(dateString);
                Date currentDate = new Date();

                // Calculate difference in milliseconds
                long diffInMillis = targetDate.getTime() - currentDate.getTime();

                // Convert to days
                long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);

                // Check if within ±2 days
                if (Math.abs(diffInDays) <= 2) {
//                Toast.makeText(getContext(),
//                        "The date " + dateString + " is within 2 days of today!",
//                        Toast.LENGTH_LONG).show();

                    if((predictionSave3 == null || predictionSave3.isEmpty())){
                        binding.staticComLayout.completedstatic.setVisibility(View.GONE);
                    }else{
                        binding.staticComLayout.completedstatic.setVisibility(View.VISIBLE);
                    }
                }else{
                    binding.staticComLayout.completedstatic.setVisibility(View.GONE);
                }

            } catch (ParseException e) {
                e.printStackTrace();
                //  Toast.makeText(this, "Invalid date format!", Toast.LENGTH_SHORT).show();
            }
        }

    }

    private void callApiGiveAway(String filter,int pageId) {

        if (pageId > limitValue) {
            binding.progressCircular.setVisibility(View.GONE);
            return;
        }

        apiGiveAwayCompleted = new APIGiveAwayCompleted();
        apiGiveAwayCompleted.getapigiveawaycomplete(filter,pageId,new APIGiveAwayCompleted.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoGiveawayComplete> modifiedList,int totalPage, String totalCount) {
                binding.shimmerLayout.setVisibility(View.GONE);




                binding.progressCircular.setVisibility(View.GONE);
//                binding.recyclerViewPrediction.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
//                binding.recyclerViewPrediction.setAdapter(adapterGiveaway);
//                adapterGiveaway.notifyDataSetChanged();


                if (pageId == 0) {
                    // Clear the adapter data if it's the first page
                    if (adapterGiveaway != null) {
                        adapterGiveaway.getData().clear();
                    }
                }

                if (adapterGiveaway == null) {

                    adapterGiveaway = new AdapterGiveawayCompleted(requireContext(),modifiedList);


                    binding.recyclerViewPrediction.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
                    binding.recyclerViewPrediction.setAdapter(adapterGiveaway);
                    adapterGiveaway.setOnItemClickListener((position, item) -> {
                        Intent intent = new Intent(getContext(), DetailActivityCompleted.class);
                        intent.putExtra("giveawayId", item.getGiveawayId());
                        intent.putExtra("giveawayName", item.getGiveawayName());
                        intent.putExtra("giveawayType", item.getGiveawayType());
                        intent.putExtra("giveawayPdf", item.getGiveawayPdf());
                        intent.putExtra("giveawayStartDate", item.getGiveawayStartdate());
                        intent.putExtra("giveawayEndDate", item.getGiveawayEnddate());
                        intent.putExtra("giveawayCode", item.getGiveawayWinCode());
                        intent.putExtra("giveawayPassword", item.getGiveawayPassword());
                        intent.putExtra("giveawayWinner", item.getWinnerAvailable());
                        intent.putExtra("giveawayWinType", item.getWinType());
                        intent.putExtra("team1Name", item.getTeamOne());
                        intent.putExtra("team2Name", item.getTeamTwo());
                        intent.putExtra("team1Image", item.getTeamOneImage());
                        intent.putExtra("team2Image", item.getTeamTwoImage());
                        intent.putExtra("resultPublished", item.getResultPublished());
                        intent.putExtra("winInviter", item.getWinInviter());
                        intent.putExtra("prizeAmount", item.getPrizeValue());

                        intent.putExtra("channelImage", item.getChannelImage());
                        intent.putExtra("channelTitle", item.getChanneltitle());
                        intent.putExtra("channelVerified", item.getVerified());
                        intent.putExtra("channelType", item.getChannelType());
                        intent.putExtra("channelLink", item.getChannelLink());
                        intent.putExtra("channelCreatedId", item.getCreatedbyId());
                        intent.putExtra("statusDone", item.getStatusDone());
                        intent.putExtra("postLink", item.getPostLink());
                        intent.putExtra("isFirstTime", item.getIsFirstTime());

                        intent.putExtra("isSelfie", item.getIsSelfiUpdated());
                        intent.putExtra("isSelfieImg", item.getSelfiImage());


                        intent.putExtra("giveawayImage", item.getGiveawayImage());
                        intent.putExtra("creatorWinAmount", item.getCreatorWinAmount());
                        intent.putExtra("joinedCountSpcl", item.getJoinedCountSpcl());
                        intent.putExtra("conditions", item.getConditions());
                        intent.putExtra("visitor_limit", item.getVisitorLimit());
                        intent.putExtra("visitor_joined", item.getVisitorJoined());
                        intent.putExtra("promoters", item.getPromoterType());

                        startActivity(intent);


                    });

                }else{

                    adapterGiveaway.getData().addAll(modifiedList);
                    adapterGiveaway.notifyDataSetChanged();
                }

                limitValue =totalPage-1;

            }

            @Override
            public void onError(String errorCode) {
                binding.progressCircular.setVisibility(View.GONE);
                if(errorCode.equals("400")){
                    binding.shimmerLayout.setVisibility(View.GONE);
                    binding.alerterror.nodataError.setVisibility(View.VISIBLE);
                }else{
                    binding.shimmerLayout.setVisibility(View.GONE);
                    if (callback != null) {
                        callback.onButtonClicked(getString(R.string.error_api),"0");
                    }
                }

            }


        });
    }





    // ********* HOMEBANNER ADAPTER*********


    @Override
    public void onResume() {
        super.onResume();
        callMyprofile(saveduserID);

//        binding.filter2txt.setTextColor(Color.parseColor("#FFFFFF"));
//        binding.filter2.setBackgroundResource(R.drawable.circle_button_tab1);
//
//        binding.filter1txt.setTextColor(Color.parseColor("#4d43fe"));
//        binding.filter1.setBackgroundResource(R.drawable.circle_button_tab2);

//        callApiGiveAway("All",0);
//        filterValue="All";
//        limitValue = 0;
//        currentPage =0;

    }

    private void callMyprofile(String saveduserID) {

        APIProfile  apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy, String testValue, String availbalance,String claimStatus, String ticketBalance, String tranferpercentage) {


                binding.trezzocoin.setText(availbalance);


            }

            @Override
            public void onError(String errorCode) {
                // Handle error

            }



        });
    }

    private void sendEmail() {

        String emailsend = "contact.trezzo@gmail.com";
        String emailsubject ="";
        String emailbody = "";

        // define Intent object with action attribute as ACTION_SEND
        Intent intent = new Intent(Intent.ACTION_SEND);
        // add three fields to intent using putExtra function
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{emailsend});
        intent.putExtra(Intent.EXTRA_SUBJECT, emailsubject);
        intent.putExtra(Intent.EXTRA_TEXT, emailbody);
        // set type of intent
        intent.setType("message/rfc822");

        // Set Gmail as the target package
        intent.setPackage("com.google.android.gm");

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getContext(), "Gmail app is not installed", Toast.LENGTH_SHORT).show();
        }

    }

    private void showDropDown(View v) {

        PopupMenu popupMenu = new PopupMenu(getActivity(), v);
        popupMenu.getMenu().add("Join on WhatsApp");
        popupMenu.getMenu().add("Join on Telegram");

        popupMenu.setOnMenuItemClickListener(item -> {
            String selected = item.getTitle().toString();
            if(selected.equals("Join on WhatsApp")){
                String url = "https://whatsapp.com/channel/0029Vb6d8FC4inohlpbvoW3U";
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                intent.setPackage("com.whatsapp"); //

                try {
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    // Fallback to browser if WhatsApp is not installed
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(browserIntent);
                }
            }else{
                String url = "https://t.me/trezzoapp";
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                intent.setPackage("org.telegram.messenger"); // Telegram package

                try {
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    // Fallback to browser if WhatsApp is not installed
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(browserIntent);
                }
            }

            return true;
        });

        popupMenu.show();
    }

    private void callApiGiveAwayJoined(String savedUserID, int pageId) {

        apiGiveAwayJoined = new APIGiveAwayJoined();
        apiGiveAwayJoined.getapigiveawayJoined(savedUserID, pageId, new APIGiveAwayJoined.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoGiveawayContest> modifiedList, int totalPage, String totalCount) {
                // binding.specialTitle.setVisibility(View.VISIBLE);
                AdapterGiveaway7 adapterGiveaway7 = new AdapterGiveaway7(requireContext(), modifiedList);
                adapterGiveaway7.setOnItemClickListener((position, item) -> {


                    if (item.getContestStatus().equals("live")) {

                        Intent intent = new Intent(getContext(), DetailActivity.class);
                        intent.putExtra("giveawayId", item.getGiveawayId());
                        intent.putExtra("giveawayName", item.getGiveawayName());
                        intent.putExtra("giveawayType", item.getGiveawayType());
                        intent.putExtra("giveawayPdf", item.getGiveawayPdf());
                        intent.putExtra("giveawayStartDate", item.getGiveawayStartdate());
                        intent.putExtra("giveawayServerDate", item.getGiveawayServerdate());
                        intent.putExtra("giveawayEndDate", item.getGiveawayEnddate());
                        intent.putExtra("giveawayWinType", item.getWinType());
                        intent.putExtra("giveawayWinHint", item.getWinHint());
                        intent.putExtra("winInviter", item.getWinInviter());

                        intent.putExtra("team1Name", item.getTeamName1());
                        intent.putExtra("team2Name", item.getTeamName2());
                        intent.putExtra("team1Image", item.getTeamImage1());
                        intent.putExtra("team2Image", item.getTeamImage2());
                        intent.putExtra("joinedCount", item.getTotalJoined());

                        intent.putExtra("contestTypeNine", item.getContestTypeNine());

                        intent.putExtra("pageTitle", item.getPageTitle());
                        intent.putExtra("pageImage", item.getPageImage());
                        intent.putExtra("pageLink", item.getPageLink());
                        intent.putExtra("language", item.getLanguage());
                        intent.putExtra("channelType", item.getChannelType());

                        intent.putExtra("winTitle", item.getWinTitle());

                        intent.putExtra("createdbyID", item.getCreatedbyid());
                        intent.putExtra("verified", item.getVerified());
                        intent.putExtra("postLink", item.getPostlink());
                        intent.putExtra("statusDone", item.getStatusDone());
                        intent.putExtra("isFirstTime", item.getIsFirstTime());

                        intent.putExtra("isSelfie", item.getIsSelfiUpdated());
                        intent.putExtra("isSelfieImg", item.getSelfiImage());
                        intent.putExtra("giveawayImage", item.getGiveawayImage());
                        intent.putExtra("creatorWinAmount", item.getCreatorWinAmount());
                        intent.putExtra("joinedCountSpcl", item.getJoinedCountSpcl());
                        intent.putExtra("userLimit", item.getUserLimit());
                        getActivity().startActivity(intent);

                    } else {


                        Intent intent = new Intent(getContext(), DetailActivityCompleted.class);
                        intent.putExtra("giveawayId", item.getGiveawayId());
                        intent.putExtra("giveawayName", item.getGiveawayName());
                        intent.putExtra("giveawayType", item.getGiveawayType());
                        intent.putExtra("giveawayPdf", item.getGiveawayPdf());
                        intent.putExtra("giveawayStartDate", item.getGiveawayStartdate());
                        intent.putExtra("giveawayEndDate", item.getGiveawayEnddate());

                        intent.putExtra("giveawayCode", item.getWinningCode());
                        intent.putExtra("giveawayPassword", item.getPassword());
                        intent.putExtra("giveawayWinner", item.getWinnerAvailable());

                        intent.putExtra("giveawayWinType", item.getWinType());

                        intent.putExtra("team1Name", item.getTeamName1());
                        intent.putExtra("team2Name", item.getTeamName2());
                        intent.putExtra("team1Image", item.getTeamImage1());
                        intent.putExtra("team2Image", item.getTeamImage2());

                        intent.putExtra("resultPublished", item.getResultPublished());
                        intent.putExtra("winInviter", item.getWinInviter());

                        intent.putExtra("prizeAmount", item.getContestTypeNine());

                        intent.putExtra("channelImage", item.getPageImage());
                        intent.putExtra("channelTitle", item.getWinTitle());
                        intent.putExtra("channelVerified", item.getVerified());
                        intent.putExtra("channelType", item.getChannelType());
                        intent.putExtra("channelLink", item.getPageLink());
                        intent.putExtra("channelCreatedId", item.getCreatedbyid());
                        intent.putExtra("statusDone", item.getStatusDone());

                        intent.putExtra("isFirstTime", item.getIsFirstTime());

                        intent.putExtra("isSelfie", item.getIsSelfiUpdated());
                        intent.putExtra("isSelfieImg", item.getSelfiImage());
                        intent.putExtra("giveawayImage", item.getGiveawayImage());
                        intent.putExtra("creatorWinAmount", item.getCreatorWinAmount());
                        intent.putExtra("joinedCountSpcl", item.getJoinedCountSpcl());
                        intent.putExtra("conditions", item.getConditions());
                        intent.putExtra("visitor_limit", item.getVisitorLimit());
                        intent.putExtra("visitor_joined", item.getVisitorJoined());
                        intent.putExtra("promoters", item.getWinType());
                        startActivity(intent);
//


                        SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
                        SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.ENGLISH);
                        Date date = null;
                        try {
                            date = inputFormat.parse(item.getGiveawayStartdate());
                        } catch (ParseException e) {
                            throw new RuntimeException(e);
                        }
                        String output = outputFormat.format(date);


                        // callback.onButtonClicked("This giveaway will start on "+output);


                    }


                });

                GridLayoutManager gridLayoutManager =
                        new GridLayoutManager(getContext(), 2, GridLayoutManager.VERTICAL, false);
                binding.recyclerViewJoined.setLayoutManager(gridLayoutManager);
                // binding.recyclerViewPredictionType7.setLayoutManager(gridLayoutManager);
                binding.recyclerViewJoined.setAdapter(adapterGiveaway7);

//                binding.recyclerViewPredictionType7.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
//                binding.recyclerViewPredictionType7.setAdapter(adapterGiveaway7);
                adapterGiveaway7.notifyDataSetChanged();

                //    binding.shimmerLayout.setVisibility(View.GONE);
//                adapterGiveaway7.setOnCountdownFinishListener((position, item) -> {
//                    // reload API again when timer finishes
//                    apiGiveAwayType15.getapigiveawayType15(testValue,savedUserID, pageId,new APIGiveAwayType15.AuthResponseCallback() {
//                        @Override
//                        public void onSuccess(List<RepoGiveawayContest> refreshedList,int totalPage, String totalCount) {
//                            adapterGiveaway7.clearData();
//                            adapterGiveaway7.getData().addAll(refreshedList);
//                            adapterGiveaway7.notifyDataSetChanged();
//                           // binding.shimmerLayout.setVisibility(View.GONE);
//                        }
//
//                        @Override
//                        public void onError(String errorCode) {
//
////                            if(errorCode.equals("400")){
////                                binding.alerterror.nodataError.setVisibility(View.VISIBLE);
////                                adapterGiveaway.clearData();
////                                adapterGiveaway.notifyDataSetChanged();
////                            }else{
////                                binding.shimmerLayout.setVisibility(View.GONE);
////                                if (callback != null) {
////                                    callback.onButtonClicked(getString(R.string.error_api));
////                                }
////                            }
//
//
//                        }
//                    });
//                });

            }

            @Override
            public void onError(String errorCode) {
                binding.alerterror.nodataError.setVisibility(View.VISIBLE);
                binding.alerterror.nodataTitle.setText("No Giveaway yet!");
                binding.alerterror.nodataContent.setText("Create giveaway to start prediction");

            }


        });
    }

    private void openCamera() {
        Intent intent = new Intent(getActivity(), QRScannerActivity.class);
        // intent.putExtra("createType", "18");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

}
