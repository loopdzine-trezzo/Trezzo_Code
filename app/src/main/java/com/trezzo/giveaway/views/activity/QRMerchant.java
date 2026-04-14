package com.trezzo.giveaway.views.activity;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.PixelCopy;
import android.view.View;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.ViewCompat;

import com.budiyev.android.codescanner.CodeScanner;
import com.budiyev.android.codescanner.DecodeCallback;
import com.bumptech.glide.Glide;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.Result;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.controllers.APICheckQRCode;
import com.trezzo.giveaway.controllers.APIUpdateQRCode;
import com.trezzo.giveaway.databinding.ActivityQrmerchantBinding;
import com.trezzo.giveaway.helper.AESHelper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class QRMerchant extends AppCompatActivity {

    ActivityQrmerchantBinding binding;

    String verfied = "0";
    String uniqueCode,uniqueCodeCheck="0";

    private ActivityResultLauncher<String> cameraPermissionLauncher;
    private ActivityResultLauncher<String> cameraPermissionLauncher2;
    private ActivityResultLauncher<String> cameraPermissionLauncher3;
    Animation slideDown;
    private CodeScanner mCodeScanner;

    String scannerTriggered = "0";
    String qrTriggered = "0";

    String merchantUserName,merchantID,merchantIDResponse;

    String  verfiedStatus = "0";
    String merchantName;

    String editvalueVisitor,editvalueReward,editvalueCusAmount;

    private Uri photoUri;
    private String currentPhotoPath;


    // Variable to track visibility of sub FABs
    private boolean areAllButtonsEnabled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
      //  EdgeToEdge.enable(this);
        binding = ActivityQrmerchantBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.black));
        }

        //QRSCANNER
        slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);



        cameraPermissionLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.RequestPermission(),
                        isGranted -> {

                            if (isGranted) {

                                binding.alertScanner.qrscanLayout.setVisibility(View.VISIBLE);
                                binding.alertFrame.setVisibility(View.VISIBLE);
                                scannerTriggered = "1";

                            } else {

                                binding.alertError.errorNotify.setAnimation(slideDown);
                                binding.alertError.errorNotify.setVisibility(View.VISIBLE);
                                int color = ContextCompat.getColor(getApplicationContext(), R.color.themeblack2); // or Color.parseColor("#FF0000")
                                ViewCompat.setBackgroundTintList(binding.alertError.errorNotify, ColorStateList.valueOf(color));

                                binding.alertError.errorMessage.setText("Camera Permission Denied ❌");
                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        binding.alertError.errorNotify.setVisibility(View.GONE);
                                    }
                                }, 4000);

                            }

                        });


        cameraPermissionLauncher2 =
                registerForActivityResult(
                        new ActivityResultContracts.RequestPermission(),
                        isGranted -> {

                            if (isGranted) {

                                openImagePicker();

                            } else {

                                binding.alertError.errorNotify.setAnimation(slideDown);
                                binding.alertError.errorNotify.setVisibility(View.VISIBLE);
                                int color = ContextCompat.getColor(getApplicationContext(), R.color.themeblack2); // or Color.parseColor("#FF0000")
                                ViewCompat.setBackgroundTintList(binding.alertError.errorNotify, ColorStateList.valueOf(color));

                                binding.alertError.errorMessage.setText("Camera Permission Denied ❌");
                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        binding.alertError.errorNotify.setVisibility(View.GONE);
                                    }
                                }, 4000);

                            }

                        });

        cameraPermissionLauncher3 =
                registerForActivityResult(
                        new ActivityResultContracts.RequestPermission(),
                        isGranted -> {

                            if (isGranted) {

                                openGallery();

                            } else {

                                binding.alertError.errorNotify.setAnimation(slideDown);
                                binding.alertError.errorNotify.setVisibility(View.VISIBLE);
                                int color = ContextCompat.getColor(getApplicationContext(), R.color.themeblack2); // or Color.parseColor("#FF0000")
                                ViewCompat.setBackgroundTintList(binding.alertError.errorNotify, ColorStateList.valueOf(color));

                                binding.alertError.errorMessage.setText("Camera Permission Denied ❌");
                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        binding.alertError.errorNotify.setVisibility(View.GONE);
                                    }
                                }, 4000);

                            }

                        });


        Intent intent = getIntent();
        merchantUserName = intent.getStringExtra("userName");
        merchantID = intent.getStringExtra("merchantID");
        binding.merchantName.setText(merchantUserName);


        merchantName = merchantUserName.replace("Hi, ","");
        binding.editMername.setText(merchantName);




////
//        generateQRCode(
//                "1");



        SharedPreferences sharedMembership = getApplicationContext().getSharedPreferences("membership", Context.MODE_PRIVATE);
        binding.editVisitreq.setText(sharedMembership.getString("totalVisit", ""));
        binding.editAmount.setText(sharedMembership.getString("spendAmount", ""));
        binding.editDesc.setText(sharedMembership.getString("rewardValue", ""));
        if(merchantName == null || merchantName.isEmpty()){
            binding.editMername.setText(sharedMembership.getString("merchantName", ""));
        }else{
            binding.editMername.setText(merchantName);
        }

        if( binding.editDesc.getText().toString()!= null && !binding.editDesc.getText().toString().isEmpty()){

            binding.merchantTitle.setVisibility(View.VISIBLE);

        }else{

            binding.merchantTitle.setVisibility(View.GONE);
        }

        binding.clickQrScanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                mCodeScanner.startPreview();

                if (ContextCompat.checkSelfPermission(getApplicationContext(),
                        Manifest.permission.CAMERA)
                        == PackageManager.PERMISSION_GRANTED) {


                    binding.alertScanner.qrscanLayout.setVisibility(View.VISIBLE);
                    binding.alertFrame.setVisibility(View.VISIBLE);

                    scannerTriggered = "1";


                } else {

                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
                }
            }
        });

        binding.qrClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                mCodeScanner.startPreview();

                if (ContextCompat.checkSelfPermission(getApplicationContext(),
                        Manifest.permission.CAMERA)
                        == PackageManager.PERMISSION_GRANTED) {


                    binding.alertScanner.qrscanLayout.setVisibility(View.VISIBLE);
                    binding.alertFrame.setVisibility(View.VISIBLE);

                    scannerTriggered = "1";


                } else {

                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
                }
            }
        });

        uniqueCode = "0";

        mCodeScanner = new CodeScanner(this, binding.alertScanner.scannerView);
        mCodeScanner.setDecodeCallback(new DecodeCallback() {
            @Override
            public void onDecoded(@NonNull final Result result) {
                runOnUiThread(new Runnable() {
                    @RequiresApi(api = Build.VERSION_CODES.O)
                    @Override
                    public void run() {
                        // qrText.setText("QR Code Scanning...");

                        String qrCopy = result.getText();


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

                            if (parts.length < 9) {
                                Log.e("DEEPLINK", "Invalid decrypted parts");
                                return;
                            }

                            String shopType = parts[0];   // "shop" or "shops"
                            String customerName = parts[1];
                            String merchantName = parts[2];
                        merchantIDResponse = parts[3];
                            String totalVisit = parts[4];
                            String spendAmount = parts[5];
                            String phoneNumber= parts[6];
                            String emailID = parts[7];
                            String description= parts[8];
                             verfiedStatus= parts[9];
                        uniqueCodeCheck= parts[10];

                             if(totalVisit.equals(verfiedStatus)){

                                 binding.alertScanner.qrscanLayout.setVisibility(View.GONE);
                                 binding.alertFrame.setVisibility(View.GONE);

                               //  binding.alertQrClaimSuccess.setVisibility(View.VISIBLE);
                                // mCodeScanner.stopPreview();
                                 mCodeScanner.releaseResources();

                                 binding.alertScanner.qrscanLayout.setVisibility(View.GONE);
                                 binding.alertFrame.setVisibility(View.GONE);
                                 binding.alertQrClaim.setVisibility(View.VISIBLE);


                             }else{

                                 if(merchantIDResponse.equals(merchantID)){

//                                     if(verfiedStatus.equals("0")){
//
//                                         new AlertDialog.Builder(QRMerchant.this)
//                                                 .setTitle("Scan Success")
//                                                 .setMessage("Verify that all details are correct before creating the QR code. Once generated, changes may not be possible.")
//
//                                                 // .setMessage("Only "+joinedCountSpcl+" out of "+contestTypeNine+" participants (50%) can join via the link. To participate in this giveaway, visit the shop and scan the QR code!")
//                                                 .setPositiveButton("Okay", (dialog, which) -> {
//
//                                                     mCodeScanner.stopPreview();
//                                                     binding.editCusname.setText(customerName);
//                                                     binding.editMername.setText(merchantName);
//                                                     binding.editVisitreq.setText(totalVisit);
//                                                     binding.editAmount.setText(spendAmount);
//                                                     binding.editPhone.setText(phoneNumber);
//                                                     binding.editEmail.setText(emailID);
//                                                     binding.editDesc.setText(description);
//
//                                                     int verfiedData = Integer.parseInt(verfiedStatus)+1;
//                                                     verfied = String.valueOf(verfiedData);
//                                                     binding.approveTxt.setText("Approve customer's "+verfied+" Visit");
//                                                     binding.customerLayout.setVisibility(View.GONE);
//
//                                                     binding.alertScanner.qrscanLayout.setVisibility(View.GONE);
//                                                     binding.alertFrame.setVisibility(View.GONE);
//
//
//                                                     editvalueVisitor = totalVisit;
//                                                     editvalueCusAmount = spendAmount;
//                                                     editvalueReward =description;
//
//
//
//
//
//
//                                                 })
//                                                 .setNegativeButton("Cancel", (dialog, which) -> {
//                                                     // Cancel clicked
//                                                     dialog.dismiss();
//                                                 })
//                                                 .show();
//
//
//                                     }else{

                                         APICheckQRCode apiCheckQRCode = new APICheckQRCode();
                                         apiCheckQRCode.getcheckQRCode(uniqueCodeCheck, new APICheckQRCode.AuthResponseCallback() {


                                             @Override
                                             public void onSuccess() {

                                                 new AlertDialog.Builder(QRMerchant.this)
                                                         .setTitle("Scan Success")
                                                         .setMessage("Verify that all details are correct before creating the QR code. Once generated, changes may not be possible.")

                                                         // .setMessage("Only "+joinedCountSpcl+" out of "+contestTypeNine+" participants (50%) can join via the link. To participate in this giveaway, visit the shop and scan the QR code!")
                                                         .setPositiveButton("Okay", (dialog, which) -> {

                                                           //  mCodeScanner.stopPreview();
                                                             mCodeScanner.releaseResources();
                                                             binding.editCusname.setText(customerName);
                                                             binding.editMername.setText(merchantName);
                                                             binding.editVisitreq.setText(totalVisit);
                                                             binding.editAmount.setText(spendAmount);
                                                             binding.editPhone.setText(phoneNumber);
                                                             binding.editEmail.setText(emailID);
                                                             binding.editDesc.setText(description);

                                                             int verfiedData = Integer.parseInt(verfiedStatus)+1;
                                                             verfied = String.valueOf(verfiedData);
                                                             binding.approveTxt.setText("Approve customer's visit : "+verfied);
                                                             binding.customerLayout.setVisibility(View.GONE);

                                                             binding.alertScanner.qrscanLayout.setVisibility(View.GONE);
                                                             binding.alertFrame.setVisibility(View.GONE);


                                                             editvalueVisitor = totalVisit;
                                                             editvalueCusAmount = spendAmount;
                                                             editvalueReward =description;






                                                         })
                                                         .setNegativeButton("Cancel", (dialog, which) -> {
                                                             // Cancel clicked
                                                             dialog.dismiss();
                                                         })
                                                         .show();


                                             }

                                             @Override
                                             public void onError(String errorCode) {
                                                 binding.alertScanner.qrscanLayout.setVisibility(View.GONE);
                                                 binding.alertFrame.setVisibility(View.GONE);
                                                 binding.alertQrClaim.setVisibility(View.VISIBLE);
                                             }
                                         });

                                     //}




                                 }else{

                                     binding.alertScanner.qrscanLayout.setVisibility(View.GONE);
                                     binding.alertFrame.setVisibility(View.GONE);
                                    // mCodeScanner.stopPreview();
                                     mCodeScanner.releaseResources();

                                     binding.alertError.errorNotify.setAnimation(slideDown);
                                     binding.alertError.errorNotify.setVisibility(View.VISIBLE);
                                     int color = ContextCompat.getColor(getApplicationContext(), R.color.themeblack2); // or Color.parseColor("#FF0000")
                                     ViewCompat.setBackgroundTintList(binding.alertError.errorNotify, ColorStateList.valueOf(color));
                                     binding.alertError.errorMessage.setText("Invalid Merchant");
                                     new Handler().postDelayed(new Runnable() {
                                         @Override
                                         public void run() {
                                             binding.alertError.errorNotify.setVisibility(View.GONE);
                                         }
                                     }, 4000);

                                 }



                             }


                    }
                });
            }
        });


        binding.editCusname.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputName.setError(null);
                binding.textInputName.setErrorEnabled(false);
                String input = s.toString().trim();
                binding.giveawayDesc.setText(binding.editCusname.getText().toString()+" spends ₹"+binding.editAmount.getText().toString()+" per visit for "+binding.editVisitreq.getText().toString()+" visits and earns a reward worth ₹"+binding.editDesc.getText().toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.editMername.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputMerName.setError(null);
                binding.textInputMerName.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.editAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputAmount.setError(null);
                binding.textInputAmount.setErrorEnabled(false);

                binding.giveawayDesc.setText(binding.editCusname.getText().toString()+" spends ₹"+binding.editAmount.getText().toString()+" per visit for "+binding.editVisitreq.getText().toString()+" visits and earns a reward worth ₹"+binding.editDesc.getText().toString());



                String valueListner = s.toString().trim();

                if (editvalueCusAmount != null && !editvalueCusAmount.isEmpty() && !valueListner.isEmpty()) {

                    int visitCount = Integer.parseInt(valueListner);
                    int minValue = Integer.parseInt(editvalueCusAmount);

                    // Rule: show error if entered value is GREATER than allowed max
                    if (visitCount > minValue) {
                       // binding.textInputAmount.setError("Maximum allowed is " + minValue);
                        binding.editAmount.setError("Maximum " + minValue+" Must be spend amount");
                        binding.editAmount.setText("");
                        return;
                    } else {
                        binding.textInputAmount.setError(null); // clear error
                    }

                    // Optional: handle negative input
                    if (visitCount < 0) {
                        binding.editAmount.setText("0");
                        binding.editAmount.setSelection(1);
                        return;
                    }
                }


            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.editVisitreq.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputVistReq.setError(null);
                binding.textInputVistReq.setErrorEnabled(false);


                String valueListner = s.toString().trim();

                // ✅ STOP if empty (this fixes your crash)
                if (valueListner.isEmpty()) {
                    binding.giveawayDesc.setText("");
                    return;
                }

//                int visitCount2;
//                try {
//                    visitCount2 = Integer.parseInt(valueListner);
//                } catch (NumberFormatException e) {
//                    binding.textInputVistReq.setError("Invalid number");
//                    return;
//                }
//
//
//                // ✅ Allow typing freely, only show error
//                if (visitCount2 < 2 || visitCount2 > 10) {
//                    binding.editVisitreq.setError("Value must be between 2 and 10");
//                    return;
//                }

                if (editvalueVisitor != null && !editvalueVisitor.isEmpty() && !valueListner.isEmpty()) {

                    int visitCount = Integer.parseInt(valueListner);
                    int minValue = Integer.parseInt(editvalueVisitor);

                    // Handle negative input first
                    if (visitCount < 0) {
                        binding.editVisitreq.setText("0");
                        binding.editVisitreq.setSelection(1);
                        return;
                    }

                    // Rule: show error if entered value is GREATER than allowed max
                    if (visitCount > minValue) {
                        binding.editVisitreq.setError("Maximum " + minValue + " visitors allowed");
                        binding.editVisitreq.setText("");
                        return;
                    } else {
                        binding.textInputVistReq.setError(null); // clear error
                    }

                    // ✅ Range check: value must be between 2 and 10 (inclusive)
                    int visitCount2;
                    try {
                        visitCount2 = Integer.parseInt(valueListner);
                    } catch (NumberFormatException e) {
                        binding.textInputVistReq.setError("Invalid number");
                        return;
                    }


                    // ✅ Allow typing freely, only show error
                    if (visitCount2 < 2 || visitCount2 > 10) {
                        binding.editVisitreq.setError("Value must be between 2 to 10");
                        return;
                    }

                    // ✅ All validations passed — proceed with your logic here
                    binding.textInputVistReq.setError(null);
                }else{

                    int visitCount2;
                    try {
                        visitCount2 = Integer.parseInt(valueListner);
                    } catch (NumberFormatException e) {
                        binding.textInputVistReq.setError("Invalid number");
                        return;
                    }


                    // ✅ Allow typing freely, only show error
                    if (visitCount2 < 2 || visitCount2 > 10) {
                        binding.editVisitreq.setError("Value must be between 2 to 10");
                        return;
                    }
                }

                binding.giveawayDesc.setText(binding.editCusname.getText().toString()+" spends ₹"+binding.editAmount.getText().toString()+" per visit for "+binding.editVisitreq.getText().toString()+" visits and earns a reward worth ₹"+binding.editDesc.getText().toString());

            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.editPhone.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputPhone.setError(null);
                binding.textInputPhone.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.editEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputEmail.setError(null);
                binding.textInputEmail.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.editDesc.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputDesc.setError(null);
                binding.textInputDesc.setErrorEnabled(false);
                binding.giveawayDesc.setText(binding.editCusname.getText().toString()+" spends ₹"+binding.editAmount.getText().toString()+" per visit for "+binding.editVisitreq.getText().toString()+" visits and earns a reward worth ₹"+binding.editDesc.getText().toString());

                int length = s.length();
                if(length==0){
                    binding.merchantTitle.setVisibility(View.GONE);
                }else{
                    binding.merchantTitle.setVisibility(View.VISIBLE);

                }




                String valueListner = s.toString().trim();

                if (editvalueReward != null && !editvalueReward.isEmpty() &&
                        valueListner != null && !valueListner.isEmpty()) {

                    int visitCount = Integer.parseInt(valueListner);
                    int minValue = Integer.parseInt(editvalueReward);

                    if (visitCount < 0) {
                        binding.editDesc.setText("0");
                        binding.editDesc.setSelection(binding.editDesc.getText().length());
                        return;
                    }

                    if (visitCount < minValue) {
                        binding.editDesc.setError("Minimum " + minValue + " reward value is allowed");
                    } else {
                        binding.textInputDesc.setError(null);
                        binding.merchantTitle.setVisibility(View.VISIBLE);
                    }

                }



            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });


        binding.checkboxCustomer.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                binding.checkboxApprove.setChecked(false);
                verfied = "0";
            } else {

            }
        });

        binding.checkboxApprove.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                binding.checkboxCustomer.setChecked(false);

                if(verfied.equals("0")){
                    verfied = "1";
                }else{

                    verfied = verfied;
                    String checkdata = verfied;

                }

            } else {

            }
        });


        binding.btnCreateqr.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {

                String customerName = binding.editCusname.getText().toString();
                String merchantName = binding.editMername.getText().toString();
                String totalVisit = binding.editVisitreq.getText().toString();
                String spendAmount = binding.editAmount.getText().toString();
                String phoneNumber = binding.editPhone.getText().toString();
                String emailID = binding.editEmail.getText().toString();
                String rewardValue = binding.editDesc.getText().toString();
                String uploadImage = binding.uploadImage.getText().toString();



                if (customerName.isEmpty()) {
                    binding.textInputName.setError("Customer name required");
                    binding.textInputName.requestFocus();

                }else if (merchantName.isEmpty()) {
                    binding.textInputMerName.setError("Merchant name required");
                    binding.textInputMerName.requestFocus();
                }else if (totalVisit.isEmpty()) {
                    binding.textInputVistReq.setError("No.of visit required");
                    binding.textInputVistReq.requestFocus();
                }else if (Integer.parseInt(totalVisit) < 2 || Integer.parseInt(totalVisit) > 10) {
                    binding.textInputVistReq.setError("Value must be between 2 and 10");
                    binding.textInputVistReq.requestFocus();
                    binding.editVisitreq.setError(null);
                }else if (rewardValue.isEmpty()) {
                    binding.textInputDesc.setError("Reward value required");
                    binding.textInputDesc.requestFocus();
                }else if(uploadImage.isEmpty()){

                    binding.alertError.errorNotify.setAnimation(slideDown);
                    binding.alertError.errorNotify.setVisibility(View.VISIBLE);
                    int color = ContextCompat.getColor(getApplicationContext(), R.color.themeblack2); // or Color.parseColor("#FF0000")
                    ViewCompat.setBackgroundTintList(binding.alertError.errorNotify, ColorStateList.valueOf(color));
                    binding.alertError.errorMessage.setText("Upload Images");
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            binding.alertError.errorNotify.setVisibility(View.GONE);
                        }
                    }, 4000);


                }else if(!binding.checkboxCustomer.isChecked() && !binding.checkboxApprove.isChecked()){
                    final Animation zoomIn = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.zoom_in);
                    final Animation zoomOut = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.zoom_out);

                    // Optional: give the zoom-in a nice overshoot/bounce feel (works for ObjectAnimator too)
                    try {
                        zoomIn.setInterpolator(new OvershootInterpolator());
                    } catch (Exception ignored) {}

                    binding.merchantTitle.startAnimation(zoomIn);
                   // binding.approveLayout.startAnimation(zoomIn);

                    zoomIn.setAnimationListener(new Animation.AnimationListener() {
                        boolean outStarted = false;

                        @Override
                        public void onAnimationStart(Animation animation) { }

                        @Override
                        public void onAnimationEnd(Animation animation) {
                            // Prevents double-calls (safety)
                            if (!outStarted) {
                                outStarted = true;
                                binding.merchantTitle.startAnimation(zoomOut);
                               // binding.approveLayout.startAnimation(zoomOut);

                            }
                        }

                        @Override
                        public void onAnimationRepeat(Animation animation) { }
                    });



                }else{

                    if(merchantID != null && !merchantID.isEmpty()){

                        new AlertDialog.Builder(QRMerchant.this)
                                .setTitle("⚠\uFE0F Confirmation Required")
                                .setMessage("Verify that all details are correct before creating the QR code. Once generated, changes may not be possible.")

                                // .setMessage("Only "+joinedCountSpcl+" out of "+contestTypeNine+" participants (50%) can join via the link. To participate in this giveaway, visit the shop and scan the QR code!")
                                .setPositiveButton("Okay", (dialog, which) -> {



                                    APIUpdateQRCode apiUpdateQRCode = new APIUpdateQRCode();
                                    apiUpdateQRCode.getupdateQRCode(uniqueCodeCheck, new APIUpdateQRCode.AuthResponseCallback() {

                                        @Override
                                        public void onSuccess() {

                                            String time = new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault())
                                                    .format(new Date());
                                            int random = new Random().nextInt(9999);

                                            uniqueCode = time + random;


                                            SharedPreferences sharedMembership = getSharedPreferences("membership", Context.MODE_PRIVATE);
                                            SharedPreferences.Editor editorMembership = sharedMembership.edit();
                                            editorMembership.putString("customerName", customerName);
                                            editorMembership.putString("merchantName", merchantName);
                                            editorMembership.putString("totalVisit", totalVisit);
                                            editorMembership.putString("spendAmount", spendAmount);
                                            editorMembership.putString("rewardValue", rewardValue);
                                            editorMembership.putString("phoneNumber", phoneNumber);
                                            editorMembership.putString("emailID", emailID);
                                            editorMembership.putString("verfiedStamp", verfied);
                                            editorMembership.apply();


                                            String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
                                            String encrypted;

                                            try {
                                                encrypted = AESHelper.encrypt("merchant/" +customerName+"/"+merchantName+"/"+merchantID+"/"+totalVisit+"/"+spendAmount+"/"+phoneNumber+"/"+emailID+"/"+rewardValue+"/"+verfied+"/"+uniqueCode, key);
                                                clearFields();
                                                callQRData(encrypted,verfied,totalVisit);

                                                binding.alertCusQR.txtUsername.setText("Welcome, "+customerName+"!");
                                                binding.alertCusQR.txtUsername2.setText("@"+merchantName+" Loyalty Club");

                                                binding.alertCusQR.txtCusamount.setText("Spend ₹"+spendAmount);
                                                binding.alertCusQR.txtVisitors.setText(totalVisit+ " Visits");
                                                binding.alertCusQR.txtCusamount2.setText("Spend ₹"+spendAmount);
                                                binding.alertCusQR.txtVisitors2.setText(totalVisit+ " Visits");

                                                binding.alertCusQR.txtRewards.setText("GET ₹"+rewardValue+" REWARD");
                                                binding.alertCusQR.txtRewards2.setText("GET ₹"+rewardValue+" REWARD");
                                                binding.alertQrClaimSuc.rewardSuccCnt.setText("Your customer is now eligible to claim the ₹"+rewardValue+" reward.");

                                            } catch (Exception e) {
                                                throw new RuntimeException(e);
                                            }


                                        }

                                        @Override
                                        public void onError(String errorCode) {


                                            String coder = uniqueCode;
                                            binding.alertScanner.qrscanLayout.setVisibility(View.GONE);
                                            binding.alertFrame.setVisibility(View.GONE);
                                            binding.alertQrClaim.setVisibility(View.VISIBLE);
                                        }
                                    });




                                })
                                .setNegativeButton("Cancel", (dialog, which) -> {
                                    // Cancel clicked
                                    dialog.dismiss();
                                })
                                .show();


                    }else{

                        binding.alertError.errorNotify.setAnimation(slideDown);
                        binding.alertError.errorNotify.setVisibility(View.VISIBLE);
                        int color = ContextCompat.getColor(getApplicationContext(), R.color.themeblack2); // or Color.parseColor("#FF0000")
                        ViewCompat.setBackgroundTintList(binding.alertError.errorNotify, ColorStateList.valueOf(color));

                        binding.alertError.errorMessage.setText("Guest cannot create membership card");
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                binding.alertError.errorNotify.setVisibility(View.GONE);
                            }
                        }, 4000);


                    }


                }
            }
        });


        binding.alertScanner.qrScanCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertScanner.qrscanLayout.setVisibility(View.GONE);
                binding.alertFrame.setVisibility(View.GONE);
                mCodeScanner.releaseResources();
                //mCodeScanner.stopPreview();
            }
        });
        
        binding.alertCusQR.shareQrScreen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                captureScreenshot("0");
            }
        });


        binding.btnImgupload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String[] options = {"Take Photo", "Choose from Gallery"};

                AlertDialog.Builder builder = new AlertDialog.Builder(QRMerchant.this);
                builder.setTitle("Select Option");

                builder.setItems(options, (dialog, which) -> {
                    if (which == 0) {

                        if (ContextCompat.checkSelfPermission(getApplicationContext(),
                                Manifest.permission.CAMERA)
                                == PackageManager.PERMISSION_GRANTED) {

                            hideKeyboard();

                            binding.btnImgupload.setVisibility(View.GONE);
                            openImagePicker();

                            binding.progressimg.setVisibility(View.VISIBLE);

                        } else {

                            cameraPermissionLauncher2.launch(Manifest.permission.CAMERA);
                        }


                    } else {

                        if (ContextCompat.checkSelfPermission(getApplicationContext(),
                                Manifest.permission.CAMERA)
                                == PackageManager.PERMISSION_GRANTED) {

                            hideKeyboard();

                            binding.btnImgupload.setVisibility(View.GONE);
                            openGallery();

                            binding.progressimg.setVisibility(View.VISIBLE);

                        } else {

                            cameraPermissionLauncher3.launch(Manifest.permission.CAMERA);
                        }



                    }
                });

                builder.show();




            }
        });


        // Initially hide sub FABs and labels
//        binding.alertCusQR.buttonHome.setVisibility(View.GONE);
//        binding.alertCusQR.buttonProfile.setVisibility(View.GONE);
//        binding.alertCusQR.buttonGmail.setVisibility(View.GONE);


        // Set default state to false (sub FABs are hidden)
        areAllButtonsEnabled = false;

        // Set click listener for the parent FAB
        binding.alertCusQR.buttonSettings.setOnClickListener(view -> {

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    captureScreenshot("4");
                }
            }, 500);


            binding.alertCusQR.floatLayout.setVisibility(View.GONE);


//            if (!areAllButtonsEnabled) {
//                // Show sub FABs and labels
//                binding.alertCusQR.buttonHome.show();
//                binding.alertCusQR.buttonProfile.show();
//                binding.alertCusQR.buttonGmail.show();
//
//
//                // Update the state
//                areAllButtonsEnabled = true;
//            } else {
//                // Hide sub FABs and labels
//                binding.alertCusQR.buttonHome.hide();
//                binding.alertCusQR.buttonProfile.hide();
//                binding.alertCusQR.buttonGmail.hide();
//
//
//                // Update the state
//                areAllButtonsEnabled = false;
//            }
        });



        binding.alertCusQR.buttonHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        captureScreenshot("1");
                    }
                }, 500);


                    binding.alertCusQR.floatLayout.setVisibility(View.GONE);


            }
        });





        binding.alertCusQR.buttonProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        captureScreenshot("2");
                    }
                }, 500);


                binding.alertCusQR.floatLayout.setVisibility(View.GONE);

            }
        });

        binding.alertCusQR.buttonGmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        captureScreenshot("3");
                    }
                }, 500);

                binding.alertCusQR.floatLayout.setVisibility(View.GONE);

            }
        });


        binding.alertqrCheck.alertQrcheckClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertQrClaim.setVisibility(View.GONE);
            }
        });



        binding.alertQrClaimSuc.alertPredictionClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               // binding.alertQrClaimSuc.alertPrediction.setVisibility(View.GONE);
                binding.alertQrClaimSuccess.setVisibility(View.GONE);


            }
        });


        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {

                if("1".equals(scannerTriggered)){
                    scannerTriggered = "0";
                    binding.alertScanner.qrscanLayout.setVisibility(View.GONE);
                    binding.alertFrame.setVisibility(View.GONE);

                  //  mCodeScanner.stopPreview();
                    mCodeScanner.releaseResources();
                    finish();
                    startActivity(getIntent());


                } else if("2".equals(qrTriggered)){

                    binding.alertFrameCusQR.setVisibility(View.GONE);
                    qrTriggered = "0";

                 //   mCodeScanner.stopPreview();
                    mCodeScanner.releaseResources();
                    finish();
                    startActivity(getIntent());
                }else{
                    finish();

                  //  mCodeScanner.stopPreview();
                    mCodeScanner.releaseResources();
                }
            }
        };

        // Add the callback to the OnBackPressedDispatcher
        getOnBackPressedDispatcher().addCallback(this, callback);


    }



    private void captureScreenshot(String shareType) {
        View rootView = getWindow().getDecorView().getRootView();

        Bitmap bitmap = Bitmap.createBitmap(
                rootView.getWidth(),
                rootView.getHeight(),
                Bitmap.Config.ARGB_8888
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PixelCopy.request(getWindow(), bitmap, copyResult -> {
                if (copyResult == PixelCopy.SUCCESS) {

                    Uri imageUri = null;
                    try {
                        imageUri = saveImage(bitmap);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                    if ("1".equals(shareType)) {
                        shareToWhatsApp(imageUri);
                    } else if ("2".equals(shareType)) {
                        shareToWhatsAppBusiness(imageUri);
                    } else if ("3".equals(shareType)) {
                        shareToGmail(imageUri);
                    }else if ("4".equals(shareType)) {
                        shareToAll(imageUri);
                    }

                } else {
                    Toast.makeText(this, "Screenshot failed", Toast.LENGTH_SHORT).show();
                }
            }, new Handler(Looper.getMainLooper()));

        } else {
            // Fallback for older devices
            Canvas canvas = new Canvas(bitmap);
            rootView.draw(canvas);

            Uri imageUri = null;
            try {
                imageUri = saveImage(bitmap);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            if ("1".equals(shareType)) {
                shareToWhatsApp(imageUri);
            } else if ("2".equals(shareType)) {
                shareToWhatsAppBusiness(imageUri);
            } else if ("3".equals(shareType)) {
                shareToGmail(imageUri);
            }else if ("4".equals(shareType)) {
                shareToAll(imageUri);
            }
        }
    }


    private Uri saveImage(Bitmap bitmap) throws IOException {
        File cachePath = new File(getExternalCacheDir(), "images");
        cachePath.mkdirs();

        File file = new File(cachePath, "screenshot.png");
        FileOutputStream stream = new FileOutputStream(file);
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        stream.close();

        return FileProvider.getUriForFile(this,
                getPackageName() + ".fileprovider",
                file);
    }

    private void callQRData(String encrypted, String verfied, String totalVisit) {



        binding.alertFrameCusQR.setVisibility(View.VISIBLE);

        if(totalVisit.equals(verfied)){

            binding.alertScanner.qrscanLayout.setVisibility(View.GONE);
            binding.alertFrame.setVisibility(View.GONE);

            binding.alertQrClaimSuccess.setVisibility(View.VISIBLE);


            binding.checkboxCustomer.setChecked(false);
            qrTriggered = "2";
            Animation animation = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_up_slow);
            binding.alertCusQR.customerQr.startAnimation(animation);

            generateQRCode(
                    encrypted);

            checkVerified(verfied,totalVisit);


            SharedPreferences sharedImageUpload = getSharedPreferences("shopImages", Context.MODE_PRIVATE);
            String imageBase64 = sharedImageUpload.getString("shopImage", "");


// Convert Base64 → Bitmap
            byte[] bytes = Base64.decode(imageBase64, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);

            if(imageBase64 == null || imageBase64.isEmpty()){


            }else{

                binding.alertCusQR.getLocalImage.setImageBitmap(bitmap);
                binding.alertCusQR.getLocalLayout.setVisibility(View.VISIBLE);

            }


        }else{


            binding.checkboxCustomer.setChecked(false);
            qrTriggered = "2";
            Animation animation = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_up_slow);
            binding.alertCusQR.customerQr.startAnimation(animation);

            generateQRCode(
                    encrypted);

            checkVerified(verfied,totalVisit);


            SharedPreferences sharedImageUpload = getSharedPreferences("shopImages", Context.MODE_PRIVATE);
            String imageBase64 = sharedImageUpload.getString("shopImage", "");


// Convert Base64 → Bitmap
            byte[] bytes = Base64.decode(imageBase64, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);

            if(imageBase64 == null || imageBase64.isEmpty()){


            }else{
                binding.alertCusQR.getLocalImage.setImageBitmap(bitmap);
                binding.alertCusQR.getLocalLayout.setVisibility(View.VISIBLE);

            }

        }




    }

    private void shareToAll(Uri imageUri) {

        binding.alertCusQR.floatLayout.setVisibility(View.VISIBLE);

        binding.alertCusQR.buttonHome.hide();
        binding.alertCusQR.buttonProfile.hide();
        binding.alertCusQR.buttonGmail.hide();


        // Update the state
        areAllButtonsEnabled = false;


        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/png");
        intent.putExtra(Intent.EXTRA_STREAM, imageUri);

        // ✅ Add text content (caption/message)
        String shareContent;
        String customerName = binding.alertCusQR.txtUsername2.getText().toString().replace("@","")
                .replace(" Loyalty Club","");

        String merchantName = binding.alertCusQR.txtUsername.getText().toString().replace("Welcome, ","")
                .replace("!","");

        String cusAmount = binding.alertCusQR.txtCusamount.getText().toString().replace("Spend ₹","");

        String totalVisit = binding.alertCusQR.txtVisitors.getText().toString().replace(" Visits","");

        String totalRewards = binding.alertCusQR.txtRewards.getText().toString().replace("GET ₹","").replace(" REWARD","");

        if(verfied.equals("1")){
            shareContent =  "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                    "\n" +
                    "You’ve earned a new stamp on your membership card at "+customerName+".\n" +
                    "\n" +
                    "Show your membership card on your next visit to get stamped.\n" +
                    "\n" +
                    "No need to download app!\n" +
                    "\n" +
                    "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
        }else{

            shareContent = "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                    "\n" +
                    "Welcome to '"+customerName+"' Rewards Club!\n" +
                    "\n" +
                    "Spend ₹"+cusAmount+" per visit and collect "+totalVisit+" stamps to earn a reward worth ₹"+totalRewards+".\n" +
                    "\n" +
                    "Your membership card is ready — collect your first stamp on your next visit!\n" +
                    "\n" +
                    "No need to download app!\n" +
                    "\n" +
                    "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
        }
        intent.putExtra(Intent.EXTRA_TEXT, shareContent);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

// Show all share options
        startActivity(Intent.createChooser(intent, "Share image via"));


    }

    private void shareToGmail(Uri imageUri) {

        binding.alertCusQR.floatLayout.setVisibility(View.VISIBLE);

        binding.alertCusQR.buttonHome.hide();
        binding.alertCusQR.buttonProfile.hide();
        binding.alertCusQR.buttonGmail.hide();


        // Update the state
        areAllButtonsEnabled = false;

        SharedPreferences sharedMembership = getApplicationContext().getSharedPreferences("membership", Context.MODE_PRIVATE);
        String emailID = sharedMembership.getString("emailID", "");

        if(emailID != null && !emailID.isEmpty()){

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");

// Email details
            intent.putExtra(Intent.EXTRA_EMAIL, new String[]{emailID});
            intent.putExtra(Intent.EXTRA_SUBJECT, "");
            // ✅ Add text content (caption/message)
            String shareContent;
            String customerName = binding.alertCusQR.txtUsername2.getText().toString().replace("@","")
                    .replace(" Loyalty Club","");

            String merchantName = binding.alertCusQR.txtUsername.getText().toString().replace("Welcome, ","")
                    .replace("!","");

            String cusAmount = binding.alertCusQR.txtCusamount.getText().toString().replace("Spend ₹","");

            String totalVisit = binding.alertCusQR.txtVisitors.getText().toString().replace(" Visits","");

            String totalRewards = binding.alertCusQR.txtRewards.getText().toString().replace("GET ₹","").replace(" REWARD","");


            if(verfied.equals("1")){
                shareContent =  "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                        "\n" +
                        "You’ve earned a new stamp on your membership card at "+customerName+".\n" +
                        "\n" +
                        "Show your membership card on your next visit to get stamped.\n" +
                        "\n" +
                        "No need to download app!\n" +
                        "\n" +
                        "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
            }else{
                shareContent = "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                        "\n" +
                        "Welcome to '"+customerName+"' Rewards Club!\n" +
                        "\n" +
                        "Spend ₹"+cusAmount+" per visit and collect "+totalVisit+" stamps to earn a reward worth ₹"+totalRewards+".\n" +
                        "\n" +
                        "Your membership card is ready — collect your first stamp on your next visit!\n" +
                        "\n" +
                        "No need to download app!\n" +
                        "\n" +
                        "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
            }
            intent.putExtra(Intent.EXTRA_TEXT, shareContent);

// Attachment
            intent.putExtra(Intent.EXTRA_STREAM, imageUri);

// Target Gmail app
            intent.setPackage("com.google.android.gm");

            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Gmail not installed", Toast.LENGTH_SHORT).show();
            }

        }else{

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");

// Email details
            intent.putExtra(Intent.EXTRA_EMAIL, new String[]{""});
            intent.putExtra(Intent.EXTRA_SUBJECT, "");
            // ✅ Add text content (caption/message)
            String shareContent;
            String customerName = binding.alertCusQR.txtUsername2.getText().toString().replace("@","")
                    .replace(" Loyalty Club","");

            String merchantName = binding.alertCusQR.txtUsername.getText().toString().replace("Welcome, ","")
                    .replace("!","");

            String cusAmount = binding.alertCusQR.txtCusamount.getText().toString().replace("Spend ₹","");

            String totalVisit = binding.alertCusQR.txtVisitors.getText().toString().replace(" Visits","");

            String totalRewards = binding.alertCusQR.txtRewards.getText().toString().replace("GET ₹","").replace(" REWARD","");


            if(verfied.equals("1")){
                shareContent =  "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                        "\n" +
                        "You’ve earned a new stamp on your membership card at "+customerName+".\n" +
                        "\n" +
                        "Show your membership card on your next visit to get stamped.\n" +
                        "\n" +
                        "No need to download app!\n" +
                        "\n" +
                        "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
            }else{

                shareContent = "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                        "\n" +
                        "Welcome to '"+customerName+"' Rewards Club!\n" +
                        "\n" +
                        "Spend ₹"+cusAmount+" per visit and collect "+totalVisit+" stamps to earn a reward worth ₹"+totalRewards+".\n" +
                        "\n" +
                        "Your membership card is ready — collect your first stamp on your next visit!\n" +
                        "\n" +
                        "No need to download app!\n" +
                        "\n" +
                        "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
            }
            intent.putExtra(Intent.EXTRA_TEXT, shareContent);
           // intent.putExtra(Intent.EXTRA_TEXT, "");

// Attachment
            intent.putExtra(Intent.EXTRA_STREAM, imageUri);

// Target Gmail app
            intent.setPackage("com.google.android.gm");

            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Gmail not installed", Toast.LENGTH_SHORT).show();
            }
        }

    }



    private void shareToWhatsAppBusiness(Uri imageUri) {

        binding.alertCusQR.floatLayout.setVisibility(View.VISIBLE);

        binding.alertCusQR.buttonHome.hide();
        binding.alertCusQR.buttonProfile.hide();
        binding.alertCusQR.buttonGmail.hide();


        // Update the state
        areAllButtonsEnabled = false;

        SharedPreferences sharedMembership = getApplicationContext().getSharedPreferences("membership", Context.MODE_PRIVATE);
        String phoneNumber = sharedMembership.getString("phoneNumber", "");

        if(phoneNumber != null && !phoneNumber.isEmpty()){

            String formattedNumber = phoneNumber.replaceAll("[^0-9]", "");

            String number = "91"+formattedNumber; // with country code
            String jid = number + "@s.whatsapp.net";

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");

            intent.putExtra(Intent.EXTRA_STREAM, imageUri);
            // ✅ Add text content (caption/message)
            String shareContent;
            String customerName = binding.alertCusQR.txtUsername2.getText().toString().replace("@","")
                    .replace(" Loyalty Club","");

            String merchantName = binding.alertCusQR.txtUsername.getText().toString().replace("Welcome, ","")
                    .replace("!","");

            String cusAmount = binding.alertCusQR.txtCusamount.getText().toString().replace("Spend ₹","");

            String totalVisit = binding.alertCusQR.txtVisitors.getText().toString().replace(" Visits","");

            String totalRewards = binding.alertCusQR.txtRewards.getText().toString().replace("GET ₹","").replace(" REWARD","");


            if(verfied.equals("1")){
                shareContent =  "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                        "\n" +
                        "You’ve earned a new stamp on your membership card at "+customerName+".\n" +
                        "\n" +
                        "Show your membership card on your next visit to get stamped.\n" +
                        "\n" +
                        "No need to download app!\n" +
                        "\n" +
                        "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
            }else{

                shareContent = "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                        "\n" +
                        "Welcome to '"+customerName+"' Rewards Club!\n" +
                        "\n" +
                        "Spend ₹"+cusAmount+" per visit and collect "+totalVisit+" stamps to earn a reward worth ₹"+totalRewards+".\n" +
                        "\n" +
                        "Your membership card is ready — collect your first stamp on your next visit!\n" +
                        "\n" +
                        "No need to download app!\n" +
                        "\n" +
                        "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
            }
            intent.putExtra(Intent.EXTRA_TEXT, shareContent);
            intent.putExtra("jid", jid); // same as normal WhatsApp

// 👇 change package name here
            intent.setPackage("com.whatsapp.w4b");

            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "WhatsApp Business not installed", Toast.LENGTH_SHORT).show();
            }

        }else{

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");
            intent.putExtra(Intent.EXTRA_STREAM, imageUri);

            // ✅ Add text content (caption/message)
            String shareContent;

            String customerName = binding.alertCusQR.txtUsername2.getText().toString().replace("@","")
                    .replace(" Loyalty Club","");

            String merchantName = binding.alertCusQR.txtUsername.getText().toString().replace("Welcome, ","")
                    .replace("!","");

            String cusAmount = binding.alertCusQR.txtCusamount.getText().toString().replace("Spend ₹","");

            String totalVisit = binding.alertCusQR.txtVisitors.getText().toString().replace(" Visits","");

            String totalRewards = binding.alertCusQR.txtRewards.getText().toString().replace("GET ₹","").replace(" REWARD","");


            if(verfied.equals("1")){
                shareContent =  "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                        "\n" +
                        "You’ve earned a new stamp on your membership card at "+customerName+".\n" +
                        "\n" +
                        "Show your membership card on your next visit to get stamped.\n" +
                        "\n" +
                        "No need to download app!\n" +
                        "\n" +
                        "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
            }else{

                shareContent = "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                        "\n" +
                        "Welcome to '"+customerName+"' Rewards Club!\n" +
                        "\n" +
                        "Spend ₹"+cusAmount+" per visit and collect "+totalVisit+" stamps to earn a reward worth ₹"+totalRewards+".\n" +
                        "\n" +
                        "Your membership card is ready — collect your first stamp on your next visit!\n" +
                        "\n" +
                        "No need to download app!\n" +
                        "\n" +
                        "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
            }
            intent.putExtra(Intent.EXTRA_TEXT, shareContent);

            intent.setPackage("com.whatsapp.w4b"); // ✅ WhatsApp Business

            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "WhatsApp Business not installed", Toast.LENGTH_SHORT).show();
            }


        }


    }
    private void shareToWhatsApp(Uri imageUri) {

        binding.alertCusQR.floatLayout.setVisibility(View.VISIBLE);

        binding.alertCusQR.buttonHome.hide();
        binding.alertCusQR.buttonProfile.hide();
        binding.alertCusQR.buttonGmail.hide();


        // Update the state
        areAllButtonsEnabled = false;

        SharedPreferences sharedMembership = getApplicationContext().getSharedPreferences("membership", Context.MODE_PRIVATE);
        String phoneNumber = sharedMembership.getString("phoneNumber", "");

        if(phoneNumber != null && !phoneNumber.isEmpty()){

            String formattedNumber = phoneNumber.replaceAll("[^0-9]", "");

            String number = "91"+formattedNumber; // with country code
            String jid = number + "@s.whatsapp.net";

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");
            intent.putExtra(Intent.EXTRA_STREAM, imageUri);
            // ✅ Add text content (caption/message)
            String shareContent;
            String customerName = binding.alertCusQR.txtUsername2.getText().toString().replace("@","")
                    .replace(" Loyalty Club","");

            String merchantName = binding.alertCusQR.txtUsername.getText().toString().replace("Welcome, ","")
                    .replace("!","");

            String cusAmount = binding.alertCusQR.txtCusamount.getText().toString().replace("Spend ₹","");

            String totalVisit = binding.alertCusQR.txtVisitors.getText().toString().replace(" Visits","");

            String totalRewards = binding.alertCusQR.txtRewards.getText().toString().replace("GET ₹","").replace(" REWARD","");

            if(verfied.equals("1")){
                shareContent =  "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                        "\n" +
                        "You’ve earned a new stamp on your membership card at "+customerName+".\n" +
                        "\n" +
                        "Show your membership card on your next visit to get stamped.\n" +
                        "\n" +
                        "No need to download app!\n" +
                        "\n" +
                        "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
            }else{

                shareContent = "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                        "\n" +
                        "Welcome to '"+customerName+"' Rewards Club!\n" +
                        "\n" +
                        "Spend ₹"+cusAmount+" per visit and collect "+totalVisit+" stamps to earn a reward worth ₹"+totalRewards+".\n" +
                        "\n" +
                        "Your membership card is ready — collect your first stamp on your next visit!\n" +
                        "\n" +
                        "No need to download app!\n" +
                        "\n" +
                        "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
            }
            intent.putExtra(Intent.EXTRA_TEXT, shareContent);
            intent.putExtra("jid", jid); // important for direct chat

            intent.setPackage("com.whatsapp");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
            }



        }else{

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");
            intent.putExtra(Intent.EXTRA_STREAM, imageUri);
            // ✅ Add text content (caption/message)
            String shareContent;
            String customerName = binding.alertCusQR.txtUsername2.getText().toString().replace("@","")
                    .replace(" Loyalty Club","");

            String merchantName = binding.alertCusQR.txtUsername.getText().toString().replace("Welcome, ","")
                    .replace("!","");

            String cusAmount = binding.alertCusQR.txtCusamount.getText().toString().replace("Spend ₹","");

            String totalVisit = binding.alertCusQR.txtVisitors.getText().toString().replace(" Visits","");

            String totalRewards = binding.alertCusQR.txtRewards.getText().toString().replace("GET ₹","").replace(" REWARD","");

            if(verfied.equals("1")){
                shareContent =  "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                        "\n" +
                        "You’ve earned a new stamp on your membership card at "+customerName+".\n" +
                        "\n" +
                        "Show your membership card on your next visit to get stamped.\n" +
                        "\n" +
                        "No need to download app!\n" +
                        "\n" +
                        "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
            }else{

                shareContent = "\uD83C\uDF89 Hi "+merchantName+"!\n" +
                        "\n" +
                        "Welcome to '"+customerName+"' Rewards Club!\n" +
                        "\n" +
                        "Spend ₹"+cusAmount+" per visit and collect "+totalVisit+" stamps to earn a reward worth ₹"+totalRewards+".\n" +
                        "\n" +
                        "Your membership card is ready — collect your first stamp on your next visit!\n" +
                        "\n" +
                        "No need to download app!\n" +
                        "\n" +
                        "but you can find more @ https://play.google.com/store/apps/details?id=com.trezzo.giveaway";
            }
            intent.putExtra(Intent.EXTRA_TEXT, shareContent);
            intent.setPackage("com.whatsapp"); // target WhatsApp

            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
            }
        }



    }


    private void checkVerified(String verfied, String totalVisit) {

        if(totalVisit.equals("2")){

            binding.alertCusQR.verifyLay1.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay3.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay4.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay5.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay6.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay7.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay8.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay9.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay10.setVisibility(View.GONE);

        }else if(totalVisit.equals("3")){

            binding.alertCusQR.verifyLay1.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay3.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay4.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay5.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay6.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay7.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay8.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay9.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay10.setVisibility(View.GONE);

        }else if(totalVisit.equals("4")){

            binding.alertCusQR.verifyLay1.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay3.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay4.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay5.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay6.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay7.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay8.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay9.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay10.setVisibility(View.GONE);

        }else if(totalVisit.equals("5")){

            binding.alertCusQR.verifyLay1.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay3.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay4.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay5.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay6.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay7.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay8.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay9.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay10.setVisibility(View.GONE);

        }else if(totalVisit.equals("6")){

            binding.alertCusQR.verifyCustom2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay1.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay3.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay4.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay5.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay6.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay7.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay8.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay9.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay10.setVisibility(View.GONE);
        }else if(totalVisit.equals("7")){

            binding.alertCusQR.verifyCustom2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay1.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay3.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay4.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay5.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay6.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay7.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay8.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay9.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay10.setVisibility(View.GONE);
        }
        else if(totalVisit.equals("8")){

            binding.alertCusQR.verifyCustom2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay1.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay3.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay4.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay5.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay6.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay7.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay8.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay9.setVisibility(View.GONE);
            binding.alertCusQR.verifyLay10.setVisibility(View.GONE);
        }else if(totalVisit.equals("9")){

            binding.alertCusQR.verifyCustom2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay1.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay3.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay4.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay5.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay6.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay7.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay8.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay9.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay10.setVisibility(View.GONE);
        }else if(totalVisit.equals("10")){

            binding.alertCusQR.verifyCustom2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay1.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay3.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay4.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay5.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay6.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay7.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay8.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay9.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay10.setVisibility(View.VISIBLE);
        }
        else{
            binding.alertCusQR.verifyCustom2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay1.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay2.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay3.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay4.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay5.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay6.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay7.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay8.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay9.setVisibility(View.VISIBLE);
            binding.alertCusQR.verifyLay10.setVisibility(View.VISIBLE);

        }


        if(verfied.equals("0")){

            binding.alertCusQR.verifyTxt1.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay1.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt2.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay2.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt3.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay3.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt4.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay4.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt5.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay5.setBackgroundResource(R.drawable.circle_button1_condition);

            binding.alertCusQR.verifyTxt6.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay6.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt7.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay7.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt8.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay8.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt9.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay9.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt10.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay10.setBackgroundResource(R.drawable.circle_button1_condition);

        }else  if(verfied.equals("1")){

            binding.alertCusQR.accessName.setText("STAMPS : 1");
            binding.alertCusQR.verifyTxt1.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt1.setText("✔");
            binding.alertCusQR.verifyLay1.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt2.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay2.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt3.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay3.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt4.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay4.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt5.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay5.setBackgroundResource(R.drawable.circle_button1_condition);

            binding.alertCusQR.verifyTxt6.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay6.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt7.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay7.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt8.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay8.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt9.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay9.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt10.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay10.setBackgroundResource(R.drawable.circle_button1_condition);

        } else  if(verfied.equals("2")){
            binding.alertCusQR.accessName.setText("STAMPS : 2");
            binding.alertCusQR.verifyTxt1.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt1.setText("✔");
            binding.alertCusQR.verifyLay1.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt2.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt2.setText("✔");
            binding.alertCusQR.verifyLay2.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt3.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay3.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt4.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay4.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt5.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay5.setBackgroundResource(R.drawable.circle_button1_condition);

            binding.alertCusQR.verifyTxt6.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay6.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt7.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay7.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt8.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay8.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt9.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay9.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt10.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay10.setBackgroundResource(R.drawable.circle_button1_condition);

        }else  if(verfied.equals("3")){
            binding.alertCusQR.accessName.setText("STAMPS : 3");
            binding.alertCusQR.verifyTxt1.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt1.setText("✔");
            binding.alertCusQR.verifyLay1.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt2.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt2.setText("✔");
            binding.alertCusQR.verifyLay2.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt3.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt3.setText("✔");
            binding.alertCusQR.verifyLay3.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt4.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay4.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt5.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay5.setBackgroundResource(R.drawable.circle_button1_condition);

            binding.alertCusQR.verifyTxt6.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay6.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt7.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay7.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt8.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay8.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt9.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay9.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt10.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay10.setBackgroundResource(R.drawable.circle_button1_condition);

        }else  if(verfied.equals("4")){
            binding.alertCusQR.accessName.setText("STAMPS : 4");
            binding.alertCusQR.verifyTxt1.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt1.setText("✔");
            binding.alertCusQR.verifyLay1.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt2.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt2.setText("✔");
            binding.alertCusQR.verifyLay2.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt3.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt3.setText("✔");
            binding.alertCusQR.verifyLay3.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt4.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt4.setText("✔");
            binding.alertCusQR.verifyLay4.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt5.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay5.setBackgroundResource(R.drawable.circle_button1_condition);

            binding.alertCusQR.verifyTxt6.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay6.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt7.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay7.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt8.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay8.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt9.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay9.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt10.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay10.setBackgroundResource(R.drawable.circle_button1_condition);

        }else  if(verfied.equals("5")){
            binding.alertCusQR.accessName.setText("STAMPS : 5");
            binding.alertCusQR.verifyTxt1.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt1.setText("✔");
            binding.alertCusQR.verifyLay1.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt2.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt2.setText("✔");
            binding.alertCusQR.verifyLay2.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt3.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt3.setText("✔");
            binding.alertCusQR.verifyLay3.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt4.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt4.setText("✔");
            binding.alertCusQR.verifyLay4.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt5.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt5.setText("✔");
            binding.alertCusQR.verifyLay5.setBackgroundResource(R.drawable.circle_button1_condition2);

            binding.alertCusQR.verifyTxt6.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay6.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt7.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay7.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt8.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay8.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt9.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay9.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt10.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay10.setBackgroundResource(R.drawable.circle_button1_condition);

        }else  if(verfied.equals("6")){
            binding.alertCusQR.accessName.setText("STAMPS : 6");
            binding.alertCusQR.verifyTxt1.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt1.setText("✔");
            binding.alertCusQR.verifyLay1.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt2.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt2.setText("✔");
            binding.alertCusQR.verifyLay2.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt3.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt3.setText("✔");
            binding.alertCusQR.verifyLay3.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt4.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt4.setText("✔");
            binding.alertCusQR.verifyLay4.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt5.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt5.setText("✔");
            binding.alertCusQR.verifyLay5.setBackgroundResource(R.drawable.circle_button1_condition2);

            binding.alertCusQR.verifyTxt6.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt6.setText("✔");
            binding.alertCusQR.verifyLay6.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt7.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay7.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt8.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay8.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt9.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay9.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt10.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay10.setBackgroundResource(R.drawable.circle_button1_condition);


        }else  if(verfied.equals("7")){
            binding.alertCusQR.accessName.setText("STAMPS : 7");
            binding.alertCusQR.verifyTxt1.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt1.setText("✔");
            binding.alertCusQR.verifyLay1.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt2.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt2.setText("✔");
            binding.alertCusQR.verifyLay2.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt3.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt3.setText("✔");
            binding.alertCusQR.verifyLay3.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt4.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt4.setText("✔");
            binding.alertCusQR.verifyLay4.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt5.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt5.setText("✔");
            binding.alertCusQR.verifyLay5.setBackgroundResource(R.drawable.circle_button1_condition2);

            binding.alertCusQR.verifyTxt6.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt6.setText("✔");
            binding.alertCusQR.verifyLay6.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt7.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt7.setText("✔");
            binding.alertCusQR.verifyLay7.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt8.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay8.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt9.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay9.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt10.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay10.setBackgroundResource(R.drawable.circle_button1_condition);

        }else  if(verfied.equals("8")){

            binding.alertCusQR.accessName.setText("STAMPS : 8");
            binding.alertCusQR.verifyTxt1.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt1.setText("✔");
            binding.alertCusQR.verifyLay1.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt2.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt2.setText("✔");
            binding.alertCusQR.verifyLay2.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt3.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt3.setText("✔");
            binding.alertCusQR.verifyLay3.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt4.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt4.setText("✔");
            binding.alertCusQR.verifyLay4.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt5.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt5.setText("✔");
            binding.alertCusQR.verifyLay5.setBackgroundResource(R.drawable.circle_button1_condition2);

            binding.alertCusQR.verifyTxt6.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt6.setText("✔");
            binding.alertCusQR.verifyLay6.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt7.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt7.setText("✔");
            binding.alertCusQR.verifyLay7.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt8.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt8.setText("✔");
            binding.alertCusQR.verifyLay8.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt9.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay9.setBackgroundResource(R.drawable.circle_button1_condition);
            binding.alertCusQR.verifyTxt10.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay10.setBackgroundResource(R.drawable.circle_button1_condition);


        }else  if(verfied.equals("9")){

            binding.alertCusQR.accessName.setText("STAMPS : 9");
            binding.alertCusQR.verifyTxt1.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt1.setText("✔");
            binding.alertCusQR.verifyLay1.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt2.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt2.setText("✔");
            binding.alertCusQR.verifyLay2.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt3.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt3.setText("✔");
            binding.alertCusQR.verifyLay3.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt4.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt4.setText("✔");
            binding.alertCusQR.verifyLay4.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt5.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt5.setText("✔");
            binding.alertCusQR.verifyLay5.setBackgroundResource(R.drawable.circle_button1_condition2);

            binding.alertCusQR.verifyTxt6.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt6.setText("✔");
            binding.alertCusQR.verifyLay6.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt7.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt7.setText("✔");
            binding.alertCusQR.verifyLay7.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt8.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt8.setText("✔");
            binding.alertCusQR.verifyLay8.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt9.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt9.setText("✔");
            binding.alertCusQR.verifyLay9.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt10.setTextColor(Color.parseColor("#9600897B"));
            binding.alertCusQR.verifyLay10.setBackgroundResource(R.drawable.circle_button1_condition);


        }else  if(verfied.equals("10")){

            binding.alertCusQR.accessName.setText("STAMPS : 10");
            binding.alertCusQR.verifyTxt1.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt1.setText("✔");
            binding.alertCusQR.verifyLay1.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt2.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt2.setText("✔");
            binding.alertCusQR.verifyLay2.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt3.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt3.setText("✔");
            binding.alertCusQR.verifyLay3.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt4.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt4.setText("✔");
            binding.alertCusQR.verifyLay4.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt5.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt5.setText("✔");
            binding.alertCusQR.verifyLay5.setBackgroundResource(R.drawable.circle_button1_condition2);

            binding.alertCusQR.verifyTxt6.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt6.setText("✔");
            binding.alertCusQR.verifyLay6.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt7.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt7.setText("✔");
            binding.alertCusQR.verifyLay7.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt8.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt8.setText("✔");
            binding.alertCusQR.verifyLay8.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt9.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt9.setText("✔");
            binding.alertCusQR.verifyLay9.setBackgroundResource(R.drawable.circle_button1_condition2);
            binding.alertCusQR.verifyTxt10.setTextColor(Color.parseColor("#FFFFFF"));
            binding.alertCusQR.verifyTxt10.setText("✔");
            binding.alertCusQR.verifyLay10.setBackgroundResource(R.drawable.circle_button1_condition2);


        }

    }

    private void clearFields() {

       binding.editCusname.setText("");
       binding.editMername.setText("");
       binding.editVisitreq.setText("");
       binding.editAmount.setText("");
       binding.editPhone.setText("");
       binding.editEmail.setText("");
       binding.editDesc.setText("");
       binding.uploadImage.setText("");

       binding.editCusname.clearFocus();
       binding.editMername.clearFocus();
       binding.editVisitreq.clearFocus();
       binding.editAmount.clearFocus();
       binding.editPhone.clearFocus();
       binding.editEmail.clearFocus();
       binding.editDesc.clearFocus();
       binding.uploadImage.clearFocus();

       binding.editDesc.setFocusable(true);

    }

    private void hideKeyboard() {

        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.editCusname.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editMername.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editAmount.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editPhone.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editEmail.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editDesc.getWindowToken(), 0);
            //  imm.hideSoftInputFromWindow(binding.editTitle.getWindowToken(), 0);
        }
    }

    private void generateQRCode(String text)
    {
        BarcodeEncoder barcodeEncoder
                = new BarcodeEncoder();

        // This method returns a Bitmap image of the
        // encoded text with a height and width of 400
        // pixels.
        Bitmap bitmap = null;
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.MARGIN, 0); // remove padding

            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    text,
                    BarcodeFormat.QR_CODE,
                    200,
                    200,
                    hints
            );

            bitmap = Bitmap.createBitmap(200, 200, Bitmap.Config.RGB_565);

            for (int x = 0; x < 200; x++) {
                for (int y = 0; y < 200; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }

        } catch (WriterException e) {
            throw new RuntimeException(e);
        }

        // Sets the Bitmap to ImageView
        binding.alertCusQR.idIVQrcode.setImageBitmap(bitmap);
    }


    @Override
    protected void onResume() {
        super.onResume();

        // Check internet when app starts
        checkInternet();


        mCodeScanner.startPreview();

        binding.alertCusQR.buttonHome.show();
        binding.alertCusQR.buttonProfile.show();
        binding.alertCusQR.buttonGmail.show();

        binding.alertCusQR.floatLayout.setVisibility(View.VISIBLE);




//        binding.editVisitreq.setText(sharedMembership.getString("totalVisit", ""));
//        binding.editAmount.setText(sharedMembership.getString("spendAmount", ""));
//        binding.editDesc.setText(sharedMembership.getString("rewardValue", ""));
//



        SharedPreferences sharedImageUpload = getSharedPreferences("shopImages", Context.MODE_PRIVATE);
        String imageBase64 = sharedImageUpload.getString("shopImage", "");
        String fileName = sharedImageUpload.getString("fileImage", "");
        binding.uploadImage.setText(fileName);

//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                SharedPreferences sharedImageUpload = getSharedPreferences("shopImages", Context.MODE_PRIVATE);
//                String imageBase64 = sharedImageUpload.getString("shopImage", "");
//                binding.uploadImage.setText(imageBase64);
//            }
//        }, 1000);



    }

    @Override
    protected void onPause() {
        mCodeScanner.releaseResources();
        super.onPause();
    }




    private void openImagePicker() {

        try {
            photoUri = createImageUri();
            takePictureLauncher.launch(photoUri);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }


    private Uri createImageUri() throws IOException {
        String fileName = "selfie_" + System.currentTimeMillis();
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(fileName, ".jpg", storageDir);

        currentPhotoPath = image.getAbsolutePath();

        return FileProvider.getUriForFile(
                getApplicationContext(),
                getPackageName() + ".fileprovider",
                image
        );
    }


    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), result -> {
                if (result) {
                    try {

                        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                                .format(new Date());
                       String imageFileName = "Img_" + timeStamp;

                        File file = new File(currentPhotoPath);

                        // Decode bitmap safely
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inSampleSize = 1;

                        // Crop (optional)
                        Bitmap originalBitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), options);

                        // ✅ Show in ImageView
// Convert Bitmap → Base64
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        originalBitmap.compress(Bitmap.CompressFormat.JPEG, 80, out);
                        byte[] bytes = out.toByteArray();
                        String imageBase64 = Base64.encodeToString(bytes, Base64.DEFAULT);

// Save in SharedPreferences
                        SharedPreferences sharedImageUpload = getSharedPreferences("shopImages", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editorImageUpload = sharedImageUpload.edit();
                        editorImageUpload.putString("shopImage", imageBase64);
                        editorImageUpload.putString("fileImage", imageFileName);
                        editorImageUpload.apply();


                        binding.alertCusQR.getLocalImage.setImageBitmap(originalBitmap);


                       binding.uploadImage.setText(imageFileName);
                        binding.progressimg.setVisibility(View.GONE);
                        binding.btnImgupload.setVisibility(View.VISIBLE);

                     //   binding.alertCusQR.customerQr.setVisibility(View.VISIBLE);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    binding.progressimg.setVisibility(View.GONE);
                    binding.btnImgupload.setVisibility(View.VISIBLE);
                }
            });



    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }


    private ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            Uri imageUri = result.getData().getData();

                            try {
                                Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                                        getContentResolver(), imageUri
                                );

                                String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                                        .format(new Date());
                                String imageFileName = "Img_" + timeStamp;


                                ByteArrayOutputStream out = new ByteArrayOutputStream();
                                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out);
                                byte[] bytes = out.toByteArray();
                                String imageBase64 = Base64.encodeToString(bytes, Base64.DEFAULT);


                                SharedPreferences sharedImageUpload = getSharedPreferences("shopImages", Context.MODE_PRIVATE);
                                SharedPreferences.Editor editorImageUpload = sharedImageUpload.edit();
                                editorImageUpload.putString("shopImage", imageBase64);
                                editorImageUpload.putString("fileImage", imageFileName);
                                editorImageUpload.apply();


                                binding.alertCusQR.getLocalImage.setImageBitmap(bitmap);


                                binding.uploadImage.setText(imageFileName);
                                binding.progressimg.setVisibility(View.GONE);
                                binding.btnImgupload.setVisibility(View.VISIBLE);

                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }else{
                            binding.btnImgupload.setVisibility(View.VISIBLE);
                            binding.progressimg.setVisibility(View.GONE);
                        }
                    }
            );




    private void checkInternet() {
        if (!isInternetAvailable(this)) {
            showNoInternetDialog();
        }
    }

    // ✅ Modern internet check method
    public boolean isInternetAvailable(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm != null) {
            Network network = cm.getActiveNetwork();
            if (network == null) return false;

            NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
            return capabilities != null &&
                    capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        }
        return false;
    }

    // 🚨 Alert dialog
    private void showNoInternetDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("No Internet Connection");
        builder.setMessage("Please check your internet connection and try again.");

        // Retry button
        builder.setPositiveButton("Retry", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.dismiss();
                checkInternet(); // try again
            }
        });

        // Open settings
        builder.setNegativeButton("Settings", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
            }
        });

        // Close button
        builder.setNeutralButton("Close", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss(); // simply close the dialog
                finish();
            }
        });

        builder.setCancelable(false);
        builder.show();
    }


}