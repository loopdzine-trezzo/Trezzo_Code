package com.trezzo.giveaway.views.activity.detailpage;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.DownloadManager;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.leocardz.link.preview.library.LinkPreviewCallback;
import com.leocardz.link.preview.library.SourceContent;
import com.leocardz.link.preview.library.TextCrawler;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.adapter.AdapterParticipantAllComp;
import com.trezzo.giveaway.adapter.AdapterParticipantOwnLive;
import com.trezzo.giveaway.controllers.APIPdfClick;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.controllers.ApiPartcipantAll;
import com.trezzo.giveaway.controllers.ApiPartcipantOwn;
import com.trezzo.giveaway.databinding.ActivityDetailCompletedBinding;
import com.trezzo.giveaway.repository.RepoParticipantAll;
import com.trezzo.giveaway.repository.RepoParticipantOwn;
import com.trezzo.giveaway.views.activity.EnquiryActivity;
import com.trezzo.giveaway.views.activity.MainActivity;
import com.trezzo.giveaway.views.activity.OwnGiveaway;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class DetailActivityCompleted extends AppCompatActivity{

    ActivityDetailCompletedBinding binding;

    ApiPartcipantAll apiPartcipantAll;
    ApiPartcipantOwn apiPartcipantOwn;
    int currentPage = 0,currentPage2 = 0,limitValue=0 ;
    boolean isLoading = false;
    String conditions,giveawayType,giveawayCode,saveduserID,giveawayId,giveawayName,giveawayPdf,giveawayPassword,giveawayWinner;

    AdapterParticipantOwnLive adapterLeaderBoardOwn;
    AdapterParticipantAllComp adapterLeaderBoard;

    Animation slideDown;
    private long downloadId = -1; // Store the download ID for verification

    String ownClick,giveawayWinType,winInviter,namePromotersId,namePromoters;

    private  APIPdfClick apiPdfClick;

    private static final int REQUEST_CODE_WRITE_EXTERNAL_STORAGE = 1;

    private static final String FILE_PROVIDER_AUTHORITY = "com.trezzo.giveaway.fileprovider"; //

    private static final int REQUEST_CODE_OPEN_DOCUMENT = 1001;

    String resultPublished,team1Name,team2Name,team1Image,team2Image,giveawayEndDate,prizeAmount,joinedCountSpcl;

    private Handler handler;
    private final long SWITCH_DELAY_MS = 2000L; // show each for 4 seconds (adjustable)

    private boolean showingFirst = true;

    String channelImage,channelTitle,channelVerified,channelType,channelLink,createdByID,statusDone,postLink;

    private int[] androidColors;
    private Random random;

    private TextCrawler textCrawler;

    private  String triggerAlert,giveawayImage,creatorWinAmount;

    private String isFirstTime,isSelfieImg,isSelfie;

    APIProfile apiProfile;
    String conditionPoint1,conditionPoint2,conditionPoint3,conditionPoint4,conditionPoint5,visitorLimit,visitorJoined,promtersData;   // "shop" or "shops"


    private final Runnable switchRunnable = new Runnable() {
        @Override
        public void run() {
            toggleViewsWithAnimation();
            // re-post to continue loop
            handler.postDelayed(this, SWITCH_DELAY_MS);
        }
    };




    private BroadcastReceiver onDownloadComplete = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
            if (id == downloadId) {
                showErrorMessage("Download Completed");
                CallPdfRequest();

                binding.pdfTxt.setText("View PDF");
                binding.pdfDownload.setBackgroundResource(R.drawable.corner_button5);
                binding.pdfTxt.setTextColor(Color.parseColor("#E70505")); // Red color
            }

        }
    };

    private void CallPdfRequest() {

        apiPdfClick = new APIPdfClick();
        apiPdfClick.sendPdfRequest(saveduserID, "PDF COMPLETED "+ giveawayId, new APIPdfClick.AuthResponseCallback() {

            @Override
            public void onSuccess() {

            }

            @Override
            public void onError(String errorCode) {

            }
        });

    }

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


     //   EdgeToEdge.enable(this);

        binding = ActivityDetailCompletedBinding .inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.themeblack2));

        this.androidColors = getResources().getIntArray(R.array.androidcolors);
        this.random = new Random();


//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            Window window = getWindow();
//            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
//            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
//            window.setStatusBarColor(ContextCompat.getColor(this, R.color.black));
//        }
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            WindowInsetsController controller = getWindow().getInsetsController();
//            if (controller != null) {
//                controller.setSystemBarsAppearance(0,
//                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
//            }
//        }


        textCrawler = new TextCrawler();

        // ********* SHARED PREFERENCE *********
        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");
        handler = new Handler(Looper.getMainLooper());

        Intent intent = getIntent();
        giveawayId = intent.getStringExtra("giveawayId");
         giveawayName = intent.getStringExtra("giveawayName");
         giveawayType = intent.getStringExtra("giveawayType");
         giveawayPdf = intent.getStringExtra("giveawayPdf");
        String giveawayStartDate = intent.getStringExtra("giveawayStartDate");
         giveawayEndDate = intent.getStringExtra("giveawayEndDate");
         giveawayCode = intent.getStringExtra("giveawayCode");
         giveawayPassword = intent.getStringExtra("giveawayPassword");
        giveawayWinner = intent.getStringExtra("giveawayWinner");
        giveawayWinType = intent.getStringExtra("giveawayWinType");

        team1Name = intent.getStringExtra("team1Name");
        team2Name = intent.getStringExtra("team2Name");
        team1Image = intent.getStringExtra("team1Image");
        team2Image = intent.getStringExtra("team2Image");
        resultPublished = intent.getStringExtra("resultPublished");
        winInviter = intent.getStringExtra("winInviter");
        prizeAmount = intent.getStringExtra("prizeAmount");

        channelImage = intent.getStringExtra("channelImage");
        channelTitle = intent.getStringExtra("channelTitle");
        channelVerified = intent.getStringExtra("channelVerified");
        channelType = intent.getStringExtra("channelType");
        channelLink = intent.getStringExtra("channelLink");
        createdByID = intent.getStringExtra("channelCreatedId");
        statusDone = intent.getStringExtra("statusDone");
        postLink = intent.getStringExtra("postLink");
        isFirstTime = intent.getStringExtra("isFirstTime");
        giveawayImage = intent.getStringExtra("giveawayImage");
        creatorWinAmount = intent.getStringExtra("creatorWinAmount");
        joinedCountSpcl = intent.getStringExtra("joinedCountSpcl");

        isSelfie = intent.getStringExtra("isSelfie");
        isSelfieImg = intent.getStringExtra("isSelfieImg");
        conditions = intent.getStringExtra("conditions");
        visitorLimit = intent.getStringExtra("visitor_limit");
        visitorJoined = intent.getStringExtra("visitor_joined");

        promtersData = intent.getStringExtra("promoters");



        if("20".equals(giveawayType)){

            String[] parts2 = promtersData.split("@");

            if (parts2.length == 2) {
                namePromotersId = parts2[0];
                namePromoters = parts2[1];
            }




            String[] parts = conditions.split("@");

            String getLength = String.valueOf(parts.length);

            if (parts.length ==1) {
                conditionPoint1 = parts[0];   // "shop" or "shops"
            }else  if (parts.length ==2) {
                conditionPoint1 = parts[0];   // "shop" or "shops"
                conditionPoint2 = parts[1];
            }else  if (parts.length ==3) {
                conditionPoint1 = parts[0];   // "shop" or "shops"
                conditionPoint2 = parts[1];
                conditionPoint3 = parts[2];
            }else  if (parts.length ==4) {
                conditionPoint1 = parts[0];   // "shop" or "shops"
                conditionPoint2 = parts[1];
                conditionPoint3 = parts[2];
                conditionPoint4 = parts[3];

            }else  if (parts.length ==5) {
                conditionPoint1 = parts[0];   // "shop" or "shops"
                conditionPoint2 = parts[1];
                conditionPoint3 = parts[2];
                conditionPoint4 = parts[3];
                conditionPoint5 = parts[4];
            }else{

            }

//        String conditionPoint1 = parts[0];   // "shop" or "shops"
//        String conditionPoint2 = parts[1];
//        String conditionPoint3 = parts[2];
//        String conditionPoint4 = parts[3];
//        String conditionPoint5 = parts[4];

            binding.alertcondition.conditionTxt1.setText(conditionPoint1);


            if(conditionPoint2==null||conditionPoint2.isEmpty()){
                binding.alertcondition.showCondition2.setVisibility(View.GONE);
            }else{
                binding.alertcondition.conditionTxt2.setText(conditionPoint2);
                binding.alertcondition.showCondition2.setVisibility(View.VISIBLE);
            }

            if(conditionPoint3==null||conditionPoint3.isEmpty()){
                binding.alertcondition.showCondition3.setVisibility(View.GONE);
            }else{
                binding.alertcondition.conditionTxt3.setText(conditionPoint3);
                binding.alertcondition.showCondition3.setVisibility(View.VISIBLE);

            }

            if(conditionPoint4==null||conditionPoint4.isEmpty()){
                binding.alertcondition.showCondition4.setVisibility(View.GONE);
            }else{
                binding.alertcondition.conditionTxt4.setText(conditionPoint3);
                binding.alertcondition.showCondition4.setVisibility(View.VISIBLE);

            }

            if(conditionPoint5==null||conditionPoint5.isEmpty()){
                binding.alertcondition.showCondition5.setVisibility(View.GONE);
            }else{
                binding.alertcondition.conditionTxt5.setText(conditionPoint5);
                binding.alertcondition.showCondition5.setVisibility(View.VISIBLE);

            }

        }else{

        }
//        if(statusDone.equals("0")){
//            binding.enquirystatusTxt.setText("Pending");
//        }else{
//            binding.enquirystatusTxt.setText("Success");
//            binding.enquirystatusTxt.setTextColor(Color.parseColor("#2baf2b")); // HEX color
//        }

        if(giveawayType.equals("15")||giveawayType.equals("16")||giveawayType.equals("18") || giveawayType.equals("17")||giveawayType.equals("20")){

            if(statusDone.equals("1")){

                binding.alerthangfo.errorNotify.setBackgroundResource(R.drawable.corner_button_grad2);
                binding.alerthangfo.hangMessage.setText("Winner reported as pending");
                binding.alerthangfo.handImage.setImageResource(R.drawable.threat);
            }else{

                binding.alerthangfo.errorNotify.setBackgroundResource(R.drawable.corner_button_grad);
                binding.alerthangfo.hangMessage.setText("Track prize distribution details");
                binding.alerthangfo.handImage.setImageResource(R.drawable.trophyhang);
            }
        }else{

            if("147".equals(saveduserID)){
                if(statusDone.equals("1")){

                    binding.alerthangfo.errorNotify.setBackgroundResource(R.drawable.corner_button_grad2);
                    binding.alerthangfo.hangMessage.setText("Winner reported as pending");
                    binding.alerthangfo.handImage.setImageResource(R.drawable.threat);
                }else{

                    binding.alerthangfo.errorNotify.setBackgroundResource(R.drawable.corner_button_grad);
                    binding.alerthangfo.hangMessage.setText("Track prize distribution details");
                    binding.alerthangfo.handImage.setImageResource(R.drawable.trophyhang);
                }
            }else{
              binding.alerthangfo.errorNotify.setVisibility(View.GONE);

            }


        }


        binding.alertcondition.conditionOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertcondition.conditionLinear.setVisibility(View.GONE);
            }
        });


        binding.enquirystatusClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {



                if(saveduserID.equals("147")){
                    Intent intent = new Intent(getApplicationContext(), EnquiryActivity.class);
                    intent.putExtra("giveawayName", giveawayName);
                    intent.putExtra("giveawayEndDate", giveawayEndDate);
                    intent.putExtra("channelVerified", channelVerified);
                    intent.putExtra("isFirstTime", isFirstTime);
                    intent.putExtra("isSelfie", isSelfie);
                    intent.putExtra("isSelfieImg", isSelfieImg);
                    intent.putExtra("statusDone", statusDone);
                    intent.putExtra("promoterId", namePromotersId);
                    intent.putExtra("promoterName", namePromoters);
                    startActivity(intent);
                }else{
                   // winChecker(giveawayId,saveduserID,0,"0");
                    binding.alertRewardDetails.alertRewardDetails.setVisibility(View.VISIBLE);
                }


            }
        });




        IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(onDownloadComplete, filter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(onDownloadComplete, filter);
        }


        if(giveawayType.equals("9")){

            binding.alertwinlayout.windesctxt.setText("You've won with a correct prediction! Prize value will be adjusted as per total no. of predictions.");
            binding.alertwinlayout.winnersubtxt.setText("If above 1lakh predictions submitted in this giveaway, then full prize will be distributed");
            binding.alertwinlayout.winbtnname.setText("Claim History");

        }else if(giveawayType.equals("10")){

            binding.alertwinlayout.windesctxt.setText("You’ve won with a correct prediction! You can claim your prize now.");
            binding.alertwinlayout.winnersubhide.setVisibility(View.GONE);
            binding.alertwinlayout.winbtnname.setText("Claim History");

        }else{

        }

        binding.alertRewardDetails.alertRewardDetailsOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertRewardDetails.alertRewardDetails.setVisibility(View.GONE);
            }
        });

        /*ANIMATION*/
        slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);


        binding.pdfpassword.setText(giveawayPassword);

        binding.txtName.setText(giveawayName);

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
                        loadparticipantAll(giveawayId,saveduserID,currentPage);
//                        if (ownClick == null || ownClick.isEmpty()) {
//                            loadparticipantAll(giveawayId,saveduserID,currentPage);
//                        }else{
//                            loadparticipantOwn(giveawayId,saveduserID,currentPage);
//                        }
                    }
                }
            }
        });

        if (postLink == null || postLink.isEmpty()) {
            binding.previewHolder.setVisibility(View.GONE);
        }else{
            // binding.previewHolder.setVisibility(View.VISIBLE);
            showPostPreview();
            binding.previewHolder.setVisibility(View.VISIBLE);
            // binding.progressLink.setVisibility(View.VISIBLE);
        }


        SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
        Date date = null;
        try {
            date = inputFormat.parse(giveawayEndDate);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        String output = outputFormat.format(date);
        binding.txtDate.setText(output);

        if(giveawayType.equals("1")){
            binding.matchStatus.setText("Completed");
            binding.matchUpdateLayout.setVisibility(View.VISIBLE);

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.iphone) // shown while loading
                    .load(R.drawable.iphone)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Find & Win\n#iPhone17");
            binding.giveawayDesc.setText("Find 5 Digit Number & Win Prizes");

            binding.editOtpView.setOTP(giveawayCode);
            binding.editOtpView.setVisibility(View.VISIBLE);
            binding.editOtpView2.setVisibility(View.GONE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView5.setVisibility(View.GONE);


        }else  if(giveawayType.equals("2")){

            binding.matchStatus.setText("Completed");
            binding.matchUpdateLayout.setVisibility(View.VISIBLE);

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.samsung) // shown while loading
                    .load(R.drawable.samsung)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Find & Win\n#SamsungFold6");
            binding.giveawayDesc.setText("Find 5 Digit Number & Win Prizes");

            binding.editOtpView.setOTP(giveawayCode);
            binding.editOtpView.setVisibility(View.VISIBLE);
            binding.editOtpView2.setVisibility(View.GONE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView5.setVisibility(View.GONE);

        }else  if(giveawayType.equals("3")){

            binding.matchStatus.setText("Completed");
            binding.matchUpdateLayout.setVisibility(View.VISIBLE);

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.sonytv) // shown while loading
                    .load(R.drawable.sonytv)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Find & Win\n#Sony Tv");
            binding.giveawayDesc.setText("Find 5 Digit Number & Win Prizes");

            binding.editOtpView.setOTP(giveawayCode);
            binding.editOtpView.setVisibility(View.VISIBLE);
            binding.editOtpView2.setVisibility(View.GONE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView5.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);

        }else  if(giveawayType.equals("4")){

            binding.matchStatus.setText("Completed");
            binding.matchUpdateLayout.setVisibility(View.VISIBLE);

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize500) // shown while loading
                    .load(R.drawable.prize500)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Find & Win\n₹5000 Cash");
            binding.giveawayDesc.setText("Find 4 Digit Number & Win Cash Prizes");


            binding.editOtpView2.setOTP(giveawayCode);


            binding.editOtpView.setVisibility(View.GONE);
            binding.editOtpView2.setVisibility(View.VISIBLE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView5.setVisibility(View.GONE);

        }else  if(giveawayType.equals("5")) {

            binding.matchStatus.setText("Completed");
            binding.matchUpdateLayout.setVisibility(View.VISIBLE);

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize10) // shown while loading
                    .load(R.drawable.prize10)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Find & Win\n₹10 Cash");
            binding.giveawayDesc.setText("Find 2 Digit Number & Win Cash Prizes");


            binding.editOtpView3.setOTP(giveawayCode);

            binding.editOtpView.setVisibility(View.GONE);
            binding.editOtpView2.setVisibility(View.GONE);
            binding.editOtpView3.setVisibility(View.VISIBLE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView5.setVisibility(View.GONE);

        } else if(giveawayType.equals("7")){

            if (winInviter.equals("1")) {

                Glide.with(getApplicationContext())
                        .asGif()
                        .placeholder(R.drawable.prize10) // shown while loading
                        .load(R.drawable.prize10)
                        .into(binding.giveawayImg);


                binding.giveawayTitle.setText("Find & Win \n₹"+prizeAmount);
                binding.giveawayDesc.setText("Find 3 Digit Number (000 to 999)");


                binding.editOtpView3.setOTP(giveawayCode);

                binding.editOtpView.setVisibility(View.GONE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.VISIBLE);


            }else{

                Glide.with(getApplicationContext())
                        .asGif()
                        .placeholder(R.drawable.prize10) // shown while loading
                        .load(R.drawable.prize10)
                        .into(binding.giveawayImg);


                binding.giveawayTitle.setText("Find & Win \n₹"+prizeAmount);
                binding.giveawayDesc.setText("Find 3 Digit Number (00 to 99)");


                binding.editOtpView3.setOTP(giveawayCode);

                binding.editOtpView.setVisibility(View.GONE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.VISIBLE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);

            }



            }else  if(giveawayType.equals("8")){


            binding.predictionTxt.setText("No one predicted the 'Correct Score'");
            binding.giveawayTitle.setText("Predict ScoreBoard & Win #iPhone 17");
            binding.giveawayDesc.setText("Predict Scores & Win Prizes");


            binding.matchUpdateLayout.setVisibility(View.VISIBLE);
            binding.winningNumber.setVisibility(View.GONE);
            binding.teamName1.setText(team1Name);
            binding.teamName2.setText(team2Name);
            binding.teamNameliv1.setText(team1Name);
            binding.teamNameliv2.setText(team2Name);

            Glide.with(this)
                    .load(team1Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImg1);

            Glide.with(this)
                    .load(team2Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImg2);

            Glide.with(this)
                    .load(team1Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImgliv1);

            Glide.with(this)
                    .load(team2Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImgliv2);



            String giveawayWinner1 = giveawayCode;

          //  String giveawayWinner = "126/4 & 321/6";

            String text1 = "", text2 = "", text3 = "", text4 = "";

            try {
                // Split by "&"
                String[] parts = giveawayWinner1.split("&");

                // Always check array lengths before accessing
                if (parts.length > 0) {
                    String[] firstPair = parts[0].trim().split("/");
                    if (firstPair.length >= 2) {
                        text1 = firstPair[0].trim();
                        text2 = firstPair[1].trim();
                    }
                }

                if (parts.length > 1) {
                    String[] secondPair = parts[1].trim().split("/");
                    if (secondPair.length >= 2) {
                        text3 = secondPair[0].trim();
                        text4 = secondPair[1].trim();
                    }
                }

            } catch (Exception e) {
                System.out.println("Error parsing giveawayWinner: " + e.getMessage());
            }

            binding.editRun1.setText(text1);
            binding.editWicket1.setText(text2);

            binding.editRun2.setText(text3);
            binding.editWicket2.setText(text4);




            if(resultPublished.equals("0")){
                binding.matchStatus.setText("• Live");
                binding.scoreHolderlive.setVisibility(View.VISIBLE);
                binding.winningScore.setVisibility(View.GONE);

                Animation slideUp = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_in_top_to_bottom);
                binding.matchLiveStatus.startAnimation(slideUp);
                binding.matchLiveStatus.setVisibility(View.VISIBLE);

            }else if(resultPublished.equals("2")){

                binding.matchStatus.setText("Cancelled");
                binding.scoreHolderlive.setVisibility(View.VISIBLE);
                binding.winningScore.setVisibility(View.GONE);

                Animation slideUp = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_in_top_to_bottom);
                binding.matchLiveStatus.startAnimation(slideUp);
                binding.matchLiveStatus.setVisibility(View.VISIBLE);


            }else{
                binding.matchStatus.setText("Completed");
                binding.winningScore.setVisibility(View.VISIBLE);
                binding.scoreHolderlive.setVisibility(View.GONE);
                binding.matchLiveStatus.setVisibility(View.GONE);

            }
            binding.pdfLayout.setVisibility(View.GONE);

        }else  if(giveawayType.equals("9")) {

            binding.predictionTxt.setText("No one predicted the 'Correct Score'");
            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize500) // shown while loading
                    .load(R.drawable.prize500)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Predict Score & Win ₹"+prizeAmount);
            binding.giveawayDesc.setText("Predict Score & Win Prizes");


            binding.matchUpdateLayout.setVisibility(View.VISIBLE);
            binding.winningNumber.setVisibility(View.GONE);
            binding.teamName1.setText(team1Name);
            binding.teamName2.setText(team2Name);
            binding.teamNameliv1.setText(team1Name);
            binding.teamNameliv2.setText(team2Name);

            Glide.with(this)
                    .load(team1Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImg1);

            Glide.with(this)
                    .load(team2Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImg2);

            Glide.with(this)
                    .load(team1Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImgliv1);

            Glide.with(this)
                    .load(team2Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImgliv2);


            String giveawayWinner1 = giveawayCode;

            //  String giveawayWinner = "126/4 & 321/6";

            String text1 = "", text2 = "", text3 = "", text4 = "";

            try {
                // Split by "&"
                String[] parts = giveawayWinner1.split("&");

                // Always check array lengths before accessing
                if (parts.length > 0) {
                    String[] firstPair = parts[0].trim().split("/");
                    if (firstPair.length >= 2) {
                        text1 = firstPair[0].trim();
                        text2 = firstPair[1].trim();
                    }
                }

                if (parts.length > 1) {
                    String[] secondPair = parts[1].trim().split("/");
                    if (secondPair.length >= 2) {
                        text3 = secondPair[0].trim();
                        text4 = secondPair[1].trim();
                    }
                }

            } catch (Exception e) {
                System.out.println("Error parsing giveawayWinner: " + e.getMessage());
            }

            if (winInviter.equals("2")) {
                binding.editRun2.setText(text1);
                binding.editWicket2.setText(text2);
            } else {
                binding.editRun1.setText(text1);
                binding.editWicket1.setText(text2);
            }


            if (resultPublished.equals("0")) {

                binding.matchStatus.setText("• Live");
                binding.scoreHolderlive.setVisibility(View.VISIBLE);
                binding.winningScore.setVisibility(View.GONE);

                Animation slideUp = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_in_top_to_bottom);
                binding.matchLiveStatus.startAnimation(slideUp);
                binding.matchLiveStatus.setVisibility(View.VISIBLE);

                callScoreBoardHideLive9();

            }else if (resultPublished.equals("2")) {

                binding.matchStatus.setText("Cancelled");
                binding.scoreHolderlive.setVisibility(View.VISIBLE);
                binding.winningScore.setVisibility(View.GONE);

                Animation slideUp = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_in_top_to_bottom);
                binding.matchLiveStatus.startAnimation(slideUp);
                binding.matchLiveStatus.setVisibility(View.VISIBLE);

                callScoreBoardHideLive9();

        }else{
                binding.matchStatus.setText("Completed");
                binding.winningScore.setVisibility(View.VISIBLE);
                binding.scoreHolderlive.setVisibility(View.GONE);
                binding.matchLiveStatus.setVisibility(View.GONE);
                binding.scoreBoardvs.setVisibility(View.GONE);
               callScoreBoardHide9();

            }
            binding.pdfLayout.setVisibility(View.GONE);

        }else  if(giveawayType.equals("10")){

            binding.predictionTxt.setText("No one predicted the 'Correct Score'");

        Glide.with(getApplicationContext())
                .asGif()
                .placeholder(R.drawable.prize500) // shown while loading
                .load(R.drawable.prize500)
                .into(binding.giveawayImg);

        binding.giveawayTitle.setText("Predict Score & Win ₹"+prizeAmount+" Rupees");
        binding.giveawayDesc.setText("Predict Runs & Win Prizes");


        binding.matchUpdateLayout.setVisibility(View.VISIBLE);
        binding.winningNumber.setVisibility(View.GONE);
        binding.teamName1.setText(team1Name);
        binding.teamName2.setText(team2Name);
        binding.teamNameliv1.setText(team1Name);
        binding.teamNameliv2.setText(team2Name);

        Glide.with(this)
                .load(team1Image)
                .placeholder(R.drawable.ic_launcher_background)
                .into(binding.teamImg1);

        Glide.with(this)
                .load(team2Image)
                .placeholder(R.drawable.ic_launcher_background)
                .into(binding.teamImg2);

        Glide.with(this)
                .load(team1Image)
                .placeholder(R.drawable.ic_launcher_background)
                .into(binding.teamImgliv1);

        Glide.with(this)
                .load(team2Image)
                .placeholder(R.drawable.ic_launcher_background)
                .into(binding.teamImgliv2);




        String giveawayWinner1 = giveawayCode;

        if(winInviter.equals("2")){
            binding.editCompScore2.setOTP(giveawayWinner1);
        }else{
            binding.editCompScore1.setOTP(giveawayWinner1);
        }







        if(resultPublished.equals("0")){

            binding.matchStatus.setText("• Live");
            binding.scoreHolderlive.setVisibility(View.VISIBLE);
            binding.winningScore.setVisibility(View.GONE);

            Animation slideUp = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_in_top_to_bottom);
            binding.matchLiveStatus.startAnimation(slideUp);
            binding.matchLiveStatus.setVisibility(View.VISIBLE);

            callScoreBoardHideLive();



        }else if(resultPublished.equals("2")){

            binding.matchStatus.setText("Cancelled");
            binding.scoreHolderlive.setVisibility(View.VISIBLE);
            binding.winningScore.setVisibility(View.GONE);

            Animation slideUp = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_in_top_to_bottom);
            binding.matchLiveStatus.startAnimation(slideUp);
            binding.matchLiveStatus.setVisibility(View.VISIBLE);

            callScoreBoardHideLive();
        }
        else{
            binding.matchStatus.setText("Completed");
            binding.winningScore.setVisibility(View.VISIBLE);
            binding.scoreHolderlive.setVisibility(View.GONE);
            binding.matchLiveStatus.setVisibility(View.GONE);
            binding.scoreBoardvs.setVisibility(View.GONE);
            callScoreBoardHide();

        }
        binding.pdfLayout.setVisibility(View.GONE);


    }else if(giveawayType.equals("15")){
            binding.layout2.setVisibility(View.VISIBLE);
            binding.matchStatus.setText("Completed");
            binding.matchUpdateLayout.setVisibility(View.VISIBLE);

            callCreatedProfile(createdByID);
            binding.telegramClick.setVisibility(View.GONE);

            Glide.with(getApplicationContext())
                    .asBitmap()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(R.drawable.prize30)
                    .into(binding.giveawayImg);

            Glide.with(getApplicationContext())
                    .asBitmap()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(channelImage)
                    .into(binding.sponImg);




            if(channelType.equals("1")){

                if(channelTitle== null || channelTitle.isEmpty()){
                    binding.giveawayTitle.setText("Subscribe & Win\n₹" +prizeAmount);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    binding.giveawayTitle.setText("Subscribe & Win\n" +channelTitle);
                    binding.giveawayDesc.setText("Rewards Worth ₹"+prizeAmount);


                }

                binding.btnTxt.setText("View Channel");
                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                if(channelVerified.equals("1")) {




//                    binding.giveawayTitle.setText("Subscribe & Win\n ₹" + channelTitle);
//                    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");
                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                    int color = ContextCompat.getColor(this, R.color.greencolor);
                    binding.sponSubTitle.setTextColor(color);
                    binding.creatorStatus.setText("Verified");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);
                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));




                }else  if(channelVerified.equals("1")){


//                    binding.giveawayTitle.setText("Subscribe & Win\n " + channelTitle);
//
//                    binding.giveawayDesc.setText("Win Rewards Worth ₹"+prizeAmount);

                    binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));


                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else {

//                    binding.giveawayTitle.setText("Subscribe & Win\n " + channelTitle);
//
//                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);


                }

            }else{
                binding.btnTxt.setText("View Page");
                binding.sponLink.setBackgroundResource(R.drawable.insta_btn);

                if(channelTitle== null || channelTitle.isEmpty()){
                    binding.giveawayTitle.setText("Follow & Win\n₹" +prizeAmount);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    binding.giveawayTitle.setText("Follow & Win\n" +channelTitle);
                    binding.giveawayDesc.setText("Rewards Worth ₹"+prizeAmount);


                }

                if(channelVerified.equals("1")) {

//                    binding.giveawayTitle.setText("Follow & Win\n ₹" + channelTitle);
//                    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");
                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                    int color = ContextCompat.getColor(this, R.color.greencolor);
                    binding.sponSubTitle.setTextColor(color);
                    binding.creatorStatus.setText("Verified");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);
                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));



                }else  if(channelVerified.equals("2")){

//                    binding.giveawayTitle.setText("Follow & Win\n " + channelTitle);
//
//                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.creatorStatus.setText("Un-Verified");

//                    binding.sponSubTitle.setText("Creator's ─ Direct Reward");
//                    int color = ContextCompat.getColor(this, R.color.themeblack);
//                    binding.sponSubTitle.setTextColor(color);

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else {
//                    binding.giveawayTitle.setText("Follow & Win\n " + channelTitle);
//
//                    binding.giveawayDesc.setText("Win Rewards Worth ₹"+prizeAmount);

                    binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }
            }


            binding.editOtpView2.setOTP(giveawayCode);

            binding.sponsorsection.setVisibility(View.VISIBLE);
            binding.userProfile.setVisibility(View.VISIBLE);
            binding.sponTitle.setText(giveawayName);

            binding.editOtpView.setVisibility(View.GONE);
            binding.editOtpView2.setVisibility(View.VISIBLE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView5.setVisibility(View.GONE);


        }else if(giveawayType.equals("16") || giveawayType.equals("17")){


            binding.matchStatus.setText("Completed");
            binding.matchUpdateLayout.setVisibility(View.VISIBLE);

            callCreatedProfile(createdByID);
            binding.telegramClick.setVisibility(View.GONE);

            Glide.with(getApplicationContext())
                    .asBitmap()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(R.drawable.prize30)
                    .into(binding.giveawayImg);

            Glide.with(getApplicationContext())
                    .asBitmap()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(channelImage)
                    .into(binding.sponImg);




            if(channelType.equals("1")){


                if(channelTitle== null || channelTitle.isEmpty()){
                    binding.giveawayTitle.setText("Subscribe & Win\n₹" +prizeAmount);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    binding.giveawayTitle.setText("Subscribe & Win\n" +channelTitle);
                    binding.giveawayDesc.setText("Rewards Worth ₹"+prizeAmount);


                }

                binding.btnTxt.setText("View Channel");
                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                if(channelVerified.equals("1")) {

//                    binding.giveawayTitle.setText("Subscribe & Win\n " + channelTitle);
//                    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");
                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                    int color = ContextCompat.getColor(this, R.color.greencolor);
                    binding.sponSubTitle.setTextColor(color);
                    binding.creatorStatus.setText("Verified");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);
                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));




                }else  if(channelVerified.equals("1")){

//
//                    binding.giveawayTitle.setText("Subscribe & Win\n " + channelTitle);
//
//                    binding.giveawayDesc.setText("Win Rewards Worth ₹"+prizeAmount);

                    binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));


                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else {

//                    binding.giveawayTitle.setText("Subscribe & Win\n " + channelTitle);
//
//                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);


                }

            }else{
                binding.btnTxt.setText("View Page");
                binding.sponLink.setBackgroundResource(R.drawable.insta_btn);
                if(channelTitle== null || channelTitle.isEmpty()){
                    binding.giveawayTitle.setText("Follow & Win\n₹" +prizeAmount);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    binding.giveawayTitle.setText("Follow & Win\n" +channelTitle);
                    binding.giveawayDesc.setText("Rewards Worth ₹"+prizeAmount);


                }

                if(channelVerified.equals("1")) {

//                    binding.giveawayTitle.setText("Follow & Win\n " + channelTitle);
//                    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");
//                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                    int color = ContextCompat.getColor(this, R.color.greencolor);
                    binding.sponSubTitle.setTextColor(color);
                    binding.creatorStatus.setText("Verified");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);
                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));



                }else  if(channelVerified.equals("2")){

//                    binding.giveawayTitle.setText("Follow & Win\n " + channelTitle);
//
//                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.creatorStatus.setText("Un-Verified");

//                    binding.sponSubTitle.setText("Creator's ─ Direct Reward");
//                    int color = ContextCompat.getColor(this, R.color.themeblack);
//                    binding.sponSubTitle.setTextColor(color);

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else {
//                    binding.giveawayTitle.setText("Follow & Win\n " + channelTitle);
//
//                    binding.giveawayDesc.setText("Win Rewards Worth ₹"+prizeAmount);

                    binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }
            }


            binding.editOtpView2.setOTP(giveawayCode);

            binding.sponsorsection.setVisibility(View.VISIBLE);
            binding.userProfile.setVisibility(View.VISIBLE);
            binding.sponTitle.setText(giveawayName);

            binding.editOtpView.setVisibility(View.GONE);
            binding.editOtpView2.setVisibility(View.VISIBLE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView5.setVisibility(View.GONE);


        }else if(giveawayType.equals("18")){
            binding.layout2.setVisibility(View.VISIBLE);
            if(channelVerified.equals("1")){
                binding.spclInfo.setVisibility(View.VISIBLE);
            }else{
                binding.spclInfo.setVisibility(View.GONE);
            }



            binding.creatorStatus.setVisibility(View.VISIBLE);
            binding.creatorStatus.setText("Creator earned ₹"+creatorWinAmount);

            binding.matchStatus.setText("Completed");
            binding.matchUpdateLayout.setVisibility(View.VISIBLE);

            callCreatedProfile(createdByID);
            binding.telegramClick.setVisibility(View.GONE);

            Glide.with(getApplicationContext())
                    .asBitmap()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(R.drawable.prize30)
                    .into(binding.giveawayImg);

            Glide.with(getApplicationContext())
                    .asBitmap()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(giveawayImage)
                    .into(binding.sponImg);




            if(channelType.equals("1")){
                binding.sponLink.setVisibility(View.GONE);
                binding.btnTxt.setText("View Channel");
                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                if(channelVerified.equals("1")) {

                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    // binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);

                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);



                }else  if(channelVerified.equals("2")){

                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                   // binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);

                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else {
                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    // binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);

                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }

            }else{
                binding.sponLink.setVisibility(View.GONE);
                binding.btnTxt.setText("View Page");
                binding.sponLink.setBackgroundResource(R.drawable.insta_btn);


                if(channelVerified.equals("1")) {

                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    // binding.creatorStatus.setText("Un-Verified");

//                    binding.sponSubTitle.setText("Creator's ─ Direct Reward");
//                    int color = ContextCompat.getColor(this, R.color.themeblack);
//                    binding.sponSubTitle.setTextColor(color);

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);

                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);


                }else  if(channelVerified.equals("2")){

                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                   // binding.creatorStatus.setText("Un-Verified");

//                    binding.sponSubTitle.setText("Creator's ─ Direct Reward");
//                    int color = ContextCompat.getColor(this, R.color.themeblack);
//                    binding.sponSubTitle.setTextColor(color);

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);

                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else {
                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Win Rewards Worth ₹"+prizeAmount);

                  //  binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed Rewards");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }
            }


            binding.editOtpView2.setOTP(giveawayCode);

            binding.sponsorsection.setVisibility(View.VISIBLE);
            binding.userProfile.setVisibility(View.VISIBLE);
            binding.sponTitle.setText(giveawayName);

            binding.editOtpView.setVisibility(View.GONE);
            binding.editOtpView2.setVisibility(View.VISIBLE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView5.setVisibility(View.GONE);


        }else if(giveawayType.equals("19")){
            binding.creatorStatus.setVisibility(View.VISIBLE);
            binding.creatorStatus.setText("Creator earned ₹"+creatorWinAmount);
            binding.alertDisqulify.giveawaydisqulify.setVisibility(View.VISIBLE);

            binding.matchStatus.setText("Completed");
            binding.matchUpdateLayout.setVisibility(View.VISIBLE);

            callCreatedProfile(createdByID);
            binding.telegramClick.setVisibility(View.GONE);

            Glide.with(getApplicationContext())
                    .asBitmap()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(R.drawable.prize30)
                    .into(binding.giveawayImg);

            Glide.with(getApplicationContext())
                    .asBitmap()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(giveawayImage)
                    .into(binding.sponImg);




            if(channelType.equals("1")){
                binding.sponLink.setVisibility(View.GONE);
                binding.btnTxt.setText("View Channel");
                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                if(channelVerified.equals("1")) {

                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    // binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);

                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);



                }else  if(channelVerified.equals("2")){

                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                   // binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);

                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else {
                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Win Rewards Worth ₹"+prizeAmount);

                  //  binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));


                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed Rewards");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }

            }else{
                binding.sponLink.setVisibility(View.GONE);
                binding.btnTxt.setText("View Page");
                binding.sponLink.setBackgroundResource(R.drawable.insta_btn);


                if(channelVerified.equals("1")) {

                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    //  binding.creatorStatus.setText("Un-Verified");

//                    binding.sponSubTitle.setText("Creator's ─ Direct Reward");
//                    int color = ContextCompat.getColor(this, R.color.themeblack);
//                    binding.sponSubTitle.setTextColor(color);

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);

                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else  if(channelVerified.equals("2")){

                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                  //  binding.creatorStatus.setText("Un-Verified");

//                    binding.sponSubTitle.setText("Creator's ─ Direct Reward");
//                    int color = ContextCompat.getColor(this, R.color.themeblack);
//                    binding.sponSubTitle.setTextColor(color);

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);

                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else {
                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Win Rewards Worth ₹"+prizeAmount);

                //    binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed Rewards");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }
            }


            binding.editOtpView2.setOTP(giveawayCode);

            binding.sponsorsection.setVisibility(View.VISIBLE);
            binding.userProfile.setVisibility(View.VISIBLE);
            binding.sponTitle.setText(giveawayName);

            binding.editOtpView.setVisibility(View.GONE);
            binding.editOtpView2.setVisibility(View.VISIBLE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView5.setVisibility(View.GONE);


        }else if(giveawayType.equals("20")){

            binding.layout2.setVisibility(View.VISIBLE);
            binding.giveawayCondition.setVisibility(View.GONE);
            binding.giveawayCondition.setPaintFlags(binding.giveawayCondition.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);


            if(channelVerified.equals("1")){
                binding.spclInfo.setVisibility(View.VISIBLE);
            }else{
                binding.spclInfo.setVisibility(View.GONE);
            }



            binding.creatorStatus.setVisibility(View.GONE);
            binding.creatorStatus.setText("Creator earned ₹"+creatorWinAmount);

            binding.matchStatus.setText("Completed");
            binding.matchUpdateLayout.setVisibility(View.VISIBLE);

            callCreatedProfile(createdByID);
            binding.telegramClick.setVisibility(View.GONE);

            Glide.with(getApplicationContext())
                    .asBitmap()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(R.drawable.prize30)
                    .into(binding.giveawayImg);

            Glide.with(getApplicationContext())
                    .asBitmap()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(giveawayImage)
                    .into(binding.sponImg);




            if(channelType.equals("1")){
                binding.sponLink.setVisibility(View.GONE);
                binding.btnTxt.setText("View Channel");
                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                if(channelVerified.equals("1")) {

                    if(channelTitle== null || channelTitle.isEmpty()){
                        binding.giveawayTitle.setText("Join & Win\n₹" +prizeAmount);
                        binding.giveawayDesc.setText("Join Now & Win Rewards");

                    }else{
                        binding.giveawayTitle.setText("Join & Win\n" +channelTitle);
                        binding.giveawayDesc.setText("Rewards Worth ₹"+prizeAmount);


                    }



                  //  binding.giveawayDesc.setText("Join Now & Win Rewards");

                    // binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);



                }else  if(channelVerified.equals("2")){

                    if(channelTitle== null || channelTitle.isEmpty()){
                        binding.giveawayTitle.setText("Join & Win\n₹" +prizeAmount);
                        binding.giveawayDesc.setText("Join Now & Win Rewards");

                    }else{
                        binding.giveawayTitle.setText("Join & Win\n" +channelTitle);
                        binding.giveawayDesc.setText("Rewards Worth ₹"+prizeAmount);


                    }


                    // binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else {
                    if(channelTitle== null || channelTitle.isEmpty()){
                        binding.giveawayTitle.setText("Join & Win\n₹" +prizeAmount);
                        binding.giveawayDesc.setText("Join Now & Win Rewards");

                    }else{
                        binding.giveawayTitle.setText("Join & Win\n" +channelTitle);
                        binding.giveawayDesc.setText("Rewards Worth ₹"+prizeAmount);


                    }


                    // binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }

            }else{
                binding.sponLink.setVisibility(View.GONE);
                binding.btnTxt.setText("View Page");
                binding.sponLink.setBackgroundResource(R.drawable.insta_btn);


                if(channelVerified.equals("1")) {

                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    // binding.creatorStatus.setText("Un-Verified");

//                    binding.sponSubTitle.setText("Creator's ─ Direct Reward");
//                    int color = ContextCompat.getColor(this, R.color.themeblack);
//                    binding.sponSubTitle.setTextColor(color);

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);


                }else  if(channelVerified.equals("2")){

                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    // binding.creatorStatus.setText("Un-Verified");

//                    binding.sponSubTitle.setText("Creator's ─ Direct Reward");
//                    int color = ContextCompat.getColor(this, R.color.themeblack);
//                    binding.sponSubTitle.setTextColor(color);

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);

                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else {
                    binding.giveawayTitle.setText("Join & Win\n " + channelTitle);

                    binding.giveawayDesc.setText("Win Rewards Worth ₹"+prizeAmount);

                    //  binding.creatorStatus.setText("Un-Verified");

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }
            }


            binding.editOtpView2.setOTP(giveawayCode);

            binding.sponsorsection.setVisibility(View.VISIBLE);
            binding.userProfile.setVisibility(View.VISIBLE);
            binding.creatorStatus.setVisibility(View.GONE);
            binding.sponTitle.setText(giveawayName);

            binding.editOtpView.setVisibility(View.GONE);
            binding.editOtpView2.setVisibility(View.VISIBLE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView5.setVisibility(View.GONE);


        }else{

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(R.drawable.prize30)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Find & Win\n₹"+prizeAmount+" Cash");
            binding.giveawayDesc.setText("Find 1 Digit Number & Win Cash Prizes");


            binding.editOtpView4.setOTP(giveawayCode);

            binding.editOtpView.setVisibility(View.GONE);
            binding.editOtpView2.setVisibility(View.GONE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.VISIBLE);
            binding.editOtpView5.setVisibility(View.GONE);

        }

        binding.giveawayCondition.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertcondition.conditionLinear.setVisibility(View.VISIBLE);
            }
        });


        binding.profileView.setPaintFlags(binding.profileView.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        binding.profileView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), OwnGiveaway.class);
                intent.putExtra("creatorID", createdByID);
                intent.putExtra("chooseTab", "0");
                startActivity(intent);
            }
        });


        binding.sponLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (channelType.equals("1")) {

                    String url = channelLink;
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse(url));
                    intent.setPackage("com.google.android.youtube"); // Telegram package

                    try {
                        startActivity(intent);
                    } catch (ActivityNotFoundException e) {
                        // Fallback to browser if WhatsApp is not installed
                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        startActivity(browserIntent);
                    }


                }
                else if (channelType.equals("2")) {
                    String url = channelLink;
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse(url));
                    intent.setPackage("com.instagram.android"); // Telegram package

                    try {
                        startActivity(intent);
                    } catch (ActivityNotFoundException e) {
                        // Fallback to browser if WhatsApp is not installed
                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        startActivity(browserIntent);
                    }



                }
            }
        });


        binding.alertverifyBTN.alertVerifyClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertverifyBTN.verifySuccess.setVisibility(View.GONE);
            }
        });

        if(isSelfie.equals("0")){
            binding.alertverifyBTN.verifySuccess.setVisibility(View.GONE);
        }else{
            if(giveawayType.equals("15")||giveawayType.equals("16")||giveawayType.equals("18")||giveawayType.equals("17")){

                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        binding.alertverifyBTN.verifySuccess.setVisibility(View.VISIBLE);

                        Animation animation = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_up_slow);
                        binding.alertverifyBTN.cardFront.setVisibility(View.VISIBLE);
                        binding.alertverifyBTN.cardFront.startAnimation(animation);
                        binding.alertverifyBTN.animationView.setVisibility(View.VISIBLE);
                        binding.alertverifyBTN.animationView.playAnimation();
                        binding.alertverifyBTN.animationView2.setVisibility(View.VISIBLE);
                        binding.alertverifyBTN.animationView2.playAnimation();
                    }
                }, 1000);

            }else{

                binding.alertverifyBTN.verifySuccess.setVisibility(View.GONE);

            }




        }



        ObjectAnimator animator = ObjectAnimator.ofFloat(binding.alerthangfo.errorNotify, "translationY", 0f, -20f);
        animator.setDuration(1000);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.start();

       // binding.alerthangfo.handClick.setPaintFlags(binding.alerthangfo.handClick.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);



        blurBackground();

//        binding.clickAll.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                binding.clickAll.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.themeblack));
//                binding.txtClickAll.setTextColor(Color.WHITE);
//
//                binding.clickOwn.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.tooglebtn));
//                binding.txtClickOwn.setTextColor(Color.parseColor("#222936"));
//
//                binding.recyclerViewLeaderboard.setVisibility(View.VISIBLE);
//                binding.recyclerViewLeaderboardown.setVisibility(View.GONE);
//                loadparticipantAll(giveawayId,saveduserID,0);
//                currentPage = 0;
//                ownClick = "";
//            }
//        });
//
//
//        binding.clickOwn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//
//                binding.clickAll.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.tooglebtn));
//                binding.txtClickAll.setTextColor(Color.parseColor("#222936"));
//
//                binding.clickOwn.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.themeblack));
//                binding.txtClickOwn.setTextColor(Color.WHITE);
//
//                binding.recyclerViewLeaderboard.setVisibility(View.GONE);
//                binding.recyclerViewLeaderboardown.setVisibility(View.VISIBLE);
//
//                loadparticipantOwn(giveawayId,saveduserID,0);
//                currentPage = 0;
//                ownClick = "1";
//            }
//        });


        binding.layoutTC.tcOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutTC.tcLayout.setVisibility(View.GONE);
            }
        });

        binding.layoutTC.tcClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutTC.tcLayout.setVisibility(View.GONE);
            }
        });

        binding.copypassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Get text from TextView
                String textToCopy = giveawayPassword;

                // Copy text to clipboard
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("label", textToCopy);
                clipboard.setPrimaryClip(clip);

                // Show Toast
                Toast.makeText(getApplicationContext(), "Password Copied", Toast.LENGTH_SHORT).show();
            }
        });

        String checkPdf = giveawayPdf.replaceAll("https://www.trezzo.fun/production/uploads/giveaway/", "");
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File pdfFile = new File(downloadsDir, checkPdf);

        if (pdfFile.exists()) {

            binding.pdfTxt.setText("View PDF");
            binding.pdfDownload.setBackgroundResource(R.drawable.corner_button5);
           // binding.passbck.setBackgroundColor(Color.parseColor("#E3EEF8"));
            binding.pdfTxt.setTextColor(Color.parseColor("#E70505")); // Red color


            // Get the existing layout params
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) binding.pdfImg.getLayoutParams();
            params.leftMargin = 15;

            LinearLayout.LayoutParams params2 = (LinearLayout.LayoutParams) binding.pdfTxt.getLayoutParams();
            params2.rightMargin = 15;

            binding.pdfImg.setLayoutParams(params);
            binding.pdfTxt.setLayoutParams(params2);
            binding.passTxt.setTextColor(Color.parseColor("#DC0B0B")); // Red color


        } else {

            binding.pdfTxt.setText("Download PDF");
            binding.pdfDownload.setBackgroundResource(R.drawable.corner_button4);
            binding.passbck.setBackgroundColor(Color.parseColor("#FFECEC"));
            binding.passTxt.setTextColor(Color.parseColor("#DC0B0B")); // Red color


        }

        binding.pdfDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                downloadPdf(giveawayPdf);
            }
        });

        Glide.with(getApplicationContext())
                .asGif()
                .placeholder(R.drawable.animback) // shown while loading
                .load(R.drawable.animback)
                .into(binding.animbackground);

        Glide.with(getApplicationContext())
                .asGif()
                .placeholder(R.drawable.animback) // shown while loading
                .load(R.drawable.animback)
                .into(binding.animbackground2);

   if(resultPublished.equals("0")){
       binding.layoutRefund.setVisibility(View.GONE);
       binding.matchliv.setText("Match is live now");

   }else if(resultPublished.equals("2")){
       binding.layoutRefund.setVisibility(View.GONE);
       binding.matchliv.setText("Match Cancelled");

   }else{

       if(giveawayWinner.equals("1")){
           binding.layoutRefund.setVisibility(View.GONE);

           if(giveawayType.equals("15") || giveawayType.equals("16") || giveawayType.equals("17")){
               binding.layoutEnquiryStatus.setVisibility(View.VISIBLE);
           }else{
               binding.layoutEnquiryStatus.setVisibility(View.GONE);
           }

       }else{

           new Handler().postDelayed(new Runnable() {
               @Override
               public void run() {


                   binding.noWinnerClick.setVisibility(View.VISIBLE);
                   binding.noWinnerClick2.setVisibility(View.GONE);

                   Animation slideUp = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_in_top_to_bottom);
                   binding.layoutRefund.startAnimation(slideUp);
                   binding.layoutRefund.setVisibility(View.VISIBLE);
                   binding.layoutEnquiryStatus.setVisibility(View.GONE);
               }

           }, 300);
       }
   }




        binding.noWinnerClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(giveawayType.equals("8") || giveawayType.equals("9") || giveawayType.equals("10")){
                    showErrorMessage("\uD83D\uDC49 No one predicted the correct winning number for this giveaway, so no prize was issued.");

                }else{
                    showErrorMessage("\uD83D\uDC49 No one predicted the correct winning number for this giveaway, so runner-up prize will be issued.");

                }

                 }
        });

        binding.uparrowimage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.recyclerViewLeaderboardown.setVisibility(View.GONE);
                binding.leaderViewmore.setVisibility(View.GONE);
                binding.downarrowimage.setVisibility(View.VISIBLE);
                binding.uparrowimage.setVisibility(View.GONE);
            }
        });

        binding.leaderViewmore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentPage2++;
                binding.ownProgressbar.setVisibility(View.VISIBLE);
                loadparticipantOwn(giveawayId,saveduserID,currentPage2,"1");
            }
        });

        binding.alertwinlayout.alertWinnerClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerAlert = "1";
                binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);
            }
        });

      //  binding.alertwinlayout.animationView.playAnimation();


        binding.alerthangfo.handClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerAlert = "1";
                binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);
                Intent intent = new Intent(getApplicationContext(), EnquiryActivity.class);
                intent.putExtra("giveawayName", giveawayName);
                intent.putExtra("giveawayEndDate", giveawayEndDate);
                intent.putExtra("channelVerified", channelVerified);
                intent.putExtra("giveawayType", giveawayType);
                intent.putExtra("isFirstTime", isFirstTime);
                intent.putExtra("isSelfie", isSelfie);
                intent.putExtra("isSelfieImg", isSelfieImg);
                intent.putExtra("statusDone", statusDone);
                intent.putExtra("promoterId", namePromotersId);
                intent.putExtra("promoterName", namePromoters);
                startActivity(intent);
            }
        });

        binding.alerthangfo.errorNotify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerAlert = "1";
                binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);
                Intent intent = new Intent(getApplicationContext(), EnquiryActivity.class);
                intent.putExtra("giveawayName", giveawayName);
                intent.putExtra("giveawayEndDate", giveawayEndDate);
                intent.putExtra("channelVerified", channelVerified);
                intent.putExtra("giveawayType", giveawayType);
                intent.putExtra("isFirstTime", isFirstTime);
                intent.putExtra("isSelfie", isSelfie);
                intent.putExtra("isSelfieImg", isSelfieImg);
                intent.putExtra("statusDone", statusDone);
                intent.putExtra("promoterId", namePromotersId);
                intent.putExtra("promoterName", namePromoters);
                startActivity(intent);
            }
        });

        binding.alertwinlayout.alertWinnerClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(giveawayType.equals("9") || giveawayType.equals("10") || giveawayType.equals("6")){

//                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
//                    intent.putExtra(MainActivity.EXTRA_NAV, R.id.nav_reward);
//// safe flags so we reuse existing MainActivity if present
//                    intent.putExtra("extra_data", "1"); // 👈 pass extra data
//                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
//                    startActivity(intent);

                    triggerAlert = "1";
                    binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);
                    Intent intent = new Intent(getApplicationContext(), EnquiryActivity.class);
                    intent.putExtra("giveawayName", giveawayName);
                    intent.putExtra("giveawayEndDate", giveawayEndDate);
                    intent.putExtra("channelVerified", channelVerified);
                    intent.putExtra("giveawayType", giveawayType);
                    intent.putExtra("isFirstTime", isFirstTime);
                    intent.putExtra("isSelfie", isSelfie);
                    intent.putExtra("isSelfieImg", isSelfieImg);
                    intent.putExtra("statusDone", statusDone);
                    intent.putExtra("promoterId", namePromotersId);
                    intent.putExtra("promoterName", namePromoters);
                    startActivity(intent);

                }else if(giveawayType.equals("15")) {
                    triggerAlert = "1";
                    binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);
                    Intent intent = new Intent(getApplicationContext(), EnquiryActivity.class);
                    intent.putExtra("giveawayName", giveawayName);
                    intent.putExtra("giveawayEndDate", giveawayEndDate);
                    intent.putExtra("channelVerified", channelVerified);
                    intent.putExtra("giveawayType", giveawayType);
                    intent.putExtra("isFirstTime", isFirstTime);
                    intent.putExtra("isSelfie", isSelfie);
                    intent.putExtra("isSelfieImg", isSelfieImg);
                    intent.putExtra("statusDone", statusDone);
                    intent.putExtra("promoterId", namePromotersId);
                    intent.putExtra("promoterName", namePromoters);
                    startActivity(intent);
                }else if(giveawayType.equals("18")) {
                    triggerAlert = "1";
                    binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);
                    Intent intent = new Intent(getApplicationContext(), EnquiryActivity.class);
                    intent.putExtra("giveawayName", giveawayName);
                    intent.putExtra("giveawayEndDate", giveawayEndDate);
                    intent.putExtra("channelVerified", channelVerified);
                    intent.putExtra("giveawayType", giveawayType);
                    intent.putExtra("isFirstTime", isFirstTime);
                    intent.putExtra("isSelfie", isSelfie);
                    intent.putExtra("isSelfieImg", isSelfieImg);
                    intent.putExtra("statusDone", statusDone);
                    intent.putExtra("promoterId", namePromotersId);
                    intent.putExtra("promoterName", namePromoters);
                    startActivity(intent);
                }else{
//                    triggerAlert = "1";
//                    sendEmail();
//                    binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);

                    triggerAlert = "1";
                    binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);
                    Intent intent = new Intent(getApplicationContext(), EnquiryActivity.class);
                    intent.putExtra("giveawayName", giveawayName);
                    intent.putExtra("giveawayEndDate", giveawayEndDate);
                    intent.putExtra("channelVerified", channelVerified);
                    intent.putExtra("giveawayType", giveawayType);
                    intent.putExtra("isFirstTime", isFirstTime);
                    intent.putExtra("isSelfie", isSelfie);
                    intent.putExtra("isSelfieImg", isSelfieImg);
                    intent.putExtra("statusDone", statusDone);
                    intent.putExtra("promoterId", namePromotersId);
                    intent.putExtra("promoterName", namePromoters);
                    startActivity(intent);

                }

                }

        });


        binding.alertpdfDialog.viewpdfBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Toast.makeText(getApplicationContext(), "PDF EXISTS: " + pdfFile.getAbsolutePath(), Toast.LENGTH_SHORT).show();
                binding.alertpdfDialog.pdfdownloadAlert.setVisibility(View.GONE);
                String checkPdf = giveawayPdf.replaceAll("https://www.trezzo.fun/production/uploads/giveaway/", "");
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File pdfFile = new File(downloadsDir, checkPdf);
                Uri pdfUri = FileProvider.getUriForFile(getApplicationContext(), FILE_PROVIDER_AUTHORITY, pdfFile);
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(pdfUri, "application/pdf");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                if (intent.resolveActivity(getApplicationContext().getPackageManager()) != null) {
                    startActivity(intent);
                    //  Toast.makeText(getActivity(), "No app available to view PDF", Toast.LENGTH_SHORT).show();
                } else {
                    //  Toast.makeText(getActivity(), "No app available to view PDF", Toast.LENGTH_SHORT).show();
                }
            }
        });

        binding.alertpdfDialog.openfolderBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertpdfDialog.pdfdownloadAlert.setVisibility(View.GONE);
                // This opens the system’s built-in Downloads app
                Intent intent = new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS);
                startActivity(intent);
            }
        });

        binding.alertpdfDialog.cancelledMatchClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertpdfDialog.pdfdownloadAlert.setVisibility(View.GONE);
            }
        });

        binding.telegramClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
        });

        binding.alertpdfDialog.telegramclick.setPaintFlags(binding.alertpdfDialog.telegramclick.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.alertpdfDialog.telegramclick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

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
        });


        binding.sponTypeInfoClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(giveawayType.equals("18")){
                    binding.alertcreatorInfo.creatorLayout.setVisibility(View.GONE);
                    binding.alertassuredInfo.directLayout.setVisibility(View.GONE);
                    binding.alerttrezguaInfo.trezzoGuarntReward.setVisibility(View.VISIBLE);
                }else {
                    if (channelVerified.equals("2")) {

                        if (isFirstTime.equals("1")) {
                            binding.alertcreatorInfo.creatorLayout.setVisibility(View.GONE);
                            binding.alertassuredInfo.directLayout.setVisibility(View.VISIBLE);
                        } else {
                            binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                            binding.alertassuredInfo.directLayout.setVisibility(View.GONE);
                        }

                    } else if (channelVerified.equals("0")) {

                        if (isFirstTime.equals("1")) {
                            binding.alertcreatorInfo.creatorLayout.setVisibility(View.GONE);
                            binding.alertassuredInfo.directLayout.setVisibility(View.VISIBLE);
                        } else {
                            binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                            binding.alertassuredInfo.directLayout.setVisibility(View.GONE);
                        }

                    } else {

                        binding.alertcreatorInfo.creatorLayout.setVisibility(View.GONE);
                        binding.alertassuredInfo.directLayout.setVisibility(View.VISIBLE);
                    }

                }




            }
        });


        binding.alerttrezguaInfo.trezzoGuarntRewardOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alerttrezguaInfo.trezzoGuarntReward.setVisibility(View.GONE);
            }
        });

        binding.alertcreatorInfo.creatorOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertcreatorInfo.creatorLayout.setVisibility(View.GONE);
            }
        });

        binding.alertassuredInfo.directOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertassuredInfo.directLayout.setVisibility(View.GONE);
            }
        });


//        Glide.with(this)
//                .asGif()
//                .placeholder(R.drawable.profileconfetti) // shown while loading
//                .load(R.drawable.profileconfetti)
//                .into(binding.alertverifyBTN.imgAnim);
//
//        binding.alertverifyBTN.imgAnim.setVisibility(View.VISIBLE);


        Glide.with(this)
                .load(isSelfieImg)
                .placeholder(R.drawable.card_background)
                .into(binding.alertverifyBTN.imgProfile);


        binding.alertDisqulify.giveawaydisqulifyOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                binding.alertDisqulify.giveawaydisqulify.setVisibility(View.GONE);
            }
        });

        binding.spclInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertspclgiveaway.spclgiveaway.setVisibility(View.VISIBLE);
            }
        });

        binding.alertspclgiveaway.spclgiveawayClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertspclgiveaway.spclgiveaway.setVisibility(View.GONE);
            }
        });

    }

    private void   callCreatedProfile (String saveduserID) {

        APIProfile apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy,String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {

                binding.userName.setText(userName);
                binding.iconText.setText(userName);
                if (androidColors != null && androidColors.length > 0) {
                    int randomIndex = random.nextInt(androidColors.length);
                    int randomAndroidColor = androidColors[randomIndex];
                    String colorCode = String.format("#%06x", (0xFFFFFF & randomAndroidColor));

                    binding.imgProfile.setImageResource(R.drawable.circle_button);
                    binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);
                }


            }

            @Override
            public void onError(String errorCode) {


            }

        });
    }

    private void callScoreBoardHide() {

        binding.scoreHide1.setVisibility(View.GONE);
        binding.scoreHide2.setVisibility(View.GONE);

        binding.scorevsComplete.setVisibility(View.GONE);
        binding.scoreComHide1.setVisibility(View.GONE);
        binding.scoreComHide2.setVisibility(View.GONE);

        if(winInviter.equals("2")){
            binding.scoreboardComplete2.setVisibility(View.VISIBLE);
            binding.scoreboardComplete1.setVisibility(View.GONE);


            binding.linCompScore1.setVisibility(View.GONE);
            binding.linCompScore2.setVisibility(View.VISIBLE);

        }else{
            binding.scoreboardComplete2.setVisibility(View.GONE);
            binding.scoreboardComplete1.setVisibility(View.VISIBLE);

            binding.linCompScore1.setVisibility(View.VISIBLE);
            binding.linCompScore2.setVisibility(View.GONE);

        }



    }


    private void callScoreBoardHideLive() {

        binding.scoreBoardvs.setVisibility(View.GONE);

        binding.scoreHide1.setVisibility(View.GONE);
        binding.scoreHide2.setVisibility(View.GONE);

        if(winInviter.equals("2")){
            binding.scoreBoard2.setVisibility(View.VISIBLE);
            binding.scoreBoard1.setVisibility(View.GONE);

            binding.editCompScore1.setVisibility(View.GONE);
            binding.editCompScore2.setVisibility(View.VISIBLE);

            binding.linLivScore1.setVisibility(View.GONE);
            binding.linLivScore2.setVisibility(View.VISIBLE);
        }else{
            binding.scoreBoard2.setVisibility(View.GONE);
            binding.scoreBoard1.setVisibility(View.VISIBLE);

            binding.editCompScore1.setVisibility(View.VISIBLE);
            binding.editCompScore2.setVisibility(View.GONE);

            binding.linLivScore1.setVisibility(View.VISIBLE);
            binding.linLivScore2.setVisibility(View.GONE);
        }



    }

    private void callScoreBoardHide9() {


        binding.scorevsComplete.setVisibility(View.GONE);

        if(winInviter.equals("2")){
            binding.scoreboardComplete2.setVisibility(View.VISIBLE);
            binding.scoreboardComplete1.setVisibility(View.GONE);


            binding.scoreComHide1.setVisibility(View.GONE);
            binding.scoreComHide2.setVisibility(View.VISIBLE);




        }else{
            binding.scoreboardComplete2.setVisibility(View.GONE);
            binding.scoreboardComplete1.setVisibility(View.VISIBLE);

            binding.scoreComHide1.setVisibility(View.VISIBLE);
            binding.scoreComHide2.setVisibility(View.GONE);


        }



    }


    private void callScoreBoardHideLive9() {

        binding.scoreBoardvs.setVisibility(View.GONE);


        if(winInviter.equals("2")){
            binding.scoreBoard2.setVisibility(View.VISIBLE);
            binding.scoreBoard1.setVisibility(View.GONE);
            binding.editCompScore1.setVisibility(View.GONE);
            binding.editCompScore2.setVisibility(View.VISIBLE);
        }else{
            binding.scoreBoard2.setVisibility(View.GONE);
            binding.scoreBoard1.setVisibility(View.VISIBLE);
            binding.editCompScore1.setVisibility(View.VISIBLE);
            binding.editCompScore2.setVisibility(View.GONE);
        }



    }

    private void downloadPdf(String fileUrl) {




        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {

            if (ContextCompat.checkSelfPermission(getApplicationContext(), android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(DetailActivityCompleted.this,
                        new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        REQUEST_CODE_WRITE_EXTERNAL_STORAGE);
                Toast.makeText(getApplicationContext(), "Permission Denied", Toast.LENGTH_SHORT).show();

            } else {

                Toast.makeText(getApplicationContext(), "Permission Granted", Toast.LENGTH_SHORT).show();

            }

        }else{

            String checkPdf = giveawayPdf.replaceAll("https://www.trezzo.fun/production/uploads/giveaway/", "");
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File pdfFile = new File(downloadsDir, checkPdf);

            if (pdfFile.exists()) {

                // Toast.makeText(getApplicationContext(), "PDF EXISTS: " + pdfFile.getAbsolutePath(), Toast.LENGTH_SHORT).show();

                binding.alertpdfDialog.pdfdownloadAlert.setVisibility(View.VISIBLE);



            } else {

                Context context = getApplicationContext();
                if (context == null) return;

                DownloadManager downloadManager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
                Uri uri = Uri.parse(fileUrl);
                String fileName = uri.getLastPathSegment();

                DownloadManager.Request request = new DownloadManager.Request(uri);
                request.setTitle(fileName);
                request.setDescription("Downloading contest PDF...");
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);

                if (downloadManager != null) {
                    downloadId = downloadManager.enqueue(request);
                    //Toast.makeText(context, "Download started", Toast.LENGTH_SHORT).show();
                    //  showErrorMessage("Downloading...");

                } else {
                    Toast.makeText(context, "Download manager not available", Toast.LENGTH_SHORT).show();
                }

            }


//
        }

    }
    private void loadparticipantAll(String unqiueId,String userId, int pageId) {

        if (pageId > limitValue) {
            //    binding.pageLoadingTxt.setVisibility(View.GONE);
            return;
        }

        apiPartcipantAll = new ApiPartcipantAll();
        apiPartcipantAll.getparticipantAll(unqiueId,"", pageId, new ApiPartcipantAll.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoParticipantAll> modifiedList,int totalPage, String  totalCount, String uniqueCode) {
                binding.progressCircular.setVisibility(View.GONE);
             //   binding.participantCount.setText("Participants ("+totalCount+")");
                binding.alertNodata.nodataError.setVisibility(View.GONE);
                binding.leaderBoardTitle.setVisibility(View.VISIBLE);

                if (pageId == 0) {
                    // Clear the adapter data if it's the first page
                    if (adapterLeaderBoard != null) {
                        adapterLeaderBoard.getData().clear();
                    }
                }

                if (adapterLeaderBoard == null) {

                    adapterLeaderBoard = new AdapterParticipantAllComp(getApplicationContext(),modifiedList,giveawayType,giveawayEndDate);
                    binding.recyclerViewLeaderboard.setLayoutManager(new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.VERTICAL, false));
                    binding.recyclerViewLeaderboard.setAdapter(adapterLeaderBoard);

                }else{

                    adapterLeaderBoard.getData().addAll(modifiedList);
                    adapterLeaderBoard.notifyDataSetChanged();
                }

                limitValue =totalPage-1;

            }

            @Override
            public void onError(String errorCode) {
                // Handle error
                if(errorCode.equals("400")){
                  //  binding.participantCount.setText("Participant");
                    binding.leaderBoardTitle.setVisibility(View.GONE);
                    binding.alertNodata.nodataError.setVisibility(View.VISIBLE);
                    binding.progressCircular.setVisibility(View.GONE);

                }else{

                    showErrorMessage(getString(R.string.error_api));

                }

            }



        });
    }

    private void winChecker(String unqiueId,String userId, int pageId, String loadValue) {



        apiPartcipantOwn = new ApiPartcipantOwn();
        apiPartcipantOwn.getparticipantOwn(unqiueId,userId, pageId, new ApiPartcipantOwn.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoParticipantOwn> modifiedList, int totalPage, String totalCount,String winnerFlasg, String winnerUserId) {

                if(saveduserID.equals(winnerUserId)){
                    Intent intent = new Intent(getApplicationContext(), EnquiryActivity.class);
                    intent.putExtra("giveawayName", giveawayName);
                    intent.putExtra("giveawayEndDate", giveawayEndDate);
                    intent.putExtra("channelVerified", channelVerified);
                    intent.putExtra("giveawayType", giveawayType);
                    intent.putExtra("isFirstTime", isFirstTime);
                    intent.putExtra("isSelfie", isSelfie);
                    intent.putExtra("isSelfieImg", isSelfieImg);
                    intent.putExtra("statusDone", statusDone);
                    intent.putExtra("promoterId", namePromotersId);
                    intent.putExtra("promoterName", namePromoters);
                    startActivity(intent);
                }else{
                    Toast.makeText(getApplicationContext(),"No Winner",Toast.LENGTH_SHORT).show();
                }


            }

            @Override
            public void onError(String errorCode) {
                binding.alertRewardDetails.alertRewardDetails.setVisibility(View.VISIBLE);

            }



        });
    }

    private void loadparticipantOwn(String unqiueId,String userId, int pageId, String loadValue) {

        if (pageId > limitValue) {
            binding.ownProgressbar.setVisibility(View.GONE);
            return;
        }

        apiPartcipantOwn = new ApiPartcipantOwn();
        apiPartcipantOwn.getparticipantOwn(unqiueId,userId, pageId, new ApiPartcipantOwn.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoParticipantOwn> modifiedList, int totalPage, String totalCount,String winnerFlasg, String winnerUserId) {
                binding.leaderboardTitle.setText("My Participation ("+totalCount+")");
                binding.ownProgressbar.setVisibility(View.GONE);

                int getCount = Integer.parseInt(totalCount);



                if(loadValue.equals("0")){

                    if(getCount == 0){
                        binding.ownList.setVisibility(View.GONE);
                    }else{
                        binding.ownList.setVisibility(View.VISIBLE);
                        binding.downarrowimage.setVisibility(View.VISIBLE);
                        binding.uparrowimage.setVisibility(View.GONE);
                        binding.ownProgressbar.setVisibility(View.GONE);
                    }
                }else{

                    binding.ownList.setVisibility(View.VISIBLE);
                    binding.downarrowimage.setVisibility(View.GONE);
                    binding.uparrowimage.setVisibility(View.VISIBLE);
                    binding.ownProgressbar.setVisibility(View.GONE);
                }

                if("1".equals(winnerFlasg)){

                    // save userId in local (SharedPreferences)
                    SharedPreferences prefs = getSharedPreferences("winner_prefs", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("WINNER_USER_ID", winnerUserId);
                    editor.putString("CREATOR_USER_ID", createdByID);
                    editor.putString("GIVEAWAY_ID", giveawayId);
                    editor.putString("STATUS_DONE", statusDone);
                    editor.apply();


                    if(giveawayType.equals("6")){
                        binding.alertwinlayout.winnersubtxt.setVisibility(View.GONE);
                    }else{
                        binding.alertwinlayout.winnersubtxt.setVisibility(View.VISIBLE);
                    }

                   if(TextUtils.isEmpty(triggerAlert)){
                       if(giveawayType.equals("19")){
                           binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);
                       }else{
                           binding.alertwinlayout.alertWinnerLayout.setVisibility(View.VISIBLE);
                       }

                   }else{
                       binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);

                   }

                }else{
                    SharedPreferences prefs = getSharedPreferences("winner_prefs", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("WINNER_USER_ID",winnerUserId);
                    editor.putString("CREATOR_USER_ID", createdByID);
                    editor.putString("GIVEAWAY_ID", giveawayId);
                    editor.putString("STATUS_DONE", statusDone);
                    editor.apply();

                    if(giveawayType.equals("15") || giveawayType.equals("16") || giveawayType.equals("17")) {
                        binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);
                    }else{

                    }


                }


                binding.downarrowimage.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

//                        if("1".equals(winnerFlasg)){
//                            binding.alertwinlayout.alertWinnerLayout.setVisibility(View.VISIBLE);
//
//                        }else{
//                            binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);
//                        }

                        if(getCount>=20){
                            binding.leaderViewmore.setVisibility(View.VISIBLE);
                        }else{
                            binding.leaderViewmore.setVisibility(View.GONE);
                        }
                        binding.recyclerViewLeaderboardown.setVisibility(View.VISIBLE);
                        binding.downarrowimage.setVisibility(View.GONE);
                        binding.uparrowimage.setVisibility(View.VISIBLE);
                    }
                });


                if (pageId == 0) {
                    // Clear the adapter data if it's the first page
                    if (adapterLeaderBoardOwn != null) {
                        adapterLeaderBoardOwn.getData().clear();
                    }
                }

                if (adapterLeaderBoardOwn == null) {

                    adapterLeaderBoardOwn = new AdapterParticipantOwnLive(DetailActivityCompleted.this,modifiedList);
                    binding.recyclerViewLeaderboardown.setLayoutManager(new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.VERTICAL, false));
                    binding.recyclerViewLeaderboardown.setAdapter(adapterLeaderBoardOwn);

                }else{

                    adapterLeaderBoardOwn.getData().addAll(modifiedList);
                    adapterLeaderBoardOwn.notifyDataSetChanged();
                }

                limitValue =totalPage-1;



            }

            @Override
            public void onError(String errorCode) {
                binding.ownList.setVisibility(View.GONE);

                SharedPreferences prefs = getSharedPreferences("winner_prefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("WINNER_USER_ID", "");
                editor.putString("CREATOR_USER_ID", createdByID);
                editor.putString("GIVEAWAY_ID", giveawayId);
                editor.putString("STATUS_DONE", statusDone);
                editor.apply();
                if(errorCode.equals("400")){
                    // binding.participantCount.setText("Participant");

                }else{

                    showErrorMessage(getString(R.string.error_api));

                }

            }



        });
    }
    private void pageAll(String unqiueId,String userId, int pageId) {

//        if (pageId > limitValue) {
//            //    binding.pageLoadingTxt.setVisibility(View.GONE);
//            return;
//        }
//
//        apiPartcipantAll = new ApiPartcipantAll();
//        apiPartcipantAll.getparticipantAll(unqiueId,userId, pageId, new ApiPartcipantAll.AuthResponseCallback() {
//
//            @Override
//            public void onSuccess(List<RepoParticipantAll> modifiedList,int totalPage, String  totalCount, String uniqueCode) {
//                binding.txtClickAll.setText("All ("+totalCount+")");
//
//
//            }
//
//            @Override
//            public void onError(String errorCode) {
//                // Handle error
//                binding.txtClickAll.setText("All");
//
//            }
//
//
//
//        });
    }

//    private void pageown(String unqiueId,String userId, int pageId) {
//
//        if (pageId > limitValue) {
//            //    binding.pageLoadingTxt.setVisibility(View.GONE);
//            return;
//        }
//
//        apiPartcipantOwn = new ApiPartcipantOwn();
//        apiPartcipantOwn.getparticipantOwn(unqiueId,userId, pageId, new ApiPartcipantOwn.AuthResponseCallback() {
//
//            @Override
//            public void onSuccess(List<RepoParticipantOwn> modifiedList, int totalPage, String totalCount) {
//                binding.txtClickOwn.setText("Own ("+totalCount+")");
//
//            }
//
//            @Override
//            public void onError(String errorCode) {
//                binding.txtClickOwn.setText("Own");
//
//            }
//
//        });
//    }

    private void showErrorMessage(String content) {

        binding.alerterror.errorNotify.setAnimation(slideDown);
        binding.alerterror.errorNotify.setVisibility(View.VISIBLE);
        binding.alerterror.errorMessage.setText(content);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.alerterror.errorNotify.setVisibility(View.GONE);
            }
        }, 4000);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // start the loop (delay initial switch to allow first item to show for SWITCH_DELAY_MS)
        handler.postDelayed(switchRunnable, SWITCH_DELAY_MS);
        loadparticipantAll(giveawayId,saveduserID,0);
        loadparticipantOverAll(giveawayId,saveduserID,0);
        loadparticipantOwn(giveawayId,saveduserID,0,"0");
       // pageAll(giveawayId,saveduserID,0);
      //  pageown(giveawayId,saveduserID,0);
        binding.clickAll.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.themeblack));
        binding.txtClickAll.setTextColor(Color.WHITE);
        binding.clickOwn.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.tooglebtn));
        binding.txtClickOwn.setTextColor(Color.parseColor("#222936"));

        loadProfileApi();

    }

    private void loadProfileApi() {

        apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy, String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {

              //  binding.alertverifyBTN.verifyuserTitle.setText("\uD83C\uDF8A Congrats! "+userName+"\uD83C\uDFC6");
              //  binding.alertverifyBTN.verifyuserTitle2.setText("\uD83C\uDF8A Congrats! "+userName+"\uD83C\uDFC6");

//
//                int[] androidColors = getContext().getResources().getIntArray(R.array.androidcolors);
//                Random random = new Random();
//
//                int randomIndex1 = random.nextInt(androidColors.length);
//                int randomIndex2 = random.nextInt(androidColors.length);
//                while (randomIndex1 == randomIndex2) {
//                    randomIndex2 = random.nextInt(androidColors.length);
//                }
//
//                int randomAndroidColor = androidColors[randomIndex2];
//                String colorCode = String.format("#%06x", randomAndroidColor);
//
//                binding.imgProfile.setImageResource(R.drawable.circle_button);
//                binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);
//
//                binding.iconText.setText(userName);



            }

            @Override
            public void onError(String errorCode) {
                // Handle error

            }



        });

    }





    private void loadparticipantOverAll(String unqiueId,String userId, int pageId) {

        apiPartcipantAll = new ApiPartcipantAll();
        apiPartcipantAll.getparticipantAll(unqiueId,"", pageId, new ApiPartcipantAll.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoParticipantAll> modifiedList,int totalPage, String totalCount, String uniqueCode) {

                binding.participantCount.setText("Participations ("+totalCount+")");


                if(giveawayType.equals("18")){

                    binding.invalidCount.setText(joinedCountSpcl);

                }else  if(giveawayType.equals("20")){

                    binding.invalidCount.setText(visitorJoined);

                }else{
                    binding.invalidCount.setText(uniqueCode);
                }

                if (modifiedList != null && !modifiedList.isEmpty()) {

                    RepoParticipantAll firstItem = modifiedList.get(0);

                    // If you have getter
                    String userIud = firstItem.getUserId();

                   if(giveawayType.equals("15") || giveawayType.equals("16")  || giveawayType.equals("17")){

                   }else{

                       if(saveduserID.equals(userIud)){

                           SharedPreferences prefs = getSharedPreferences("winner_prefs", MODE_PRIVATE);
                           SharedPreferences.Editor editor = prefs.edit();
                           editor.putString("WINNER_USER_ID", userIud);
                           editor.putString("CREATOR_USER_ID", createdByID);
                           editor.putString("GIVEAWAY_ID", giveawayId);
                           editor.putString("STATUS_DONE", statusDone);
                           editor.apply();

                           if(giveawayType.equals("19")){
                               binding.alertwinlayout.alertWinnerLayout.setVisibility(View.GONE);
                           }else{
                               binding.alertwinlayout.alertWinnerLayout.setVisibility(View.VISIBLE);
                           }

                       }else{
                         //  binding.alertwinlayout.alertWinnerLayout.setVisibility(View.VISIBLE);
                       }

                   }



                }



            }

            @Override
            public void onError(String errorCode) {

                binding.participantCount.setText("Participations (0)");

            }



        });
    }



    @Override
    public void onPause() {
        super.onPause();

        // remove callbacks to avoid leaks and stop looping when activity not visible
        handler.removeCallbacks(switchRunnable);
        if(onDownloadComplete != null){
            unregisterReceiver(onDownloadComplete);
            onDownloadComplete = null;
        }
    }

    private void sendEmail() {

        String emailsend = "contact.trezzo@gmail.com";
        String emailsubject ="Requesting Giveaway";
        String emailbody = "I am writing to request an giveaway prize for the following details:\n" +
                "\n" +
                "User ID:"+saveduserID+"\n" +
                "Contest Name:"+giveawayName+"\n" +
                "Your Name:"+""+"\n" +
                "Account Name:"+""+"\n" +
                "Account Number:"+""+"\n" +
                "Account IFSC:"+""+"\n" +
                "UPI ID:"+"";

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
            Toast.makeText(getApplicationContext(), "Gmail app is not installed", Toast.LENGTH_SHORT).show();
        }

    }


    private void toggleViewsWithAnimation() {

        if(giveawayType.equals("8") || giveawayType.equals("9") || giveawayType.equals("10")){


        }else{

            boolean show = shouldShowData(giveawayEndDate);
            if(show == true){

                // load animations (use your custom anims if present)
                Animation fadeIn = null;
                Animation fadeOut = null;
                try {
                    fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
                    fadeOut = AnimationUtils.loadAnimation(this, R.anim.fade_out);
                } catch (Exception e) {
                    // fallback to platform animations if custom resources not present
                    fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
                    fadeOut = AnimationUtils.loadAnimation(this, android.R.anim.fade_out);
                }

                if (showingFirst) {
                    // fade out first, fade in second
                    binding.noWinnerClick.startAnimation(fadeOut);
                    binding.noWinnerClick.setVisibility(View.GONE);

                    binding.noWinnerClick2.setVisibility(View.VISIBLE);
                    binding.noWinnerClick2.startAnimation(fadeIn);
                    binding.layoutRefund.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F4511EFF")));

                } else {

                    binding.layoutRefund.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#000000")));

                    binding.noWinnerClick2.startAnimation(fadeOut);
                    binding.noWinnerClick2.setVisibility(View.GONE);

                    binding.noWinnerClick.setVisibility(View.VISIBLE);
                    binding.noWinnerClick.startAnimation(fadeIn);
                }


            }else{

            }

            showingFirst = !showingFirst;
        }

    }

    public static boolean shouldShowData(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());
            Date inputDate = sdf.parse(dateString);
            Date referenceDate = sdf.parse("24-10-2025 00:00:00");

            return inputDate != null && !inputDate.before(referenceDate);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }


    private void showPostPreview() {
        String url = postLink;



        //       previewContainer.setVisibility(View.GONE);

        LinkPreviewCallback callback = new LinkPreviewCallback() {
            @Override
            public void onPre() {
                // Already showing progress; nothing extra here
            }

            @Override
            public void onPos(final SourceContent sourceContent, boolean isNull) {
                // This callback runs on a background thread – switch to UI thread
                runOnUiThread(() -> {
                    // binding.progressLink.setVisibility(View.GONE);

                    if (isNull || sourceContent == null || sourceContent.getFinalUrl() == null) {
                        Toast.makeText(DetailActivityCompleted.this,
                                "Unable to load preview", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    //          previewContainer.setVisibility(View.VISIBLE);

                    binding.includePreview.tvPreviewTitle.setText(sourceContent.getTitle());
                    binding.includePreview.tvPreviewDescription.setText(sourceContent.getDescription());
                    binding.includePreview.tvPreviewUrl.setText(sourceContent.getFinalUrl());

                    binding.includePreview.tvPreviewClick.setPaintFlags(binding.includePreview.tvPreviewClick.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
                    binding.includePreview.tvPreviewClick.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(Uri.parse(sourceContent.getFinalUrl()));
                            v.getContext().startActivity(intent);
                        }
                    });

                    binding.includePreview.previewContainer.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(Uri.parse(sourceContent.getFinalUrl()));
                            v.getContext().startActivity(intent);
                        }
                    });

                    if (sourceContent.getImages() != null
                            && !sourceContent.getImages().isEmpty()) {
                        String imageUrl = sourceContent.getImages().get(0);
                        Glide.with(getApplicationContext())
                                .load(imageUrl)
                                .into(binding.includePreview.ivPreviewImage);
                        binding.previewHolder.setVisibility(View.VISIBLE);
                        binding.progressLink.setVisibility(View.GONE);
                        binding.includePreview.previewContainer.setVisibility(View.VISIBLE);
                    } else {
                        binding.includePreview.ivPreviewImage.setImageResource(R.drawable.ic_launcher_foreground);
                    }
                });
            }
        };

        // This does the network work in background for you:
        textCrawler.makePreview(callback, url);
    }

    private void blurBackground() {

//
//        float radius = 0.3f; // 0.3f is too small, use 15–25 for visible blur
//
//        View decorView = getWindow().getDecorView();
//        ViewGroup rootView = decorView.findViewById(android.R.id.content);
//        Drawable windowBackground = decorView.getBackground();
//
//        binding.alertverifyBTN.dialogUploadscreen.setupWith(rootView)
//                .setFrameClearDrawable(windowBackground)
//                .setBlurRadius(radius);

    }

}