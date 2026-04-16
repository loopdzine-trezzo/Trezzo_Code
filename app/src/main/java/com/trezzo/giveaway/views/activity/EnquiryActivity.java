package com.trezzo.giveaway.views.activity;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.view.animation.ScaleAnimation;
import android.view.inputmethod.InputMethodManager;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.adapter.AdapterEnquiryList;
import com.trezzo.giveaway.controllers.APIEnquiryList;
import com.trezzo.giveaway.controllers.APICreateMSG;
import com.trezzo.giveaway.controllers.APIEnquiryStatus;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.databinding.ActivityEnquiryBinding;
import com.trezzo.giveaway.repository.RepoGiveawayEnquiry;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class EnquiryActivity extends AppCompatActivity {

    ActivityEnquiryBinding binding;
    String saveduserID,winnerUserID,creatorUserID,giveawayID,statusDone;

    String paymentStatus = "1";

    private int[] androidColors;
    private Random random;

    private APIEnquiryList apiEnquiryList;
    private AdapterEnquiryList adapterEnquiryList;

    private static final int PICK_IMAGE_REQUEST = 1001;

    private String imageBase64 = null;
    private String imageFileName = null;
    private String imgExtension = null;

    String enquiryProcessDone = null;

    String giveawayName,giveawayEndDate,channelVerified,isFirstTime,isSelfieImg,isSelfie,giveawayType;

    Animation slideDown;

    String msgAddOn = "1";

    private static final int CAMERA_REQUEST_CODE = 100;

    String loadAuthType = "0";

    private Uri photoUri;
    private String currentPhotoPath,promoterId,promoterName;

    private Uri createImageUri() throws IOException {
        String fileName = "selfie_" + System.currentTimeMillis();
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(fileName, ".png", storageDir);

        currentPhotoPath = image.getAbsolutePath();

        return FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                image
        );
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // EdgeToEdge.enable(this);
        binding = ActivityEnquiryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.themeblack2));

        this.androidColors = getResources().getIntArray(R.array.androidcolors);
        this.random = new Random();

        SharedPreferences sharedPrefUser = getApplicationContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPrefUser.getString("userid", "");

        Intent intent = getIntent();
        giveawayName = intent.getStringExtra("giveawayName");
        giveawayEndDate = intent.getStringExtra("giveawayEndDate");
        channelVerified = intent.getStringExtra("channelVerified");
        isFirstTime = intent.getStringExtra("isFirstTime");
        statusDone = intent.getStringExtra("statusDone");
        isSelfie = intent.getStringExtra("isSelfie");
        isSelfieImg = intent.getStringExtra("isSelfieImg");
        giveawayType = intent.getStringExtra("giveawayType");
        promoterId = intent.getStringExtra("promoterId");
        promoterName = intent.getStringExtra("promoterName");



        SharedPreferences sharedPref = getSharedPreferences("winner_prefs", Context.MODE_PRIVATE);
        winnerUserID = sharedPref.getString("WINNER_USER_ID", "");
        creatorUserID = sharedPref.getString("CREATOR_USER_ID", "");
        giveawayID = sharedPref.getString("GIVEAWAY_ID", "");
      //  statusDone = sharedPref.getString("STATUS_DONE", "");
        //giveawayID ="164";
        // winnerUserID = "3";

        binding.txtName.setText(giveawayName);





        slideDown = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_down);

        SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
        Date date = null;
        try {
            date = inputFormat.parse(giveawayEndDate);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        String output = outputFormat.format(date);


        if(channelVerified.equals("0")){

            if(isFirstTime.equals("1")){
                binding.txtDate.setText(output + " | \uD83D\uDEE1 Trezzo Assured");

            }else{

                binding.txtDate.setText(output + " | Creator Responsible");

            }

        } else if (channelVerified.equals("2")) {

            if(isFirstTime.equals("1")){
                binding.txtDate.setText(output + " | \uD83D\uDEE1 Trezzo Assured");

            }else{

                binding.txtDate.setText(output + " | Creator Responsible");

            }

        }else{
            binding.txtDate.setText(output + " | \uD83D\uDEE1 Trezzo Assured");
        }



        if (statusDone.equals("0")) {
            binding.enquirystatusTxt.setText("Pending");
            binding.enquirystatusTxt.setVisibility(View.GONE);

        }else if (statusDone.equals("2")) {
            binding.enquirystatusTxt.setVisibility(View.GONE);

        } else {
            binding.enquirystatusTxt.setText("Reported");
            binding.enquirystatusTxt.setVisibility(View.VISIBLE);
            binding.enquirystatusTxt.setTextColor(Color.parseColor("#FE303E")); // HEX color

            int color = ContextCompat.getColor(this, R.color.instred2); // or Color.parseColor("#FF0000")
            ViewCompat.setBackgroundTintList(binding.enquirystatusTxt, ColorStateList.valueOf(color));

        }


        if (creatorUserID.equals(saveduserID) || winnerUserID.equals(saveduserID)|| promoterId.equals(saveduserID)) {

            binding.enquiryBox.setFocusable(true);
            binding.enquiryBox.setClickable(true);

            binding.sendEnquiry2.setVisibility(View.GONE);
            binding.sendEnquiry.setVisibility(View.VISIBLE);
            binding.notifyError.setVisibility(View.GONE);

        } else if (saveduserID.equals("147")){

            binding.enquiryBox.setFocusable(true);
            binding.enquiryBox.setClickable(true);

            binding.sendEnquiry2.setVisibility(View.GONE);
            binding.sendEnquiry.setVisibility(View.VISIBLE);
            binding.notifyError.setVisibility(View.GONE);


        }else{

//            binding.enquiryBox.setFocusable(true);
//            binding.enquiryBox.setClickable(true);
//
//            binding.sendEnquiry2.setVisibility(View.GONE);
//            binding.sendEnquiry.setVisibility(View.VISIBLE);
//            binding.notifyError.setVisibility(View.GONE);

            binding.enquiryBox.setFocusable(false);
            binding.enquiryBox.setClickable(false);

            binding.sendEnquiry2.setVisibility(View.VISIBLE);
            binding.sendEnquiry.setVisibility(View.GONE);
            binding.notifyError.setVisibility(View.VISIBLE);
            binding.attachFile.setVisibility(View.GONE);


        }

        callCreatedProfile(creatorUserID);


        CallEnquiry();

//        if(winnerUserID.equals(saveduserID)){
//
//            if(isSelfie.equals("0")){
//                binding.alertverifyIdy.identityAlert.setVisibility(View.VISIBLE);
//            }else{
//                binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);
//            }
//
//
//        }


        binding.alertsecuredinfo.directClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertsecuredinfo.directLayout.setVisibility(View.GONE);
            }
        });

        binding.alertsecuredinfo.directOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertsecuredinfo.directLayout.setVisibility(View.GONE);
            }
        });

        binding.securedInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertsecuredinfo.directLayout.setVisibility(View.VISIBLE);
            }
        });


        binding.sendEnquiry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                    if(TextUtils.isEmpty(imageFileName)){

                        if(TextUtils.isEmpty(binding.enquiryBox.getText().toString())){
                            binding.enquiryBox.setError("Message can't empty!");
                        }else{
                            CallSendEnquiry("1");
                        }

                    }else{
                        CallSendEnquiry("2");
                    }



            }
        });

        if(creatorUserID.equals(saveduserID) || winnerUserID.equals(saveduserID)|| promoterId.equals(saveduserID)){


            binding.uparrowimage.setVisibility(View.VISIBLE);
            binding.downarrowimage.setVisibility(View.GONE);
            binding.pinnedInfo.setVisibility(View.VISIBLE);
        }else{

            binding.uparrowimage.setVisibility(View.GONE);
            binding.downarrowimage.setVisibility(View.VISIBLE);
            binding.pinnedInfo.setVisibility(View.GONE);

        }



        binding.enquiryBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(creatorUserID.equals(saveduserID) || winnerUserID.equals(saveduserID)|| promoterId.equals(saveduserID)){


                }else if("147".equals(saveduserID)){

                }else{

                    showErrorMessage("Only winner and creator can chat with each other, other users can only read it");

                }
            }
        });

        binding.attachFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImagePicker();
            }
        });

        binding.showImgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.imagePreview.setVisibility(View.GONE);
            }
        });


        if(winnerUserID.equals(saveduserID)){
            binding.updateEnquiryStatus.setVisibility(View.VISIBLE);
        }else{
            binding.updateEnquiryStatus.setVisibility(View.GONE);

        }

        if(statusDone.equals("0")){

            if("147".equals(saveduserID)){
                binding.updateEnquiryStatus.setVisibility(View.VISIBLE);
                binding.adminEnquiryClick.setVisibility(View.VISIBLE);
            }else{
                binding.adminEnquiryClick.setVisibility(View.GONE);
            }


        }else{

            binding.updateEnquiryStatus.setVisibility(View.GONE);
            binding.alertEnquiryUpdate.alertUpdateEnquiry.setVisibility(View.GONE);

            if (winnerUserID.equals(saveduserID)){
                binding.enquiryBox.setFocusable(false);
                binding.enquiryBox.setClickable(false);

                binding.sendEnquiry2.setVisibility(View.VISIBLE);
                binding.sendEnquiry.setVisibility(View.GONE);
                //binding.notifyError.setVisibility(View.VISIBLE);
                binding.attachFile.setVisibility(View.GONE);

            }

            if("147".equals(saveduserID)){
                binding.updateEnquiryStatus.setVisibility(View.VISIBLE);
                binding.adminEnquiryClick.setVisibility(View.VISIBLE);
            }else{
                binding.adminEnquiryClick.setVisibility(View.GONE);
            }



        }



        binding.adminEnquiryClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                paymentStatus="2";
                binding.alertEnquiryUpdate.alertUpdateEnquiry.setVisibility(View.VISIBLE);
            }
        });

        binding.updateEnquiryClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());

                try {
                    Date endDate = sdf.parse(giveawayEndDate);
                    Date now = new Date();

                    // Add 24 hours to endDate
                    long endPlus24hMillis = endDate.getTime() + (12 * 60 * 60 * 1000);
                    Date endPlus24h = new Date(endPlus24hMillis);

                    if (now.after(endPlus24h)) {
                        // ✅ 24 hours passed after end date
                        binding.alertEnquiryUpdate.alertUpdateEnquiry.setVisibility(View.VISIBLE);
                    } else {
                        // ❌ Not yet 24 hours
                        showErrorMessage("Report can only be done after 12 hours.");
                    }

                } catch (ParseException e) {
                    e.printStackTrace();
                }




            }
        });

        binding.alertEnquiryUpdate.alertUpdateEnquiryClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertEnquiryUpdate.alertUpdateEnquiry.setVisibility(View.GONE);
            }
        });


        final Animation zoomIn = AnimationUtils.loadAnimation(this, R.anim.zoom_in);
        final Animation zoomOut = AnimationUtils.loadAnimation(this, R.anim.zoom_out);

        // Optional: give the zoom-in a nice overshoot/bounce feel (works for ObjectAnimator too)
        try {
            zoomIn.setInterpolator(new OvershootInterpolator());
        } catch (Exception ignored) {}


        binding.alertEnquiryUpdate.alertUpdateEnquiryClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if ( binding.alertEnquiryUpdate.signupAgeverifyCheckbox.isChecked()) {

                    APIEnquiryStatus apiEnquiryStatus = new APIEnquiryStatus();
                    apiEnquiryStatus.getEnquiryStatus(giveawayID,paymentStatus, new APIEnquiryStatus.AuthResponseCallback() {

                        @Override
                        public void onResponse(String responseCode) {
                            binding.updateEnquiryStatus.setVisibility(View.GONE);
                            binding.alertEnquiryUpdate.alertUpdateEnquiry.setVisibility(View.GONE);
                            binding.enquiryBox.setFocusable(false);
                            binding.enquiryBox.setClickable(false);

                            binding.sendEnquiry2.setVisibility(View.VISIBLE);
                            binding.sendEnquiry.setVisibility(View.GONE);
                            //   binding.notifyError.setVisibility(View.VISIBLE);
                            binding.attachFile.setVisibility(View.GONE);
                            if(paymentStatus.equals("2")){
                                binding.enquiryBox.setText("Payment Recieved");
                            }else{
                                binding.enquiryBox.setText("I confirm that my reward has been received");
                            }

                            if (TextUtils.isEmpty(binding.enquiryBox.getText().toString())) {
                                binding.enquiryBox.setError("Message can't empty!");
                            } else {

                                binding.enquirystatusTxt.setText("Reported");
                                binding.enquirystatusTxt.setVisibility(View.VISIBLE);
                                binding.enquirystatusTxt.setTextColor(Color.parseColor("#FE303E")); // HEX color

                                int color = ContextCompat.getColor(getApplicationContext(), R.color.instred2); // or Color.parseColor("#FF0000")
                                ViewCompat.setBackgroundTintList(binding.enquirystatusTxt, ColorStateList.valueOf(color));

                                if (TextUtils.isEmpty(imageFileName)) {
                                    CallSendEnquiry("1");
                                } else {
                                    CallSendEnquiry("2");
                                }

                            }

                            enquiryProcessDone = "1";

                        }

                        @Override
                        public void onError(String responseCode) {

                        }

                    });

                } else {



                    binding.alertEnquiryUpdate.checkboxholder.startAnimation(zoomIn);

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
                                binding.alertEnquiryUpdate.checkboxholder.startAnimation(zoomOut);

                            }
                        }

                        @Override
                        public void onAnimationRepeat(Animation animation) { }
                    });


                }



            }
        });


        //CHAT INFO
        binding.downarrowimage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.uparrowimage.setVisibility(View.VISIBLE);
                binding.downarrowimage.setVisibility(View.GONE);
                binding.pinnedInfo.setVisibility(View.VISIBLE);
            }
        });



        binding.uparrowimage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.uparrowimage.setVisibility(View.GONE);
                binding.downarrowimage.setVisibility(View.VISIBLE);
                binding.pinnedInfo.setVisibility(View.GONE);
            }
        });

        if(channelVerified.equals("1")){
            binding.pinnedInfoLin3.setVisibility(View.GONE);
            binding.pinnedInfoTxt3.setVisibility(View.GONE);
            binding.pinnedInfoTxt4.setVisibility(View.GONE);

            binding.pinnedInfoLin5.setVisibility(View.VISIBLE);
            binding.pinnedInfoTxt5.setVisibility(View.VISIBLE);
        }else{

            if(isFirstTime.equals("1")){
                binding.pinnedInfoLin3.setVisibility(View.GONE);
                binding.pinnedInfoTxt3.setVisibility(View.GONE);
                binding.pinnedInfoTxt4.setVisibility(View.GONE);

                binding.pinnedInfoLin5.setVisibility(View.VISIBLE);
                binding.pinnedInfoTxt5.setVisibility(View.VISIBLE);

            }else{
                binding.pinnedInfoLin3.setVisibility(View.VISIBLE);
                binding.pinnedInfoTxt3.setVisibility(View.VISIBLE);
                binding.pinnedInfoTxt4.setVisibility(View.VISIBLE);

                binding.pinnedInfoLin5.setVisibility(View.GONE);
                binding.pinnedInfoTxt5.setVisibility(View.GONE);

            }
        }

        binding.idRadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // Find the selected RadioButton by ID
                RadioButton radioButton = group.findViewById(checkedId);
                if (radioButton != null) {

                    if(radioButton.getText().equals("account details")){
                        msgAddOn =  "Winner added payment details:";
                    }else{
                        msgAddOn ="1";
                    }
                }
            }
        });

        if( winnerUserID.equals(saveduserID)||"147".equals(saveduserID)){
            binding.relayLayout1.setVisibility(View.VISIBLE);
           // binding.relayLayout1.setBackground(null);
        }else{
            binding.relayLayout1.setVisibility(View.GONE);
           // binding.relayLayout1.setBackground(new ColorDrawable(Color.TRANSPARENT));
        }


        //UPLOAD SELFIE
        binding.alertverifyIdy.uploadSelfie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkCameraPermission();
            }
        });


        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {

                if(TextUtils.isEmpty(enquiryProcessDone)){
                    finish();
                } else if("1".equals(enquiryProcessDone)){

                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                    intent.putExtra(MainActivity.EXTRA_NAV, R.id.nav_refer);
                    // intent.putExtra("extra_data", "some_value"); // 👈 pass extra data
// safe flags so we reuse existing MainActivity if present
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);

                }else{
                    finish();
                }
            }
        };

        // Add the callback to the OnBackPressedDispatcher
        getOnBackPressedDispatcher().addCallback(this, callback);



    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {

            // Permission already granted
            openCamera();

        } else {
            // Request permission
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_REQUEST_CODE);
        }
    }

    private void openCamera() {

        // Hint to use front camera (may be ignored by some OEMs)
//        Bundle extras = new Bundle();
//        extras.putInt("android.intent.extras.CAMERA_FACING", 1); // 0=rear, 1=front
//        extras.putInt("android.intent.extras.LENS_FACING_FRONT", 1);
//        takeSelfie.launch(null); // TakePicturePreview doesn't accept extras directly


        try {
            photoUri = createImageUri();

            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);

            // 🔥 Force Front Camera
            intent.putExtra("android.intent.extras.CAMERA_FACING", 1);
            intent.putExtra("android.intent.extra.USE_FRONT_CAMERA", true);
            intent.putExtra("android.intent.extras.LENS_FACING_FRONT", 1);

            takePictureLauncher.launch(photoUri);

        } catch (IOException e) {
            e.printStackTrace();
        }

//        try {
//            photoUri = createImageUri();
//            takePictureLauncher.launch(photoUri);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_REQUEST_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                // Permission granted
                openCamera();

            } else {
                // Permission denied
                Toast.makeText(this,
                        "Camera permission is required",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }


    private void CallSendEnquiry(String commentType) {


        String messageInfo;


        if (msgAddOn.equals("1")) {
            messageInfo = binding.enquiryBox.getText().toString();
        } else {
            messageInfo = msgAddOn + "\n" + binding.enquiryBox.getText().toString();
        }

        APICreateMSG callSignupBlockApi = new APICreateMSG();
        callSignupBlockApi.getCreateMessageResponse(saveduserID, giveawayID, commentType, messageInfo, imageBase64, imgExtension, new APICreateMSG.AuthResponseCallback() {

            @Override
            public void onResponse(String responseCode) {

                CallEnquiry();
                binding.previewImgLay.setVisibility(View.GONE);

                binding.idRadioGroup.clearCheck();   // clears any selected button
                binding.idBtnJavaRadio.setChecked(true);  // sets Java radio button again
                msgAddOn = "1";

            }

            @Override
            public void onError(String responseCode) {

            }

        });

//        if(loadAuthType.equals("1")){
//            APICreateMSG callSignupBlockApi = new APICreateMSG();
//            callSignupBlockApi.getCreateMessageResponse(saveduserID, giveawayID, commentType, messageInfo, imageBase64, imgExtension, new APICreateMSG.AuthResponseCallback() {
//
//                @Override
//                public void onResponse(String responseCode) {
//
//                    CallEnquiry();
//                    binding.previewImgLay.setVisibility(View.GONE);
//
//                    binding.idRadioGroup.clearCheck();   // clears any selected button
//                    binding.idBtnJavaRadio.setChecked(true);  // sets Java radio button again
//                    msgAddOn = "1";
//
//                }
//
//                @Override
//                public void onError(String responseCode) {
//
//                }
//
//            });
//        }else{
//
//            if(winnerUserID.equals(saveduserID)){
//                binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);
//                hideKeyboard();
//                binding.enquiryBox.setText("");
//            }else{
//
//                APICreateMSG callSignupBlockApi = new APICreateMSG();
//                callSignupBlockApi.getCreateMessageResponse(saveduserID, giveawayID, commentType, messageInfo, imageBase64, imgExtension, new APICreateMSG.AuthResponseCallback() {
//
//                    @Override
//                    public void onResponse(String responseCode) {
//
//                        CallEnquiry();
//                        binding.previewImgLay.setVisibility(View.GONE);
//
//                        binding.idRadioGroup.clearCheck();   // clears any selected button
//                        binding.idBtnJavaRadio.setChecked(true);  // sets Java radio button again
//                        msgAddOn = "1";
//
//                    }
//
//                    @Override
//                    public void onError(String responseCode) {
//
//                    }
//
//                });
//
//            }
//
//
//        }
//




    }



    private void CallEnquiry() {

        apiEnquiryList = new APIEnquiryList();
        apiEnquiryList.getmessageList(giveawayID, new APIEnquiryList.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoGiveawayEnquiry> modifiedList, String idVerfiyList) {

                imageFileName="";

                if(winnerUserID.equals(saveduserID)){

                    if(idVerfiyList.equals("1")){
                        binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);
                    }else{
                        if(giveawayType.equals("15")||giveawayType.equals("18")||giveawayType.equals("20")){
                            binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);
                        }else{
                            binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);
                        }

                    }

                }

//                if(idVerify.equals("1")){
//                    binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);
//                }else{
//                  //  binding.alertverifyIdy.identityAlert.setVisibility(View.VISIBLE);
//                }
//
//                loadAuthType = idVerify;


                hideKeyboard();
                binding.nodataError.setVisibility(View.GONE);
                binding.enquiryBox.setText("");

                if (adapterEnquiryList == null) {

                    adapterEnquiryList = new AdapterEnquiryList(getApplicationContext(), modifiedList, creatorUserID, winnerUserID,saveduserID,statusDone,promoterId,promoterName);
                    adapterEnquiryList.setOnItemClickListener((position, item) -> {

                        if (item.getImage() == null || item.getImage().trim().isEmpty()) {
                            // image is null or empty
                        }else{
                            binding.imagePreview.setVisibility(View.VISIBLE);
                        }


                        Glide.with(getApplicationContext())
                                .asBitmap()
                                .placeholder(R.drawable.card_background) // shown while loading
                                .load(item.getImage())
                                .into(binding.showImgPreview);

                     //   Toast.makeText(getApplicationContext(),item.getImage(),Toast.LENGTH_SHORT).show();

                    });

                    adapterEnquiryList.notifyDataSetChanged();
                    LinearLayoutManager layoutManager =
                            new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.VERTICAL, false);

                    layoutManager.setStackFromEnd(true);

                    binding.recyclerView.setLayoutManager(layoutManager);
                    binding.recyclerView.setAdapter(adapterEnquiryList);

                } else {

                    adapterEnquiryList.getData().clear();        // IMPORTANT: Prevent duplicates
                    adapterEnquiryList.getData().addAll(modifiedList);
                    adapterEnquiryList.notifyDataSetChanged();

                    LinearLayoutManager layoutManager =
                            new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.VERTICAL, false);

                    layoutManager.setStackFromEnd(true);

                    binding.recyclerView.setLayoutManager(layoutManager);
                    binding.recyclerView.setAdapter(adapterEnquiryList);


                }



            }

            @Override
            public void onError(String errorCode) {

                binding.nodataError.setVisibility(View.VISIBLE);

                if(winnerUserID.equals(saveduserID)){

                        if(isSelfie.equals("0")){
                            if(giveawayType.equals("15")||giveawayType.equals("18")||giveawayType.equals("20")){
                                binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);
                            }else{
                                binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);
                            }


                        }else{
                            binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);
                        }


                }
            }



        });


    }

    private void callCreatedProfile(String creatorUserID) {
        APIProfile apiProfile = new APIProfile();
        apiProfile.getprofileResponse(creatorUserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy,String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {

                binding.creatorName.setText(userName);
                binding.creatorIconText.setText(userName);
                if (androidColors != null && androidColors.length > 0) {
                    int randomIndex = random.nextInt(androidColors.length);
                    int randomAndroidColor = androidColors[randomIndex];
                    String colorCode = String.format("#%06x", (0xFFFFFF & randomAndroidColor));

                    binding.creatorImgProfile.setImageResource(R.drawable.circle_button);
                    binding.creatorImgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);
                }


            }

            @Override
            public void onError(String errorCode) {


            }

        });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }


    // Launch camera and return a Bitmap preview
//    private final ActivityResultLauncher<Void> takeSelfie =
//            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
//                if (bitmap != null) {
////                    ByteArrayOutputStream out = new ByteArrayOutputStream();
////                    Bitmap.CompressFormat format = Bitmap.CompressFormat.JPEG; // or PNG/WEBP
////                    imgExtension = "jpg"; // "png" / "webp" to match the format
////                    bitmap.compress(format, 100, out);
//
//                    ByteArrayOutputStream out = new ByteArrayOutputStream();
//
//// PNG is LOSSLESS
//                    Bitmap.CompressFormat format = Bitmap.CompressFormat.PNG;
//                    imgExtension = "png";
//
//                    bitmap.compress(format, 100, out); // quality ignored for PNG
//
//                    byte[] bytes = out.toByteArray();
//                    imageBase64 =  android.util.Base64.encodeToString(bytes, Base64.NO_WRAP);
//
//
//
////                    byte[] bytes = out.toByteArray();
////                    imageBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP);
//
//                    if (!imageBase64.isEmpty()) {
//                        binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);
//                        loadAuthType= "1";
//                        CallSendEnquiry("3");
//                    }
//                }
//            });


    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), result -> {
                if (result) {
                    try {

                        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                                .format(new Date());
                        imageFileName = "Img_" + timeStamp;

                        File file = new File(currentPhotoPath);

                        // Reduce memory usage if image is large
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inSampleSize = 1;

                        Bitmap originalBitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), options);

                        // ✅ Directly use original image (no crop, no watermark)

                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        originalBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);

                        byte[] bytes = out.toByteArray();
                        imageBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP);

                        if (!imageBase64.isEmpty()) {
                            binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);
                            loadAuthType= "1";
                            CallSendEnquiry("3");
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });

//    private String bitmapToBase64(Bitmap bitmap) {
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out); // adjust quality as needed
//        byte[] imageBytes = out.toByteArray();
//        return Base64.encodeToString(imageBytes, Base64.NO_WRAP);
//    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            // Show image using Glide
            Glide.with(this)
                    .load(imageUri)
                    .centerCrop()
                    .into(binding.previewImg);

            if(imageUri == null){
                binding.previewImgLay.setVisibility(View.GONE);
            }else{
                binding.previewImgLay.setVisibility(View.VISIBLE);
            }
            try {
                // Get file name
                imageFileName = getFileNameFromUri(imageUri);

                if (imageFileName != null && imageFileName.contains(".")) {
                    imgExtension = imageFileName.substring(imageFileName.lastIndexOf(".") + 1).toLowerCase();
                }

                // Get bytes of the image
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                byte[] imageBytes = getBytes(inputStream);

                // Convert to Base64
                imageBase64 = android.util.Base64.encodeToString(imageBytes, android.util.Base64.NO_WRAP);

                // Show file name somewhere in UI (for example a TextView)
                binding.userStatus.setText(imageFileName);
//                binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);

                // For debug
            //    Log.d("Base64Image", imageBase64);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }else{
       //  CallEnquiry();
          //  CallSendEnquiry("3");
        }
    }


    private String getFileNameFromUri(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        result = cursor.getString(nameIndex);
                    }
                }
            } finally {
                if (cursor != null) cursor.close();
            }
        }

        if (result == null) {
            // Fallback to last path segment
            result = uri.getLastPathSegment();
        }

        return result;
    }



    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.enquiryBox.getWindowToken(), 0);
        }
    }


    private byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];

        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }

        return byteBuffer.toByteArray();
    }


    private void showErrorMessage(String content) {

        binding.alerterror.errorNotify.setAnimation(slideDown);
        int color = ContextCompat.getColor(this, R.color.apptheme); // or Color.parseColor("#FF0000")
        ViewCompat.setBackgroundTintList(binding.alerterror.errorNotify, ColorStateList.valueOf(color));
        binding.alerterror.errorNotify.setVisibility(View.VISIBLE);
        binding.alerterror.errorMessage.setText(content);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.alerterror.errorNotify.setVisibility(View.GONE);
            }
        }, 4000);
    }


}