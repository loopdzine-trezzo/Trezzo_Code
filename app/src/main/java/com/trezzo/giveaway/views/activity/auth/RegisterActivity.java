package com.trezzo.giveaway.views.activity.auth;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.location.LocationManager;
import android.media.MediaDrm;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.controllers.APIRegister;
import com.trezzo.giveaway.databinding.ActivityAuthenticationBinding;
import com.trezzo.giveaway.databinding.ActivityRegisterBinding;
import com.trezzo.giveaway.views.activity.MainActivity;

import java.util.Arrays;
import java.util.UUID;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private FirebaseAuth firebaseAuth;
    Animation slideDown;
    String str_inviteCode,str_deviceId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // ********* GET INTENT VALUE *********

        Intent intent = getIntent();
        if (intent != null) {
            str_inviteCode = intent.getStringExtra("playstore_invite");
        }else{
            str_inviteCode = "";
        }

        str_deviceId =  getUniqueID();


        // ********* BACK PRESS FUNCTION *********

        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {

                finishAffinity();

            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);


        // ********* FIREBASE AUTH *********

        FirebaseApp.initializeApp(this);
        firebaseAuth = FirebaseAuth.getInstance();


        // ********* UI ELEMENTS *********

        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        if (account != null) {
            String email = account.getEmail();
            String name = account.getDisplayName();

            binding.editTeamname.setText(name);
            binding.editEmail.setText(email);
        }

            slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);

        binding.editInvitecode.setText(str_inviteCode);
        binding.btnInvcode.setPaintFlags(binding.btnInvcode.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.btnInvcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(binding.btnInvcode.getText().toString().equals("Have an Invite Code")){

                    binding.layInvitecode.setVisibility(View.VISIBLE);
                    binding.btnInvcode.setText("Close x");

                }else {

                    binding.layInvitecode.setVisibility(View.GONE);
                    binding.btnInvcode.setText("Have an Invite Code");

                }

            }
        });



        binding.editTeamname.setFilters(new InputFilter[] {filterSpecialCharacters});
        binding.editTeamname.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnRegister.setOnClickListener(v -> {

            binding.progressLoading.setVisibility(View.VISIBLE);
            binding.btnRegister.setVisibility(View.GONE);

            // Hide keyboard
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            View view = getCurrentFocus();
            if (view != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }

            // Continue with your logic
            String userName = binding.editTeamname.getText().toString();
            int userlength = userName.length();

            if (userlength < 4 || userlength > 20) {

                binding.editTeamname.setError("Name must be between 4 and 20 characters");
                binding.progressLoading.setVisibility(View.GONE);
                binding.btnRegister.setVisibility(View.VISIBLE);

            } else{


                String strlatitude = "";
                String strlongitude = "";
                String strcountry = "India";
                String strstate = "";

                APIRegister callSignupBlockApi = new APIRegister();
                callSignupBlockApi.getRegisterResponse(binding.editEmail.getText().toString(), binding.editTeamname.getText().toString(),binding.editInvitecode.getText().toString(),str_deviceId,strlatitude,strlongitude,strstate,strcountry,new APIRegister.AuthResponseCallback() {

                    @Override
                    public void onResponse(String responseCode, String userId, String inviteCode, String userName, String emailId) {

                        SharedPreferences sharedPref = getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPref.edit();
                        editor.putString("userid", userId);
                        editor.putString("inviteCode", inviteCode);
                        editor.putString("userName", userName);
                        editor.putString("emailID", emailId);
                        editor.apply();

                        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                        startActivity(intent);
                        finish();


                    }

                    @Override
                    public void onError(String responseCode) {
                        binding.progressLoading.setVisibility(View.GONE);
                        binding.btnRegister.setVisibility(View.VISIBLE);
                        if(responseCode.equals("User Already Logged in using this device")){

                            binding.alertRegisterError.layoutAlertaldrgt.setVisibility(View.VISIBLE);

                        }else{
                            showErrorMessage(getString(R.string.error_api));
                        }

                    }

                });


            }




        });

        binding.alertRegisterError.btnAlertaldrgt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.alertRegisterError.layoutAlertaldrgt.setVisibility(View.GONE);
                signOut();

            }
        });




    }

    // ********* GOOGLE SIGNING AUTH *********

    private void signOut() {
        GoogleSignInClient googleSignInClient = GoogleSignIn.getClient(this, GoogleSignInOptions.DEFAULT_SIGN_IN);

        googleSignInClient.signOut()
                .addOnCompleteListener(this, task -> {

                    Intent intent = new Intent(RegisterActivity.this, AuthenticationActivity.class);
                    startActivity(intent);
                    finish();
                });
    }

    // ********* LOCATION PERMISSION *********

    private boolean isGPSEnabled() {
        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    // Show GPS settings if GPS is not enabled
    private void promptForGPS() {
        if (!isGPSEnabled()) {
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            startActivity(intent);
        }
    }

    ActivityResultLauncher<String[]> locationPermissionRequest =
            registerForActivityResult(new ActivityResultContracts
                            .RequestMultiplePermissions(), result -> {
                        Boolean fineLocationGranted = result.getOrDefault(
                                Manifest.permission.ACCESS_FINE_LOCATION, false);
                        Boolean coarseLocationGranted = result.getOrDefault(
                                Manifest.permission.ACCESS_COARSE_LOCATION,false);
                        if (fineLocationGranted != null && fineLocationGranted) {

                            // Check GPS status
                            if (!isGPSEnabled()) {
                                promptForGPS();
                            }else{
                                //   getLocation();
                            }

                        } else if (coarseLocationGranted != null && coarseLocationGranted) {
                            // Check GPS status
                            if (!isGPSEnabled()) {
                                promptForGPS();
                            }else{
                                //  getLocation();
                            }
                        } else {

                            SharedPreferences sharedPreferences = getSharedPreferences("LocationDenied", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("denied", "1");
                            editor.apply();

                            // frmlay_alertlocation.setVisibility(View.VISIBLE);


                        }
                    }
            );

//    private void getLocation() {
//        FusedLocationProviderClient fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
//
//        try {
//            fusedLocationClient.getLastLocation()
//                    .addOnSuccessListener(this, location -> {
//                        if (location != null) {
//                            double latitude = location.getLatitude();
//                            double longitude = location.getLongitude();
//
//                            // Call a method to get country and state
//                            getCountryAndState(latitude, longitude);
//                        } else {
//                            getCountryAndStateFailure();
//                        }
//                    })
//
//                    .addOnFailureListener(e -> {
//                        // Handle the failure
//                        getCountryAndStateFailure();
//                        e.printStackTrace();
//                    });
//
//        } catch (SecurityException e) {
//            e.printStackTrace();
//            getCountryAndStateFailure();
//        }
//    }

    // 3. Reverse Geocode to get Country and State
//    private void getCountryAndState(double latitude, double longitude) {
//        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
//        try {
//            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
//            if (addresses != null && !addresses.isEmpty()) {
//                Address address = addresses.get(0);
//                String strlatitude = String.valueOf(latitude);
//                String strlongitude = String.valueOf(longitude);
//                String strcountry = address.getCountryName();
//                String strstate = address.getAdminArea();
//
//                CallRegisterApi callSignupBlockApi = new CallRegisterApi();
//                callSignupBlockApi.getRegisterResponse(binding.editEmail.getText().toString(), binding.editTeamname.getText().toString(),binding.editInvitecode.getText().toString(),str_deviceId, strlatitude,strlongitude,strstate,strcountry,new CallRegisterApi.AuthResponseCallback() {
//
//                    @Override
//                    public void onResponse(String responseCode, String userId, String inviteCode) {
//
//                        SharedPreferences sharedPref = getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
//                        SharedPreferences.Editor editor = sharedPref.edit();
//                        editor.putString("userid", userId);
//                        editor.putString("inviteCode", inviteCode);
//                        editor.apply();
//
//                        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
//                        startActivity(intent);
//                        finish();
//
//
//                    }
//
//                    @Override
//                    public void onError(String responseCode) {
//
//                        if(responseCode.equals("User Already Logged in using this device")){
//
//                            binding.alertRegisterError.layoutAlertaldrgt.setVisibility(View.VISIBLE);
//
//                        }else{
//                            showErrorMessage(getString(R.string.error_api));
//                        }
//
//                    }
//
//                });
//
//
//            } else {
//                getCountryAndStateFailure();
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//            getCountryAndStateFailure();
//        }
//    }

//    private void getCountryAndStateFailure() {
//
//        String strlatitude = "";
//        String strlongitude = "";
//        String strcountry = "India";
//        String strstate = "";
//
//        CallRegisterApi callSignupBlockApi = new CallRegisterApi();
//        callSignupBlockApi.getRegisterResponse(binding.editEmail.getText().toString(), binding.editTeamname.getText().toString(),binding.editInvitecode.getText().toString(),str_deviceId,strlatitude,strlongitude,strstate,strcountry,new CallRegisterApi.AuthResponseCallback() {
//
//            @Override
//            public void onResponse(String responseCode, String userId, String inviteCode) {
//
//                SharedPreferences sharedPref = getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
//                SharedPreferences.Editor editor = sharedPref.edit();
//                editor.putString("userid", userId);
//                editor.putString("inviteCode", inviteCode);
//                editor.apply();
//
//                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
//                startActivity(intent);
//                finish();
//
//
//            }
//
//            @Override
//            public void onError(String responseCode) {
//
//                if(responseCode.equals("User Already Logged in using this device")){
//
//                    binding.alertRegisterError.layoutAlertaldrgt.setVisibility(View.VISIBLE);
//
//                }else{
//                    showErrorMessage(getString(R.string.error_api));
//                }
//
//            }
//
//        });
//    }


    // ********* SPECIAL CHARACTER FILTER *********

    private final InputFilter filterSpecialCharacters = new InputFilter() {
        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            // Define a regex pattern for allowed characters
            String allowedCharacters = "^[a-zA-Z0-9 ]*$";

            // Check each character
            for (int i = start; i < end; i++) {
                if (!String.valueOf(source.charAt(i)).matches(allowedCharacters)) {
                    return ""; // Block the character
                }
            }
            return null; // Accept the input
        }
    };


    // ********* ERROR MESSAGE *********

    private void showErrorMessage(String content) {

        binding.alertError.errorNotify.setAnimation(slideDown);
        int color = ContextCompat.getColor(this, R.color.apptheme); // or Color.parseColor("#FF0000")
        ViewCompat.setBackgroundTintList(binding.alertError.errorNotify, ColorStateList.valueOf(color));
        binding.alertError.errorNotify.setVisibility(View.VISIBLE);
        binding.alertError.errorMessage.setText(content);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.alertError.errorNotify.setVisibility(View.GONE);
            }
        }, 4000);
    }

    // ********* UNIQUE ID *********

    @Nullable
    String getUniqueID() {
        UUID wideVineUuid = new UUID(-0x121074568629b532L, -0x5c37d8232ae2de13L);
        try {
            MediaDrm wvDrm = new MediaDrm(wideVineUuid);
            byte[] wideVineId = wvDrm.getPropertyByteArray(MediaDrm.PROPERTY_DEVICE_UNIQUE_ID);
            return Arrays.toString(wideVineId);
        } catch (Exception e) {
            // Inspect exception
            return null;
        }
        // Close resources with close() or release() depending on platform API
        // Use ARM on Android P platform or higher, where MediaDrm has the close() method
    }

    @Override
    protected void onPause() {
        super.onPause();
//        if (checkRegister != null) {
//            checkRegister.cancelCall(); // cancel ongoing API request
//        }
    }

}