package com.trezzo.giveaway.views.activity;

import static android.content.ContentValues.TAG;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;


import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.messaging.FirebaseMessaging;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.controllers.APICheckUser;
import com.trezzo.giveaway.controllers.APIClaimSend;
import com.trezzo.giveaway.controllers.APICommonData;
import com.trezzo.giveaway.controllers.APIFirebase;
import com.trezzo.giveaway.controllers.APIFollowCount;
import com.trezzo.giveaway.controllers.APIGiveawayByLink;
import com.trezzo.giveaway.controllers.APIGiveawayByUserId;
import com.trezzo.giveaway.controllers.APIPdfClick;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.controllers.ApiUpdateName;
import com.trezzo.giveaway.controllers.ApiUpdateProfile;
import com.trezzo.giveaway.databinding.ActivityAuthenticationBinding;
import com.trezzo.giveaway.databinding.ActivityDetailBinding;
import com.trezzo.giveaway.databinding.ActivityMainBinding;
import com.trezzo.giveaway.helper.AESHelper;
import com.trezzo.giveaway.notification.NotificationHelper;
import com.trezzo.giveaway.repository.RepoGiveawayByLink;
import com.trezzo.giveaway.repository.RepoGiveawayByUserId;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.views.activity.auth.AuthenticationActivity;
import com.trezzo.giveaway.views.activity.creategiveaway.CreateActivity;
import com.trezzo.giveaway.views.activity.creategiveaway.CreateGiveawayActivity;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivity;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivityCompleted;
import com.trezzo.giveaway.views.fragment.FragmentClaim;
import com.trezzo.giveaway.views.fragment.FragmentCompleted;
import com.trezzo.giveaway.views.fragment.FragmentHome;
import com.trezzo.giveaway.views.fragment.FragmentProfile;
import com.trezzo.giveaway.views.fragment.FragmentReward;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity implements FragmentProfile.OnButtonClickListener, FragmentHome.OnButtonClickListener,FragmentCompleted.OnButtonClickListener, FragmentClaim.OnButtonClickListener , FragmentHome.OnDataSendListener{


//    @Override
//    protected void attachBaseContext(Context newBase) {
//        // Get current configuration
//        Configuration configuration = newBase.getResources().getConfiguration();
//
//        // Lock the font scale to 1.0 (default size)
//        configuration.fontScale = 0.9f;
//
//        // Apply the configuration
//        Context context = newBase.createConfigurationContext(configuration);
//
//        // Pass adjusted context to parent
//        super.attachBaseContext(context);
//    }


    // ********* BOTTOM NAVIGATION *********
    int itemId;

    // ********* STRING DATA *********
    String saveduserID;
    String savedfollowerCount="0";
    RelativeLayout alertError;
    TextView errorMessage;
    Animation slideDown;
    ImageView errorClose;

    APICommonData apiCommonData;
    RelativeLayout alertAppUpdate, alertAppUpdateClick;
    private long long_current_time;

    APIFirebase apiFirebase;

    RelativeLayout alertNotification,alertNotificationClose,claimLayout,claimOkay;
    TextView notificationTitle, notificationContent;
    private static final int RC_NOTIFICATION = 99;

    ImageView calimClose;

    public static final String EXTRA_NAV = "extra_nav"; // ← add this

    APIProfile apiProfile;

    TextInputEditText claimEditUpi,claimEditAccount,ClaimeditIfsc;

    RelativeLayout monkeyrunLayout;
    ImageView monkeyrunClose;
    LinearLayout monkeyrunClick;
    TextView monkeyrunTxt,mrunTxt1,mrunTxt2,mrunTxt3;

    FrameLayout streakHomeLayout;
    TextView streakBlinkTxt;
    ImageView streakClose;

    TextView streakSubtxt;

    FrameLayout editprofileLayout;
    ImageButton editprofileClose;
    EditText editprofileEdit;
    LinearLayout editprofileClick;


    FrameLayout deepLoading;

    private ActivityResultLauncher<String> cameraPermissionLauncher;


    private final ActivityResultLauncher<String> reqNotificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    new ActivityResultCallback<Boolean>() {
                        @Override
                        public void onActivityResult(Boolean granted) {
                            if (granted != null && granted) {
                                // ✅ Permission granted
                                Log.d("Permission", "Notification permission granted");
                            } else {
                                // ❌ Permission denied
                                Log.d("Permission", "Notification permission denied");
                            }
                        }
                    });


    @Override
    protected void attachBaseContext(Context newBase) {
        Configuration config = newBase.getResources().getConfiguration();
        config.fontScale = 1.0f; // Disable system font scaling
        Context context = newBase.createConfigurationContext(config);
        super.attachBaseContext(context);
    }



    //STREAK COUNT TIMER

    LinearLayout streakLayout;
    TextView streakCountTxt;
    ImageView streakClick;
    ImageView streakImage;



    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);


        // ********* SHARED PREFERENCE *********
        SharedPreferences sharedPref = getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");






        //STREAK COUNT TIMER

        streakLayout = findViewById(R.id.alert_streaklayout);
        streakCountTxt = findViewById(R.id.txt_streakvalue);
        streakClick = findViewById(R.id.alert_streak_click);
        streakImage = findViewById(R.id.streak_image);
        streakSubtxt = findViewById(R.id.streak_subtxt);

        streakClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                streakLayout.setVisibility(View.GONE);
            }
        });


        monkeyrunLayout = findViewById(R.id.alert_monkeyrun);
        monkeyrunClick = findViewById(R.id.alert_monketrun_click);
        monkeyrunClose = findViewById(R.id.alert_monkeyrun_close);
        monkeyrunTxt = findViewById(R.id.moneky_contact);
        mrunTxt1 = findViewById(R.id.mrunTxt1);
        mrunTxt2 = findViewById(R.id.mrunTxt2);
        mrunTxt3 = findViewById(R.id.mrunTxt3);


        streakHomeLayout = findViewById(R.id.streak_hme_layout);
        streakClose = findViewById(R.id.streak_hme_close);
        streakBlinkTxt = findViewById(R.id.streak_blink);
        deepLoading = findViewById(R.id.deeploading);


         editprofileLayout = findViewById(R.id.alert_editprofile);
         editprofileClose = findViewById(R.id.alert_edit_close);
         editprofileEdit = findViewById(R.id.edit_content);
         editprofileClick = findViewById(R.id.btn_editokay);

        editprofileClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editprofileLayout.setVisibility(View.GONE);
            }
        });

        editprofileEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                editprofileEdit.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });


        editprofileClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(editprofileEdit.getText().toString().isEmpty()){
                    editprofileEdit.setError("Field cant be empty");
                }else{

                    ApiUpdateName apiPdfClick = new ApiUpdateName();
                    apiPdfClick.getUpdateName(saveduserID,editprofileEdit.getText().toString(), new ApiUpdateName.AuthResponseCallback() {

                        @Override
                        public void onSuccess(String userId, String userName, String inviteCode, String emailId) {

                            SharedPreferences sharedPref = getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPref.edit();
                            editor.putString("userid", userId);
                            editor.putString("inviteCode", inviteCode);
                            editor.putString("userName", userName);
                            editor.putString("emailID", emailId);
                            editor.apply();


                            editprofileLayout.setVisibility(View.GONE);

                            editprofileEdit.setText("");

                            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                            intent.putExtra(MainActivity.EXTRA_NAV, R.id.nav_profile);
// safe flags so we reuse existing MainActivity if present
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                            startActivity(intent);


                        }

                        @Override
                        public void onError(String errorCode) {
                            Toast.makeText(getApplicationContext(),"error",Toast.LENGTH_SHORT).show();
                        }
                    });

                }


                }
        });




        streakClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                streakHomeLayout.setVisibility(View.GONE);
            }
        });

        monkeyrunClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                monkeyrunLayout.setVisibility(View.GONE);
            }
        });

        monkeyrunClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                monkeyrunLayout.setVisibility(View.GONE);
                final String appPackageName = "com.game.monkeyrun"; // your app package

                try {
                    // Open Play Store app
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("market://details?id=" + appPackageName)));
                } catch (ActivityNotFoundException e) {
                    // Play Store app not installed → open browser
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
                }
            }
        });


        String text = "💌 Any issues? contact.trezzo@gmail.com";
        String email = "contact.trezzo@gmail.com";

        SpannableString spannableString = new SpannableString(text);

        int start = text.indexOf(email);
        int end = start + email.length();

// Clickable email
        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:" + email));
                widget.getContext().startActivity(intent);
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(true);   // underline
                ds.setColor(Color.WHITE);   // link color
            }
        };

        spannableString.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        monkeyrunTxt.setText(spannableString);
        monkeyrunTxt.setMovementMethod(LinkMovementMethod.getInstance());




        // Create notification channel (Miscellaneous)
        NotificationHelper.createMiscChannel(this);

        // Request Android 13+ notification permission
        requestNotificationPermissionIfNeeded();

        // Fetch & display FCM registration token
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                      //  tokenTv.setText("Token: (failed)");
                        return;
                    }
                    String token = task.getResult();
                    String token1 = task.getResult();
                 //   tokenTv.setText("Token:\n" + token);
                });

        // ********* BOTTOM NAVIGATION *********

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(navListener);

        // If activity was launched with an explicit tab request, use it.
// Otherwise default to home.
        int initialNav = R.id.nav_home;
        if (getIntent() != null && getIntent().hasExtra(EXTRA_NAV)) {
            initialNav = getIntent().getIntExtra(EXTRA_NAV, R.id.nav_home);
        }
// set selected item *after* listener is attached so listener runs and loads fragment
        bottomNav.setSelectedItemId(initialNav);

//        Fragment selectedFragment = new FragmentHome();
//        getSupportFragmentManager().beginTransaction().replace(R.id.flFragment,
//                selectedFragment).commit();
//
//        if (selectedFragment != null) {
//            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
//            transaction.replace(R.id.flFragment, selectedFragment);
//            // transaction.addToBackStack(null); // remove this if you don't want tab changes on back stack
//            transaction.commit();
//        }

        errorClose = findViewById(R.id.error_close);
        alertError = findViewById(R.id.error_notify);
        errorMessage = findViewById(R.id.error_message);
        slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);

        alertNotification = findViewById(R.id.alert_notificationLayout);
        alertNotificationClose = findViewById(R.id.alert_notification_close);
        notificationTitle = findViewById(R.id.notification_title);
        notificationContent = findViewById(R.id.notification_content);
        alertNotificationClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertNotification.setVisibility(View.GONE);
            }
        });


        alertAppUpdate = findViewById(R.id.alert_appupdate);
        alertAppUpdateClick = findViewById(R.id.alert_appupdate_click);
        alertAppUpdateClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    // Open the Google Play Store app using its URI
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("market://details?id=" + getPackageName()));
                    startActivity(intent);
                } catch (Exception e) {
                    // If the Play Store app is not available, open the Play Store website
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName()));
                    startActivity(intent);
                }
            }
        });



        claimLayout = findViewById(R.id.tc_layout);
        calimClose = findViewById(R.id.tc_close);
        claimOkay = findViewById(R.id.tc_okay);
        claimEditUpi = findViewById(R.id.edit_upiid);
        claimEditAccount = findViewById(R.id.edit_account);
        ClaimeditIfsc = findViewById(R.id.edit_Ifsc);

        calimClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                claimLayout.setVisibility(View.GONE);
                SharedPreferences sharedTrezzo = getSharedPreferences("trezzoClaim", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorTrezzo = sharedTrezzo.edit();
                editorTrezzo.putString("trezzocoin", "");
                editorTrezzo.apply();
            }
        });

        claimOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String upi = claimEditUpi.getText().toString().trim();
                String account = claimEditAccount.getText().toString().trim();
                String ifsc = ClaimeditIfsc.getText().toString().trim();

                // 1) All empty -> ask for UPI (per your request)
                if (upi.isEmpty() && account.isEmpty() && ifsc.isEmpty()) {
                    claimEditUpi.setError("Enter UPI");
                    claimEditUpi.requestFocus();
                    return;
                }

                // 2) If UPI is provided, accept (or validate further if desired)
                if (!upi.isEmpty()) {
                    // UPI provided -> valid path
                    String transcId = generateTransactionId();


                    callClaimRequest(upi,"",transcId);
                    claimLayout.setVisibility(View.GONE);
                    claimEditUpi.setText("");
                    claimEditAccount.setText("");
                    ClaimeditIfsc.setText("");
                    return;
                }

                // At this point: UPI is empty, so we require both account and IFSC.
                // 3) Account provided but IFSC missing
                if (!account.isEmpty() && ifsc.isEmpty()) {
                    ClaimeditIfsc.setError("Fill IFSC");
                    ClaimeditIfsc.requestFocus();
                    return;
                }

                // 4) IFSC provided but account missing
                if (account.isEmpty() && !ifsc.isEmpty()) {
                    claimEditAccount.setError("Fill account");
                    claimEditAccount.requestFocus();
                    return;
                }

                // 5) Both account and IFSC provided -> accept
                if (!account.isEmpty() && !ifsc.isEmpty()) {

                    String transcId = generateTransactionId();
                    callClaimRequest(account,ifsc,"1");
                    claimLayout.setVisibility(View.GONE);
                    claimEditUpi.setText("");
                    claimEditAccount.setText("");
                    ClaimeditIfsc.setText("");
                    return;

                }

                // fallback (shouldn't reach here because of earlier checks)
                claimEditUpi.setError("Enter UPI or Account + IFSC");
                claimEditUpi.requestFocus();


            }
        });



        RelativeLayout createGiveaway = findViewById(R.id.create_giveaway);
        createGiveaway.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), CreateGiveawayActivity.class);
                startActivity(intent);
            }
        });



        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {

                if (bottomNav.getSelectedItemId() == R.id.nav_home) {

                    if (long_current_time + 2000 > System.currentTimeMillis()) {

                        finish();

                    }else {
                        Toast.makeText(getApplicationContext(), "Exiting app", Toast.LENGTH_SHORT).show();
                    }
                    long_current_time = System.currentTimeMillis();

                }else{
                    bottomNav.setSelectedItemId(R.id.nav_home);
                }




            }
        };

        // Add the callback to the OnBackPressedDispatcher
        getOnBackPressedDispatcher().addCallback(this, callback);

        //NOTIFICATION
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                    RC_NOTIFICATION
            );

        }


        // ATTENTION: This was auto-generated to handle app links.
        Intent appLinkIntent = getIntent();
        String appLinkAction = appLinkIntent.getAction();
        Uri appLinkData = appLinkIntent.getData();

        checkAppNotification();

            Uri data = getIntent().getData();
            if (data != null) {

                if (saveduserID != null && !saveduserID.trim().isEmpty()) {

                    List<String> segments = data.getPathSegments();
// For this link:
// ["giveaway", "vD0hTiFuyJnFA9FjD9757iLAsC3KyTYYCgSJu8CY", "gA="]

                    if (segments.size() >= 2) {

                        String type = segments.get(0); // "giveaway"

                        if (type.equals("giveaway")) {

                            // Rebuild encrypted string properly
                            String encrypted;

                            if (segments.size() == 3) {
                                encrypted = segments.get(1) + "/" + segments.get(2);
                            } else {
                                encrypted = segments.get(1);
                            }

                            Log.d("DEEPLINK", "Encrypted: " + encrypted);

                            String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
                            String decrypted;

                            String decryptValue = encrypted.replace("_","/").replace("@","+");

                            try {
                                decrypted = AESHelper.decrypt(decryptValue, key);
                            } catch (Exception e) {
                                e.printStackTrace();
                                return;
                            }

                            if (decrypted == null || !decrypted.contains("/")) {
                                Log.e("DEEPLINK", "Invalid decrypted format");
                                return;
                            }

                            String[] parts = decrypted.split("/");

                            if (parts.length < 2) {
                                Log.e("DEEPLINK", "Invalid decrypted parts");
                                return;
                            }

                            String shopType = parts[0];   // "shop" or "shops"
                            String number = parts[1];     // giveaway id

                            deepLoading.setVisibility(View.VISIBLE);

                            if (shopType.equals("shops")) {
                                callGiveawayDataSpcl(number);
                            } else if (shopType.equals("shop")) {
                                callGiveawayData(number);
                            }else if (shopType.equals("promotion")) {
                                callGiveawayData(number);
                            }else if (shopType.equals("creator")) {
                                callGiveawayUserId(number);
                            }else if (shopType.equals("15")) {
                                callGiveawayData(number);
                            }else if (shopType.equals("16")) {
                                callGiveawayData(number);
                            } else {
                                Log.e("DEEPLINK", "Unknown shop type");
                            }
                        }
                    }

//                    String giveawayId = data.getLastPathSegment();
//                    Log.d("DEEPLINK", "Giveaway ID: " + giveawayId);
//                    callGiveawayData(giveawayId);
//                    deepLoading.setVisibility(View.VISIBLE);
                }else{

                    Intent intent = new Intent(this, AuthenticationActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                }


            }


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


                                alertError.setAnimation(slideDown);
                                alertError.setVisibility(View.VISIBLE);
                                int color = ContextCompat.getColor(getApplicationContext(), R.color.apptheme); // or Color.parseColor("#FF0000")
                                ViewCompat.setBackgroundTintList(alertError, ColorStateList.valueOf(color));

                                errorMessage.setText("Camera Permission Denied ❌");
                                deepLoading.setVisibility(View.GONE);
                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        alertError.setVisibility(View.GONE);
                                    }
                                }, 4000);
                            }
                        });





    }



    private void callClaimRequest(String upi, String ifsc,String transId) {

        SharedPreferences sharedTrezzoAlert = getApplicationContext().getSharedPreferences("trezzoAlert", Context.MODE_PRIVATE);
        String trezzoAlert = sharedTrezzoAlert.getString("trezzoalert", "");

        if(trezzoAlert.equals("250")){

            claimLayout.setVisibility(View.GONE);
            hideKeyboard();
            alertError.setAnimation(slideDown);
            alertError.setVisibility(View.VISIBLE);
            errorMessage.setText("You need 250 coins to claim the rewards");
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    alertError.setVisibility(View.GONE);
                }
            }, 4000);

        }else{

            SharedPreferences sharedTrezzo = getApplicationContext().getSharedPreferences("trezzoClaim", Context.MODE_PRIVATE);
            String trezzoCoin = sharedTrezzo.getString("trezzocoin", "");

            SharedPreferences sharedProf = getApplicationContext().getSharedPreferences("saveProfileData", Context.MODE_PRIVATE);
            String specialBuy = sharedProf.getString("specialBuy", "");
            String claimStatus= sharedProf.getString("claimStatus", "");

            APIClaimSend apiClaimSend = new APIClaimSend();
            apiClaimSend.sendClaim(saveduserID, trezzoCoin,upi+ " | " +ifsc,transId, new APIClaimSend.AuthResponseCallback() {

                @Override
                public void onSuccess() {

                    ApiUpdateProfile apiPdfClick = new ApiUpdateProfile();
                    apiPdfClick.getUpdateProfile(saveduserID, specialBuy,"1", new ApiUpdateProfile.AuthResponseCallback() {

                        @Override
                        public void onSuccess() {

                            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                            intent.putExtra(MainActivity.EXTRA_NAV, R.id.nav_reward);
// safe flags so we reuse existing MainActivity if present
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                            startActivity(intent);

                            claimLayout.setVisibility(View.GONE);
                            hideKeyboard();

                            SharedPreferences sharedTrezzo = getSharedPreferences("trezzoClaim", Context.MODE_PRIVATE);
                            SharedPreferences.Editor editorTrezzo = sharedTrezzo.edit();
                            editorTrezzo.putString("trezzocoin", "");
                            editorTrezzo.apply();

                            alertError.setAnimation(slideDown);
                            int color = ContextCompat.getColor(getApplicationContext(), R.color.apptheme); // or Color.parseColor("#FF0000")
                            ViewCompat.setBackgroundTintList(alertError, ColorStateList.valueOf(color));

                            alertError.setVisibility(View.VISIBLE);
                            errorMessage.setText("Claim Request Sent Successfully");
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    alertError.setVisibility(View.GONE);
                                }
                            }, 4000);

                        }

                        @Override
                        public void onError(String errorCode) {

                        }
                    });

                }


                @Override
                public void onError(String errorCode) {

                }
            });


        }




    }


    // ********* BOTTOM NAVIGATION *********
    private NavigationBarView.OnItemSelectedListener navListener =

            item -> {
                itemId = item.getItemId(); /* obtain the selected item ID from your source */

                Fragment selectedFragment;

                Intent currentIntent = getIntent();
                String extraData = null;
                if (currentIntent != null && currentIntent.hasExtra("extra_data")) {
                    extraData = currentIntent.getStringExtra("extra_data");
                    // Clear extra so subsequent tab switches don't reuse old extra unexpectedly
                    currentIntent.removeExtra("extra_data");
                }

                if (itemId == R.id.nav_home) {
                    selectedFragment = new FragmentHome();
                }else if (itemId == R.id.nav_refer) {
                    selectedFragment = new FragmentCompleted();

                }else if (itemId == R.id.nav_reward) {

                   selectedFragment = new FragmentReward();
                    // Pass bundle data to FragmentReward if present
                    if (extraData != null) {
                        Bundle bundle = new Bundle();
                        bundle.putString("extra_data", extraData);
                        selectedFragment.setArguments(bundle);
                    }

               }  else if (itemId == R.id.nav_profile) {
                    selectedFragment = new FragmentProfile();

                }else {

                    selectedFragment = null;
                }


                if (selectedFragment != null) {
                    FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                    transaction.replace(R.id.flFragment, selectedFragment);
                    transaction.addToBackStack(null); // Add to back stack
                    transaction.commit();
                }

                return true;
            };


    // Step 3: Handle callback here
    @Override
    public void onButtonClicked(String message, String condition) {

        if(condition.equals("1")){


            alertError.setAnimation(slideDown);
            alertError.setVisibility(View.VISIBLE);
            int color = ContextCompat.getColor(this, R.color.color19); // or Color.parseColor("#FF0000")
            ViewCompat.setBackgroundTintList(alertError, ColorStateList.valueOf(color));

            errorMessage.setText("Minimum 100 required to claim");
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    alertError.setVisibility(View.GONE);
                }
            }, 4000);


        }else if(condition.equals("2")){


            alertError.setAnimation(slideDown);
            alertError.setVisibility(View.VISIBLE);
            int color = ContextCompat.getColor(this, R.color.color19); // or Color.parseColor("#FF0000")
            ViewCompat.setBackgroundTintList(alertError, ColorStateList.valueOf(color));

            errorMessage.setText("Already claim request submitted for this month");
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    alertError.setVisibility(View.GONE);
                }
            }, 4000);


        }else if(condition.equals("3")){



                    alertError.setAnimation(slideDown);
                    alertError.setVisibility(View.VISIBLE);
                    int color = ContextCompat.getColor(getApplicationContext(), R.color.color22); // or Color.parseColor("#FF0000")
                    ViewCompat.setBackgroundTintList(alertError, ColorStateList.valueOf(color));

                    errorMessage.setText(message);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            alertError.setVisibility(View.GONE);
                        }
                    }, 4000);


        }else if(condition.equals("4")){

                editprofileLayout.setVisibility(View.VISIBLE);

        }else{

            if(message.equals("Claim Rewards")){

                claimLayout.setVisibility(View.VISIBLE);

            }else{

                SharedPreferences sharedTrezzo = getApplicationContext().getSharedPreferences("trezzoAlert", Context.MODE_PRIVATE);
                String trezzoAlert = sharedTrezzo.getString("trezzoalert", "");

                if(trezzoAlert.equals("250")){

                    claimLayout.setVisibility(View.VISIBLE);

                }else{

                    alertError.setAnimation(slideDown);
                    alertError.setVisibility(View.VISIBLE);
                    errorMessage.setText(message);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            alertError.setVisibility(View.GONE);
                        }
                    }, 4000);

                }

            }
        }



    }

    @Override
    protected void onResume() {
        super.onResume();





        //STREAK COUNT TIMER
        handleDailyCount(this);



//        Toast.makeText(getApplicationContext(),"Check Click", Toast.LENGTH_SHORT).show();

        checkAppUpadate();

        callMyProfile(saveduserID);



       // recreate();

//
//
//        SharedPreferences sharedPrefT = getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
//        SharedPreferences.Editor editor = sharedPrefT.edit();
//        editor.putString("prediction1", "");
//        editor.putString("prediction2", "");
//        editor.putString("prediction3", "");
//        editor.putString("pdfPassword", "");
//        editor.putString("randomNumber", "");
//        editor.putString("finalDate","");
//        editor.apply();


    }


    private void callGiveawayDataSpcl(String giveawayId) {

        APIGiveawayByLink apiGiveawayByLink = new APIGiveawayByLink();
        apiGiveawayByLink.getgiveawayByLink(giveawayId, new APIGiveawayByLink.AuthResponseCallback() {


            public void onSuccess(List<RepoGiveawayByLink> modifiedList, String giveawayId, String giveawayName, String giveawayType, String giveawayPdf, String giveawayStartDate, String giveawayServerDate, String giveawayEndDate, String giveawayWinType, String giveawayWinHint, String winInviter, String team1Name, String team2Name, String team1Image, String team2Image, String joinedCount, String contestTypeNine, String pageTitle, String pageImage, String pageLink, String language, String channelType, String winTitle, String createdbyID, String verified, String postLink, String isFirstTime, String uniquejoinedCount, String isSelfie, String isSelfieImg, String giveawayImage, String creatorWinAmount, String resultPublished, String giveawayPassword, String winnerCode, String winnerAvailable, String statusDone, String joinedCountSpcl,String userLimit) {

                int unqiueJoint =  Integer.parseInt(joinedCountSpcl);
                int userjointCount = Integer.parseInt(contestTypeNine);

                if(resultPublished.equals("1")){

                    Intent intent = new Intent(getApplicationContext(), DetailActivityCompleted.class);
                    intent.putExtra("giveawayId",giveawayId);
                    intent.putExtra("giveawayName", giveawayName);
                    intent.putExtra("giveawayType", giveawayType);
                    intent.putExtra("giveawayPdf", giveawayPdf);
                    intent.putExtra("giveawayStartDate", giveawayStartDate);
                    intent.putExtra("giveawayEndDate", giveawayEndDate);

                    intent.putExtra("giveawayCode", winnerCode);
                    intent.putExtra("giveawayPassword", giveawayPassword);
                    intent.putExtra("giveawayWinner", winnerAvailable);

                    intent.putExtra("giveawayWinType",giveawayWinType);

                    intent.putExtra("team1Name", team1Name);
                    intent.putExtra("team2Name", team2Name);
                    intent.putExtra("team1Image", team1Image);
                    intent.putExtra("team2Image", team2Image);

                    intent.putExtra("resultPublished", resultPublished);
                    intent.putExtra("winInviter", winInviter);

                    intent.putExtra("prizeAmount", contestTypeNine);

                    intent.putExtra("channelImage", pageImage);
                    intent.putExtra("channelTitle", winTitle);
                    intent.putExtra("channelVerified", verified);
                    intent.putExtra("channelType", channelType);
                    intent.putExtra("channelLink", pageLink);
                    intent.putExtra("channelCreatedId", createdbyID);
                    intent.putExtra("statusDone", statusDone);
                    intent.putExtra("isFirstTime", isFirstTime);
                    intent.putExtra("isSelfie", isSelfie);
                    intent.putExtra("isSelfieImg", isSelfieImg);
                    intent.putExtra("giveawayImage", giveawayImage);
                    intent.putExtra("creatorWinAmount", creatorWinAmount);
                    intent.putExtra("joinedCountSpcl", joinedCountSpcl);
                    intent.putExtra("userLimit", userLimit);


                    startActivity(intent);
                    finish();
                    deepLoading.setVisibility(View.GONE);

                }else{

//                    if (unqiueJoint >= userjointCount) {
//
//                        alertError.setAnimation(slideDown);
//                        alertError.setVisibility(View.VISIBLE);
//                        int color = ContextCompat.getColor(getApplicationContext(), R.color.apptheme); // or Color.parseColor("#FF0000")
//                        ViewCompat.setBackgroundTintList(alertError, ColorStateList.valueOf(color));
//
//                        errorMessage.setText("Prediction Comppleted, Join another Giveaway");
//                        new Handler().postDelayed(new Runnable() {
//                            @Override
//                            public void run() {
//                                alertError.setVisibility(View.GONE);
//                            }
//                        }, 4000);
//                        deepLoading.setVisibility(View.GONE);
//
//                    }else {

                        if (resultPublished.equals("0")) {

                            Intent intent = new Intent(getApplicationContext(), DetailActivity.class);
                            intent.putExtra("giveawayId", giveawayId);
                            intent.putExtra("giveawayName", giveawayName);
                            intent.putExtra("giveawayType", giveawayType);
                            intent.putExtra("giveawayPdf", giveawayPdf);
                            intent.putExtra("giveawayStartDate", giveawayStartDate);
                            intent.putExtra("giveawayServerDate", giveawayServerDate);
                            intent.putExtra("giveawayEndDate", giveawayEndDate);
                            intent.putExtra("giveawayWinType", giveawayWinType);
                            intent.putExtra("giveawayWinHint", giveawayWinHint);
                            intent.putExtra("winInviter", winInviter);

                            intent.putExtra("team1Name", team1Name);
                            intent.putExtra("team2Name", team2Name);
                            intent.putExtra("team1Image", team1Image);
                            intent.putExtra("team2Image", team2Image);
                            intent.putExtra("joinedCount", joinedCount);

                            intent.putExtra("contestTypeNine", contestTypeNine);

                            intent.putExtra("pageTitle", pageTitle);
                            intent.putExtra("pageImage", pageImage);
                            intent.putExtra("pageLink", pageLink);
                            intent.putExtra("language", language);
                            intent.putExtra("channelType", channelType);

                            intent.putExtra("winTitle", winTitle);
                            intent.putExtra("createdbyID", createdbyID);
                            intent.putExtra("verified", verified);
                            intent.putExtra("postLink", postLink);
                            intent.putExtra("isFirstTime", isFirstTime);
                            intent.putExtra("uniquejoinedCount", uniquejoinedCount);
                            intent.putExtra("isSelfie", isSelfie);
                            intent.putExtra("isSelfieImg", isSelfieImg);
                            intent.putExtra("giveawayImage", giveawayImage);
                            intent.putExtra("creatorWinAmount", creatorWinAmount);
                            intent.putExtra("joinedCountSpcl", joinedCountSpcl);
                            intent.putExtra("qrClick", "1");
                            intent.putExtra("userLimit", userLimit);


                            startActivity(intent);
                            finish();
                            deepLoading.setVisibility(View.GONE);

                        } else {

                            Intent intent = new Intent(getApplicationContext(), DetailActivityCompleted.class);
                            intent.putExtra("giveawayId", giveawayId);
                            intent.putExtra("giveawayName", giveawayName);
                            intent.putExtra("giveawayType", giveawayType);
                            intent.putExtra("giveawayPdf", giveawayPdf);
                            intent.putExtra("giveawayStartDate", giveawayStartDate);
                            intent.putExtra("giveawayEndDate", giveawayEndDate);

                            intent.putExtra("giveawayCode", winnerCode);
                            intent.putExtra("giveawayPassword", giveawayPassword);
                            intent.putExtra("giveawayWinner", winnerAvailable);

                            intent.putExtra("giveawayWinType", giveawayWinType);

                            intent.putExtra("team1Name", team1Name);
                            intent.putExtra("team2Name", team2Name);
                            intent.putExtra("team1Image", team1Image);
                            intent.putExtra("team2Image", team2Image);

                            intent.putExtra("resultPublished", resultPublished);
                            intent.putExtra("winInviter", winInviter);

                            intent.putExtra("prizeAmount", contestTypeNine);

                            intent.putExtra("channelImage", pageImage);
                            intent.putExtra("channelTitle", winTitle);
                            intent.putExtra("channelVerified", verified);
                            intent.putExtra("channelType", channelType);
                            intent.putExtra("channelLink", pageLink);
                            intent.putExtra("channelCreatedId", createdbyID);
                            intent.putExtra("statusDone", statusDone);
                            intent.putExtra("isFirstTime", isFirstTime);
                            intent.putExtra("isSelfie", isSelfie);
                            intent.putExtra("isSelfieImg", isSelfieImg);
                            intent.putExtra("giveawayImage", giveawayImage);
                            intent.putExtra("creatorWinAmount", creatorWinAmount);
                            intent.putExtra("joinedCountSpcl", joinedCountSpcl);

                            startActivity(intent);
                            finish();
                            deepLoading.setVisibility(View.GONE);

                        }


                  //  }


                }







            }


            @Override
            public void onError(String errorCode) {
                deepLoading.setVisibility(View.GONE);
            }


        });


    }


    private void callGiveawayUserId(String userId) {

        APIGiveawayByUserId apiGiveawayByUserId = new APIGiveawayByUserId();
        apiGiveawayByUserId.getgiveawayByUserId(userId, new APIGiveawayByUserId.AuthResponseCallback() {


            @Override
            public void onSuccess(List<RepoGiveawayByUserId> modifiedList, String giveawayId, String giveawayName, String giveawayType, String giveawayPdf, String giveawayStartDate, String giveawayServerDate, String giveawayEndDate, String giveawayWinType, String giveawayWinHint, String winInviter, String team1Name, String team2Name, String team1Image, String team2Image, String joinedCount, String contestTypeNine, String pageTitle, String pageImage, String pageLink, String language, String channelType, String winTitle, String createdbyID, String verified, String postLink, String isFirstTime, String uniquejoinedCount, String isSelfie, String isSelfieImg, String giveawayImage, String creatorWinAmount, String resultPublished, String giveawayPassword, String winnerCode, String winnerAvailable, String statusDone, String joinedCountSpcl, String userLimit, String conditions, String distancekm, String latitude, String longitude,String visitorLimit,String visitorJoined) {

//                if(resultPublished.equals("0")){

                if(giveawayType.equals("20")){

                    Intent intent = new Intent(getApplicationContext(), DetailActivity.class);
                    intent.putExtra("giveawayId", giveawayId);
                    intent.putExtra("giveawayName", giveawayName);
                    intent.putExtra("giveawayType",giveawayType);
                    intent.putExtra("giveawayPdf", giveawayPdf);
                    intent.putExtra("giveawayStartDate", giveawayStartDate);
                    intent.putExtra("giveawayServerDate", giveawayServerDate);
                    intent.putExtra("giveawayEndDate", giveawayEndDate);
                    intent.putExtra("giveawayWinType", giveawayWinType);
                    intent.putExtra("giveawayWinHint", giveawayWinHint);
                    intent.putExtra("winInviter", winInviter);

                    intent.putExtra("team1Name", team1Name);
                    intent.putExtra("team2Name", team2Name);
                    intent.putExtra("team1Image", team1Image);
                    intent.putExtra("team2Image", team2Image);
                    intent.putExtra("joinedCount", joinedCount);

                    intent.putExtra("contestTypeNine", contestTypeNine);

                    intent.putExtra("pageTitle", pageTitle);
                    intent.putExtra("pageImage",pageImage);
                    intent.putExtra("pageLink", pageLink);
                    intent.putExtra("language", language);
                    intent.putExtra("channelType", channelType);

                    intent.putExtra("winTitle", winTitle);
                    intent.putExtra("createdbyID", createdbyID);
                    intent.putExtra("verified", verified);
                    intent.putExtra("postLink", postLink);
                    intent.putExtra("isFirstTime", isFirstTime);
                    intent.putExtra("uniquejoinedCount", uniquejoinedCount);
                    intent.putExtra("isSelfie", isSelfie);
                    intent.putExtra("isSelfieImg", isSelfieImg);
                    intent.putExtra("giveawayImage", giveawayImage);
                    intent.putExtra("creatorWinAmount", creatorWinAmount);
                    intent.putExtra("joinedCountSpcl", joinedCountSpcl);
                    intent.putExtra("qrClick", "1");
                    intent.putExtra("userLimit", userLimit);
                    intent.putExtra("conditions", conditions);
                    intent.putExtra("distanceKm", distancekm);
                    intent.putExtra("latitude", latitude);
                    intent.putExtra("longitude", longitude);
                    intent.putExtra("visitor_limit", visitorLimit);
                    intent.putExtra("visitor_joined", visitorJoined);
                    startActivity(intent);
                    finish();

                }else{
                    finish();
                }



            }


            @Override
            public void onError(String errorCode) {

//                binding.giveawayNofound.setVisibility(View.VISIBLE);
//                binding.progressCircular.setVisibility(View.GONE);
            }


        });


    }

    private void callGiveawayData(String giveawayId) {

        APIGiveawayByLink apiGiveawayByLink = new APIGiveawayByLink();
        apiGiveawayByLink.getgiveawayByLink(giveawayId, new APIGiveawayByLink.AuthResponseCallback() {


            public void onSuccess(List<RepoGiveawayByLink> modifiedList, String giveawayId, String giveawayName, String giveawayType, String giveawayPdf, String giveawayStartDate, String giveawayServerDate, String giveawayEndDate, String giveawayWinType, String giveawayWinHint, String winInviter, String team1Name, String team2Name, String team1Image, String team2Image, String joinedCount, String contestTypeNine, String pageTitle, String pageImage, String pageLink, String language, String channelType, String winTitle, String createdbyID, String verified, String postLink, String isFirstTime, String uniquejoinedCount, String isSelfie, String isSelfieImg, String giveawayImage, String creatorWinAmount, String resultPublished, String giveawayPassword, String winnerCode, String winnerAvailable, String statusDone, String joinedCountSpcl, String userLimit) {

                int unqiueJoint =  Integer.parseInt(joinedCountSpcl);
                int userjointCount = Integer.parseInt(contestTypeNine);

                if(resultPublished.equals("1")){

                    Intent intent = new Intent(getApplicationContext(), DetailActivityCompleted.class);
                    intent.putExtra("giveawayId",giveawayId);
                    intent.putExtra("giveawayName", giveawayName);
                    intent.putExtra("giveawayType", giveawayType);
                    intent.putExtra("giveawayPdf", giveawayPdf);
                    intent.putExtra("giveawayStartDate", giveawayStartDate);
                    intent.putExtra("giveawayEndDate", giveawayEndDate);

                    intent.putExtra("giveawayCode", winnerCode);
                    intent.putExtra("giveawayPassword", giveawayPassword);
                    intent.putExtra("giveawayWinner", winnerAvailable);

                    intent.putExtra("giveawayWinType",giveawayWinType);

                    intent.putExtra("team1Name", team1Name);
                    intent.putExtra("team2Name", team2Name);
                    intent.putExtra("team1Image", team1Image);
                    intent.putExtra("team2Image", team2Image);

                    intent.putExtra("resultPublished", resultPublished);
                    intent.putExtra("winInviter", winInviter);

                    intent.putExtra("prizeAmount", contestTypeNine);

                    intent.putExtra("channelImage", pageImage);
                    intent.putExtra("channelTitle", winTitle);
                    intent.putExtra("channelVerified", verified);
                    intent.putExtra("channelType", channelType);
                    intent.putExtra("channelLink", pageLink);
                    intent.putExtra("channelCreatedId", createdbyID);
                    intent.putExtra("statusDone", statusDone);
                    intent.putExtra("isFirstTime", isFirstTime);
                    intent.putExtra("isSelfie", isSelfie);
                    intent.putExtra("isSelfieImg", isSelfieImg);
                    intent.putExtra("giveawayImage", giveawayImage);
                    intent.putExtra("creatorWinAmount", creatorWinAmount);
                    intent.putExtra("joinedCountSpcl", joinedCountSpcl);

                    startActivity(intent);
                    finish();
                    deepLoading.setVisibility(View.GONE);

                }else{

//                    if (unqiueJoint >= userjointCount) {
//
//                        alertError.setAnimation(slideDown);
//                        alertError.setVisibility(View.VISIBLE);
//                        int color = ContextCompat.getColor(getApplicationContext(), R.color.apptheme); // or Color.parseColor("#FF0000")
//                        ViewCompat.setBackgroundTintList(alertError, ColorStateList.valueOf(color));
//
//                        errorMessage.setText("Prediction Comppleted, Join another Giveaway");
//                        new Handler().postDelayed(new Runnable() {
//                            @Override
//                            public void run() {
//                                alertError.setVisibility(View.GONE);
//                            }
//                        }, 4000);
//                        deepLoading.setVisibility(View.GONE);
//
//                    } else if (unqiueJoint * 2 > userjointCount) {
//
//                        if (ContextCompat.checkSelfPermission(getApplicationContext(),
//                                Manifest.permission.CAMERA)
//                                == PackageManager.PERMISSION_GRANTED) {
//
//                            openCamera2("1",joinedCountSpcl,contestTypeNine);
//
//                        } else {
//
//                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
//                        }
//
//                    }else if (unqiueJoint * 2 >= userjointCount) {
//
//                        if (ContextCompat.checkSelfPermission(getApplicationContext(),
//                                Manifest.permission.CAMERA)
//                                == PackageManager.PERMISSION_GRANTED) {
//
//                            openCamera2("1",joinedCountSpcl,contestTypeNine);
//
//                        } else {
//
//                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
//                        }
//
//                    }else{

                        if(resultPublished.equals("0")){

                            Intent intent = new Intent(getApplicationContext(), DetailActivity.class);
                            intent.putExtra("giveawayId", giveawayId);
                            intent.putExtra("giveawayName", giveawayName);
                            intent.putExtra("giveawayType",giveawayType);
                            intent.putExtra("giveawayPdf", giveawayPdf);
                            intent.putExtra("giveawayStartDate", giveawayStartDate);
                            intent.putExtra("giveawayServerDate", giveawayServerDate);
                            intent.putExtra("giveawayEndDate", giveawayEndDate);
                            intent.putExtra("giveawayWinType", giveawayWinType);
                            intent.putExtra("giveawayWinHint", giveawayWinHint);
                            intent.putExtra("winInviter", winInviter);

                            intent.putExtra("team1Name", team1Name);
                            intent.putExtra("team2Name", team2Name);
                            intent.putExtra("team1Image", team1Image);
                            intent.putExtra("team2Image", team2Image);
                            intent.putExtra("joinedCount", joinedCount);

                            intent.putExtra("contestTypeNine", contestTypeNine);

                            intent.putExtra("pageTitle", pageTitle);
                            intent.putExtra("pageImage",pageImage);
                            intent.putExtra("pageLink", pageLink);
                            intent.putExtra("language", language);
                            intent.putExtra("channelType", channelType);

                            intent.putExtra("winTitle", winTitle);
                            intent.putExtra("createdbyID", createdbyID);
                            intent.putExtra("verified", verified);
                            intent.putExtra("postLink", postLink);
                            intent.putExtra("isFirstTime", isFirstTime);
                            intent.putExtra("uniquejoinedCount", uniquejoinedCount);
                            intent.putExtra("isSelfie", isSelfie);
                            intent.putExtra("isSelfieImg", isSelfieImg);
                            intent.putExtra("giveawayImage", giveawayImage);
                            intent.putExtra("creatorWinAmount", creatorWinAmount);
                            intent.putExtra("joinedCountSpcl", joinedCountSpcl);
                            intent.putExtra("qrClick", "1");
                            intent.putExtra("userLimit", userLimit);


                            startActivity(intent);
                            finish();
                            deepLoading.setVisibility(View.GONE);

                        }else{

                            Intent intent = new Intent(getApplicationContext(), DetailActivityCompleted.class);
                            intent.putExtra("giveawayId",giveawayId);
                            intent.putExtra("giveawayName", giveawayName);
                            intent.putExtra("giveawayType", giveawayType);
                            intent.putExtra("giveawayPdf", giveawayPdf);
                            intent.putExtra("giveawayStartDate", giveawayStartDate);
                            intent.putExtra("giveawayEndDate", giveawayEndDate);

                            intent.putExtra("giveawayCode", winnerCode);
                            intent.putExtra("giveawayPassword", giveawayPassword);
                            intent.putExtra("giveawayWinner", winnerAvailable);

                            intent.putExtra("giveawayWinType",giveawayWinType);

                            intent.putExtra("team1Name", team1Name);
                            intent.putExtra("team2Name", team2Name);
                            intent.putExtra("team1Image", team1Image);
                            intent.putExtra("team2Image", team2Image);

                            intent.putExtra("resultPublished", resultPublished);
                            intent.putExtra("winInviter", winInviter);

                            intent.putExtra("prizeAmount", contestTypeNine);

                            intent.putExtra("channelImage", pageImage);
                            intent.putExtra("channelTitle", winTitle);
                            intent.putExtra("channelVerified", verified);
                            intent.putExtra("channelType", channelType);
                            intent.putExtra("channelLink", pageLink);
                            intent.putExtra("channelCreatedId", createdbyID);
                            intent.putExtra("statusDone", statusDone);
                            intent.putExtra("isFirstTime", isFirstTime);
                            intent.putExtra("isSelfie", isSelfie);
                            intent.putExtra("isSelfieImg", isSelfieImg);
                            intent.putExtra("giveawayImage", giveawayImage);
                            intent.putExtra("creatorWinAmount", creatorWinAmount);
                            intent.putExtra("joinedCountSpcl", joinedCountSpcl);

                            startActivity(intent);
                            finish();
                            deepLoading.setVisibility(View.GONE);

                        }



                   // }
                }







            }


            @Override
            public void onError(String errorCode) {
                deepLoading.setVisibility(View.GONE);
            }


        });


    }

    private void callMyProfile(String saveduserID) {

        apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy,String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {

                //callApiGiveAway(testValue);
                SharedPreferences sharedProf = getSharedPreferences("saveProfileData", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorProf = sharedProf.edit();
                editorProf.putString("specialBuy", specialBuy);
                editorProf.putString("claimStatus", claimStatus);
                editorProf.apply();

                streakSubtxt.setText("Your are doing really great "+userName+"!");

            }

            @Override
            public void onError(String errorCode) {
                // Handle error

            }



        });
    }


    private void checkAppNotification() {

        // ********* FIREBASE API *********

        apiFirebase = new APIFirebase();
        apiFirebase.getsignupBlock(new APIFirebase.AuthResponseCallback() {

            @Override
            public void onSuccess(String responseCode, String loginAuth, String notifyAlert, String alertTitle, String alertContent, String registrationBlock) {

                if("1".equals(notifyAlert)){

                    alertNotification.setVisibility(View.VISIBLE);
                    alertNotificationClose.setVisibility(View.GONE);
                    notificationTitle.setText(alertTitle);
                    notificationContent.setText(alertContent);

                }else if("2".equals(notifyAlert)){

                    alertNotification.setVisibility(View.VISIBLE);
                    alertNotificationClose.setVisibility(View.VISIBLE);
                    notificationTitle.setText(alertTitle);
                    notificationContent.setText(alertContent);


                }else{

                    alertNotification.setVisibility(View.GONE);

                }

            }

            @Override
            public void onError(String errorCode) {


            }

        });
    }

    private void checkAppUpadate() {

        apiCommonData = new APICommonData();
        apiCommonData.getcommonData(new APICommonData.AuthResponseCallback() {


            @Override
            public void onSuccess(String shareValue, String shareThreshold, String actualThreshold, String referralThreshold, String referralCommision, String idreferralCommision, String referalUpi, String firebasetrigger, String updateMinimum, String updateMaximum, String referalupiFirst,String distance, String latitude, String longitude,String creatorRange,String creatorOther, String winnerRange, String winnerOther) {

                double minValue = Double.parseDouble(updateMinimum);
                double maxValue = Double.parseDouble(updateMaximum);

                SharedPreferences sharedAds = getSharedPreferences("adsDecider", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorAds = sharedAds.edit();
                editorAds.putString("adsdecide",firebasetrigger);
                editorAds.apply();

                SharedPreferences sharedDistance = getSharedPreferences("distancekm", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorDistance = sharedDistance.edit();
                editorDistance.putString("distance",distance);
                editorDistance.putString("latitude",latitude);
                editorDistance.putString("longitude",longitude);

                editorDistance.putString("creatorRange",creatorRange);
                editorDistance.putString("creatorOther",creatorOther);

                editorDistance.putString("winnerRange",winnerRange);
                editorDistance.putString("winnerOther",winnerOther);

                editorDistance.apply();

                PackageManager packageManager = getPackageManager();
                try {
                    // Get package information
                    PackageInfo packageInfo = packageManager.getPackageInfo(getPackageName(), 0);

                    // Get version code and version name

                    String versionName = packageInfo.versionName;

                    double value = Double.parseDouble(versionName);


                    if (value >= minValue && value <= maxValue) {
                        alertAppUpdate.setVisibility(View.GONE);
                    } else {
                        alertAppUpdate.setVisibility(View.VISIBLE);
                    }

                    mrunTxt1.setText("PLAY & SCORE "+shareThreshold+"pts to\nwin ₹500");
                    mrunTxt2.setText("PLAY & SCORE "+shareThreshold+"pts to\nwin ₹500");
                    mrunTxt3.setText("\uD83D\uDCF1Open monkey run app | \uD83C\uDFAE Play game | \uD83C\uDFAF Score "+shareThreshold+"pts | \uD83D\uDC48 Return back to 'Trezzo' App | \uD83D\uDCB8 Claim & withdraw ₹500");


                } catch (PackageManager.NameNotFoundException e) {
                    e.printStackTrace();
                }


            }

            @Override
            public void onError(String errorCode) {


            }

        });
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                reqNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
            }else{
               // Toast.makeText(getApplicationContext(),"hello",Toast.LENGTH_SHORT).show();

            }        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent); // update stored intent
        // read the requested tab and set it
        if (intent != null && intent.hasExtra(EXTRA_NAV)) {
            int nav = intent.getIntExtra(EXTRA_NAV, R.id.nav_home);
            BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
            bottomNav.setSelectedItemId(nav);

            if (intent.hasExtra("extra_data")) {
                // keep extra on activity intent (we already called setIntent above)
            }
        }
    }

    private String generateTransactionId() {
        Date c = Calendar.getInstance().getTime();
        SimpleDateFormat df = new SimpleDateFormat("ddMMyyyyHHmmss", Locale.getDefault());
        return df.format(c);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(claimEditUpi.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(claimEditAccount.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(ClaimeditIfsc.getWindowToken(), 0);
        }
    }


    //STREAK COUNT TIMER
    private void handleDailyCount(Context context) {

        if (!isWithinTimeWindow()) {
            return; // Outside 8–9 PM
        }

        SharedPreferences prefs = context.getSharedPreferences("daily_prefs", Context.MODE_PRIVATE);

        int count = prefs.getInt("count", 0);
        String lastDate = prefs.getString("last_date", "");

        String today = getTodayDate();
        String yesterday = getYesterdayDate();

        // Already counted today → do nothing
        if (lastDate.equals(today)) {
            return;
        }

        boolean wasReset = false;

        if (lastDate.equals(yesterday) || lastDate.isEmpty()) {
            // Continue streak
            count++;
        } else {
            // ❌ Missed a day → reset
            count = 1;
            wasReset = true;
        }

        prefs.edit()
                .putInt("count", count)
                .putString("last_date", today)
                .apply();

        // ✅ Show UI + Toast
        streakLayout.setVisibility(View.VISIBLE);
        streakCountTxt.setText(String.valueOf(count));
        streakImage.setImageResource(R.drawable.streakfilre);

        if (wasReset) {
            streakSubtxt.setText("Streak reset 😔 Starting again from Day 1");
            streakImage.setImageResource(R.drawable.streakmis);
        } else {
//            Toast.makeText(
//                    context,
//                    "Count updated! Current streak: " + count,
//                    Toast.LENGTH_SHORT
//            ).show();
        }
    }



    private boolean isWithinTimeWindow() {
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);

//        // Start time: 13:33
//        boolean afterStart =
//               // (hour > 20) || (hour == 13 && minute >= 33);
//                (hour > 20);
//
//        // End time: 21:00
//        boolean beforeEnd =
//                (hour < 23);

        // Start time: 20:00 (8:00 PM)
        boolean afterStart = (hour > 20) || (hour == 20 && minute >= 0);

        // End time: 21:00 (9:00 PM)
        boolean beforeEnd = (hour < 21) || (hour == 21 && minute == 0);

        return afterStart && beforeEnd;

    }

    private String getTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }

    private String getYesterdayDate() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(cal.getTime());
    }


    @Override
    public void onDataSend(String data) {

        if(data.equals("1")){
           // monkeyrunLayout.setVisibility(View.VISIBLE);



            if (ContextCompat.checkSelfPermission(getApplicationContext(),
                    Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {

                openCamera();

            } else {

                cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }



        }else if(data.equals("2")){

//            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
//            intent.putExtra(MainActivity.EXTRA_NAV, R.id.nav_profile);
//            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
//            startActivity(intent);

            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com/watch?v=AzEqn3Bncyo"));
            startActivity(intent);


        }else if(data.equals("3")){

            streakHomeLayout.setVisibility(View.VISIBLE);
            AlphaAnimation blinkAnimation = new AlphaAnimation(0.0f, 1.0f);
            blinkAnimation.setDuration(800); // duration of one blink
            blinkAnimation.setStartOffset(0);
            blinkAnimation.setRepeatMode(Animation.REVERSE);
            blinkAnimation.setRepeatCount(Animation.INFINITE);
            streakBlinkTxt.startAnimation(blinkAnimation);

        }else{

        }

    }

    private void openCamera() {
        Intent intent = new Intent(getApplicationContext(), QRScannerActivity.class);
        // intent.putExtra("createType", "18");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        deepLoading.setVisibility(View.GONE);
    }

    private void openCamera2(String alertContent,String joinedSpcl, String totalJoinedCount) {
        Intent intent = new Intent(getApplicationContext(), QRScannerActivity.class);
        intent.putExtra("giveawayalert", alertContent);
        intent.putExtra("joinedSpcl", joinedSpcl);
        intent.putExtra("totalJoinedCount", totalJoinedCount);
        // intent.putExtra("createType", "18");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        deepLoading.setVisibility(View.GONE);
    }





}