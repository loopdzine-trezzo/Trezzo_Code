package com.trezzo.giveaway.views.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.databinding.ActivityQrgeneratorBinding;
import com.trezzo.giveaway.helper.AESHelper;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class QRGenerator extends AppCompatActivity {

    ActivityQrgeneratorBinding binding;
    String saveduserID,saveduserName;
    String encrypted = null;

    String prizeWorthCash = "0";
    Animation slideDown;

    String merchantID;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQrgeneratorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // ********* SHARED PREFERENCE *********
        SharedPreferences sharedPref = getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");
        saveduserName = sharedPref.getString("userName", "");
        merchantID = saveduserID;


        if (saveduserName != null && !saveduserName.isEmpty()) {
            binding.txtUsername.setText("Hi, "+saveduserName);
        }else{
            binding.txtUsername.setText("Hi, Guest");
        }

        /*ANIMATION*/
        slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);

        callQRCreator(prizeWorthCash,"Customer");
        binding.prizeWorth.setOnClickListener(new View.OnClickListener() {
                                                  @Override
                                                  public void onClick(View v) {
                                                     prizeWorthCash = "0";

                                                      callQRCreator(prizeWorthCash,"Customer");
                                                  }
                                              }

        );

        binding.cashPrize.setOnClickListener(new View.OnClickListener() {
                                                 @Override
                                                 public void onClick(View v) {

                                                    prizeWorthCash = "1";
                                                     callQRCreator(prizeWorthCash,"Visitor");

                                                 }
                                             }

        );






        // Initializing onclick listener for button.
        binding.idBtnGenerateQR.setOnClickListener(
                new View.OnClickListener() {
                    @Override public void onClick(View v)
                    {
                        if (TextUtils.isEmpty(
                                binding.idEdt.getText().toString())) {

                            // If the edittext inputs are empty
                            // then execute this method showing
                            // a toast message.
                            Toast.makeText(QRGenerator.this,"Enter some text to generate QR Code",Toast.LENGTH_SHORT).show();
                        }
                        else {
                            generateQRCode(
                                    binding.idEdt.getText().toString());
                        }
                    }
                });


        binding.giveAccess.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (saveduserName != null && !saveduserName.isEmpty()) {
                    binding.alertgiveaccess.giveaccessLayout.setVisibility(View.VISIBLE);
                }else{
                    showErrorMessage("Guests are not allowed to grant access to managers.");
                }


            }
        });

        binding.getAccess.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertgetaccess.alertGetaccess.setVisibility(View.VISIBLE);
            }
        });

        binding.alertgetaccess.alertGetaccessClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertgetaccess.alertGetaccess.setVisibility(View.GONE);
            }
        });

        binding.alertgetaccess.btnGetaccess.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String value = binding.alertgetaccess.editGetaccess.getText().toString().trim();

                if (value.isEmpty()) {
                    binding.alertgetaccess.editGetaccess.setError("Field cannot be empty");
                    binding.alertgetaccess.editGetaccess.requestFocus();
                } else {

                    String qrCopy = binding.alertgetaccess.editGetaccess.getText().toString();
                    String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
                    String decrypted;

                    //String decryptValue = qrCopy.replace("https://mytrezzo.com/giveaway/","");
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
                    String accessVisitor= parts[4];

                    // ==============================
                    // SAVE to SharedPreferences
                    // ==============================



                    try {
                        SimpleDateFormat format = new SimpleDateFormat(
                                "dd-MM-yyyy HH:mm:ss",
                                Locale.getDefault()
                        );

                        Date givenDate = format.parse(accessDate);
                        Date currentDate = new Date();

                        long diffMillis = currentDate.getTime() - givenDate.getTime();
                        long diffMinutes = diffMillis / (60 * 1000);

                        if (diffMinutes <= 1) {

                           saveduserName = accessName;
                            merchantID = number;
                            String text2;

                           if("1".equals(prizeWorthCash)){
                               text2 = "Ask your Customer to scan & join the giveaway offered by " + saveduserName;


                           }else{
                                text2 = "Ask your Visitor to scan & join the giveaway offered by " + saveduserName;

                           }

                            SpannableString spannableString2 = new SpannableString(text2);

// Find start and end index of saveduserName
                            int startIndex2 = text2.indexOf(saveduserName);
                            int endIndex2 = startIndex2 + saveduserName.length();

// Apply blue color span
                            spannableString2.setSpan(
                                    new ForegroundColorSpan(Color.BLUE),
                                    startIndex2,
                                    endIndex2,
                                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                            );

                            // Apply bold style
                            spannableString2.setSpan(
                                    new StyleSpan(Typeface.BOLD),
                                    startIndex2,
                                    endIndex2,
                                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                            );

                            binding.accessName.setText(spannableString2);
                            try {
                                encrypted = AESHelper.encrypt("creator/" +number+"/"+accessName+"/"+accessDate+"/"+accessVisitor, key);
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }


                            generateQRCode(
                                    "https://mytrezzo.com/giveaway/" +encrypted);

                            binding.alertgetaccess.alertGetaccess.setVisibility(View.GONE);


                            new AlertDialog.Builder(QRGenerator.this)
                                    .setTitle("Access Given")
                                    .setMessage("Access has been successfully updated now you can show the QR to verify customers")

                                    // .setMessage("Only "+joinedCountSpcl+" out of "+contestTypeNine+" participants (50%) can join via the link. To participate in this giveaway, visit the shop and scan the QR code!")
                                    .setPositiveButton("Okay", (dialog, which) -> {
                                        binding.alertgetaccess.editGetaccess.setText("");
                                        SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
                                        prefs.edit()
                                                .putString("number", parts[1])
                                                .putString("access_name", parts[2])
                                                .apply();
                                    })
                                    .show();

                        } else {

                            binding.alertgetaccess.editGetaccess.setError("QR Expired!");
                            binding.alertgetaccess.editGetaccess.requestFocus();
                            binding.alertgetaccess.editGetaccess.setText("");

                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }




                }
            }
        });

        //GIVE ACCESS
        binding.alertgiveaccess.giveaccessOkaye.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Get current date and time
                String currentDateTime = new SimpleDateFormat(
                        "dd-MM-yyyy HH:mm:ss",
                        Locale.getDefault()
                ).format(new Date());

                String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
                try {
                    encrypted = AESHelper.encrypt("creator/" +saveduserID+"/"+saveduserName+"/"+currentDateTime+"/"+prizeWorthCash, key);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                String url = "https://mytrezzo.com/giveaway/" + encrypted;

                String message = saveduserName+" has given access to you for their giveaways:\n\nCopy & paste it on 'Get Access'\n\n" + url;

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, message);


                startActivity(Intent.createChooser(shareIntent, "Share via"));
                binding.alertgiveaccess.giveaccessLayout.setVisibility(View.GONE);

            }
        });

        binding.alertgiveaccess.giveaccessClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertgiveaccess.giveaccessLayout.setVisibility(View.GONE);
            }
        });

        binding.qrCreate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(binding.accessName.getText().toString().contains("Ask your Customer")){
                    String replaceMerchant = binding.accessName.getText().toString().replaceAll("Ask your Customer to scan & join the giveaway offered by ","");
                    Intent intent = new Intent(getApplicationContext(),QRMerchant.class);
                    intent.putExtra("userName",replaceMerchant);
                    intent.putExtra("merchantID",merchantID);
                    startActivity(intent);
                }else{
                    String replaceMerchant = binding.accessName.getText().toString().replaceAll("Ask your Visitor to scan & join the giveaway offered by ","");
                    Intent intent = new Intent(getApplicationContext(),QRMerchant.class);
                    intent.putExtra("userName",replaceMerchant);
                    intent.putExtra("merchantID",merchantID);
                    startActivity(intent);
                }

            }
        });


    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void callQRCreator(String visitorType, String visitorName) {
        String accesstxt = "You can give access to your supervisor/team member to generate QR code behalf of " + saveduserName + ".";

        SpannableString spannableString = new SpannableString(accesstxt);

// Find start and end index of saveduserName
        int startIndex = accesstxt.indexOf(saveduserName);
        int endIndex = startIndex + saveduserName.length();

// Apply blue color span
        spannableString.setSpan(
                new ForegroundColorSpan(Color.BLUE),
                startIndex,
                endIndex,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );

// Set to TextView
        binding.alertgiveaccess.giveaccessTxt.setText(spannableString);

        SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String number     = prefs.getString("number",      "");  // "" = default if not found

        if(number != null && !number.isEmpty()){
            merchantID =number;
        }else{

        }

        String accessName = prefs.getString("access_name", "");
        String text;


        if(accessName!=null && !accessName.isEmpty()){



            text = "Ask your " +visitorName+ " to scan & join the giveaway offered by " + accessName;

            SpannableString spannableString2 = new SpannableString(text);

// Find start and end index of saveduserName
            int startIndex2 = text.indexOf(accessName);
            int endIndex2 = startIndex2 + accessName.length();

// Apply blue color span
            spannableString2.setSpan(
                    new ForegroundColorSpan(Color.BLUE),
                    startIndex2,
                    endIndex2,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            // Apply bold style
            spannableString2.setSpan(
                    new StyleSpan(Typeface.BOLD),
                    startIndex2,
                    endIndex2,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            binding.accessName.setText(spannableString2);




            // Get current date and time
            String currentDateTime = new SimpleDateFormat(
                    "dd-MM-yyyy HH:mm:ss",
                    Locale.getDefault()
            ).format(new Date());

            String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
            try {
                encrypted = AESHelper.encrypt("creator/" +number+"/"+accessName+"/"+currentDateTime+"/"+visitorType, key);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

// Initializing all variables.

            binding.idEdt.setText("https://mytrezzo.com/giveaway/" +encrypted);


            generateQRCode(
                    binding.idEdt.getText().toString());

        }else{

            if (saveduserName != null && !saveduserName.isEmpty()) {
                text = "Ask your " +visitorName+ " to scan & join the giveaway offered by " + saveduserName;
                SpannableString spannableString2 = new SpannableString(text);

// Find start and end index of saveduserName
                int startIndex2 = text.indexOf(saveduserName);
                int endIndex2 = startIndex2 + saveduserName.length();

// Apply blue color span
                spannableString2.setSpan(
                        new ForegroundColorSpan(Color.BLUE),
                        startIndex2,
                        endIndex2,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                );

                // Apply bold style
                spannableString2.setSpan(
                        new StyleSpan(Typeface.BOLD),
                        startIndex2,
                        endIndex2,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                );

                binding.accessName.setText(spannableString2);
            }else{
                String saveduserName2 = "Guest";
                text = "Ask your " +visitorName+ " to scan & join the giveaway offered by " + saveduserName2;
                SpannableString spannableString2 = new SpannableString(text);

// Find start and end index of saveduserName
                int startIndex2 = text.indexOf(saveduserName2);
                int endIndex2 = startIndex2 + saveduserName2.length();

// Apply blue color span
                spannableString2.setSpan(
                        new ForegroundColorSpan(Color.BLUE),
                        startIndex2,
                        endIndex2,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                );

                // Apply bold style
                spannableString2.setSpan(
                        new StyleSpan(Typeface.BOLD),
                        startIndex2,
                        endIndex2,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                );

                binding.accessName.setText(spannableString2);
            }







            // Get current date and time
            String currentDateTime = new SimpleDateFormat(
                    "dd-MM-yyyy HH:mm:ss",
                    Locale.getDefault()
            ).format(new Date());

            String key = "eNwEkCgUvBp29imvp8x6H7WsUMD4fI+q0arwaa0p+XA=";
            try {
                encrypted = AESHelper.encrypt("creator/" +saveduserID+"/"+saveduserName+"/"+currentDateTime+"/"+visitorType, key);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

// Initializing all variables.

            binding.idEdt.setText("https://mytrezzo.com/giveaway/" +encrypted);


            generateQRCode(
                    binding.idEdt.getText().toString());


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
            bitmap = barcodeEncoder.encodeBitmap(text, BarcodeFormat.QR_CODE, 400, 400);
        } catch (WriterException e) {
            throw new RuntimeException(e);
        }

        // Sets the Bitmap to ImageView
        binding.idIVQrcode.setImageBitmap(bitmap);
    }

    @Override
    protected void onResume() {
        super.onResume();
//        SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
//        prefs.edit()
//                .putString("number", "")
//                .putString("access_name", "")
//                .apply();

    }

    private void showErrorMessage(String content) {

        binding.alerterror.errorNotify.setAnimation(slideDown);
        binding.alerterror.errorNotify.setVisibility(View.VISIBLE);
        binding.alerterror.errorMessage.setText(content);
        binding.alerterror.errorNotify.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(), R.color.apptheme));
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.alerterror.errorNotify.setVisibility(View.GONE);
            }
        }, 4000);
    }
}