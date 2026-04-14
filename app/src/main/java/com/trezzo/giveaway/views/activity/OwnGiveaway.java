package com.trezzo.giveaway.views.activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.TranslateAnimation;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.adapter.AdapterCreatorList;
import com.trezzo.giveaway.adapter.AdapterGiveaway7;
import com.trezzo.giveaway.controllers.APIFollowCount;
import com.trezzo.giveaway.controllers.APIFollowRequest;
import com.trezzo.giveaway.controllers.APIFollowStatus;
import com.trezzo.giveaway.controllers.APIGiveAwayType15;
import com.trezzo.giveaway.controllers.APIGiveawayJoinedType;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.controllers.APIUnFollowRequest;
import com.trezzo.giveaway.databinding.ActivityDetailBinding;
import com.trezzo.giveaway.databinding.ActivityOwnGiveawayBinding;
import com.trezzo.giveaway.helper.OnFollowClickListener;
import com.trezzo.giveaway.helper.OnUnfollowListener;
import com.trezzo.giveaway.helper.ProfileViewModel;
import com.trezzo.giveaway.model.SharedViewModel;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivity;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivityCompleted;
import com.trezzo.giveaway.views.fragment.FragmentClaim;
import com.trezzo.giveaway.views.fragment.FragmentFollowers;
import com.trezzo.giveaway.views.fragment.FragmentFollowing;
import com.trezzo.giveaway.views.fragment.FragmentMyGiveaway;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class OwnGiveaway extends AppCompatActivity implements OnUnfollowListener{

    ActivityOwnGiveawayBinding binding;
    String creatorUserID,savedUserID,chooseTab;



    String giveawayCount,giveawayCount2;
    APIGiveawayJoinedType apiGiveAwayType15;
    APIProfile apiProfile;
    AdapterCreatorList adapterCreatorList;
    private SharedViewModel viewModel;
    int currentPage = 0,currentPage2 = 0,limitValue=0 ;

    private int[] androidColors;
    private Random random;

    private String getFollowCount, getFollowingCount;

    boolean isLoading = false;
    ProfileViewModel profileviewModel;

    Animation slideDown;

    String userFollowing ="0";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        binding = ActivityOwnGiveawayBinding.inflate(getLayoutInflater());

        //  EdgeToEdge.enable(this);
        setContentView(binding.getRoot());

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.themeblack2));
//
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });



        this.androidColors = getResources().getIntArray(R.array.androidcolors);
        this.random = new Random();



        Intent intent = getIntent();
        creatorUserID = intent.getStringExtra("creatorID");
        chooseTab = intent.getStringExtra("chooseTab");

        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        savedUserID = sharedPref.getString("userid", "");

        callFollowCount(creatorUserID);
        slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);



        profileviewModel =
                new ViewModelProvider(this).get(ProfileViewModel.class);


        binding.imgBackarrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.alertNoData.nodataContent.setText("Start Predict 4 Digit Number & Win Exciting Prizes");

//        binding.invitecode.setText("https://mytrezzo.com/creator/" +savedUserID);
//
        binding.shareprofile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("copy", "https://mytrezzo.com/creator/" +savedUserID);
                clipboard.setPrimaryClip(clip);

                Toast.makeText(OwnGiveaway.this, "Link Copied Successfully", Toast.LENGTH_SHORT).show();


            }
        });


//        viewModel = new ViewModelProvider(this)
//                .get(SharedViewModel.class);
//
//        viewModel.getTotal().observe(this, total -> {
//            giveawayCount = total;
//
//            TabLayout.Tab tab = binding.tabLayout.getTabAt(0);
//            if (tab != null) {
//                tab.setText("Giveaway (" + giveawayCount + ")");
//            }
//
//        });


        TranslateAnimation animation = new TranslateAnimation(
                0, 0,              // X: from → to
                -300, 0            // Y: from top → bottom
        );
        animation.setDuration(600);
        animation.setFillAfter(true);
        animation.setInterpolator(new AccelerateDecelerateInterpolator());

// IMPORTANT PART
        animation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                binding.instabannerimage.setVisibility(View.INVISIBLE);
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                binding.instabannerimage.setVisibility(View.VISIBLE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });

        binding.instabannerimage.startAnimation(animation);




        // binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Giveaway"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Supporters ("+getFollowCount+")"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Supporting ("+getFollowingCount+")"));
        ViewPagerProfile viewPagerAdapter = new ViewPagerProfile(OwnGiveaway.this);
        binding.viewPager.setAdapter(viewPagerAdapter);


        binding.joinedClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.viewPager.setCurrentItem(0, false);
                binding.tabLayout.getTabAt(0).select();
            }
        });


        binding.followersClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.viewPager.setCurrentItem(0, false);
                binding.tabLayout.getTabAt(0).select();
            }
        });


        binding.followingClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.viewPager.setCurrentItem(1, false);
                binding.tabLayout.getTabAt(1).select();
            }
        });




        if(chooseTab.equals("1")){

            binding.viewPager.setCurrentItem(0, false);
            binding.tabLayout.getTabAt(0).select();

        }else if(chooseTab.equals("2")){

            binding.viewPager.setCurrentItem(1, false);
            binding.tabLayout.getTabAt(1).select();
        }else{

            binding.viewPager.setCurrentItem(0, false);
            binding.tabLayout.getTabAt(0).select();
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


        //FollowClick
        binding.followClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callFollowerRequest(savedUserID, creatorUserID);
            }
        });


        binding.unfollowClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callUnFollowerRequest(savedUserID, creatorUserID);

            }
        });

        binding.giveawayList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(),CreatorGiveaway.class);
                intent.putExtra("creatorID", creatorUserID);
                intent.putExtra("userName", binding.txtName.getText().toString());
                startActivity(intent);
            }
        });


        binding.joinedGiveaway.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                APIFollowStatus apiFollowStatus = new APIFollowStatus();
                apiFollowStatus.checkfollowRequest(creatorUserID, savedUserID, new APIFollowStatus.AuthResponseCallback() {

                    @Override
                    public void onSuccess(String isFollowing) {

                        if(isFollowing.equals("1")){

                            Intent intent = new Intent(getApplicationContext(), JoinedGiveaway.class);
                            intent.putExtra("joineduserid", creatorUserID);
                            startActivity(intent);

                        }else{

                            showErrorMessage("This user must support you to view the giveaways they have joined.");

                        }
                    }

                    @Override
                    public void onError(String errorCode) {
                        showErrorMessage("This user must support you to view the giveaways they have joined.");
                    }
                });

            }
        });



        binding.floatingBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                APIFollowStatus apiFollowStatus = new APIFollowStatus();
                apiFollowStatus.checkfollowRequest(creatorUserID, savedUserID, new APIFollowStatus.AuthResponseCallback() {

                    @Override
                    public void onSuccess(String isFollowing) {

                        if(isFollowing.equals("1")){

                           binding.alertexclusive.exclusiveLayout.setVisibility(View.VISIBLE);

                        }else{

                           showErrorMessage("This customer must support you, then only you can send exclusive offers to them directly");

                        }
                    }

                    @Override
                    public void onError(String errorCode) {

                        showErrorMessage("This customer must support you, then only you can send exclusive offers to them directly");
                    }
                });

            }
        });



       binding.alertexclusive.editDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String date = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        binding.alertexclusive.editDate.setText(date);
                    },
                    year, month, day
            );

            datePickerDialog.show();
        });


        binding.alertexclusive.editTime.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(
                    this,
                    (view, selectedHour, selectedMinute) -> {
                        String time = String.format("%02d:%02d", selectedHour, selectedMinute);
                        binding.alertexclusive.editTime.setText(time);
                    },
                    hour,
                    minute,
                    true // true = 24-hour format, false = AM/PM
            );

            timePickerDialog.show();
        });

        binding.alertexclusive.exclusiveOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showErrorMessage("This feature under development!");
                binding.alertexclusive.exclusiveLayout.setVisibility(View.GONE);

                binding.alertexclusive.editDate.setText("");
                binding.alertexclusive.editTime.setText("");
                binding.alertexclusive.giveTitle.setText("");
                binding.alertexclusive.givedetaial.setText("");
            }
        });

        binding.alertexclusive.exclusiveClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //showErrorMessage("This feature under development!");
                binding.alertexclusive.exclusiveLayout.setVisibility(View.GONE);
                binding.alertexclusive.editDate.setText("");
                binding.alertexclusive.editTime.setText("");
                binding.alertexclusive.giveTitle.setText("");
                binding.alertexclusive.givedetaial.setText("");
            }
        });




    }

    private void checkFollowStatus(String saveduserID, String followingID) {

        APIFollowStatus apiFollowStatus = new APIFollowStatus();
        apiFollowStatus.checkfollowRequest(saveduserID, followingID, new APIFollowStatus.AuthResponseCallback() {

            @Override
            public void onSuccess(String isFollowing) {

                if(isFollowing.equals("1")){
                    binding.followClick.setVisibility(View.GONE);
                    binding.unfollowClick.setVisibility(View.VISIBLE);
                }else{

                    binding.followClick.setVisibility(View.VISIBLE);
                    binding.unfollowClick.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String errorCode) {
                binding.followClick.setVisibility(View.VISIBLE);
                binding.unfollowClick.setVisibility(View.GONE);
            }
        });

    }

    @Override
    public void onResume() {
        super.onResume();

        checkSpecialRequest();
        checkFollowStatus(savedUserID, creatorUserID);

    }


    private void callFollowerRequest(String saveduserID, String followingID) {

        APIFollowRequest apiFollowRequest = new APIFollowRequest();
        apiFollowRequest.sendfollowRequest(saveduserID, followingID, new APIFollowRequest.AuthResponseCallback() {

            @Override
            public void onSuccess() {

                binding.followClick.setVisibility(View.GONE);
                binding.unfollowClick.setVisibility(View.VISIBLE);
                callFollowCount(creatorUserID);

                profileviewModel.setUserId("1");        // 👈 send data

            }

            @Override
            public void onError(String errorCode) {

            }
        });


    }


    private void callUnFollowerRequest(String saveduserID, String followingID) {

        APIUnFollowRequest apiUnFollowRequest = new APIUnFollowRequest();
        apiUnFollowRequest.sendunfollowRequest(saveduserID, followingID, new APIUnFollowRequest.AuthResponseCallback() {

            @Override
            public void onSuccess() {

                binding.followClick.setVisibility(View.VISIBLE);
                binding.unfollowClick.setVisibility(View.GONE);
                callFollowCount(creatorUserID);

                profileviewModel.setUserId("1");

            }

            @Override
            public void onError(String errorCode) {

            }
        });

    }



    private void callFollowCount (String creatorUserID) {

        APIFollowCount apiProfile = new APIFollowCount();
        apiProfile.getFollowCount(creatorUserID, new APIFollowCount.AuthResponseCallback() {


            @Override
            public void onSuccess(String followingCount, String followerCount, String userName) {

                binding.txtName.setText(userName);

                binding.userName.setText(userName);

                binding.followCount.setText(followerCount);
                binding.followingCount.setText(followingCount);
                //   binding.userEmail.setText(userEmail);

                binding.iconText.setVisibility(View.VISIBLE);
                binding.iconText.setText(userName);
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

                // Apply the color filter to the image resource
                binding.imgProfile.setImageResource(R.drawable.circle_button);
                binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);

                getFollowCount = followerCount;
                getFollowingCount = followingCount;

                // ✅ UPDATE TAB COUNTS HERE
                //   TabLayout.Tab giveawayTab = binding.tabLayout.getTabAt(0);
                TabLayout.Tab followersTab = binding.tabLayout.getTabAt(0);
                TabLayout.Tab followingTab = binding.tabLayout.getTabAt(1);

//                if (giveawayTab != null) {
//                    giveawayTab.setText("Joined Giveaway");
//                }
                if (followersTab != null) {
                    followersTab.setText("Supporters (" + getFollowCount + ")");
                }
                if (followingTab != null) {
                    followingTab.setText("Supporting (" + getFollowingCount + ")");
                }
            }

            @Override
            public void onError(String errorCode) {

            }
        });
    }


    @Override
    public void onUnfollow(String followingId) {
        callFollowCount(creatorUserID);
    }

    public class ViewPagerProfile extends FragmentStateAdapter {



        public ViewPagerProfile(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }



        @NonNull
        @Override
        public Fragment createFragment(int position) {

            switch(position){

//                case 0:
//                    return  FragmentMyGiveaway.newInstance(creatorUserID);

                case 0:
                    return  FragmentFollowers.newInstance(creatorUserID);

                case 1:
                    return  FragmentFollowing.newInstance(creatorUserID);

            }

            return  FragmentClaim.newInstance();
        }

        @Override
        public int getItemCount() {
            return 2;
        }

    }


    private void checkSpecialRequest() {

        apiProfile = new APIProfile();
        apiProfile.getprofileResponse(creatorUserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy,String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {

                SharedPreferences sharedProf = getSharedPreferences("saveProfileData", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorProf = sharedProf.edit();
                editorProf.putString("specialBuy", specialBuy);
                editorProf.putString("claimStatus", claimStatus);
                editorProf.apply();


                callApiGiveAwayType(testValue,creatorUserID,0);

            }

            @Override
            public void onError(String errorCode) {
                // Handle error
                Toast.makeText(getApplicationContext(), "Fail", Toast.LENGTH_SHORT).show();

            }



        });
    }


    private void callApiGiveAwayType(String testValue, String savedUserID, int pageId) {

        apiGiveAwayType15 = new APIGiveawayJoinedType();
        apiGiveAwayType15.getapigiveawayType15(testValue,savedUserID, pageId,new APIGiveawayJoinedType.AuthResponseCallback() {


            @Override
            public void onError(String errorCode) {
                binding.joinedCount.setText("0");
            }

            @Override
            public void onSuccess(List<RepoGiveawayContest> modifiedList, int totalpages, String totalCount) {
                binding.joinedCount.setText(totalCount);
            }
        });


    }


    private void showErrorMessage(String content) {

        binding.alerterror.errorNotify.setAnimation(slideDown);
        binding.alerterror.errorNotify.setVisibility(View.VISIBLE);
        binding.alerterror.errorMessage.setText(content);
        binding.alerterror.errorNotify.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.themeblack2));
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.alerterror.errorNotify.setVisibility(View.GONE);
            }
        }, 5000);
    }


}