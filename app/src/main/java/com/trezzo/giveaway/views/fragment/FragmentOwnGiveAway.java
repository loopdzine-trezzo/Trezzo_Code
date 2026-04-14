package com.trezzo.giveaway.views.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.trezzo.giveaway.adapter.AdapterCreatorList;
import com.trezzo.giveaway.adapter.AdapterGiveaway7;
import com.trezzo.giveaway.adapter.AdapterParticipantAll;
import com.trezzo.giveaway.controllers.APIGiveAwayType15;
import com.trezzo.giveaway.controllers.APIGiveAwayType7;
import com.trezzo.giveaway.controllers.APIGiveawayJoinedType;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.databinding.FragmentCreateBinding;
import com.trezzo.giveaway.databinding.FragmentOwngiveawayBinding;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.views.activity.JoinedGiveaway;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivity;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivityCompleted;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FragmentOwnGiveAway extends Fragment {


    private FragmentOwngiveawayBinding binding;
    private String savedUserID;

    APIGiveAwayType15 apiGiveAwayType15;
    APIProfile apiProfile;

    AdapterCreatorList adapterCreatorList;
    int currentPage = 0,currentPage2 = 0,limitValue=0 ;


    public static Fragment newInstance() {
        FragmentOwnGiveAway fragment = new FragmentOwnGiveAway();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }


    public FragmentOwnGiveAway() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentOwngiveawayBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        SharedPreferences sharedPref =
                requireContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);

        savedUserID = sharedPref.getString("userid", "");


        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        checkSpecialRequest();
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
                Toast.makeText(getContext(), "Fail", Toast.LENGTH_SHORT).show();

            }



        });
    }

    private void callApiGiveAwayType(String testValue, String savedUserID, int pageId) {


        if (pageId > limitValue) {
            binding.progressLoading.setVisibility(View.GONE);
            return;
        }


        apiGiveAwayType15 = new APIGiveAwayType15();
        apiGiveAwayType15.getapigiveawayType15(testValue,savedUserID, pageId,new APIGiveAwayType15.AuthResponseCallback() {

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
                            intent.putExtra("giveawayImage", item.getGiveawayImage());
                            intent.putExtra("creatorWinAmount", item.getCreatorWinAmount());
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

                            String getuserid= savedUserID;
                            String getcreatorid= item.getCreatedbyid();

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
                            intent.putExtra("condition", item.getConditions());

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

}