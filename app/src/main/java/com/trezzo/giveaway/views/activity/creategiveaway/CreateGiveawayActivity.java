package com.trezzo.giveaway.views.activity.creategiveaway;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.databinding.ActivityCreateBinding;
import com.trezzo.giveaway.databinding.ActivityCreateGiveawayBinding;
import com.trezzo.giveaway.views.fragment.FragmentCreateGiveaway;
import com.trezzo.giveaway.views.pager.ViewPageGiveaway;
import com.trezzo.giveaway.views.pager.ViewPageScoreTab;

public class CreateGiveawayActivity extends AppCompatActivity implements FragmentCreateGiveaway.OnAssuredClickListener  {

    private ActivityCreateGiveawayBinding binding;

    String saveduserID,createType,upiID,
            isFisrtTime,prizeSplValue,userSplLimit,creatorSplValue,
            prizeValue,userLimit,creatorValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);



        binding = ActivityCreateGiveawayBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());   // ✅ use binding root instead of layout resource

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.themeblack2));

        if (getResources().getConfiguration().smallestScreenWidthDp < 600) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }

        SharedPreferences sharedPref = getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");

        Intent intent = getIntent();
        createType = intent.getStringExtra("createType");
        upiID = intent.getStringExtra("upiID");
        isFisrtTime = intent.getStringExtra("firstTime");

        prizeSplValue = intent.getStringExtra("prizeSplValue");
        userSplLimit = intent.getStringExtra("userSplLimit");
        creatorSplValue = intent.getStringExtra("creatorSplValue");

        prizeValue = intent.getStringExtra("prizeValue");
        userLimit = intent.getStringExtra("userLimit");
        creatorValue = intent.getStringExtra("creatorValue");




        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Create Giveaway"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("My Giveaways"));
        binding.tabLayout.getTabAt(0).select();

        ViewPageGiveaway viewPagerAdapter = new ViewPageGiveaway(this,createType,upiID,isFisrtTime,prizeSplValue,userSplLimit,creatorSplValue, prizeValue,userLimit,creatorValue);
        binding.viewPager.setAdapter(viewPagerAdapter);
        binding.viewPager.setUserInputEnabled(false);

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                binding.tabLayout.getTabAt(position).select();
            }
        });

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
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



//        String htmlText = "You will pay <b>1coin for 1 new follower</b> , if an user joined one giveaway (by following your channel) they can't join another giveaway created for same channel (no repeated joinings) <b>1 coin =  1 unique/real/new follower</b>";
//        binding.assuredinfo.assTxt1.setText(Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY));
//
//
//        String htmlText2 = "Example: You set a giveaway prize of <b>₹500.</b> If only <b>250 users</b> join, <b>₹250</b> will be deducted from your wallet. If <b>500</b> or more users join, only the maximum of <b>₹500</b> will be deducted.";
//        binding.assuredinfo.assTxt2.setText(Html.fromHtml(htmlText2, Html.FROM_HTML_MODE_LEGACY));


        binding.assuredinfo.assuredClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.assuredinfo.assuredLayout.setVisibility(View.GONE);
            }
        });

        binding.assuredinfo.assuredOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.assuredinfo.assuredLayout.setVisibility(View.GONE);
            }
        });

        binding.directinfo.directClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.directinfo.directLayout.setVisibility(View.GONE);
            }
        });

        binding.directinfo.directOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.directinfo.directLayout.setVisibility(View.GONE);
            }
        });

       // binding.giveawaySuccess.alertCalimShow.setVisibility(View.VISIBLE);
        binding.giveawaySuccess.alertCalimShowClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.giveawaySuccess.alertCalimShow.setVisibility(View.GONE);
            }
        });


        binding.twoXinfo.twoxOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.twoXinfo.twoxLayout.setVisibility(View.GONE);
            }
        });

        binding.twoXinfo.twoxClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.twoXinfo.twoxLayout.setVisibility(View.GONE);
            }
        });

        binding.scanEarn.scanEarnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.scanEarn.scanEarnLayout.setVisibility(View.GONE);
            }
        });

        binding.prmEarn.sprmEarnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.prmEarn.sprmEarnLayout.setVisibility(View.GONE);
            }
        });

        binding.sprGiveaway.sprgiveawayClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.sprGiveaway.sprgiveawayLayout.setVisibility(View.GONE);
            }
        });


        //CHAT INFO
        binding.giveawaySuccess.downarrowimage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.giveawaySuccess.uparrowimage.setVisibility(View.VISIBLE);
                binding.giveawaySuccess.downarrowimage.setVisibility(View.GONE);
                binding.giveawaySuccess.pinnedInfo.setVisibility(View.VISIBLE);
            }
        });

        binding.giveawaySuccess.uparrowimage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.giveawaySuccess.uparrowimage.setVisibility(View.GONE);
                binding.giveawaySuccess.downarrowimage.setVisibility(View.VISIBLE);
                binding.giveawaySuccess.pinnedInfo.setVisibility(View.GONE);
            }
        });

    }

    @Override
    public void onAssuredClicked(int value) {

        if (value == 0) {
            binding.assuredinfo.assuredLayout.setVisibility(View.VISIBLE);
        }else if (value == 1) {
            binding.directinfo.directLayout.setVisibility(View.VISIBLE);
        }else if (value == 2) {
            binding.twoXinfo.twoxLayout.setVisibility(View.VISIBLE);
        }else if (value == 3) {
            binding.scanEarn.scanEarnLayout.setVisibility(View.VISIBLE);
        }else if (value == 4) {
            binding.prmEarn.sprmEarnLayout.setVisibility(View.VISIBLE);
        }else if (value == 5) {
            binding.sprGiveaway.sprgiveawayLayout.setVisibility(View.VISIBLE);
        }else{

            binding.twoXinfo.twoxLayout.setVisibility(View.VISIBLE);
        }

       // Toast.makeText(this, "Received value from Fragment: " + value, Toast.LENGTH_SHORT).show();
    }

    // 🔹 Public method to switch tab
    public void switchToTab2() {
        binding.viewPager.setCurrentItem(1); // index starts at 0
    }
}