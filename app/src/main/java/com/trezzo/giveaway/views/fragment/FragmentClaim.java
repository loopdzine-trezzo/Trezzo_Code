package com.trezzo.giveaway.views.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.trezzo.giveaway.controllers.APICommonData;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.databinding.FragmentClaimBinding;
import com.trezzo.giveaway.databinding.FragmentRewardBinding;
import com.trezzo.giveaway.views.pager.ViewPageScoreTab;

public class FragmentClaim extends Fragment {

    FragmentClaimBinding binding;
    private int progressStatus = 50;
    String saveduserID;

    APIProfile apiProfile;
    private Handler handler = new Handler();

    APICommonData apiCommonData;


    public interface OnButtonClickListener {
        void onButtonClicked(String message, String condition);
    }

    private FragmentClaim.OnButtonClickListener callback;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            callback = (FragmentClaim.OnButtonClickListener) context; // attach to activity
        } catch (ClassCastException e) {
            throw new ClassCastException(context.toString()
                    + " must implement OnButtonClickListener");
        }
    }


    public FragmentClaim() {
        // Required empty public constructor
    }

    public static Fragment newInstance() {
        FragmentClaim fragment = new FragmentClaim();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentClaimBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        SharedPreferences sharedPref = getContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");

      binding.viewProduct1.setPaintFlags(binding.viewProduct1.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.viewProduct2.setPaintFlags(binding.viewProduct2.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.viewProduct3.setPaintFlags(binding.viewProduct3.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.viewProduct4.setPaintFlags(binding.viewProduct4.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.viewProduct5.setPaintFlags(binding.viewProduct5.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.viewProduct6.setPaintFlags(binding.viewProduct6.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.viewProduct7.setPaintFlags(binding.viewProduct7.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.viewProduct8.setPaintFlags(binding.viewProduct8.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.viewProduct9.setPaintFlags(binding.viewProduct9.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.viewProduct10.setPaintFlags(binding.viewProduct10.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        binding.viewProduct1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callWebpage("https://amzn.in/d/gRLJaZo");
            }
        });

        binding.viewProduct2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callWebpage("https://amzn.in/d/0HmPX0y");
            }
        });

        binding.viewProduct3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callWebpage("https://amzn.in/d/6PDSV7R");
            }
        });

        binding.viewProduct4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callWebpage("https://amzn.in/d/fPsM6B5");
            }//
        });


        binding.viewProduct5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callWebpage("https://amzn.in/d/cv0PSqA");
            }
        });

        binding.viewProduct6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callWebpage("https://amzn.in/d/eio2rQh");
            }
        });

        binding.viewProduct7.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callWebpage("https://amzn.in/d/cLCIKF5");
            }
        });

        binding.viewProduct8.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callWebpage("https://amzn.in/d/1JqL46N");
            }
        });

        binding.viewProduct9.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callWebpage("https://amzn.in/d/9SRglb1");
            }
        });

        binding.viewProduct10.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callWebpage("https://amzn.in/d/7FhBqOQ");
            }
        });



//
        binding.claimClick1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                SharedPreferences sharedProf = getActivity().getApplicationContext().getSharedPreferences("saveProfileData", Context.MODE_PRIVATE);
                String specialBuy = sharedProf.getString("specialBuy", "");
                String claimStatus= sharedProf.getString("claimStatus", "");

                if(claimStatus.equals("1")){
                    if (callback != null) {
                        callback.onButtonClicked("Already claimed this reward, try other rewards","0");
                    }
                }else{

                    callMybalance(saveduserID,"250");

                }


            }
        });

        binding.claimClick3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callMybalance(saveduserID,"500");
            }
        });

        binding.claimClick2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callMybalance(saveduserID,"499");
            }
        });

        binding.claimClick4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callMybalance(saveduserID,"1999");
            }
        });

        binding.claimClick5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callMybalance(saveduserID,"3499");
            }
        });

        binding.claimClick6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callMybalance(saveduserID,"7198");
            }
        });

        binding.claimClick7.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callMybalance(saveduserID,"1399");
            }
        });

        binding.claimClick8.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callMybalance(saveduserID,"13999");
            }
        });

        binding.claimClick9.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callMybalance(saveduserID,"10999");
            }
        });

        binding.claimClick10.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callMybalance(saveduserID,"7499");
            }
        });

        binding.claimClick11.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callMybalance(saveduserID,"12999");
            }
        });

        binding.claimClick12.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callMybalance(saveduserID,"1299");
            }
        });

        return root;
    }

    private void callWebpage(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(url));
        startActivity(intent);
    }

    private void callMybalance(String saveduserID,String points) {
        apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy,String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {


                SharedPreferences sharedTrezzo = getActivity().getSharedPreferences("trezzoClaim", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorTrezzo = sharedTrezzo.edit();
                editorTrezzo.putString("trezzocoin", points);
                editorTrezzo.apply();

                if(Integer.parseInt(balance) >= Integer.parseInt(points)){

                    SharedPreferences sharedTrezzoAl = getActivity().getSharedPreferences("trezzoAlert", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editorTrezzoal = sharedTrezzoAl.edit();
                    editorTrezzoal.putString("trezzoalert", "");
                    editorTrezzoal.apply();

                    if (callback != null) {
                        callback.onButtonClicked("Claim Rewards","0");
                    }
                }else{

                    int calculate = Integer.parseInt(points) - Integer.parseInt(balance);

                    SharedPreferences sharedTrezzoAl = getActivity().getSharedPreferences("trezzoAlert", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editorTrezzoal = sharedTrezzoAl.edit();
                    editorTrezzoal.putString("trezzoalert", points);
                    editorTrezzoal.apply();

                    if (callback != null) {
                        callback.onButtonClicked("You need still "+String.valueOf(calculate)+" coins to claim this reward","0");
                    }
                }



            }

            @Override
            public void onError(String errorCode) {
                // Handle error

            }

        });
    }

    @Override
    public void onResume() {
        super.onResume();
        callMyProfile(saveduserID);

        callCommonData();
    }

    private void callCommonData() {

        apiCommonData = new APICommonData();
        apiCommonData.getcommonData(new APICommonData.AuthResponseCallback() {


            @Override
            public void onSuccess(String shareValue, String shareThreshold, String actualThreshold, String referralThreshold, String referralCommision, String idreferralCommision, String referalUpi, String firebasetrigger, String updateMinimum, String updateMaximum, String referalupiFirst,String distance ,String latitude, String longitude,String creatorRange,String creatorOther, String winnerRange, String winnerOther) {

                if(shareValue.equals("1")){
                    binding.claimLayout1.setVisibility(View.GONE);
                }else{
                    binding.claimLayout1.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onError(String errorCode) {


            }

        });
    }

    private void callMyProfile(String saveduserID) {

        apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy,String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {




            }

            @Override
            public void onError(String errorCode) {
                // Handle error

            }

        });
    }

}