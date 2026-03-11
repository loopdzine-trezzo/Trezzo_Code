package com.trezzo.giveaway.views.fragment;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Toast;

import com.google.android.material.tabs.TabLayout;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.databinding.FragmentProfileBinding;
import com.trezzo.giveaway.databinding.FragmentRewardBinding;
import com.trezzo.giveaway.views.activity.MainActivity;
import com.trezzo.giveaway.views.activity.QRScannerActivity;
import com.trezzo.giveaway.views.pager.ViewPageScoreTab;

public class FragmentReward extends Fragment {

   FragmentRewardBinding binding;
   APIProfile apiProfile;
   String saveduserID;
    String extraData;
    private ActivityResultLauncher<String> cameraPermissionLauncher;

    public FragmentReward() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentRewardBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        SharedPreferences sharedPref = getContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");


        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Claim Rewards"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Claim History"));
        ViewPageScoreTab viewPagerAdapter = new ViewPageScoreTab(getActivity());
        binding.viewPager.setAdapter(viewPagerAdapter);

        // Set the default position to the third tab (position 2)
        if(extraData == null || extraData.isEmpty()){
            binding.viewPager.setCurrentItem(0, false);

            binding.tabLayout.getTabAt(0).select();

        }
        else if(extraData.equals("1")){
            binding.viewPager.setCurrentItem(1, false);

            binding.tabLayout.getTabAt(1).select();
        }else{

        }


        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                binding.tabLayout.getTabAt(position).select();
            }
        });

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener(){


            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                binding.viewPager.setCurrentItem(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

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



        Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
        binding.xplayout.startAnimation(slideUp);
        binding.xplayout.setVisibility(View.VISIBLE);

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        callMyProfile(saveduserID);
    }

    private void callMyProfile(String saveduserID) {

        apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy,String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {


                binding.txtUsername.setText(balance);
                binding.trezzocoin.setText(balance);
                binding.xpvalue.setText("⚡"+ticketBalance+" XP");


            }

            @Override
            public void onError(String errorCode) {
                // Handle error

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