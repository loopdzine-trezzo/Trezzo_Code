package com.trezzo.giveaway.views.activity.auth;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.location.Address;
import android.location.Geocoder;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.RemoteException;
import android.provider.Settings;
import android.text.Html;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.ScaleAnimation;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.installreferrer.api.InstallReferrerClient;
import com.android.installreferrer.api.InstallReferrerStateListener;
import com.android.installreferrer.api.ReferrerDetails;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.Task;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.controllers.APIFirebase;
import com.trezzo.giveaway.databinding.ActivityAuthenticationBinding;
import com.trezzo.giveaway.views.activity.MainActivity;
import com.trezzo.giveaway.controllers.APICheckUser;
import com.trezzo.giveaway.views.activity.OwnGiveaway;
import com.trezzo.giveaway.views.activity.QRGenerator;
import com.trezzo.giveaway.views.activity.TestingActvity;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AuthenticationActivity extends AppCompatActivity {


    private ActivityAuthenticationBinding binding;

    // ********* Google Signin Auth *********
    GoogleSignInClient googleSignInClient;
    private ActivityResultLauncher<Intent> signInLauncher;

    // ********* check_user_email *********
    APICheckUser apiCheckUser;


    // ********* INSTALL INVITECODE *********
    InstallReferrerClient referrerClient;
    String referrer = "";
    String registrationBlock;

    // ********* ANIMATION *********
    Animation slideDown;

    APIFirebase apiFirebase;


    ScaleAnimation zoomInOut;
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAuthenticationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.statuscolor));
        }


        // ********* GOOGLE SIGNING AUTH *********

        GoogleSignInOptions googleSignInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(AuthenticationActivity.this, googleSignInOptions);



        //Binding Layout Call

        /*ANIMATION*/
        slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);

        /*TEXT Call*/
        String htmlText = "Join Giveaways Around You & <font color='#4D43FE'>Win Rewards</font> Daily";
        binding.txtTitle.setText(Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY));

        /*Image Call*/
        zoomInOut = new ScaleAnimation(
                0.9f, 1.0f, // Scale from 100% to 120% on X-axis
                0.9f, 1.0f, // Scale from 100% to 120% on Y-axis
                Animation.RELATIVE_TO_SELF, 0.8f, // Pivot point X (center)
                Animation.RELATIVE_TO_SELF, 0.8f  // Pivot point Y (center)
        );
        zoomInOut.setDuration(1000); // Animation duration
        zoomInOut.setRepeatMode(Animation.REVERSE); // Reverse the animation
        zoomInOut.setRepeatCount(Animation.INFINITE); // Repeat indefinitely
        binding.imgIcon.startAnimation(zoomInOut);


        /*Button GoogleSignin*/
        binding.btnGooglesignin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Trigger Google Sign-In

//                binding.progressLoading.setVisibility(View.VISIBLE);
//                binding.btnGooglesignin.setVisibility(View.GONE);
//
//                Intent signInIntent = googleSignInClient.getSignInIntent();
//                signInLauncher.launch(signInIntent);

         CallRegisterApi(binding.editEmailId.getText().toString());

            }
        });

        //SHORTCUT
        binding.btnShortcut.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {

                ShortcutManager shortcutManager = getSystemService(ShortcutManager.class);

                if (shortcutManager != null && shortcutManager.isRequestPinShortcutSupported()) {

                    boolean shortcutExists = false;

                    for (ShortcutInfo shortcut : shortcutManager.getPinnedShortcuts()) {
                        if ("shortcut_id".equals(shortcut.getId())) {
                            shortcutExists = true;
                            break;
                        }
                    }

                    if (!shortcutExists) {
                        ShortcutInfo shortcut = new ShortcutInfo.Builder(AuthenticationActivity.this, "shortcut_id")
                                .setShortLabel("Trezzo QR")
                                .setLongLabel("Trezzo QR")
                                .setIcon(Icon.createWithResource(AuthenticationActivity.this, R.mipmap.ic_launcher_qr))
                                .setIntent(new Intent(AuthenticationActivity.this, QRGenerator.class)
                                        .setAction(Intent.ACTION_VIEW))
                                .build();

                        shortcutManager.requestPinShortcut(shortcut, null);
                        showErrorMessage("Shortcut created on your phone home screen to generate QR as merchant");
                    } else {
                       // showErrorMessage("Shortcut already exists on home screen");
                        Intent intent = new Intent(getApplicationContext(),QRGenerator.class);
                        startActivity(intent);
                    }
                }else{
                    Intent intent = new Intent(getApplicationContext(),QRGenerator.class);
                    startActivity(intent);
                }

            }
        });

        /*Button PhoneSignin*/
        binding.btnPhonesignin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                signOut();
            }
        });


        /*Button AlreadyRegister*/
        binding.alertBlock.btnAlertaldrgt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertBlock.layoutAlertaldrgt.setVisibility(View.GONE);
                signOut();
            }
        });

        binding.btnPhonesignin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                Intent intent = new Intent(AuthenticationActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });





// ********* GOOGLE SIGNING AUTH *********

        signInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        // Get the data from the result
                        Intent data = result.getData();
                        if (data != null) {
                            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);

                            try {
                                GoogleSignInAccount account = task.getResult(ApiException.class);

                                if (account != null) {
                                    // Get email and username
                                    String email = account.getEmail();
                                    String username = account.getDisplayName();

                                    // Call CheckEmailAuth Class
                                      CallRegisterApi(email);

                                } else {
                                    // If account is null, show error
                                }
                            } catch (ApiException e) {
                                if (e.getStatusCode() == GoogleSignInStatusCodes.SIGN_IN_CANCELLED) {
                                    // Sign-in was canceled
                                    binding.progressLoading.setVisibility(View.GONE);
                                    binding.btnGooglesignin.setVisibility(View.VISIBLE);

                                } else {
                                    // Other errors
                                    binding.progressLoading.setVisibility(View.GONE);
                                    binding.btnGooglesignin.setVisibility(View.VISIBLE);

                                }
                            }
                        }
                    } else {
                        // Handle case where result is not OK
                        binding.progressLoading.setVisibility(View.GONE);
                        binding.btnGooglesignin.setVisibility(View.VISIBLE);
                    }
                });


        // ********* BACK PRESS FUNCTION *********

        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {

                finish();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);


    }




    // ********* API CHECK EMAIL *********

    private void CallRegisterApi(String email) {
        apiCheckUser = new APICheckUser();
        apiCheckUser.getAuthResponse(email, new APICheckUser.AuthResponseCallback() {

            @Override
            public void onSuccess(String responseCode, String userId,String inviteCode, String userName, String emailId, String specialBuy) {
                SharedPreferences sharedPref = getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPref.edit();
                editor.putString("userid", userId);
                editor.putString("inviteCode", inviteCode);
                editor.putString("userName", userName);
                editor.putString("emailID", emailId);
                editor.apply();

//                SharedPreferences prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
//                String todayDate = getTodayDate();
//                SharedPreferences.Editor editorQR = prefs.edit();
//                editorQR.putString("last_click_date", todayDate);
//                editorQR.apply();
                String todayDate = getTodayDate();
                SharedPreferences prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editorQR = prefs.edit();
                editorQR.putString("last_click_date", todayDate);
                editorQR.putInt("count", 10);
                editorQR.apply();

                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String responseCode) {

                if("400".equals(responseCode)){

                    //New Signin

                        referrerClient = InstallReferrerClient.newBuilder(AuthenticationActivity.this).build();
                        referrerClient.startConnection(new InstallReferrerStateListener() {

                            @RequiresApi(api = Build.VERSION_CODES.O)
                            @Override
                            public void onInstallReferrerSetupFinished(int responseCode) {

                                switch (responseCode) {

                                    // we are using switch case to check the response.
                                    case InstallReferrerClient.InstallReferrerResponse.OK:
                                        // this case is called when the status is OK and
                                        ReferrerDetails response = null;
                                        try {
                                            // on below line we are getting referrer details
                                            // by calling get install referrer.
                                            response = referrerClient.getInstallReferrer();

                                            // on below line we are getting referrer url.
                                            // String referrerUrl ="tracking_id=hH9zS7yguyGcMipSqzzg0w";
                                            String referrerUrl = response.getInstallReferrer();
                                            referrer = response.getInstallReferrer();



                                            Pattern pattern = Pattern.compile("tracking_id=(.*)");
                                            Matcher matcher = pattern.matcher(referrerUrl);

                                            if (matcher.find()) {

                                                int startIndex = referrerUrl.indexOf("tracking_id=") + "tracking_id=".length();

                                                if (startIndex != -1) {
                                                    // Extract the tracking_id value


                                                    String trackingId = referrerUrl.substring(startIndex);
                                                    if(trackingId.isEmpty()){

                                                        Intent intent = new Intent(getApplicationContext(), RegisterActivity.class);
                                                        intent.putExtra("playstore_invite","");
                                                        startActivity(intent);
                                                        finish();


                                                    }else{

                                                        Intent intent = new Intent(getApplicationContext(), RegisterActivity.class);
                                                        intent.putExtra("playstore_invite",trackingId);
                                                        startActivity(intent);
                                                        finish();
                                                    }

                                                }else{

                                                    Intent intent = new Intent(getApplicationContext(), RegisterActivity.class);
                                                    intent.putExtra("playstore_invite","");
                                                    startActivity(intent);
                                                    finish();

                                                }


                                            } else {

                                                Intent intent = new Intent(getApplicationContext(), RegisterActivity.class);
                                                intent.putExtra("playstore_invite","");
                                                startActivity(intent);
                                                finish();

                                            }



                                        } catch (RemoteException e) {
                                            // handling error case.
                                            e.printStackTrace();
                                        }
                                        break;
                                    case InstallReferrerClient.InstallReferrerResponse.FEATURE_NOT_SUPPORTED:
                                        // API not available on the current Play Store app.

                                        showErrorMessage("Feature not supported. Please try again later.");


                                        break;
                                    case InstallReferrerClient.InstallReferrerResponse.SERVICE_UNAVAILABLE:
                                        // Connection couldn't be established.
                                        showErrorMessage("Fail to establish connection. Please try again later.");


                                        break;
                                }

                            }

                            @Override
                            public void onInstallReferrerServiceDisconnected() {
                                // Try to restart the connection on the next request to
                                // Google Play by calling the startConnection() method.
                                showErrorMessage("Service disconnected. Please try again later.");

                            }

                        });




                }else{
                    showErrorMessage(getString(R.string.error_api));

                }

            }
        });
    }


    private void showErrorMessage(String content) {

        binding.alertError.errorNotify.setAnimation(slideDown);
        binding.alertError.errorNotify.setVisibility(View.VISIBLE);
        binding.alertError.errorMessage.setText(content);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.alertError.errorNotify.setVisibility(View.GONE);
            }
        }, 4000);
    }


    private void signOut() {
        GoogleSignInClient googleSignInClient = GoogleSignIn.getClient(this, GoogleSignInOptions.DEFAULT_SIGN_IN);

        googleSignInClient.signOut()
                .addOnCompleteListener(this, task -> {
                });
    }


    @Override
    protected void onResume() {
        super.onResume();
        /*Image Call*/
        binding.imgIcon.startAnimation(zoomInOut);
        checkAppSignup();
    }

    private void checkAppSignup() {

        apiFirebase = new APIFirebase();
        apiFirebase.getsignupBlock(new APIFirebase.AuthResponseCallback() {

            @Override
            public void onSuccess(String responseCode, String loginAuth, String notifyAlert, String alertTitle, String alertContent, String registerBlock) {


                registrationBlock = registerBlock;

                if("1".equals(loginAuth)){
                    binding.btnPhonesignin.setVisibility(View.VISIBLE);
                }else{
                    binding.btnPhonesignin.setVisibility(View.GONE);
                }


            }

            @Override
            public void onError(String errorCode) {

            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        /*Image Call*/
        binding.imgIcon.clearAnimation();
    }

    @Override
    protected void onStop() {
        super.onStop();
        /*Image Call*/
        binding.imgIcon.clearAnimation();
    }


    //GPS LOCATION FUNCTION

    private String getTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        return sdf.format(new Date());
    }


}