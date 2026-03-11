package com.trezzo.giveaway.views.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.trezzo.giveaway.adapter.AdapterClaimHistory;
import com.trezzo.giveaway.adapter.AdapterRefferal;
import com.trezzo.giveaway.controllers.APIClaimHistory;
import com.trezzo.giveaway.controllers.APIReferrals;
import com.trezzo.giveaway.databinding.FragmentClaimBinding;
import com.trezzo.giveaway.databinding.FragmentClaimhistoryBinding;
import com.trezzo.giveaway.repository.RepoClaimHistory;
import com.trezzo.giveaway.repository.RepoReferral;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FragmentClaimHistroy extends Fragment {

    FragmentClaimhistoryBinding binding;
    String saveduserID,savedinviteCode;

    boolean isLoading = false;
    int currentPage = 0,limitValue=0 ;

    ExecutorService executor = Executors.newSingleThreadExecutor();


    private AdapterClaimHistory adapterClaimHistory;
    APIClaimHistory apiClaimHistory;


    public FragmentClaimHistroy() {
        // Required empty public constructor
    }

    public static Fragment newInstance() {
        FragmentClaimHistroy fragment = new FragmentClaimHistroy();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentClaimhistoryBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        SharedPreferences sharedPref = getContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");

        binding.nestedIV.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (v.getChildAt(v.getChildCount() - 1) != null) {
                    if ((scrollY >= (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) &&
                            scrollY > oldScrollY && !isLoading) {

                        // Bottom reached
                        currentPage++;
                        binding.pageLoadingTxt.setVisibility(View.VISIBLE);
                        loadReferralPage(currentPage);
                    }
                }
            }
        });


        return root;
    }

    @Override
    public void onResume() {
        super.onResume();

        executor.execute(new Runnable() {
            @Override
            public void run() {
                // Background thread - doesn't block the UI

                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        loadReferralPage(currentPage);

                    }
                }, 100);


            }
        });
    }


    private void loadReferralPage(int page) {

        if (page > limitValue) {
            binding.pageLoadingTxt.setVisibility(View.GONE);
            return;
        }

        apiClaimHistory = new APIClaimHistory();
        apiClaimHistory.getcalimhistory(saveduserID, page, new APIClaimHistory.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoClaimHistory> modifiedList, String directCount, int totalPage) {

                binding.pageLoadingTxt.setVisibility(View.GONE);
                binding.progressCircular.setVisibility(View.GONE);
                binding.alertNodata.nodataError.setVisibility(View.GONE);
                //binding.claimCount.setText("("+directCount+")");


                if (currentPage == 0) {
                    // Clear the adapter data if it's the first page
                    if (adapterClaimHistory != null) {
                        adapterClaimHistory.getData().clear();
                    }
                }

                if (adapterClaimHistory == null) {

                    adapterClaimHistory = new AdapterClaimHistory(getContext(),modifiedList,directCount);
                    binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
                    binding.recyclerView.setAdapter(adapterClaimHistory);

                }else{

                    adapterClaimHistory.getData().addAll(modifiedList);
                    adapterClaimHistory.notifyDataSetChanged();
                }

                limitValue =totalPage-1;


            }

            @Override
            public void onError(String errorCode) {
                // Handle error
                isLoading = false;
                binding.progressCircular.setVisibility(View.GONE);
                binding.recyclerView.setVisibility(View.GONE);
                binding.alertNodata.nodataError.setVisibility(View.VISIBLE);
                binding.alertNodata.nodataTitle.setText("No Referral yet!");
                binding.alertNodata.nodataContent.setText("Start inviting your friends for extra prediction chance.");

            }


        });
    }

}