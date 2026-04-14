package com.trezzo.giveaway.views.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.trezzo.giveaway.adapter.AdapterFollowerList;
import com.trezzo.giveaway.adapter.AdapterFollowingList;
import com.trezzo.giveaway.controllers.APIFollowStatus;
import com.trezzo.giveaway.controllers.APIFollowerList;
import com.trezzo.giveaway.controllers.APIFollowingList;
import com.trezzo.giveaway.controllers.APIUnFollowRequest;
import com.trezzo.giveaway.databinding.FragmentFollowerBinding;
import com.trezzo.giveaway.databinding.FragmentFollowingBinding;
import com.trezzo.giveaway.helper.OnFollowClickListener;
import com.trezzo.giveaway.helper.OnUnfollowListener;
import com.trezzo.giveaway.model.SharedViewModel;
import com.trezzo.giveaway.repository.RepoFollowers;
import com.trezzo.giveaway.repository.RepoFollowing;

import java.util.List;

public class FragmentFollowing  extends Fragment {

    FragmentFollowingBinding binding;
    String creatoruserId,saveduserID;

    int currentPage = 0,currentPage2 = 0,limitValue=0 ;
    boolean isLoading = false;

    APIFollowingList apiFollowingList;
    AdapterFollowingList adapterFollowingList;

    private SharedViewModel viewModel;

    private List<RepoFollowing> followingList;

    public FragmentFollowing() {
        // Required empty public constructor
    }

    public static Fragment newInstance(String creatorUserId) {
        FragmentFollowing fragment = new FragmentFollowing();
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
        binding = FragmentFollowingBinding.inflate(inflater, container, false);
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

        return root;
    }

    private void callApiFollowers(int pageId) {

        checkFollowStatus(saveduserID, creatoruserId,pageId);


    }

    @Override
    public void onResume() {
        super.onResume();
        callApiFollowers(0);
    }



    private void callUnFollowerRequest(String saveduserID, String followingID) {

        APIUnFollowRequest apiUnFollowRequest = new APIUnFollowRequest();
        apiUnFollowRequest.sendunfollowRequest(saveduserID, followingID, new APIUnFollowRequest.AuthResponseCallback() {

            @Override
            public void onSuccess() {

                callApiFollowers(0);
            }

            @Override
            public void onError(String errorCode) {

            }
        });

    }

    private void checkFollowStatus(String saveduserID, String creatoruserId,int pageId ) {

        APIFollowStatus apiFollowStatus = new APIFollowStatus();
        apiFollowStatus.checkfollowRequest(creatoruserId, saveduserID, new APIFollowStatus.AuthResponseCallback() {

            @Override
            public void onSuccess(String isFollowing) {

                if(isFollowing.equals("1")){

                    if (pageId > limitValue) {
                        binding.progressLoading.setVisibility(View.GONE);
                        return;
                    }

                    apiFollowingList = new APIFollowingList();
                    apiFollowingList.getFollowingList(creatoruserId, pageId, new APIFollowingList.AuthResponseCallback() {

                        @Override
                        public void onSuccess(List<RepoFollowing> modifiedList, String totalRecord, int totalPage) {

                            binding.recyclerView.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                            binding.alertNoData.nodataError.setVisibility(View.GONE);

                            sendTotal(totalRecord);


                            if (pageId == 0) {
                                // Clear the adapter data if it's the first page
                                if (adapterFollowingList != null) {
                                    adapterFollowingList.getData().clear();
                                }
                            }

                            if (adapterFollowingList == null) {



                                adapterFollowingList = new AdapterFollowingList(
                                        requireContext(),creatoruserId,saveduserID,  // Context
                                        modifiedList,      // List<RepoFollowers>
                                        new OnFollowClickListener() {
                                            @Override
                                            public void onFollowClick(int position, String followType, String followingID) {
                                                // Toast.makeText(getContext(),followingID,Toast.LENGTH_SHORT).show();

                                                if (getActivity() instanceof OnUnfollowListener) {
                                                    ((OnUnfollowListener) getActivity()).onUnfollow(followingID);
                                                }

                                                callUnFollowerRequest(saveduserID,followingID);
                                            }
                                        }
                                );


                                binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
                                binding.recyclerView.setAdapter(adapterFollowingList);


                            }else{

                                adapterFollowingList.getData().addAll(modifiedList);
                                adapterFollowingList.notifyDataSetChanged();
                            }

                            limitValue =totalPage-1;

                        }

                        @Override
                        public void onError(String errorCode) {
                            binding.progressLoading.setVisibility(View.GONE);
                            binding.recyclerView.setVisibility(View.GONE);

                            binding.alertNoData.nodataError.setVisibility(View.VISIBLE);
                            binding.alertNoData.nodataTitle.setText("No Supporting yet!");
                            binding.alertNoData.nodataContent.setText("When people Support, they’ll appear here.");
                            binding.alertNoData.nodataContent.setVisibility(View.GONE);

                        }


                    });


                }else{

                    apiFollowingList = new APIFollowingList();
                    apiFollowingList.getFollowingList(creatoruserId, pageId, new APIFollowingList.AuthResponseCallback() {

                        @Override
                        public void onSuccess(List<RepoFollowing> modifiedList, String totalRecord, int totalPage) {

                            binding.progressLoading.setVisibility(View.GONE);
                            binding.recyclerView.setVisibility(View.GONE);

                            binding.alertNoData.nodataError.setVisibility(View.VISIBLE);
                            binding.alertNoData.nodataTitle.setVisibility(View.GONE);
                            binding.alertNoData.nodataContent.setText("This user must support you to view the list of people they are supporting.");



                        }

                        @Override
                        public void onError(String errorCode) {
                            binding.progressLoading.setVisibility(View.GONE);
                            binding.recyclerView.setVisibility(View.GONE);

                            binding.alertNoData.nodataError.setVisibility(View.VISIBLE);
                            binding.alertNoData.nodataTitle.setText("No Supporting yet!");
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
                binding.alertNoData.nodataContent.setText("This user must support you to view the list of people they are supporting.");

            }
        });

    }


}
