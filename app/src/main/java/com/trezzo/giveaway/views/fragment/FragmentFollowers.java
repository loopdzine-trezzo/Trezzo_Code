package com.trezzo.giveaway.views.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.trezzo.giveaway.adapter.AdapterFollowerList;
import com.trezzo.giveaway.controllers.APIFollowRequest;
import com.trezzo.giveaway.controllers.APIFollowStatus;
import com.trezzo.giveaway.controllers.APIFollowerList;
import com.trezzo.giveaway.controllers.APIPdfClick;
import com.trezzo.giveaway.controllers.APIUnFollowRequest;
import com.trezzo.giveaway.databinding.FragmentFollowerBinding;
import com.trezzo.giveaway.helper.OnFollowClickListener;
import com.trezzo.giveaway.helper.ProfileViewModel;
import com.trezzo.giveaway.model.SharedViewModel;
import com.trezzo.giveaway.repository.RepoFollowers;

import java.util.ArrayList;
import java.util.List;


public class FragmentFollowers extends Fragment {

    FragmentFollowerBinding binding;
    String creatoruserId,saveduserID;

    int currentPage = 0,currentPage2 = 0,limitValue=0 ;
    boolean isLoading = false;

    APIFollowerList apiFollowerList;
    AdapterFollowerList adapterFollowerList;

    private List<RepoFollowers> followersList;




    private SharedViewModel viewModel;

    public FragmentFollowers() {
        // Required empty public constructor
    }

    public static Fragment newInstance(String creatorUserId) {
        FragmentFollowers fragment = new FragmentFollowers();
        Bundle args = new Bundle();
        args.putString("creatoruserId", creatorUserId);
        fragment.setArguments(args);
        return fragment;
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity())
                .get(SharedViewModel.class);
    }

    private void sendTotal(String getCount) {
        viewModel.setTotal(getCount);
    }



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentFollowerBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        SharedPreferences sharedPref = requireActivity().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");


        if(getArguments() != null){
            creatoruserId = getArguments().getString("creatoruserId");
        }

        binding.idNestedSV.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (v.getChildAt(v.getChildCount() - 1) != null) {
                    if ((scrollY >= (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) &&
                            scrollY > oldScrollY && !isLoading) {

                        // Bottom reached
                        currentPage++;

                        callApiFollowers(currentPage);
                        binding.progressLoading.setVisibility(View.VISIBLE);
                    }
                }
            }
        });

        callApiFollowers(0);


        ProfileViewModel viewModel =
                new ViewModelProvider(requireActivity())
                        .get(ProfileViewModel.class);

        viewModel.getUserId().observe(getViewLifecycleOwner(), userId -> {
            // ✅ Use received data
            Log.d("Followers", "User ID: " + userId);

            if(userId.equals("1")){
                callApiFollowers(0);
            }
        });

        return root;
    }

    private void callApiFollowers(int pageId) {


        checkFollowStatus(saveduserID, creatoruserId,pageId);



    }

    private void checkFollowStatus(String saveduserID, String creatoruserId,int pageId ) {

        APIFollowStatus apiFollowStatus = new APIFollowStatus();
        apiFollowStatus.checkfollowRequest(saveduserID, creatoruserId, new APIFollowStatus.AuthResponseCallback() {

            @Override
            public void onSuccess(String isFollowing) {

                if(isFollowing.equals("1")){

                    if (pageId > limitValue) {
                        binding.progressLoading.setVisibility(View.GONE);
                        return;
                    }

                    apiFollowerList = new APIFollowerList();
                    apiFollowerList.getFolloweList(creatoruserId, pageId, new APIFollowerList.AuthResponseCallback() {

                        @Override
                        public void onSuccess(List<RepoFollowers> modifiedList, String totalRecord, int totalPage) {

                            binding.progressLoading.setVisibility(View.GONE);
                            binding.alertNoData.nodataError.setVisibility(View.GONE);
                            binding.recyclerView.setVisibility(View.VISIBLE);

                            //   sendTotal(totalRecord);


                            if (pageId == 0) {
                                // Clear the adapter data if it's the first page
                                if (adapterFollowerList != null) {
                                    adapterFollowerList.getData().clear();
                                }
                            }

                            if (adapterFollowerList == null) {


                                adapterFollowerList = new AdapterFollowerList(
                                        requireContext(),  creatoruserId,saveduserID, // Context
                                        modifiedList,      // List<RepoFollowers>
                                        new OnFollowClickListener() {
                                            @Override
                                            public void onFollowClick(int position, String followType, String followingID) {

                                                if(followType.equals("1")){

                                                    callFollowerRequest(creatoruserId, followingID);

                                                }else{

                                                    callUnFollowerRequest(creatoruserId, followingID);
                                                }

                                            }
                                        }
                                );

                                binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
                                binding.recyclerView.setAdapter(adapterFollowerList);


                            }else{

                                adapterFollowerList.getData().addAll(modifiedList);
                                adapterFollowerList.notifyDataSetChanged();
                            }

                            limitValue =totalPage-1;

                        }

                        @Override
                        public void onError(String errorCode) {
                            binding.progressLoading.setVisibility(View.GONE);
                            binding.recyclerView.setVisibility(View.GONE);

                            binding.alertNoData.nodataError.setVisibility(View.VISIBLE);
                            binding.alertNoData.nodataTitle.setText("No Supporters yet!");
                            binding.alertNoData.nodataContent.setText("When people support, they’ll appear here.");

                        }


                    });

                }else{


                    apiFollowerList = new APIFollowerList();
                    apiFollowerList.getFolloweList(creatoruserId, pageId, new APIFollowerList.AuthResponseCallback() {

                        @Override
                        public void onSuccess(List<RepoFollowers> modifiedList, String totalRecord, int totalPage) {
                            binding.progressLoading.setVisibility(View.GONE);
                            binding.recyclerView.setVisibility(View.GONE);

                            binding.alertNoData.nodataError.setVisibility(View.VISIBLE);
                            binding.alertNoData.nodataTitle.setVisibility(View.GONE);
                            binding.alertNoData.nodataContent.setText("You must support this user to view their supporters list.");


                        }

                        @Override
                        public void onError(String errorCode) {
                            binding.progressLoading.setVisibility(View.GONE);
                            binding.recyclerView.setVisibility(View.GONE);

                            binding.alertNoData.nodataError.setVisibility(View.VISIBLE);
                            binding.alertNoData.nodataTitle.setText("No Supporters yet!");
                            binding.alertNoData.nodataContent.setText("When people support, they’ll appear here.");

                        }


                    });

//                    binding.progressLoading.setVisibility(View.GONE);
//                    binding.recyclerView.setVisibility(View.GONE);
//
//                    binding.alertNoData.nodataError.setVisibility(View.VISIBLE);
//                    binding.alertNoData.nodataTitle.setText("Follow Required");
//                    binding.alertNoData.nodataContent.setText("You need to follow this user to view the follower list.");

                }
            }

            @Override
            public void onError(String errorCode) {
                binding.progressLoading.setVisibility(View.GONE);
                binding.recyclerView.setVisibility(View.GONE);

                binding.alertNoData.nodataError.setVisibility(View.VISIBLE);
                binding.alertNoData.nodataTitle.setVisibility(View.GONE);
                binding.alertNoData.nodataContent.setText("You must support this user to view their supporters list.");

            }
        });

    }

    private void callFollowerRequest(String followerID, String followingID) {

       APIFollowRequest apiFollowRequest = new APIFollowRequest();
        apiFollowRequest.sendfollowRequest(followerID, followingID, new APIFollowRequest.AuthResponseCallback() {

            @Override
            public void onSuccess() {

                callApiFollowers(0);
                binding.progressLoading.setVisibility(View.VISIBLE);


            }

            @Override
            public void onError(String errorCode) {

            }
        });

    }

    private void callUnFollowerRequest(String followerID, String followingID) {

        APIUnFollowRequest apiUnFollowRequest = new APIUnFollowRequest();
        apiUnFollowRequest.sendunfollowRequest(followerID, followingID, new APIUnFollowRequest.AuthResponseCallback() {

            @Override
            public void onSuccess() {

                callApiFollowers(0);
                binding.progressLoading.setVisibility(View.VISIBLE);


            }

            @Override
            public void onError(String errorCode) {

            }
        });

    }

    @Override
    public void onResume() {
        super.onResume();
        callApiFollowers(0);
    }
}
