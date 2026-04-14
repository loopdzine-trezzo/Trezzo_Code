package com.trezzo.giveaway.views.activity.detailpage;

import static android.content.ContentValues.TAG;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;

import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.Html;
import android.text.InputType;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.budiyev.android.codescanner.CodeScanner;
import com.budiyev.android.codescanner.DecodeCallback;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.google.zxing.Result;
import com.leocardz.link.preview.library.LinkPreviewCallback;
import com.leocardz.link.preview.library.SourceContent;
import com.leocardz.link.preview.library.TextCrawler;
import com.otpview.OTPListener;
import com.trezzo.giveaway.BuildConfig;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.adapter.AdapterParticipantAll;
import com.trezzo.giveaway.adapter.AdapterParticipantOwn;
import com.trezzo.giveaway.adapter.AdapterParticipantOwnLive;
import com.trezzo.giveaway.adapter.AdapterRefferal;
import com.trezzo.giveaway.controllers.APIClaimSend;
import com.trezzo.giveaway.controllers.APIFollowRequest;
import com.trezzo.giveaway.controllers.APIGiveawayByLink;
import com.trezzo.giveaway.controllers.APIPdfClick;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.controllers.APIReferrals;
import com.trezzo.giveaway.controllers.APIRewardRequest;
import com.trezzo.giveaway.controllers.ApiUpdateProfile;
import com.trezzo.giveaway.helper.AESHelper;
import com.trezzo.giveaway.helper.OnWinnerListener;
import com.trezzo.giveaway.repository.RepoGiveawayByLink;
import com.trezzo.giveaway.repository.RepoParticipantAll;
import com.trezzo.giveaway.repository.RepoParticipantOwn;
import com.trezzo.giveaway.databinding.ActivityDetailBinding;
import com.trezzo.giveaway.controllers.ApiGiveawayJoin;
import com.trezzo.giveaway.controllers.ApiPartcipantAll;
import com.trezzo.giveaway.controllers.ApiPartcipantOwn;
import com.trezzo.giveaway.repository.RepoReferral;
import com.trezzo.giveaway.views.activity.LinkPreview;
import com.trezzo.giveaway.views.activity.MainActivity;
import com.trezzo.giveaway.views.activity.OwnGiveaway;
import com.trezzo.giveaway.views.activity.QRGenerator;
import com.trezzo.giveaway.views.activity.QRScannerActivity;
import com.trezzo.giveaway.views.activity.QRScannerActivity2;
import com.trezzo.giveaway.views.activity.TestingActvity;
import com.unity3d.ads.IUnityAdsInitializationListener;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;
import com.unity3d.ads.UnityAds;
import com.unity3d.ads.UnityAdsShowOptions;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class DetailActivity extends AppCompatActivity implements IUnityAdsInitializationListener , AdapterView.OnItemSelectedListener{

    ActivityDetailBinding binding;
    SharedPreferences prefs;
    String todayDate;
    boolean isLoading = false;
    int currentPage = 0,currentPage2 = 0,limitValue=0 ;
    ApiPartcipantAll apiPartcipantAll;
    ApiPartcipantOwn apiPartcipantOwn;
    public CountDownTimer countDownTimer;

    ApiGiveawayJoin apiGiveawayJoin;
    String getOTP,saveduserID,savedinviteCode,saveduserName,giveawayId,giveawayName,giveawayPdf, giveawayHint,joinedCount,uniquejoinedCount;
    AdapterParticipantOwnLive adapterLeaderBoardOwn;
    AdapterParticipantAll adapterLeaderBoard;
    Animation slideDown;

    APIReferrals apiReferrals;
    private long downloadId = -1; // Store the download ID for verification

    String ownClick,giveawayWinType;

    AdRequest adRequest;
    private RewardedAd rewardedAd;

    //RATING FUNCTION
    private long startTime;
    private boolean isRedirected = false;
    String adsDecision,adsChooser,contestTypeNine;

    private  SharedPreferences ratingPreference;

    private boolean isClickEnabled = true;

    private long long_current_time;

    private  APIPdfClick apiPdfClick;

    String giveawayType,channelType,winTitle,creatorQRValidation;

    Boolean pdfOpen = false;

    private ActivityResultLauncher<Intent> pickImageLauncher;

    private ActivityResultLauncher<Intent> pickImageLauncherInsta;

    private ActivityResultLauncher<Intent> pickImageLauncherYoutube;


    String giveawayEndDate,formattedTime;

    private InterstitialAd mInterstitial;

    public static final String EXTRA_NAV = "extra_nav"; // ← add this

    private static final int REQUEST_CODE_WRITE_EXTERNAL_STORAGE = 1;
    private static final int REQUEST_CODE_OPEN_DOCUMENT = 1001;

    String team1Name,team2Name,team1Image,team2Image,winInviter,joinedCountSpcl,userLimit;

    private static final String FILE_PROVIDER_AUTHORITY = "com.trezzo.giveaway.fileprovider"; //

    String shareContent;
    String prizeValue,ODIMatch,ODITeam;

    private static final String WHATSAPP_PACKAGE = "com.whatsapp";

    String screenShare;

    String referValue,referValue2,referValue3,referValue4,referValue5;
    String clueValue,clueValue2,clueValue3,clueValue4,clueValue5;

    String  pageTitle,pageLink, pageImage, language,createdbyID,creatorStatus,postLink,qrClicked,qrClickedShop,conditions,distanceKm,latitude,longitude,accessDate;

    boolean checkClue = false;

    private TextCrawler textCrawler;

    private String creatorRewards = "0";

    private String isFirstTime,giveawayImage,creatorWinAmount;

    // Create array of Strings and store the names of courses

    private String[] userLanguage = {
            "Select Language","Hindi", "English",
            "Bengali", "Tamil",
            "Telugu","Marathi","Gujarati",
            "Kannada","Malayalam","Punjabi","Assamese","Manipuri"
    };

    String finalText2;

    private  int languageValue = 50;

    boolean[] selectedLanguages = new boolean[userLanguage.length];
    ArrayList<Integer> langList = new ArrayList<>();

    private int[] androidColors;
    private Random random;

    String conditionPoint1,conditionPoint2,conditionPoint3,conditionPoint4,conditionPoint5,visitorLimit,visitorJoined;   // "shop" or "shops"


    Spinner spin;

    private CodeScanner mCodeScanner;

    String accessVisitorCreator ="0";

    private ActivityResultLauncher<String> cameraPermissionLauncher;

    private ActivityResultLauncher<String> cameraPermissionLauncher2;

    private BroadcastReceiver onDownloadComplete = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
            if (id == downloadId) {

                showErrorMessage("Download completed & predict now");
                //  CallPdfRequest();
                binding.pdfTxt.setText("View PDF");
                binding.pdfTxt.setTextColor(Color.parseColor("#E70505"));
                binding.pdfDownload.setBackgroundResource(R.drawable.corner_button5);


            }

        }
    };


    //UNITY ADS
    private static final String TAG = "UnityAdsExample";

    // Replace these with your real values
    //  private final String unityGameID = "5964772";
    private final String unityGameID = "1";
    private final boolean testMode = false;
    private final String adUnitId = "Rewarded_Android";

    String encrypted = null;

//    @Override
//    protected void attachBaseContext(Context newBase) {
//        Configuration config = newBase.getResources().getConfiguration();
//        config.fontScale = 0.9f; // Disable system font scaling
//        Context context = newBase.createConfigurationContext(config);
//        super.attachBaseContext(context);
//    }

    private final IUnityAdsLoadListener loadListener = new IUnityAdsLoadListener() {
        @Override
        public void onUnityAdsAdLoaded(String placementId) {
            Log.v(TAG, "onUnityAdsAdLoaded: " + placementId);
            // Show the ad using the Activity instance (not application context)
            // Use this activity reference to call UnityAds.show(...)
            Activity activity = DetailActivity.this;
            if (activity != null) {
                UnityAds.show(activity, adUnitId, new UnityAdsShowOptions(), showListener);
            } else {
                Log.e(TAG, "Activity is null - cannot show ad");
                //  binding.alertads.adLayout.setVisibility(View.VISIBLE);
                callPredictSave();
                binding.alertwatchads.alertAdslayout.setVisibility(View.GONE);
                binding.alertwatchads.progressLoading.setVisibility(View.GONE);
                binding.alertwatchads.alertAdsBtn.setVisibility(View.VISIBLE);
                binding.editOtpView.setOTP("");
                binding.editOtpView.clearFocus();

                binding.editOtpView2.setOTP("");
                binding.editOtpView2.clearFocus();

                binding.editOtpView3.setOTP("");
                binding.editOtpView3.clearFocus();

                binding.editOtpView4.setOTP("");
                binding.editOtpView4.clearFocus();

                binding.editOtpView5.setOTP("");
                binding.editOtpView5.clearFocus();

                binding.editOtpView6.setOTP("");
                binding.editOtpView6.clearFocus();

                binding.editOtpViewScore1.setOTP("");
                binding.editOtpViewScore1.clearFocus();

                binding.editOtpViewScore2.setOTP("");
                binding.editOtpViewScore2.clearFocus();

                hideKeyboard();
            }
        }

        @Override
        public void onUnityAdsFailedToLoad(String placementId, com.unity3d.ads.UnityAds.UnityAdsLoadError error, String message) {
            Log.e(TAG, "Unity Ads failed to load ad for " + placementId + " with error: [" + error + "] " + message);
            //runOnUiThread(() -> Toast.makeText(DetailActivity.this, "Ad failed to load: " + error, Toast.LENGTH_SHORT).show());
            //  binding.alertads.adLayout.setVisibility(View.VISIBLE);
            callPredictSave();
            binding.alertwatchads.alertAdslayout.setVisibility(View.GONE);
            binding.alertwatchads.progressLoading.setVisibility(View.GONE);
            binding.alertwatchads.alertAdsBtn.setVisibility(View.VISIBLE);
            binding.editOtpView.setOTP("");
            binding.editOtpView.clearFocus();

            binding.editOtpView2.setOTP("");
            binding.editOtpView2.clearFocus();

            binding.editOtpView3.setOTP("");
            binding.editOtpView3.clearFocus();

            binding.editOtpView4.setOTP("");
            binding.editOtpView4.clearFocus();

            binding.editOtpView5.setOTP("");
            binding.editOtpView5.clearFocus();

            binding.editOtpView6.setOTP("");
            binding.editOtpView6.clearFocus();

            binding.editOtpViewScore1.setOTP("");
            binding.editOtpViewScore1.clearFocus();

            binding.editOtpViewScore2.setOTP("");
            binding.editOtpViewScore2.clearFocus();

            hideKeyboard();
        }
    };

    private final IUnityAdsShowListener showListener = new IUnityAdsShowListener() {
        @Override
        public void onUnityAdsShowFailure(String placementId, UnityAds.UnityAdsShowError error, String message) {
            Log.e(TAG, "Unity Ads failed to show ad for " + placementId + " with error: [" + error + "] " + message);
            // runOnUiThread(() -> Toast.makeText(DetailActivity.this, "Ad failed to show: " + error, Toast.LENGTH_SHORT).show());
            //  binding.alertads.adLayout.setVisibility(View.VISIBLE);
            callPredictSave();
            binding.alertwatchads.alertAdslayout.setVisibility(View.GONE);
            binding.alertwatchads.progressLoading.setVisibility(View.GONE);
            binding.alertwatchads.alertAdsBtn.setVisibility(View.VISIBLE);
            binding.editOtpView.setOTP("");
            binding.editOtpView.clearFocus();

            binding.editOtpView2.setOTP("");
            binding.editOtpView2.clearFocus();

            binding.editOtpView3.setOTP("");
            binding.editOtpView3.clearFocus();

            binding.editOtpView4.setOTP("");
            binding.editOtpView4.clearFocus();

            binding.editOtpView5.setOTP("");
            binding.editOtpView5.clearFocus();

            binding.editOtpView6.setOTP("");
            binding.editOtpView6.clearFocus();

            binding.editOtpViewScore1.setOTP("");
            binding.editOtpViewScore1.clearFocus();

            binding.editOtpViewScore2.setOTP("");
            binding.editOtpViewScore2.clearFocus();
            hideKeyboard();

        }

        @Override
        public void onUnityAdsShowStart(String placementId) {
            Log.v(TAG, "onUnityAdsShowStart: " + placementId);
        }

        @Override
        public void onUnityAdsShowClick(String placementId) {
            Log.v(TAG, "onUnityAdsShowClick: " + placementId);
        }

        @Override
        public void onUnityAdsShowComplete(String placementId, UnityAds.UnityAdsShowCompletionState state) {
            Log.v(TAG, "onUnityAdsShowComplete: " + placementId + " state: " + state);
            callPredictSave();
            binding.alertwatchads.alertAdslayout.setVisibility(View.GONE);
            binding.alertwatchads.progressLoading.setVisibility(View.GONE);
            binding.alertwatchads.alertAdsBtn.setVisibility(View.VISIBLE);
            binding.editOtpView.setOTP("");
            binding.editOtpView.clearFocus();

            binding.editOtpView2.setOTP("");
            binding.editOtpView2.clearFocus();

            binding.editOtpView3.setOTP("");
            binding.editOtpView3.clearFocus();

            binding.editOtpView4.setOTP("");
            binding.editOtpView4.clearFocus();

            binding.editOtpView5.setOTP("");
            binding.editOtpView5.clearFocus();

            binding.editOtpView6.setOTP("");
            binding.editOtpView6.clearFocus();

            binding.editOtpViewScore1.setOTP("");
            binding.editOtpViewScore1.clearFocus();

            binding.editOtpViewScore2.setOTP("");
            binding.editOtpViewScore2.clearFocus();
            hideKeyboard();



        }
    };

    private void CallPdfRequest() {

        apiPdfClick = new APIPdfClick();
        apiPdfClick.sendPdfRequest(saveduserID, "PDF LIVE "+giveawayId, new APIPdfClick.AuthResponseCallback() {

            @Override
            public void onSuccess() {

            }

            @Override
            public void onError(String errorCode) {

            }
        });

    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        // EdgeToEdge.enable(this);

        binding = ActivityDetailBinding .inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.themeblack2));


//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });



        textCrawler = new TextCrawler();

        // ********* SHARED PREFERENCE *********
        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");
        savedinviteCode = sharedPref.getString("inviteCode", "");
        saveduserName = sharedPref.getString("userName", "");



        SharedPreferences sharedAds = getApplicationContext().getSharedPreferences("adsDecider", Context.MODE_PRIVATE);

        //   adsChooser  = sharedAds.getString("adsdecide", "");

       adsChooser  = sharedAds.getString("adsdecide", "");

        //adsChooser  = "1";

        //UNITY ADS

        if(adsChooser.equals("1")){

            UnityAds.initialize(getApplicationContext(), unityGameID, testMode, this);

        }else  if(adsChooser.equals("2")){

            loadInterstitalAd();

        }else  if(adsChooser.equals("3")){

            adRequest = new AdRequest.Builder().build();
            new Thread(
                    () -> {
                        MobileAds.initialize(this, initializationStatus -> {
                        });
                    })
                    .start();
            loadRewardedAd();
            // loadInterstitalAd();

        }else  if(adsChooser.equals("4")){

            adRequest = new AdRequest.Builder().build();
            new Thread(
                    () -> {
                        MobileAds.initialize(this, initializationStatus -> {
                        });
                    })
                    .start();
            loadRewardedAd();
            loadInterstitalAd();

        }else{


        }



        this.androidColors = getResources().getIntArray(R.array.androidcolors);
        this.random = new Random();


//        // Take the instance of Spinner and apply OnItemSelectedListener on it
        Spinner spin = findViewById(R.id.languagespinner);
        spin.setPrompt("Choose language");
        spin.setOnItemSelectedListener(this);

        // Create the instance of ArrayAdapter having the list of courses
        ArrayAdapter<String> ad = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                userLanguage
        );

        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spin.setAdapter(ad);

        binding.alertLanguage.languageOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = spin.getSelectedItemPosition();
                String lang = spin.getSelectedItem().toString();

                if(lang.equals("Select Language")){

                    showErrorMessage("Select language");
                }else{
                    SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editorLanguage = sharedLanguage.edit();
                    //editorLanguage.putString("languageName", language);
                    editorLanguage.putString("languagePosition", String.valueOf(pos));
                    editorLanguage.apply();
                    binding.alertLanguage.chooseLanguage.setVisibility(View.GONE);
                }


            }
        });






        Intent intent = getIntent();
        giveawayId = intent.getStringExtra("giveawayId");
        giveawayName = intent.getStringExtra("giveawayName");
        giveawayType = intent.getStringExtra("giveawayType");
        giveawayPdf = intent.getStringExtra("giveawayPdf");
        String giveawayStartDate = intent.getStringExtra("giveawayStartDate");
        String giveawayServerDate = intent.getStringExtra("giveawayServerDate");
        giveawayEndDate = intent.getStringExtra("giveawayEndDate");
        team1Name = intent.getStringExtra("team1Name");
        team2Name = intent.getStringExtra("team2Name");
        team1Image = intent.getStringExtra("team1Image");
        team2Image = intent.getStringExtra("team2Image");
        winInviter = intent.getStringExtra("winInviter");
        joinedCount = intent.getStringExtra("joinedCount");
        uniquejoinedCount = intent.getStringExtra("uniquejoinedCount");



        contestTypeNine = intent.getStringExtra("contestTypeNine");

        pageTitle = intent.getStringExtra("pageTitle");
        pageImage = intent.getStringExtra("pageImage");
        pageLink = intent.getStringExtra("pageLink");
        language= intent.getStringExtra("language");
        channelType= intent.getStringExtra("channelType");
        winTitle= intent.getStringExtra("winTitle");
        createdbyID= intent.getStringExtra("createdbyID");
        creatorStatus = intent.getStringExtra("verified");
        postLink = intent.getStringExtra("postLink");
        isFirstTime = intent.getStringExtra("isFirstTime");
        giveawayImage = intent.getStringExtra("giveawayImage");
        creatorWinAmount = intent.getStringExtra("creatorWinAmount");
        joinedCountSpcl = intent.getStringExtra("joinedCountSpcl");
        qrClicked = intent.getStringExtra("qrClick");
        userLimit = intent.getStringExtra("userLimit");
        conditions = intent.getStringExtra("conditions");
        distanceKm = intent.getStringExtra("distanceKm");
        latitude = intent.getStringExtra("latitude");
        longitude = intent.getStringExtra("longitude");
        accessDate = intent.getStringExtra("accessDate");
        qrClickedShop = intent.getStringExtra("qrClicked");
        accessVisitorCreator = intent.getStringExtra("accessVisitor");
        visitorLimit = intent.getStringExtra("visitor_limit");
        visitorJoined = intent.getStringExtra("visitor_joined");

        if (accessVisitorCreator != null && !accessVisitorCreator.isEmpty()) {
            accessVisitorCreator = accessVisitorCreator;
        }else{
            accessVisitorCreator = "0";
        }

        if("20".equals(giveawayType)){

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

            binding.conditionTxt1.setText(conditionPoint1);

            binding.sponDstnc.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    double latitudeGm = Double.parseDouble(latitude);
                    double longitudeGm = Double.parseDouble(longitude);

                    String uri = "geo:" + latitudeGm + "," + longitudeGm + "?q=" + latitudeGm + "," + longitudeGm;
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));

                    intent.setPackage("com.google.android.apps.maps"); // opens Google Maps app
                    startActivity(intent);
                }
            });

            if(conditionPoint2==null||conditionPoint2.isEmpty()){
                binding.showCondition2.setVisibility(View.GONE);
            }else{
                binding.conditionTxt2.setText(conditionPoint2);
                binding.showCondition2.setVisibility(View.VISIBLE);
            }

            if(conditionPoint3==null||conditionPoint3.isEmpty()){
                binding.showCondition3.setVisibility(View.GONE);
            }else{
                binding.conditionTxt3.setText(conditionPoint3);
                binding.showCondition3.setVisibility(View.VISIBLE);

            }

            if(conditionPoint4==null||conditionPoint4.isEmpty()){
                binding.showCondition4.setVisibility(View.GONE);
            }else{
                binding.conditionTxt4.setText(conditionPoint3);
                binding.showCondition4.setVisibility(View.VISIBLE);

            }

            if(conditionPoint5==null||conditionPoint5.isEmpty()){
                binding.showCondition5.setVisibility(View.GONE);
            }else{
                binding.conditionTxt5.setText(conditionPoint5);
                binding.showCondition5.setVisibility(View.VISIBLE);

            }

        }else{

            binding.sponDstnc.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    double latitudeGm = Double.parseDouble(latitude);
                    double longitudeGm = Double.parseDouble(longitude);

                    String uri = "geo:" + latitudeGm + "," + longitudeGm + "?q=" + latitudeGm + "," + longitudeGm;
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));

                    intent.setPackage("com.google.android.apps.maps"); // opens Google Maps app
                    startActivity(intent);
                }
            });
        }



        if(giveawayType.equals("15")){
            callCreatedProfile(createdbyID);

            if(creatorStatus.equals("1")){
                binding.creatorStatus.setText("Verified");
            }else{
                binding.creatorStatus.setText("Un-Verified");
            }
        }

        if(giveawayType.equals("20")){
            callCreatedProfile(createdbyID);
            binding.conditionsLayout.setVisibility(View.VISIBLE);

            binding.giveawayTc.setVisibility(View.VISIBLE);

            binding.twentyOr.setVisibility(View.VISIBLE);
            binding.twentyCount.setVisibility(View.VISIBLE);
            binding.progressVisitor.setVisibility(View.VISIBLE);


        }

        if(giveawayType.equals("16")){
            callCreatedProfile(createdbyID);

            if(creatorStatus.equals("0")){

                binding.creatorStatus.setText("Check");
                binding.giveawaytimer.setVisibility(View.GONE);
                binding.progressHolder.setVisibility(View.VISIBLE);


                double getCount = Double.parseDouble(userLimit);
                String getTotalCount = formatNumberIndia2(getCount);

                int count = Integer.parseInt(userLimit);

                binding.joinedUser.setText(uniquejoinedCount+" filled");
                binding.joinedUserFill.setText(getTotalCount);

                binding.progressBar2.setMax(count);
                binding.progressBar2.setProgress(Integer.parseInt(uniquejoinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));


            }else{
                binding.creatorStatus.setText("Un-Verified");
            }
        }


        if(giveawayType.equals("17")){
            callCreatedProfile(createdbyID);

            if(creatorStatus.equals("0")){

                binding.creatorStatus.setText("Check");
                binding.giveawaytimer.setVisibility(View.GONE);
                binding.progressHolder.setVisibility(View.VISIBLE);


                double getCount = Double.parseDouble(userLimit);
                String getTotalCount = formatNumberIndia2(getCount);

                int count = Integer.parseInt(userLimit);

                binding.joinedUser.setText(uniquejoinedCount+" filled");
                binding.joinedUserFill.setText(getTotalCount);

                binding.progressBar2.setMax(count);
                binding.progressBar2.setProgress(Integer.parseInt(uniquejoinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));



            }else{
                binding.creatorStatus.setText("Un-Verified");
            }
        }


        if(giveawayType.equals("18")){
            callCreatedProfile(createdbyID);
            binding.giveawaytimer.setVisibility(View.GONE);
            if(creatorStatus.equals("1")){
                binding.creatorStatus.setText("Verified");
            }else if(creatorStatus.equals("2")){

                binding.creatorStatus.setText("Check");
                binding.giveawaytimer.setVisibility(View.GONE);
                binding.progressHolder.setVisibility(View.VISIBLE);


                double getCount = Double.parseDouble(userLimit);
                String getTotalCount = formatNumberIndia2(getCount);

                int count = Integer.parseInt(userLimit);

                binding.joinedUser.setText(uniquejoinedCount+" filled");
                binding.joinedUserFill.setText(getTotalCount);

                binding.progressBar2.setMax(count);
                binding.progressBar2.setProgress(Integer.parseInt(uniquejoinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));



            }else{
                binding.creatorStatus.setText("Un-Verified");
            }
        }



        if (postLink == null || postLink.isEmpty()) {
            binding.previewHolder.setVisibility(View.GONE);
        }else{
            // binding.previewHolder.setVisibility(View.VISIBLE);
            showPostPreview();
            binding.previewHolder.setVisibility(View.VISIBLE);
            binding.progressLink.setVisibility(View.GONE);
        }
        // Input format (24-hour)
        SimpleDateFormat inputFormat2 = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");

        // Output format (12-hour with AM/PM)
        SimpleDateFormat outputFormat2 = new SimpleDateFormat("hh:mm a");

        try {
            Date date = inputFormat2.parse(giveawayEndDate);
            formattedTime = outputFormat2.format(date);
            System.out.println(formattedTime); // Output: 10:30 PM
        } catch (ParseException e) {
            e.printStackTrace();
        }


        giveawayWinType = intent.getStringExtra("giveawayWinType");
        giveawayHint  = intent.getStringExtra("giveawayWinHint");


        IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(onDownloadComplete, filter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(onDownloadComplete, filter);
        }




        pickImageLauncher =
                registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            // Do something with the image URI
                            //  updateStatus("Image selected, running OCR...","");
                            handlePickedImage(selectedImageUri);
                            binding.layoutVerified.setVisibility(View.VISIBLE);
                        }else{
                            // Log.d(TAG, "No image selected");
                            updateStatus("No image selected","");
                            return;
                        }
                    }
                });


        pickImageLauncherInsta =
                registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            // Do something with the image URI
                            //  updateStatus("Image selected, running OCR...","");
                            handlePickedImageInsta(selectedImageUri);
                            binding.layoutVerified.setVisibility(View.VISIBLE);
                        }else{
                            // Log.d(TAG, "No image selected");
                            updateStatus("No image selected","");
                            return;
                        }
                    }
                });

        pickImageLauncherYoutube =
                registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            // Do something with the image URI
                            //  updateStatus("Image selected, running OCR...","");
                            handlePickedImageYoutube(selectedImageUri);
                            binding.layoutVerified.setVisibility(View.VISIBLE);
                        }else{
                            // Log.d(TAG, "No image selected");
                            updateStatus("No image selected","");
                            return;
                        }
                    }
                });

        binding.txtName.setText(giveawayName);
        binding.marqueeText.setText("This Locked PDF contains 'Winning Number'...\uD83D\uDD11Password & Result\uD83C\uDFC6 will be announced at "+formattedTime);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.marqueeText.setSelected(true);
            }
        }, 800);
        //

        /*ANIMATION*/
        slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);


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
                        binding.progressCircular.setVisibility(View.VISIBLE);

                        loadparticipantAll(giveawayId,saveduserID,currentPage);

                    }
                }
            }
        });


        //SPCL GIVEAW
        binding.spclstatusBack2.setOnClickListener(new View.OnClickListener() {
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

        binding.joinedspclGiveaway.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(giveawayType.equals("18") ){
                    binding.alertspclgiveaway.spclgiveaway.setVisibility(View.VISIBLE);

                }else{
                    showErrorMessage("Unique individual users joined in this giveaway");
                }

            }
        });

        binding.alertunderReview.underReviewOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertunderReview.underReview.setVisibility(View.GONE);
            }
        });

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

        callPredictionCountdown(giveawayEndDate,giveawayServerDate);


        if(giveawayType.equals("1")){


            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.iphone) // shown while loading
                    .load(R.drawable.iphone)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Find & Win\n#iPhone17");
            binding.giveawayDesc.setText("Find 5 Digit Number before "+formattedTime);
            binding.uptoClick.setText("( Upto 20 Predictions )");

        }else  if(giveawayType.equals("2")){

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.samsung) // shown while loading
                    .load(R.drawable.samsung)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Find & Win\n#SamsungFold6");
            binding.giveawayDesc.setText("Find 5 Digit Number before "+formattedTime);
            binding.uptoClick.setText("( Upto 20 Predictions )");

        }else  if(giveawayType.equals("3")){

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.sonytv) // shown while loading
                    .load(R.drawable.sonytv)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Find & Win\n#Sony Tv");
            binding.giveawayDesc.setText("Find 5 Digit Number before "+formattedTime);
            binding.uptoClick.setText("( Upto 20 Predictions )");

        }else if(giveawayType.equals("4")){

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize500) // shown while loading
                    .load(R.drawable.prize500)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Find & Win\n₹5000 Cash");
            binding.giveawayDesc.setText("Find 4 Digit Number before "+formattedTime);
            binding.uptoClick.setText("( Upto 20 Predictions )");

        }else if(giveawayType.equals("5")){

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize10) // shown while loading
                    .load(R.drawable.prize10)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Find & Win\n₹10 Cash");
            binding.giveawayDesc.setText("Find 2 Digit Number before "+formattedTime);
            binding.uptoClick.setText("( Upto 1 Prediction )");

        }else if(giveawayType.equals("7")){

            binding.countTimer.setVisibility(View.GONE);
            binding.txtDate.setVisibility(View.GONE);
            binding.marqueeText.setText("This Locked PDF contains 'Winning Number'...\uD83D\uDD11Password & Result\uD83C\uDFC6 will be announced after total spots filled.");

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize10) // shown while loading
                    .load(R.drawable.prize10)
                    .into(binding.giveawayImg);

            if(winInviter.equals("1")){

                binding.giveawayTitle.setText("Find & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("Find 3 Digit Number (000 to 999)");
                binding.uptoClick.setText("( Upto 999 Predictions)");

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("2,50,000");
                binding.progressBar2.setMax(250000);

            }else if(winInviter.equals("2")){

                //INSTA

                binding.giveawayTitle.setText("Find & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("Find 5 Digit Number & Win CashPrize");
                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText(pageTitle);
                binding.sponSubTitle.setText("Instagram");
                binding.btnTxt.setText("View Page");
                binding.sponLink.setBackgroundResource(R.drawable.insta_btn);


                Glide.with(this)
                        .asBitmap()

                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(pageImage)
                        .into(binding.sponImg);

                binding.iconText1.setVisibility(View.VISIBLE);
                binding.iconText1.setText(giveawayName);
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

                binding.imgProfile1.setImageResource(R.drawable.user_name_profile);
                binding.imgProfile1.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);



                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("2,500");
                binding.progressBar2.setMax(2500);

            }else if(winInviter.equals("3")){

                //YOUTUBE
                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                binding.giveawayTitle.setText("Find & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("PrediFindct 5 Digit Number & Win CashPrize");
                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText(pageTitle);
                binding.sponSubTitle.setText("Youtube");
                binding.btnTxt.setText("View Channel");

                Glide.with(this)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(pageImage)
                        .into(binding.sponImg);

                binding.iconText1.setVisibility(View.VISIBLE);
                binding.iconText1.setText(giveawayName);
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("5,000");
                binding.progressBar2.setMax(5000);


            }else if(winInviter.equals("4")){

                //PLAYSTORE
                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#222936")));

                binding.giveawayTitle.setText("Find & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("Find 5 Digit Number & Win CashPrize");
                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText("DoWhistle");
                binding.sponSubTitle.setText("Travel & Local");
                binding.btnTxt.setText("View App");
                Glide.with(this)
                        .asBitmap()
                        .placeholder(R.drawable.sampleback4) // shown while loading
                        .load(R.drawable.sampleback4)
                        .into(binding.sponImg);

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("10,000");
                binding.progressBar2.setMax(10000);


            }else{

                binding.giveawayTitle.setText("Find & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("Find 2 Digit Number (00 to 99)");
                binding.uptoClick.setText("( Upto 99 Predictions)");

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("1,00,000");
                binding.progressBar2.setMax(100000);
            }



        }else if(giveawayType.equals("8")){

            binding.giveawayTitle.setText("Find ScoreBoard & Win #iPhone 17");
            binding.giveawayDesc.setText("Find scores before "+formattedTime);
            binding.uptoClick.setText("( Upto 20 Predictions )");


            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.iphone) // shown while loading
                    .load(R.drawable.iphone)
                    .into(binding.giveawayImg);

//            binding.giveawayTitle.setText("Predict ScoreBoard & Win #iPhone 17");
//            binding.giveawayDesc.setText("Predict scoreboard before "+formattedTime);

            binding.scoreHolder.setVisibility(View.VISIBLE);
            binding.otpHolder.setVisibility(View.GONE);

            binding.teamName1.setText(team1Name);
            binding.teamName2.setText(team2Name);

            Glide.with(this)
                    .load(team1Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImg1);

            Glide.with(this)
                    .load(team2Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImg2);

        }else if(giveawayType.equals("9")){

            binding.giveawayTitle.setText("Find Score & Win ₹"+contestTypeNine);
            binding.giveawayDesc.setText("Find score before "+formattedTime);
            binding.teamVsholder.setVisibility(View.GONE);
            binding.uptoClick.setText("( Upto 3 Predictions )");

            if(winInviter.equals("1")){
                binding.teamHolder1.setVisibility(View.VISIBLE);
                binding.teamHolder2.setVisibility(View.GONE);
            }else if(winInviter.equals("2")){
                binding.teamHolder1.setVisibility(View.GONE);
                binding.teamHolder2.setVisibility(View.VISIBLE);
            }else{

            }


            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize500) // shown while loading
                    .load(R.drawable.prize500)
                    .into(binding.giveawayImg);

//            binding.giveawayTitle.setText("Predict ScoreBoard & Win #iPhone 17");
//            binding.giveawayDesc.setText("Predict scoreboard before "+formattedTime);

            binding.scoreHolder.setVisibility(View.VISIBLE);
            binding.otpHolder.setVisibility(View.GONE);

            binding.teamName1.setText(team1Name);
            binding.teamName2.setText(team2Name);


            Glide.with(this)
                    .load(team1Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImg1);

            Glide.with(this)
                    .load(team2Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImg2);

        }else if(giveawayType.equals("10")){

            binding.giveawayTitle.setText("Find Score & Win ₹"+contestTypeNine+" Rupees");
            binding.giveawayDesc.setText("Find runs before "+formattedTime);
            binding.teamVsholder.setVisibility(View.GONE);
            binding.uptoClick.setText("( Upto 2 Predictions )");


            if(winInviter.equals("1")){
                binding.teamHolder1.setVisibility(View.VISIBLE);
                binding.teamHolder2.setVisibility(View.GONE);
                binding.hideScore1.setVisibility(View.GONE);
                binding.showScore1.setVisibility(View.VISIBLE);


            }else if(winInviter.equals("2")){
                binding.teamHolder1.setVisibility(View.GONE);
                binding.teamHolder2.setVisibility(View.VISIBLE);

                binding.hideScore2.setVisibility(View.GONE);
                binding.showScore2.setVisibility(View.VISIBLE);
            }else{

            }

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize500) // shown while loading
                    .load(R.drawable.prize500)
                    .into(binding.giveawayImg);

//            binding.giveawayTitle.setText("Predict ScoreBoard & Win #iPhone 17");
//            binding.giveawayDesc.setText("Predict scoreboard before "+formattedTime);

            binding.scoreHolder.setVisibility(View.VISIBLE);
            binding.otpHolder.setVisibility(View.GONE);

            binding.teamName1.setText(team1Name);
            binding.teamName2.setText(team2Name);

            Glide.with(this)
                    .load(team1Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImg1);

            Glide.with(this)
                    .load(team2Image)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.teamImg2);

        }else if(giveawayType.equals("12")){


            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.thar) // shown while loading
                    .load(R.drawable.thar)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Find & Win\nMahindra Thar");
            binding.giveawayDesc.setText("Find 6 Digit Number before "+formattedTime);
            //  binding.uptoClick.setText("( Upto 25 Predictions )");
            binding.uptoClick.setVisibility(View.GONE);

        }else if(giveawayType.equals("15")){
            binding.giveawaytimer.setVisibility(View.VISIBLE);
            binding.bannerimg.setVisibility(View.GONE);
            binding.userProfile.setVisibility(View.VISIBLE);
            binding.sponLink.setVisibility(View.VISIBLE);

            binding.countTimer.setVisibility(View.VISIBLE);
            binding.txtDate.setVisibility(View.VISIBLE);
            binding.marqueeText.setText("This Locked PDF contains 'Winning Number'...\uD83D\uDD11Password & Result\uD83C\uDFC6 will be announced after total spots filled.");

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize10) // shown while loading
                    .load(R.drawable.prize10)
                    .into(binding.giveawayImg);

            if(channelType.equals("1")){

                //YOUTUBE
                Drawable drawable = ContextCompat.getDrawable(
                        getApplicationContext(),
                        R.drawable.cardback_yt
                );
                //  binding.framebackground.setBackground(drawable);

                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                //  binding.giveawayTitle.setText("Predict & Win \n"+winTitle);



                //    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");
                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText(giveawayName);

                if(isFirstTime.equals("1")){
                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                    int color = ContextCompat.getColor(this, R.color.bluecolor);
                    binding.sponSubTitle.setTextColor(color);
                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                }else{

                    if(creatorStatus.equals("1")){

                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);

                    }else{

                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }



                }


                if(creatorStatus.equals("1")){


//                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
//
//
//                    int color = ContextCompat.getColor(this, R.color.greencolor);
//                    binding.sponSubTitle.setTextColor(color);

                    binding.giveawayTitle.setText("Subscribe & Win ₹" + winTitle);
                    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.GONE);

                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                }else if(creatorStatus.equals("2")){


                    binding.giveawayTitle.setText("Follow & Win " + winTitle);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else{

                    if(winTitle== null || winTitle.isEmpty()){
                        binding.giveawayTitle.setText("Subscribe & Win ₹" + contestTypeNine);
                        binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                       binding.giveawayTitle.setText("Win " + winTitle);
                        binding.giveawayDesc.setText("Rewards Worth ₹"+contestTypeNine);

                    }



                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }

                binding.btnTxt.setText("View Channel");

                Glide.with(this)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(pageImage)
                        .into(binding.sponImg);

                binding.iconText1.setVisibility(View.VISIBLE);
                binding.iconText1.setText(giveawayName);
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

//                binding.progressHolder.setVisibility(View.GONE);
//                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
//                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
//                binding.joinedUser.setText(joinedCount+" filled");
//                binding.joinedUserFill.setText("5,000");
//                binding.progressBar2.setMax(5000);

            }else if(channelType.equals("2")){

                //INSTA
                Drawable drawable = ContextCompat.getDrawable(
                        getApplicationContext(),
                        R.drawable.cardback_ins
                );
                //  binding.framebackground.setBackground(drawable);

//                binding.giveawayTitle.setText("Predict & Win \n"+winTitle);
//                binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");



                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText(giveawayName);
                // binding.sponSubTitle.setText("Instagram");
                if(creatorStatus.equals("1")){
                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                    int color = ContextCompat.getColor(this, R.color.bluecolor);
                    binding.sponSubTitle.setTextColor(color);

                    binding.giveawayTitle.setText("Follow & Win ₹" + winTitle);
                    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);
                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                }else if(creatorStatus.equals("2")){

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

                    binding.giveawayTitle.setText("Follow & Win " + winTitle);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else{
                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    if(winTitle== null || winTitle.isEmpty()){
                        binding.giveawayTitle.setText("Follow & Win ₹" + contestTypeNine);
                        binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                        binding.giveawayTitle.setText("Win " + winTitle);
                        binding.giveawayDesc.setText("Rewards Worth ₹"+contestTypeNine);

                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }

                binding.btnTxt.setText("View Page");
                binding.sponLink.setBackgroundResource(R.drawable.insta_btn);


                Glide.with(this)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(pageImage)
                        .into(binding.sponImg);

                binding.iconText1.setVisibility(View.VISIBLE);
                binding.iconText1.setText(giveawayName);
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

//                binding.progressHolder.setVisibility(View.GONE);
//                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
//                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
//                binding.joinedUser.setText(joinedCount+" filled");
//                binding.joinedUserFill.setText("2,500");
//                binding.progressBar2.setMax(2500);




            }else if(channelType.equals("4")){

                //PLAYSTORE
                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#222936")));

                binding.giveawayTitle.setText("Predict & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("Predict 5 Digit Number & Win CashPrize");
                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText("DoWhistle");
                binding.sponSubTitle.setText("Travel & Local");
                binding.btnTxt.setText("View App");
                Glide.with(this)
                        .asBitmap()
                        .placeholder(R.drawable.sampleback4) // shown while loading
                        .load(R.drawable.sampleback4)
                        .into(binding.sponImg);

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("10,000");
                binding.progressBar2.setMax(10000);


            }else{

                binding.giveawayTitle.setText("Predict & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("Predict 2 Digit Number (00 to 99)");
                binding.uptoClick.setText("( Upto 99 Predictions)");

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("1,00,000");
                binding.progressBar2.setMax(100000);
            }



        }else if(giveawayType.equals("16")){

            binding.sponLink.setVisibility(View.VISIBLE);
            binding.giveawaytimer.setVisibility(View.GONE);

            binding.bannerimg.setVisibility(View.GONE);
            binding.userProfile.setVisibility(View.VISIBLE);

            binding.countTimer.setVisibility(View.VISIBLE);
            binding.txtDate.setVisibility(View.VISIBLE);
            binding.marqueeText.setText("This Locked PDF contains 'Winning Number'...\uD83D\uDD11Password & Result\uD83C\uDFC6 will be announced after total spots filled.");

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize10) // shown while loading
                    .load(R.drawable.prize10)
                    .into(binding.giveawayImg);

            if(channelType.equals("1")){

                //YOUTUBE
                Drawable drawable = ContextCompat.getDrawable(
                        getApplicationContext(),
                        R.drawable.cardback_yt
                );
                //  binding.framebackground.setBackground(drawable);

                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                //  binding.giveawayTitle.setText("Predict & Win \n"+winTitle);



                //    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");
                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText(giveawayName);

                if(isFirstTime.equals("1")){
                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                    int color = ContextCompat.getColor(this, R.color.bluecolor);
                    binding.sponSubTitle.setTextColor(color);
                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));

                }else{

                    if(creatorStatus.equals("1")){

                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);

                    }else{

                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }



                }


                if(creatorStatus.equals("1")){


//                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
//
//
//                    int color = ContextCompat.getColor(this, R.color.greencolor);
//                    binding.sponSubTitle.setTextColor(color);
                    if(winTitle== null || winTitle.isEmpty()){
                        binding.giveawayTitle.setText("Subscribe & Win " + contestTypeNine);
                        binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                        binding.giveawayTitle.setText("Win " + winTitle);
                        binding.giveawayDesc.setText("Rewards Worth ₹"+contestTypeNine);
                    }



                    binding.sponTypeInfo.setVisibility(View.GONE);

                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                }else if(creatorStatus.equals("0")){


                    if(winTitle== null || winTitle.isEmpty()){
                        binding.giveawayTitle.setText("Subscribe & Win " + contestTypeNine);
                        binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                        binding.giveawayTitle.setText("Win " + winTitle);
                        binding.giveawayDesc.setText("Rewards Worth ₹"+contestTypeNine);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else{




                    binding.giveawayTitle.setText("Subscribe & Win " + winTitle);
                    binding.giveawayDesc.setText("Rewards Worth ₹"+contestTypeNine);

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }

                binding.btnTxt.setText("View Channel");

                Glide.with(this)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(pageImage)
                        .into(binding.sponImg);

                binding.iconText1.setVisibility(View.VISIBLE);
                binding.iconText1.setText(giveawayName);
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(uniquejoinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(uniquejoinedCount+" filled");
                binding.joinedUserFill.setText(userLimit);
                binding.progressBar2.setMax(Integer.parseInt(userLimit));

            }else if(channelType.equals("2")){

                //INSTA
                Drawable drawable = ContextCompat.getDrawable(
                        getApplicationContext(),
                        R.drawable.cardback_ins
                );
                //  binding.framebackground.setBackground(drawable);

//                binding.giveawayTitle.setText("Predict & Win \n"+winTitle);
//                binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");



                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText(giveawayName);
                // binding.sponSubTitle.setText("Instagram");
                if(creatorStatus.equals("1")){
                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                    int color = ContextCompat.getColor(this, R.color.bluecolor);
                    binding.sponSubTitle.setTextColor(color);

                    if(winTitle== null || winTitle.isEmpty()){
                        binding.giveawayTitle.setText("Follow & Win " + contestTypeNine);
                        binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                        binding.giveawayTitle.setText("Win " + winTitle);
                        binding.giveawayDesc.setText("Rewards Worth ₹"+contestTypeNine);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);
                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                }else if(creatorStatus.equals("2")){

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

                    binding.giveawayTitle.setText("Follow & Win " + winTitle);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else{
                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
                        int color = ContextCompat.getColor(this, R.color.bluecolor);
                        binding.sponSubTitle.setTextColor(color);
                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }
                    if(winTitle== null || winTitle.isEmpty()){
                        binding.giveawayTitle.setText("Follow & Win " + contestTypeNine);
                        binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                        binding.giveawayTitle.setText("Win " + winTitle);
                        binding.giveawayDesc.setText("Rewards Worth ₹"+contestTypeNine);
                    }

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }

                binding.btnTxt.setText("View Page");
                binding.sponLink.setBackgroundResource(R.drawable.insta_btn);


                Glide.with(this)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(pageImage)
                        .into(binding.sponImg);

                binding.iconText1.setVisibility(View.VISIBLE);
                binding.iconText1.setText(giveawayName);
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(uniquejoinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(uniquejoinedCount+" filled");
                binding.joinedUserFill.setText(contestTypeNine);
                binding.progressBar2.setMax(Integer.parseInt(contestTypeNine));




            }else if(channelType.equals("4")){

                //PLAYSTORE
                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#222936")));

                binding.giveawayTitle.setText("Predict & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("Predict 5 Digit Number & Win CashPrize");
                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText("DoWhistle");
                binding.sponSubTitle.setText("Travel & Local");
                binding.btnTxt.setText("View App");
                Glide.with(this)
                        .asBitmap()
                        .placeholder(R.drawable.sampleback4) // shown while loading
                        .load(R.drawable.sampleback4)
                        .into(binding.sponImg);

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("10,000");
                binding.progressBar2.setMax(10000);


            }else{

                binding.giveawayTitle.setText("Predict & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("Predict 2 Digit Number (00 to 99)");
                binding.uptoClick.setText("( Upto 99 Predictions)");

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("1,00,000");
                binding.progressBar2.setMax(100000);
            }



        }else if(giveawayType.equals("17")){
            binding.sponLink.setVisibility(View.VISIBLE);
            binding.bannerimg.setVisibility(View.GONE);
            binding.userProfile.setVisibility(View.VISIBLE);

            binding.countTimer.setVisibility(View.VISIBLE);
            binding.txtDate.setVisibility(View.VISIBLE);
            binding.marqueeText.setText("This Locked PDF contains 'Winning Number'...\uD83D\uDD11Password & Result\uD83C\uDFC6 will be announced after total spots filled.");

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize10) // shown while loading
                    .load(R.drawable.prize10)
                    .into(binding.giveawayImg);

            if(channelType.equals("1")){

                //YOUTUBE
                Drawable drawable = ContextCompat.getDrawable(
                        getApplicationContext(),
                        R.drawable.cardback_yt
                );
                //  binding.framebackground.setBackground(drawable);

                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                //  binding.giveawayTitle.setText("Predict & Win \n"+winTitle);



                //    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");
                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText(giveawayName);

                if(isFirstTime.equals("1")){
                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Guaranteed");
                    int color = ContextCompat.getColor(this, R.color.greencolor);
                    binding.sponSubTitle.setTextColor(color);
                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                }else{

                    if(creatorStatus.equals("1")){

                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));


                    }if(creatorStatus.equals("0")){

                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));


                    }else{

                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }



                }


                if(creatorStatus.equals("1")){


//                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Assured");
//
//
//                    int color = ContextCompat.getColor(this, R.color.greencolor);
//                    binding.sponSubTitle.setTextColor(color);

                    binding.giveawayTitle.setText("Subscribe & Win ₹" + winTitle);
                    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.GONE);

                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                }else if(creatorStatus.equals("0")){


                    binding.giveawayTitle.setText("Subscribe & Win " + winTitle);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else{




                    binding.giveawayTitle.setText("Subscribe & Win " + winTitle);
                    binding.giveawayDesc.setText("Rewards Worth ₹"+contestTypeNine);

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }

                binding.btnTxt.setText("View Channel");

                Glide.with(this)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(pageImage)
                        .into(binding.sponImg);

                binding.iconText1.setVisibility(View.VISIBLE);
                binding.iconText1.setText(giveawayName);
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

//                binding.progressHolder.setVisibility(View.GONE);
//                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
//                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
//                binding.joinedUser.setText(joinedCount+" filled");
//                binding.joinedUserFill.setText("5,000");
//                binding.progressBar2.setMax(5000);

            }else if(channelType.equals("2")){

                //INSTA
                Drawable drawable = ContextCompat.getDrawable(
                        getApplicationContext(),
                        R.drawable.cardback_ins
                );
                //  binding.framebackground.setBackground(drawable);

//                binding.giveawayTitle.setText("Predict & Win \n"+winTitle);
//                binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");



                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText(giveawayName);
                // binding.sponSubTitle.setText("Instagram");
                if(creatorStatus.equals("1")){
                    binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Guaranteed");
                    int color = ContextCompat.getColor(this, R.color.greencolor);
                    binding.sponSubTitle.setTextColor(color);

                    binding.giveawayTitle.setText("Follow & Win ₹" + winTitle);
                    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);
                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                }else if(creatorStatus.equals("0")){

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.giveawayTitle.setText("Follow & Win " + winTitle);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else{
                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("\uD83D\uDEE1 Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }else{
                        binding.sponSubTitle.setText("Creator Responsible");
                        int color = ContextCompat.getColor(this, R.color.themeblack);
                        binding.sponSubTitle.setTextColor(color);
                    }

                    binding.giveawayTitle.setText("Follow & Win " + winTitle);
                    binding.giveawayDesc.setText("Rewards Worth ₹"+contestTypeNine);

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }

                binding.btnTxt.setText("View Page");
                binding.sponLink.setBackgroundResource(R.drawable.insta_btn);


                Glide.with(this)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(pageImage)
                        .into(binding.sponImg);

                binding.iconText1.setVisibility(View.VISIBLE);
                binding.iconText1.setText(giveawayName);
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

//                binding.progressHolder.setVisibility(View.GONE);
//                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
//                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
//                binding.joinedUser.setText(joinedCount+" filled");
//                binding.joinedUserFill.setText("2,500");
//                binding.progressBar2.setMax(2500);




            }else if(channelType.equals("4")){

                //PLAYSTORE
                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#222936")));

                binding.giveawayTitle.setText("Predict & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("Predict 5 Digit Number & Win CashPrize");
                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText("DoWhistle");
                binding.sponSubTitle.setText("Travel & Local");
                binding.btnTxt.setText("View App");
                Glide.with(this)
                        .asBitmap()
                        .placeholder(R.drawable.sampleback4) // shown while loading
                        .load(R.drawable.sampleback4)
                        .into(binding.sponImg);

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("10,000");
                binding.progressBar2.setMax(10000);


            }else{

                binding.giveawayTitle.setText("Predict & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("Predict 2 Digit Number (00 to 99)");
                binding.uptoClick.setText("( Upto 99 Predictions)");

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("1,00,000");
                binding.progressBar2.setMax(100000);
            }



        }else if(giveawayType.equals("18")){

            binding.sponDstnc.setVisibility(View.VISIBLE);
            binding.txtDistance.setText("View direction");

            binding.progressHolder.setVisibility(View.VISIBLE);
            binding.progressBar2.setProgress(Integer.parseInt(joinedCountSpcl));
            binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
           // binding.joinedUser.setText(joinedCountSpcl+" new joiners");
            binding.joinedUserFill.setText(userLimit);
            String text = "This giveaway will be completed once "
                    + userLimit + " new users (who have NOT participated in any previous special giveaways) join.";

            SpannableString spannable = new SpannableString(text);

            int start = text.indexOf(userLimit + " new users");
            int end = start + (userLimit + " new users").length();

            spannable.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            binding.alertspclgiveaway.spclgiveawayTxt.setText(spannable);
            binding.progressBar2.setMax(Integer.parseInt(userLimit));

            binding.sponLink.setVisibility(View.GONE);
            binding.bannerimg.setVisibility(View.GONE);
            binding.userProfile.setVisibility(View.VISIBLE);

            binding.countTimer.setVisibility(View.VISIBLE);
            binding.txtDate.setVisibility(View.VISIBLE);
            binding.marqueeText.setText("This Locked PDF contains 'Winning Number'...\uD83D\uDD11Password & Result\uD83C\uDFC6 will be announced after total spots filled.");

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize10) // shown while loading
                    .load(R.drawable.prize10)
                    .into(binding.giveawayImg);

            if(creatorStatus.equals("1")){
                binding.spclInfo.setVisibility(View.VISIBLE);
                binding.spclupdateStatus.setVisibility(View.VISIBLE);
                binding.spclstatusTxt.setText("SPECIAL");
                binding.joinedUser.setText(joinedCountSpcl+" new joiners");
                binding.spclstatusBack.setBackgroundResource(R.drawable.special_btn);
            }else{
                binding.joinedUser.setText(joinedCountSpcl+" filled");
                binding.spclInfo.setVisibility(View.VISIBLE);
                binding.spclupdateStatus.setVisibility(View.GONE);
//                binding.spclstatusTxt.setText("REGULAR");
//                binding.spclstatusTxt.setTextColor(Color.parseColor("#FFFFFF"));
//                binding.spclstatusBack.setBackgroundResource(R.drawable.regular_btn);

            }

            if(channelType.equals("1")){

                //YOUTUBE
                Drawable drawable = ContextCompat.getDrawable(
                        getApplicationContext(),
                        R.drawable.cardback_yt
                );
                //  binding.framebackground.setBackground(drawable);

                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                //  binding.giveawayTitle.setText("Predict & Win \n"+winTitle);



                //    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");
                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText(giveawayName);

                if(isFirstTime.equals("1")){

                    binding.sponSubTitle.setText("Trezzo Guaranteed");
                    int color = ContextCompat.getColor(this, R.color.greencolor);
                    binding.sponSubTitle.setTextColor(color);
                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#006BCD")));
                }else{


                    if(creatorStatus.equals("1")){

                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);

                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));




                    }else{

                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color); }

                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));


                }


                if(creatorStatus.equals("1")){


                    binding.giveawayTitle.setText("Scan QR & Win " + winTitle);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");
                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else if(creatorStatus.equals("2")){


                    binding.giveawayTitle.setText("Scan QR & Win " + winTitle);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");
                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else{




                    binding.giveawayTitle.setText("Scan QR & Win " + winTitle);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }

                binding.btnTxt.setText("View Channel");

                Glide.with(this)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(giveawayImage)
                        .into(binding.sponImg);


                binding.iconText1.setVisibility(View.VISIBLE);
                binding.iconText1.setText(giveawayName);
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);




            }else if(channelType.equals("2")){

                //INSTA
                Drawable drawable = ContextCompat.getDrawable(
                        getApplicationContext(),
                        R.drawable.cardback_ins
                );
                //  binding.framebackground.setBackground(drawable);

//                binding.giveawayTitle.setText("Predict & Win \n"+winTitle);
//                binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");



                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText(giveawayName);
                // binding.sponSubTitle.setText("Instagram");
                if(creatorStatus.equals("1")){
                    binding.sponSubTitle.setText("Trezzo Guaranteed");
                    int color = ContextCompat.getColor(this, R.color.greencolor);
                    binding.sponSubTitle.setTextColor(color);

                    binding.giveawayTitle.setText("Scan QR & Win " + winTitle);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);
                    binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                }else if(creatorStatus.equals("2")){

                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }

                    binding.giveawayTitle.setText("Scan QR & Win " + winTitle);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }else{
                    if(isFirstTime.equals("1")){
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }else{
                        binding.sponSubTitle.setText("Trezzo Guaranteed");
                        int color = ContextCompat.getColor(this, R.color.greencolor);
                        binding.sponSubTitle.setTextColor(color);
                        binding.sponTypeInfo.setImageTintList(ColorStateList.valueOf(Color.parseColor("#019B53")));

                    }

                    binding.giveawayTitle.setText("Scan QR & Win " + winTitle);
                    binding.giveawayDesc.setText("Join Now & Win Rewards");

                    binding.sponTypeInfo.setVisibility(View.VISIBLE);

                }

                binding.btnTxt.setText("View Page");
                binding.sponLink.setBackgroundResource(R.drawable.insta_btn);


                Glide.with(this)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(giveawayImage)
                        .into(binding.sponImg);

                binding.iconText1.setVisibility(View.VISIBLE);
                binding.iconText1.setText(giveawayName);
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

//                binding.progressHolder.setVisibility(View.GONE);
//                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
//                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
//                binding.joinedUser.setText(joinedCount+" filled");
//                binding.joinedUserFill.setText("2,500");
//                binding.progressBar2.setMax(2500);




            }else if(channelType.equals("4")){

                //PLAYSTORE
                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#222936")));

                binding.giveawayTitle.setText("Predict & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("Predict 5 Digit Number & Win CashPrize");
                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText("DoWhistle");
                binding.sponSubTitle.setText("Travel & Local");
                binding.btnTxt.setText("View App");
                Glide.with(this)
                        .asBitmap()
                        .placeholder(R.drawable.sampleback4) // shown while loading
                        .load(R.drawable.sampleback4)
                        .into(binding.sponImg);

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("10,000");
                binding.progressBar2.setMax(10000);


            }else{

                binding.giveawayTitle.setText("Predict & Win \n₹"+contestTypeNine);
                binding.giveawayDesc.setText("Predict 2 Digit Number (00 to 99)");
                binding.uptoClick.setText("( Upto 99 Predictions)");

                binding.progressHolder.setVisibility(View.VISIBLE);
                binding.progressBar2.setProgress(Integer.parseInt(joinedCount));
                binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                binding.joinedUser.setText(joinedCount+" filled");
                binding.joinedUserFill.setText("1,00,000");
                binding.progressBar2.setMax(100000);
            }



        }else if(giveawayType.equals("20")){

            binding.giveawaytimer.setVisibility(View.GONE);
            binding.visitorInfo.setVisibility(View.VISIBLE);

            binding.progressHolder.setVisibility(View.VISIBLE);
            binding.progressBar2.setProgress(Integer.parseInt(joinedCountSpcl));
            binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            binding.joinedUser.setText(joinedCountSpcl+" Customers");
            binding.joinedUserFill.setText(userLimit);

           // binding.progressVisitor.setVisibility(View.VISIBLE);
            binding.progressVisitor.setProgress(Integer.parseInt(visitorJoined));
            binding.progressVisitor.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#FF3D00")));
            binding.visitorUser.setText(visitorJoined+" Visitors");
            binding.visitorsFill.setText(visitorLimit);


            String text = "This giveaway will be completed once "
                    + userLimit + " new users (who have NOT participated in any previous special giveaways) join.";

            SpannableString spannable = new SpannableString(text);

            int start = text.indexOf(userLimit + " new users");
            int end = start + (userLimit + " new users").length();

            spannable.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            binding.alertspclgiveaway.spclgiveawayTxt.setText(spannable);
            binding.progressBar2.setMax(Integer.parseInt(userLimit));
            binding.progressVisitor.setMax(Integer.parseInt(visitorLimit));

            binding.sponLink.setVisibility(View.GONE);
            binding.sponDstnc.setVisibility(View.VISIBLE);
            binding.txtDistance.setText("View direction");
            binding.bannerimg.setVisibility(View.GONE);
            binding.userProfile.setVisibility(View.VISIBLE);

            binding.countTimer.setVisibility(View.VISIBLE);
            binding.txtDate.setVisibility(View.VISIBLE);
            binding.marqueeText.setText("This Locked PDF contains 'Winning Number'...\uD83D\uDD11Password & Result\uD83C\uDFC6 will be announced after total spots filled.");

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize10) // shown while loading
                    .load(R.drawable.prize10)
                    .into(binding.giveawayImg);


                //YOUTUBE
                Drawable drawable = ContextCompat.getDrawable(
                        getApplicationContext(),
                        R.drawable.cardback_yt
                );
                //  binding.framebackground.setBackground(drawable);

                binding.sponLink.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                //  binding.giveawayTitle.setText("Predict & Win \n"+winTitle);



                //    binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");
                binding.uptoClick.setText("(Upto 5 Predictions)");

                binding.sponsorsection.setVisibility(View.VISIBLE);
                binding.sponTitle.setText(giveawayName);

            binding.sponSubTitle.setText("Creator Responsible");
            int color = ContextCompat.getColor(this, R.color.themeblack);
            binding.sponSubTitle.setTextColor(color);


            if(winTitle== null || winTitle.isEmpty()){

                double getCount = Double.parseDouble(contestTypeNine);
                String getTotalCount = formatNumberIndia2(getCount);

                binding.giveawayTitle.setText("Visit & Win ₹" + getTotalCount);
                binding.giveawayDesc.setText("Join Now & Win Rewards");
                binding.sponTypeInfo.setVisibility(View.VISIBLE);

            }else{
                double getCount = Double.parseDouble(contestTypeNine);
                String getTotalCount = formatNumberIndia2(getCount);

                binding.giveawayTitle.setText("Visit & Win " + winTitle);
                binding.giveawayDesc.setText("Rewards Worth ₹"+getTotalCount);
                binding.sponTypeInfo.setVisibility(View.VISIBLE);

            }


                binding.btnTxt.setText("View Channel");

                Glide.with(this)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(giveawayImage)
                        .into(binding.sponImg);


                binding.iconText1.setVisibility(View.VISIBLE);
                binding.iconText1.setText(giveawayName);
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);



        }else{

            binding.bannerimg.setVisibility(View.GONE);
            // Option 2: set background from drawable
            binding.predicttype11.setVisibility(View.VISIBLE);
            //  binding.framebackground.setBackgroundResource(R.drawable.detail3_gradient);

            Glide.with(getApplicationContext())
                    .asGif()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(R.drawable.prize30)
                    .into(binding.giveawayImg);

            binding.giveawayTitle.setText("Predict & Win\n₹"+contestTypeNine+" Cash");
            binding.giveawayDesc.setText("Predict 5 Digit Number before "+formattedTime);
            binding.uptoClick.setText("( Upto 1 Prediction )");

        }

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
//                loadparticipantOverAll(giveawayId,saveduserID,0);
//                currentPage = 0;
//                binding.progressCircular.setVisibility(View.VISIBLE);
//                binding.alertNodata.nodataError.setVisibility(View.GONE);
//                binding.alertNodataown.nodataError.setVisibility(View.GONE);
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
//                loadparticipantOverAll(giveawayId,saveduserID,0);
//                currentPage = 0;
//                binding.progressCircular.setVisibility(View.VISIBLE);
//                binding.alertNodataown.nodataError.setVisibility(View.GONE);
//                binding.alertNodata.nodataError.setVisibility(View.GONE);
//                ownClick = "1";
//
//            }
//        });

        if(giveawayType.equals("15")){

            String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
            try {
                encrypted = AESHelper.encrypt("15/" +giveawayId, key);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            binding.invitecode.setText("https://mytrezzo.com/giveaway/" +encrypted);


        }else if(giveawayType.equals("16")){

            String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
            try {
                encrypted = AESHelper.encrypt("16/" +giveawayId, key);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            binding.invitecode.setText("https://mytrezzo.com/giveaway/" +encrypted);


        }else if(giveawayType.equals("17")){

            String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
            try {
                encrypted = AESHelper.encrypt("promotion/" +giveawayId, key);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            binding.invitecode.setText("https://mytrezzo.com/giveaway/" +encrypted);


        }
        else if(giveawayType.equals("18")){

            if(creatorStatus.equals("1")){
                String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
                try {
                    encrypted = AESHelper.encrypt("shops/" +giveawayId, key);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                binding.invitecode.setText("https://mytrezzo.com/giveaway/" +encrypted);
            }else{
                String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
                try {
                    encrypted = AESHelper.encrypt("shop/" +giveawayId, key);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                binding.invitecode.setText("https://mytrezzo.com/giveaway/" +encrypted);
            }

        }else if(giveawayType.equals("20")){
            // Get current date and time
            String currentDateTime = new SimpleDateFormat(
                    "dd-MM-yyyy HH:mm:ss",
                    Locale.getDefault()
            ).format(new Date());
            String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
            try {
                encrypted = AESHelper.encrypt("creator/" +saveduserID+"/"+saveduserName+"/"+currentDateTime, key);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            binding.invitecode.setText("https://mytrezzo.com/giveaway/" +encrypted);
            binding.giveawayCondition.setVisibility(View.GONE);

        }else{
            binding.invitecode.setText("https://mytrezzo.com/giveaway/" +giveawayId);
            binding.giveawayCondition.setVisibility(View.VISIBLE);
        }

        binding.btnRefer.setOnClickListener(v -> {

            String shareLink;

            String giveawayNameDum = giveawayName.toUpperCase();
            String userNameDum = binding.userName.getText().toString().toUpperCase();

            binding.btnRefer.setVisibility(View.GONE);
            binding.progressRefer.setVisibility(View.VISIBLE);

            if(giveawayType.equals("15")||giveawayType.equals("16")) {

                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("copy", "https://mytrezzo.com/giveaway/" + encrypted);
                clipboard.setPrimaryClip(clip);

                showErrorMessage("Link Copied Successfully");

            }
            else if (giveawayType.equals("17")) {

                if(creatorStatus.equals("0")){
                    shareLink = "\uD83C\uDF81 Giveaway for *"+giveawayNameDum+"* customers ✓ now live on TrezzoApp! \uD83D\uDE80Created & promoted by "+userNameDum+" — Powered by Trezzo✨.\n\n\uD83D\uDCF2 Click Link\n" +
                            "✅ Join the *FREE* giveaway\n" +
                            "\uD83C\uDFC6 *Winner Reward: "+winTitle+"*\n" +
                            "\uD83D\uDC51 *Creator Reward: ₹"+creatorWinAmount+"*\n" +
                            "\uD83D\uDC65 Max. "+userLimit+" participants allowed\n\uD83D\uDEE1\uFE0F Guaranteed rewards will be distributed by TrezzoApp.\n\nJoin Link: https://mytrezzo.com/giveaway/" + encrypted;

                }else{
                    shareLink = "\uD83C\uDF81 Giveaway for *"+giveawayNameDum+"* customers ✓ now live on TrezzoApp! \uD83D\uDE80Created & promoted by "+userNameDum+" — Powered by Trezzo✨.\n\n\uD83D\uDCF2 Click Link\n" +
                            "✅ Join the *FREE* giveaway\n" +
                            "\uD83C\uDFC6 *Winner Reward: "+winTitle+"*\n" +
                            "\uD83D\uDC51 *Creator Reward: ₹"+creatorWinAmount+"*\n" +
                            "\uD83D\uDC65 Max. "+userLimit+" participants allowed\n\uD83D\uDEE1\uFE0F Guaranteed rewards will be distributed by TrezzoApp.\n\nJoin Link: https://mytrezzo.com/giveaway/" + encrypted;

                }




                // Load image as Bitmap using Glide
                Glide.with(DetailActivity.this)
                        .asBitmap()
                        .load(pageImage) // <-- Your image URL string
                        .into(new CustomTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap bitmap,
                                                        @Nullable Transition<? super Bitmap> transition) {

                                try {
                                    // Save bitmap to cache
                                    File cachePath = new File(getCacheDir(), "images");
                                    cachePath.mkdirs();

                                    File file = new File(cachePath, "share.png");
                                    FileOutputStream stream = new FileOutputStream(file);
                                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                                    stream.close();

                                    // Get URI using FileProvider
                                    Uri contentUri = FileProvider.getUriForFile(
                                            DetailActivity.this,
                                            getPackageName() + ".fileprovider",
                                            file
                                    );

                                    // Create share intent
                                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                                    shareIntent.setType("image/*");
                                    shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                                    shareIntent.putExtra(Intent.EXTRA_TEXT, shareLink);
                                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                                    startActivity(Intent.createChooser(shareIntent, "Share via"));

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }

                            @Override
                            public void onLoadCleared(@Nullable Drawable placeholder) {
                               // Toast.makeText(getApplicationContext(),"Fail",Toast.LENGTH_SHORT).show();
                            }
                        });


            }
            else if (giveawayType.equals("18")) {


                if(creatorStatus.equals("1")){
                    shareLink = "\uD83C\uDF81 Giveaway for *"+giveawayNameDum+"* customers ✓ now live on TrezzoApp! \uD83D\uDE80Created & promoted by "+userNameDum+" — Powered by Trezzo✨.\n\n\uD83E\uDD33 Scan the QR at "+giveawayNameDum+"\n" +
                            "✅ Join the *FREE* giveaway\n" +
                            "\uD83C\uDFC6 *Winner Reward: "+winTitle+"*\n" +
                            "\uD83D\uDC51 *Creator Reward: ₹"+creatorWinAmount+"*\n" +
                            "\uD83D\uDC65 Max. "+userLimit+" participants allowed\n\uD83D\uDEE1\uFE0F Guaranteed rewards will be distributed by TrezzoApp.\n\nJoin Link: https://mytrezzo.com/giveaway/" + encrypted;

                }else{
                    shareLink = "\uD83C\uDF81 Giveaway for *"+giveawayNameDum+"* customers ✓ now live on TrezzoApp! \uD83D\uDE80Created & promoted by "+userNameDum+" — Powered by Trezzo✨.\n\n\uD83E\uDD33 Scan the QR at "+giveawayNameDum+"\n" +
                            "✅ Join the *FREE* giveaway\n" +
                            "\uD83C\uDFC6 *Winner Reward: "+winTitle+"*\n" +
                            "\uD83D\uDC51 *Creator Reward: ₹"+creatorWinAmount+"*\n" +
                            "\uD83D\uDC65 Max. "+userLimit+" participants allowed\n\uD83D\uDEE1\uFE0F Guaranteed rewards will be distributed by TrezzoApp.\n\nJoin Link: https://mytrezzo.com/giveaway/" + encrypted;

                }




                // Load image as Bitmap using Glide
                Glide.with(DetailActivity.this)
                        .asBitmap()
                        .load(giveawayImage) // <-- Your image URL string
                        .into(new CustomTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap bitmap,
                                                        @Nullable Transition<? super Bitmap> transition) {

                                try {
                                    // Save bitmap to cache
                                    File cachePath = new File(getCacheDir(), "images");
                                    cachePath.mkdirs();

                                    File file = new File(cachePath, "share.png");
                                    FileOutputStream stream = new FileOutputStream(file);
                                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                                    stream.close();

                                    // Get URI using FileProvider
                                    Uri contentUri = FileProvider.getUriForFile(
                                            DetailActivity.this,
                                            getPackageName() + ".fileprovider",
                                            file
                                    );

                                    // Create share intent
                                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                                    shareIntent.setType("image/*");
                                    shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                                    shareIntent.putExtra(Intent.EXTRA_TEXT, shareLink);
                                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                                    startActivity(Intent.createChooser(shareIntent, "Share via"));

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }

                            @Override
                            public void onLoadCleared(@Nullable Drawable placeholder) {
                              //  Toast.makeText(getApplicationContext(),"Fail",Toast.LENGTH_SHORT).show();
                            }
                        });

            }

            else if (giveawayType.equals("20")) {

                if(winTitle== null || winTitle.isEmpty()){

                    shareLink = "\uD83C\uDF81 *"+giveawayNameDum+"* launched a 'Visit & Win ₹"+contestTypeNine+"'  giveaway — open for customers and everyone nearby!" +
                            "\n\n\uD83D\uDECD\uFE0F Visit at "+giveawayName+"\n" +
                            "✅ Join the FREE giveaway\n" +
                            "\uD83C\uDFC6 *Winner Reward: ₹"+contestTypeNine+"*\n" +
                            "\uD83D\uDC65 Max. "+userLimit+ " Customers (or) "+visitorLimit+ " Visitors allowed.\n\n" +
                            "- _Giveaway ends when either Customer or Visitor target is fulfilled — No need to wait for both_\n" +
                            "- _Customer or visitor — everyone gets an equal fair chance to win. No extra advantage for anyone._\n" +
                            "- _No purchase necessary_\n\n" +
                            "Join Link: https://mytrezzo.com/giveaway/" + encrypted;


                }else{

                    shareLink = "\uD83C\uDF81 *"+giveawayNameDum+"* launched a 'Visit & Win "+winTitle+"' giveaway — open for customers and everyone nearby!" +
                            "\n\n\uD83D\uDECD\uFE0F Visit at "+giveawayName+"\n" +
                            "✅ Join the FREE giveaway\n" +
                            "\uD83C\uDFC6 *Winner Reward: ₹"+contestTypeNine+"*\n" +
                            "\uD83D\uDC65 Max. "+userLimit+ " Customers (or) "+visitorLimit+ " Visitors allowed.\n\n" +
                            "- _Giveaway ends when either Customer or Visitor target is fulfilled — No need to wait for both_\n" +
                            "- _Customer or visitor — everyone gets an equal fair chance to win. No extra advantage for anyone._\n" +
                            "- _No purchase necessary_\n\n" +
                            "Join Link: https://mytrezzo.com/giveaway/" + encrypted;

                }



                // Load image as Bitmap using Glide
                Glide.with(DetailActivity.this)
                        .asBitmap()
                        .load(giveawayImage) // <-- Your image URL string
                        .into(new CustomTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap bitmap,
                                                        @Nullable Transition<? super Bitmap> transition) {

                                try {
                                    // Save bitmap to cache
                                    File cachePath = new File(getCacheDir(), "images");
                                    cachePath.mkdirs();

                                    File file = new File(cachePath, "share.png");
                                    FileOutputStream stream = new FileOutputStream(file);
                                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                                    stream.close();

                                    // Get URI using FileProvider
                                    Uri contentUri = FileProvider.getUriForFile(
                                            DetailActivity.this,
                                            getPackageName() + ".fileprovider",
                                            file
                                    );

                                    // Create share intent
                                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                                    shareIntent.setType("image/*");
                                    shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                                    shareIntent.putExtra(Intent.EXTRA_TEXT, shareLink);
                                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                                    startActivity(Intent.createChooser(shareIntent, "Share via"));

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }

                            @Override
                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                //  Toast.makeText(getApplicationContext(),"Fail",Toast.LENGTH_SHORT).show();
                            }
                        });

            } else {

                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("copy", "https://mytrezzo.com/giveaway/" + giveawayId);
                clipboard.setPrimaryClip(clip);

                showErrorMessage("Link Copied Successfully");
            }


        });



        binding.profileView.setPaintFlags(binding.profileView.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);


        binding.profileView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), OwnGiveaway.class);
                intent.putExtra("creatorID", createdbyID);
                intent.putExtra("chooseTab", "0");
                startActivity(intent);
            }
        });

        binding.alerttrezz.alertTrezzClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alerttrezz.alertTrezzLay.setVisibility(View.GONE);
            }
        });



        binding.sponTypeInfoClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(giveawayType.equals("17")){
                    binding.alertcreatorInfo.creatorLayout.setVisibility(View.GONE);
                    binding.alertassuredInfo.directLayout.setVisibility(View.GONE);
                    binding.alerttrezguaInfo.trezzoGuarntReward.setVisibility(View.VISIBLE);
                }
                else if(giveawayType.equals("18")){
                    binding.alertcreatorInfo.creatorLayout.setVisibility(View.GONE);
                    binding.alertassuredInfo.directLayout.setVisibility(View.GONE);
                    binding.alerttrezguaInfo.trezzoGuarntReward.setVisibility(View.VISIBLE);
                }else{

                    if(creatorStatus.equals("1")){

                        if(isFirstTime.equals("1")){
                            binding.alertcreatorInfo.creatorLayout.setVisibility(View.GONE);
                            binding.alertassuredInfo.directLayout.setVisibility(View.VISIBLE);
                        }else{
                            binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                            binding.alertassuredInfo.directLayout.setVisibility(View.GONE);
                        }

                    }else if(creatorStatus.equals("0")){

                        if(isFirstTime.equals("1")){
                            binding.alertcreatorInfo.creatorLayout.setVisibility(View.GONE);
                            binding.alertassuredInfo.directLayout.setVisibility(View.VISIBLE);
                        }else{
                            binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                            binding.alertassuredInfo.directLayout.setVisibility(View.GONE);
                        }

                    }else{

                        if(isFirstTime.equals("1")){
                            binding.alertcreatorInfo.creatorLayout.setVisibility(View.GONE);
                            binding.alertassuredInfo.directLayout.setVisibility(View.VISIBLE);
                        }else{
                            binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                            binding.alertassuredInfo.directLayout.setVisibility(View.GONE);
                        }
                    }

                }





            }
        });

        String text = "This giveaway is not verified or guaranteed by Trezzo";

        SpannableString spannableString = new SpannableString(text);

        String target = "not verified";
        int start = text.indexOf(target);
        int end = start + target.length();

        if (start >= 0) {
            spannableString.setSpan(
                    new StyleSpan(Typeface.BOLD),
                    start,
                    end,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }


        binding.alertcreatorInfo.creatorTxt.setText(spannableString);

        binding.alerttrezguaInfo.trezzoGuarntRewardOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alerttrezguaInfo.trezzoGuarntReward.setVisibility(View.GONE);
            }
        });

        binding.alertcreatorInfo.creatorOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (binding.alertcreatorInfo.idBtnJavaRadio.isChecked()) {
                    // Radio button is checked
                    binding.alertcreatorInfo.creatorLayout.setVisibility(View.GONE);
                    creatorRewards = "1";

                    if("15".equals(giveawayType)){

                        CallPrediction15();

                    }else if("16".equals(giveawayType)){

                        CallPrediction16();

                    }else if("17".equals(giveawayType)){

                        CallPrediction17();

                    } else if("20".equals(giveawayType)){
                        // double getCount = Double.parseDouble(contestTypeNine);
                        String getTotalCount = userLimit;

                        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                        String languageName = sharedLanguage.getString("languageName", "");
                        String languageID = sharedLanguage.getString("languagePosition", "");


                        boolean isMatch = false;

                        for (String v1 : language.split(",")) {
                            for (String v2 : languageID.split(",")) {
                                if (v1.equals(v2)) {
                                    isMatch = true;
                                    break;
                                }
                            }
                        }
                        //if (isMatch == true) {

                        String otp = binding.editOtpView2.getOtp(); // always current
                        if (otp == null || otp.length() != 4) {
                            binding.otpError.setVisibility(View.VISIBLE);
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        } else {
                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                            File pdfFile = new File(downloadsDir, checkPdf);

                            if (pdfFile.exists()) {
                                binding.btnPrediction.setVisibility(View.GONE);
                                binding.progressLoading.setVisibility(View.VISIBLE);
                                callpredictionCode(getOTP);
                            } else {


                                if("1".equals(qrClickedShop)){
                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                    pdfOpen = true;
                                }else{
                                    checkJoinCountQR();
                                }


                            }


                        }

                    }else{

                    }
                } else {
                    // Radio button not checked
                    showErrorMessage("Agree to continue..");
                }
            }
        });

        binding.alertassuredInfo.directOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertassuredInfo.directLayout.setVisibility(View.GONE);
            }
        });




        binding.shareClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                referralShare();
            }
        });

        binding.editWicket1.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                String input = s.toString();
                if (!input.isEmpty()) {
                    boolean isValid = input.matches("^[0-9]$") || input.equals("10");
                    if (!isValid) {
                        binding.editWicket1.setError("Invalid wicket");
                    } else {
                        binding.editWicket1.setError(null);
                    }
                } else {
                    binding.editWicket1.setError(null);
                }
            }



            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });


        binding.editWicket2.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                String input = s.toString();
                if (!input.isEmpty()) {
                    boolean isValid = input.matches("^[0-9]$") || input.equals("10");
                    if (!isValid) {
                        binding.editWicket2.setError("Invalid wicket");
                    } else {
                        binding.editWicket2.setError(null);
                    }
                } else {
                    binding.editWicket2.setError(null);
                }
            }



            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });



        binding.giveawayCondition.setPaintFlags(binding.giveawayCondition.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.giveawayCondition.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(giveawayType.equals("8") || giveawayType.equals("9") || giveawayType.equals("10")){
                    binding.layoutTC2.tcLayout2.setVisibility(View.VISIBLE);

                }else if (giveawayType.equals("15") || giveawayType.equals("16")|| giveawayType.equals("17")|| giveawayType.equals("18")) {
                    binding.layoutTC3.tcLayout.setVisibility(View.VISIBLE);
                    binding.layoutTC3.tcPoint2Txt1.setText("This giveaway will remain open until all required predictions are submitted");
                    binding.layoutTC3.tcPoint2Txt2.setText("Participants can download a locked PDF containing the pre-announced “Winning Number.”");
                    binding.layoutTC3.tcPoint2Txt3.setText("After the entry period closes the PDF password will be released to unlock the file and confirm the “Winning Number.”");


                }else{
                    binding.layoutTC.tcLayout.setVisibility(View.VISIBLE);

                }

            }
        });

        binding.giveawayTc.setPaintFlags(binding.giveawayTc.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        binding.giveawayTc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.layoutTC4.tcLayout.setVisibility(View.VISIBLE);
                binding.layoutTC4.tcPoint2Txt1.setText("This giveaway will remain open until all required predictions are submitted");
                binding.layoutTC4.tcPoint2Txt2.setText("Participants can download a locked PDF containing the pre-announced “Winning Number.”");
                binding.layoutTC4.tcPoint2Txt3.setText("After the entry period closes the PDF password will be released to unlock the file and confirm the “Winning Number.”");


            }
        });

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

        binding.layoutTC2.tcOkay2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutTC2.tcLayout2.setVisibility(View.GONE);
            }
        });

        binding.layoutTC2.tcClose2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutTC2.tcLayout2.setVisibility(View.GONE);
            }
        });

        binding.layoutTC3.tcOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutTC3.tcLayout.setVisibility(View.GONE);
            }
        });

        binding.layoutTC3.tcClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutTC3.tcLayout.setVisibility(View.GONE);
            }
        });

        binding.layoutTC4.tcOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutTC4.tcLayout.setVisibility(View.GONE);
            }
        });

        binding.layoutTC4.tcClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutTC4.tcLayout.setVisibility(View.GONE);
            }
        });

        if(giveawayType.equals("4")){

            binding.editOtpView.setVisibility(View.GONE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView2.setVisibility(View.VISIBLE);
            binding.editOtpView5.setVisibility(View.GONE);
            binding.editOtpView6.setVisibility(View.GONE);


            binding.editOtpView2.setOtpListener(new OTPListener() {
                @Override
                public void onInteractionListener() {
                    // fired when user types something in the Otpbox

                }
                @Override
                public void onOTPComplete(String otp) {

                    getOTP = otp;
                    InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    hideKeyboard();
                }
            });

        }else if(giveawayType.equals("5")){

            binding.editOtpView.setVisibility(View.GONE);
            binding.editOtpView2.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView3.setVisibility(View.VISIBLE);
            binding.editOtpView5.setVisibility(View.GONE);
            binding.editOtpView6.setVisibility(View.GONE);

            binding.editOtpView3.setOtpListener(new OTPListener() {
                @Override
                public void onInteractionListener() {
                    // fired when user types something in the Otpbox

                }
                @Override
                public void onOTPComplete(String otp) {

                    getOTP = otp;
                    InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    hideKeyboard();
                }
            });

        }else if(giveawayType.equals("7")){

            if(winInviter.equals("1")){
                binding.editOtpView.setVisibility(View.GONE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.VISIBLE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView5.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });
            }else  if(winInviter.equals("2")){
                //INSTA
                binding.editOtpView.setVisibility(View.VISIBLE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });
            }else  if(winInviter.equals("3")){
                //YOUTUBE
                binding.editOtpView.setVisibility(View.VISIBLE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });

            }else  if(winInviter.equals("4")) {
                //APP
                binding.editOtpView.setVisibility(View.VISIBLE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });
            }else{

                binding.editOtpView.setVisibility(View.GONE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.VISIBLE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView3.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });
            }



        }else if(giveawayType.equals("8")){
            binding.pdfLayout.setVisibility(View.GONE);
            binding.shareLayout.setVisibility(View.VISIBLE);

        }else if(giveawayType.equals("9")){
            binding.pdfLayout.setVisibility(View.GONE);
            binding.shareLayout.setVisibility(View.VISIBLE);

        } else if(giveawayType.equals("10")){
            binding.pdfLayout.setVisibility(View.GONE);
            binding.shareLayout.setVisibility(View.VISIBLE);

        }else if(giveawayType.equals("6")){

            binding.editOtpView.setVisibility(View.GONE);
            binding.editOtpView2.setVisibility(View.GONE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.VISIBLE);
            binding.editOtpView5.setVisibility(View.GONE);
            binding.editOtpView6.setVisibility(View.GONE);

            binding.editOtpView4.setOtpListener(new OTPListener() {
                @Override
                public void onInteractionListener() {
                    // fired when user types something in the Otpbox

                }
                @Override
                public void onOTPComplete(String otp) {

                    getOTP = otp;
                    InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    hideKeyboard();
                }
            });

        }else if(giveawayType.equals("12")){

            binding.editOtpView.setVisibility(View.GONE);
            binding.editOtpView2.setVisibility(View.GONE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView5.setVisibility(View.GONE);
            binding.editOtpView6.setVisibility(View.VISIBLE);

            binding.editOtpView6.setOtpListener(new OTPListener() {
                @Override
                public void onInteractionListener() {
                    // fired when user types something in the Otpbox

                }
                @Override
                public void onOTPComplete(String otp) {

                    getOTP = otp;
                    InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    hideKeyboard();
                }
            });

        }else if(giveawayType.equals("15") || giveawayType.equals("16")|| giveawayType.equals("17") ){

            if(channelType.equals("1")){
                binding.editOtpView.setVisibility(View.GONE);
                binding.editOtpView2.setVisibility(View.VISIBLE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView2.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });
            }else  if(channelType.equals("2")){
                //INSTA
                binding.editOtpView.setVisibility(View.GONE);
                binding.editOtpView2.setVisibility(View.VISIBLE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView2.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });
            }else  if(channelType.equals("3")){
                //YOUTUBE
                binding.editOtpView.setVisibility(View.VISIBLE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });

            }else  if(channelType.equals("4")) {
                //APP
                binding.editOtpView.setVisibility(View.VISIBLE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });
            }else{

                binding.editOtpView.setVisibility(View.GONE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.VISIBLE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView3.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });
            }



        }else if(giveawayType.equals("18")){

            if(channelType.equals("1")){
                binding.editOtpView.setVisibility(View.GONE);
                binding.editOtpView2.setVisibility(View.VISIBLE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView2.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });
            }else  if(channelType.equals("2")){
                //INSTA
                binding.editOtpView.setVisibility(View.GONE);
                binding.editOtpView2.setVisibility(View.VISIBLE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView2.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });
            }else  if(channelType.equals("3")){
                //YOUTUBE
                binding.editOtpView.setVisibility(View.VISIBLE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });

            }else  if(channelType.equals("4")) {
                //APP
                binding.editOtpView.setVisibility(View.VISIBLE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });
            }else{

                binding.editOtpView.setVisibility(View.GONE);
                binding.editOtpView2.setVisibility(View.GONE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.VISIBLE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView3.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });
            }



        }else if(giveawayType.equals("20")){

                binding.editOtpView.setVisibility(View.GONE);
                binding.editOtpView2.setVisibility(View.VISIBLE);
                binding.editOtpView4.setVisibility(View.GONE);
                binding.editOtpView3.setVisibility(View.GONE);
                binding.editOtpView5.setVisibility(View.GONE);
                binding.editOtpView6.setVisibility(View.GONE);

                binding.editOtpView2.setOtpListener(new OTPListener() {
                    @Override
                    public void onInteractionListener() {
                        // fired when user types something in the Otpbox

                    }
                    @Override
                    public void onOTPComplete(String otp) {

                        getOTP = otp;
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                        hideKeyboard();
                    }
                });




        }else{

            binding.editOtpView.setVisibility(View.VISIBLE);
            binding.editOtpView2.setVisibility(View.GONE);
            binding.editOtpView3.setVisibility(View.GONE);
            binding.editOtpView4.setVisibility(View.GONE);
            binding.editOtpView5.setVisibility(View.GONE);
            binding.editOtpView6.setVisibility(View.GONE);

            binding.editOtpView.setOtpListener(new OTPListener() {
                @Override
                public void onInteractionListener() {
                    // fired when user types something in the Otpbox

                }
                @Override
                public void onOTPComplete(String otp) {

                    getOTP = otp;
                    InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    hideKeyboard();
                }
            });


        }

        binding.alertpdfinfo.alertPdfinfoClick2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                downloadPdf(giveawayPdf);
                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.GONE);
                pdfOpen = false;
            }
        });

        binding.alertpdfinfo.pdfCloseIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.GONE);
                pdfOpen = false;
                binding.btnPrediction.setVisibility(View.GONE);
                binding.progressLoading.setVisibility(View.VISIBLE);
                callpredictionCode(getOTP);
            }
        });

        binding.alertpdfinfo.alertPdfinfoClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                downloadPdf(giveawayPdf);
                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.GONE);
                pdfOpen = false;
            }

        });

        loadparticipantAll(giveawayId,saveduserID,0);


//        binding.alertreveallayout.alertRevealShareClose.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                binding.alertreveallayout.alertReveal.setVisibility(View.GONE);
//            }
//        });


        binding.btnPrediction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //  Toast.makeText(getApplicationContext(),getOTP,Toast.LENGTH_SHORT).show();



                if(giveawayType.equals("4")){

                    String otp = binding.editOtpView2.getOtp(); // always current
                    if (otp == null || otp.length() != 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    }else{
                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                        File pdfFile = new File(downloadsDir, checkPdf);

                        if (pdfFile.exists()) {
                            binding.btnPrediction.setVisibility(View.GONE);
                            binding.progressLoading.setVisibility(View.VISIBLE);
                            callpredictionCode(getOTP);
                        }else{


                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                            pdfOpen = true;

                        }


                    }

                } else if(giveawayType.equals("5")){

                    String otp = binding.editOtpView3.getOtp(); // always current
                    if (otp == null || otp.length() != 2) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    }else{
                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                        File pdfFile = new File(downloadsDir, checkPdf);

                        if (pdfFile.exists()) {
                            binding.btnPrediction.setVisibility(View.GONE);
                            binding.progressLoading.setVisibility(View.VISIBLE);
                            callpredictionCode(getOTP);
                        }else{


                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                            pdfOpen = true;

                        }


                    }

                }
                else if(giveawayType.equals("6")) {

                    String otp = binding.editOtpView4.getOtp(); // always current
                    if (otp == null || otp.length() != 1) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                        File pdfFile = new File(downloadsDir, checkPdf);

                        if (pdfFile.exists()) {

                            binding.btnPrediction.setVisibility(View.GONE);
                            binding.progressLoading.setVisibility(View.VISIBLE);
                            callpredictionCode(getOTP);

                        } else {


                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                            pdfOpen = true;

                        }

                    }

                }
                else if(giveawayType.equals("7")){


                    //    callMyProfileTicket();

                    if(winInviter.equals("1")){

                        String otp = binding.editOtpView5.getOtp(); // always current
                        if (otp == null || otp.length() != 3) {
                            binding.otpError.setVisibility(View.VISIBLE);
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{
                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                            File pdfFile = new File(downloadsDir, checkPdf);

                            if (pdfFile.exists()) {
                                binding.btnPrediction.setVisibility(View.GONE);
                                binding.progressLoading.setVisibility(View.VISIBLE);
                                callpredictionCode(getOTP);
                            }else{


                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                pdfOpen = true;

                            }


                        }


                    }else if(winInviter.equals("2")){

                        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                        String languageName = sharedLanguage.getString("languageName", "");
                        String languageID = sharedLanguage.getString("languagePosition", "");

                        List<String> list = Arrays.asList(language.split(","));

                        if (list.contains(languageID)) {

                            String otp = binding.editOtpView.getOtp(); // always current
                            if (otp == null || otp.length() != 5) {
                                binding.otpError.setVisibility(View.VISIBLE);
                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                binding.progressLoading.setVisibility(View.GONE);
                            }else{
                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                File pdfFile = new File(downloadsDir, checkPdf);

                                if (pdfFile.exists()) {
                                    binding.btnPrediction.setVisibility(View.GONE);
                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                    callpredictionCode(getOTP);
                                }else{


                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                    pdfOpen = true;

                                }


                            }

                        }else{
                            if(languageID.equals("1")){

                                showErrorMessage("This giveaway is not available for 'Hindi' language users");

                            }else if(languageID.equals("2")){

                                showErrorMessage("This giveaway is not available for 'English' language users");


                            }else if(languageID.equals("3")){

                                showErrorMessage("This giveaway is not available for 'Bengali' language users");


                            }else if(languageID.equals("4")){

                                showErrorMessage("This giveaway is not available for 'Tamil' language users");

                            }else if(languageID.equals("5")){

                                showErrorMessage("This giveaway is not available for 'Telugu' language users");


                            }else if(languageID.equals("6")){

                                showErrorMessage("This giveaway is not available for 'Marathi' language users");


                            }else if(languageID.equals("7")){

                                showErrorMessage("This giveaway is not available for 'Gujarati' language users");


                            }else if(languageID.equals("8")){
                                showErrorMessage("This giveaway is not available for 'Kannada' language users");


                            }else if(languageID.equals("9")){

                                showErrorMessage("This giveaway is not available for 'Malayalam' language users");

                            }else if(languageID.equals("10")){

                                showErrorMessage("This giveaway is not available for 'Punjabi' language users");

                            }else if(languageID.equals("11")){

                                showErrorMessage("This giveaway is not available for 'Assamese' language users");

                            }else if(languageID.equals("12")){

                                showErrorMessage("This giveaway is not available for 'Manipuri' language users");

                            }

                        }




                    }else if(winInviter.equals("3")){

                        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                        String languageName = sharedLanguage.getString("languageName", "");
                        String languageID = sharedLanguage.getString("languagePosition", "");

                        List<String> list = Arrays.asList(language.split(","));

                        if (list.contains(languageID)) {

                            String otp = binding.editOtpView.getOtp(); // always current
                            if (otp == null || otp.length() != 5) {
                                binding.otpError.setVisibility(View.VISIBLE);
                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                binding.progressLoading.setVisibility(View.GONE);
                            }else{
                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                File pdfFile = new File(downloadsDir, checkPdf);

                                if (pdfFile.exists()) {
                                    binding.btnPrediction.setVisibility(View.GONE);
                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                    callpredictionCode(getOTP);
                                }else{


                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                    pdfOpen = true;

                                }


                            }

                            // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                        } else {



                            if(languageID.equals("1")){

                                showErrorMessage("This giveaway is not available for 'Hindi' language users");

                            }else if(languageID.equals("2")){

                                showErrorMessage("This giveaway is not available for 'English' language users");


                            }else if(languageID.equals("3")){

                                showErrorMessage("This giveaway is not available for 'Bengali' language users");


                            }else if(languageID.equals("4")){

                                showErrorMessage("This giveaway is not available for 'Tamil' language users");

                            }else if(languageID.equals("5")){

                                showErrorMessage("This giveaway is not available for 'Telugu' language users");


                            }else if(languageID.equals("6")){

                                showErrorMessage("This giveaway is not available for 'Marathi' language users");


                            }else if(languageID.equals("7")){

                                showErrorMessage("This giveaway is not available for 'Gujarati' language users");


                            }else if(languageID.equals("8")){
                                showErrorMessage("This giveaway is not available for 'Kannada' language users");


                            }else if(languageID.equals("9")){

                                showErrorMessage("This giveaway is not available for 'Malayalam' language users");

                            }else if(languageID.equals("10")){

                                showErrorMessage("This giveaway is not available for 'Punjabi' language users");

                            }else if(languageID.equals("11")){

                                showErrorMessage("This giveaway is not available for 'Assamese' language users");

                            }else if(languageID.equals("12")){

                                showErrorMessage("This giveaway is not available for 'Manipuri' language users");

                            }



                        }




                    }else if(winInviter.equals("4")){

                        String otp = binding.editOtpView.getOtp(); // always current
                        if (otp == null || otp.length() != 5) {
                            binding.otpError.setVisibility(View.VISIBLE);
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{
                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                            File pdfFile = new File(downloadsDir, checkPdf);

                            if (pdfFile.exists()) {
                                binding.btnPrediction.setVisibility(View.GONE);
                                binding.progressLoading.setVisibility(View.VISIBLE);
                                callpredictionCode(getOTP);
                            }else{


                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                pdfOpen = true;

                            }


                        }


                    }else{

                        String otp = binding.editOtpView3.getOtp(); // always current
                        if (otp == null || otp.length() != 2) {
                            binding.otpError.setVisibility(View.VISIBLE);
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{
                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                            File pdfFile = new File(downloadsDir, checkPdf);

                            if (pdfFile.exists()) {
                                binding.btnPrediction.setVisibility(View.GONE);
                                binding.progressLoading.setVisibility(View.VISIBLE);
                                callpredictionCode(getOTP);
                            }else{


                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                pdfOpen = true;

                            }


                        }

                    }




                }else if(giveawayType.equals("8")){

                    String score1 = binding.editRun1.getText().toString();
                    String score2 = binding.editRun2.getText().toString();
                    String wicket1 = binding.editWicket1.getText().toString();
                    String wicket2 = binding.editWicket2.getText().toString();

                    if (score1.isEmpty() || score2.isEmpty() || wicket1.isEmpty() || wicket2.isEmpty()) {

                        showErrorMessage("Scoreboard is empty!");

                    }else {

                        // Regex for valid wickets: 0–9 or exactly 10
                        String wicketPattern = "^[0-9]$|^10$";

                        boolean isWicket1Valid = wicket1.matches(wicketPattern);
                        boolean isWicket2Valid = wicket2.matches(wicketPattern);


                        if (isWicket1Valid && isWicket2Valid) {
                            String finalScore = score1+"/"+wicket1 +" & "+score2+"/"+wicket2;
                            callpredictionCode(finalScore);
                            getOTP = finalScore;
                            hideKeyboard();

                        }else{
                            hideKeyboard();
                            showErrorMessage("Invalid wicket!");
                        }




                        // Toast.makeText(getApplicationContext(),score1+"/"+wicket1 +" & "+score2+"/"+wicket2 ,Toast.LENGTH_SHORT).show();
                    }


                }else if(giveawayType.equals("9")){

                    String score1 = binding.editRun1.getText().toString().trim();
                    String score2 = binding.editRun2.getText().toString().trim();
                    String wicket1 = binding.editWicket1.getText().toString().trim();
                    String wicket2 = binding.editWicket2.getText().toString().trim();

// Regex for valid wickets: 0–9 or exactly 10
                    String wicketPattern = "^[0-9]$|^10$";

                    boolean isWicket1Valid = wicket1.matches(wicketPattern) || wicket1.isEmpty();
                    boolean isWicket2Valid = wicket2.matches(wicketPattern) || wicket2.isEmpty();

// ---- Pair 1 validation ----
                    boolean isPair1Filled = !score1.isEmpty() || !wicket1.isEmpty();
                    boolean isPair1Valid = !score1.isEmpty() && !wicket1.isEmpty() && wicket1.matches(wicketPattern);

// ---- Pair 2 validation ----
                    boolean isPair2Filled = !score2.isEmpty() || !wicket2.isEmpty();
                    boolean isPair2Valid = !score2.isEmpty() && !wicket2.isEmpty() && wicket2.matches(wicketPattern);

// ---- Now validate ----
                    if (!isPair1Filled && !isPair2Filled) {
                        showErrorMessage("Invalid score and wicket!");
                        return;
                    }

// Validate Pair 1 if partially filled
                    if (isPair1Filled && !isPair1Valid) {
                        if (score1.isEmpty()) {
                            showErrorMessage("Invalid score!");
                        } else if (wicket1.isEmpty()) {
                            showErrorMessage("Invalid wicket!");
                        } else if (!wicket1.matches(wicketPattern)) {
                            showErrorMessage("Invalid wicket!");
                        }
                        return;
                    }

// Validate Pair 2 if partially filled
                    if (isPair2Filled && !isPair2Valid) {
                        if (score2.isEmpty()) {
                            showErrorMessage("Invalid score!");
                        } else if (wicket2.isEmpty()) {
                            showErrorMessage("Invalid wicket!");
                        } else if (!wicket2.matches(wicketPattern)) {
                            showErrorMessage("Invalid wicket!");
                        }
                        return;
                    }

// ---- If we reach here, at least one pair is valid ----
                    String finalScore = "";
                    if (isPair1Valid) finalScore += score1 + "/" + wicket1;
                    if (isPair1Valid && isPair2Valid) finalScore += " & ";
                    if (isPair2Valid) finalScore += score2 + "/" + wicket2;

                    callpredictionCode(finalScore);
                    getOTP = finalScore;
                    hideKeyboard();



                }  else if(giveawayType.equals("10")) {

                    String otp1 = binding.editOtpViewScore1.getOtp();
                    String otp2 = binding.editOtpViewScore2.getOtp();

// Check if either one is a valid 3-digit OTP
                    boolean isOtp1Valid = otp1 != null && otp1.length() == 3;
                    boolean isOtp2Valid = otp2 != null && otp2.length() == 3;

                    if (!isOtp1Valid && !isOtp2Valid) {
                        // Neither OTP is valid
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {
                        // At least one OTP is valid
                        binding.otpError.setVisibility(View.GONE);
                        binding.btnPrediction.setVisibility(View.GONE);
                        binding.progressLoading.setVisibility(View.VISIBLE);

                        // Choose which OTP to send (you can customize this logic)
                        String otpToSend = isOtp1Valid ? otp1 : otp2;

                        callpredictionCode(otpToSend);
                        getOTP = otpToSend;
                        hideKeyboard();
                    }

                } else if(giveawayType.equals("12")) {

                    String otp = binding.editOtpView6.getOtp(); // always current
                    if (otp == null || otp.length() != 6) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                        File pdfFile = new File(downloadsDir, checkPdf);

                        if (pdfFile.exists()) {

                            binding.btnPrediction.setVisibility(View.GONE);
                            binding.progressLoading.setVisibility(View.VISIBLE);
                            callpredictionCode(getOTP);

                        } else {


                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                            pdfOpen = true;

                        }

                    }

                    //BTN CLICKQUICK

                } else if(giveawayType.equals("15")){


                    //    callMyProfileTicket();

                    if(channelType.equals("1")){

                        //  isFirstTime = "0";


                        if(isFirstTime.equals("1")){

                            // double getCount = Double.parseDouble(contestTypeNine);
                            String getTotalCount = contestTypeNine;
                            int totalJoinedCount = Integer.parseInt(getTotalCount);

                            int unqieCount = Integer.parseInt(uniquejoinedCount);



                            if(unqieCount>=totalJoinedCount){
                                showErrorMessage("Prediction Completed, Join another Giveaway");
                            }else {

                                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                String languageName = sharedLanguage.getString("languageName", "");
                                String languageID = sharedLanguage.getString("languagePosition", "");


                                boolean isMatch = false;

                                for (String v1 : language.split(",")) {
                                    for (String v2 : languageID.split(",")) {
                                        if (v1.equals(v2)) {
                                            isMatch = true;
                                            break;
                                        }
                                    }
                                }
                                if (isMatch == true) {

                                    String otp = binding.editOtpView2.getOtp(); // always current
                                    if (otp == null || otp.length() != 4) {
                                        binding.otpError.setVisibility(View.VISIBLE);
                                        binding.btnPrediction.setVisibility(View.VISIBLE);
                                        binding.progressLoading.setVisibility(View.GONE);
                                    } else {
                                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                        File pdfFile = new File(downloadsDir, checkPdf);

                                        if (pdfFile.exists()) {
                                            binding.btnPrediction.setVisibility(View.GONE);
                                            binding.progressLoading.setVisibility(View.VISIBLE);
                                            callpredictionCode(getOTP);
                                        } else {


                                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                            pdfOpen = true;

                                        }


                                    }

                                    // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                } else {


                                    Map<String, String> languageMap = new HashMap<>();
                                    languageMap.put("1", "Hindi");
                                    languageMap.put("2", "English");
                                    languageMap.put("3", "Bengali");
                                    languageMap.put("4", "Tamil");
                                    languageMap.put("5", "Telugu");
                                    languageMap.put("6", "Marathi");
                                    languageMap.put("7", "Gujarati");
                                    languageMap.put("8", "Kannada");
                                    languageMap.put("9", "Malayalam");
                                    languageMap.put("10", "Punjabi");
                                    languageMap.put("11", "Assamese");
                                    languageMap.put("12", "Manipuri");


                                    String[] codes = language.split(",");
                                    List<String> matchedLanguages = new ArrayList<>();

                                    for (String code : codes) {
                                        code = code.trim();
                                        if (languageMap.containsKey(code)) {
                                            matchedLanguages.add(languageMap.get(code));
                                        }
                                    }

                                    if (!matchedLanguages.isEmpty()) {
                                        String message = String.join(" , ", matchedLanguages);
                                        showErrorMessage("This giveaway is only available for " + message + " language users");
                                    } else {
                                        showErrorMessage("You can't participate in this prediction");
                                    }

                                }


                            }

                        }else{

                            if(creatorStatus.equals("1")){

                                // double getCount = Double.parseDouble(contestTypeNine);
                                String getTotalCount = contestTypeNine;
                                int totalJoinedCount = Integer.parseInt(getTotalCount);

                                int unqieCount = Integer.parseInt(uniquejoinedCount);



                                if(unqieCount>=totalJoinedCount){
                                    showErrorMessage("Prediction Completed, Join another Giveaway");
                                }else {

                                    SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                    String languageName = sharedLanguage.getString("languageName", "");
                                    String languageID = sharedLanguage.getString("languagePosition", "");


                                    boolean isMatch = false;

                                    for (String v1 : language.split(",")) {
                                        for (String v2 : languageID.split(",")) {
                                            if (v1.equals(v2)) {
                                                isMatch = true;
                                                break;
                                            }
                                        }
                                    }
                                    if (isMatch == true) {

                                        String otp = binding.editOtpView2.getOtp(); // always current
                                        if (otp == null || otp.length() != 4) {
                                            binding.otpError.setVisibility(View.VISIBLE);
                                            binding.btnPrediction.setVisibility(View.VISIBLE);
                                            binding.progressLoading.setVisibility(View.GONE);
                                        } else {
                                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                            File pdfFile = new File(downloadsDir, checkPdf);

                                            if (pdfFile.exists()) {
                                                binding.btnPrediction.setVisibility(View.GONE);
                                                binding.progressLoading.setVisibility(View.VISIBLE);
                                                callpredictionCode(getOTP);
                                            } else {


                                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                pdfOpen = true;

                                            }


                                        }

                                        // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                    } else {


                                        Map<String, String> languageMap = new HashMap<>();
                                        languageMap.put("1", "Hindi");
                                        languageMap.put("2", "English");
                                        languageMap.put("3", "Bengali");
                                        languageMap.put("4", "Tamil");
                                        languageMap.put("5", "Telugu");
                                        languageMap.put("6", "Marathi");
                                        languageMap.put("7", "Gujarati");
                                        languageMap.put("8", "Kannada");
                                        languageMap.put("9", "Malayalam");
                                        languageMap.put("10", "Punjabi");
                                        languageMap.put("11", "Assamese");
                                        languageMap.put("12", "Manipuri");


                                        String[] codes = language.split(",");
                                        List<String> matchedLanguages = new ArrayList<>();

                                        for (String code : codes) {
                                            code = code.trim();
                                            if (languageMap.containsKey(code)) {
                                                matchedLanguages.add(languageMap.get(code));
                                            }
                                        }

                                        if (!matchedLanguages.isEmpty()) {
                                            String message = String.join(" , ", matchedLanguages);
                                            showErrorMessage("This giveaway is only available for " + message + " language users");
                                        } else {
                                            showErrorMessage("You can't participate in this prediction");
                                        }

                                    }


                                }

                            }else{

                                if("1".equals(creatorRewards)){
                                    CallPrediction15();

                                    // double getCount = Double.parseDouble(contestTypeNine);
                                    String getTotalCount = contestTypeNine;
                                    int totalJoinedCount = Integer.parseInt(getTotalCount);

                                    int unqieCount = Integer.parseInt(uniquejoinedCount);



                                    if(unqieCount>=totalJoinedCount){
                                        showErrorMessage("Prediction Completed, Join another Giveaway");
                                    }else {

                                        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                        String languageName = sharedLanguage.getString("languageName", "");
                                        String languageID = sharedLanguage.getString("languagePosition", "");


                                        boolean isMatch = false;

                                        for (String v1 : language.split(",")) {
                                            for (String v2 : languageID.split(",")) {
                                                if (v1.equals(v2)) {
                                                    isMatch = true;
                                                    break;
                                                }
                                            }
                                        }
                                        if (isMatch == true) {

                                            String otp = binding.editOtpView2.getOtp(); // always current
                                            if (otp == null || otp.length() != 4) {
                                                binding.otpError.setVisibility(View.VISIBLE);
                                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                                binding.progressLoading.setVisibility(View.GONE);
                                            } else {
                                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                File pdfFile = new File(downloadsDir, checkPdf);

                                                if (pdfFile.exists()) {
                                                    binding.btnPrediction.setVisibility(View.GONE);
                                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                                    callpredictionCode(getOTP);
                                                } else {


                                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                    pdfOpen = true;

                                                }


                                            }

                                            // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                        } else {


                                            Map<String, String> languageMap = new HashMap<>();
                                            languageMap.put("1", "Hindi");
                                            languageMap.put("2", "English");
                                            languageMap.put("3", "Bengali");
                                            languageMap.put("4", "Tamil");
                                            languageMap.put("5", "Telugu");
                                            languageMap.put("6", "Marathi");
                                            languageMap.put("7", "Gujarati");
                                            languageMap.put("8", "Kannada");
                                            languageMap.put("9", "Malayalam");
                                            languageMap.put("10", "Punjabi");
                                            languageMap.put("11", "Assamese");
                                            languageMap.put("12", "Manipuri");


                                            String[] codes = language.split(",");
                                            List<String> matchedLanguages = new ArrayList<>();

                                            for (String code : codes) {
                                                code = code.trim();
                                                if (languageMap.containsKey(code)) {
                                                    matchedLanguages.add(languageMap.get(code));
                                                }
                                            }

                                            if (!matchedLanguages.isEmpty()) {
                                                String message = String.join(" , ", matchedLanguages);
                                                showErrorMessage("This giveaway is only available for " + message + " language users");
                                            } else {
                                                showErrorMessage("You can't participate in this prediction");
                                            }

                                        }


                                    }

                                }else{

                                    binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                                }


                            }



                        }





                    }else if(channelType.equals("2")){

                        if(creatorStatus.equals("1")) {

                        }else if(creatorStatus.equals("2")){

                            if(isFirstTime.equals("1")){
                                // double getCount = Double.parseDouble(contestTypeNine);
                                String getTotalCount = contestTypeNine;
                                int totalJoinedCount = Integer.parseInt(getTotalCount);

                                int unqieCount = Integer.parseInt(uniquejoinedCount);


                                if(unqieCount>=totalJoinedCount){
                                    showErrorMessage("Prediction Completed, Join another Giveaway");
                                }else{

                                    SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                    String languageName = sharedLanguage.getString("languageName", "");
                                    String languageID = sharedLanguage.getString("languagePosition", "");

                                    List<String> list = Arrays.asList(language.split(","));
                                    List<String> idsToCheck = Arrays.asList(languageID.split(","));
                                    for (String id : idsToCheck) {
                                        if (list.contains(id)) {

                                            String otp = binding.editOtpView2.getOtp(); // always current
                                            if (otp == null || otp.length() != 4) {
                                                binding.otpError.setVisibility(View.VISIBLE);
                                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                                binding.progressLoading.setVisibility(View.GONE);
                                            } else {
                                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                File pdfFile = new File(downloadsDir, checkPdf);

                                                if (pdfFile.exists()) {
                                                    binding.btnPrediction.setVisibility(View.GONE);
                                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                                    callpredictionCode(getOTP);
                                                } else {


                                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                    pdfOpen = true;

                                                }


                                            }

                                        } else {
                                            Map<String, String> languageMap = new HashMap<>();
                                            languageMap.put("1", "Hindi");
                                            languageMap.put("2", "English");
                                            languageMap.put("3", "Bengali");
                                            languageMap.put("4", "Tamil");
                                            languageMap.put("5", "Telugu");
                                            languageMap.put("6", "Marathi");
                                            languageMap.put("7", "Gujarati");
                                            languageMap.put("8", "Kannada");
                                            languageMap.put("9", "Malayalam");
                                            languageMap.put("10", "Punjabi");
                                            languageMap.put("11", "Assamese");
                                            languageMap.put("12", "Manipuri");


                                            String[] codes = language.split(",");
                                            List<String> matchedLanguages = new ArrayList<>();

                                            for (String code : codes) {
                                                code = code.trim();
                                                if (languageMap.containsKey(code)) {
                                                    matchedLanguages.add(languageMap.get(code));
                                                }
                                            }

                                            if (!matchedLanguages.isEmpty()) {
                                                String message = String.join(" , ", matchedLanguages);
                                                showErrorMessage("This giveaway is only available for " + message + " language users");
                                            } else {
                                                showErrorMessage("You can't participate in this prediction");
                                            }


                                        }

                                    }


                                }


                            }else{
                                if("1".equals(creatorRewards)){

                                   // CallPrediction15();


                                    String getTotalCount = contestTypeNine;
                                    int totalJoinedCount = Integer.parseInt(getTotalCount);

                                    int unqieCount = Integer.parseInt(uniquejoinedCount);


                                    if(unqieCount>=totalJoinedCount){
                                        showErrorMessage("Prediction Completed, Join another Giveaway");
                                    }else{

                                        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                        String languageName = sharedLanguage.getString("languageName", "");
                                        String languageID = sharedLanguage.getString("languagePosition", "");

                                        List<String> list = Arrays.asList(language.split(","));
                                        List<String> idsToCheck = Arrays.asList(languageID.split(","));
                                        for (String id : idsToCheck) {
                                            if (list.contains(id)) {

                                                String otp = binding.editOtpView2.getOtp(); // always current
                                                if (otp == null || otp.length() != 4) {
                                                    binding.otpError.setVisibility(View.VISIBLE);
                                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                                    binding.progressLoading.setVisibility(View.GONE);
                                                } else {
                                                    String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                    File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                    File pdfFile = new File(downloadsDir, checkPdf);

                                                    if (pdfFile.exists()) {
                                                        binding.btnPrediction.setVisibility(View.GONE);
                                                        binding.progressLoading.setVisibility(View.VISIBLE);
                                                        callpredictionCode(getOTP);
                                                    } else {


                                                        binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                        pdfOpen = true;

                                                    }


                                                }

                                            } else {
                                                Map<String, String> languageMap = new HashMap<>();
                                                languageMap.put("1", "Hindi");
                                                languageMap.put("2", "English");
                                                languageMap.put("3", "Bengali");
                                                languageMap.put("4", "Tamil");
                                                languageMap.put("5", "Telugu");
                                                languageMap.put("6", "Marathi");
                                                languageMap.put("7", "Gujarati");
                                                languageMap.put("8", "Kannada");
                                                languageMap.put("9", "Malayalam");
                                                languageMap.put("10", "Punjabi");
                                                languageMap.put("11", "Assamese");
                                                languageMap.put("12", "Manipuri");


                                                String[] codes = language.split(",");
                                                List<String> matchedLanguages = new ArrayList<>();

                                                for (String code : codes) {
                                                    code = code.trim();
                                                    if (languageMap.containsKey(code)) {
                                                        matchedLanguages.add(languageMap.get(code));
                                                    }
                                                }

                                                if (!matchedLanguages.isEmpty()) {
                                                    String message = String.join(" , ", matchedLanguages);
                                                    showErrorMessage("This giveaway is only available for " + message + " language users");
                                                } else {
                                                    showErrorMessage("You can't participate in this prediction");
                                                }


                                            }

                                        }


                                    }

                                } else{

                                    binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                                }

                            }

                        }else{

                            if(isFirstTime.equals("1")){

                                // double getCount = Double.parseDouble(contestTypeNine);
                                String getTotalCount = contestTypeNine;
                                int totalJoinedCount = Integer.parseInt(getTotalCount);

                                int unqieCount = Integer.parseInt(uniquejoinedCount);


                                if(unqieCount>=totalJoinedCount){
                                    showErrorMessage("Prediction Completed, Join another Giveaway");
                                }else{

                                    SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                    String languageName = sharedLanguage.getString("languageName", "");
                                    String languageID = sharedLanguage.getString("languagePosition", "");

                                    List<String> list = Arrays.asList(language.split(","));
                                    List<String> idsToCheck = Arrays.asList(languageID.split(","));
                                    for (String id : idsToCheck) {
                                        if (list.contains(id)) {

                                            String otp = binding.editOtpView2.getOtp(); // always current
                                            if (otp == null || otp.length() != 4) {
                                                binding.otpError.setVisibility(View.VISIBLE);
                                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                                binding.progressLoading.setVisibility(View.GONE);
                                            } else {
                                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                File pdfFile = new File(downloadsDir, checkPdf);

                                                if (pdfFile.exists()) {
                                                    binding.btnPrediction.setVisibility(View.GONE);
                                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                                    callpredictionCode(getOTP);
                                                } else {


                                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                    pdfOpen = true;

                                                }


                                            }

                                        } else {
                                            Map<String, String> languageMap = new HashMap<>();
                                            languageMap.put("1", "Hindi");
                                            languageMap.put("2", "English");
                                            languageMap.put("3", "Bengali");
                                            languageMap.put("4", "Tamil");
                                            languageMap.put("5", "Telugu");
                                            languageMap.put("6", "Marathi");
                                            languageMap.put("7", "Gujarati");
                                            languageMap.put("8", "Kannada");
                                            languageMap.put("9", "Malayalam");
                                            languageMap.put("10", "Punjabi");
                                            languageMap.put("11", "Assamese");
                                            languageMap.put("12", "Manipuri");


                                            String[] codes = language.split(",");
                                            List<String> matchedLanguages = new ArrayList<>();

                                            for (String code : codes) {
                                                code = code.trim();
                                                if (languageMap.containsKey(code)) {
                                                    matchedLanguages.add(languageMap.get(code));
                                                }
                                            }

                                            if (!matchedLanguages.isEmpty()) {
                                                String message = String.join(" , ", matchedLanguages);
                                                showErrorMessage("This giveaway is only available for " + message + " language users");
                                            } else {
                                                showErrorMessage("You can't participate in this prediction");
                                            }


                                        }

                                    }


                                }


                            }else{
                                if("1".equals(creatorRewards)){

                                   // CallPrediction15();

                                    // double getCount = Double.parseDouble(contestTypeNine);
                                    String getTotalCount = contestTypeNine;
                                    int totalJoinedCount = Integer.parseInt(getTotalCount);

                                    int unqieCount = Integer.parseInt(uniquejoinedCount);


                                    if(unqieCount>=totalJoinedCount){
                                        showErrorMessage("Prediction Completed, Join another Giveaway");
                                    }else{

                                        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                        String languageName = sharedLanguage.getString("languageName", "");
                                        String languageID = sharedLanguage.getString("languagePosition", "");

                                        List<String> list = Arrays.asList(language.split(","));
                                        List<String> idsToCheck = Arrays.asList(languageID.split(","));
                                        for (String id : idsToCheck) {
                                            if (list.contains(id)) {

                                                String otp = binding.editOtpView2.getOtp(); // always current
                                                if (otp == null || otp.length() != 4) {
                                                    binding.otpError.setVisibility(View.VISIBLE);
                                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                                    binding.progressLoading.setVisibility(View.GONE);
                                                } else {
                                                    String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                    File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                    File pdfFile = new File(downloadsDir, checkPdf);

                                                    if (pdfFile.exists()) {
                                                        binding.btnPrediction.setVisibility(View.GONE);
                                                        binding.progressLoading.setVisibility(View.VISIBLE);
                                                        callpredictionCode(getOTP);
                                                    } else {


                                                        binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                        pdfOpen = true;

                                                    }


                                                }

                                            } else {
                                                Map<String, String> languageMap = new HashMap<>();
                                                languageMap.put("1", "Hindi");
                                                languageMap.put("2", "English");
                                                languageMap.put("3", "Bengali");
                                                languageMap.put("4", "Tamil");
                                                languageMap.put("5", "Telugu");
                                                languageMap.put("6", "Marathi");
                                                languageMap.put("7", "Gujarati");
                                                languageMap.put("8", "Kannada");
                                                languageMap.put("9", "Malayalam");
                                                languageMap.put("10", "Punjabi");
                                                languageMap.put("11", "Assamese");
                                                languageMap.put("12", "Manipuri");


                                                String[] codes = language.split(",");
                                                List<String> matchedLanguages = new ArrayList<>();

                                                for (String code : codes) {
                                                    code = code.trim();
                                                    if (languageMap.containsKey(code)) {
                                                        matchedLanguages.add(languageMap.get(code));
                                                    }
                                                }

                                                if (!matchedLanguages.isEmpty()) {
                                                    String message = String.join(" , ", matchedLanguages);
                                                    showErrorMessage("This giveaway is only available for " + message + " language users");
                                                } else {
                                                    showErrorMessage("You can't participate in this prediction");
                                                }


                                            }

                                        }


                                    }


                                } else{

                                    binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                                }
                            }
                        }






                    }else if(winInviter.equals("3")) {

                        //  double getCount = Double.parseDouble(contestTypeNine);
                        String getTotalCount = contestTypeNine;
                        int totalJoinedCount = Integer.parseInt(getTotalCount);

                        int unqieCount = Integer.parseInt(uniquejoinedCount);


                        if(unqieCount>=totalJoinedCount){
                            showErrorMessage("Prediction Completed, Join another Giveaway");
                        }else {

                            SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                            String languageName = sharedLanguage.getString("languageName", "");
                            String languageID = sharedLanguage.getString("languagePosition", "");

                            List<String> list = Arrays.asList(language.split(","));

                            List<String> idsToCheck = Arrays.asList(languageID.split(","));
                            for (String id : idsToCheck) {
                                if (list.contains(id)) {

                                    String otp = binding.editOtpView.getOtp(); // always current
                                    if (otp == null || otp.length() != 5) {
                                        binding.otpError.setVisibility(View.VISIBLE);
                                        binding.btnPrediction.setVisibility(View.VISIBLE);
                                        binding.progressLoading.setVisibility(View.GONE);
                                    } else {
                                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                        File pdfFile = new File(downloadsDir, checkPdf);

                                        if (pdfFile.exists()) {
                                            binding.btnPrediction.setVisibility(View.GONE);
                                            binding.progressLoading.setVisibility(View.VISIBLE);
                                            callpredictionCode(getOTP);
                                        } else {


                                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                            pdfOpen = true;

                                        }


                                    }

                                    // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                } else {


                                    Map<String, String> languageMap = new HashMap<>();
                                    languageMap.put("1", "Hindi");
                                    languageMap.put("2", "English");
                                    languageMap.put("3", "Bengali");
                                    languageMap.put("4", "Tamil");
                                    languageMap.put("5", "Telugu");
                                    languageMap.put("6", "Marathi");
                                    languageMap.put("7", "Gujarati");
                                    languageMap.put("8", "Kannada");
                                    languageMap.put("9", "Malayalam");
                                    languageMap.put("10", "Punjabi");
                                    languageMap.put("11", "Assamese");
                                    languageMap.put("12", "Manipuri");


                                    String[] codes = language.split(",");
                                    List<String> matchedLanguages = new ArrayList<>();

                                    for (String code : codes) {
                                        code = code.trim();
                                        if (languageMap.containsKey(code)) {
                                            matchedLanguages.add(languageMap.get(code));
                                        }
                                    }

                                    if (!matchedLanguages.isEmpty()) {
                                        String message = String.join(" , ", matchedLanguages);
                                        showErrorMessage("This giveaway is only available for " + message + " language users");
                                    } else {
                                        showErrorMessage("You can't participate in this prediction");
                                    }


                                }

                            }

                        }



                    }else if(winInviter.equals("4")){

                        String otp = binding.editOtpView.getOtp(); // always current
                        if (otp == null || otp.length() != 5) {
                            binding.otpError.setVisibility(View.VISIBLE);
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{
                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                            File pdfFile = new File(downloadsDir, checkPdf);

                            if (pdfFile.exists()) {
                                binding.btnPrediction.setVisibility(View.GONE);
                                binding.progressLoading.setVisibility(View.VISIBLE);
                                callpredictionCode(getOTP);
                            }else{


                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                pdfOpen = true;

                            }


                        }


                    }else{

                        String otp = binding.editOtpView3.getOtp(); // always current
                        if (otp == null || otp.length() != 2) {
                            binding.otpError.setVisibility(View.VISIBLE);
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{
                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                            File pdfFile = new File(downloadsDir, checkPdf);

                            if (pdfFile.exists()) {
                                binding.btnPrediction.setVisibility(View.GONE);
                                binding.progressLoading.setVisibility(View.VISIBLE);
                                callpredictionCode(getOTP);
                            }else{


                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                pdfOpen = true;

                            }


                        }

                    }




                }else if(giveawayType.equals("16")){


                    //    callMyProfileTicket();

                    if(channelType.equals("1")){

                        //  isFirstTime = "0";


                        if(isFirstTime.equals("1")){

                            // double getCount = Double.parseDouble(contestTypeNine);
                            String getTotalCount = userLimit;
                            int totalJoinedCount = Integer.parseInt(getTotalCount);

                            int unqieCount = Integer.parseInt(uniquejoinedCount);


//
//                            if(unqieCount>=totalJoinedCount){
//                                showErrorMessage("Prediction Completed, Join another Giveaway");
//                            }else {

                                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                String languageName = sharedLanguage.getString("languageName", "");
                                String languageID = sharedLanguage.getString("languagePosition", "");


                                boolean isMatch = false;

                                for (String v1 : language.split(",")) {
                                    for (String v2 : languageID.split(",")) {
                                        if (v1.equals(v2)) {
                                            isMatch = true;
                                            break;
                                        }
                                    }
                                }
                                if (isMatch == true) {

                                    String otp = binding.editOtpView2.getOtp(); // always current
                                    if (otp == null || otp.length() != 4) {
                                        binding.otpError.setVisibility(View.VISIBLE);
                                        binding.btnPrediction.setVisibility(View.VISIBLE);
                                        binding.progressLoading.setVisibility(View.GONE);
                                    } else {
                                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                        File pdfFile = new File(downloadsDir, checkPdf);

                                        if (pdfFile.exists()) {
                                            binding.btnPrediction.setVisibility(View.GONE);
                                            binding.progressLoading.setVisibility(View.VISIBLE);
                                            callpredictionCode(getOTP);
                                        } else {


                                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                            pdfOpen = true;

                                        }


                                    }

                                    // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                } else {


                                    Map<String, String> languageMap = new HashMap<>();
                                    languageMap.put("1", "Hindi");
                                    languageMap.put("2", "English");
                                    languageMap.put("3", "Bengali");
                                    languageMap.put("4", "Tamil");
                                    languageMap.put("5", "Telugu");
                                    languageMap.put("6", "Marathi");
                                    languageMap.put("7", "Gujarati");
                                    languageMap.put("8", "Kannada");
                                    languageMap.put("9", "Malayalam");
                                    languageMap.put("10", "Punjabi");
                                    languageMap.put("11", "Assamese");
                                    languageMap.put("12", "Manipuri");


                                    String[] codes = language.split(",");
                                    List<String> matchedLanguages = new ArrayList<>();

                                    for (String code : codes) {
                                        code = code.trim();
                                        if (languageMap.containsKey(code)) {
                                            matchedLanguages.add(languageMap.get(code));
                                        }
                                    }

                                    if (!matchedLanguages.isEmpty()) {
                                        String message = String.join(" , ", matchedLanguages);
                                        showErrorMessage("This giveaway is only available for " + message + " language users");
                                    } else {
                                        showErrorMessage("You can't participate in this prediction");
                                    }

                                }


                          //  }

                        }else{

                            if(creatorStatus.equals("1")){

                                // double getCount = Double.parseDouble(contestTypeNine);
                                String getTotalCount = userLimit;
                                int totalJoinedCount = Integer.parseInt(getTotalCount);

                                int unqieCount = Integer.parseInt(uniquejoinedCount);



//                                if(unqieCount>=totalJoinedCount){
//                                    showErrorMessage("Prediction Completed, Join another Giveaway");
//                                }else {

                                    SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                    String languageName = sharedLanguage.getString("languageName", "");
                                    String languageID = sharedLanguage.getString("languagePosition", "");


                                    boolean isMatch = false;

                                    for (String v1 : language.split(",")) {
                                        for (String v2 : languageID.split(",")) {
                                            if (v1.equals(v2)) {
                                                isMatch = true;
                                                break;
                                            }
                                        }
                                    }
                                    if (isMatch == true) {

                                        String otp = binding.editOtpView2.getOtp(); // always current
                                        if (otp == null || otp.length() != 4) {
                                            binding.otpError.setVisibility(View.VISIBLE);
                                            binding.btnPrediction.setVisibility(View.VISIBLE);
                                            binding.progressLoading.setVisibility(View.GONE);
                                        } else {
                                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                            File pdfFile = new File(downloadsDir, checkPdf);

                                            if (pdfFile.exists()) {
                                                binding.btnPrediction.setVisibility(View.GONE);
                                                binding.progressLoading.setVisibility(View.VISIBLE);
                                                callpredictionCode(getOTP);
                                            } else {


                                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                pdfOpen = true;

                                            }


                                        }

                                        // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                    } else {


                                        Map<String, String> languageMap = new HashMap<>();
                                        languageMap.put("1", "Hindi");
                                        languageMap.put("2", "English");
                                        languageMap.put("3", "Bengali");
                                        languageMap.put("4", "Tamil");
                                        languageMap.put("5", "Telugu");
                                        languageMap.put("6", "Marathi");
                                        languageMap.put("7", "Gujarati");
                                        languageMap.put("8", "Kannada");
                                        languageMap.put("9", "Malayalam");
                                        languageMap.put("10", "Punjabi");
                                        languageMap.put("11", "Assamese");
                                        languageMap.put("12", "Manipuri");


                                        String[] codes = language.split(",");
                                        List<String> matchedLanguages = new ArrayList<>();

                                        for (String code : codes) {
                                            code = code.trim();
                                            if (languageMap.containsKey(code)) {
                                                matchedLanguages.add(languageMap.get(code));
                                            }
                                        }

                                        if (!matchedLanguages.isEmpty()) {
                                            String message = String.join(" , ", matchedLanguages);
                                            showErrorMessage("This giveaway is only available for " + message + " language users");
                                        } else {
                                            showErrorMessage("You can't participate in this prediction");
                                        }

                                    }


                               // }

                            }else{

                                if("1".equals(creatorRewards)){



                                    // double getCount = Double.parseDouble(contestTypeNine);
                                    String getTotalCount = userLimit;
                                    int totalJoinedCount = Integer.parseInt(getTotalCount);

                                    int unqieCount = Integer.parseInt(uniquejoinedCount);



//                                    if(unqieCount>=totalJoinedCount){
//                                        showErrorMessage("Prediction Completed, Join another Giveaway");
//                                    }else {

                                        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                        String languageName = sharedLanguage.getString("languageName", "");
                                        String languageID = sharedLanguage.getString("languagePosition", "");


                                        boolean isMatch = false;

                                        for (String v1 : language.split(",")) {
                                            for (String v2 : languageID.split(",")) {
                                                if (v1.equals(v2)) {
                                                    isMatch = true;
                                                    break;
                                                }
                                            }
                                        }
                                        if (isMatch == true) {

                                            String otp = binding.editOtpView2.getOtp(); // always current
                                            if (otp == null || otp.length() != 4) {
                                                binding.otpError.setVisibility(View.VISIBLE);
                                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                                binding.progressLoading.setVisibility(View.GONE);
                                            } else {
                                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                File pdfFile = new File(downloadsDir, checkPdf);

                                                if (pdfFile.exists()) {
                                                    binding.btnPrediction.setVisibility(View.GONE);
                                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                                    callpredictionCode(getOTP);
                                                } else {


                                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                    pdfOpen = true;

                                                }


                                            }

                                            // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                        } else {


                                            Map<String, String> languageMap = new HashMap<>();
                                            languageMap.put("1", "Hindi");
                                            languageMap.put("2", "English");
                                            languageMap.put("3", "Bengali");
                                            languageMap.put("4", "Tamil");
                                            languageMap.put("5", "Telugu");
                                            languageMap.put("6", "Marathi");
                                            languageMap.put("7", "Gujarati");
                                            languageMap.put("8", "Kannada");
                                            languageMap.put("9", "Malayalam");
                                            languageMap.put("10", "Punjabi");
                                            languageMap.put("11", "Assamese");
                                            languageMap.put("12", "Manipuri");


                                            String[] codes = language.split(",");
                                            List<String> matchedLanguages = new ArrayList<>();

                                            for (String code : codes) {
                                                code = code.trim();
                                                if (languageMap.containsKey(code)) {
                                                    matchedLanguages.add(languageMap.get(code));
                                                }
                                            }

                                            if (!matchedLanguages.isEmpty()) {
                                                String message = String.join(" , ", matchedLanguages);
                                                showErrorMessage("This giveaway is only available for " + message + " language users");
                                            } else {
                                                showErrorMessage("You can't participate in this prediction");
                                            }

                                        }


                                  //  }

                                }else{
                                    binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                                }


                            }



                        }





                    }else if(channelType.equals("2")){

                        if(isFirstTime.equals("1")){

                            // double getCount = Double.parseDouble(contestTypeNine);
                            String getTotalCount = userLimit;
                            int totalJoinedCount = Integer.parseInt(getTotalCount);

                            int unqieCount = Integer.parseInt(uniquejoinedCount);


//
//                            if(unqieCount>=totalJoinedCount){
//                                showErrorMessage("Prediction Completed, Join another Giveaway");
//                            }else {

                                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                String languageName = sharedLanguage.getString("languageName", "");
                                String languageID = sharedLanguage.getString("languagePosition", "");


                                boolean isMatch = false;

                                for (String v1 : language.split(",")) {
                                    for (String v2 : languageID.split(",")) {
                                        if (v1.equals(v2)) {
                                            isMatch = true;
                                            break;
                                        }
                                    }
                                }
                                if (isMatch == true) {

                                    String otp = binding.editOtpView2.getOtp(); // always current
                                    if (otp == null || otp.length() != 4) {
                                        binding.otpError.setVisibility(View.VISIBLE);
                                        binding.btnPrediction.setVisibility(View.VISIBLE);
                                        binding.progressLoading.setVisibility(View.GONE);
                                    } else {
                                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                        File pdfFile = new File(downloadsDir, checkPdf);

                                        if (pdfFile.exists()) {
                                            binding.btnPrediction.setVisibility(View.GONE);
                                            binding.progressLoading.setVisibility(View.VISIBLE);
                                            callpredictionCode(getOTP);
                                        } else {


                                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                            pdfOpen = true;

                                        }


                                    }

                                    // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                } else {


                                    Map<String, String> languageMap = new HashMap<>();
                                    languageMap.put("1", "Hindi");
                                    languageMap.put("2", "English");
                                    languageMap.put("3", "Bengali");
                                    languageMap.put("4", "Tamil");
                                    languageMap.put("5", "Telugu");
                                    languageMap.put("6", "Marathi");
                                    languageMap.put("7", "Gujarati");
                                    languageMap.put("8", "Kannada");
                                    languageMap.put("9", "Malayalam");
                                    languageMap.put("10", "Punjabi");
                                    languageMap.put("11", "Assamese");
                                    languageMap.put("12", "Manipuri");


                                    String[] codes = language.split(",");
                                    List<String> matchedLanguages = new ArrayList<>();

                                    for (String code : codes) {
                                        code = code.trim();
                                        if (languageMap.containsKey(code)) {
                                            matchedLanguages.add(languageMap.get(code));
                                        }
                                    }

                                    if (!matchedLanguages.isEmpty()) {
                                        String message = String.join(" , ", matchedLanguages);
                                        showErrorMessage("This giveaway is only available for " + message + " language users");
                                    } else {
                                        showErrorMessage("You can't participate in this prediction");
                                    }

                                }


                           // }

                        }else{

                            if(creatorStatus.equals("1")){

                                // double getCount = Double.parseDouble(contestTypeNine);
                                String getTotalCount = userLimit;
                                int totalJoinedCount = Integer.parseInt(getTotalCount);

                                int unqieCount = Integer.parseInt(uniquejoinedCount);



//                                if(unqieCount>=totalJoinedCount){
//                                    showErrorMessage("Prediction Completed, Join another Giveaway");
//                                }else {

                                    SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                    String languageName = sharedLanguage.getString("languageName", "");
                                    String languageID = sharedLanguage.getString("languagePosition", "");


                                    boolean isMatch = false;

                                    for (String v1 : language.split(",")) {
                                        for (String v2 : languageID.split(",")) {
                                            if (v1.equals(v2)) {
                                                isMatch = true;
                                                break;
                                            }
                                        }
                                    }
                                    if (isMatch == true) {

                                        String otp = binding.editOtpView2.getOtp(); // always current
                                        if (otp == null || otp.length() != 4) {
                                            binding.otpError.setVisibility(View.VISIBLE);
                                            binding.btnPrediction.setVisibility(View.VISIBLE);
                                            binding.progressLoading.setVisibility(View.GONE);
                                        } else {
                                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                            File pdfFile = new File(downloadsDir, checkPdf);

                                            if (pdfFile.exists()) {
                                                binding.btnPrediction.setVisibility(View.GONE);
                                                binding.progressLoading.setVisibility(View.VISIBLE);
                                                callpredictionCode(getOTP);
                                            } else {


                                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                pdfOpen = true;

                                            }


                                        }

                                        // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                    } else {


                                        Map<String, String> languageMap = new HashMap<>();
                                        languageMap.put("1", "Hindi");
                                        languageMap.put("2", "English");
                                        languageMap.put("3", "Bengali");
                                        languageMap.put("4", "Tamil");
                                        languageMap.put("5", "Telugu");
                                        languageMap.put("6", "Marathi");
                                        languageMap.put("7", "Gujarati");
                                        languageMap.put("8", "Kannada");
                                        languageMap.put("9", "Malayalam");
                                        languageMap.put("10", "Punjabi");
                                        languageMap.put("11", "Assamese");
                                        languageMap.put("12", "Manipuri");


                                        String[] codes = language.split(",");
                                        List<String> matchedLanguages = new ArrayList<>();

                                        for (String code : codes) {
                                            code = code.trim();
                                            if (languageMap.containsKey(code)) {
                                                matchedLanguages.add(languageMap.get(code));
                                            }
                                        }

                                        if (!matchedLanguages.isEmpty()) {
                                            String message = String.join(" , ", matchedLanguages);
                                            showErrorMessage("This giveaway is only available for " + message + " language users");
                                        } else {
                                            showErrorMessage("You can't participate in this prediction");
                                        }

                                    }


                               // }

                            }else{

                                if("1".equals(creatorRewards)){

                                    // double getCount = Double.parseDouble(contestTypeNine);
                                    String getTotalCount = userLimit;
                                    int totalJoinedCount = Integer.parseInt(getTotalCount);

                                    int unqieCount = Integer.parseInt(uniquejoinedCount);



//                                    if(unqieCount>=totalJoinedCount){
//                                        showErrorMessage("Prediction Completed, Join another Giveaway");
//                                    }else {

                                        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                        String languageName = sharedLanguage.getString("languageName", "");
                                        String languageID = sharedLanguage.getString("languagePosition", "");


                                        boolean isMatch = false;

                                        for (String v1 : language.split(",")) {
                                            for (String v2 : languageID.split(",")) {
                                                if (v1.equals(v2)) {
                                                    isMatch = true;
                                                    break;
                                                }
                                            }
                                        }
                                        if (isMatch == true) {

                                            String otp = binding.editOtpView2.getOtp(); // always current
                                            if (otp == null || otp.length() != 4) {
                                                binding.otpError.setVisibility(View.VISIBLE);
                                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                                binding.progressLoading.setVisibility(View.GONE);
                                            } else {
                                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                File pdfFile = new File(downloadsDir, checkPdf);

                                                if (pdfFile.exists()) {
                                                    binding.btnPrediction.setVisibility(View.GONE);
                                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                                    callpredictionCode(getOTP);
                                                } else {


                                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                    pdfOpen = true;

                                                }


                                            }

                                            // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                        } else {


                                            Map<String, String> languageMap = new HashMap<>();
                                            languageMap.put("1", "Hindi");
                                            languageMap.put("2", "English");
                                            languageMap.put("3", "Bengali");
                                            languageMap.put("4", "Tamil");
                                            languageMap.put("5", "Telugu");
                                            languageMap.put("6", "Marathi");
                                            languageMap.put("7", "Gujarati");
                                            languageMap.put("8", "Kannada");
                                            languageMap.put("9", "Malayalam");
                                            languageMap.put("10", "Punjabi");
                                            languageMap.put("11", "Assamese");
                                            languageMap.put("12", "Manipuri");


                                            String[] codes = language.split(",");
                                            List<String> matchedLanguages = new ArrayList<>();

                                            for (String code : codes) {
                                                code = code.trim();
                                                if (languageMap.containsKey(code)) {
                                                    matchedLanguages.add(languageMap.get(code));
                                                }
                                            }

                                            if (!matchedLanguages.isEmpty()) {
                                                String message = String.join(" , ", matchedLanguages);
                                                showErrorMessage("This giveaway is only available for " + message + " language users");
                                            } else {
                                                showErrorMessage("You can't participate in this prediction");
                                            }

                                        }


                                   // }

                                }else{
                                    binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                                }


                            }



                        }






                    }else if(winInviter.equals("3")) {

                        //  double getCount = Double.parseDouble(contestTypeNine);
                        String getTotalCount = userLimit;
                        int totalJoinedCount = Integer.parseInt(getTotalCount);

                        int unqieCount = Integer.parseInt(uniquejoinedCount);


                        if(unqieCount>=totalJoinedCount){
                            showErrorMessage("Prediction Completed, Join another Giveaway");
                        }else {

                            SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                            String languageName = sharedLanguage.getString("languageName", "");
                            String languageID = sharedLanguage.getString("languagePosition", "");

                            List<String> list = Arrays.asList(language.split(","));

                            List<String> idsToCheck = Arrays.asList(languageID.split(","));
                            for (String id : idsToCheck) {
                                if (list.contains(id)) {

                                    String otp = binding.editOtpView.getOtp(); // always current
                                    if (otp == null || otp.length() != 5) {
                                        binding.otpError.setVisibility(View.VISIBLE);
                                        binding.btnPrediction.setVisibility(View.VISIBLE);
                                        binding.progressLoading.setVisibility(View.GONE);
                                    } else {
                                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                        File pdfFile = new File(downloadsDir, checkPdf);

                                        if (pdfFile.exists()) {
                                            binding.btnPrediction.setVisibility(View.GONE);
                                            binding.progressLoading.setVisibility(View.VISIBLE);
                                            callpredictionCode(getOTP);
                                        } else {


                                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                            pdfOpen = true;

                                        }


                                    }

                                    // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                } else {


                                    Map<String, String> languageMap = new HashMap<>();
                                    languageMap.put("1", "Hindi");
                                    languageMap.put("2", "English");
                                    languageMap.put("3", "Bengali");
                                    languageMap.put("4", "Tamil");
                                    languageMap.put("5", "Telugu");
                                    languageMap.put("6", "Marathi");
                                    languageMap.put("7", "Gujarati");
                                    languageMap.put("8", "Kannada");
                                    languageMap.put("9", "Malayalam");
                                    languageMap.put("10", "Punjabi");
                                    languageMap.put("11", "Assamese");
                                    languageMap.put("12", "Manipuri");


                                    String[] codes = language.split(",");
                                    List<String> matchedLanguages = new ArrayList<>();

                                    for (String code : codes) {
                                        code = code.trim();
                                        if (languageMap.containsKey(code)) {
                                            matchedLanguages.add(languageMap.get(code));
                                        }
                                    }

                                    if (!matchedLanguages.isEmpty()) {
                                        String message = String.join(" , ", matchedLanguages);
                                        showErrorMessage("This giveaway is only available for " + message + " language users");
                                    } else {
                                        showErrorMessage("You can't participate in this prediction");
                                    }


                                }

                            }

                        }



                    }else if(winInviter.equals("4")){

                        String otp = binding.editOtpView.getOtp(); // always current
                        if (otp == null || otp.length() != 5) {
                            binding.otpError.setVisibility(View.VISIBLE);
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{
                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                            File pdfFile = new File(downloadsDir, checkPdf);

                            if (pdfFile.exists()) {
                                binding.btnPrediction.setVisibility(View.GONE);
                                binding.progressLoading.setVisibility(View.VISIBLE);
                                callpredictionCode(getOTP);
                            }else{


                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                pdfOpen = true;

                            }


                        }


                    }else{

                        String otp = binding.editOtpView3.getOtp(); // always current
                        if (otp == null || otp.length() != 2) {
                            binding.otpError.setVisibility(View.VISIBLE);
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{
                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                            File pdfFile = new File(downloadsDir, checkPdf);

                            if (pdfFile.exists()) {
                                binding.btnPrediction.setVisibility(View.GONE);
                                binding.progressLoading.setVisibility(View.VISIBLE);
                                callpredictionCode(getOTP);
                            }else{


                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                pdfOpen = true;

                            }


                        }

                    }




                }else if(giveawayType.equals("17")){

                    if(saveduserID.equals(createdbyID)){
                        showErrorMessage("You can't join on your own giveaway");
                        return;
                    }

                    if(channelType.equals("1")){

                        //  isFirstTime = "0";


                        if(isFirstTime.equals("1")){

                            // double getCount = Double.parseDouble(contestTypeNine);
                            String getTotalCount = userLimit;
                            int totalJoinedCount = Integer.parseInt(getTotalCount);

                            int unqieCount = Integer.parseInt(uniquejoinedCount);



//                            if(unqieCount>=totalJoinedCount){
//                                showErrorMessage("Prediction Completed, Join another Giveaway");
//                            }else {

                                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                String languageName = sharedLanguage.getString("languageName", "");
                                String languageID = sharedLanguage.getString("languagePosition", "");


                                boolean isMatch = false;

                                for (String v1 : language.split(",")) {
                                    for (String v2 : languageID.split(",")) {
                                        if (v1.equals(v2)) {
                                            isMatch = true;
                                            break;
                                        }
                                    }
                                }
                                if (isMatch == true) {

                                    String otp = binding.editOtpView2.getOtp(); // always current
                                    if (otp == null || otp.length() != 4) {
                                        binding.otpError.setVisibility(View.VISIBLE);
                                        binding.btnPrediction.setVisibility(View.VISIBLE);
                                        binding.progressLoading.setVisibility(View.GONE);
                                    } else {
                                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                        File pdfFile = new File(downloadsDir, checkPdf);

                                        if (pdfFile.exists()) {
                                            binding.btnPrediction.setVisibility(View.GONE);
                                            binding.progressLoading.setVisibility(View.VISIBLE);
                                            callpredictionCode(getOTP);
                                        } else {


                                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                            pdfOpen = true;

                                        }


                                    }

                                    // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                } else {


                                    Map<String, String> languageMap = new HashMap<>();
                                    languageMap.put("1", "Hindi");
                                    languageMap.put("2", "English");
                                    languageMap.put("3", "Bengali");
                                    languageMap.put("4", "Tamil");
                                    languageMap.put("5", "Telugu");
                                    languageMap.put("6", "Marathi");
                                    languageMap.put("7", "Gujarati");
                                    languageMap.put("8", "Kannada");
                                    languageMap.put("9", "Malayalam");
                                    languageMap.put("10", "Punjabi");
                                    languageMap.put("11", "Assamese");
                                    languageMap.put("12", "Manipuri");


                                    String[] codes = language.split(",");
                                    List<String> matchedLanguages = new ArrayList<>();

                                    for (String code : codes) {
                                        code = code.trim();
                                        if (languageMap.containsKey(code)) {
                                            matchedLanguages.add(languageMap.get(code));
                                        }
                                    }

                                    if (!matchedLanguages.isEmpty()) {
                                        String message = String.join(" , ", matchedLanguages);
                                        showErrorMessage("This giveaway is only available for " + message + " language users");
                                    } else {
                                        showErrorMessage("You can't participate in this prediction");
                                    }

                                }


                          //  }

                        }else{

                            if(creatorStatus.equals("1")){

                                // double getCount = Double.parseDouble(contestTypeNine);
                                String getTotalCount = userLimit;
                                int totalJoinedCount = Integer.parseInt(getTotalCount);

                                int unqieCount = Integer.parseInt(uniquejoinedCount);



//                                if(unqieCount>=totalJoinedCount){
//                                    showErrorMessage("Prediction Completed, Join another Giveaway");
//                                }else {

                                    SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                    String languageName = sharedLanguage.getString("languageName", "");
                                    String languageID = sharedLanguage.getString("languagePosition", "");


                                    boolean isMatch = false;

                                    for (String v1 : language.split(",")) {
                                        for (String v2 : languageID.split(",")) {
                                            if (v1.equals(v2)) {
                                                isMatch = true;
                                                break;
                                            }
                                        }
                                    }
                                    if (isMatch == true) {

                                        String otp = binding.editOtpView2.getOtp(); // always current
                                        if (otp == null || otp.length() != 4) {
                                            binding.otpError.setVisibility(View.VISIBLE);
                                            binding.btnPrediction.setVisibility(View.VISIBLE);
                                            binding.progressLoading.setVisibility(View.GONE);
                                        } else {
                                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                            File pdfFile = new File(downloadsDir, checkPdf);

                                            if (pdfFile.exists()) {
                                                binding.btnPrediction.setVisibility(View.GONE);
                                                binding.progressLoading.setVisibility(View.VISIBLE);
                                                callpredictionCode(getOTP);
                                            } else {


                                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                pdfOpen = true;

                                            }


                                        }

                                        // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                    } else {


                                        Map<String, String> languageMap = new HashMap<>();
                                        languageMap.put("1", "Hindi");
                                        languageMap.put("2", "English");
                                        languageMap.put("3", "Bengali");
                                        languageMap.put("4", "Tamil");
                                        languageMap.put("5", "Telugu");
                                        languageMap.put("6", "Marathi");
                                        languageMap.put("7", "Gujarati");
                                        languageMap.put("8", "Kannada");
                                        languageMap.put("9", "Malayalam");
                                        languageMap.put("10", "Punjabi");
                                        languageMap.put("11", "Assamese");
                                        languageMap.put("12", "Manipuri");


                                        String[] codes = language.split(",");
                                        List<String> matchedLanguages = new ArrayList<>();

                                        for (String code : codes) {
                                            code = code.trim();
                                            if (languageMap.containsKey(code)) {
                                                matchedLanguages.add(languageMap.get(code));
                                            }
                                        }

                                        if (!matchedLanguages.isEmpty()) {
                                            String message = String.join(" , ", matchedLanguages);
                                            showErrorMessage("This giveaway is only available for " + message + " language users");
                                        } else {
                                            showErrorMessage("You can't participate in this prediction");
                                        }

                                    }


                              //  }

                            }else{

                                if("1".equals(creatorRewards)){



                                    // double getCount = Double.parseDouble(contestTypeNine);
                                    String getTotalCount = userLimit;
                                    int totalJoinedCount = Integer.parseInt(getTotalCount);

                                    int unqieCount = Integer.parseInt(uniquejoinedCount);



//                                    if(unqieCount>=totalJoinedCount){
//                                        showErrorMessage("Prediction Completed, Join another Giveaway");
//                                    }else {

                                        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                        String languageName = sharedLanguage.getString("languageName", "");
                                        String languageID = sharedLanguage.getString("languagePosition", "");


                                        boolean isMatch = false;

                                        for (String v1 : language.split(",")) {
                                            for (String v2 : languageID.split(",")) {
                                                if (v1.equals(v2)) {
                                                    isMatch = true;
                                                    break;
                                                }
                                            }
                                        }
                                        if (isMatch == true) {

                                            String otp = binding.editOtpView2.getOtp(); // always current
                                            if (otp == null || otp.length() != 4) {
                                                binding.otpError.setVisibility(View.VISIBLE);
                                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                                binding.progressLoading.setVisibility(View.GONE);
                                            } else {
                                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                File pdfFile = new File(downloadsDir, checkPdf);

                                                if (pdfFile.exists()) {
                                                    binding.btnPrediction.setVisibility(View.GONE);
                                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                                    callpredictionCode(getOTP);
                                                } else {


                                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                    pdfOpen = true;

                                                }


                                            }

                                            // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                        } else {


                                            Map<String, String> languageMap = new HashMap<>();
                                            languageMap.put("1", "Hindi");
                                            languageMap.put("2", "English");
                                            languageMap.put("3", "Bengali");
                                            languageMap.put("4", "Tamil");
                                            languageMap.put("5", "Telugu");
                                            languageMap.put("6", "Marathi");
                                            languageMap.put("7", "Gujarati");
                                            languageMap.put("8", "Kannada");
                                            languageMap.put("9", "Malayalam");
                                            languageMap.put("10", "Punjabi");
                                            languageMap.put("11", "Assamese");
                                            languageMap.put("12", "Manipuri");


                                            String[] codes = language.split(",");
                                            List<String> matchedLanguages = new ArrayList<>();

                                            for (String code : codes) {
                                                code = code.trim();
                                                if (languageMap.containsKey(code)) {
                                                    matchedLanguages.add(languageMap.get(code));
                                                }
                                            }

                                            if (!matchedLanguages.isEmpty()) {
                                                String message = String.join(" , ", matchedLanguages);
                                                showErrorMessage("This giveaway is only available for " + message + " language users");
                                            } else {
                                                showErrorMessage("You can't participate in this prediction");
                                            }

                                        }


                                 //   }

                                }else{
                                    binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                                }


                            }



                        }





                    }else if(channelType.equals("2")){

                        if(creatorStatus.equals("1")) {

                        }else if(creatorStatus.equals("2")){

                            if(isFirstTime.equals("1")){
                                // double getCount = Double.parseDouble(contestTypeNine);
                                String getTotalCount = userLimit;
                                int totalJoinedCount = Integer.parseInt(getTotalCount);

                                int unqieCount = Integer.parseInt(uniquejoinedCount);


//                                if(unqieCount>=totalJoinedCount){
//                                    showErrorMessage("Prediction Completed, Join another Giveaway");
//                                }else{

                                    SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                    String languageName = sharedLanguage.getString("languageName", "");
                                    String languageID = sharedLanguage.getString("languagePosition", "");

                                    List<String> list = Arrays.asList(language.split(","));
                                    List<String> idsToCheck = Arrays.asList(languageID.split(","));
                                    for (String id : idsToCheck) {
                                        if (list.contains(id)) {

                                            String otp = binding.editOtpView2.getOtp(); // always current
                                            if (otp == null || otp.length() != 4) {
                                                binding.otpError.setVisibility(View.VISIBLE);
                                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                                binding.progressLoading.setVisibility(View.GONE);
                                            } else {
                                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                File pdfFile = new File(downloadsDir, checkPdf);

                                                if (pdfFile.exists()) {
                                                    binding.btnPrediction.setVisibility(View.GONE);
                                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                                    callpredictionCode(getOTP);
                                                } else {


                                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                    pdfOpen = true;

                                                }


                                            }

                                        } else {
                                            Map<String, String> languageMap = new HashMap<>();
                                            languageMap.put("1", "Hindi");
                                            languageMap.put("2", "English");
                                            languageMap.put("3", "Bengali");
                                            languageMap.put("4", "Tamil");
                                            languageMap.put("5", "Telugu");
                                            languageMap.put("6", "Marathi");
                                            languageMap.put("7", "Gujarati");
                                            languageMap.put("8", "Kannada");
                                            languageMap.put("9", "Malayalam");
                                            languageMap.put("10", "Punjabi");
                                            languageMap.put("11", "Assamese");
                                            languageMap.put("12", "Manipuri");


                                            String[] codes = language.split(",");
                                            List<String> matchedLanguages = new ArrayList<>();

                                            for (String code : codes) {
                                                code = code.trim();
                                                if (languageMap.containsKey(code)) {
                                                    matchedLanguages.add(languageMap.get(code));
                                                }
                                            }

                                            if (!matchedLanguages.isEmpty()) {
                                                String message = String.join(" , ", matchedLanguages);
                                                showErrorMessage("This giveaway is only available for " + message + " language users");
                                            } else {
                                                showErrorMessage("You can't participate in this prediction");
                                            }


                                        }

                                    }


                                //}


                            }else{
                                if("1".equals(creatorRewards)){

                                    // double getCount = Double.parseDouble(contestTypeNine);
                                    String getTotalCount = userLimit;
                                    int totalJoinedCount = Integer.parseInt(getTotalCount);

                                    int unqieCount = Integer.parseInt(uniquejoinedCount);


//                                    if(unqieCount>=totalJoinedCount){
//                                        showErrorMessage("Prediction Completed, Join another Giveaway");
//                                    }else{

                                        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                        String languageName = sharedLanguage.getString("languageName", "");
                                        String languageID = sharedLanguage.getString("languagePosition", "");

                                        List<String> list = Arrays.asList(language.split(","));
                                        List<String> idsToCheck = Arrays.asList(languageID.split(","));
                                        for (String id : idsToCheck) {
                                            if (list.contains(id)) {

                                                String otp = binding.editOtpView2.getOtp(); // always current
                                                if (otp == null || otp.length() != 4) {
                                                    binding.otpError.setVisibility(View.VISIBLE);
                                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                                    binding.progressLoading.setVisibility(View.GONE);
                                                } else {
                                                    String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                    File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                    File pdfFile = new File(downloadsDir, checkPdf);

                                                    if (pdfFile.exists()) {
                                                        binding.btnPrediction.setVisibility(View.GONE);
                                                        binding.progressLoading.setVisibility(View.VISIBLE);
                                                        callpredictionCode(getOTP);
                                                    } else {


                                                        binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                        pdfOpen = true;

                                                    }


                                                }

                                            } else {
                                                Map<String, String> languageMap = new HashMap<>();
                                                languageMap.put("1", "Hindi");
                                                languageMap.put("2", "English");
                                                languageMap.put("3", "Bengali");
                                                languageMap.put("4", "Tamil");
                                                languageMap.put("5", "Telugu");
                                                languageMap.put("6", "Marathi");
                                                languageMap.put("7", "Gujarati");
                                                languageMap.put("8", "Kannada");
                                                languageMap.put("9", "Malayalam");
                                                languageMap.put("10", "Punjabi");
                                                languageMap.put("11", "Assamese");
                                                languageMap.put("12", "Manipuri");


                                                String[] codes = language.split(",");
                                                List<String> matchedLanguages = new ArrayList<>();

                                                for (String code : codes) {
                                                    code = code.trim();
                                                    if (languageMap.containsKey(code)) {
                                                        matchedLanguages.add(languageMap.get(code));
                                                    }
                                                }

                                                if (!matchedLanguages.isEmpty()) {
                                                    String message = String.join(" , ", matchedLanguages);
                                                    showErrorMessage("This giveaway is only available for " + message + " language users");
                                                } else {
                                                    showErrorMessage("You can't participate in this prediction");
                                                }


                                            }

                                        }


                                  //  }


                                } else{

                                    binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                                }

                            }

                        }else{

                            if(isFirstTime.equals("1")){

                                // double getCount = Double.parseDouble(contestTypeNine);
                                String getTotalCount = userLimit;
                                int totalJoinedCount = Integer.parseInt(getTotalCount);

                                int unqieCount = Integer.parseInt(uniquejoinedCount);


//                                if(unqieCount>=totalJoinedCount){
//                                    showErrorMessage("Prediction Completed, Join another Giveaway");
//                                }else{

                                    SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                    String languageName = sharedLanguage.getString("languageName", "");
                                    String languageID = sharedLanguage.getString("languagePosition", "");

                                    List<String> list = Arrays.asList(language.split(","));
                                    List<String> idsToCheck = Arrays.asList(languageID.split(","));
                                    for (String id : idsToCheck) {
                                        if (list.contains(id)) {

                                            String otp = binding.editOtpView2.getOtp(); // always current
                                            if (otp == null || otp.length() != 4) {
                                                binding.otpError.setVisibility(View.VISIBLE);
                                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                                binding.progressLoading.setVisibility(View.GONE);
                                            } else {
                                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                File pdfFile = new File(downloadsDir, checkPdf);

                                                if (pdfFile.exists()) {
                                                    binding.btnPrediction.setVisibility(View.GONE);
                                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                                    callpredictionCode(getOTP);
                                                } else {


                                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                    pdfOpen = true;

                                                }


                                            }

                                        } else {
                                            Map<String, String> languageMap = new HashMap<>();
                                            languageMap.put("1", "Hindi");
                                            languageMap.put("2", "English");
                                            languageMap.put("3", "Bengali");
                                            languageMap.put("4", "Tamil");
                                            languageMap.put("5", "Telugu");
                                            languageMap.put("6", "Marathi");
                                            languageMap.put("7", "Gujarati");
                                            languageMap.put("8", "Kannada");
                                            languageMap.put("9", "Malayalam");
                                            languageMap.put("10", "Punjabi");
                                            languageMap.put("11", "Assamese");
                                            languageMap.put("12", "Manipuri");


                                            String[] codes = language.split(",");
                                            List<String> matchedLanguages = new ArrayList<>();

                                            for (String code : codes) {
                                                code = code.trim();
                                                if (languageMap.containsKey(code)) {
                                                    matchedLanguages.add(languageMap.get(code));
                                                }
                                            }

                                            if (!matchedLanguages.isEmpty()) {
                                                String message = String.join(" , ", matchedLanguages);
                                                showErrorMessage("This giveaway is only available for " + message + " language users");
                                            } else {
                                                showErrorMessage("You can't participate in this prediction");
                                            }


                                        }

                                    }


                               // }


                            }else{
                                if("1".equals(creatorRewards)){

                                    // double getCount = Double.parseDouble(contestTypeNine);
                                    String getTotalCount = userLimit;
                                    int totalJoinedCount = Integer.parseInt(getTotalCount);

                                    int unqieCount = Integer.parseInt(uniquejoinedCount);


//                                    if(unqieCount>=totalJoinedCount){
//                                        showErrorMessage("Prediction Completed, Join another Giveaway");
//                                    }else{

                                        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                        String languageName = sharedLanguage.getString("languageName", "");
                                        String languageID = sharedLanguage.getString("languagePosition", "");

                                        List<String> list = Arrays.asList(language.split(","));
                                        List<String> idsToCheck = Arrays.asList(languageID.split(","));
                                        for (String id : idsToCheck) {
                                            if (list.contains(id)) {

                                                String otp = binding.editOtpView2.getOtp(); // always current
                                                if (otp == null || otp.length() != 4) {
                                                    binding.otpError.setVisibility(View.VISIBLE);
                                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                                    binding.progressLoading.setVisibility(View.GONE);
                                                } else {
                                                    String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                    File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                    File pdfFile = new File(downloadsDir, checkPdf);

                                                    if (pdfFile.exists()) {
                                                        binding.btnPrediction.setVisibility(View.GONE);
                                                        binding.progressLoading.setVisibility(View.VISIBLE);
                                                        callpredictionCode(getOTP);
                                                    } else {


                                                        binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                        pdfOpen = true;

                                                    }


                                                }

                                            } else {
                                                Map<String, String> languageMap = new HashMap<>();
                                                languageMap.put("1", "Hindi");
                                                languageMap.put("2", "English");
                                                languageMap.put("3", "Bengali");
                                                languageMap.put("4", "Tamil");
                                                languageMap.put("5", "Telugu");
                                                languageMap.put("6", "Marathi");
                                                languageMap.put("7", "Gujarati");
                                                languageMap.put("8", "Kannada");
                                                languageMap.put("9", "Malayalam");
                                                languageMap.put("10", "Punjabi");
                                                languageMap.put("11", "Assamese");
                                                languageMap.put("12", "Manipuri");


                                                String[] codes = language.split(",");
                                                List<String> matchedLanguages = new ArrayList<>();

                                                for (String code : codes) {
                                                    code = code.trim();
                                                    if (languageMap.containsKey(code)) {
                                                        matchedLanguages.add(languageMap.get(code));
                                                    }
                                                }

                                                if (!matchedLanguages.isEmpty()) {
                                                    String message = String.join(" , ", matchedLanguages);
                                                    showErrorMessage("This giveaway is only available for " + message + " language users");
                                                } else {
                                                    showErrorMessage("You can't participate in this prediction");
                                                }


                                            }

                                        }


                                   // }


                                } else{

                                    binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);
                                }
                            }
                        }






                    }else if(winInviter.equals("3")) {

                        //  double getCount = Double.parseDouble(contestTypeNine);
                        String getTotalCount = userLimit;
                        int totalJoinedCount = Integer.parseInt(getTotalCount);

                        int unqieCount = Integer.parseInt(uniquejoinedCount);


                        if(unqieCount>=totalJoinedCount){
                            showErrorMessage("Prediction Completed, Join another Giveaway");
                        }else {

                            SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                            String languageName = sharedLanguage.getString("languageName", "");
                            String languageID = sharedLanguage.getString("languagePosition", "");

                            List<String> list = Arrays.asList(language.split(","));

                            List<String> idsToCheck = Arrays.asList(languageID.split(","));
                            for (String id : idsToCheck) {
                                if (list.contains(id)) {

                                    String otp = binding.editOtpView.getOtp(); // always current
                                    if (otp == null || otp.length() != 5) {
                                        binding.otpError.setVisibility(View.VISIBLE);
                                        binding.btnPrediction.setVisibility(View.VISIBLE);
                                        binding.progressLoading.setVisibility(View.GONE);
                                    } else {
                                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                        File pdfFile = new File(downloadsDir, checkPdf);

                                        if (pdfFile.exists()) {
                                            binding.btnPrediction.setVisibility(View.GONE);
                                            binding.progressLoading.setVisibility(View.VISIBLE);
                                            callpredictionCode(getOTP);
                                        } else {


                                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                            pdfOpen = true;

                                        }


                                    }

                                    // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                } else {


                                    Map<String, String> languageMap = new HashMap<>();
                                    languageMap.put("1", "Hindi");
                                    languageMap.put("2", "English");
                                    languageMap.put("3", "Bengali");
                                    languageMap.put("4", "Tamil");
                                    languageMap.put("5", "Telugu");
                                    languageMap.put("6", "Marathi");
                                    languageMap.put("7", "Gujarati");
                                    languageMap.put("8", "Kannada");
                                    languageMap.put("9", "Malayalam");
                                    languageMap.put("10", "Punjabi");
                                    languageMap.put("11", "Assamese");
                                    languageMap.put("12", "Manipuri");


                                    String[] codes = language.split(",");
                                    List<String> matchedLanguages = new ArrayList<>();

                                    for (String code : codes) {
                                        code = code.trim();
                                        if (languageMap.containsKey(code)) {
                                            matchedLanguages.add(languageMap.get(code));
                                        }
                                    }

                                    if (!matchedLanguages.isEmpty()) {
                                        String message = String.join(" , ", matchedLanguages);
                                        showErrorMessage("This giveaway is only available for " + message + " language users");
                                    } else {
                                        showErrorMessage("You can't participate in this prediction");
                                    }


                                }

                            }

                        }



                    }else if(winInviter.equals("4")){

                        String otp = binding.editOtpView.getOtp(); // always current
                        if (otp == null || otp.length() != 5) {
                            binding.otpError.setVisibility(View.VISIBLE);
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{
                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                            File pdfFile = new File(downloadsDir, checkPdf);

                            if (pdfFile.exists()) {
                                binding.btnPrediction.setVisibility(View.GONE);
                                binding.progressLoading.setVisibility(View.VISIBLE);
                                callpredictionCode(getOTP);
                            }else{


                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                pdfOpen = true;

                            }


                        }


                    }else{

                        String otp = binding.editOtpView3.getOtp(); // always current
                        if (otp == null || otp.length() != 2) {
                            binding.otpError.setVisibility(View.VISIBLE);
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{
                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                            File pdfFile = new File(downloadsDir, checkPdf);

                            if (pdfFile.exists()) {
                                binding.btnPrediction.setVisibility(View.GONE);
                                binding.progressLoading.setVisibility(View.VISIBLE);
                                callpredictionCode(getOTP);
                            }else{


                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                pdfOpen = true;

                            }


                        }

                    }

                }else if(giveawayType.equals("18")){

                    if(saveduserID.equals(createdbyID)){
                        showErrorMessage("You can't join on your own giveaway");
                        return;
                    }

                    //18 TYPE END

                    if("1".equals(qrClicked)){

                        todayDate = getTodayDate();


                        if(channelType.equals("1")){

                            // double getCount = Double.parseDouble(contestTypeNine);
                            String getTotalCount = userLimit;
                            int totalJoinedCount = Integer.parseInt(getTotalCount);

                            int unqieCount = Integer.parseInt(uniquejoinedCount);



//                            if(unqieCount>=totalJoinedCount){
//                                showErrorMessage("Prediction Completed, Join another Giveaway");
//                            }else {

                            SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                            String languageName = sharedLanguage.getString("languageName", "");
                            String languageID = sharedLanguage.getString("languagePosition", "");


                            boolean isMatch = false;

                            for (String v1 : language.split(",")) {
                                for (String v2 : languageID.split(",")) {
                                    if (v1.equals(v2)) {
                                        isMatch = true;
                                        break;
                                    }
                                }
                            }
                            //if (isMatch == true) {

                            String otp = binding.editOtpView2.getOtp(); // always current
                            if (otp == null || otp.length() != 4) {
                                binding.otpError.setVisibility(View.VISIBLE);
                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                binding.progressLoading.setVisibility(View.GONE);
                            } else {
                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                File pdfFile = new File(downloadsDir, checkPdf);

                                if (pdfFile.exists()) {
                                    binding.btnPrediction.setVisibility(View.GONE);
                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                    callpredictionCode(getOTP);
                                } else {


                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                    pdfOpen = true;

                                }


                            }

                            // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

//                            } else {
//
//
//                                Map<String, String> languageMap = new HashMap<>();
//                                languageMap.put("1", "Hindi");
//                                languageMap.put("2", "English");
//                                languageMap.put("3", "Bengali");
//                                languageMap.put("4", "Tamil");
//                                languageMap.put("5", "Telugu");
//                                languageMap.put("6", "Marathi");
//                                languageMap.put("7", "Gujarati");
//                                languageMap.put("8", "Kannada");
//                                languageMap.put("9", "Malayalam");
//                                languageMap.put("10", "Punjabi");
//                                languageMap.put("11", "Assamese");
//                                languageMap.put("12", "Manipuri");
//
//
//                                String[] codes = language.split(",");
//                                List<String> matchedLanguages = new ArrayList<>();
//
//                                for (String code : codes) {
//                                    code = code.trim();
//                                    if (languageMap.containsKey(code)) {
//                                        matchedLanguages.add(languageMap.get(code));
//                                    }
//                                }
//
//                                if (!matchedLanguages.isEmpty()) {
//                                    String message = String.join(" , ", matchedLanguages);
//                                    showErrorMessage("This giveaway is only available for " + message + " language users");
//                                } else {
//                                    showErrorMessage("You can't participate in this prediction");
//                                }
//
//                            }


                            // }

                        }else if(channelType.equals("2")){

                            // double getCount = Double.parseDouble(contestTypeNine);
                            String getTotalCount = userLimit;
                            int totalJoinedCount = Integer.parseInt(getTotalCount);

                            int unqieCount = Integer.parseInt(joinedCountSpcl);

//
//                            if(unqieCount>=totalJoinedCount){
//                                showErrorMessage("Prediction Completed, Join another Giveaway");
//                            }else{

                            SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                            String languageName = sharedLanguage.getString("languageName", "");
                            String languageID = sharedLanguage.getString("languagePosition", "");

                            List<String> list = Arrays.asList(language.split(","));
                            List<String> idsToCheck = Arrays.asList(languageID.split(","));
                            for (String id : idsToCheck) {
//                                if (list.contains(id)) {

                                String otp = binding.editOtpView2.getOtp(); // always current
                                if (otp == null || otp.length() != 4) {
                                    binding.otpError.setVisibility(View.VISIBLE);
                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                    binding.progressLoading.setVisibility(View.GONE);
                                } else {
                                    String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                    File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                    File pdfFile = new File(downloadsDir, checkPdf);

                                    if (pdfFile.exists()) {
                                        binding.btnPrediction.setVisibility(View.GONE);
                                        binding.progressLoading.setVisibility(View.VISIBLE);
                                        callpredictionCode(getOTP);
                                    } else {


                                        binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                        pdfOpen = true;

                                    }


                                }

//                                } else {
//                                    Map<String, String> languageMap = new HashMap<>();
//                                    languageMap.put("1", "Hindi");
//                                    languageMap.put("2", "English");
//                                    languageMap.put("3", "Bengali");
//                                    languageMap.put("4", "Tamil");
//                                    languageMap.put("5", "Telugu");
//                                    languageMap.put("6", "Marathi");
//                                    languageMap.put("7", "Gujarati");
//                                    languageMap.put("8", "Kannada");
//                                    languageMap.put("9", "Malayalam");
//                                    languageMap.put("10", "Punjabi");
//                                    languageMap.put("11", "Assamese");
//                                    languageMap.put("12", "Manipuri");
//
//
//                                    String[] codes = language.split(",");
//                                    List<String> matchedLanguages = new ArrayList<>();
//
//                                    for (String code : codes) {
//                                        code = code.trim();
//                                        if (languageMap.containsKey(code)) {
//                                            matchedLanguages.add(languageMap.get(code));
//                                        }
//                                    }
//
//                                    if (!matchedLanguages.isEmpty()) {
//                                        String message = String.join(" , ", matchedLanguages);
//                                        showErrorMessage("This giveaway is only available for " + message + " language users");
//                                    } else {
//                                        showErrorMessage("You can't participate in this prediction");
//                                    }
//
//
//                                }

                            }


                            //  }




                        }else if(winInviter.equals("3")) {

                            //  double getCount = Double.parseDouble(contestTypeNine);
                            String getTotalCount = userLimit;
                            int totalJoinedCount = Integer.parseInt(getTotalCount);

                            int unqieCount = Integer.parseInt(uniquejoinedCount);


                            if(unqieCount>=totalJoinedCount){
                                showErrorMessage("Prediction Completed, Join another Giveaway");
                            }else {

                                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                String languageName = sharedLanguage.getString("languageName", "");
                                String languageID = sharedLanguage.getString("languagePosition", "");

                                List<String> list = Arrays.asList(language.split(","));

                                List<String> idsToCheck = Arrays.asList(languageID.split(","));
                                for (String id : idsToCheck) {
                                    if (list.contains(id)) {

                                        String otp = binding.editOtpView.getOtp(); // always current
                                        if (otp == null || otp.length() != 5) {
                                            binding.otpError.setVisibility(View.VISIBLE);
                                            binding.btnPrediction.setVisibility(View.VISIBLE);
                                            binding.progressLoading.setVisibility(View.GONE);
                                        } else {
                                            String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                            File pdfFile = new File(downloadsDir, checkPdf);

                                            if (pdfFile.exists()) {
                                                binding.btnPrediction.setVisibility(View.GONE);
                                                binding.progressLoading.setVisibility(View.VISIBLE);
                                                callpredictionCode(getOTP);
                                            } else {


                                                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                pdfOpen = true;

                                            }


                                        }

                                        // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                    } else {


                                        Map<String, String> languageMap = new HashMap<>();
                                        languageMap.put("1", "Hindi");
                                        languageMap.put("2", "English");
                                        languageMap.put("3", "Bengali");
                                        languageMap.put("4", "Tamil");
                                        languageMap.put("5", "Telugu");
                                        languageMap.put("6", "Marathi");
                                        languageMap.put("7", "Gujarati");
                                        languageMap.put("8", "Kannada");
                                        languageMap.put("9", "Malayalam");
                                        languageMap.put("10", "Punjabi");
                                        languageMap.put("11", "Assamese");
                                        languageMap.put("12", "Manipuri");


                                        String[] codes = language.split(",");
                                        List<String> matchedLanguages = new ArrayList<>();

                                        for (String code : codes) {
                                            code = code.trim();
                                            if (languageMap.containsKey(code)) {
                                                matchedLanguages.add(languageMap.get(code));
                                            }
                                        }

                                        if (!matchedLanguages.isEmpty()) {
                                            String message = String.join(" , ", matchedLanguages);
                                            showErrorMessage("This giveaway is only available for " + message + " language users");
                                        } else {
                                            showErrorMessage("You can't participate in this prediction");
                                        }


                                    }

                                }

                            }



                        }else if(winInviter.equals("4")){

                            String otp = binding.editOtpView.getOtp(); // always current
                            if (otp == null || otp.length() != 5) {
                                binding.otpError.setVisibility(View.VISIBLE);
                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                binding.progressLoading.setVisibility(View.GONE);
                            }else{
                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                File pdfFile = new File(downloadsDir, checkPdf);

                                if (pdfFile.exists()) {
                                    binding.btnPrediction.setVisibility(View.GONE);
                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                    callpredictionCode(getOTP);
                                }else{


                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                    pdfOpen = true;

                                }


                            }


                        }else{

                            String otp = binding.editOtpView3.getOtp(); // always current
                            if (otp == null || otp.length() != 2) {
                                binding.otpError.setVisibility(View.VISIBLE);
                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                binding.progressLoading.setVisibility(View.GONE);
                            }else{
                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                File pdfFile = new File(downloadsDir, checkPdf);

                                if (pdfFile.exists()) {
                                    binding.btnPrediction.setVisibility(View.GONE);
                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                    callpredictionCode(getOTP);
                                }else{


                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                    pdfOpen = true;

                                }


                            }

                        }



                    }else{
                        prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);

                        String lastDate = prefs.getString("last_click_date", "");
                         todayDate = getTodayDate();

                        if (todayDate.equals(lastDate)) {
                            // Already clicked today
//                            new AlertDialog.Builder(DetailActivity.this)
//                                    .setTitle("Scan QR to Join")
//                                    .setMessage("Join only by scanning QR code at shop (or) via giveaway link")
//
//                                    // .setMessage("Only "+joinedCountSpcl+" out of "+contestTypeNine+" participants (50%) can join via the link. To participate in this giveaway, visit the shop and scan the QR code!")
//                                    .setPositiveButton("Scan Now", (dialog, which) -> {
//                                        Intent intent = new Intent(getApplicationContext(), QRScannerActivity.class);
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                        startActivity(intent);
//                                        finish();
//                                    })
//                                    .setNegativeButton("Cancel", (dialog, which) -> {
//                                        // Cancel clicked
//                                        dialog.dismiss();
//                                    })
//                                    .show();
                            binding.alertscanqr.alertScannow.setVisibility(View.VISIBLE);
                         } else {
                            todayDate = getTodayDate();
                            // Allow click
                            if(channelType.equals("1")){

                                // double getCount = Double.parseDouble(contestTypeNine);
                                String getTotalCount = userLimit;
                                int totalJoinedCount = Integer.parseInt(getTotalCount);

                                int unqieCount = Integer.parseInt(uniquejoinedCount);



//                            if(unqieCount>=totalJoinedCount){
//                                showErrorMessage("Prediction Completed, Join another Giveaway");
//                            }else {

                                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                String languageName = sharedLanguage.getString("languageName", "");
                                String languageID = sharedLanguage.getString("languagePosition", "");


                                boolean isMatch = false;

                                for (String v1 : language.split(",")) {
                                    for (String v2 : languageID.split(",")) {
                                        if (v1.equals(v2)) {
                                            isMatch = true;
                                            break;
                                        }
                                    }
                                }
                                //if (isMatch == true) {

                                String otp = binding.editOtpView2.getOtp(); // always current
                                if (otp == null || otp.length() != 4) {
                                    binding.otpError.setVisibility(View.VISIBLE);
                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                    binding.progressLoading.setVisibility(View.GONE);
                                } else {
                                    String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                    File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                    File pdfFile = new File(downloadsDir, checkPdf);

                                    if (pdfFile.exists()) {
                                        binding.btnPrediction.setVisibility(View.GONE);
                                        binding.progressLoading.setVisibility(View.VISIBLE);
                                        callpredictionCode(getOTP);
                                    } else {


                                        binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                        pdfOpen = true;

                                    }


                                }

                                // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

//                            } else {
//
//
//                                Map<String, String> languageMap = new HashMap<>();
//                                languageMap.put("1", "Hindi");
//                                languageMap.put("2", "English");
//                                languageMap.put("3", "Bengali");
//                                languageMap.put("4", "Tamil");
//                                languageMap.put("5", "Telugu");
//                                languageMap.put("6", "Marathi");
//                                languageMap.put("7", "Gujarati");
//                                languageMap.put("8", "Kannada");
//                                languageMap.put("9", "Malayalam");
//                                languageMap.put("10", "Punjabi");
//                                languageMap.put("11", "Assamese");
//                                languageMap.put("12", "Manipuri");
//
//
//                                String[] codes = language.split(",");
//                                List<String> matchedLanguages = new ArrayList<>();
//
//                                for (String code : codes) {
//                                    code = code.trim();
//                                    if (languageMap.containsKey(code)) {
//                                        matchedLanguages.add(languageMap.get(code));
//                                    }
//                                }
//
//                                if (!matchedLanguages.isEmpty()) {
//                                    String message = String.join(" , ", matchedLanguages);
//                                    showErrorMessage("This giveaway is only available for " + message + " language users");
//                                } else {
//                                    showErrorMessage("You can't participate in this prediction");
//                                }
//
//                            }


                                // }

                            }else if(channelType.equals("2")){

                                // double getCount = Double.parseDouble(contestTypeNine);
                                String getTotalCount = userLimit;
                                int totalJoinedCount = Integer.parseInt(getTotalCount);

                                int unqieCount = Integer.parseInt(joinedCountSpcl);

//
//                            if(unqieCount>=totalJoinedCount){
//                                showErrorMessage("Prediction Completed, Join another Giveaway");
//                            }else{

                                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                String languageName = sharedLanguage.getString("languageName", "");
                                String languageID = sharedLanguage.getString("languagePosition", "");

                                List<String> list = Arrays.asList(language.split(","));
                                List<String> idsToCheck = Arrays.asList(languageID.split(","));
                                for (String id : idsToCheck) {
//                                if (list.contains(id)) {

                                    String otp = binding.editOtpView2.getOtp(); // always current
                                    if (otp == null || otp.length() != 4) {
                                        binding.otpError.setVisibility(View.VISIBLE);
                                        binding.btnPrediction.setVisibility(View.VISIBLE);
                                        binding.progressLoading.setVisibility(View.GONE);
                                    } else {
                                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                        File pdfFile = new File(downloadsDir, checkPdf);

                                        if (pdfFile.exists()) {
                                            binding.btnPrediction.setVisibility(View.GONE);
                                            binding.progressLoading.setVisibility(View.VISIBLE);
                                            callpredictionCode(getOTP);
                                        } else {


                                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                            pdfOpen = true;

                                        }


                                    }

//                                } else {
//                                    Map<String, String> languageMap = new HashMap<>();
//                                    languageMap.put("1", "Hindi");
//                                    languageMap.put("2", "English");
//                                    languageMap.put("3", "Bengali");
//                                    languageMap.put("4", "Tamil");
//                                    languageMap.put("5", "Telugu");
//                                    languageMap.put("6", "Marathi");
//                                    languageMap.put("7", "Gujarati");
//                                    languageMap.put("8", "Kannada");
//                                    languageMap.put("9", "Malayalam");
//                                    languageMap.put("10", "Punjabi");
//                                    languageMap.put("11", "Assamese");
//                                    languageMap.put("12", "Manipuri");
//
//
//                                    String[] codes = language.split(",");
//                                    List<String> matchedLanguages = new ArrayList<>();
//
//                                    for (String code : codes) {
//                                        code = code.trim();
//                                        if (languageMap.containsKey(code)) {
//                                            matchedLanguages.add(languageMap.get(code));
//                                        }
//                                    }
//
//                                    if (!matchedLanguages.isEmpty()) {
//                                        String message = String.join(" , ", matchedLanguages);
//                                        showErrorMessage("This giveaway is only available for " + message + " language users");
//                                    } else {
//                                        showErrorMessage("You can't participate in this prediction");
//                                    }
//
//
//                                }

                                }


                                //  }




                            }else if(winInviter.equals("3")) {

                                //  double getCount = Double.parseDouble(contestTypeNine);
                                String getTotalCount = userLimit;
                                int totalJoinedCount = Integer.parseInt(getTotalCount);

                                int unqieCount = Integer.parseInt(uniquejoinedCount);


                                if(unqieCount>=totalJoinedCount){
                                    showErrorMessage("Prediction Completed, Join another Giveaway");
                                }else {

                                    SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                                    String languageName = sharedLanguage.getString("languageName", "");
                                    String languageID = sharedLanguage.getString("languagePosition", "");

                                    List<String> list = Arrays.asList(language.split(","));

                                    List<String> idsToCheck = Arrays.asList(languageID.split(","));
                                    for (String id : idsToCheck) {
                                        if (list.contains(id)) {

                                            String otp = binding.editOtpView.getOtp(); // always current
                                            if (otp == null || otp.length() != 5) {
                                                binding.otpError.setVisibility(View.VISIBLE);
                                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                                binding.progressLoading.setVisibility(View.GONE);
                                            } else {
                                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                File pdfFile = new File(downloadsDir, checkPdf);

                                                if (pdfFile.exists()) {
                                                    binding.btnPrediction.setVisibility(View.GONE);
                                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                                    callpredictionCode(getOTP);
                                                } else {


                                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                                    pdfOpen = true;

                                                }


                                            }

                                            // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

                                        } else {


                                            Map<String, String> languageMap = new HashMap<>();
                                            languageMap.put("1", "Hindi");
                                            languageMap.put("2", "English");
                                            languageMap.put("3", "Bengali");
                                            languageMap.put("4", "Tamil");
                                            languageMap.put("5", "Telugu");
                                            languageMap.put("6", "Marathi");
                                            languageMap.put("7", "Gujarati");
                                            languageMap.put("8", "Kannada");
                                            languageMap.put("9", "Malayalam");
                                            languageMap.put("10", "Punjabi");
                                            languageMap.put("11", "Assamese");
                                            languageMap.put("12", "Manipuri");


                                            String[] codes = language.split(",");
                                            List<String> matchedLanguages = new ArrayList<>();

                                            for (String code : codes) {
                                                code = code.trim();
                                                if (languageMap.containsKey(code)) {
                                                    matchedLanguages.add(languageMap.get(code));
                                                }
                                            }

                                            if (!matchedLanguages.isEmpty()) {
                                                String message = String.join(" , ", matchedLanguages);
                                                showErrorMessage("This giveaway is only available for " + message + " language users");
                                            } else {
                                                showErrorMessage("You can't participate in this prediction");
                                            }


                                        }

                                    }

                                }



                            }else if(winInviter.equals("4")){

                                String otp = binding.editOtpView.getOtp(); // always current
                                if (otp == null || otp.length() != 5) {
                                    binding.otpError.setVisibility(View.VISIBLE);
                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                    binding.progressLoading.setVisibility(View.GONE);
                                }else{
                                    String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                    File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                    File pdfFile = new File(downloadsDir, checkPdf);

                                    if (pdfFile.exists()) {
                                        binding.btnPrediction.setVisibility(View.GONE);
                                        binding.progressLoading.setVisibility(View.VISIBLE);
                                        callpredictionCode(getOTP);
                                    }else{


                                        binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                        pdfOpen = true;

                                    }


                                }


                            }else{

                                String otp = binding.editOtpView3.getOtp(); // always current
                                if (otp == null || otp.length() != 2) {
                                    binding.otpError.setVisibility(View.VISIBLE);
                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                    binding.progressLoading.setVisibility(View.GONE);
                                }else{
                                    String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                    File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                    File pdfFile = new File(downloadsDir, checkPdf);

                                    if (pdfFile.exists()) {
                                        binding.btnPrediction.setVisibility(View.GONE);
                                        binding.progressLoading.setVisibility(View.VISIBLE);
                                        callpredictionCode(getOTP);
                                    }else{


                                        binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                        pdfOpen = true;

                                    }


                                }

                            }



                        }


                    }




                    //18 TYPE END

                }else if(giveawayType.equals("20")){

                    if(saveduserID.equals(createdbyID)){
                        showErrorMessage("You can't join on your own giveaway");
                        return;
                    }

                        if("1".equals(creatorRewards)){


                            //20TYPE END

                            // double getCount = Double.parseDouble(contestTypeNine);
                            String getTotalCount = userLimit;

                            SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                            String languageName = sharedLanguage.getString("languageName", "");
                            String languageID = sharedLanguage.getString("languagePosition", "");


                            boolean isMatch = false;

                            for (String v1 : language.split(",")) {
                                for (String v2 : languageID.split(",")) {
                                    if (v1.equals(v2)) {
                                        isMatch = true;
                                        break;
                                    }
                                }
                            }
                            //if (isMatch == true) {

                            String otp = binding.editOtpView2.getOtp(); // always current
                            if (otp == null || otp.length() != 4) {
                                binding.otpError.setVisibility(View.VISIBLE);
                                binding.btnPrediction.setVisibility(View.VISIBLE);
                                binding.progressLoading.setVisibility(View.GONE);
                            } else {
                                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                File pdfFile = new File(downloadsDir, checkPdf);

                                if (pdfFile.exists()) {
                                    binding.btnPrediction.setVisibility(View.GONE);
                                    binding.progressLoading.setVisibility(View.VISIBLE);
                                    callpredictionCode(getOTP);
                                } else {

                                    if("1".equals(qrClickedShop)){
                                        binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                        pdfOpen = true;
                                    }else{
                                        checkJoinCountQR();
                                    }



                                }


                            }

                            //20 TYPE END
                        }else{

                            binding.alertcreatorInfo.creatorLayout.setVisibility(View.VISIBLE);

                        }








                }else{

                    String otp = binding.editOtpView.getOtp(); // always current
                    if (otp == null || otp.length() != 5) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    }else{

                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                        File pdfFile = new File(downloadsDir, checkPdf);

                        if (pdfFile.exists()) {

                            binding.btnPrediction.setVisibility(View.GONE);
                            binding.progressLoading.setVisibility(View.VISIBLE);
                            callpredictionCode(getOTP);

                        }else{


                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                            pdfOpen = true;

                        }


                    }
                }







            }
        });


        binding.alertsuccess.alertPredictionClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.clickAll.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.themeblack));
                binding.txtClickAll.setTextColor(Color.WHITE);

                binding.clickOwn.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.tooglebtn));
                binding.txtClickOwn.setTextColor(Color.parseColor("#222936"));

                binding.recyclerViewLeaderboard.setVisibility(View.VISIBLE);
                binding.recyclerViewLeaderboardown.setVisibility(View.GONE);

                binding.alertsuccess.alertPrediction.setVisibility(View.GONE);
                loadparticipantAll(giveawayId,saveduserID,0);
                loadparticipantOwn(giveawayId,saveduserID,0,"0");
                loadparticipantOverAll(giveawayId,saveduserID,0);
                binding.progressCircular.setVisibility(View.VISIBLE);
                getOTP = "";
            }
        });

        binding.alertsuccess.claimClick2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.alertsuccess.alertPrediction.setVisibility(View.GONE);
                // inside onClick(...)
                Intent intent = new Intent(DetailActivity.this, MainActivity.class);
                intent.putExtra(MainActivity.EXTRA_NAV, R.id.nav_reward);
// safe flags so we reuse existing MainActivity if present
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);

//
                finish();

            }
        });





        binding.pdfDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                downloadPdf(giveawayPdf);
            }
        });


        binding.alertfrnd.alertReferalrequireClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                referralShare();

            }
        });

        binding.alertfrnd.alertReferalrequireClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertfrnd.alertReferalrequire.setVisibility(View.GONE);

            }
        });


        //APP INSTALL

        binding.alertinstall.alertAppinstallClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertinstall.alertAppinstall.setVisibility(View.GONE);
                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);
            }
        });

        binding.alertinstall.alertAppinstallBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                CallAppInstall();


            }
        });


        //INSTA

        binding.alertinsta.alertInstaClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertinsta.alertInsta.setVisibility(View.GONE);
                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);

                SharedPreferences sharedinstaTri = getSharedPreferences("insta"+giveawayId, Context.MODE_PRIVATE);
                SharedPreferences.Editor editorinstaTri = sharedinstaTri.edit();
                editorinstaTri.putString("trigger", "0");
                editorinstaTri.apply();
            }
        });

        binding.alertinsta.alertInstaBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {



                CallInstagram();




            }
        });

        //  binding.alertinsta.instsharescreen.setPaintFlags(binding.alertinsta.instsharescreen.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.alertinsta.instsharescreen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertinsta.alertInsta.setVisibility(View.GONE);
                binding.alertuploadscreen.alertInstaUpload.setVisibility(View.VISIBLE);
                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);

                SharedPreferences sharedinstaTri = getSharedPreferences("insta"+giveawayId, Context.MODE_PRIVATE);
                SharedPreferences.Editor editorinstaTri = sharedinstaTri.edit();
                editorinstaTri.putString("trigger", "0");
                editorinstaTri.apply();
            }
        });


        //SCREEN UPLOAD

        binding.alertuploadscreen.alertInstaUploadClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertuploadscreen.alertInstaUpload.setVisibility(View.GONE);
                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);
            }
        });


        binding.alertuploadscreen.alertInstaUploadShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                openImagePickerInsta();
                binding.alertuploadscreen.alertInstaUpload.setVisibility(View.GONE);
            }
        });



        //YOUTUBE

        binding.alertyoutube.alertYoutubeClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertyoutube.alertYoutube.setVisibility(View.GONE);
                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);

                SharedPreferences sharedytubeTri = getSharedPreferences("ytube"+giveawayId, Context.MODE_PRIVATE);
                SharedPreferences.Editor editorytubeTri = sharedytubeTri.edit();
                editorytubeTri.putString("trigger", "0");
                editorytubeTri.apply();
            }
        });

        binding.alertyoutube.alertYoutubeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                CallYoutube();




            }
        });

        //  binding.alertyoutube.sharescreen.setPaintFlags(binding.alertyoutube.sharescreen.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.alertyoutube.yousharescreen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertyoutube.alertYoutube.setVisibility(View.GONE);
                binding.alertuploadscreen2.alertInstaUpload.setVisibility(View.VISIBLE);

                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);

                SharedPreferences sharedytubeTri = getSharedPreferences("ytube"+giveawayId, Context.MODE_PRIVATE);
                SharedPreferences.Editor editorytubeTri = sharedytubeTri.edit();
                editorytubeTri.putString("trigger", "0");
                editorytubeTri.apply();
            }
        });


        //SCREEN UPLOAD

        binding.alertuploadscreen2.alertInstaUploadClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertuploadscreen2.alertInstaUpload.setVisibility(View.GONE);
                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);
            }
        });


        binding.alertuploadscreen2.alertInstaUploadShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                openImagePickerYoutube();
                binding.alertuploadscreen2.alertInstaUpload.setVisibility(View.GONE);

            }
        });





        binding.alertwatchads.alertAdsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertwatchads.progressLoading.setVisibility(View.VISIBLE);
                binding.alertwatchads.alertAdsBtn.setVisibility(View.GONE);

                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);



                if(adsChooser.equals("1")){


                    DisplayInterstitialAd();


                }else if(adsChooser.equals("2")){

                    SharedPreferences sharedInterAds = getApplicationContext().getSharedPreferences("intersAdsFail", Context.MODE_PRIVATE);
                    String adsFailure = sharedInterAds.getString("interFail", "");

                    if(adsFailure.equals("1")){
                        callPredictSave();
                        binding.alertwatchads.alertAdslayout.setVisibility(View.GONE);
                        binding.alertwatchads.progressLoading.setVisibility(View.GONE);
                        binding.alertwatchads.alertAdsBtn.setVisibility(View.VISIBLE);
                    }else{

                        if (mInterstitial != null) {


                            mInterstitial.show(DetailActivity.this);


                        }else{
                            callPredictSave();
                        }

                        binding.alertwatchads.alertAdslayout.setVisibility(View.GONE);
                        binding.alertwatchads.progressLoading.setVisibility(View.GONE);
                        binding.alertwatchads.alertAdsBtn.setVisibility(View.VISIBLE);
                    }





                }else{


                    showRewardAd();
                    binding.alertwatchads.alertAdslayout.setVisibility(View.GONE);
                    binding.alertwatchads.progressLoading.setVisibility(View.GONE);
                    binding.alertwatchads.alertAdsBtn.setVisibility(View.VISIBLE);


                }




            }
        });

        binding.alertwatchads.alertAdsreloadClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertwatchads.alertAdslayout.setVisibility(View.GONE);
                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);
            }
        });



        binding.alertads.adClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertads.adLayout.setVisibility(View.GONE);

                callPredictSave();
                binding.editOtpView.setOTP("");
                binding.editOtpView.clearFocus();

                binding.editOtpView2.setOTP("");
                binding.editOtpView2.clearFocus();

                binding.editOtpView3.setOTP("");
                binding.editOtpView3.clearFocus();

                binding.editOtpView4.setOTP("");
                binding.editOtpView4.clearFocus();

                binding.editOtpView5.setOTP("");
                binding.editOtpView5.clearFocus();

                binding.editOtpView6.setOTP("");
                binding.editOtpView6.clearFocus();

                binding.editOtpViewScore1.setOTP("");
                binding.editOtpViewScore1.clearFocus();

                binding.editOtpViewScore2.setOTP("");
                binding.editOtpViewScore2.clearFocus();
                hideKeyboard();

                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);

                binding.alertwatchads.alertAdslayout.setVisibility(View.GONE);
            }
        });




        //RATING FUNCTION

        binding.alertratings.alertRatingcancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertratings.alertRatingplay.setVisibility(View.GONE);
            }
        });

        binding.alertratings.alertRatingstar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callratingFunction();

            }
        });

        binding.alertratings.alertRatingstaredit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callratingFunction();

            }
        });

        binding.alertratings.alertRatingsubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callratingFunction();

            }
        });


        //SHARE FUNCTION

        //SHARE FRAME
        binding.alertshareframe.alertUserlimitClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertshareframe.alertUserLimitLayout.setVisibility(View.GONE);
            }
        });

        binding.alertshareframe.alertShareupload.setPaintFlags(binding.alertshareframe.alertShareupload.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.alertshareframe.alertShareupload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertshareframe.alertUserLimitLayout.setVisibility(View.GONE);
                binding.alertsharestep2.dialogUploadscreen.setVisibility(View.VISIBLE);
            }
        });

        binding.alertshareframe.alertUserlimitShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertshareframe.alertUserLimitLayout.setVisibility(View.GONE);
                binding.alertsharestep1.dialogUploadscreen2.setVisibility(View.VISIBLE);
            }
        });

        binding.alertsharestep1.alertBlurShare2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                referralShare2();
                binding.alertsharestep1.dialogUploadscreen2.setVisibility(View.GONE);
            }
        });


        binding.alertsharestep2.alertBlurShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                openImagePicker();

                binding.alertsharestep2.dialogUploadscreen.setVisibility(View.GONE);
            }
        });




        blurBackground();
        binding.alertsharestep1.alertBlurClose2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertsharestep1.dialogUploadscreen2.setVisibility(View.GONE);
            }
        });

        binding.alertsharestep2.alertBlurClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertsharestep2.dialogUploadscreen.setVisibility(View.GONE);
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

        binding.predictagain.layoutPredictClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.predictagain.layoutPredict.setVisibility(View.GONE);
                finish();
            }
        });



        final Animation zoomIn = AnimationUtils.loadAnimation(this, R.anim.zoom_in);
        final Animation zoomOut = AnimationUtils.loadAnimation(this, R.anim.zoom_out);

        // Optional: give the zoom-in a nice overshoot/bounce feel (works for ObjectAnimator too)
        try {
            zoomIn.setInterpolator(new OvershootInterpolator());
        } catch (Exception ignored) {}


        binding.predictagain.layoutPredictOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(giveawayType.equals("4")){

                    binding.editOtpView2.startAnimation(zoomIn);
                    binding.otpError.startAnimation(zoomIn);
                    // When zoom-in ends, start zoom-out automatically
                    zoomIn.setAnimationListener(new Animation.AnimationListener() {
                        boolean outStarted = false;

                        @Override
                        public void onAnimationStart(Animation animation) { }

                        @Override
                        public void onAnimationEnd(Animation animation) {
                            // Prevents double-calls (safety)
                            if (!outStarted) {
                                outStarted = true;
                                binding.editOtpView2.startAnimation(zoomOut);
                                binding.otpError.startAnimation(zoomOut);
                            }
                        }

                        @Override
                        public void onAnimationRepeat(Animation animation) { }
                    });

                    binding.otpError.setVisibility(View.VISIBLE);
                    binding.otpError.setText("Give it another shot!");

                }else if(giveawayType.equals("5")){

                    binding.editOtpView3.startAnimation(zoomIn);
                    binding.otpError.startAnimation(zoomIn);
                    // When zoom-in ends, start zoom-out automatically
                    zoomIn.setAnimationListener(new Animation.AnimationListener() {
                        boolean outStarted = false;

                        @Override
                        public void onAnimationStart(Animation animation) { }

                        @Override
                        public void onAnimationEnd(Animation animation) {
                            // Prevents double-calls (safety)
                            if (!outStarted) {
                                outStarted = true;
                                binding.editOtpView3.startAnimation(zoomOut);
                                binding.otpError.startAnimation(zoomOut);
                            }
                        }

                        @Override
                        public void onAnimationRepeat(Animation animation) { }
                    });

                    binding.otpError.setVisibility(View.VISIBLE);
                    binding.otpError.setText("Give it another shot!");


                }else if(giveawayType.equals("6")){

                    binding.editOtpView4.startAnimation(zoomIn);
                    binding.otpError.startAnimation(zoomIn);
                    // When zoom-in ends, start zoom-out automatically
                    zoomIn.setAnimationListener(new Animation.AnimationListener() {
                        boolean outStarted = false;

                        @Override
                        public void onAnimationStart(Animation animation) { }

                        @Override
                        public void onAnimationEnd(Animation animation) {
                            // Prevents double-calls (safety)
                            if (!outStarted) {
                                outStarted = true;
                                binding.editOtpView4.startAnimation(zoomOut);
                                binding.otpError.startAnimation(zoomOut);
                            }
                        }

                        @Override
                        public void onAnimationRepeat(Animation animation) { }
                    });

                    binding.otpError.setVisibility(View.VISIBLE);
                    binding.otpError.setText("Give it another shot!");


                }else if(giveawayType.equals("15")){

                    if(channelType.equals("1")){
                        binding.editOtpView2.startAnimation(zoomIn);
                        binding.otpError.startAnimation(zoomIn);
                        // When zoom-in ends, start zoom-out automatically
                        zoomIn.setAnimationListener(new Animation.AnimationListener() {
                            boolean outStarted = false;

                            @Override
                            public void onAnimationStart(Animation animation) { }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                // Prevents double-calls (safety)
                                if (!outStarted) {
                                    outStarted = true;
                                    binding.editOtpView2.startAnimation(zoomOut);
                                    binding.otpError.startAnimation(zoomOut);
                                }
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) { }
                        });

                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.otpError.setText("Give it another shot!");

                    }else  if(channelType.equals("2")){
                        binding.editOtpView2.startAnimation(zoomIn);
                        binding.otpError.startAnimation(zoomIn);
                        // When zoom-in ends, start zoom-out automatically
                        zoomIn.setAnimationListener(new Animation.AnimationListener() {
                            boolean outStarted = false;

                            @Override
                            public void onAnimationStart(Animation animation) { }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                // Prevents double-calls (safety)
                                if (!outStarted) {
                                    outStarted = true;
                                    binding.editOtpView2.startAnimation(zoomOut);
                                    binding.otpError.startAnimation(zoomOut);
                                }
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) { }
                        });

                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.otpError.setText("Give it another shot!");

                    }else{
                        binding.editOtpView3.startAnimation(zoomIn);
                        binding.otpError.startAnimation(zoomIn);
                        // When zoom-in ends, start zoom-out automatically
                        zoomIn.setAnimationListener(new Animation.AnimationListener() {
                            boolean outStarted = false;

                            @Override
                            public void onAnimationStart(Animation animation) { }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                // Prevents double-calls (safety)
                                if (!outStarted) {
                                    outStarted = true;
                                    binding.editOtpView3.startAnimation(zoomOut);
                                    binding.otpError.startAnimation(zoomOut);
                                }
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) { }
                        });

                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.otpError.setText("Give it another shot!");


                    }



                }else if(giveawayType.equals("16")){

                    if(channelType.equals("1")){
                        binding.editOtpView2.startAnimation(zoomIn);
                        binding.otpError.startAnimation(zoomIn);
                        // When zoom-in ends, start zoom-out automatically
                        zoomIn.setAnimationListener(new Animation.AnimationListener() {
                            boolean outStarted = false;

                            @Override
                            public void onAnimationStart(Animation animation) { }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                // Prevents double-calls (safety)
                                if (!outStarted) {
                                    outStarted = true;
                                    binding.editOtpView2.startAnimation(zoomOut);
                                    binding.otpError.startAnimation(zoomOut);
                                }
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) { }
                        });

                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.otpError.setText("Give it another shot!");

                    }else  if(channelType.equals("2")){
                        binding.editOtpView2.startAnimation(zoomIn);
                        binding.otpError.startAnimation(zoomIn);
                        // When zoom-in ends, start zoom-out automatically
                        zoomIn.setAnimationListener(new Animation.AnimationListener() {
                            boolean outStarted = false;

                            @Override
                            public void onAnimationStart(Animation animation) { }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                // Prevents double-calls (safety)
                                if (!outStarted) {
                                    outStarted = true;
                                    binding.editOtpView2.startAnimation(zoomOut);
                                    binding.otpError.startAnimation(zoomOut);
                                }
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) { }
                        });

                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.otpError.setText("Give it another shot!");

                    }else{
                        binding.editOtpView3.startAnimation(zoomIn);
                        binding.otpError.startAnimation(zoomIn);
                        // When zoom-in ends, start zoom-out automatically
                        zoomIn.setAnimationListener(new Animation.AnimationListener() {
                            boolean outStarted = false;

                            @Override
                            public void onAnimationStart(Animation animation) { }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                // Prevents double-calls (safety)
                                if (!outStarted) {
                                    outStarted = true;
                                    binding.editOtpView3.startAnimation(zoomOut);
                                    binding.otpError.startAnimation(zoomOut);
                                }
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) { }
                        });

                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.otpError.setText("Give it another shot!");


                    }



                }else if(giveawayType.equals("17")){

                    if(channelType.equals("1")){
                        binding.editOtpView2.startAnimation(zoomIn);
                        binding.otpError.startAnimation(zoomIn);
                        // When zoom-in ends, start zoom-out automatically
                        zoomIn.setAnimationListener(new Animation.AnimationListener() {
                            boolean outStarted = false;

                            @Override
                            public void onAnimationStart(Animation animation) { }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                // Prevents double-calls (safety)
                                if (!outStarted) {
                                    outStarted = true;
                                    binding.editOtpView2.startAnimation(zoomOut);
                                    binding.otpError.startAnimation(zoomOut);
                                }
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) { }
                        });

                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.otpError.setText("Give it another shot!");

                    }else  if(channelType.equals("2")){
                        binding.editOtpView2.startAnimation(zoomIn);
                        binding.otpError.startAnimation(zoomIn);
                        // When zoom-in ends, start zoom-out automatically
                        zoomIn.setAnimationListener(new Animation.AnimationListener() {
                            boolean outStarted = false;

                            @Override
                            public void onAnimationStart(Animation animation) { }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                // Prevents double-calls (safety)
                                if (!outStarted) {
                                    outStarted = true;
                                    binding.editOtpView2.startAnimation(zoomOut);
                                    binding.otpError.startAnimation(zoomOut);
                                }
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) { }
                        });

                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.otpError.setText("Give it another shot!");

                    }else{
                        binding.editOtpView3.startAnimation(zoomIn);
                        binding.otpError.startAnimation(zoomIn);
                        // When zoom-in ends, start zoom-out automatically
                        zoomIn.setAnimationListener(new Animation.AnimationListener() {
                            boolean outStarted = false;

                            @Override
                            public void onAnimationStart(Animation animation) { }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                // Prevents double-calls (safety)
                                if (!outStarted) {
                                    outStarted = true;
                                    binding.editOtpView3.startAnimation(zoomOut);
                                    binding.otpError.startAnimation(zoomOut);
                                }
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) { }
                        });

                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.otpError.setText("Give it another shot!");


                    }



                }else if(giveawayType.equals("12")){

                    binding.editOtpView6.startAnimation(zoomIn);
                    binding.otpError.startAnimation(zoomIn);
                    // When zoom-in ends, start zoom-out automatically
                    zoomIn.setAnimationListener(new Animation.AnimationListener() {
                        boolean outStarted = false;

                        @Override
                        public void onAnimationStart(Animation animation) { }

                        @Override
                        public void onAnimationEnd(Animation animation) {
                            // Prevents double-calls (safety)
                            if (!outStarted) {
                                outStarted = true;
                                binding.editOtpView6.startAnimation(zoomOut);
                                binding.otpError.startAnimation(zoomOut);
                            }
                        }

                        @Override
                        public void onAnimationRepeat(Animation animation) { }
                    });

                    binding.otpError.setVisibility(View.VISIBLE);
                    binding.otpError.setText("Give it another shot!");


                }else{

                    binding.editOtpView.startAnimation(zoomIn);
                    binding.otpError.startAnimation(zoomIn);
                    // When zoom-in ends, start zoom-out automatically
                    zoomIn.setAnimationListener(new Animation.AnimationListener() {
                        boolean outStarted = false;

                        @Override
                        public void onAnimationStart(Animation animation) { }

                        @Override
                        public void onAnimationEnd(Animation animation) {
                            // Prevents double-calls (safety)
                            if (!outStarted) {
                                outStarted = true;
                                binding.editOtpView.startAnimation(zoomOut);
                                binding.otpError.startAnimation(zoomOut);
                            }
                        }

                        @Override
                        public void onAnimationRepeat(Animation animation) { }
                    });

                    binding.otpError.setVisibility(View.VISIBLE);
                    binding.otpError.setText("Give it another shot!");

                }
                binding.predictagain.layoutPredict.setVisibility(View.GONE);
            }
        });


        if (giveawayHint != null && !giveawayHint.trim().isEmpty()) {
            Animation slideUp = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_in_top_to_bottom);
            binding.layoutHint.startAnimation(slideUp);
            binding.layoutHint.setVisibility(View.VISIBLE);
        } else {
            binding.layoutHint.setVisibility(View.GONE);
        }

        binding.layoutHintClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                CallSplitFunction();



            }
        });

        binding.alertrevealshare.alertRevealShareClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                referralShare2();
                binding.alertrevealshare.alertRevealShare.setVisibility(View.GONE);
                //  pdfOpen = false;
            }
        });

        binding.alertrevealshare.alertRevealShareClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertrevealshare.alertRevealShare.setVisibility(View.GONE);
                // pdfOpen = false;
                CallSplitFunction();
            }
        });

//        binding.alertreveallayout.alertRevealClick.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                binding.alertreveallayout.alertReveal.setVisibility(View.GONE);
//            }
//        });



        binding.imgBackarrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(pdfOpen == true){

                }else{
                    checkJoinCount2();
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

        binding.alertpdfDialog.openfolderBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertpdfDialog.pdfdownloadAlert.setVisibility(View.GONE);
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

        binding.alertXp.alertXpClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                referralShare();
                binding.alertXp.alertXp.setVisibility(View.GONE);
                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);
            }
        });


        binding.alertXp.alertXpClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertXp.alertXp.setVisibility(View.GONE);
                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);
            }
        });




        String htmlText = "The Locked PDF Contains the <font color='#E70505'>Winning Number!</font>";
        binding.alertpdfinfo.pdfinfoTxt.setText(Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY));

        if(giveawayType.equals("15") || giveawayType.equals("16")|| giveawayType.equals("17") || giveawayType.equals("18") || giveawayType.equals("20")){
            binding.alertpdfinfo.pdfinfosubtxt.setText("\uD83C\uDFC6Pre-created Winning Number is securely stored in this PDF\uD83D\uDD11Unlock once completed, with the announced password to verify the result.");

        }else{
            binding.alertpdfinfo.pdfinfosubtxt.setText("\uD83C\uDFC6Pre-created Winning Number is securely stored in this PDF\uD83D\uDD11Unlock it after "+formattedTime+" with the announced password to verify the result.");

        }



//        if(giveawayType.equals("18")){
//            binding.alertpdfinfo.pdfinfosubtxt.setText("\uD83C\uDFC6Pre-created Winning Number is securely stored in this PDF\uD83D\uDD11Unlock once completed, with the announced password to verify the result.");
//
//        }else{
//            binding.alertpdfinfo.pdfinfosubtxt.setText("\uD83C\uDFC6Pre-created Winning Number is securely stored in this PDF\uD83D\uDD11Unlock it after "+formattedTime+" with the announced password to verify the result.");
//
//        }


        //SPONTITLE
        //  binding.btnTxt.setPaintFlags(binding.sponLink.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        binding.sponLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(giveawayType.equals("15")) {

                    if (channelType.equals("1")) {

                        String url = pageLink;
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

                        SharedPreferences sharedytubeTri = getSharedPreferences("ytube"+giveawayId, Context.MODE_PRIVATE);
                        SharedPreferences.Editor editorytubeTri = sharedytubeTri.edit();
                        editorytubeTri.putString("trigger", "");
                        editorytubeTri.apply();

                    }
                    else if (channelType.equals("2")) {
                        String url = pageLink;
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


                        SharedPreferences sharedinstaTri = getSharedPreferences("insta"+giveawayId, Context.MODE_PRIVATE);
                        SharedPreferences.Editor editorinstaTri = sharedinstaTri.edit();
                        editorinstaTri.putString("trigger", "");
                        editorinstaTri.apply();





                    }  else if (channelType.equals("4")) {

                        try {
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(Uri.parse("market://details?id=" + pageLink));
                            startActivity(intent);

                        } catch (Exception e) {
                            // If the Play Store app is not available, open the Play Store website
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=" + pageLink));
                            startActivity(intent);
                        }
                    }
                }else if(giveawayType.equals("16")) {

                    if (channelType.equals("1")) {

                        String url = pageLink;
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

                        SharedPreferences sharedytubeTri = getSharedPreferences("ytube"+giveawayId, Context.MODE_PRIVATE);
                        SharedPreferences.Editor editorytubeTri = sharedytubeTri.edit();
                        editorytubeTri.putString("trigger", "");
                        editorytubeTri.apply();

                    }
                    else if (channelType.equals("2")) {
                        String url = pageLink;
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


                        SharedPreferences sharedinstaTri = getSharedPreferences("insta"+giveawayId, Context.MODE_PRIVATE);
                        SharedPreferences.Editor editorinstaTri = sharedinstaTri.edit();
                        editorinstaTri.putString("trigger", "");
                        editorinstaTri.apply();





                    }  else if (channelType.equals("4")) {

                        try {
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(Uri.parse("market://details?id=" + pageLink));
                            startActivity(intent);

                        } catch (Exception e) {
                            // If the Play Store app is not available, open the Play Store website
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=" + pageLink));
                            startActivity(intent);
                        }
                    }
                }else if(giveawayType.equals("17")) {

                    if (channelType.equals("1")) {

                        String url = pageLink;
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

                        SharedPreferences sharedytubeTri = getSharedPreferences("ytube"+giveawayId, Context.MODE_PRIVATE);
                        SharedPreferences.Editor editorytubeTri = sharedytubeTri.edit();
                        editorytubeTri.putString("trigger", "");
                        editorytubeTri.apply();

                    }
                    else if (channelType.equals("2")) {
                        String url = pageLink;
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


                        SharedPreferences sharedinstaTri = getSharedPreferences("insta"+giveawayId, Context.MODE_PRIVATE);
                        SharedPreferences.Editor editorinstaTri = sharedinstaTri.edit();
                        editorinstaTri.putString("trigger", "");
                        editorinstaTri.apply();





                    }  else if (channelType.equals("4")) {

                        try {
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(Uri.parse("market://details?id=" + pageLink));
                            startActivity(intent);

                        } catch (Exception e) {
                            // If the Play Store app is not available, open the Play Store website
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=" + pageLink));
                            startActivity(intent);
                        }
                    }
                }
            }
        });


        binding.revealOne.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkRefferalsType11("1");
            }
        });

        binding.revealTwo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkRefferalsType11("2");
            }
        });

        binding.revealThree.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkRefferalsType11("3");
            }
        });

        binding.alertreveallayout.alertRevealClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertreveallayout.alertReveal.setVisibility(View.GONE);
                pdfOpen = false;
                //  callCounter = 0;
            }
        });

        binding.alertreveallayout.revealCode1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                callClue1();
                binding.alertreveallayout.alertReveal.setVisibility(View.GONE);


            }
        });

        binding.alertreveallayout.revealCode2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                callClue2();
                binding.alertreveallayout.alertReveal.setVisibility(View.GONE);

            }
        });

        binding.alertreveallayout.revealCode3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                callClue3();
                binding.alertreveallayout.alertReveal.setVisibility(View.GONE);

            }
        });

        binding.alertreveallayout.revealCode4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                callClue4();
                binding.alertreveallayout.alertReveal.setVisibility(View.GONE);
            }
        });

        binding.alertreveallayout.revealCode5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callClue5();
                binding.alertreveallayout.alertReveal.setVisibility(View.GONE);

            }
        });



        //QR SCANNER PREVIEW
        mCodeScanner = new CodeScanner(this, binding.alertqescan.scannerView);
        mCodeScanner.setDecodeCallback(new DecodeCallback() {
            @Override
            public void onDecoded(@NonNull final Result result) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // qrText.setText("QR Code Scanning...");
                        String qrCopy = result.getText();

                        binding.progressCircular.setVisibility(View.VISIBLE);

                        String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
                        String decrypted;

                        String decryptValue = qrCopy.replace("https://mytrezzo.com/giveaway/","").replace("_","/").replace("@","+");

                        try {
                            decrypted = AESHelper.decrypt(decryptValue, key);

                        } catch (Exception e) {
                            e.printStackTrace();
                            return;
                        }

                        String[] parts = decrypted.split("/");

                        if (parts.length < 4) {
                            Log.e("DEEPLINK", "Invalid decrypted parts");
                            return;
                        }

                        String shopType = parts[0];   // "shop" or "shops"
                        String number = parts[1];
                        String accessName = parts[2];
                        String accessDate = parts[3];
                        accessVisitorCreator= parts[4];

                        try {
                            SimpleDateFormat format = new SimpleDateFormat(
                                    "dd-MM-yyyy HH:mm:ss",
                                    Locale.getDefault()
                            );

                            Date givenDate = format.parse(accessDate);
                            Date currentDate = new Date();

                            long diffMillis = currentDate.getTime() - givenDate.getTime();
                            long diffMinutes = diffMillis / (60 * 1000);

                            if (diffMinutes <= 10) {

                                if (number.equals(createdbyID)) {
                                    binding.progressCircular.setVisibility(View.GONE);
                                    binding.alertqescan.qrscanLayout.setVisibility(View.GONE);


                                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                                    pdfOpen = true;

                                    //checkGiveawayLive(saveduserID,"trezzo-1@ybl");

                                }  else{

                                    showErrorMessage("Invalid Shop QR");

                                }

                            } else {

                                showErrorMessage("QR Expired!");
                                binding.alertqescan.qrscanLayout.setVisibility(View.GONE);

                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }




                    }
                });
            }
        });
        binding.alertqescan.scannerView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mCodeScanner.startPreview();
            }
        });

        binding.alertqescan.qrScanCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.alertqescan.qrscanLayout.setVisibility(View.GONE);
                mCodeScanner.releaseResources();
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

                                openScanner();
                                hideKeyboard();

                            } else {

                                Toast.makeText(getApplicationContext(), "Camera Permission Denied ❌", Toast.LENGTH_SHORT).show();
                            }
                        });


        cameraPermissionLauncher2 =
                registerForActivityResult(
                        new ActivityResultContracts.RequestPermission(),
                        isGranted -> {

                            if (isGranted) {

//                                Toast.makeText(getApplicationContext(),
//                                        "Camera Permission Granted ✅",
//                                        Toast.LENGTH_SHORT).show();

                                openCamera();

                            } else {

                                Toast.makeText(getApplicationContext(), "Camera Permission Denied ❌", Toast.LENGTH_SHORT).show();


                            }
                        });



        binding.alertscanqr.alertScannowBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (ContextCompat.checkSelfPermission(getApplicationContext(),
                        Manifest.permission.CAMERA)
                        == PackageManager.PERMISSION_GRANTED) {

                    openCamera();

                } else {

                    cameraPermissionLauncher2.launch(Manifest.permission.CAMERA);
                }


            }
        });

        binding.alertscanqr.alertScannowClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertscanqr.alertScannow.setVisibility(View.GONE);
            }
        });


        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {

                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                String languageName = sharedLanguage.getString("languageName", "");
                String languageID = sharedLanguage.getString("languagePosition", "");

                if (languageID == null || languageID.equals("") || languageID.equals("Choose language")) {

                    binding.alertLanguage.chooseLanguage.setVisibility(View.GONE);
                    finish();

                }else{


                    if(pdfOpen == true){

                    }else{
                        //  checkJoinCount2();
                        finish();
                    }

                }




            }
        };

        // Add the callback to the OnBackPressedDispatcher
        getOnBackPressedDispatcher().addCallback(this, callback);



    }

    private void openCamera() {

        Intent intent = new Intent(getApplicationContext(), QRScannerActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
        binding.alertscanqr.alertScannow.setVisibility(View.GONE);
    }

    private void CallPrediction17() {

        String getTotalCount = userLimit;
        int totalJoinedCount = Integer.parseInt(getTotalCount);

        int unqieCount = Integer.parseInt(uniquejoinedCount);



//                                    if(unqieCount>=totalJoinedCount){
//                                        showErrorMessage("Prediction Completed, Join another Giveaway");
//                                    }else {

        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
        String languageName = sharedLanguage.getString("languageName", "");
        String languageID = sharedLanguage.getString("languagePosition", "");


        boolean isMatch = false;

        for (String v1 : language.split(",")) {
            for (String v2 : languageID.split(",")) {
                if (v1.equals(v2)) {
                    isMatch = true;
                    break;
                }
            }
        }
        if (isMatch == true) {

            String otp = binding.editOtpView2.getOtp(); // always current
            if (otp == null || otp.length() != 4) {
                binding.otpError.setVisibility(View.VISIBLE);
                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);
            } else {
                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File pdfFile = new File(downloadsDir, checkPdf);

                if (pdfFile.exists()) {
                    binding.btnPrediction.setVisibility(View.GONE);
                    binding.progressLoading.setVisibility(View.VISIBLE);
                    callpredictionCode(getOTP);
                } else {


                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                    pdfOpen = true;

                }


            }

            // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

        } else {


            Map<String, String> languageMap = new HashMap<>();
            languageMap.put("1", "Hindi");
            languageMap.put("2", "English");
            languageMap.put("3", "Bengali");
            languageMap.put("4", "Tamil");
            languageMap.put("5", "Telugu");
            languageMap.put("6", "Marathi");
            languageMap.put("7", "Gujarati");
            languageMap.put("8", "Kannada");
            languageMap.put("9", "Malayalam");
            languageMap.put("10", "Punjabi");
            languageMap.put("11", "Assamese");
            languageMap.put("12", "Manipuri");


            String[] codes = language.split(",");
            List<String> matchedLanguages = new ArrayList<>();

            for (String code : codes) {
                code = code.trim();
                if (languageMap.containsKey(code)) {
                    matchedLanguages.add(languageMap.get(code));
                }
            }

            if (!matchedLanguages.isEmpty()) {
                String message = String.join(" , ", matchedLanguages);
                showErrorMessage("This giveaway is only available for " + message + " language users");
            } else {
                showErrorMessage("You can't participate in this prediction");
            }

        }
    }

    private void CallPrediction16() {

        String getTotalCount = userLimit;
        int totalJoinedCount = Integer.parseInt(getTotalCount);

        int unqieCount = Integer.parseInt(uniquejoinedCount);



//                                    if(unqieCount>=totalJoinedCount){
//                                        showErrorMessage("Prediction Completed, Join another Giveaway");
//                                    }else {

        SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
        String languageName = sharedLanguage.getString("languageName", "");
        String languageID = sharedLanguage.getString("languagePosition", "");


        boolean isMatch = false;

        for (String v1 : language.split(",")) {
            for (String v2 : languageID.split(",")) {
                if (v1.equals(v2)) {
                    isMatch = true;
                    break;
                }
            }
        }
        if (isMatch == true) {

            String otp = binding.editOtpView2.getOtp(); // always current
            if (otp == null || otp.length() != 4) {
                binding.otpError.setVisibility(View.VISIBLE);
                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);
            } else {
                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File pdfFile = new File(downloadsDir, checkPdf);

                if (pdfFile.exists()) {
                    binding.btnPrediction.setVisibility(View.GONE);
                    binding.progressLoading.setVisibility(View.VISIBLE);
                    callpredictionCode(getOTP);
                } else {


                    binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                    pdfOpen = true;

                }


            }

            // Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();

        } else {


            Map<String, String> languageMap = new HashMap<>();
            languageMap.put("1", "Hindi");
            languageMap.put("2", "English");
            languageMap.put("3", "Bengali");
            languageMap.put("4", "Tamil");
            languageMap.put("5", "Telugu");
            languageMap.put("6", "Marathi");
            languageMap.put("7", "Gujarati");
            languageMap.put("8", "Kannada");
            languageMap.put("9", "Malayalam");
            languageMap.put("10", "Punjabi");
            languageMap.put("11", "Assamese");
            languageMap.put("12", "Manipuri");


            String[] codes = language.split(",");
            List<String> matchedLanguages = new ArrayList<>();

            for (String code : codes) {
                code = code.trim();
                if (languageMap.containsKey(code)) {
                    matchedLanguages.add(languageMap.get(code));
                }
            }

            if (!matchedLanguages.isEmpty()) {
                String message = String.join(" , ", matchedLanguages);
                showErrorMessage("This giveaway is only available for " + message + " language users");
            } else {
                showErrorMessage("You can't participate in this prediction");
            }

        }
    }

    private void CallPrediction15() {

        // double getCount = Double.parseDouble(contestTypeNine);
        String getTotalCount = contestTypeNine;
        int totalJoinedCount = Integer.parseInt(getTotalCount);

        int unqieCount = Integer.parseInt(uniquejoinedCount);


        if(unqieCount>=totalJoinedCount){
            showErrorMessage("Prediction Completed, Join another Giveaway");
        }else{

            SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
            String languageName = sharedLanguage.getString("languageName", "");
            String languageID = sharedLanguage.getString("languagePosition", "");

            List<String> list = Arrays.asList(language.split(","));
            List<String> idsToCheck = Arrays.asList(languageID.split(","));
            for (String id : idsToCheck) {
                if (list.contains(id)) {

                    String otp = binding.editOtpView2.getOtp(); // always current
                    if (otp == null || otp.length() != 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {
                        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                        File pdfFile = new File(downloadsDir, checkPdf);

                        if (pdfFile.exists()) {
                            binding.btnPrediction.setVisibility(View.GONE);
                            binding.progressLoading.setVisibility(View.VISIBLE);
                            callpredictionCode(getOTP);
                        } else {


                            binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                            pdfOpen = true;

                        }


                    }

                } else {
                    Map<String, String> languageMap = new HashMap<>();
                    languageMap.put("1", "Hindi");
                    languageMap.put("2", "English");
                    languageMap.put("3", "Bengali");
                    languageMap.put("4", "Tamil");
                    languageMap.put("5", "Telugu");
                    languageMap.put("6", "Marathi");
                    languageMap.put("7", "Gujarati");
                    languageMap.put("8", "Kannada");
                    languageMap.put("9", "Malayalam");
                    languageMap.put("10", "Punjabi");
                    languageMap.put("11", "Assamese");
                    languageMap.put("12", "Manipuri");


                    String[] codes = language.split(",");
                    List<String> matchedLanguages = new ArrayList<>();

                    for (String code : codes) {
                        code = code.trim();
                        if (languageMap.containsKey(code)) {
                            matchedLanguages.add(languageMap.get(code));
                        }
                    }

                    if (!matchedLanguages.isEmpty()) {
                        String message = String.join(" , ", matchedLanguages);
                        showErrorMessage("This giveaway is only available for " + message + " language users");
                    } else {
                        showErrorMessage("You can't participate in this prediction");
                    }


                }

            }


        }
    }


    private void CallSplitFunction() {
        //                String value = giveawayHint;
//                String[] parts = value.split("@");
//                    String beforeAt = parts[0]; // "2"
//                    String afterAt = parts[1];
//                    checkRefferalsHint(beforeAt, afterAt);

        String value = giveawayHint;
// Split the value by '%' into parts
        String[] parts = value.split("%");

// Create 5 string variables, default to "1"
        String str1 = "1";
        String str2 = "1";
        String str3 = "1";
        String str4 = "1";
        String str5 = "1";

// Assign available parts safely
        if (parts.length > 0) str1 = parts[0];
        if (parts.length > 1) str2 = parts[1];
        if (parts.length > 2) str3 = parts[2];
        if (parts.length > 3) str4 = parts[3];
        if (parts.length > 4) str5 = parts[4];

        String totalStr = "";
        if (parts.length < 5) {

            String[] strs = {str1, str2, str3, str4, str5};
            int valueint = 0;

            for (String s : strs) {
                if (s.equals("1")) {
                    valueint++;
                }
            }

            if(parts.length == 1){
                binding.getClueWin.setText("\uD83D\uDCA1Get a 'clue' for an easy win!");
                String htmlText = "Here’s <b>one number </b> that is <b>not</b> in the winning number";
                binding.alertreveallayout.revealcodeValue.setText(Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY));

            }else{
                binding.getClueWin.setText("\uD83D\uDCA1Get '"+String.valueOf(parts.length)+" clues' for an easy win!");
                String htmlText = "Here are the <b>'"+parts.length+" numbers'</b>  that are <b>not</b> in the winning number";
                binding.alertreveallayout.revealcodeValue.setText(Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY));
            }
            // Toast.makeText(getApplicationContext(), "ValueInt = " + valueint, Toast.LENGTH_SHORT).show();
            checkRevealAuto(str1,str2,str3,str4,str5, valueint);


        } else {

            // checkHint("5");
            //checkRefferalsHint2(beforeAt, afterAt);
            checkRevealAuto(str1,str2,str3,str4,str5, 5);
            binding.getClueWin.setText("\uD83D\uDCA1Get '5 clues' for an easy win!");
            // binding.alertreveallayout.revealcodeValue.setText("Here’s '5 numbers' that’s not in the winning number");
            String htmlText = "Here are the <b>'5 numbers'</b>  that are <b>not</b> in the winning number";
            binding.alertreveallayout.revealcodeValue.setText(Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY));

        }

    }

    private void CallSplitFunction2() {
        //                String value = giveawayHint;
//                String[] parts = value.split("@");
//                    String beforeAt = parts[0]; // "2"
//                    String afterAt = parts[1];
//                    checkRefferalsHint(beforeAt, afterAt);

        String value = giveawayHint;
// Split the value by '%' into parts
        String[] parts = value.split("%");

// Create 5 string variables, default to "1"
        String str1 = "1";
        String str2 = "1";
        String str3 = "1";
        String str4 = "1";
        String str5 = "1";

// Assign available parts safely
        if (parts.length > 0) str1 = parts[0];
        if (parts.length > 1) str2 = parts[1];
        if (parts.length > 2) str3 = parts[2];
        if (parts.length > 3) str4 = parts[3];
        if (parts.length > 4) str5 = parts[4];

        String totalStr = "";
        if (parts.length < 5) {

            String[] strs = {str1, str2, str3, str4, str5};
            int valueint = 0;

            for (String s : strs) {
                if (s.equals("1")) {
                    valueint++;
                }
            }
            if(parts.length == 1){
                binding.getClueWin.setText("\uD83D\uDCA1Get a 'clue' for an easy win!");
                String htmlText = "Here’s <b>one number </b> that is <b>not</b> in the winning number";
                binding.alertreveallayout.revealcodeValue.setText(Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY));

            }else{
                binding.getClueWin.setText("\uD83D\uDCA1Get '"+String.valueOf(parts.length)+" clues' for an easy win!");
                String htmlText = "Here are the <b>'"+parts.length+" numbers'</b>  that are <b>not</b> in the winning number";
                binding.alertreveallayout.revealcodeValue.setText(Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY));
            }

        } else {

            // checkHint("5");
            //checkRefferalsHint2(beforeAt, afterAt);
            // checkRevealAuto(str1,str2,str3,str4,str5, 5);
            binding.getClueWin.setText("\uD83D\uDCA1Get '5 clues' for an easy win!");
            // binding.alertreveallayout.revealcodeValue.setText("Here’s '5 numbers' that’s not in the winning number");
            String htmlText = "Here are the <b>'5 numbers'</b>  that are <b>not</b> in the winning number";
            binding.alertreveallayout.revealcodeValue.setText(Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY));

            // binding.alertreveallayout.revealcodeValue.setText("Here’s '5 numbers' that’s not in the winning number");
        }

    }

    private void callClue1() {

        String value = giveawayHint;
// Split the value by '%' into parts
        String[] parts = value.split("%");

// Create 5 string variables, default to "1"
        String str1 = "1";
        String str2 = "1";
        String str3 = "1";
        String str4 = "1";
        String str5 = "1";

// Assign available parts safely
        if (parts.length > 0) str1 = parts[0];
        if (parts.length > 1) str2 = parts[1];
        if (parts.length > 2) str3 = parts[2];
        if (parts.length > 3) str4 = parts[3];
        if (parts.length > 4) str5 = parts[4];

        String inviter1 = str1;
        String[] parts1 = inviter1.split("@");
        referValue = parts1[0]; // "2"
        clueValue = parts1[1];

        callRevealCode(referValue,clueValue,"1");

    }

    private void callClue2() {

        String value = giveawayHint;
// Split the value by '%' into parts
        String[] parts = value.split("%");

// Create 5 string variables, default to "1"
        String str1 = "1";
        String str2 = "1";
        String str3 = "1";
        String str4 = "1";
        String str5 = "1";

// Assign available parts safely
        if (parts.length > 0) str1 = parts[0];
        if (parts.length > 1) str2 = parts[1];
        if (parts.length > 2) str3 = parts[2];
        if (parts.length > 3) str4 = parts[3];
        if (parts.length > 4) str5 = parts[4];

        String inviter1 = str2;
        String[] parts1 = inviter1.split("@");
        referValue = parts1[0]; // "2"
        clueValue = parts1[1];

        callRevealCode(referValue,clueValue,"2");

    }

    private void callClue3() {

        String value = giveawayHint;
// Split the value by '%' into parts
        String[] parts = value.split("%");

// Create 5 string variables, default to "1"
        String str1 = "1";
        String str2 = "1";
        String str3 = "1";
        String str4 = "1";
        String str5 = "1";

// Assign available parts safely
        if (parts.length > 0) str1 = parts[0];
        if (parts.length > 1) str2 = parts[1];
        if (parts.length > 2) str3 = parts[2];
        if (parts.length > 3) str4 = parts[3];
        if (parts.length > 4) str5 = parts[4];

        String inviter1 = str3;
        String[] parts1 = inviter1.split("@");
        referValue = parts1[0]; // "2"
        clueValue = parts1[1];

        callRevealCode(referValue,clueValue,"3");

    }

    private void callClue4() {

        String value = giveawayHint;
// Split the value by '%' into parts
        String[] parts = value.split("%");

// Create 5 string variables, default to "1"
        String str1 = "1";
        String str2 = "1";
        String str3 = "1";
        String str4 = "1";
        String str5 = "1";

// Assign available parts safely
        if (parts.length > 0) str1 = parts[0];
        if (parts.length > 1) str2 = parts[1];
        if (parts.length > 2) str3 = parts[2];
        if (parts.length > 3) str4 = parts[3];
        if (parts.length > 4) str5 = parts[4];

        String inviter1 = str4;
        String[] parts1 = inviter1.split("@");
        referValue = parts1[0]; // "2"
        clueValue = parts1[1];

        callRevealCode(referValue,clueValue,"4");

    }


    private void callClue5() {

        String value = giveawayHint;
// Split the value by '%' into parts
        String[] parts = value.split("%");

// Create 5 string variables, default to "1"
        String str1 = "1";
        String str2 = "1";
        String str3 = "1";
        String str4 = "1";
        String str5 = "1";

// Assign available parts safely
        if (parts.length > 0) str1 = parts[0];
        if (parts.length > 1) str2 = parts[1];
        if (parts.length > 2) str3 = parts[2];
        if (parts.length > 3) str4 = parts[3];
        if (parts.length > 4) str5 = parts[4];

        String inviter1 = str5;
        String[] parts1 = inviter1.split("@");
        referValue = parts1[0]; // "2"
        clueValue = parts1[1];

        callRevealCode(referValue,clueValue,"5");

    }


    private void callRevealCode(String referValue, String clueValue,String clueNumber) {

        apiReferrals.getreferral(saveduserID, 0, new APIReferrals.AuthResponseCallback() {

            @Override
            public void onError(String errorCode) {

                binding.alertrevealshare.alertRevealShare.setVisibility(View.VISIBLE);
                pdfOpen = true;
                String baseText = "You need " + referValue + " referral to get this 'clue' and boost your chances to win";

                SpannableString spannable = new SpannableString(baseText);

// Find where the beforeValue appears
                int start = baseText.indexOf(referValue);
                int end = start + referValue.length();

// Apply bold style
                spannable.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                binding.alertrevealshare.alertRevealShareTxt.setText(spannable);
            }

            @Override
            public void onSuccess(List<RepoReferral> modifiedList, String totalMyRefferal, String totalRecord, int totalPage) {

                int refferalValue = Integer.parseInt(totalRecord);
                int refferRequired = Integer.parseInt(referValue);
                if(refferalValue >=refferRequired){
                    // Toast.makeText(getApplicationContext(),"Success",Toast.LENGTH_SHORT).show();
                    binding.alertreveallayout.alertReveal.setVisibility(View.VISIBLE);
                    pdfOpen = true;
                    // binding.alertreveallayout.editRevealNum.setOTP(afterValue);
                    if(clueNumber.equals("1")){

                        binding.alertreveallayout.editOtpView.setText(clueValue);
                        binding.alertreveallayout.revealCode1.setVisibility(View.GONE);
                    }else if(clueNumber.equals("2")){
                        binding.alertreveallayout.editOtpView2.setText(clueValue);
                        binding.alertreveallayout.revealCode2.setVisibility(View.GONE);
                    } else if(clueNumber.equals("3")){

                        binding.alertreveallayout.editOtpView3.setText(clueValue);
                        binding.alertreveallayout.revealCode3.setVisibility(View.GONE);
                    }else if(clueNumber.equals("4")){
                        binding.alertreveallayout.editOtpView4.setText(clueValue);
                        binding.alertreveallayout.revealCode4.setVisibility(View.GONE);
                    }else if(clueNumber.equals("5")){
                        binding.alertreveallayout.editOtpView5.setText(clueValue);
                        binding.alertreveallayout.revealCode5.setVisibility(View.GONE);

                    }

                }else{
                    // Toast.makeText(getApplicationContext(),"Fail",Toast.LENGTH_SHORT).show();
                    binding.alertrevealshare.alertRevealShare.setVisibility(View.VISIBLE);
                    pdfOpen = true;
                    // String beforeValue = "2";
                    String baseText;
                    if(clueNumber.equals("1")){
                        baseText = "You need " + referValue + " referral to get this 'clue' and boost your chances to win";

                    }else{
                        baseText = "You need " + referValue + " referrals to get this 'clue' and boost your chances to win";

                    }

                    SpannableString spannable = new SpannableString(baseText);

// Find where the beforeValue appears
                    int start = baseText.indexOf(referValue);
                    int end = start + referValue.length();

// Apply bold style
                    spannable.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                    binding.alertrevealshare.alertRevealShareTxt.setText(spannable);




                }
            }
        });

    }



    private void checkHint(String totalStr) {
        Toast.makeText(getApplicationContext(),totalStr,Toast.LENGTH_SHORT).show();
    }

    private void callMyProfileTicket() {




        APIProfile  apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy,String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {



            }

            @Override
            public void onError(String errorCode) {


            }

        });
    }

    private void loadInterstitalAd() {
        AdRequest adRequest1 = new AdRequest.Builder().build();
        InterstitialAd.load(getApplicationContext(), getResources().getString(R.string.live_interstital_ad), adRequest1, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                mInterstitial = interstitialAd;
                SharedPreferences sharedInterAds = getSharedPreferences("intersAdsFail", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorInterAds = sharedInterAds.edit();
                editorInterAds.putString("interFail","0");
                editorInterAds.apply();
                mInterstitial.setFullScreenContentCallback(new FullScreenContentCallback() {
                    @Override
                    public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                        mInterstitial = null;
                        binding.alertwatchads.alertAdslayout.setVisibility(View.GONE);
                        binding.alertwatchads.progressLoading.setVisibility(View.GONE);
                        binding.alertwatchads.alertAdsBtn.setVisibility(View.VISIBLE);
                        callPredictSave();
                        binding.editOtpView.setOTP("");
                        binding.editOtpView.clearFocus();

                        binding.editOtpView2.setOTP("");
                        binding.editOtpView2.clearFocus();

                        binding.editOtpView3.setOTP("");
                        binding.editOtpView3.clearFocus();

                        binding.editOtpView4.setOTP("");
                        binding.editOtpView4.clearFocus();

                        binding.editOtpView5.setOTP("");
                        binding.editOtpView5.clearFocus();

                        binding.editOtpView6.setOTP("");
                        binding.editOtpView6.clearFocus();

                        binding.editOtpViewScore1.setOTP("");
                        binding.editOtpViewScore1.clearFocus();

                        binding.editOtpViewScore2.setOTP("");
                        binding.editOtpViewScore2.clearFocus();

                        hideKeyboard();
                    }

                    @Override
                    public void onAdShowedFullScreenContent() {
                        super.onAdShowedFullScreenContent();
                    }

                    @Override
                    public void onAdDismissedFullScreenContent() {
                        mInterstitial = null;
                        callPredictSave();
                        binding.editOtpView.setOTP("");
                        binding.editOtpView.clearFocus();

                        binding.editOtpView2.setOTP("");
                        binding.editOtpView2.clearFocus();

                        binding.editOtpView3.setOTP("");
                        binding.editOtpView3.clearFocus();

                        binding.editOtpView4.setOTP("");
                        binding.editOtpView4.clearFocus();

                        binding.editOtpView5.setOTP("");
                        binding.editOtpView5.clearFocus();

                        binding.editOtpView6.setOTP("");
                        binding.editOtpView6.clearFocus();

                        binding.editOtpViewScore1.setOTP("");
                        binding.editOtpViewScore1.clearFocus();

                        binding.editOtpViewScore2.setOTP("");
                        binding.editOtpViewScore2.clearFocus();

                        hideKeyboard();
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                    }
                });
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                mInterstitial = null;
                SharedPreferences sharedInterAds = getSharedPreferences("intersAdsFail", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorInterAds = sharedInterAds.edit();
                editorInterAds.putString("interFail","1");
                editorInterAds.apply();

            }
        });
    }

    private void blurBackground() {

        float radius = 0.3f;

        View decorView = getWindow().getDecorView();
        // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
        ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);

        Drawable windowBackground = decorView.getBackground();

        binding.alertsharestep1.dialogUploadscreen2.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
                .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
                .setBlurRadius(radius);

        binding.alertsharestep2.dialogUploadscreen.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
                .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
                .setBlurRadius(radius);

        binding.alertuploadscreen.alertInstaUpload.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
                .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
                .setBlurRadius(radius);

        binding.alertuploadscreen2.alertInstaUpload.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
                .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
                .setBlurRadius(radius);





    }

    private void callratingFunction() {

        startTime = System.currentTimeMillis(); // Record time before leaving
        binding.alertratings.alertRatingplay.setVisibility(View.GONE);
        isRedirected = true;

        SharedPreferences ratingTriggered = getSharedPreferences("ratingTriggered", MODE_PRIVATE);
        SharedPreferences.Editor editorratingTriggered= ratingTriggered.edit();
        editorratingTriggered.putString("ratingClicked", "1");
        editorratingTriggered.apply();


        try {
            // Open the app in Play Store
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.trezzo.giveaway"));
            intent.setPackage("com.android.vending"); // Ensure only Play Store handles this
            startActivity(intent);
        } catch (Exception e) {
            // Fallback if Play Store is not installed
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.trezzo.giveaway"));
            startActivity(intent);
        }

    }

    private void downloadPdf(String fileUrl) {




        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {

            if (ContextCompat.checkSelfPermission(getApplicationContext(), android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(DetailActivity.this,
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


                binding.alertpdfDialog.pdfdownloadAlert.setVisibility(View.VISIBLE);


            } else {
                CallPdfRequest();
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

    private void callpredictionCode(String getOTP) {

        try {
            int otpValue = getOTP.length();

            if(giveawayType.equals("4")){

                if (otpValue < 3) {
                    binding.otpError.setVisibility(View.VISIBLE);
                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);
                } else {

                    // Optional: handle other cases
                    binding.otpError.setVisibility(View.GONE);
                    checkJoinCount();
                    InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                }

            }else  if(giveawayType.equals("5")){

                if (otpValue < 2) {
                    binding.otpError.setVisibility(View.VISIBLE);
                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);
                } else {

                    // Optional: handle other cases
                    binding.otpError.setVisibility(View.GONE);
                    checkJoinCount();
                    InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                }

            }else  if(giveawayType.equals("6")){

                if (otpValue < 1) {
                    binding.otpError.setVisibility(View.VISIBLE);
                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);
                } else {

                    // Optional: handle other cases
                    binding.otpError.setVisibility(View.GONE);
                    checkJoinCount();
                    InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                }

            }else  if(giveawayType.equals("7")){

                if(winInviter.equals("1")){

                    if (otpValue < 3) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(winInviter.equals("2")){

                    //INSTA

                    if (otpValue < 5) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(winInviter.equals("3")){

                    //YOTUBE

                    if (otpValue < 5) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(winInviter.equals("4")){

                    //APP INSTALL

                    if (otpValue < 5) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else{

                    if (otpValue < 2) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);
                    }
                }


            } else  if(giveawayType.equals("8")){
                checkJoinCount();
            }  else  if(giveawayType.equals("9")){
                checkJoinCount();
                hideKeyboard();
            }  else  if(giveawayType.equals("10")){
                checkJoinCount();
                hideKeyboard();
            }else if(giveawayType.equals("12")){

                if (otpValue < 6) {
                    binding.otpError.setVisibility(View.VISIBLE);
                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);
                } else {

                    // Optional: handle other cases
                    binding.otpError.setVisibility(View.GONE);
                    checkJoinCount();
                    InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                }

            }else  if(giveawayType.equals("15")){

                if(channelType.equals("1")){

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(channelType.equals("2")){

                    //INSTA

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(channelType.equals("3")){

                    //YOTUBE

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(channelType.equals("4")){

                    //APP INSTALL

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else{

                    if (otpValue < 2) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);
                    }
                }


            }else  if(giveawayType.equals("16")){

                if(channelType.equals("1")){

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(channelType.equals("2")){

                    //INSTA

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(channelType.equals("3")){

                    //YOTUBE

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(channelType.equals("4")){

                    //APP INSTALL

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else{

                    if (otpValue < 2) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);
                    }
                }


            }else  if(giveawayType.equals("17")){

                if(channelType.equals("1")){

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(channelType.equals("2")){

                    //INSTA

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(channelType.equals("3")){

                    //YOTUBE

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(channelType.equals("4")){

                    //APP INSTALL

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else{

                    if (otpValue < 2) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);
                    }
                }


            }else  if(giveawayType.equals("18")){

                if(channelType.equals("1")){

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(channelType.equals("2")){

                    //INSTA

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(channelType.equals("3")){

                    //YOTUBE

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else  if(channelType.equals("4")){

                    //APP INSTALL

                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }

                }else{

                    if (otpValue < 2) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);
                    }
                }


            }else  if(giveawayType.equals("20")){


                    if (otpValue < 4) {
                        binding.otpError.setVisibility(View.VISIBLE);
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    } else {

                        // Optional: handle other cases
                        binding.otpError.setVisibility(View.GONE);
                        checkJoinCount();
                        InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                    }


            }

            else{

                if (otpValue < 5) {
                    binding.otpError.setVisibility(View.VISIBLE);
                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);
                } else {

                    // Optional: handle other cases
                    binding.otpError.setVisibility(View.GONE);
                    checkJoinCount();
                    InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                }
            }


        } catch (NumberFormatException e) {
            binding.otpError.setVisibility(View.VISIBLE);
            binding.btnPrediction.setVisibility(View.VISIBLE);
            binding.progressLoading.setVisibility(View.GONE);
        }


    }

    private void checkJoinCount() {


        apiPartcipantOwn = new ApiPartcipantOwn();
        apiPartcipantOwn.getparticipantOwn(giveawayId,saveduserID, 0, new ApiPartcipantOwn.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoParticipantOwn> modifiedList, int totalPage, String totalCount, String winFlag, String winnerUserId) {
                // binding.txtClickOwn.setText("Own ("+totalCount+")");

                if(giveawayType.equals("5")){

                    int gettotalCount = Integer.parseInt(totalCount);
                    if(gettotalCount >= 1){

                        showErrorMessage("You can make only 1 predictions in this giveaway.");
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    }else{

                        //   showRewardAd();
                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);

                    }
                }else if(giveawayType.equals("6")){

                    int gettotalCount = Integer.parseInt(totalCount);
                    if(gettotalCount >= 1){

                        showErrorMessage("You can make only 1 predictions in this giveaway.");
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    }else{
                        //   showRewardAd();
                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                    }
                }else if(giveawayType.equals("7")){

                    if(winInviter.equals("1")){
                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 999){

                            showErrorMessage("You can make only 999 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{
                            //   showRewardAd();
                            binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                        }
                    }else if(winInviter.equals("2")){

                        //INSTA

                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount == 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{

                            SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("instaFollow", Context.MODE_PRIVATE);
                            String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");

                            if(youtubeTrigger.equals("1")){
                                callPredictSave();
                            }else{
                                binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);
                                binding.alertinsta.instaTitle.setText(giveawayName);

                                Glide.with(getApplicationContext())
                                        .asBitmap()
                                        .placeholder(R.drawable.card_background) // shown while loading
                                        .load(pageImage)
                                        .into(binding.alertinsta.instaImg);

                                binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");

                                hideKeyboard();
                            }



                        }

                    }else  if(winInviter.equals("3")){

                        //YOUTUBE

                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount == 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                        }else{


                            SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("youtubeFollow"+giveawayId, Context.MODE_PRIVATE);
                            String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");

                            if(youtubeTrigger.equals("1")){
                                callPredictSave();
                            }else{
                                binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
                                binding.alertyoutube.ytubeTitle.setText(giveawayName);

                                Glide.with(getApplicationContext())
                                        .asBitmap()
                                        .placeholder(R.drawable.card_background) // shown while loading
                                        .load(pageImage)
                                        .into(binding.alertyoutube.ytubeImg);

                                binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
                            }

                        }

                    }else  if(winInviter.equals("4")){

                        //INSTALL

                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount == 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{
                            //   showRewardAd();
                            if (available("com.onewhistle.whistle")) {
                                // Toast.makeText(getApplicationContext(),"App Install", Toast.LENGTH_SHORT).show();
                                callPredictSave();
                            } else {
                                binding.alertinstall.alertAppinstall.setVisibility(View.VISIBLE);
                            }
                        }

                    } else{
                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 99){

                            showErrorMessage("You can make only 99 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{
                            //   showRewardAd();
                            binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                        }

                    }


                }  else if(giveawayType.equals("9")){

                    int gettotalCount = Integer.parseInt(totalCount);
                    if(gettotalCount >= 3){

                        showErrorMessage("You can make only 3 predictions in this giveaway.");
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    }else{
                        //   showRewardAd();
                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                    }
                } else if(giveawayType.equals("10")){

                    int gettotalCount = Integer.parseInt(totalCount);
                    if(gettotalCount >= 2){

                        showErrorMessage("You can make only 2 predictions in this giveaway.");
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                    }else{
                        //   showRewardAd();
                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                    }
                }else if(giveawayType.equals("12")){

                    int gettotalCount = Integer.parseInt(totalCount);
                    if(gettotalCount >= 1){

                        checkRefferals(gettotalCount);

                    }else{
                        //   showRewardAd();
                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                    }
                }else if(giveawayType.equals("15")){

                    if(channelType.equals("1")){

                        //YOUTUBE

                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                        }else{

                            if(postLink.isEmpty()){

                                if(createdbyID.equals(saveduserID)){
                                    binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                    hideKeyboard();
                                }else{
                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                    binding.progressLoading.setVisibility(View.GONE);
                                    binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
                                }

                            }else {

                                binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                hideKeyboard();
                            }

//                         SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("youtubeFollow"+giveawayId, Context.MODE_PRIVATE);
//                         String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");
//
//                         if(youtubeTrigger.equals("1")){
//                             callPredictSave();
//                         }else{
//                             binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
//                             binding.alertyoutube.ytubeTitle.setText(giveawayName);
//
//                             Glide.with(getApplicationContext())
//                                     .asBitmap()
//                                     .placeholder(R.drawable.card_background) // shown while loading
//                                     .load(pageImage)
//                                     .into(binding.alertyoutube.ytubeImg);
//
//                             binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//                         }

                        }

                    }else  if(channelType.equals("2")){


                        //INSTA

                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{

//                         SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("instaFollow", Context.MODE_PRIVATE);
//                         String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");
//
//                         if(youtubeTrigger.equals("1")){
//                             callPredictSave();
//                         }else{
//                             binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);
//                             binding.alertinsta.instaTitle.setText(giveawayName);
//
//                             Glide.with(getApplicationContext())
//                                     .asBitmap()
//                                     .placeholder(R.drawable.card_background) // shown while loading
//                                     .load(pageImage)
//                                     .into(binding.alertinsta.instaImg);
//
//                             binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//
//                             hideKeyboard();
//                         }

                            if(postLink.isEmpty()){

                                if(createdbyID.equals(saveduserID)){
                                    binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                    hideKeyboard();
                                }else{

                                    binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                    binding.progressLoading.setVisibility(View.GONE);
                                }

                            }else {

                                binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                hideKeyboard();
                            }

//                         binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
//                         hideKeyboard();

                        }


                    } else{



                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                        }else{


                            SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("youtubeFollow"+giveawayId, Context.MODE_PRIVATE);
                            String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");

                            if(youtubeTrigger.equals("1")){
                                callPredictSave();

                            }else{
                                binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
                                binding.alertyoutube.ytubeTitle.setText(giveawayName);

                                Glide.with(getApplicationContext())
                                        .asBitmap()
                                        .placeholder(R.drawable.card_background) // shown while loading
                                        .load(pageImage)
                                        .into(binding.alertyoutube.ytubeImg);

                                binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
                            }

                        }

                    }


                }else if(giveawayType.equals("16")){

                    if(channelType.equals("1")){

                        //YOUTUBE

                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                        }else{

                            if(postLink.isEmpty()){

                                if(createdbyID.equals(saveduserID)){
                                    binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                    hideKeyboard();
                                }else{
                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                    binding.progressLoading.setVisibility(View.GONE);
                                    binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
                                }

                            }else {

                                binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                hideKeyboard();
                            }

//                         SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("youtubeFollow"+giveawayId, Context.MODE_PRIVATE);
//                         String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");
//
//                         if(youtubeTrigger.equals("1")){
//                             callPredictSave();
//                         }else{
//                             binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
//                             binding.alertyoutube.ytubeTitle.setText(giveawayName);
//
//                             Glide.with(getApplicationContext())
//                                     .asBitmap()
//                                     .placeholder(R.drawable.card_background) // shown while loading
//                                     .load(pageImage)
//                                     .into(binding.alertyoutube.ytubeImg);
//
//                             binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//                         }

                        }

                    }else  if(channelType.equals("2")){


                        //INSTA

                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{

//                         SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("instaFollow", Context.MODE_PRIVATE);
//                         String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");
//
//                         if(youtubeTrigger.equals("1")){
//                             callPredictSave();
//                         }else{
//                             binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);
//                             binding.alertinsta.instaTitle.setText(giveawayName);
//
//                             Glide.with(getApplicationContext())
//                                     .asBitmap()
//                                     .placeholder(R.drawable.card_background) // shown while loading
//                                     .load(pageImage)
//                                     .into(binding.alertinsta.instaImg);
//
//                             binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//
//                             hideKeyboard();
//                         }

                            if(postLink.isEmpty()){

                                if(createdbyID.equals(saveduserID)){
                                    binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                    hideKeyboard();
                                }else{

                                    binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                    binding.progressLoading.setVisibility(View.GONE);
                                }

                            }else {

                                binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                hideKeyboard();
                            }

//                         binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
//                         hideKeyboard();

                        }


                    } else{



                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                        }else{


                            SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("youtubeFollow"+giveawayId, Context.MODE_PRIVATE);
                            String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");

                            if(youtubeTrigger.equals("1")){
                                callPredictSave();

                            }else{
                                binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
                                binding.alertyoutube.ytubeTitle.setText(giveawayName);

                                Glide.with(getApplicationContext())
                                        .asBitmap()
                                        .placeholder(R.drawable.card_background) // shown while loading
                                        .load(pageImage)
                                        .into(binding.alertyoutube.ytubeImg);

                                binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
                            }

                        }

                    }


                }else if(giveawayType.equals("17")){

                    if(channelType.equals("1")){

                        //YOUTUBE

                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                        }else{



                                binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                hideKeyboard();


//                         SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("youtubeFollow"+giveawayId, Context.MODE_PRIVATE);
//                         String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");
//
//                         if(youtubeTrigger.equals("1")){
//                             callPredictSave();
//                         }else{
//                             binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
//                             binding.alertyoutube.ytubeTitle.setText(giveawayName);
//
//                             Glide.with(getApplicationContext())
//                                     .asBitmap()
//                                     .placeholder(R.drawable.card_background) // shown while loading
//                                     .load(pageImage)
//                                     .into(binding.alertyoutube.ytubeImg);
//
//                             binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//                         }

                        }

                    }else  if(channelType.equals("2")){


                        //INSTA

                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{

//                         SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("instaFollow", Context.MODE_PRIVATE);
//                         String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");
//
//                         if(youtubeTrigger.equals("1")){
//                             callPredictSave();
//                         }else{
//                             binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);
//                             binding.alertinsta.instaTitle.setText(giveawayName);
//
//                             Glide.with(getApplicationContext())
//                                     .asBitmap()
//                                     .placeholder(R.drawable.card_background) // shown while loading
//                                     .load(pageImage)
//                                     .into(binding.alertinsta.instaImg);
//
//                             binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//
//                             hideKeyboard();
//                         }

//                            if(postLink.isEmpty()){
//
//                                if(createdbyID.equals(saveduserID)){
//                                    binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
//                                    hideKeyboard();
//                                }else{
//
//                                    binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
//                                    binding.btnPrediction.setVisibility(View.VISIBLE);
//                                    binding.progressLoading.setVisibility(View.GONE);
//                                }
//
//                            }else {

                                binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                hideKeyboard();
                           // }

//                         binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
//                         hideKeyboard();

                        }


                    } else{



                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                        }else{


                            SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("youtubeFollow"+giveawayId, Context.MODE_PRIVATE);
                            String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");

                            if(youtubeTrigger.equals("1")){
                                callPredictSave();

                            }else{
                                binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
                                binding.alertyoutube.ytubeTitle.setText(giveawayName);

                                Glide.with(getApplicationContext())
                                        .asBitmap()
                                        .placeholder(R.drawable.card_background) // shown while loading
                                        .load(pageImage)
                                        .into(binding.alertyoutube.ytubeImg);

                                binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
                            }

                        }

                    }

                }else if(giveawayType.equals("18")){

                    if(channelType.equals("1")){

                        //YOUTUBE

                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                        }else{

                            if(postLink.isEmpty()){

                                if(createdbyID.equals(saveduserID)){
                                    binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                    hideKeyboard();
                                }else{
                                    if(giveawayType.equals("18")){
                                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                        hideKeyboard();
                                    }else{
                                        binding.btnPrediction.setVisibility(View.VISIBLE);
                                        binding.progressLoading.setVisibility(View.GONE);
                                        binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
                                    }

                                }

                            }else {

                                binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                hideKeyboard();
                            }

//                         SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("youtubeFollow"+giveawayId, Context.MODE_PRIVATE);
//                         String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");
//
//                         if(youtubeTrigger.equals("1")){
//                             callPredictSave();
//                         }else{
//                             binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
//                             binding.alertyoutube.ytubeTitle.setText(giveawayName);
//
//                             Glide.with(getApplicationContext())
//                                     .asBitmap()
//                                     .placeholder(R.drawable.card_background) // shown while loading
//                                     .load(pageImage)
//                                     .into(binding.alertyoutube.ytubeImg);
//
//                             binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//                         }

                        }

                    }else  if(channelType.equals("2")){


                        //INSTA

                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                        }else{

//                         SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("instaFollow", Context.MODE_PRIVATE);
//                         String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");
//
//                         if(youtubeTrigger.equals("1")){
//                             callPredictSave();
//                         }else{
//                             binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);
//                             binding.alertinsta.instaTitle.setText(giveawayName);
//
//                             Glide.with(getApplicationContext())
//                                     .asBitmap()
//                                     .placeholder(R.drawable.card_background) // shown while loading
//                                     .load(pageImage)
//                                     .into(binding.alertinsta.instaImg);
//
//                             binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//
//                             hideKeyboard();
//                         }

                            if(postLink.isEmpty()){

                                if(createdbyID.equals(saveduserID)){
                                    binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                    hideKeyboard();
                                }else{

                                    if(giveawayType.equals("18")){
                                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                        hideKeyboard();
                                    }else{
                                        binding.btnPrediction.setVisibility(View.VISIBLE);
                                        binding.progressLoading.setVisibility(View.GONE);
                                        binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
                                    }
                                }

                            }else {

                                binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                hideKeyboard();
                            }

//                         binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
//                         hideKeyboard();

                        }


                    } else{



                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                        }else{


                            SharedPreferences sharedYoutubeFollow = getApplicationContext().getSharedPreferences("youtubeFollow"+giveawayId, Context.MODE_PRIVATE);
                            String youtubeTrigger = sharedYoutubeFollow.getString("trigger", "");

                            if(youtubeTrigger.equals("1")){
                                callPredictSave();

                            }else{
                                binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
                                binding.alertyoutube.ytubeTitle.setText(giveawayName);

                                Glide.with(getApplicationContext())
                                        .asBitmap()
                                        .placeholder(R.drawable.card_background) // shown while loading
                                        .load(pageImage)
                                        .into(binding.alertyoutube.ytubeImg);

                                binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
                            }

                        }

                    }


                }else if(giveawayType.equals("20")){


                        //YOUTUBE

                        int gettotalCount = Integer.parseInt(totalCount);
                        if(gettotalCount >= 5){

                            showErrorMessage("You can make only 5 predictions in this giveaway.");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                        }else{

                            if(postLink.isEmpty()){

                                if(createdbyID.equals(saveduserID)){
                                    binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                    hideKeyboard();
                                }else{
                                    if(giveawayType.equals("20")){
                                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                        hideKeyboard();
                                    }else{
                                        binding.btnPrediction.setVisibility(View.VISIBLE);
                                        binding.progressLoading.setVisibility(View.GONE);
                                        binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
                                    }

                                }

                            }else {

                                binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                                hideKeyboard();
                            }

                        }


                }


                else{

                    int gettotalCount = Integer.parseInt(totalCount);
                    if(gettotalCount >3){

                        checkRefferals(gettotalCount);


                    }else{
                        //   showRewardAd();
                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                    }
                }




            }

            @Override
            public void onError(String errorCode) {
                if(errorCode.equals("400")){
                    //   showRewardAd();

                    if(giveawayType.equals("15")){

                        if(channelType.equals("1")){

                            if(postLink.isEmpty()){

                                if(createdbyID.equals(saveduserID)){
                                    binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
                                    binding.alertyoutube.ytubeTitle.setText(giveawayName);

                                    Glide.with(getApplicationContext())
                                            .asBitmap()
                                            .placeholder(R.drawable.card_background) // shown while loading
                                            .load(pageImage)
                                            .into(binding.alertyoutube.ytubeImg);

                                    binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");

                                    hideKeyboard();
                                }else{

                                    binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                    binding.progressLoading.setVisibility(View.GONE);
                                }

                            }else{


                                binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
                                binding.alertyoutube.ytubeTitle.setText(giveawayName);

                                Glide.with(getApplicationContext())
                                        .asBitmap()
                                        .placeholder(R.drawable.card_background) // shown while loading
                                        .load(pageImage)
                                        .into(binding.alertyoutube.ytubeImg);

                                binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");

                                hideKeyboard();

                            }




                        }else if (channelType.equals("2")){

                            if(postLink.isEmpty()) {

                                if (createdbyID.equals(saveduserID)) {


                                    binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);

                                    binding.alertinsta.instaTitle.setText(giveawayName);

                                    Glide.with(getApplicationContext())
                                            .asBitmap()
                                            .placeholder(R.drawable.card_background) // shown while loading
                                            .load(pageImage)
                                            .into(binding.alertinsta.instaImg);

                                    binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");

                                    hideKeyboard();
                                }else{
                                    binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                    binding.progressLoading.setVisibility(View.GONE);
                                }
                            }else {

                                binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);

                                binding.alertinsta.instaTitle.setText(giveawayName);

                                Glide.with(getApplicationContext())
                                        .asBitmap()
                                        .placeholder(R.drawable.card_background) // shown while loading
                                        .load(pageImage)
                                        .into(binding.alertinsta.instaImg);

                                binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");

                                hideKeyboard();
                            }




                        }else if (channelType.equals("4")){
                            if (available("com.onewhistle.whistle")) {
                                // Toast.makeText(getApplicationContext(),"App Install", Toast.LENGTH_SHORT).show();
                                callPredictSave();
                            } else {
                                binding.alertinstall.alertAppinstall.setVisibility(View.VISIBLE);
                            }

                        }else{
                            binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                        }


                    }else  if(giveawayType.equals("16")){

                        if(channelType.equals("1")){

                            if(postLink.isEmpty()){

                                if(createdbyID.equals(saveduserID)){
                                    binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
                                    binding.alertyoutube.ytubeTitle.setText(giveawayName);

                                    Glide.with(getApplicationContext())
                                            .asBitmap()
                                            .placeholder(R.drawable.card_background) // shown while loading
                                            .load(pageImage)
                                            .into(binding.alertyoutube.ytubeImg);

                                    binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");

                                    hideKeyboard();
                                }else{

                                    binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                    binding.progressLoading.setVisibility(View.GONE);
                                }

                            }else{


                                binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
                                binding.alertyoutube.ytubeTitle.setText(giveawayName);

                                Glide.with(getApplicationContext())
                                        .asBitmap()
                                        .placeholder(R.drawable.card_background) // shown while loading
                                        .load(pageImage)
                                        .into(binding.alertyoutube.ytubeImg);

                                binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");

                                hideKeyboard();

                            }




                        }else if (channelType.equals("2")){

                            if(postLink.isEmpty()) {

                                if (createdbyID.equals(saveduserID)) {


                                    binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);

                                    binding.alertinsta.instaTitle.setText(giveawayName);

                                    Glide.with(getApplicationContext())
                                            .asBitmap()
                                            .placeholder(R.drawable.card_background) // shown while loading
                                            .load(pageImage)
                                            .into(binding.alertinsta.instaImg);

                                    binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");

                                    hideKeyboard();
                                }else{
                                    binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
                                    binding.btnPrediction.setVisibility(View.VISIBLE);
                                    binding.progressLoading.setVisibility(View.GONE);
                                }
                            }else {

                                binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);

                                binding.alertinsta.instaTitle.setText(giveawayName);

                                Glide.with(getApplicationContext())
                                        .asBitmap()
                                        .placeholder(R.drawable.card_background) // shown while loading
                                        .load(pageImage)
                                        .into(binding.alertinsta.instaImg);

                                binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");

                                hideKeyboard();
                            }




                        }else if (channelType.equals("4")){
                            if (available("com.onewhistle.whistle")) {
                                // Toast.makeText(getApplicationContext(),"App Install", Toast.LENGTH_SHORT).show();
                                callPredictSave();
                            } else {
                                binding.alertinstall.alertAppinstall.setVisibility(View.VISIBLE);
                            }

                        }else{
                            binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                        }


                    }else  if(giveawayType.equals("17")){

                        if(channelType.equals("1")){

//                            if(postLink.isEmpty()){
//
//                                if(createdbyID.equals(saveduserID)){
//                                    binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
//                                    binding.alertyoutube.ytubeTitle.setText(giveawayName);
//
//                                    Glide.with(getApplicationContext())
//                                            .asBitmap()
//                                            .placeholder(R.drawable.card_background) // shown while loading
//                                            .load(pageImage)
//                                            .into(binding.alertyoutube.ytubeImg);
//
//                                    binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//
//                                    hideKeyboard();
//                                }else{
//
//                                    binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
//                                    binding.btnPrediction.setVisibility(View.VISIBLE);
//                                    binding.progressLoading.setVisibility(View.GONE);
//                                }
//
//                            }else{


                                binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
                                binding.alertyoutube.ytubeTitle.setText(giveawayName);

                                Glide.with(getApplicationContext())
                                        .asBitmap()
                                        .placeholder(R.drawable.card_background) // shown while loading
                                        .load(pageImage)
                                        .into(binding.alertyoutube.ytubeImg);

                                binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");

                                hideKeyboard();

                          //  }




                        }else if (channelType.equals("2")){

//                            if(postLink.isEmpty()) {
//
//                                if (createdbyID.equals(saveduserID)) {
//
//
//                                    binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);
//
//                                    binding.alertinsta.instaTitle.setText(giveawayName);
//
//                                    Glide.with(getApplicationContext())
//                                            .asBitmap()
//                                            .placeholder(R.drawable.card_background) // shown while loading
//                                            .load(pageImage)
//                                            .into(binding.alertinsta.instaImg);
//
//                                    binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//
//                                    hideKeyboard();
//                                }else{
//                                    binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
//                                    binding.btnPrediction.setVisibility(View.VISIBLE);
//                                    binding.progressLoading.setVisibility(View.GONE);
//                                }
//                            }else {

                                binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);

                                binding.alertinsta.instaTitle.setText(giveawayName);

                                Glide.with(getApplicationContext())
                                        .asBitmap()
                                        .placeholder(R.drawable.card_background) // shown while loading
                                        .load(pageImage)
                                        .into(binding.alertinsta.instaImg);

                                binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");

                                hideKeyboard();
                            //}




                        }else if (channelType.equals("4")){
                            if (available("com.onewhistle.whistle")) {
                                // Toast.makeText(getApplicationContext(),"App Install", Toast.LENGTH_SHORT).show();
                                callPredictSave();
                            } else {
                                binding.alertinstall.alertAppinstall.setVisibility(View.VISIBLE);
                            }

                        }else{
                            binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                        }


                    }else if(giveawayType.equals("18")){

                        if(channelType.equals("1")){

                            binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                            hideKeyboard();
//                            if(postLink.isEmpty()){
//
//                                if(createdbyID.equals(saveduserID)){
//                                    binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
//                                    binding.alertyoutube.ytubeTitle.setText(giveawayName);
//
//                                    Glide.with(getApplicationContext())
//                                            .asBitmap()
//                                            .placeholder(R.drawable.card_background) // shown while loading
//                                            .load(pageImage)
//                                            .into(binding.alertyoutube.ytubeImg);
//
//                                    binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//
//                                    hideKeyboard();
//                                }else{
//
//                                    if(giveawayType.equals("18")){
//                                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
//                                        hideKeyboard();
//                                    }else{
//                                        binding.btnPrediction.setVisibility(View.VISIBLE);
//                                        binding.progressLoading.setVisibility(View.GONE);
//                                        binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
//                                    }
//                                }
//
//                            }else{
//
//
//                                binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
//                                binding.alertyoutube.ytubeTitle.setText(giveawayName);
//
//                                Glide.with(getApplicationContext())
//                                        .asBitmap()
//                                        .placeholder(R.drawable.card_background) // shown while loading
//                                        .load(pageImage)
//                                        .into(binding.alertyoutube.ytubeImg);
//
//                                binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//
//                                hideKeyboard();
//
//                            }
//



                        }else if (channelType.equals("2")){

                            binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                            hideKeyboard();

//                            if(postLink.isEmpty()) {
//
//                                if (createdbyID.equals(saveduserID)) {
//
//
//                                    binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);
//
//                                    binding.alertinsta.instaTitle.setText(giveawayName);
//
//                                    Glide.with(getApplicationContext())
//                                            .asBitmap()
//                                            .placeholder(R.drawable.card_background) // shown while loading
//                                            .load(pageImage)
//                                            .into(binding.alertinsta.instaImg);
//
//                                    binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//
//                                    hideKeyboard();
//                                }else{
//                                    if(giveawayType.equals("18")){
//                                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
//                                        hideKeyboard();
//                                    }else{
//                                        binding.btnPrediction.setVisibility(View.VISIBLE);
//                                        binding.progressLoading.setVisibility(View.GONE);
//                                        binding.alertunderReview.underReview.setVisibility(View.VISIBLE);
//                                    }
//                                }
//                            }else {
//
//                                binding.alertinsta.alertInsta.setVisibility(View.VISIBLE);
//
//                                binding.alertinsta.instaTitle.setText(giveawayName);
//
//                                Glide.with(getApplicationContext())
//                                        .asBitmap()
//                                        .placeholder(R.drawable.card_background) // shown while loading
//                                        .load(pageImage)
//                                        .into(binding.alertinsta.instaImg);
//
//                                binding.alertinsta.instaDesc.setText("Follow "+giveawayName+" to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");
//
//                                hideKeyboard();
//                            }




                        }else if (channelType.equals("4")){
                            if (available("com.onewhistle.whistle")) {
                                // Toast.makeText(getApplicationContext(),"App Install", Toast.LENGTH_SHORT).show();
                                callPredictSave();
                            } else {
                                binding.alertinstall.alertAppinstall.setVisibility(View.VISIBLE);
                            }

                        }else{
                            binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                        }


                    }else if(giveawayType.equals("20")){



                            binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                            hideKeyboard();



                    }else{
                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
                    }


                }else{
                    showErrorMessage(getString(R.string.error_api));
                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);
                }

                //   Toast.makeText(getApplicationContext(),"New Join",Toast.LENGTH_SHORT).show();

            }

        });

    }

    private void checkJoinCount2() {


        apiPartcipantOwn = new ApiPartcipantOwn();
        apiPartcipantOwn.getparticipantOwn(giveawayId,saveduserID, 0, new ApiPartcipantOwn.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoParticipantOwn> modifiedList, int totalPage, String totalCount, String winFlag, String winnerUserId) {
                // binding.txtClickOwn.setText("Own ("+totalCount+")");

                if(giveawayType.equals("5") || giveawayType.equals("6")){

                    int gettotalCount = Integer.parseInt(totalCount);
                    if(gettotalCount >=1){

                        binding.predictagain.layoutPredict.setVisibility(View.GONE);
                        finish();
                    }else{
                        binding.predictagain.layoutPredict.setVisibility(View.VISIBLE);

                    }

                }else{

                    int gettotalCount = Integer.parseInt(totalCount);
                    if(gettotalCount >=4){

                        binding.predictagain.layoutPredict.setVisibility(View.GONE);
                        finish();
                    }else{
                        binding.predictagain.layoutPredict.setVisibility(View.VISIBLE);

                    }

                }



            }

            @Override
            public void onError(String errorCode) {
                if(errorCode.equals("400")){

                    binding.predictagain.layoutPredict.setVisibility(View.VISIBLE);
                }else{
                    showErrorMessage(getString(R.string.error_api));
                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);
                }

                //   Toast.makeText(getApplicationContext(),"New Join",Toast.LENGTH_SHORT).show();

            }

        });

    }


    private void checkJoinCountQR() {


        apiPartcipantOwn = new ApiPartcipantOwn();
        apiPartcipantOwn.getparticipantOwn(giveawayId,saveduserID, 0, new ApiPartcipantOwn.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoParticipantOwn> modifiedList, int totalPage, String totalCount, String winFlag, String winnerUserId) {
                // binding.txtClickOwn.setText("Own ("+totalCount+")");

                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                pdfOpen = true;


            }

            @Override
            public void onError(String errorCode) {
                if(errorCode.equals("400")){

                    if("1".equals(qrClicked)){

                        binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                        pdfOpen = true;

                    }else{

                        new AlertDialog.Builder(DetailActivity.this)
                                .setTitle("Scan QR to Join")
                                .setMessage("Ask the merchant to show the generated QR code so you can get access to join this giveaway.\n\nYou must fulfill the conditions set by the merchant")

                                // .setMessage("Only "+joinedCountSpcl+" out of "+contestTypeNine+" participants (50%) can join via the link. To participate in this giveaway, visit the shop and scan the QR code!")
                                .setPositiveButton("Scan Now", (dialog, which) -> {



                                    if (ContextCompat.checkSelfPermission(getApplicationContext(),
                                            Manifest.permission.CAMERA)
                                            == PackageManager.PERMISSION_GRANTED) {

                                        openScanner();
                                        hideKeyboard();

                                    } else {

                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
                                    }
                                })
                                .setNegativeButton("Cancel", (dialog, which) -> {
                                    // Cancel clicked
                                    dialog.dismiss();
                                })
                                .show();

                    }

                }else{
                    showErrorMessage(getString(R.string.error_api));
                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);
                }

                //   Toast.makeText(getApplicationContext(),"New Join",Toast.LENGTH_SHORT).show();

            }

        });

    }

    private void openScanner() {
        binding.alertqescan.qrscanLayout.setVisibility(View.VISIBLE);

    }

    private void checkRefferalsType11(String getbtnData) {

        apiReferrals = new APIReferrals();
        apiReferrals.getreferral(saveduserID, 0, new APIReferrals.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoReferral> modifiedList, String indirectCount, String directCount, int totalPage) {
                int referrals =Integer.parseInt(directCount);
                if(getbtnData.equals("1")){

                    if(referrals >= 5){

                        SharedPreferences sharedReveal1 = getSharedPreferences("reveal1", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editorReveal1 = sharedReveal1.edit();
                        editorReveal1.putString("reveal", "1");
                        editorReveal1.apply();

                        binding.revealTxt1.setText("Does not include the digit 9");
                        int tintColor = Color.parseColor("#FBEEEA");
                        binding.revealOne.setBackgroundTintList(ColorStateList.valueOf(tintColor));
                        binding.revealOneBtn.setTextColor(Color.parseColor("#FF5722"));
                        binding.revealOneBtn.setText("Code Revealed");

                    }else{

                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                        // ❌ Still need more
                        int remaining = 5 - referrals;

                        //int userCOunt = getuserCount + 1;
                        binding.alertfrnd.alertReferalrequire.setVisibility(View.VISIBLE);
                        binding.alertfrnd.alertReferalrequireTxt.setText("5 Referrals Required");
                        String text = "You need <b>"  + "5 referrals</b> to reveal"
                                +"the <b> clue. </b>"
                                + "You already have <b>" + directCount + " referrals</b> & need <b>"
                                + remaining + " more</b>";

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            binding.alertfrnd.alertReferalrequireSubtxt.setText(
                                    Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY)
                            );
                        } else {
                            binding.alertfrnd.alertReferalrequireSubtxt.setText(
                                    Html.fromHtml(text)
                            );
                        }

                    }

                }else  if(getbtnData.equals("2")){

                    if(referrals >= 10){

                        SharedPreferences sharedReveal2 = getSharedPreferences("reveal2", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editorReveal2 = sharedReveal2.edit();
                        editorReveal2.putString("reveal", "2");
                        editorReveal2.apply();

                        binding.revealTxt2.setText("Divisible by 3");
                        int tintColor = Color.parseColor("#FBEEEA");
                        binding.revealTwo.setBackgroundTintList(ColorStateList.valueOf(tintColor));
                        binding.revealTwoBtn.setTextColor(Color.parseColor("#FF5722"));
                        binding.revealTwoBtn.setText("Code Revealed");

                    }else{

                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                        // ❌ Still need more
                        int remaining = 10 - referrals;

                        //int userCOunt = getuserCount + 1;
                        binding.alertfrnd.alertReferalrequire.setVisibility(View.VISIBLE);
                        binding.alertfrnd.alertReferalrequireTxt.setText("10 Referrals Required");
                        String text = "You need <b>"  + "10 referrals</b> to reveal "
                                +"the<b> clue.</b>"
                                + "You already have <b>" + directCount + " referrals</b> & need <b>"
                                + remaining + " more</b>";

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            binding.alertfrnd.alertReferalrequireSubtxt.setText(
                                    Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY)
                            );
                        } else {
                            binding.alertfrnd.alertReferalrequireSubtxt.setText(
                                    Html.fromHtml(text)
                            );
                        }

                    }

                }else  if(getbtnData.equals("3")){

                    if(referrals >= 15){

                        SharedPreferences sharedReveal3 = getSharedPreferences("reveal3", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editorReveal3 = sharedReveal3.edit();
                        editorReveal3.putString("reveal", "3");
                        editorReveal3.apply();

                        binding.revealTxt3.setText("Not divisible by 5");
                        int tintColor = Color.parseColor("#FBEEEA");
                        binding.revealThree.setBackgroundTintList(ColorStateList.valueOf(tintColor));
                        binding.revealThreeBtn.setTextColor(Color.parseColor("#FF5722"));
                        binding.revealThreeBtn.setText("Code Revealed");

                    }else{

                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                        // ❌ Still need more
                        int remaining = 15 - referrals;

                        //int userCOunt = getuserCount + 1;
                        binding.alertfrnd.alertReferalrequire.setVisibility(View.VISIBLE);
                        binding.alertfrnd.alertReferalrequireTxt.setText("15 Referrals Required");
                        String text = "You need <b>"  + "15 referrals</b> to reveal "
                                +"the <b> clue.</b> "
                                + "You already have <b>" + directCount + " referrals</b> & need <b>"
                                + remaining + " more</b>";

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            binding.alertfrnd.alertReferalrequireSubtxt.setText(
                                    Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY)
                            );
                        } else {
                            binding.alertfrnd.alertReferalrequireSubtxt.setText(
                                    Html.fromHtml(text)
                            );
                        }

                    }

                }else{

                }

//                int count = getuserCount;
//                int referrals =Integer.parseInt(directCount);
//
//              if (count == 5) {
//
//
//
//                   binding.revealTxt1.setText("Does not include the digit 9");
//
//
//
//
//                }else if (count == 10) {
//
//
//
//                  callPredictSave();
//
//
//              }else if (count == 15) {
//
//
//
//                  callPredictSave();
//
//
//              } else if (count <= 20) {
//
//                    int requiredReferrals = count - 4;  // at 6 → 1, at 7 → 2, etc.
//                    if (referrals >= requiredReferrals) {
//                        //   showRewardAd();
//                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
//
//                    } else {
//                        binding.btnPrediction.setVisibility(View.VISIBLE);
//                        binding.progressLoading.setVisibility(View.GONE);
//                        // ❌ Still need more
//                        int remaining = requiredReferrals - referrals;
//
//                        int userCOunt = getuserCount + 1;
//                        binding.alertfrnd.alertReferalrequire.setVisibility(View.VISIBLE);
//                        binding.alertfrnd.alertReferalrequireTxt.setText(requiredReferrals+" Referrals Required");
//                        String text = "You need <b>" + requiredReferrals + " referrals</b> to submit <b>"
//                                + userCOunt + "th</b> prediction. "
//                                + "You already have <b>" + directCount + " referrals</b> & need <b>"
//                                + remaining + " more</b>";
//
//                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                            binding.alertfrnd.alertReferalrequireSubtxt.setText(
//                                    Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY)
//                            );
//                        } else {
//                            binding.alertfrnd.alertReferalrequireSubtxt.setText(
//                                    Html.fromHtml(text)
//                            );
//                        }
//
//                    }
//
//                } else {
//                    binding.btnPrediction.setVisibility(View.VISIBLE);
//                    binding.progressLoading.setVisibility(View.GONE);
//                    showErrorMessage("You can make only 20 predictions in this giveaway.");
//                }

            }

            @Override
            public void onError(String errorCode) {

                if(errorCode.equals("400")){

                    binding.alertfrnd.alertReferalrequire.setVisibility(View.VISIBLE);
                    binding.alertfrnd.alertReferalrequireTxt.setText("5 Referrals Required");
                    binding.alertfrnd.alertReferalrequireSubtxt.setText("You need 5 referrals to predict & win exciting prizes");
                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);

                }else{
                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);
                    showErrorMessage(getString(R.string.error_api));
                }



            }


        });
    }

    private void checkRefferals(int getuserCount) {

        apiReferrals = new APIReferrals();
        apiReferrals.getreferral(saveduserID, 0, new APIReferrals.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoReferral> modifiedList, String indirectCount, String directCount, int totalPage) {

                int count = getuserCount;
                int referrals =Integer.parseInt(directCount);

                if(giveawayType.equals("12")){


// Calculate expected directCount based on range
                    int expected = 0;

                    if (count >= 10) {
                        expected = ((count - 1) / 10); // 11-20→1, 21-30→2, 31-40→3
                    }

// Check match
                    if (referrals >= expected) {
                        callPredictSave();
                    } else {


                        binding.alertfrnd.alertReferalrequire.setVisibility(View.VISIBLE);
                        binding.alertfrnd.alertReferalrequireTxt.setText("1 Referral Required");
                        binding.alertfrnd.alertReferalrequireSubtxt.setText("You need 1 more referral to get 10 another prediction chances");
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);

                    }

                }else{

                    if (count == 10) {


                        // SHOW RATING FUNCTION
                        SharedPreferences ratingPreference = getApplicationContext().getSharedPreferences("ratingDone", Context.MODE_PRIVATE);
                        String savedRating = ratingPreference.getString("ratingValue", "");

                        if("1".equals(savedRating)){

                            callPredictSave();

                        }else{

                            binding.alertratings.alertRatingplay.setVisibility(View.VISIBLE);

                        }

                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);



                    }else if (count == 15) {


                        SharedPreferences shareAccess = getApplicationContext().getSharedPreferences("shareAccess", Context.MODE_PRIVATE);
                        String strAccess = shareAccess.getString("access", "");

                        if("1".equals(strAccess)){
                            callPredictSave();
                        }else{
                            binding.alertshareframe.alertUserLimitLayout.setVisibility(View.VISIBLE);

                        }
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);


                    } else if (count <= 19) {

//                    int requiredReferrals = count - 4;  // at 6 → 1, at 7 → 2, etc.
//                    if (referrals >= requiredReferrals) {
//                        //   showRewardAd();
//                        binding.alertwatchads.alertAdslayout.setVisibility(View.VISIBLE);
//
//                    } else {
//                        binding.btnPrediction.setVisibility(View.VISIBLE);
//                        binding.progressLoading.setVisibility(View.GONE);
//                        // ❌ Still need more
//                        int remaining = requiredReferrals - referrals;
//
//                        int userCOunt = getuserCount + 1;
//                        binding.alertfrnd.alertReferalrequire.setVisibility(View.VISIBLE);
//                        binding.alertfrnd.alertReferalrequireTxt.setText(requiredReferrals+" Referrals Required");
//                        String text = "You need <b>" + requiredReferrals + " referrals</b> to submit <b>"
//                                + userCOunt + "th</b> prediction. "
//                                + "You already have <b>" + directCount + " referrals</b> & need <b>"
//                                + remaining + " more</b>";
//
//                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                            binding.alertfrnd.alertReferalrequireSubtxt.setText(
//                                    Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY)
//                            );
//                        } else {
//                            binding.alertfrnd.alertReferalrequireSubtxt.setText(
//                                    Html.fromHtml(text)
//                            );
//                        }
//
//                    }

                        callPredictSave();

                    } else {
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                        showErrorMessage("You can make only 20 predictions in this giveaway.");
                    }

                }



            }

            @Override
            public void onError(String errorCode) {

                if(errorCode.equals("400")) {
                    // Handle error

                    int count = getuserCount;


                    if(giveawayType.equals("12")){


                        // Calculate expected directCount based on range
                        int expected = 0;

                        if (count >= 10) {
                            expected = ((count - 1) / 10); // 11-20→1, 21-30→2, 31-40→3
                        }

// Check match
                        if (0 >= expected) {
                            callPredictSave();
                        } else {

                            binding.alertfrnd.alertReferalrequire.setVisibility(View.VISIBLE);
                            binding.alertfrnd.alertReferalrequireTxt.setText("1 Referral Required");
                            binding.alertfrnd.alertReferalrequireSubtxt.setText("You need 1 more referral to get 10 another prediction chances");
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                        }

                    }else{
                        if (count == 10) {

                            // SHOW RATING FUNCTION
                            SharedPreferences ratingPreference = getApplicationContext().getSharedPreferences("ratingDone", Context.MODE_PRIVATE);
                            String savedRating = ratingPreference.getString("ratingValue", "");

                            if ("1".equals(savedRating)) {

                                callPredictSave();

                            } else {


                                binding.alertratings.alertRatingplay.setVisibility(View.VISIBLE);


                            }

                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                        } else if (count == 15) {

                            SharedPreferences shareAccess = getApplicationContext().getSharedPreferences("shareAccess", Context.MODE_PRIVATE);
                            String strAccess = shareAccess.getString("access", "");

                            if ("1".equals(strAccess)) {
                                callPredictSave();
                            } else {
                                binding.alertshareframe.alertUserLimitLayout.setVisibility(View.VISIBLE);

                            }
                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);

                            // SHOW SHARE FUNCTION


                        } else if (count <= 19) {

                            callPredictSave();

                        } else {

                            binding.btnPrediction.setVisibility(View.VISIBLE);
                            binding.progressLoading.setVisibility(View.GONE);
                            showErrorMessage("You can make only 20 in this giveaway.");

                        }

                    }





                }else{
                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);
                    showErrorMessage(getString(R.string.error_api));
                }



            }


        });

    }



    private void checkRevealAuto(String str1, String str2, String str3, String str4, String str5, int valueint) {

        int hintCount = 5-valueint;
        binding.alertreveallayout.alertReveal.setVisibility(View.VISIBLE);
        pdfOpen = true;

        if(hintCount == 1){

            binding.alertreveallayout.blurOtpView.setVisibility(View.VISIBLE);

            String inviter1 = str1;
            String[] parts = inviter1.split("@");
            referValue = parts[0]; // "2"
            clueValue = parts[1];

            checkRefferalsAuto1(referValue,clueValue);


        }else if(hintCount == 2){

            binding.alertreveallayout.blurOtpView.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView2.setVisibility(View.VISIBLE);

            String inviter1 = str1;
            String[] parts = inviter1.split("@");
            referValue = parts[0]; // "2"
            clueValue = parts[1];

            String inviter2 = str2;
            String[] parts2 = inviter2.split("@");
            referValue2 = parts2[0]; // "2"
            clueValue2 = parts2[1];

            checkRefferalsAuto1(referValue,clueValue);
            checkRefferalsAuto2(referValue,referValue2,clueValue,clueValue2);
            //  checkRefferalsAuto3(referValue,referValue2,referValue3,clueValue,clueValue2,clueValue3);
            //  checkRefferalsAuto4(referValue,referValue2,referValue3,referValue4,clueValue,clueValue2,clueValue3,clueValue4);
            //  checkRefferalsAuto5(referValue,referValue2,referValue3,referValue4,referValue5,clueValue,clueValue2,clueValue3,clueValue4,clueValue5);



        }else if(hintCount == 3){
            binding.alertreveallayout.blurOtpView.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView2.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView3.setVisibility(View.VISIBLE);

            String inviter1 = str1;
            String[] parts = inviter1.split("@");
            referValue = parts[0]; // "2"
            clueValue = parts[1];

            String inviter2 = str2;
            String[] parts2 = inviter2.split("@");
            referValue2 = parts2[0]; // "2"
            clueValue2 = parts2[1];

            String inviter3 = str3;
            String[] parts3 = inviter3.split("@");
            referValue3 = parts3[0]; // "2"
            clueValue3 = parts3[1];

            checkRefferalsAuto1(referValue,clueValue);
            checkRefferalsAuto2(referValue,referValue2,clueValue,clueValue2);
            checkRefferalsAuto3(referValue,referValue2,referValue3,clueValue,clueValue2,clueValue3);
            //  checkRefferalsAuto4(referValue,referValue2,referValue3,referValue4,clueValue,clueValue2,clueValue3,clueValue4);
            //   checkRefferalsAuto5(referValue,referValue2,referValue3,referValue4,referValue5,clueValue,clueValue2,clueValue3,clueValue4,clueValue5);



        }else if(hintCount == 4){

            binding.alertreveallayout.blurOtpView.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView2.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView3.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView4.setVisibility(View.VISIBLE);

            String inviter1 = str1;
            String[] parts = inviter1.split("@");
            referValue = parts[0]; // "2"
            clueValue = parts[1];

            String inviter2 = str2;
            String[] parts2 = inviter2.split("@");
            referValue2 = parts2[0]; // "2"
            clueValue2 = parts2[1];

            String inviter3 = str3;
            String[] parts3 = inviter3.split("@");
            referValue3 = parts3[0]; // "2"
            clueValue3 = parts3[1];

            String inviter4 = str4;
            String[] parts4 = inviter4.split("@");
            referValue4 = parts4[0]; // "2"
            clueValue4 = parts4[1];

            checkRefferalsAuto1(referValue,clueValue);
            checkRefferalsAuto2(referValue,referValue2,clueValue,clueValue2);
            checkRefferalsAuto3(referValue,referValue2,referValue3,clueValue,clueValue2,clueValue3);
            checkRefferalsAuto4(referValue,referValue2,referValue3,referValue4,clueValue,clueValue2,clueValue3,clueValue4);
            //  checkRefferalsAuto5(referValue,referValue2,referValue3,referValue4,referValue5,clueValue,clueValue2,clueValue3,clueValue4,clueValue5);


            // checkRefferalsAuto5(referValue5,clueValue5);

        }else if(hintCount == 5){

            binding.alertreveallayout.blurOtpView.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView2.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView3.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView4.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView5.setVisibility(View.VISIBLE);

            String inviter1 = str1;
            String[] parts = inviter1.split("@");
            referValue = parts[0]; // "2"
            clueValue = parts[1];

            String inviter2 = str2;
            String[] parts2 = inviter2.split("@");
            referValue2 = parts2[0]; // "2"
            clueValue2 = parts2[1];

            String inviter3 = str3;
            String[] parts3 = inviter3.split("@");
            referValue3 = parts3[0]; // "2"
            clueValue3 = parts3[1];

            String inviter4 = str4;
            String[] parts4 = inviter4.split("@");
            referValue4 = parts4[0]; // "2"
            clueValue4 = parts4[1];

            String inviter5 = str5;
            String[] parts5= inviter5.split("@");
            referValue5 = parts5[0]; // "2"
            clueValue5 = parts5[1];


            checkRefferalsAuto1(referValue,clueValue);
            checkRefferalsAuto2(referValue,referValue2,clueValue,clueValue2);
            checkRefferalsAuto3(referValue,referValue2,referValue3,clueValue,clueValue2,clueValue3);
            checkRefferalsAuto4(referValue,referValue2,referValue3,referValue4,clueValue,clueValue2,clueValue3,clueValue4);
            checkRefferalsAuto5(referValue,referValue2,referValue3,referValue4,referValue5,clueValue,clueValue2,clueValue3,clueValue4,clueValue5);


        }else{

            binding.alertreveallayout.blurOtpView.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView2.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView3.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView4.setVisibility(View.VISIBLE);
            binding.alertreveallayout.blurOtpView5.setVisibility(View.VISIBLE);

            String inviter1 = str1;
            String[] parts = inviter1.split("@");
            referValue = parts[0]; // "2"
            clueValue = parts[1];

            String inviter2 = str2;
            String[] parts2 = inviter2.split("@");
            referValue2 = parts2[0]; // "2"
            clueValue2 = parts2[1];

            String inviter3 = str3;
            String[] parts3 = inviter3.split("@");
            referValue3 = parts3[0]; // "2"
            clueValue3 = parts3[1];

            String inviter4 = str4;
            String[] parts4 = inviter4.split("@");
            referValue4 = parts4[0]; // "2"
            clueValue4 = parts4[1];

            String inviter5 = str5;
            String[] parts5= inviter5.split("@");
            referValue5 = parts5[0]; // "2"
            clueValue5 = parts5[1];

            checkRefferalsAuto1(referValue,clueValue);
            checkRefferalsAuto2(referValue,referValue2,clueValue,clueValue2);
            checkRefferalsAuto3(referValue,referValue2,referValue3,clueValue,clueValue2,clueValue3);
            checkRefferalsAuto4(referValue,referValue2,referValue3,referValue4,clueValue,clueValue2,clueValue3,clueValue4);
            checkRefferalsAuto5(referValue,referValue2,referValue3,referValue4,referValue5,clueValue,clueValue2,clueValue3,clueValue4,clueValue5);




        }

    }


    private void checkRefferalsAuto1(String referValue, String clueValue) {

        apiReferrals = new APIReferrals();
        apiReferrals.getreferral(saveduserID, 0, new APIReferrals.AuthResponseCallback() {

            @Override
            public void onError(String errorCode) {

                int referBackend = Integer.parseInt(referValue);
                callCount2(referValue);


            }

            @Override
            public void onSuccess(List<RepoReferral> modifiedList, String totalMyRefferal, String totalRecord, int totalPage) {
                int refferalValue = Integer.parseInt(totalRecord);

                int referBackend = Integer.parseInt(referValue);

                if(refferalValue >= referBackend){

                    binding.alertreveallayout.editOtpView.setText(clueValue);
                    binding.alertreveallayout.revealCode1.setVisibility(View.GONE);
                    // callCount(referValue,"","","","",totalRecord);

                }else{



                }

            }
        });
    }

    private void checkRefferalsAuto2(String referValue, String referValue2,String clueValue, String clueValue2) {

        apiReferrals = new APIReferrals();
        apiReferrals.getreferral(saveduserID, 0, new APIReferrals.AuthResponseCallback() {

            @Override
            public void onError(String errorCode) {

                int referBackend = Integer.parseInt(referValue);
                callCount2(referValue);

            }

            @Override
            public void onSuccess(List<RepoReferral> modifiedList, String totalMyRefferal, String totalRecord, int totalPage) {
                int refferalValue = Integer.parseInt(totalRecord);

                int referBackend2 = Integer.parseInt(referValue2);


                if(refferalValue >= referBackend2){

                    binding.alertreveallayout.editOtpView2.setText(clueValue2);
                    binding.alertreveallayout.revealCode2.setVisibility(View.GONE);
                    // callCount(referValue,referValue2,"","","",totalRecord);

                }else{



                }

            }
        });
    }

    private void checkRefferalsAuto3(String referValue,String referValue2, String referValue3, String clueValue, String clueValue2, String clueValue3) {

        apiReferrals = new APIReferrals();
        apiReferrals.getreferral(saveduserID, 0, new APIReferrals.AuthResponseCallback() {

            @Override
            public void onError(String errorCode) {

                int referBackend = Integer.parseInt(referValue3);
                callCount2(referValue);
                // callCounter++;
            }

            @Override
            public void onSuccess(List<RepoReferral> modifiedList, String totalMyRefferal, String totalRecord, int totalPage) {
                int refferalValue = Integer.parseInt(totalRecord);


                int referBackend3 = Integer.parseInt(referValue3);


                if(refferalValue >= referBackend3){

                    binding.alertreveallayout.editOtpView3.setText(clueValue3);
                    binding.alertreveallayout.revealCode3.setVisibility(View.GONE);
                    //  callCount(referValue,referValue2,referValue3,"","",totalRecord);

                }else{




                }

            }
        });
    }

    private void checkRefferalsAuto4(String referValue,String referValue2, String referValue3,String referValue4, String clueValue, String clueValue2, String clueValue3, String clueValue4) {

        apiReferrals = new APIReferrals();
        apiReferrals.getreferral(saveduserID, 0, new APIReferrals.AuthResponseCallback() {

            @Override
            public void onError(String errorCode) {

                int referBackend = Integer.parseInt(referValue);
                callCount2(referValue);
                //   callCounter++;
            }

            @Override
            public void onSuccess(List<RepoReferral> modifiedList, String totalMyRefferal, String totalRecord, int totalPage) {
                int refferalValue = Integer.parseInt(totalRecord);


                int referBackend4 = Integer.parseInt(referValue4);


                if(refferalValue >= referBackend4){

                    binding.alertreveallayout.editOtpView4.setText(clueValue4);
                    binding.alertreveallayout.revealCode4.setVisibility(View.GONE);
                    //  callCount(referValue,referValue2,referValue3,referValue4,"",totalRecord);
                }else{

                    //  conditionCheck("","","","4","",referBackend4);

                }

            }
        });
    }

    private void checkRefferalsAuto5(String referValue,String referValue2, String referValue3,String referValue4,String referValue5, String clueValue, String clueValue2, String clueValue3, String clueValue4, String clueValue5) {

        apiReferrals = new APIReferrals();
        apiReferrals.getreferral(saveduserID, 0, new APIReferrals.AuthResponseCallback() {

            @Override
            public void onError(String errorCode) {

                int referBackend = Integer.parseInt(referValue);

                callCount2(referValue);

            }

            @Override
            public void onSuccess(List<RepoReferral> modifiedList, String totalMyRefferal, String totalRecord, int totalPage) {
                int refferalValue = Integer.parseInt(totalRecord);


                int referBackend5 = Integer.parseInt(referValue5);

                if(refferalValue >= referBackend5){

                    binding.alertreveallayout.editOtpView5.setText(clueValue5);
                    binding.alertreveallayout.revealCode5.setVisibility(View.GONE);
                    //  callCount(referValue,referValue2,referValue3,referValue4,referValue5,totalRecord);

                }else{


                    //  conditionCheck("","","","","5",referBackend5);


                }

            }
        });
    }



    private void callCount(String i, String i1, String i2, String i3, String i4, String number) {


        binding.alertreveallayout.alertRevealTxt.setVisibility(View.GONE);

//        if(Integer.parseInt(i) >= Integer.parseInt(number)){
//
//        }else if(Integer.parseInt(i1) >= Integer.parseInt(number)){
//
//        }else if(Integer.parseInt(i2) >= Integer.parseInt(number)){
//
//        }else if(Integer.parseInt(i3) >= Integer.parseInt(number)){
//
//        }else if(Integer.parseInt(i4) >= Integer.parseInt(number)){
//
//        }else{
//
//
//        }
//
//
////        if(totalCount == 1){
////
////            String text = "You need <b>"+i1+"</b> referrals to get this <b>'2nd clue'</b> and boost your chances to win";
////            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
////                binding.alertreveallayout.alertRevealTxt.setText(
////                        Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY)
////                );
////            } else {
////                binding.alertreveallayout.alertRevealTxt.setText(
////                        Html.fromHtml(text)
////                );
////            }
////
////            binding.alertreveallayout.alertRevealTxt.setVisibility(View.VISIBLE);
////
////        }
//
//        if (binding.alertreveallayout.editOtpView.getText().toString().isEmpty()) {
//
//            String num1 = binding.alertreveallayout.editOtpView.getText().toString();
//
//        } else if (binding.alertreveallayout.editOtpView2.getText().toString().isEmpty()) {
//
//            String num2 = binding.alertreveallayout.editOtpView2.getText().toString();
//
//        } else if (binding.alertreveallayout.editOtpView3.getText().toString().isEmpty()) {
//
//            String num3 = binding.alertreveallayout.editOtpView3.getText().toString();
//
//        } else if (binding.alertreveallayout.editOtpView4.getText().toString().isEmpty()) {
//
//            String num4 = binding.alertreveallayout.editOtpView4.getText().toString();
//
//        } else if (binding.alertreveallayout.editOtpView5.getText().toString().isEmpty()) {
//
//            String num5 = binding.alertreveallayout.editOtpView5.getText().toString();
//
//        } else {
//
//        }

    }

    private int parseSafe(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0; // default value
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0; // fallback if not a number
        }
    }


    private void callCount2(String i) {

        String text = "You need <b>"+i+"</b> referral to get this <b>'1st clue'</b> and boost your chances to win";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            binding.alertreveallayout.alertRevealTxt.setText(
                    Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY)
            );
        } else {
            binding.alertreveallayout.alertRevealTxt.setText(
                    Html.fromHtml(text)
            );
        }

        binding.alertreveallayout.alertRevealTxt.setVisibility(View.VISIBLE);
    }


    private void callPredictionCountdown(String giveawayEndDate, String giveawayServerDate) {

        SimpleDateFormat originalDateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        String dateString1 = giveawayServerDate;
        String dateString2 = giveawayEndDate;

        try {
            Date date1 = originalDateFormat.parse(dateString1);
            Date date2 = originalDateFormat.parse(dateString2);

            long differenceInSeconds = TimeUnit.MILLISECONDS.toSeconds(date2.getTime() - date1.getTime());

// cancel any previous timer for this holder to avoid multiple timers when views are recycled
            if (countDownTimer != null) {
                countDownTimer.cancel();
                countDownTimer = null;
            }
            long millisUntilFinished = differenceInSeconds * 1000;

            countDownTimer = new CountDownTimer(millisUntilFinished, 1000) {
                @Override
                public void onTick(long remainingMillis) {
                    // Use integer math on seconds to avoid TimeUnit complexity
                    long totalSeconds = remainingMillis / 1000L;
                    long hours = totalSeconds / 3600L;
                    long minutes = (totalSeconds % 3600L) / 60L;
                    long seconds = totalSeconds % 60L;

                    // Format with leading zeros
                    String strHours = String.format("%02d", hours);
                    String strMinutes = String.format("%02d", minutes);
                    String strSeconds = String.format("%02d", seconds);

                    // Set text in each TextView
                    binding.textViewHourTens.setText(strHours);
                    binding.textViewMinutesTens.setText(strMinutes);
                    binding.textViewSecondsTens.setText(strSeconds);

                    // Optionally hide hours TextView if zero:
                    // holder.binding.textViewHourTens.setVisibility(hours > 0 ? View.VISIBLE : View.GONE);
                }

                @Override
                public void onFinish() {

                    binding.giveawaytimer.setVisibility(View.GONE);
                    binding.giveawayended.setVisibility(View.VISIBLE);

                }
            }.start();
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void loadparticipantAll(String unqiueId,String userId, int pageId) {

        if (pageId > limitValue) {
            binding.progressCircular.setVisibility(View.GONE);
            return;
        }

        apiPartcipantAll = new ApiPartcipantAll();
        apiPartcipantAll.getparticipantAll(unqiueId,userId, pageId, new ApiPartcipantAll.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoParticipantAll> modifiedList,int totalPage, String totalCount, String uniqueCount) {

                binding.progressCircular.setVisibility(View.GONE);
                binding.txtClickAll.setText("All ("+totalCount+")");
                binding.leaderBoardTitle.setVisibility(View.VISIBLE);
                binding.alertNodata.nodataError.setVisibility(View.GONE);
                binding.alertNodataown.nodataError.setVisibility(View.GONE);

                if (pageId == 0) {
                    // Clear the adapter data if it's the first page
                    if (adapterLeaderBoard != null) {
                        adapterLeaderBoard.getData().clear();
                    }
                }

                if (adapterLeaderBoard == null) {

                    adapterLeaderBoard = new AdapterParticipantAll(getApplicationContext(),modifiedList,giveawayType);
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
                binding.txtClickAll.setText("All");
                if(errorCode.equals("400")){
                    //  binding.participantCount.setText("Participant");
                    binding.leaderBoardTitle.setVisibility(View.GONE);
                    binding.alertNodata.nodataError.setVisibility(View.VISIBLE);
                    binding.alertNodataown.nodataError.setVisibility(View.GONE);

                    binding.progressCircular.setVisibility(View.GONE);

                }else{

                    showErrorMessage(getString(R.string.error_api));

                }


            }



        });
    }

    private void loadparticipantOverAll(String unqiueId,String userId, int pageId) {

        apiPartcipantAll = new ApiPartcipantAll();
        apiPartcipantAll.getparticipantAll(unqiueId,"0", pageId, new ApiPartcipantAll.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoParticipantAll> modifiedList,int totalPage, String totalCount, String uniqueCount) {

                //binding.participantCount.setText("("+totalCount+")");
                // binding.participantCount.setText("Participation ("+totalCount+") \uD83D\uDC65 (" +uniqueCount +")");
                binding.participantCount.setText("Participations ("+totalCount+")");

                if(giveawayType.equals("18")){

                    binding.invalidCount.setText(joinedCountSpcl);

                }else  if(giveawayType.equals("20")){

                    binding.invalidCount.setText(visitorJoined);

                }else{

                    binding.invalidCount.setText(uniqueCount);

                }


            }

            @Override
            public void onError(String errorCode) {
                binding.participantCount.setText("Participations (0)");

                if(giveawayType.equals("18")){

                    binding.invalidCount.setText("0");

                }else{

                    binding.invalidCount.setText("0");

                }


            }



        });
    }

    private void loadparticipantOwn(String unqiueId,String userId, int pageId,String loadValue) {

        if (pageId > limitValue) {
            binding.ownProgressbar.setVisibility(View.GONE);
            return;
        }

        apiPartcipantOwn = new ApiPartcipantOwn();
        apiPartcipantOwn.getparticipantOwn(unqiueId,userId, pageId, new ApiPartcipantOwn.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoParticipantOwn> modifiedList, int totalPage, String totalCount, String  winFlag, String winnerUserId) {
                binding.leaderboardTitle.setText("My Participation ("+totalCount+")");
                binding.ownProgressbar.setVisibility(View.GONE);


                int getCount = Integer.parseInt(totalCount);

                if(loadValue.equals("0")){

                    if(getCount == 0){
                        binding.ownList.setVisibility(View.GONE);
                    }else{
                        binding.ownList.setVisibility(View.VISIBLE);
                        binding.downarrowimage.setVisibility(View.GONE);
                        binding.uparrowimage.setVisibility(View.VISIBLE);
                        binding.recyclerViewLeaderboardown.setVisibility(View.VISIBLE);
                        binding.ownProgressbar.setVisibility(View.GONE);
                    }
                }else{

                    binding.ownList.setVisibility(View.VISIBLE);
                    binding.downarrowimage.setVisibility(View.GONE);
                    binding.uparrowimage.setVisibility(View.VISIBLE);
                    binding.ownProgressbar.setVisibility(View.GONE);
                }


//                if(getCount>=5){
//                    binding.leaderViewmore.setVisibility(View.VISIBLE);
//                }else{
//                    binding.leaderViewmore.setVisibility(View.GONE);
//                }

                binding.downarrowimage.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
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

                    adapterLeaderBoardOwn = new AdapterParticipantOwnLive(getApplicationContext(),modifiedList);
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
                binding.leaderboardTitle.setText("My Participation (0)");
                binding.ownList.setVisibility(View.VISIBLE);
                binding.downarrowimage.setVisibility(View.VISIBLE);
                binding.uparrowimage.setVisibility(View.GONE);
                binding.ownProgressbar.setVisibility(View.GONE);
                //   binding.ownList.setVisibility(View.GONE);
                if(errorCode.equals("400")){
                    // binding.participantCount.setText("Participant");

                }else{

                    showErrorMessage(getString(R.string.error_api));

                }

            }



        });
    }

//    private void loadparticipantOverOwn(String unqiueId, String userId, int pageId) {
//
//
//        apiPartcipantOwn = new ApiPartcipantOwn();
//        apiPartcipantOwn.getparticipantOwn(unqiueId, userId, pageId, new ApiPartcipantOwn.AuthResponseCallback() {
//
//            @Override
//            public void onSuccess(List<RepoParticipantOwn> modifiedList, int totalPage, String totalCount) {
//                binding.txtClickOwn.setText("Own (" + totalCount + ")");
//
//
//            }
//
//            @Override
//            public void onError(String errorCode) {
//                binding.txtClickOwn.setText("Own");
//
//            }
//
//
//        });
//    }
//


    private void showErrorMessage(String content) {

        binding.alerterror.errorNotify.setAnimation(slideDown);
        binding.alerterror.errorNotify.setVisibility(View.VISIBLE);
        binding.alerterror.errorMessage.setText(content);
        binding.alerterror.errorNotify.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.apptheme));
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.alerterror.errorNotify.setVisibility(View.GONE);
            }
        }, 4000);
    }


    private void referralShare() {

        BitmapDrawable bitmapDrawable;


        String code = savedinviteCode;
        String shareLink = "https://play.google.com/store/apps/details?id=com.trezzo.giveaway&referrer=tracking_id%3D" + code;

        binding.alertfrnd.alertReferalrequire.setVisibility(View.GONE);
        bitmapDrawable = (BitmapDrawable) binding.shareimage.getDrawable();

        if(giveawayType.equals("8") || giveawayType.equals("9") || giveawayType.equals("10")){



//            if(giveawayType.equals("8")){
//
//                prizeValue = "#iPhone17";
//
//            }else  if(giveawayType.equals("9")){
//
//                prizeValue = "₹1,00,000";
//
//            }else{
//
//                prizeValue = "₹50 Rupees";
//
//            }
//
//            if(winInviter.equals("2")){
//                ODITeam = team2Name;
//            }else{
//                ODITeam = team1Name;
//            }
//
//            shareContent = "✨✨ Trezzo Predict & Win "+prizeValue+" Daily — Absolutely FREE! ✨\n\n" +
//
//
//                    "\uD83C\uDFCF Today’s Match: "+team1Name +" Vs "+team2Name+"\n" +
//                    "\uD83C\uDFAF Your Challenge: Predict Team "+ODITeam+"’s Total Runs\n\n"+
//
//                    "\uD83D\uDCB0 Win "+prizeValue+" if your prediction is correct!\n" +
//                    "\uD83D\uDCA1 Get 3 FREE predictions every match + extra chances through referrals!\n" +
//                    "\uD83D\uDCA5 No deposits, no risks — just fun predictions & real rewards!\n\n"+
//
//                    "\uD83C\uDF81 Daily Mega Prizes:\n" +
//                            "\uD83D\uDCF1 iPhone 17\n" +
//                            "\uD83D\uDCF1 Samsung Galaxy Fold6\n" +
//                            "\uD83D\uDCFA Sony 55\" BRAVIA 2 TV\n\n"+
//
//                    "\uD83D\uDC49 Join now on Trezzo and try your luck today!\n" +
//                    shareLink;
//
//
//            takeScreenshot();

            try {
                // 1) Capture bitmap of root view
                View rootView = getWindow().getDecorView().getRootView();
                Bitmap screenshot = captureView(rootView);

                // 2) Save to cache and get shareable Uri
                Uri imageUri = saveBitmapToCacheAndGetUri(screenshot);

                if (imageUri != null) {
                    // 3) Share to WhatsApp (or chooser)
                    shareImageToWhatsAppOrChooser(imageUri);
                } else {
                    Toast.makeText(DetailActivity.this, "Failed to save screenshot", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(DetailActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }


        }else{
            shareContent = "✨ Trezzo Predict & Win iPhone17 Daily for FREE ✨\n" +


                    "1. Predict 5 Digit Winning Code\n" +
                    "2. Download the \uD83D\uDD12Locked PDF contains Winning Code\n" +
                    "3. Password will be revealed by end of the day, so you can cross-check the winner's code!\n" +
                    "4. You can enter multiple predictions to boost your chances!\n" +
                    "5. \uD83D\uDCA1Daily 5 predictions free + more chances based on referrals\n" +
                    "6. \uD83C\uDFC6100% FREE! No Deposits! Just Predict & Win\n\n" +
                    "\uD83C\uDF81 Daily Prizes will be:\n" +
                    "\uD83D\uDCF1 iPhone 17\n" +
                    "\uD83D\uDCF1 Samsung Galaxy Fold6\n" +
                    "\uD83D\uDCFA Sony 55\" BRAVIA 2 TV\n\n" +

                    "\uD83D\uDC49 Join now on trezzo and try your luck today!\n" +
                    shareLink;

            Bitmap bitmap = bitmapDrawable.getBitmap();
            Uri uri = getmageToShare(bitmap);
            Intent intent = new Intent(Intent.ACTION_SEND);

            // putting uri of image to be shared
            intent.putExtra(Intent.EXTRA_STREAM, uri);

            // adding text to share
            intent.putExtra(Intent.EXTRA_TEXT, shareContent);

            // Add subject Here
            intent.putExtra(Intent.EXTRA_SUBJECT, "Subject Here");

            // setting type to image
            intent.setType("image/png");

            // calling startactivity() to share
            startActivity(Intent.createChooser(intent, "Share Via"));

        }





    }

    private void referralShare2() {
        String shareContent;
        BitmapDrawable bitmapDrawable;

        String code = savedinviteCode;
        String shareLink = "https://play.google.com/store/apps/details?id=com.trezzo.giveaway&referrer=tracking_id%3D" + code;

        binding.alertfrnd.alertReferalrequire.setVisibility(View.GONE);
        bitmapDrawable = (BitmapDrawable) binding.shareimage.getDrawable();


        if(giveawayType.equals("8") || giveawayType.equals("9") || giveawayType.equals("10")){



            if(giveawayType.equals("8")){

                prizeValue = "#iPhone17";

            }else  if(giveawayType.equals("9")){

                prizeValue = "₹"+contestTypeNine;

            }else{

                prizeValue = "₹"+contestTypeNine+" Rupees";

            }

            if(winInviter.equals("2")){
                ODITeam = team2Name;
            }else{
                ODITeam = team1Name;
            }

            shareContent = "✨✨ Trezzo Predict & Win "+prizeValue+" Daily — Absolutely FREE! ✨\n\n" +


                    "\uD83C\uDFCF Today’s Match: "+team1Name +" Vs "+team2Name+"\n" +
                    "\uD83C\uDFAF Your Challenge: Predict Team "+ODITeam+"’s Total Runs\n\n"+

                    "\uD83D\uDCB0 Win "+prizeValue+" if your prediction is correct!\n" +
                    "\uD83D\uDCA1 Get 3 FREE predictions every match + extra chances through referrals!\n" +
                    "\uD83D\uDCA5 No deposits, no risks — just fun predictions & real rewards!\n\n"+

                    "\uD83C\uDF81 Daily Mega Prizes:\n" +
                    "\uD83D\uDCF1 iPhone 17\n" +
                    "\uD83D\uDCF1 Samsung Galaxy Fold6\n" +
                    "\uD83D\uDCFA Sony 55\" BRAVIA 2 TV\n\n"+

                    "\uD83D\uDC49 Join now on Trezzo and try your luck today!\n" +
                    shareLink;


        }else{

            shareContent = "✨ Trezzo Predict & Win iPhone17 Daily for FREE ✨\n" +
                    "1. Predict 5 Digit Winning Code\n" +
                    "2. Download the 🔒Locked PDF contains Winning Code\n" +
                    "3. Password will be revealed by end of the day, so you can cross-check the winner's code!\n" +
                    "4. You can enter multiple predictions to boost your chances!\n" +
                    "5. 💡Daily 5 predictions free + more chances based on referrals\n" +
                    "6. 🏆100% FREE! No Deposits! Just Predict & Win\n\n" +
                    "🎁 Daily Prizes will be:\n" +
                    "📱 iPhone 17\n" +
                    "📱 Samsung Galaxy Fold6\n" +
                    "📺 Sony 55\" BRAVIA 2 TV\n\n" +
                    "👉 Join now on trezzo and try your luck today!\n" +
                    shareLink;



        }

        Bitmap bitmap = bitmapDrawable.getBitmap();
        Uri uri = getmageToShare(bitmap);

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/png");

        // Image to share
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        // Text to share
        intent.putExtra(Intent.EXTRA_TEXT, shareContent);
        intent.putExtra(Intent.EXTRA_SUBJECT, "Trezzo Giveaway");

        // 🔹 Set WhatsApp package to share directly
        intent.setPackage("com.whatsapp");

        try {
            startActivity(intent);
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "WhatsApp is not installed on your device", Toast.LENGTH_SHORT).show();
        }



    }


    private Uri getmageToShare(Bitmap bitmap) {
        File imagefolder = new File(getApplicationContext().getCacheDir(), "images");
        Uri uri = null;
        try {
            imagefolder.mkdirs();
            File file = new File(imagefolder, "shared_image.png");
            FileOutputStream outputStream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, outputStream);
            outputStream.flush();
            outputStream.close();
            uri = FileProvider.getUriForFile(getApplicationContext(), "com.trezzo.giveaway.fileprovider", file);
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
        return uri;

    }


    private  void  CallYoutube(){
        binding.alertyoutube.alertYoutube.setVisibility(View.GONE);
        binding.btnPrediction.setVisibility(View.VISIBLE);
        binding.progressLoading.setVisibility(View.GONE);


        String url = pageLink;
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

        SharedPreferences sharedytubeTri = getSharedPreferences("ytube"+giveawayId, Context.MODE_PRIVATE);
        SharedPreferences.Editor editorytubeTri = sharedytubeTri.edit();
        editorytubeTri.putString("trigger", "1");
        editorytubeTri.apply();

    }

    private  void  CallInstagram(){
        binding.alertinsta.alertInsta.setVisibility(View.GONE);
        binding.btnPrediction.setVisibility(View.VISIBLE);
        binding.progressLoading.setVisibility(View.GONE);


        String url = pageLink;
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


        SharedPreferences sharedinstaTri = getSharedPreferences("insta"+giveawayId, Context.MODE_PRIVATE);
        SharedPreferences.Editor editorinstaTri = sharedinstaTri.edit();
        editorinstaTri.putString("trigger", "1");
        editorinstaTri.apply();



    }

    private  void  CallAppInstall(){
        binding.alertinstall.alertAppinstall.setVisibility(View.GONE);
        binding.btnPrediction.setVisibility(View.VISIBLE);
        binding.progressLoading.setVisibility(View.GONE);

        SharedPreferences sharedInstallTrigger = getSharedPreferences("InstallTrigger", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorInstallTrigger = sharedInstallTrigger.edit();
        editorInstallTrigger.putString("trigger", "1");
        editorInstallTrigger.apply();

        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("market://details?id=" + "com.onewhistle.whistle"));
            startActivity(intent);

        } catch (Exception e) {
            // If the Play Store app is not available, open the Play Store website
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=" + "com.onewhistle.whistle"));
            startActivity(intent);
        }


    }



    @Override
    protected void onResume() {
        super.onResume();
        mCodeScanner.startPreview();

        binding.btnRefer.setVisibility(View.VISIBLE);
        binding.progressRefer.setVisibility(View.GONE);

        CallSplitFunction2();
        hideKeyboard();
        binding.editOtpView.clearFocus();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                loadparticipantOverAll(giveawayId,saveduserID,0);

                loadparticipantOwn(giveawayId,saveduserID,0,"0");
                //   loadparticipantOverOwn(giveawayId,saveduserID,0);

                binding.clickAll.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.themeblack));
                binding.txtClickAll.setTextColor(Color.WHITE);
                binding.clickOwn.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(),R.color.tooglebtn));
                binding.txtClickOwn.setTextColor(Color.parseColor("#222936"));


                //RATING FUNCTION
                SharedPreferences ratingTriggered = getApplicationContext().getSharedPreferences("ratingTriggered", Context.MODE_PRIVATE);
                String savedTrigger = ratingTriggered.getString("ratingClicked", "");

                if("1".equals(savedTrigger)){
                    binding.layoutVerified.setVisibility(View.VISIBLE);

                    if (ratingPreference == null) {
                        ratingPreference = getSharedPreferences("ratingDone", MODE_PRIVATE);
                    }

                    if (isRedirected) {

                        if (startTime > 0) { // Ensure startTime is valid
                            long endTime = System.currentTimeMillis();
                            long timeSpent = (endTime - startTime) / 1000; // Convert milliseconds to seconds

                            if (timeSpent > 10) {
                                SharedPreferences.Editor editorRAting = ratingPreference.edit();
                                editorRAting.putString("ratingValue", String.valueOf("1"));
                                editorRAting.apply();
                                callPredictSave();
                                binding.layoutVerified.setVisibility(View.GONE);
                            } else {
                                binding.layoutVerified.setVisibility(View.GONE);
                                //  Toast.makeText(getApplicationContext(), "Time spent: " + timeSpent + " seconds.", Toast.LENGTH_SHORT).show();
                            }
                        }



                        isRedirected = false; // Reset flag
                    }else{
                        binding.layoutVerified.setVisibility(View.GONE);
                    }

                }
            }
        }, 500);




        //  loadparticipantOwn(giveawayId,saveduserID,0);


        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File pdfFile = new File(downloadsDir, checkPdf);

        if (pdfFile.exists()) {

            binding.pdfTxt.setText("View PDF");
            binding.pdfTxt.setTextColor(Color.parseColor("#E70505"));
            binding.pdfDownload.setBackgroundResource(R.drawable.corner_button5);


            // Get the existing layout params
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) binding.pdfImg.getLayoutParams();
            params.leftMargin = 15;

            LinearLayout.LayoutParams params2 = (LinearLayout.LayoutParams) binding.pdfTxt.getLayoutParams();
            params2.rightMargin = 15;

            binding.pdfImg.setLayoutParams(params);
            binding.pdfTxt.setLayoutParams(params2);


        } else {

            binding.pdfTxt.setText("Download PDF");
            binding.pdfDownload.setBackgroundResource(R.drawable.corner_button4);

        }




        if(giveawayType.equals("15")){

            if(channelType.equals("1")){

                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                String languageName = sharedLanguage.getString("languageName", "");
                String languageID = sharedLanguage.getString("languagePosition", "");

                if (languageID == null || languageID.equals("") || languageID.equals("Choose language")) {

                    binding.alertLanguage.chooseLanguage.setVisibility(View.VISIBLE);

                }else{

                    binding.alertLanguage.chooseLanguage.setVisibility(View.GONE);

                }

            }else  if(channelType.equals("2")){

                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                String languageName = sharedLanguage.getString("languageName", "");
                String languageID = sharedLanguage.getString("languagePosition", "");

                if (languageID == null || languageID.equals("") || languageID.equals("Choose language")) {

                    binding.alertLanguage.chooseLanguage.setVisibility(View.VISIBLE);

                }else{

                    binding.alertLanguage.chooseLanguage.setVisibility(View.GONE);

                }

            }
        }else  if(giveawayType.equals("16")){

            if(channelType.equals("1")){

                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                String languageName = sharedLanguage.getString("languageName", "");
                String languageID = sharedLanguage.getString("languagePosition", "");

                if (languageID == null || languageID.equals("") || languageID.equals("Choose language")) {

                    binding.alertLanguage.chooseLanguage.setVisibility(View.VISIBLE);

                }else{

                    binding.alertLanguage.chooseLanguage.setVisibility(View.GONE);

                }

            }else  if(channelType.equals("2")){

                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                String languageName = sharedLanguage.getString("languageName", "");
                String languageID = sharedLanguage.getString("languagePosition", "");

                if (languageID == null || languageID.equals("") || languageID.equals("Choose language")) {

                    binding.alertLanguage.chooseLanguage.setVisibility(View.VISIBLE);

                }else{

                    binding.alertLanguage.chooseLanguage.setVisibility(View.GONE);

                }

            }
        }else  if(giveawayType.equals("17")){

            if(channelType.equals("1")){

                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                String languageName = sharedLanguage.getString("languageName", "");
                String languageID = sharedLanguage.getString("languagePosition", "");

                if (languageID == null || languageID.equals("") || languageID.equals("Choose language")) {

                    binding.alertLanguage.chooseLanguage.setVisibility(View.VISIBLE);

                }else{

                    binding.alertLanguage.chooseLanguage.setVisibility(View.GONE);

                }

            }else  if(channelType.equals("2")){

                SharedPreferences sharedLanguage = getSharedPreferences("languageSelected", Context.MODE_PRIVATE);
                String languageName = sharedLanguage.getString("languageName", "");
                String languageID = sharedLanguage.getString("languagePosition", "");

                if (languageID == null || languageID.equals("") || languageID.equals("Choose language")) {

                    binding.alertLanguage.chooseLanguage.setVisibility(View.VISIBLE);

                }else{

                    binding.alertLanguage.chooseLanguage.setVisibility(View.GONE);

                }

            }
        }
        SharedPreferences sharedInstallTriggerPref = getApplicationContext().getSharedPreferences("InstallTrigger", Context.MODE_PRIVATE);
        String checkTrigger = sharedInstallTriggerPref.getString("trigger", "");

        if(checkTrigger.equals("1")){

            //Check App Download
            if (available("com.onewhistle.whistle")) {

                // Toast.makeText(getApplicationContext(),"App Install", Toast.LENGTH_SHORT).show();
                callPredictSave();
                SharedPreferences sharedInstallTrigger = getSharedPreferences("InstallTrigger", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorInstallTrigger = sharedInstallTrigger.edit();
                editorInstallTrigger.putString("trigger", "0");
                editorInstallTrigger.apply();

            } else {
                Toast.makeText(getApplicationContext(),"App Not Install", Toast.LENGTH_SHORT).show();
                SharedPreferences sharedInstallTrigger = getSharedPreferences("InstallTrigger", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorInstallTrigger = sharedInstallTrigger.edit();
                editorInstallTrigger.putString("trigger", "0");
                editorInstallTrigger.apply();
            }

        }else{


        }

        SharedPreferences sharedinstaTri = getSharedPreferences("insta"+giveawayId, Context.MODE_PRIVATE);
        String instaTrigger = sharedinstaTri.getString("trigger", "");

        if(instaTrigger.equals("1")){

            callPredictSave();
            binding.layoutVerified.setVisibility(View.GONE);
            binding.btnPrediction.setVisibility(View.VISIBLE);
            binding.progressLoading.setVisibility(View.GONE);

            SharedPreferences sharedInstaFollow = getSharedPreferences("instaFollow", Context.MODE_PRIVATE);
            SharedPreferences.Editor editorInstaFollow = sharedInstaFollow.edit();
            editorInstaFollow.putString("trigger", "1");
            editorInstaFollow.apply();

            SharedPreferences sharedinstaTri2 = getSharedPreferences("insta"+giveawayId, Context.MODE_PRIVATE);
            SharedPreferences.Editor editorinstaTri2 = sharedinstaTri2.edit();
            editorinstaTri2.putString("trigger", "0");
            editorinstaTri2.apply();

            hideKeyboard();

        }

        SharedPreferences sharedytubeTri = getSharedPreferences("ytube"+giveawayId, Context.MODE_PRIVATE);
        String ytubeTrigger = sharedytubeTri.getString("trigger", "");

        if(ytubeTrigger.equals("1")){

            callPredictSave();
            binding.layoutVerified.setVisibility(View.GONE);
            binding.btnPrediction.setVisibility(View.VISIBLE);
            binding.progressLoading.setVisibility(View.GONE);

            SharedPreferences sharedYoutubeFollow = getSharedPreferences("youtubeFollow"+giveawayId, Context.MODE_PRIVATE);
            SharedPreferences.Editor editorYoutubeFollow = sharedYoutubeFollow.edit();
            editorYoutubeFollow.putString("trigger", "1");
            editorYoutubeFollow.apply();

            SharedPreferences sharedytubeTri1 = getSharedPreferences("ytube"+giveawayId, Context.MODE_PRIVATE);
            SharedPreferences.Editor editorytubeTri2 = sharedytubeTri1.edit();
            editorytubeTri2.putString("trigger", "0");
            editorytubeTri2.apply();


//            binding.alertyoutube.alertYoutube.setVisibility(View.VISIBLE);
//            binding.alertyoutube.alertYoutubeBtn.setVisibility(View.GONE);
//            binding.alertyoutube.yousharescreen.setVisibility(View.VISIBLE);
//
//            binding.alertyoutube.ytubeTitle.setText(giveawayName);
//
//            Glide.with(getApplicationContext())
//                    .asBitmap()
//                    .placeholder(R.drawable.card_background) // shown while loading
//                    .load(pageImage)
//                    .into(binding.alertyoutube.ytubeImg);
//
//            binding.alertyoutube.ytubeDesc.setText("Subscribe " +giveawayName+ " to unlock your next prediction! Simple, fun, and rewarding — start predicting now.");

        }



        //REVEAL
        SharedPreferences sharedReveal1 = getApplicationContext().getSharedPreferences("reveal1", Context.MODE_PRIVATE);
        String reveal1 = sharedReveal1.getString("reveal", "");

        SharedPreferences sharedReveal2 = getApplicationContext().getSharedPreferences("reveal2", Context.MODE_PRIVATE);
        String reveal2 = sharedReveal2.getString("reveal", "");

        SharedPreferences sharedReveal3 = getApplicationContext().getSharedPreferences("reveal3", Context.MODE_PRIVATE);
        String reveal3 = sharedReveal3.getString("reveal", "");

        if(reveal1.equals("1")){
            binding.revealTxt1.setText("Does not include the digit 9");
            int tintColor = Color.parseColor("#FBEEEA");
            binding.revealOne.setBackgroundTintList(ColorStateList.valueOf(tintColor));
            binding.revealOneBtn.setTextColor(Color.parseColor("#FF5722"));
            binding.revealOneBtn.setText("Code Revealed");
        }else{

        }

        if(reveal2.equals("1")){
            binding.revealTxt2.setText("Divisible by 3");
            int tintColor = Color.parseColor("#FBEEEA");
            binding.revealTwo.setBackgroundTintList(ColorStateList.valueOf(tintColor));
            binding.revealTwoBtn.setTextColor(Color.parseColor("#FF5722"));
            binding.revealTwoBtn.setText("Code Revealed");
        }else{

        }

        if(reveal3.equals("1")){
            binding.revealTxt3.setText("Not divisible by 5");
            int tintColor = Color.parseColor("#FBEEEA");
            binding.revealThree.setBackgroundTintList(ColorStateList.valueOf(tintColor));
            binding.revealThreeBtn.setTextColor(Color.parseColor("#FF5722"));
            binding.revealThreeBtn.setText("Code Revealed");
        }else{

        }







    }

    private boolean available(String name) {
        boolean available = true;
        try {
            getPackageManager().getPackageInfo(name, 0);
        } catch (PackageManager.NameNotFoundException e) {
            available = false;
        }
        return available;
    }


    @Override
    public void onPause() {
        super.onPause();
        mCodeScanner.releaseResources();
        if(onDownloadComplete != null){
            unregisterReceiver(onDownloadComplete);
            onDownloadComplete = null;
        }
    }

    //ADS
    private void loadRewardedAd(){



        RewardedAd.load(
                this,
                getResources().getString(R.string.live_rewarded_ad),
                adRequest,
                new RewardedAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull RewardedAd ads) {

                        rewardedAd = ads;

                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {

                        rewardedAd = null;




                    }


                });
        // [END load_ad]

    }

    private void showRewardAd(){

        if(rewardedAd == null){

            //  callPredictSave();

            if(adsChooser.equals("4")){

                if (mInterstitial != null) {

                    mInterstitial.show(DetailActivity.this);

                }else{
                    callPredictSave();
                }

            }   else{

                callPredictSave();

            }



            return;
        }

        rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {

            @Override
            public void onAdClicked() {
                super.onAdClicked();
            }

            @Override
            public void onAdDismissedFullScreenContent() {
                rewardedAd = null;
                callPredictSave();
                binding.editOtpView.setOTP("");
                binding.editOtpView.clearFocus();

                binding.editOtpView2.setOTP("");
                binding.editOtpView2.clearFocus();

                binding.editOtpView3.setOTP("");
                binding.editOtpView3.clearFocus();

                binding.editOtpView4.setOTP("");
                binding.editOtpView4.clearFocus();

                binding.editOtpView5.setOTP("");
                binding.editOtpView5.clearFocus();

                binding.editOtpView6.setOTP("");
                binding.editOtpView6.clearFocus();

                binding.editOtpViewScore1.setOTP("");
                binding.editOtpViewScore1.clearFocus();

                binding.editOtpViewScore2.setOTP("");
                binding.editOtpViewScore2.clearFocus();

                hideKeyboard();


                binding.alertwatchads.alertAdslayout.setVisibility(View.GONE);
                binding.alertwatchads.progressLoading.setVisibility(View.GONE);
                binding.alertwatchads.alertAdsBtn.setVisibility(View.VISIBLE);



            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                rewardedAd = null;
                //callPredictSave();
                if(adsChooser.equals("4")){

                    if (mInterstitial != null) {

                        mInterstitial.show(DetailActivity.this);

                    }else{
                        callPredictSave();
                    }

                }   else{

                    callPredictSave();

                }


            }

            @Override
            public void onAdShowedFullScreenContent() {
                super.onAdShowedFullScreenContent();
//                Toast.makeText(DetailActivity.this, "onAdShowedFullScreenContent", Toast.LENGTH_SHORT)
//                        .show();
            }


            @Override
            public void onAdImpression() {
                super.onAdImpression();
            }

        });

        rewardedAd.show(this, new OnUserEarnedRewardListener() {
            @Override
            public void onUserEarnedReward(@NonNull RewardItem rewardItem) {

            }
        });
    }

    private void callPredictSave() {

        binding.alertwatchads.progressLoading.setVisibility(View.GONE);
        binding.alertwatchads.alertAdsBtn.setVisibility(View.VISIBLE);

        apiGiveawayJoin = new ApiGiveawayJoin();
        apiGiveawayJoin.getJoinResponse(giveawayId,saveduserID,getOTP,accessVisitorCreator, new ApiGiveawayJoin.AuthResponseCallback() {

            @Override
            public void onSuccess(String responseCode, String credited) {
                //binding.alertsuccess.alertPrediction.setVisibility(View.VISIBLE);

                qrClicked ="0";

                String getDate = todayDate;
                    SharedPreferences prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("last_click_date", todayDate);
                    editor.apply();



                if(giveawayType.equals("15") || giveawayType.equals("16")|| giveawayType.equals("17")){
                    creatorRewards = "0";
                }

                if(giveawayType.equals("20")){
                    callFollowerRequest(saveduserID, createdbyID);

                    //Increment Count
                    if ("1".equals(accessVisitorCreator)){
                        binding.progressHolder.setVisibility(View.VISIBLE);
                        binding.progressBar2.setProgress(Integer.parseInt(joinedCountSpcl));
                        binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                        binding.joinedUser.setText(joinedCountSpcl+" Customers");
                        binding.joinedUserFill.setText(userLimit);

                        // binding.progressVisitor.setVisibility(View.VISIBLE);
                        int visJoined = Integer.parseInt(visitorJoined) + 1;
                        binding.progressVisitor.setProgress(visJoined);
                        binding.progressVisitor.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#FF3D00")));
                        binding.visitorUser.setText(String.valueOf(visJoined)+" Visitors");
                        binding.visitorsFill.setText(visitorLimit);

                        binding.progressBar2.setMax(Integer.parseInt(userLimit));
                        binding.progressVisitor.setMax(Integer.parseInt(visitorLimit));

                    }else{
                        int cusJoined = Integer.parseInt(joinedCountSpcl)+1;
                        binding.progressHolder.setVisibility(View.VISIBLE);
                        binding.progressBar2.setProgress(cusJoined);
                        binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                        binding.joinedUser.setText(String.valueOf(cusJoined)+" Customers");
                        binding.joinedUserFill.setText(userLimit);

                        // binding.progressVisitor.setVisibility(View.VISIBLE);
                        int visJoined = Integer.parseInt(visitorJoined) + 1;
                        binding.progressVisitor.setProgress(visJoined);
                        binding.progressVisitor.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#FF3D00")));
                        binding.visitorUser.setText(String.valueOf(visJoined)+" Visitors");
                        binding.visitorsFill.setText(visitorLimit);

                        binding.progressBar2.setMax(Integer.parseInt(userLimit));
                        binding.progressVisitor.setMax(Integer.parseInt(visitorLimit));
                    }

                }
               // Toast.makeText(getApplicationContext(),accessVisitorCreator,Toast.LENGTH_SHORT).show();

                callMyProfile(saveduserID,credited);
                binding.editOtpView.setOTP("");
                binding.editOtpView.clearFocus();

                binding.editOtpView2.setOTP("");
                binding.editOtpView2.clearFocus();

                binding.editOtpView3.setOTP("");
                binding.editOtpView3.clearFocus();

                binding.editOtpView4.setOTP("");
                binding.editOtpView4.clearFocus();

                binding.editOtpView5.setOTP("");
                binding.editOtpView5.clearFocus();

                binding.editOtpView6.setOTP("");
                binding.editOtpView6.clearFocus();


                binding.editRun1.setText("");
                binding.editRun1.clearFocus();

                binding.editRun2.setText("");
                binding.editRun2.clearFocus();

                binding.editWicket1.setText("");
                binding.editWicket1.clearFocus();

                binding.editWicket2.setText("");
                binding.editWicket2.clearFocus();

                binding.editOtpViewScore1.setOTP("");
                binding.editOtpViewScore1.clearFocus();

                binding.editOtpViewScore2.setOTP("");
                binding.editOtpViewScore2.clearFocus();

                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);


                APIRewardRequest apiRewardRequest = new APIRewardRequest();
                apiRewardRequest.requestReward(saveduserID, new APIRewardRequest.AuthResponseCallback() {

                    @Override
                    public void onSuccess() {
                    }

                    @Override
                    public void onError(String errorCode) {
                    }
                });






            }
            @Override
            public void onError(String responseCode, String message) {

                if(responseCode.equals("400")){

                    creatorRewards = "0";
                    if(message.equals("Contest is completed")){

                        //  binding.alertads.adLayout.setVisibility(View.GONE);

                        showErrorMessage("Giveaway ended \uD83C\uDF81 Don’t worry — there are more giveaways to join!");

                    }else  if(message.equals("Ticket Blance is not available")){

                        //  binding.alertads.adLayout.setVisibility(View.GONE);
                      //  binding.alertXp.alertXp.setVisibility(View.VISIBLE);
                        showErrorMessage("Required spots filled, Giveaway will be completed soon");

                    }else  if(message.equals("You have already joined")){


                        showErrorMessage("You already joined 'Assured' giveaway from this channel.");

                    }else  if(message.equals("joined on this type")){

                            binding.alerttrezz.alertTrezzLay.setVisibility(View.VISIBLE);
                    }else{

                        Intent intent = getIntent();
                        overridePendingTransition(0, 0);
                        finish();
                        overridePendingTransition(0, 0);
                        startActivity(intent);
                        overridePendingTransition(0, 0);
                        // binding.alertads.adLayout.setVisibility(View.GONE);
                        showErrorMessage(getString(R.string.error_api));
                    }



                }else{
                    Intent intent = getIntent();
                    overridePendingTransition(0, 0);
                    finish();
                    overridePendingTransition(0, 0);
                    startActivity(intent);
                    overridePendingTransition(0, 0);
                    // binding.alertads.adLayout.setVisibility(View.GONE);
                    showErrorMessage(getString(R.string.error_api));
                }


            }
        });
    }



    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.editOtpView.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editOtpView2.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editOtpView3.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editOtpView4.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editOtpView5.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editOtpView6.getWindowToken(), 0);

            imm.hideSoftInputFromWindow(binding.editRun1.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editRun2.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editWicket1.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editWicket2.getWindowToken(), 0);

            imm.hideSoftInputFromWindow(binding.editOtpViewScore1.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editOtpViewScore2.getWindowToken(), 0);
        }
    }


    //SHARE IMAGE VERFIY
    private void openImagePicker() {
        // Build an ACTION_PICK intent targeted at the media store
        Intent galleryPick = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryPick.setType("image/*");

        // Add a generic content chooser as an alternative
        Intent chooseAny = new Intent(Intent.ACTION_GET_CONTENT).setType("image/*");

        // Wrap both in a chooser so the user can pick the source
        Intent chooser = Intent.createChooser(galleryPick, "Select Image");
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{ chooseAny });

        // Launch via Activity Result API
        pickImageLauncher.launch(chooser);
    }


    private void openImagePickerInsta() {
        // Build an ACTION_PICK intent targeted at the media store
        Intent galleryPick = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryPick.setType("image/*");

        // Add a generic content chooser as an alternative
        Intent chooseAny = new Intent(Intent.ACTION_GET_CONTENT).setType("image/*");

        // Wrap both in a chooser so the user can pick the source
        Intent chooser = Intent.createChooser(galleryPick, "Select Image");
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{ chooseAny });

        // Launch via Activity Result API
        pickImageLauncherInsta.launch(chooser);
    }

    private void openImagePickerYoutube() {
        // Build an ACTION_PICK intent targeted at the media store
        Intent galleryPick = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryPick.setType("image/*");

        // Add a generic content chooser as an alternative
        Intent chooseAny = new Intent(Intent.ACTION_GET_CONTENT).setType("image/*");

        // Wrap both in a chooser so the user can pick the source
        Intent chooser = Intent.createChooser(galleryPick, "Select Image");
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{ chooseAny });

        // Launch via Activity Result API
        pickImageLauncherYoutube.launch(chooser);
    }



    private void handlePickedImage(Uri uri) {
        // Optionally preview the selection (kept disabled as in your original)
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            // Bitmap bmp = BitmapFactory.decodeStream(stream);
            // preview.setImageBitmap(bmp);
        } catch (Exception ignored) {
            // swallow preview errors just like before
        }

        runTextRecognition(uri);
    }

    private void runTextRecognition(Uri imageUri) {
        // Prepare the ML Kit input and kick off OCR
        try {
            InputImage input = InputImage.fromFilePath(this, imageUri);
            TextRecognizer ocr = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

            ocr.process(input)
                    .addOnSuccessListener(this::processTextResult)
                    .addOnFailureListener(err -> updateStatus("OCR failed", ""));
        } catch (Exception ex) {
            updateStatus("Failed to prepare image", "");
        }
    }

    private void handlePickedImageInsta(Uri uri) {
        // Optionally preview the selection (kept disabled as in your original)
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            // Bitmap bmp = BitmapFactory.decodeStream(stream);
            // preview.setImageBitmap(bmp);
        } catch (Exception ignored) {
            // swallow preview errors just like before
        }

        runTextRecognitionInsta(uri);
    }

    private void runTextRecognitionInsta(Uri imageUri) {
        // Prepare the ML Kit input and kick off OCR
        try {
            InputImage input = InputImage.fromFilePath(this, imageUri);
            TextRecognizer ocr = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

            ocr.process(input)
                    .addOnSuccessListener(this::processTextResultInsta)
                    .addOnFailureListener(err ->updateStatusInsta("0"));
        } catch (Exception ex) {
            updateStatusInsta("0");
        }
    }


    private void handlePickedImageYoutube(Uri uri) {
        // Optionally preview the selection (kept disabled as in your original)
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            // Bitmap bmp = BitmapFactory.decodeStream(stream);
            // preview.setImageBitmap(bmp);
        } catch (Exception ignored) {
            // swallow preview errors just like before
        }

        runTextRecognitionYoutube(uri);
    }

    private void runTextRecognitionYoutube(Uri imageUri) {
        // Prepare the ML Kit input and kick off OCR
        try {
            InputImage input = InputImage.fromFilePath(this, imageUri);
            TextRecognizer ocr = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

            ocr.process(input)
                    .addOnSuccessListener(this::processTextResultYoutube)
                    .addOnFailureListener(err -> updateStatusYoutube("0"));
        } catch (Exception ex) {
            updateStatusYoutube("0");
        }
    }
    private void processTextResult(Text visionText) {
        final String KEYWORD_PHRASE = "Trezzo";
        final Pattern timePattern = Pattern.compile("\\b(\\d{1,2}:\\d{2}\\s?(?:AM|PM|am|pm)?)\\b");
        final Pattern keywordFlexible = Pattern.compile("Trezzo", Pattern.CASE_INSENSITIVE);

        List<String> results = new ArrayList<>();

        // 1) Normalize the aggregate OCR text to make searching reliable
        String all = visionText.getText();
        if (all == null) all = "";
        String normalizedAll = all
                .replace('\u00A0', ' ')
                .replaceAll("[\\p{C}]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        // 2) Count occurrences on the full text (helps catch cross-line cases)
        int totalMatches = 0;
        Matcher sweep = keywordFlexible.matcher(normalizedAll);
        while (sweep.find()) totalMatches++;

        // 3) Walk each block, search in a per-block normalized buffer, then map to lines for bbox + time
        for (Text.TextBlock block : visionText.getTextBlocks()) {
            List<Text.Line> lines = block.getLines();
            if (lines == null || lines.isEmpty()) continue;

            // Build a block string with explicit newlines as separators
            StringBuilder buf = new StringBuilder();
            for (Text.Line ln : lines) {
                String t = ln.getText();
                if (t == null) t = "";
                buf.append(t.replace('\u00A0', ' ').replaceAll("[\\p{C}]", " "))
                        .append("\n");
            }
            String blockRaw = buf.toString();
            String blockNorm = blockRaw.replaceAll("\\s+", " ").trim();

            Matcher km = keywordFlexible.matcher(blockNorm);
            while (km.find()) {
                // Locate which lines overlap the normalized match region by scanning with an accumulator
                int nStart = km.start();
                int nEnd = km.end();

                int acc = 0;
                int startIdx = -1, endIdx = -1;

                for (int i = 0; i < lines.size(); i++) {
                    String lt = lines.get(i).getText();
                    if (lt == null) lt = "";
                    String lnNorm = lt.replace('\u00A0', ' ').replaceAll("[\\p{C}]", " ")
                            .replaceAll("\\s+", " ").trim();
                    int len = lnNorm.length();

                    int segStart = acc;
                    int segEnd = acc + len;

                    if (len > 0 && segEnd >= nStart && segStart <= nEnd) {
                        if (startIdx == -1) startIdx = i;
                        endIdx = i;
                    }
                    acc = segEnd + 1; // account for the newline separator we inserted
                }

                // Fallback mapping: look per-line for the literal phrase if the overlap approach failed
                if (startIdx == -1) {
                    String needle = KEYWORD_PHRASE.toLowerCase(Locale.ENGLISH);
                    for (int i = 0; i < lines.size(); i++) {
                        String lt = lines.get(i).getText();
                        if (lt != null && lt.toLowerCase(Locale.ENGLISH).contains(needle)) {
                            startIdx = endIdx = i;
                            break;
                        }
                    }
                    if (startIdx == -1) { // still nothing? pick first line to avoid NPE and move on
                        startIdx = 0;
                        endIdx = Math.min(lines.size() - 1, 0);
                    }
                }

                // Merge the bounding boxes across the affected lines
                Rect union = null;
                for (int i = startIdx; i <= endIdx; i++) {
                    Rect r = lines.get(i).getBoundingBox();
                    if (r == null) continue;
                    union = (union == null) ? new Rect(r) : unionRects(union, r);
                }
                if (union == null) union = block.getBoundingBox();

                // Try to find a time associated with this keyword occurrence
                String timeFound = null;

                // (a) Same line(s)
                for (int i = startIdx; i <= endIdx && timeFound == null; i++) {
                    String t = lines.get(i).getText();
                    if (t == null) continue;
                    Matcher tm = timePattern.matcher(t);
                    if (tm.find()) timeFound = tm.group(1);
                }

                // (b) Nearest line to the right on roughly the same Y
                if (timeFound == null) {
                    int cy = centerY(union);
                    int tol = Math.max(10, union.height() / 2);
                    int bestDx = Integer.MAX_VALUE;
                    Text.Line nearest = null;

                    for (Text.Line other : lines) {
                        Rect ob = other.getBoundingBox();
                        if (ob == null) continue;
                        int oy = centerY(ob);
                        if (Math.abs(oy - cy) <= tol && ob.left >= union.right - 10) {
                            int dx = ob.left - union.right;
                            if (dx < bestDx) {
                                bestDx = dx;
                                nearest = other;
                            }
                        }
                    }

                    if (nearest != null) {
                        Matcher m2 = timePattern.matcher(String.valueOf(nearest.getText()));
                        if (m2.find()) {
                            timeFound = m2.group(1);
                        } else {
                            // (c) Block-level sweep as ultimate fallback inside this block
                            Matcher m3 = timePattern.matcher(String.valueOf(block.getText()));
                            if (m3.find()) timeFound = m3.group(1);
                        }
                    }
                }

                // (d) Wider vertical neighborhood inside the block
                if (timeFound == null) {
                    int cy = centerY(union);
                    int tol = Math.max(10, union.height() / 2) * 2;
                    for (Text.Line cand : lines) {
                        Rect box = cand.getBoundingBox();
                        if (box == null) continue;
                        if (Math.abs(centerY(box) - cy) <= tol) {
                            Matcher m4 = timePattern.matcher(String.valueOf(cand.getText()));
                            if (m4.find()) {
                                timeFound = m4.group(1);
                                break;
                            }
                        }
                    }
                }

                // Collect the final per-occurrence record
                StringBuilder entry = new StringBuilder();
                entry.append("Keyword found: \"").append(KEYWORD_PHRASE).append("\"")
                        .append("  |  time: ")
                        .append(timeFound != null ? timeFound : "(NOT FOUND)")
                        .append(" | bbox: ").append(rectToString(union));
                results.add(entry.toString());
            }
        }

        // 4) Try to capture a status-bar style time near the top-left
        String cornerTime = findTopLeftTime(visionText, timePattern);

        // 5) If the full-text count differs from mapped detections, we intentionally do nothing visible
        //    (kept silent as in your original logging-only behavior)

        // 6) Report through your existing UI hook
        if (results.isEmpty()) {
            updateStatus("No occurrences of keyword found", cornerTime == null ? "" : cornerTime);
        } else {
            for (String s : results) Log.d(TAG, s);
            updateStatus(String.valueOf(results.size()), cornerTime == null ? "" : cornerTime);
        }
    }


    private void processTextResultInsta(Text visionText) {

        final String KEYWORD_PHRASE1 = "Follo...";
        final String KEYWORD_PHRASE2 = "Follow...";
        final String KEYWORD_PHRASE3 = "Followi...";
        final String KEYWORD_PHRASE4 = "Follo..";
        final String KEYWORD_PHRASE5 = "Follow..";
        final String KEYWORD_PHRASE6 = "Followi..";
        final String KEYWORD_PHRASE7 = "Following";

        final String KEYWORD_PHRASE_NAME = giveawayName;

        if (visionText == null) {
            updateStatusInsta("0");
            return;
        }

        // Normalize full OCR text
        String all = visionText.getText();
        if (all == null) all = "";

        String normalizedAll = all
                .replace('\u00A0', ' ')
                .replaceAll("[\\p{C}]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        // Count NAME once (e.g. "Chennai" or giveawayName)
        final Pattern keywordName = Pattern.compile(
                "\\b" + Pattern.quote(KEYWORD_PHRASE_NAME) + "\\b",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
        );

        Matcher matchName = keywordName.matcher(normalizedAll);
        int countName = 0;
        while (matchName.find()) countName++;


        // Check phrases one by one: 1–4 need countFollowing == 1, 5 needs == 2
        String[] phrases = {
                KEYWORD_PHRASE1,
                KEYWORD_PHRASE2,
                KEYWORD_PHRASE3,
                KEYWORD_PHRASE4,
                KEYWORD_PHRASE5,
                KEYWORD_PHRASE6,
                KEYWORD_PHRASE7
        };

        for (int i = 0; i < phrases.length; i++) {
            String phrase = phrases[i];

            Pattern keywordFollowing = Pattern.compile(
                    "\\b" + Pattern.quote(phrase) + "(?:\\.\\.\\.|…)?(?=\\s|$)"
            );



            Matcher matchFollowing = keywordFollowing.matcher(normalizedAll);
            int countFollowing = 0;
            while (matchFollowing.find()) countFollowing++;



            if (countFollowing == 1 && countName >= 1) {
                updateStatusInsta("1");
                // showErrorMessage("Success");
                binding.layoutVerified.setVisibility(View.GONE);
                return;
            }


        }

        // If nothing matched
        updateStatusInsta("0");
    }


//    private void processTextResultInsta(Text visionText) {
//
//        final String KEYWORD_PHRASE1 = "Follo...";
//        final String KEYWORD_PHRASE2 = "Follow...";
//        final String KEYWORD_PHRASE3 = "Followi...";
//        final String KEYWORD_PHRASE4 = "Followin...";
//        final String KEYWORD_PHRASE5 = "Following";
//
//        final String KEYWORD_PHRASE_NAME = giveawayName;
//
//            final Pattern keywordFollowing = Pattern.compile(
//                    "\\b" + Pattern.quote(KEYWORD_PHRASE) + "\\b",
//                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
//            );
//
//            final Pattern keywordName = Pattern.compile(
//                    "\\b" + Pattern.quote(KEYWORD_PHRASE_NAME) + "\\b",
//                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
//            );
//
//            if (visionText == null) {
//                updateStatusInsta("0");
//                return;
//            }
//
//            // Normalize full OCR text
//            String all = visionText.getText();
//
    ////        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
    ////        ClipData clip = ClipData.newPlainText("label", all);
    ////        clipboard.setPrimaryClip(clip);
//
//        if (all == null) all = "";
//            String normalizedAll = all
//                    .replace('\u00A0', ' ')
//                    .replaceAll("[\\p{C}]", " ")
//                    .replaceAll("\\s+", " ")
//                    .trim();
//
//            // Count "Following"
//            Matcher matchFollowing = keywordFollowing.matcher(normalizedAll);
//            int countFollowing = 0;
//            while (matchFollowing.find()) countFollowing++;
//
//            // Count "Chennai"
//            Matcher matchName = keywordName.matcher(normalizedAll);
//            int countName = 0;
//            while (matchName.find()) countName++;
//
//            // === Your logic: example ===
//            // If there are exactly 2 "Following" and at least 1 "Chennai"
//            if (countFollowing == 2 && countName >= 1) {
//                updateStatusInsta("1");
//                return;
//            }
//
//            updateStatusInsta("0");
//        }



    private void processTextResultYoutube(Text visionText) {
        final String KEYWORD_PHRASE = "Subscribed";
        final String KEYWORD_PHRASE_NAME = giveawayName;

        final Pattern keywordSubscribed = Pattern.compile(
                Pattern.quote(KEYWORD_PHRASE),
                Pattern.CASE_INSENSITIVE
        );

        final Pattern keywordName = Pattern.compile(
                Pattern.quote(KEYWORD_PHRASE_NAME),
                Pattern.CASE_INSENSITIVE
        );

        if (visionText == null) {
            updateStatusYoutube("0");
            return;
        }

        // 1) Normalize all OCR text
        String all = visionText.getText();
        if (all == null) all = "";
        String normalizedAll = all
                .replace('\u00A0', ' ')
                .replaceAll("[\\p{C}]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        // Count occurrences in entire text
        int countSubscribed = 0;
        Matcher m1 = keywordSubscribed.matcher(normalizedAll);
        while (m1.find()) countSubscribed++;

        int countName = 0;
        Matcher m2 = keywordName.matcher(normalizedAll);
        while (m2.find()) countName++;

        // MAIN DECISION LOGIC
        // Example: At least 1 "Subscribed" AND at least 1 "Chennai"
        if (countSubscribed >= 1 && countName >= 1) {
            updateStatusYoutube("1");
            return;
        }

        // 2) Fallback per text block
        boolean foundSubscribed = false;
        boolean foundName = false;

        for (Text.TextBlock block : visionText.getTextBlocks()) {
            if (block == null) continue;

            List<Text.Line> lines = block.getLines();
            if (lines == null || lines.isEmpty()) continue;

            StringBuilder buf = new StringBuilder();
            for (Text.Line ln : lines) {
                String t = ln == null ? "" : ln.getText();
                buf.append(
                        t == null ? "" :
                                t.replace('\u00A0', ' ')
                                        .replaceAll("[\\p{C}]", " ")
                ).append("\n");
            }

            String blockNorm = buf.toString().replaceAll("\\s+", " ").trim();

            if (keywordSubscribed.matcher(blockNorm).find()) {
                foundSubscribed = true;
            }
            if (keywordName.matcher(blockNorm).find()) {
                foundName = true;
            }
        }

        updateStatusYoutube(
                (foundSubscribed && foundName) ? "1" : "0"
        );
    }

    private void updateStatusInsta(String number) {
        if(number.equals("1")){
            callPredictSave();
            binding.layoutVerified.setVisibility(View.GONE);
            binding.btnPrediction.setVisibility(View.VISIBLE);
            binding.progressLoading.setVisibility(View.GONE);

            SharedPreferences sharedInstaFollow = getSharedPreferences("instaFollow", Context.MODE_PRIVATE);
            SharedPreferences.Editor editorInstaFollow = sharedInstaFollow.edit();
            editorInstaFollow.putString("trigger", "1");
            editorInstaFollow.apply();

            //  showErrorMessage("Macth Found");


        }else{
            // Toast.makeText(getApplicationContext(), "Invalid ScreenShot, Please check the screenshot and share again", Toast.LENGTH_SHORT).show();
            showErrorMessage("Invalid ScreenShot, Please check the screenshot and share again");
            binding.layoutVerified.setVisibility(View.GONE);
            binding.btnPrediction.setVisibility(View.VISIBLE);
            binding.progressLoading.setVisibility(View.GONE);
        }
    }

    private void updateStatusYoutube(String number) {
        if(number.equals("1")){
            callPredictSave();
            binding.layoutVerified.setVisibility(View.GONE);
            binding.btnPrediction.setVisibility(View.VISIBLE);
            binding.progressLoading.setVisibility(View.GONE);

            SharedPreferences sharedYoutubeFollow = getSharedPreferences("youtubeFollow"+giveawayId, Context.MODE_PRIVATE);
            SharedPreferences.Editor editorYoutubeFollow = sharedYoutubeFollow.edit();
            editorYoutubeFollow.putString("trigger", "1");
            editorYoutubeFollow.apply();

        }else{
            // Toast.makeText(getApplicationContext(), "Invalid ScreenShot, Please check the screenshot and share again", Toast.LENGTH_SHORT).show();
            showErrorMessage("Invalid ScreenShot, Please check the screenshot and share again");
            binding.layoutVerified.setVisibility(View.GONE);
            binding.btnPrediction.setVisibility(View.VISIBLE);
            binding.progressLoading.setVisibility(View.GONE);
        }
    }


    private Rect unionRects(Rect a, Rect b) {
        if (a == null) return b == null ? null : new Rect(b);
        if (b == null) return new Rect(a);
        Rect out = new Rect();
        out.left   = Math.min(a.left,   b.left);
        out.top    = Math.min(a.top,    b.top);
        out.right  = Math.max(a.right,  b.right);
        out.bottom = Math.max(a.bottom, b.bottom);
        return out;
    }

    private void updateStatus(String count, String time) {
        if (parseIntSafe(count) >= 5 && time != null) {
            try {
                // Define formats
                SimpleDateFormat fmt12 = new SimpleDateFormat("h:mm a", Locale.ENGLISH);
                SimpleDateFormat fmt24 = new SimpleDateFormat("HH:mm", Locale.ENGLISH);
                SimpleDateFormat fmtIso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.ENGLISH);

                Date parsedTime = null;

                // Attempt 12h first
                try {
                    parsedTime = fmt12.parse(time);
                } catch (ParseException e1) {
                    // Then 24h
                    try {
                        Date t24 = fmt24.parse(time);
                        if (t24 != null) parsedTime = fmt12.parse(fmt12.format(t24));
                    } catch (ParseException e2) {
                        // Finally ISO
                        try {
                            Date tIso = fmtIso.parse(time);
                            if (tIso != null) parsedTime = fmt12.parse(fmt12.format(tIso));
                        } catch (ParseException e3) {
                            Toast.makeText(getApplicationContext(), "Invalid Time Format", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                }

                if (parsedTime == null) {
                    Toast.makeText(getApplicationContext(), "Time parsing failed.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Device now in 12h baseline
                Date now = new Date();
                String nowStr12 = fmt12.format(now);
                Date deviceTime = fmt12.parse(fmt12.format(fmt24.parse(nowStr12)));

                // Normalize parsed time via 12h->string->24h->back to Date pattern to mirror your original flow
                SimpleDateFormat fmt12pad = new SimpleDateFormat("hh:mm a", Locale.ENGLISH);
                String parsedStr12 = fmt12pad.format(parsedTime);
                Date canonicalParsed = fmt12pad.parse(fmt12pad.format(fmt24.parse(parsedStr12)));

                // Compare minutes difference
                long deltaMs = Math.abs(deviceTime.getTime() - canonicalParsed.getTime());
                long deltaMin = deltaMs / (60_000);

                if (deltaMin > 5) {
                    infoLimitError("Screenshot is invalid. Please try uploading a new screenshot.");
                } else {
                    binding.layoutVerified.setVisibility(View.GONE);

                    // LIMIT USER JOINING
                    SharedPreferences sp = getSharedPreferences("shareAccess", MODE_PRIVATE);
                    sp.edit().putString("access", "1").apply();

                    callPredictSave();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                Toast.makeText(getApplicationContext(), "Error: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
            }

        } else if ("No image selected".equals(count)) {
            infoLimitError("No image selected");

        } else if ("OCR failed".equals(count)) {
            infoLimitError("OCR failed, Try again");

        } else if ("Failed to prepare image".equals(count)) {
            infoLimitError("Failed to prepare image, Try again");

        } else if ("No occurrences of keyword found".equals(count)) {
            infoLimitError("You have not shared with 5 users. Please share and continue.");

        } else {
            int needed = 5 - parseIntSafe(count);
            infoLimitError("You need to share with " + needed + " more users. Please share and continue.");
        }
    }

    private void infoLimitError(String content) {
        binding.layoutVerified.setVisibility(View.GONE);
        showErrorMessage(content);
    }

    private int centerY(Rect r) {
        if (r == null) return 0;
        return r.top + (r.height() / 2);
    }

    private String rectToString(Rect r) {
        if (r == null) return "null";
        return "[" + r.left + "," + r.top + "," + r.right + "," + r.bottom + "]";
    }

    // Find the visually top-left time-looking string
    private String findTopLeftTime(Text visionText, Pattern timePattern) {
        String pick = null;
        Rect pickBox = null;

        for (Text.TextBlock block : visionText.getTextBlocks()) {
            for (Text.Line line : block.getLines()) {
                String t = line.getText();
                if (t == null) continue;

                Matcher m = timePattern.matcher(t);
                if (!m.find()) continue;

                String candidate = m.group(1);
                Rect box = line.getBoundingBox();

                if (box == null) {
                    if (pick == null) pick = candidate;
                    continue;
                }

                if (pickBox == null
                        || box.top < pickBox.top
                        || (box.top == pickBox.top && box.left < pickBox.left)) {
                    pick = candidate;
                    pickBox = new Rect(box);
                }
            }
        }
        return pick;
    }

    // small helper to avoid NumberFormatException crashes on bad input
    private int parseIntSafe(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return -1; }
    }




    //UNITS ADS
    @Override
    public void onInitializationComplete() {
        Log.v(TAG, "Unity Ads initialization complete");
        //  runOnUiThread(() -> Toast.makeText(this, "UnityAds initialized", Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onInitializationFailed(com.unity3d.ads.UnityAds.UnityAdsInitializationError error, String message) {
        Log.e(TAG, "Unity Ads initialization failed with error: [" + error + "] " + message);
        //  runOnUiThread(() -> Toast.makeText(this, "UnityAds init failed: " + error, Toast.LENGTH_LONG).show());
    }

    // Load an interstitial ad — on load complete it will be shown.
    public void DisplayInterstitialAd() {
        if (!UnityAds.isInitialized()) {
            //  binding.alertads.adLayout.setVisibility(View.VISIBLE);
            callPredictSave();
            binding.alertwatchads.alertAdslayout.setVisibility(View.GONE);
            binding.alertwatchads.progressLoading.setVisibility(View.GONE);
            binding.alertwatchads.alertAdsBtn.setVisibility(View.VISIBLE);
            Log.w(TAG, "UnityAds not initialized yet - attempting to initialize again");
            // Optionally attempt to initialize again or notify user
            UnityAds.initialize(getApplicationContext(), unityGameID, testMode, this);
            //  runOnUiThread(() -> Toast.makeText(this, "Initializing ad SDK. Try again in a moment.", Toast.LENGTH_SHORT).show());
            return;
        }

        Log.v(TAG, "Loading ad for placement: " + adUnitId);
        UnityAds.load(adUnitId, loadListener);
    }

    private void   callCreatedProfile (String saveduserID) {

        APIProfile  apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy,String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {

                if(giveawayType.equals("18")){
                    binding.userName.setText(userName);
                    if(creatorStatus.equals("2")){
                        binding.creatorStatus.setText("Creator will earn ₹"+creatorWinAmount);
                        binding.creatorStatus.setVisibility(View.GONE);
                    }else{
                        binding.creatorStatus.setText("Creator will earn ₹"+creatorWinAmount);
                        binding.creatorStatus.setVisibility(View.VISIBLE);
                    }

                }else if(giveawayType.equals("17")){
                    binding.userName.setText(userName);
                    binding.creatorStatus.setText("Creator will earn ₹"+creatorWinAmount);
                    binding.creatorStatus.setVisibility(View.VISIBLE);
                }else{
                    binding.userName.setText(userName);
                }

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

    private void callMyProfile(String saveduserID, String credited) {

        APIProfile  apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy,String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {

                if(credited.equals("0")){
                    binding.alertsuccess.predictvaluehide.setVisibility(View.GONE);
                }else{
                    binding.alertsuccess.predictvaluehide.setVisibility(View.VISIBLE);
                }

                binding.alertsuccess.alertPrediction.setVisibility(View.VISIBLE);

                if(giveawayType.equals("1")){
                    binding.alertsuccess.predictTxtinfo.setVisibility(View.VISIBLE);
                }else if(giveawayType.equals("2")){
                    binding.alertsuccess.predictTxtinfo.setVisibility(View.VISIBLE);
                }else if(giveawayType.equals("3")){
                    binding.alertsuccess.predictTxtinfo.setVisibility(View.VISIBLE);
                }else if(giveawayType.equals("4")){
                    binding.alertsuccess.predictTxtinfo.setVisibility(View.VISIBLE);
                }else {
                    binding.alertsuccess.predictTxtinfo.setVisibility(View.GONE);
                }


                binding.alertsuccess.balanceAvailable.setText(balance);


            }

            @Override
            public void onError(String errorCode) {
                binding.alertsuccess.predictvaluehide.setVisibility(View.GONE);

                binding.alertsuccess.alertPrediction.setVisibility(View.VISIBLE);

                if(giveawayType.equals("1")){
                    binding.alertsuccess.predictTxtinfo.setVisibility(View.VISIBLE);
                }else if(giveawayType.equals("2")){
                    binding.alertsuccess.predictTxtinfo.setVisibility(View.VISIBLE);
                }else if(giveawayType.equals("3")){
                    binding.alertsuccess.predictTxtinfo.setVisibility(View.VISIBLE);
                }else if(giveawayType.equals("4")){
                    binding.alertsuccess.predictTxtinfo.setVisibility(View.VISIBLE);
                }else {
                    binding.alertsuccess.predictTxtinfo.setVisibility(View.GONE);
                }

            }

        });
    }


    private Bitmap getBitmapFromView(View view) {
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        view.draw(new android.graphics.Canvas(bitmap));
        return bitmap;
    }

    private void takeScreenshot() {
        try {
            // Get root view of the window
            View rootView = getWindow().getDecorView().getRootView();

            // Create bitmap from the view
            rootView.setDrawingCacheEnabled(true);
            Bitmap bitmap = Bitmap.createBitmap(rootView.getDrawingCache());
            rootView.setDrawingCacheEnabled(false);

            // Save bitmap to file
            File screenshotFile = new File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "screenshot_" + System.currentTimeMillis() + ".png"
            );

            FileOutputStream outputStream = new FileOutputStream(screenshotFile);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
            outputStream.flush();
            outputStream.close();

            Toast.makeText(this, "Screenshot saved: " + screenshotFile.getAbsolutePath(), Toast.LENGTH_LONG).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error taking screenshot", Toast.LENGTH_SHORT).show();
        }

    }


    // Capture a view into a Bitmap (works reliably without deprecated drawing cache)
    private Bitmap captureView(View view) {
        int width = view.getWidth();
        int height = view.getHeight();

        if (width == 0 || height == 0) {
            // fallback size (rare)
            width = getResources().getDisplayMetrics().widthPixels;
            height = getResources().getDisplayMetrics().heightPixels;
        }

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        view.draw(canvas);
        return bitmap;
    }

    // Save bitmap to app cache/images/ and return a content:// URI via FileProvider
    private Uri saveBitmapToCacheAndGetUri(Bitmap bitmap) {
        File imagesFolder = new File(getCacheDir(), "images");
        if (!imagesFolder.exists()) imagesFolder.mkdirs();

        String fileName = "screenshot_" + System.currentTimeMillis() + ".png";
        File imageFile = new File(imagesFolder, fileName);

        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();

            // Authority must match manifest provider authority: <applicationId>.fileprovider
            String authority = getApplicationContext().getPackageName() + ".fileprovider";
            Uri contentUri = FileProvider.getUriForFile(this, authority, imageFile);
            return contentUri;
        } catch (IOException e) {
            e.printStackTrace();
            if (fos != null) {
                try { fos.close(); } catch (IOException ignored) {}
            }
            return null;
        }
    }

    // Share the image to WhatsApp (if installed) or show a chooser
    private void shareImageToWhatsAppOrChooser(Uri imageUri) {
        String code = savedinviteCode;
        String shareLink = "https://play.google.com/store/apps/details?id=com.trezzo.giveaway&referrer=tracking_id%3D" + code;

        if(giveawayType.equals("8")){

            prizeValue = "#iPhone17";

        }else  if(giveawayType.equals("9")){

            prizeValue = "₹"+contestTypeNine;

        }else{

            prizeValue = "₹"+contestTypeNine+" Rupees";

        }

        if(winInviter.equals("2")){
            ODITeam = team2Name;
        }else{
            ODITeam = team1Name;
        }

        shareContent = "✨✨ Trezzo Predict & Win "+prizeValue+" Daily — Absolutely FREE! ✨\n\n" +


                "\uD83C\uDFCF Today’s Match: "+team1Name +" Vs "+team2Name+"\n" +
                "\uD83C\uDFAF Your Challenge: Predict Team "+ODITeam+"’s Total Runs\n\n"+

                "\uD83D\uDCB0 Win "+prizeValue+" if your prediction is correct!\n" +
                "\uD83D\uDCA1 Get 3 FREE predictions every match + extra chances through referrals!\n" +
                "\uD83D\uDCA5 No deposits, no risks — just fun predictions & real rewards!\n\n"+

                "\uD83C\uDF81 Daily Mega Prizes:\n" +
                "\uD83D\uDCF1 iPhone 17\n" +
                "\uD83D\uDCF1 Samsung Galaxy Fold6\n" +
                "\uD83D\uDCFA Sony 55\" BRAVIA 2 TV\n\n"+

                "\uD83D\uDC49 Join now on Trezzo and try your luck today!\n" +
                shareLink;

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("image/*");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareContent);
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Trezzo Giveaway");
        shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        // try to target WhatsApp specifically
        if (isPackageInstalled(WHATSAPP_PACKAGE)) {
            shareIntent.setPackage(WHATSAPP_PACKAGE);
            try {
                startActivity(shareIntent);
            } catch (Exception e) {
                // if something goes wrong, fall back to chooser
                startActivity(Intent.createChooser(shareIntent, "Share image"));
            }
        } else {
            // WhatsApp not installed -> open chooser
            startActivity(Intent.createChooser(shareIntent, "Share image"));
            Toast.makeText(this, "WhatsApp not installed. Showing chooser.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isPackageInstalled(String packageName) {
        PackageManager pm = getPackageManager();
        try {
            PackageInfo info = pm.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES);
            return info != null;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }


    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        // Make toast of the name of the course which is selected in the spinner

        // Make toast of the name of the course which is selected in the spinner
        //  Toast.makeText(getApplicationContext(), userLanguage[position], Toast.LENGTH_SHORT).show();


    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
        // No action needed when no selection is made
    }

    private void showLanguageDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Languages");

        builder.setMultiChoiceItems(userLanguage, selectedLanguages, (dialog, which, isChecked) -> {
            if (isChecked) {
                if (!langList.contains(which)) {
                    langList.add(which);
                }
            } else {
                langList.remove(Integer.valueOf(which));
            }
        });

        builder.setPositiveButton("OK", (dialog, which) -> {
            StringBuilder sb = new StringBuilder();
            StringBuilder sb2 = new StringBuilder();

            for (int pos : langList) {
                Log.d("SelectedPos", "User selected index: " + pos);

                languageValue = pos;

            }

            for (int i = 0; i < langList.size(); i++) {
                int pos = langList.get(i);
                sb2.append(pos);
                sb.append(userLanguage[langList.get(i)]);
                if (i != langList.size() - 1) sb.append(", ");
                if (i != langList.size() - 1)
                    sb2.append(",");
            }

            finalText2 = sb.length() == 0 ? "Choose language" : sb2.toString();
            // If nothing selected → show hint again
            String finalText = sb.length() == 0 ? "Choose language" : sb.toString();

            if(finalText.equals("Choose language")){
                languageValue = 50;
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    new String[]{finalText}
            );
            binding.alertLanguage.languagespinner.setAdapter(adapter);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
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
//                        Toast.makeText(DetailActivity.this,
//                                "Unable to load preview", Toast.LENGTH_SHORT).show();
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

    public static String formatNumberIndia2(double number) {
        Locale indianLocale = new Locale("en", "IN");
        NumberFormat formatter = NumberFormat.getInstance(indianLocale);

        formatter.setMaximumFractionDigits(0);  // No decimals
        formatter.setMinimumFractionDigits(0);  // No decimals

        return formatter.format(number);
    }

    //ENCRYPTION


    private void callFollowerRequest(String saveduserID, String followingID) {

        APIFollowRequest apiFollowRequest = new APIFollowRequest();
        apiFollowRequest.sendfollowRequest(saveduserID, followingID, new APIFollowRequest.AuthResponseCallback() {

            @Override
            public void onSuccess() {

            }

            @Override
            public void onError(String errorCode) {

            }
        });


    }


    private String getTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        return sdf.format(new Date());
    }



}