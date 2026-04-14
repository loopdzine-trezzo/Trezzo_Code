package com.trezzo.giveaway.views.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.trezzo.giveaway.adapter.AdapterCreatorList;
import com.trezzo.giveaway.controllers.APIGiveAwayType15;
import com.trezzo.giveaway.controllers.APIGiveawayJoinedType;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.databinding.ActivityJoinedGiveawayBinding;
import com.trezzo.giveaway.databinding.FragmentMygiveawayBinding;
import com.trezzo.giveaway.model.SharedViewModel;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.views.activity.JoinedGiveaway;
import com.trezzo.giveaway.views.activity.OwnGiveaway;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivity;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivityCompleted;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class FragmentMyGiveaway extends Fragment {

    FragmentMygiveawayBinding binding;

    String savedUserID;
    APIGiveawayJoinedType apiGiveAwayType15;
    APIProfile apiProfile;
    AdapterCreatorList adapterCreatorList;

    int currentPage = 0,currentPage2 = 0,limitValue=0 ;

    boolean isLoading = false;

    public FragmentMyGiveaway() {
        // Required empty public constructor
    }

    public static Fragment newInstance(String creatorUserId) {
        FragmentMyGiveaway fragment = new FragmentMyGiveaway();
        Bundle args = new Bundle();
        args.putString("creatoruserId", creatorUserId);
        fragment.setArguments(args);
        return fragment;
    }



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentMygiveawayBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

//        SharedPreferences sharedPref = getContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
//        saveduserID = sharedPref.getString("userid", "");

        if(getArguments() != null){

            savedUserID = getArguments().getString("creatoruserId");
        }



        callCreatedProfile(savedUserID);


        binding.idNestedSV.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (v.getChildAt(v.getChildCount() - 1) != null) {
                    if ((scrollY >= (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) &&
                            scrollY > oldScrollY && !isLoading) {

                        // Bottom reached
                        currentPage++;
                        // binding.pageLoadingTxt.setVisibility(View.VISIBLE);
                        //loadReferralPage(currentPage);
                        // binding.progressCircular.setVisibility(View.VISIBLE);

                        checkSpecialRequest();
                        binding.progressLoading.setVisibility(View.GONE);

                    }
                }
            }
        });

        checkSpecialRequest();

        return root;
    }



    private void checkSpecialRequest() {

        apiProfile = new APIProfile();
        apiProfile.getprofileResponse(savedUserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy, String testValue, String availbalance,String claimStatus, String ticketBalance, String transferPercentage) {

                SharedPreferences sharedProf = getActivity().getSharedPreferences("saveProfileData", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorProf = sharedProf.edit();
                editorProf.putString("specialBuy", specialBuy);
                editorProf.putString("claimStatus", claimStatus);
                editorProf.apply();


                callApiGiveAwayType(testValue,savedUserID,0);

            }

            @Override
            public void onError(String errorCode) {
                // Handle error

                callApiGiveAwayType("1",savedUserID,0);
            }



        });
    }

    private void callApiGiveAwayType(String testValue, String savedUserID, int pageId) {


        if (pageId > limitValue) {
            binding.progressLoading.setVisibility(View.GONE);
            return;
        }


        apiGiveAwayType15 = new APIGiveawayJoinedType();
        apiGiveAwayType15.getapigiveawayType15(testValue,savedUserID, pageId,new APIGiveawayJoinedType.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoGiveawayContest> modifiedList, int totalPage, String totalCount) {
                // binding.specialTitle.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);

                if (pageId == 0) {
                    // Clear the adapter data if it's the first page
                    if (adapterCreatorList != null) {
                        adapterCreatorList.getData().clear();
                    }
                }


                if (adapterCreatorList == null) {

                    adapterCreatorList = new AdapterCreatorList(getActivity(),requireContext(), modifiedList);
                    adapterCreatorList.setOnItemClickListener((position, item) -> {


                        if (item.getContestStatus().equals("live")) {

                            Intent intent = new Intent(requireContext(), DetailActivity.class);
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
                            intent.putExtra("isFirstTime", item.getIsFirstTime());
                            intent.putExtra("uniquejoinedCount", item.getTotalUniqueJoined());
                            intent.putExtra("isSelfie", item.getIsSelfiUpdated());
                            intent.putExtra("isSelfieImg", item.getSelfiImage());
                            intent.putExtra("joinedCountSpcl", item.getJoinedCountSpcl());
                            intent.putExtra("userLimit", item.getUserLimit());
                            intent.putExtra("conditions", item.getConditions());
                            intent.putExtra("distanceKm", item.getDistanceKm());
                            intent.putExtra("latitude", item.getLatitude());
                            intent.putExtra("longitude", item.getLongitude());
                            intent.putExtra("visitor_limit", item.getVisitorLimit());
                            intent.putExtra("visitor_joined", item.getVisitorJoined());
                            startActivity(intent);

                        } else {


                            Intent intent = new Intent(requireContext(), DetailActivityCompleted.class);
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
                            new GridLayoutManager(requireContext(), 2, GridLayoutManager.VERTICAL, false);
                    binding.recyclerView.setLayoutManager(gridLayoutManager);
                    // binding.recyclerViewPredictionType7.setLayoutManager(gridLayoutManager);
                    binding.recyclerView.setAdapter(adapterCreatorList);

//                binding.recyclerViewPredictionType7.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
//                binding.recyclerViewPredictionType7.setAdapter(adapterGiveaway7);
                    adapterCreatorList.notifyDataSetChanged();

                } else{

                    adapterCreatorList.getData().addAll(modifiedList);
                    adapterCreatorList.notifyDataSetChanged();
                }

                limitValue =totalPage-1;

            }


            @Override
            public void onError(String errorCode) {
                binding.progressLoading.setVisibility(View.GONE);
                binding.alertNoData.nodataError.setVisibility(View.VISIBLE);
                // Toast.makeText(getApplicationContext(),"tes",Toast.LENGTH_SHORT).show();
//                binding.specialTitle.setVisibility(View.GONE);
//                binding.shimmerLayout.setVisibility(View.GONE);
//                if("404".equals(errorCode)){
//                    binding.specialTitle.setVisibility(View.GONE);
//                }else{
//
//                }

            }


        });

    }



    private void   callCreatedProfile (String saveduserID) {

        APIProfile  apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy,String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {

                //    binding.txtName.setText(userName);



            }

            @Override
            public void onError(String errorCode) {


            }

        });
    }

    @Override
    public void onResume() {
        super.onResume();
        checkSpecialRequest();
        callCreatedProfile(savedUserID);

    }
}
