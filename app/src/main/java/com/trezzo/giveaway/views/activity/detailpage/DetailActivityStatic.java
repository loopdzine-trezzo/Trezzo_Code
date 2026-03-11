package com.trezzo.giveaway.views.activity.detailpage;

import android.app.DownloadManager;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.otpview.OTPListener;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.controllers.APIPdfClick;
import com.trezzo.giveaway.controllers.APIReferrals;
import com.trezzo.giveaway.controllers.ApiUpdateProfile;
import com.trezzo.giveaway.databinding.ActivityDetailStaticBinding;
import com.trezzo.giveaway.repository.RepoReferral;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.SecureRandom;
import java.security.Security;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class DetailActivityStatic extends AppCompatActivity {

    ActivityDetailStaticBinding binding;
    String saveduserID,saveduserName,savedinviteCode;
    String getOTP;
    String pdfPassword = "2";

    String pdfDummyvalue = "0";


    APIReferrals apiReferrals;
    Boolean pdfOpen = false;

    Animation slideDown;

    private long downloadId = -1;

    APIPdfClick apiPdfClick;

    private static final int REQUEST_CODE_WRITE_EXTERNAL_STORAGE = 1;

    private static final String FILE_PROVIDER_AUTHORITY = "com.trezzo.giveaway.fileprovider"; //

    String giveawayPdf = "https://www.trezzo.fun/production/uploads/giveaway/Trezzo-Special-Giveaway.pdf";

    private ActivityResultLauncher<String> requestPermissionLauncher;

    SecureRandom secureRandom;
    String lastPrredictionDate;
    Random random;

    private static final int REQUEST_CODE_OPEN_DOCUMENT = 1001;

    private BroadcastReceiver onDownloadComplete = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
            if (id == downloadId) {
                showErrorMessage("Download completed & predict now");
                CallPdfRequest();
                binding.pdfTxt.setText("View PDF");
                binding.pdfTxt.setTextColor(Color.parseColor("#E70505"));
                binding.pdfDownload.setBackgroundResource(R.drawable.corner_button5);


                String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File pdfFile = new File(downloadsDir,checkPdf);

                if (pdfFile.exists()) {

                    // condition == "2" -> replace: delete then download
                    boolean deleted = pdfFile.delete();
                    if (!deleted) {
                      //  Toast.makeText(getApplicationContext(), "Failed to delete existing file, aborting replace.", Toast.LENGTH_SHORT).show();
                        return;
                    } else {

                        createPdfFlow();
                    }
                }



            }else{
              //  Toast.makeText(getApplicationContext(), "Failed to delete existing file, aborting replace.", Toast.LENGTH_SHORT).show();

            }

        }
    };

    private void CallPdfRequest() {

        apiPdfClick = new APIPdfClick();
        apiPdfClick.sendPdfRequest(saveduserID, "PDF LIVE SPECIAL", new APIPdfClick.AuthResponseCallback() {

            @Override
            public void onSuccess() {

            }

            @Override
            public void onError(String errorCode) {

            }
        });

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailStaticBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        secureRandom = new SecureRandom();
         random = new Random();

        // ********* SHARED PREFERENCE *********
        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");
        saveduserName = sharedPref.getString("userName", "");
        savedinviteCode = sharedPref.getString("inviteCode", "");


        // Setup permission launcher
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                new ActivityResultCallback<Boolean>() {
                    @Override
                    public void onActivityResult(Boolean isGranted) {
                        if (Boolean.TRUE.equals(isGranted)) {
                          //  createPdfFlow();
                        } else {
                            Toast.makeText(DetailActivityStatic.this, "Permission denied", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );



        /*ANIMATION*/
        slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);

        // Get current date
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        String formattedDate = sdf.format(date);

        binding.txtDate.setText(formattedDate);


        //Prediction List
        binding.staticuser1.iconText.setText(saveduserName);
        binding.staticuser1.username.setText(saveduserName);

        binding.staticuser2.iconText.setText(saveduserName);
        binding.staticuser2.username.setText(saveduserName);

        binding.staticuser3.iconText.setText(saveduserName);
        binding.staticuser3.username.setText(saveduserName);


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

        binding.pdfDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                downloadPdf(giveawayPdf);
            }
        });

        binding.alertpdfinfo.alertPdfinfoClick2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                downloadPdf(giveawayPdf);
                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.GONE);
                pdfOpen = false;
            }
        });

//        binding.alertpdfinfo.pdfCloseIcon.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//
//                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.GONE);
//                pdfOpen = false;
//                binding.btnPrediction.setVisibility(View.GONE);
//                binding.progressLoading.setVisibility(View.VISIBLE);
//                callpredictionCode(getOTP);
//            }
//        });

        binding.alertpdfinfo.alertPdfinfoClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                downloadPdf(giveawayPdf);
                binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.GONE);
                pdfOpen = false;
            }
        });


        binding.btnPrediction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //checkRefferals();
                String otp = binding.editOtpView.getOtp(); // always current
                if (otp == null || otp.length() != 1) {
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

                        binding.alertpdfinfo.pdfCloseIcon.setVisibility(View.GONE);
                        binding.alertpdfinfo.alertPdfifoLayout.setVisibility(View.VISIBLE);
                        pdfOpen = true;

                    }


                }
            }
        });

        binding.alertfrnd.alertReferalrequireClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertfrnd.alertReferalrequire.setVisibility(View.GONE);

            }
        });

        binding.alertfrnd.alertReferalrequireClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                referralShare();

            }
        });

        binding.predictagain.layoutPredictClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.predictagain.layoutPredict.setVisibility(View.GONE);
                finish();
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



        final Animation zoomIn = AnimationUtils.loadAnimation(this, R.anim.zoom_in);
        final Animation zoomOut = AnimationUtils.loadAnimation(this, R.anim.zoom_out);

        // Optional: give the zoom-in a nice overshoot/bounce feel (works for ObjectAnimator too)
        try {
            zoomIn.setInterpolator(new OvershootInterpolator());
        } catch (Exception ignored) {}

        binding.predictagain.layoutPredictOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
                binding.predictagain.layoutPredict.setVisibility(View.GONE);

            }
        });


        binding.alertsuccess.alertPredictionClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
                String predictionSave1 = sharedPref.getString("prediction1", "");
                String predictionSave2 = sharedPref.getString("prediction2", "");
                String predictionSave3 = sharedPref.getString("prediction3", "");
                String randomNumber = sharedPref.getString("randomNumber", "");

                if (binding.editOtpView.getOtp().equals(randomNumber)) {

                    int newNumber;
                    Random random = new Random();

                    // Keep generating until the new number is NOT in any of the saved values
                    do {
                        newNumber = random.nextInt(10); // 0–9
                    } while (
                            String.valueOf(newNumber).equals(predictionSave1) ||
                                    String.valueOf(newNumber).equals(predictionSave2) ||
                                    String.valueOf(newNumber).equals(predictionSave3) ||
                                    String.valueOf(newNumber).equals(randomNumber)
                    );

                    pdfDummyvalue = String.valueOf(newNumber);
                    regeneartePDF();

                } else {
                    // handle OTP mismatch case if needed
                }

                if ((predictionSave1 == null || predictionSave1.isEmpty()) &&
                        (predictionSave2 == null || predictionSave2.isEmpty()) &&
                        (predictionSave3 == null || predictionSave3.isEmpty())) {

                    binding.alertNodataown.nodataError.setVisibility(View.VISIBLE);
                    binding.alertNodataown.nodataTitle.setText("No Prediction yet!");
                    binding.alertNodataown.nodataContent.setText("Start Predict 1 Digit Number & Win Cash Prizes");
                } else {
                    binding.alertNodataown.nodataError.setVisibility(View.GONE);
                }

                if (predictionSave1 == null || predictionSave1.isEmpty()) {
                    binding.staticuser1.linParent.setVisibility(View.GONE);
                }else{
                    binding.staticuser1.linParent.setVisibility(View.VISIBLE);
                    binding.staticuser1.predictCode.setText(predictionSave1);
                }

                if (predictionSave2 == null || predictionSave2.isEmpty()) {
                    binding.staticuser2.linParent.setVisibility(View.GONE);
                }else{
                    binding.staticuser2.linParent.setVisibility(View.VISIBLE);
                    binding.staticuser2.predictCode.setText(predictionSave2);
                }

                if (predictionSave3 == null || predictionSave3.isEmpty()) {
                    binding.staticuser3.linParent.setVisibility(View.GONE);
                }else{
                    Date date = new Date();
                    SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                    String formattedDate = sdf.format(date);



                    SharedPreferences sharedDate = getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editorDate = sharedDate.edit();
                    editorDate.putString("finalDate", formattedDate);
                    editorDate.apply();
                    binding.staticuser3.linParent.setVisibility(View.VISIBLE);
                    binding.staticuser3.predictCode.setText(predictionSave3);
                }
                binding.alertsuccess.alertPrediction.setVisibility(View.GONE);
                getOTP = "";
                binding.editOtpView.setOTP("");
                binding.editOtpView.clearFocus();
            }
        });



        binding.giveawayCondition.setPaintFlags(binding.giveawayCondition.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.giveawayCondition.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutTC.tcLayout.setVisibility(View.VISIBLE);
            }
        });

        binding.marqueeText.setText("This Locked PDF contains 'Winning Number'...\uD83D\uDD11Password & Result\uD83C\uDFC6 will be announced at after 3 predictions");

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.marqueeText.setSelected(true);
            }
        }, 800);


        Glide.with(getApplicationContext())
                .asGif()
                .placeholder(R.drawable.animback) // shown while loading
                .load(R.drawable.animback)
                .into(binding.animbackground);


        binding.copypassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Get text from TextView
                String textToCopy = binding.pdfpassword.getText().toString();

                // Copy text to clipboard
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("label", textToCopy);
                clipboard.setPrimaryClip(clip);

                // Show Toast
             //   Toast.makeText(getApplicationContext(), "Password Copied", Toast.LENGTH_SHORT).show();
            }
        });

        binding.pdfDownload2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.alertpdfDialog.pdfdownloadAlert.setVisibility(View.VISIBLE);
            }
        });



        binding.showresult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callPDFResult();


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



        binding.imgBackarrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
                String predictionSave3 = sharedPref.getString("prediction3", "");

                if(predictionSave3 == null || predictionSave3.isEmpty()){

                    if(pdfOpen == true){

                    }else{
                        binding.predictagain.layoutPredict.setVisibility(View.VISIBLE);
                    }
                }else{
                    finish();
                }

            }
        });


        OnBackPressedCallback callback = new OnBackPressedCallback(true /* enabled by default */) {
            @Override
            public void handleOnBackPressed() {

                SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
                String predictionSave3 = sharedPref.getString("prediction3", "");

                if(predictionSave3 == null || predictionSave3.isEmpty()){

                    if(pdfOpen == true){

                    }else{
                        binding.predictagain.layoutPredict.setVisibility(View.VISIBLE);
                    }
                }else{
                    finish();
                }


            }
        };

        // Add the callback to the OnBackPressedDispatcher
        getOnBackPressedDispatcher().addCallback(this, callback);




    }

    private void callPDFResult() {

        // binding.marqueeText.setText(pdfPassword);

        SharedPreferences sharedPfPass = getApplicationContext().getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
        String pdfPassword = sharedPfPass.getString("pdfPassword", "");
        String randomWin = sharedPfPass.getString("randomNumber", "");

        binding.editOtpViewwin.setOTP(randomWin);
        binding.pdfpassword.setText(pdfPassword);

        binding.editOtpView.setVisibility(View.GONE);
        binding.btnPrediction.setVisibility(View.GONE);
        binding.giveawayCondition.setVisibility(View.GONE);
        binding.normalLayout2.setVisibility(View.GONE);
        binding.winnerLayout1.setVisibility(View.VISIBLE);
        binding.winnerLayout2.setVisibility(View.VISIBLE);
        binding.showCard.setVisibility(View.GONE);

        Animation slideUp = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_in_top_to_bottom);
        binding.winnerLayout3.startAnimation(slideUp);
        binding.winnerLayout3.setVisibility(View.VISIBLE);


    }

    private void regeneartePDF() {

        String checkPdf = giveawayPdf.replace("https://www.trezzo.fun/production/uploads/giveaway/", "");
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File pdfFile = new File(downloadsDir,checkPdf);

        if (pdfFile.exists()) {

            // condition == "2" -> replace: delete then download
            boolean deleted = pdfFile.delete();
            if (!deleted) {
              //  Toast.makeText(getApplicationContext(), "Failed to delete existing file, aborting replace.", Toast.LENGTH_SHORT).show();
                return;
            } else {

                createPdfFlow();
            }
        }
    }

    private void checkRefferals() {
        apiReferrals = new APIReferrals();
        apiReferrals.getreferral(saveduserID, 0, new APIReferrals.AuthResponseCallback() {


            @Override
            public void onError(String errorCode) {
                binding.btnPrediction.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);
                binding.editOtpView.setOTP("");
                binding.editOtpView.clearFocus();

                binding.alertfrnd.alertReferalrequire.setVisibility(View.VISIBLE);
                binding.alertfrnd.alertReferalrequireTxt.setText("3 Referrals Required");
                String text = "You need <b>" + "3" + " referrals</b> to submit <b>"
                        +"the</b> prediction. "
                        + "You already have <b>" + "0" + " referrals</b> & need <b>"
                        + "3" + " more</b>";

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

            @Override
            public void onSuccess(List<RepoReferral> modifiedList, String indirectCount, String directCount, int totalPage) {

                SharedPreferences sharedPref2 = getApplicationContext().getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
                String predictionCheck3 = sharedPref2.getString("prediction3", "");

                if(predictionCheck3 == null || predictionCheck3.isEmpty()) {

                    int referrals = Integer.parseInt(directCount);
                    int remaining = 3 - referrals;

                    if (referrals >= 3) {
                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);

                        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
                        String predictionSave1 = sharedPref.getString("prediction1", "");
                        String predictionSave2 = sharedPref.getString("prediction2", "");
                        String predictionSave3 = sharedPref.getString("prediction3", "");

                        if (predictionSave1 == null || predictionSave1.isEmpty()) {

                            SharedPreferences.Editor editor = sharedPref.edit();
                            editor.putString("prediction1", getOTP);
                            editor.apply();
                            binding.alertsuccess.alertPrediction.setVisibility(View.VISIBLE);
                            binding.giveawayinfo.setVisibility(View.GONE);


                        } else if (predictionSave2 == null || predictionSave2.isEmpty()) {

                            SharedPreferences.Editor editor = sharedPref.edit();
                            editor.putString("prediction2", getOTP);
                            editor.apply();
                            binding.alertsuccess.alertPrediction.setVisibility(View.VISIBLE);
                        } else {

                            Date date = new Date();
                            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                            String formattedDate = sdf.format(date);

                            SharedPreferences.Editor editor = sharedPref.edit();
                            editor.putString("prediction3", getOTP);
                            editor.putString("lastPredictDate", formattedDate);
                            editor.apply();
                            binding.alertsuccess.alertPrediction.setVisibility(View.VISIBLE);
                            binding.showCard.setVisibility(View.VISIBLE);

                            CallUpdateProfile();


                        }



                    } else {

                        binding.btnPrediction.setVisibility(View.VISIBLE);
                        binding.progressLoading.setVisibility(View.GONE);
                        binding.editOtpView.setOTP("");
                        binding.editOtpView.clearFocus();

                        binding.alertfrnd.alertReferalrequire.setVisibility(View.VISIBLE);
                        binding.alertfrnd.alertReferalrequireTxt.setText("3 Referrals Required");
                        String text = "You need <b>" + "3" + " referrals</b> to submit <b>"
                                + "the</b> prediction. "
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

                }else {

                    showErrorMessage("You can make only 3 predictions in this giveaway.");

                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);
                }


            }
        });
    }

    private void CallUpdateProfile() {


        SharedPreferences sharedProf = getApplicationContext().getSharedPreferences("saveProfileData", Context.MODE_PRIVATE);
        String specialBuy = sharedProf.getString("specialBuy", "");
        String claimStatus= sharedProf.getString("claimStatus", "");


        ApiUpdateProfile  apiPdfClick = new ApiUpdateProfile();
        apiPdfClick.getUpdateProfile(saveduserID, specialBuy,claimStatus, new ApiUpdateProfile.AuthResponseCallback() {

            @Override
            public void onSuccess() {

            }

            @Override
            public void onError(String errorCode) {

            }
        });

    }


    private void referralShare() {

        String shareContent;
        BitmapDrawable bitmapDrawable;


        String code = savedinviteCode;
        String shareLink = "https://play.google.com/store/apps/details?id=com.trezzo.giveaway&referrer=tracking_id%3D" + code;

        binding.alertfrnd.alertReferalrequire.setVisibility(View.GONE);
        bitmapDrawable = (BitmapDrawable) binding.shareimage.getDrawable();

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

    private void callpredictionCode(String getOTP) {

        try {
            int otpValue = getOTP.length();

                if (otpValue < 1) {
                    binding.otpError.setVisibility(View.VISIBLE);
                    binding.btnPrediction.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);
                } else {

                    // Optional: handle other cases
                    binding.otpError.setVisibility(View.GONE);
                    checkRefferals();
                    InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(binding.main.getApplicationWindowToken(),0);

                }


        } catch (NumberFormatException e) {
            binding.otpError.setVisibility(View.VISIBLE);
            binding.btnPrediction.setVisibility(View.VISIBLE);
            binding.progressLoading.setVisibility(View.GONE);
        }
    }


    private void downloadPdf(String fileUrl) {




        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {

            if (ContextCompat.checkSelfPermission(getApplicationContext(), android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(DetailActivityStatic.this,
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


    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.editOtpView.getWindowToken(), 0);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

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
            binding.pdfTxt.setTextColor(Color.parseColor("#FFFFFF"));
            binding.pdfDownload.setBackgroundResource(R.drawable.corner_button4);

        }

        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
        String predictionSave1 = sharedPref.getString("prediction1", "");
        String predictionSave2 = sharedPref.getString("prediction2", "");
        String predictionSave3 = sharedPref.getString("prediction3", "");


        if ((predictionSave1 == null || predictionSave1.isEmpty()) &&
                (predictionSave2 == null || predictionSave2.isEmpty()) &&
                (predictionSave3 == null || predictionSave3.isEmpty())) {

            binding.alertNodataown.nodataError.setVisibility(View.VISIBLE);
            binding.alertNodataown.nodataTitle.setText("No Prediction yet!");
            binding.alertNodataown.nodataContent.setText("Start Predict 1 Digit Number & Win Cash Prizes");
            binding.giveawayinfo.setVisibility(View.VISIBLE);
        } else {
            binding.alertNodataown.nodataError.setVisibility(View.GONE);
            binding.giveawayinfo.setVisibility(View.GONE);
        }

        if (predictionSave1 == null || predictionSave1.isEmpty()) {
            binding.staticuser1.linParent.setVisibility(View.GONE);

        }else{
            binding.staticuser1.linParent.setVisibility(View.VISIBLE);
            binding.staticuser1.predictCode.setText(predictionSave1);
        }

        if (predictionSave2 == null || predictionSave2.isEmpty()) {
            binding.staticuser2.linParent.setVisibility(View.GONE);
          //  binding.giveawayinfo.setVisibility(View.GONE);
        }else{
          //  binding.giveawayinfo.setVisibility(View.GONE);
            binding.staticuser2.linParent.setVisibility(View.VISIBLE);
            binding.staticuser2.predictCode.setText(predictionSave2);
        }

        if (predictionSave3 == null || predictionSave3.isEmpty()) {
            binding.staticuser3.linParent.setVisibility(View.GONE);
           // binding.giveawayinfo.setVisibility(View.GONE);
        }else{
            binding.staticuser3.linParent.setVisibility(View.VISIBLE);
            binding.staticuser3.predictCode.setText(predictionSave3);
          //  binding.giveawayinfo.setVisibility(View.GONE);
        }

        IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(onDownloadComplete, filter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(onDownloadComplete, filter);
        }

    }

//    @Override
//    public void onPause() {
//        super.onPause();
//        if(onDownloadComplete != null){
//            unregisterReceiver(onDownloadComplete);
//            onDownloadComplete = null;
//        }
//    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
             if(onDownloadComplete != null){
            unregisterReceiver(onDownloadComplete);
            onDownloadComplete = null;
        }
    }



    //CREATE PDF
    private void createPdfFlow() {

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String name = "Trezzo-Special-Giveaway.pdf";

                    // Get logo bitmap safely (handles vector drawables)
                    Bitmap logoBitmap = drawableToBitmap(R.drawable.bannerlogo);

                    Uri savedUri = createPdfWithCenteredLogo(DetailActivityStatic.this, name, logoBitmap);

                    final Uri finalUri = savedUri;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
//                            progress.setVisibility(View.GONE);
//                            btnCreatePdf.setEnabled(true);
                            if (finalUri != null) {
                           //     Toast.makeText(DetailActivityStatic.this, "PDF saved", Toast.LENGTH_LONG).show();



                            //    openPdf(DetailActivityStatic.this, finalUri);
                            } else {
                              //  Toast.makeText(DetailActivityStatic.this, "PDF creation failed", Toast.LENGTH_LONG).show();
                            }
                        }
                    });

                } catch (final Exception e) {
                   // Log.e(TAG, "Error creating PDF", e);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
//                            progress.setVisibility(View.GONE);
//                            btnCreatePdf.setEnabled(true);
                          //  Toast.makeText(DetailActivityStatic.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
    }

    /**
     * Convert any drawable resource (bitmap or vector) into a Bitmap.
     * Returns null on failure.
     */
    private Bitmap drawableToBitmap(int drawableResId) {
        try {
            Drawable drawable = ContextCompat.getDrawable(this, drawableResId);
            if (drawable == null) {
                //  Log.e(TAG, "drawableToBitmap: drawable is null for resId=" + drawableResId);
                return null;
            }

            if (drawable instanceof BitmapDrawable) {
                BitmapDrawable bd = (BitmapDrawable) drawable;
                if (bd.getBitmap() != null) return bd.getBitmap();
            }

            int width = drawable.getIntrinsicWidth() > 0 ? drawable.getIntrinsicWidth() : 800;
            int height = drawable.getIntrinsicHeight() > 0 ? drawable.getIntrinsicHeight() : 300;

            // Protect from too large sizes
            final int MAX_DIM = 3000;
            if (width > MAX_DIM) {
                float ratio = (float) MAX_DIM / width;
                width = MAX_DIM;
                height = (int) (height * ratio);
            }
            if (height > MAX_DIM) {
                float ratio = (float) MAX_DIM / height;
                height = MAX_DIM;
                width = (int) (width * ratio);
            }

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);
            return bitmap;
        } catch (Exception e) {
           // Log.e(TAG, "drawableToBitmap: exception", e);
            return null;
        }
    }

    /**
     * Creates PDF with centered logo at the top (no header table).
     * Returns Uri to the saved PDF or null on failure.
     */
    private Uri createPdfWithCenteredLogo(Context context, String filename, Bitmap logoBitmap) throws Exception {
        Document document = new Document();

        OutputStream out = null;
        Uri targetUri = null;
        File outFile = null;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/");
            targetUri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (targetUri == null) throw new Exception("Unable to create file in MediaStore");
            out = context.getContentResolver().openOutputStream(targetUri);
        } else {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!downloadsDir.exists()) {
                boolean ok = downloadsDir.mkdirs();
                if (!ok) throw new Exception("Could not create downloads directory");
            }
            outFile = new File(downloadsDir, filename);
            out = new FileOutputStream(outFile);
        }


        // Keep reference to writer so we can draw on the page
        PdfWriter writer = PdfWriter.getInstance(document, out);

        // ---------- ADD: Encryption BEFORE opening the document ----------
        String password = generateRandomPassword(25); // 25 chars like example


        SharedPreferences sharedPassword = getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorPassword = sharedPassword.edit();
        editorPassword.putString("pdfPassword", password);
        editorPassword.apply();

//        // Get clipboard manager
//        ClipboardManager clipboard = (ClipboardManager)
//                getSystemService(Context.CLIPBOARD_SERVICE);
//        ClipData clip = ClipData.newPlainText("label", password);
//        clipboard.setPrimaryClip(clip);
        //Toast.makeText(DetailActivityStatic.this, "Copied to clipboard!", Toast.LENGTH_SHORT).show();


        final String userPassword  = password;                       // password required to open
        final String ownerPassword = "trezzo2025";   // should be strong & different

        try {
            // Try AES-256 first
            writer.setEncryption(
                    userPassword.getBytes("UTF-8"),
                    ownerPassword.getBytes("UTF-8"),
                    PdfWriter.ALLOW_PRINTING,        // set permissions as needed
                    PdfWriter.ENCRYPTION_AES_256
            );
        } catch (Exception e256) {
            // Fallback to AES-128 (more compatible on Android without extra providers)
           // Log.w(TAG, "AES-256 not available, falling back to AES-128", e256);
            writer.setEncryption(
                    userPassword.getBytes("UTF-8"),
                    ownerPassword.getBytes("UTF-8"),
                    PdfWriter.ALLOW_PRINTING,
                    PdfWriter.ENCRYPTION_AES_128
            );
        }
        // -----------------------------------------------------------------
        document.open();


        // Add centered logo if available
        if (logoBitmap != null) {
            try {
                byte[] logoBytes = bitmapToByteArray(logoBitmap);
                Image logo = Image.getInstance(logoBytes);

                // exact size you provided (in points)
                logo.scaleAbsolute(138f, 37f);
                logo.setAlignment(Element.ALIGN_CENTER);

                // Add a little top margin (empty paragraph)
                document.add(new Paragraph("\n"));
                document.add(logo);
                document.add(new Paragraph("\n"));
            } catch (Exception e) {
             //   Log.e(TAG, "Failed adding logo to PDF", e);
                // continue without logo
            }
        } else {
            //Log.w(TAG, "createPdfWithCenteredLogo: logoBitmap is null, skipping logo");
        }

        // ---- Title (left) and Date (right) on the same line ----
        Font bodyTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        String date = sdf.format(new Date());

        // Create a 2-column table, full width
        PdfPTable titleDateTable = new PdfPTable(2);
        titleDateTable.setWidthPercentage(100f);
        titleDateTable.setWidths(new float[]{3f, 1f}); // left column wider than right

        // Left cell: Title
        PdfPCell titleCell = new PdfPCell(new Paragraph("Hi Participants,", bodyTitle));
        titleCell.setBorder(PdfPCell.NO_BORDER);
        titleCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        // Right cell: Date


        // Add cells to table
        titleDateTable.addCell(titleCell);


        // Add a top margin of ~20 dp/pt
        titleDateTable.setSpacingBefore(50f);

        // Add table to document
        document.add(titleDateTable);

        // Optional spacing after
        document.add(new Paragraph("\n"));

        // ---- Content after Title & Date ----
        //  Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

        // Normal and bold fonts
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);
        Font boldFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);

// Create a paragraph and add different styled Chunks

        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("savePredictions", Context.MODE_PRIVATE);

        if (lastPrredictionDate == null || lastPrredictionDate.isEmpty()){


            Date date1 = new Date();
            SimpleDateFormat sdf1 = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            String formattedDate = sdf1.format(date1);

            lastPrredictionDate = formattedDate;
        }else{
             lastPrredictionDate = sharedPref.getString("lastPredictDate", "");
        }


        Paragraph announcementHeading = new Paragraph();
        announcementHeading.add(new Chunk("We’re excited to announce the results for ", normalFont));
        announcementHeading.add(new Chunk("Special Giveaway", boldFont)); // Title bold
        announcementHeading.add(new Chunk(" conducted on ", normalFont));
        announcementHeading.add(new Chunk(lastPrredictionDate, boldFont)); // Start date bold
        announcementHeading.add(new Chunk(", Check your winning code below:", normalFont));


// Main announcement heading
//        Paragraph announcementHeading = new Paragraph(
//                "We’re excited to announce the results for "+titleGV.getText().toString() +" conducted on "+startDateGV.getText().toString()+ " , Check your winning code below:",
//                normalFont
//        );
        announcementHeading.setAlignment(Element.ALIGN_LEFT);
        announcementHeading.setSpacingAfter(10f);  // space after heading

//// Subtext / instructions
//        Paragraph subText = new Paragraph(
//                "Check your winning code below:",
//                normalFont
//        );
//        subText.setAlignment(Element.ALIGN_LEFT);
//        subText.setSpacingAfter(20f); // more gap before the next section
//
//// Add the new content to the document
        document.add(announcementHeading);
        //  document.add(subText);

// -------------------------
// Winning Code title + OTP 5-digit block (centered)
// -------------------------

// --- Winning Code Section ---

// Use static code instead of random

        SharedPreferences sharedPref3 = getApplicationContext().getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
        String predictionSave1 = sharedPref3.getString("prediction1", "");
        String predictionSave2 = sharedPref3.getString("prediction2", "");
        String predictionSave3 = sharedPref3.getString("prediction3", "");
        String randomNumber = sharedPref3.getString("randomNumber", "");

        int number;
        String getRandomNum;



            int newNumber;
            Random random = new Random();

            // Keep generating until the new number is NOT in any of the saved values
            do {
                newNumber = random.nextInt(10); // 0–9
            } while (
                    String.valueOf(newNumber).equals(predictionSave1) ||
                            String.valueOf(newNumber).equals(predictionSave2) ||
                            String.valueOf(newNumber).equals(predictionSave3) ||
                            String.valueOf(newNumber).equals(randomNumber)
            );

            pdfDummyvalue = String.valueOf(newNumber);
            getRandomNum = String.valueOf(newNumber);





        SharedPreferences sharedRandom = getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorRandom = sharedRandom.edit();
        editorRandom.putString("randomNumber", getRandomNum);
        editorRandom.apply();

        pdfDummyvalue = getRandomNum;

        String otp = pdfDummyvalue;


// Winning title
        Font winningTitleFont = getCustomFont(context, R.font.digb, 30f, Font.NORMAL, BaseColor.BLACK);
        //  Font bodyTitle = getCustomFont(context, R.font.digib, 20f, Font.BOLD, BaseColor.BLACK);

        Paragraph winningTitle = new Paragraph("Winning Number", winningTitleFont);
        winningTitle.setAlignment(Element.ALIGN_CENTER);
        winningTitle.setSpacingBefore(80f);
        winningTitle.setSpacingAfter(10f);
        document.add(winningTitle);

// small spacing
        document.add(new Paragraph("\n"));

// OTP boxes table (5 columns + 4 spacers)
        PdfPTable otpTable = new PdfPTable(otp.length() * 2 - 1); // digits + spacers
        otpTable.setWidthPercentage(80f);
        otpTable.setSpacingBefore(6f);
        otpTable.setHorizontalAlignment(Element.ALIGN_CENTER);

// Calculate widths: digit box 1f, spacer 0.2f
        float[] widths = new float[otp.length() * 2 - 1];
        for (int i = 0; i < widths.length; i++) {
            widths[i] = (i % 2 == 0) ? 1f : 0.2f; // digit, spacer, digit, spacer...
        }
        otpTable.setWidths(widths);

// Styling
        //  Font otpFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 25, BaseColor.WHITE);
        Font otpFont = getCustomFont(context, R.font.digb, 30f, Font.NORMAL, BaseColor.WHITE);
        BaseColor otpBoxBg = BaseColor.BLACK;

        for (int i = 0; i < otp.length(); i++) {
            // Digit cell
            PdfPCell dCell = new PdfPCell(new Paragraph(String.valueOf(otp.charAt(i)), otpFont));
            dCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            dCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            dCell.setFixedHeight(70f);
            dCell.setBackgroundColor(otpBoxBg);
            dCell.setBorder(PdfPCell.NO_BORDER);
            otpTable.addCell(dCell);

            // Spacer cell — skip after last digit
            if (i < otp.length() - 1) {
                PdfPCell spacer = new PdfPCell(new Paragraph(""));
                spacer.setBorder(PdfPCell.NO_BORDER);
                otpTable.addCell(spacer);
            }
        }
        document.add(otpTable);
// optional caption under the OTP
        Font captionFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);
        Paragraph caption = new Paragraph("", captionFont);
        caption.setAlignment(Element.ALIGN_CENTER);
        caption.setSpacingBefore(6f);
        document.add(caption);

// extra spacing after
        document.add(new Paragraph("\n\n"));


        // -------------------------
        // Add bottom info box (rounded purple rectangle with white text)
        // -------------------------
        try {
            PdfContentByte cb = writer.getDirectContent();

            // Page dimensions and margins
            float pageWidth = document.getPageSize().getWidth();
            float left = document.leftMargin() + 0f;   // left inset
            float right = pageWidth - document.rightMargin() - 0f;
            float boxWidth = right - left;

            // Box height (adjust as needed) and bottom offset
            float boxHeight = 110f; // in points; tweak to fit content
            float bottomOffset = document.bottomMargin() + 20f; // distance from bottom of page

            // Coordinates for rectangle (lower-left corner)
            float llx = left;
            float lly = bottomOffset;
            float ury = lly + boxHeight;

            // Draw rounded rectangle (background)
            BaseColor purple = new BaseColor(0xF0, 0xF0, 0xF0); // adjust RGB if needed
            cb.saveState();
            cb.setColorFill(purple);
            float cornerRadius = 6f;
            cb.roundRectangle(llx, lly, boxWidth, boxHeight, cornerRadius);
            cb.fill();
            cb.restoreState();

            // Create a PdfPTable to hold the white text inside the box
            PdfPTable boxTable = new PdfPTable(1);
            boxTable.setTotalWidth(boxWidth - 24f); // inner padding (left+right)
            boxTable.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
            boxTable.getDefaultCell().setPadding(0f);
            boxTable.getDefaultCell().setPaddingLeft(12f);
            boxTable.getDefaultCell().setPaddingRight(12f);
            boxTable.getDefaultCell().setPaddingTop(12f);
            boxTable.getDefaultCell().setPaddingBottom(12f);

            // Fonts (white)
            Font heading = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
            Font body = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);

            // Add heading / paragraphs (replace these strings with your content)
            Paragraph p1 = new Paragraph("Thank You for Participating!", heading);
            p1.setSpacingAfter(6f);
            Paragraph p2 = new Paragraph("Big congratulations to all our winners — enjoy your exciting prizes!", body);
            p2.setSpacingAfter(6f);
            Paragraph p3 = new Paragraph("For those who didn't win this time, don't be disheartened. Every giveaway is a fresh chance, and your next big win might be just around the corner.", body);
            p3.setSpacingAfter(6f);

            // Add as a single cell so wrapping and spacing work
            PdfPCell c = new PdfPCell();
            c.setBorder(PdfPCell.NO_BORDER);
            c.setVerticalAlignment(Element.ALIGN_TOP);
            c.setPadding(0);
            c.addElement(p1);
            c.addElement(p2);
            c.addElement(p3);


            boxTable.addCell(c);

            // Calculate Y coordinate where table's top should be placed.
            // writeSelectedRows expects coordinates of the *top* of the table.
            float tableTopY = lly + boxHeight - 8f; // small top padding inside box
            float tableLeftX = llx + 12f;           // left padding inside box

            // Write table at absolute position (x, y-from-bottom)
            boxTable.writeSelectedRows(0, -1, tableLeftX, tableTopY, cb);

        } catch (Exception e) {
         //   Log.e(TAG, "Failed to draw bottom info box", e);
            // continue without box
        }

        // Finish
        document.close();
        if (out != null) out.close();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return targetUri;
        } else {
            if (outFile != null && outFile.exists()) {
                return FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", outFile);
            } else {
                return null;
            }
        }
    }

    // Open PDF using intent
    private void openPdf(Context context, Uri uri) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            context.startActivity(Intent.createChooser(intent, "Open PDF with"));
        } catch (Exception e) {
            //Log.e(TAG, "openPdf: no app found", e);
            Toast.makeText(context, "No application found to open PDF", Toast.LENGTH_LONG).show();
        }
    }

    // Helper: convert Bitmap to byte[] (PNG)
    private byte[] bitmapToByteArray(Bitmap bitmap) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        boolean ok = bitmap.compress(Bitmap.CompressFormat.PNG, 100, bos);
        if (!ok) {
            throw new Exception("Failed to compress bitmap");
        }
        return bos.toByteArray();
    }

    // Helper: load TTF from res/font into BaseFont
    private Font getCustomFont(Context context, int resId, float size, int style, BaseColor color) throws Exception {
        // Read the font file into a byte array
        InputStream is = context.getResources().openRawResource(resId);
        byte[] buffer = new byte[is.available()];
        is.read(buffer);
        is.close();

        // Create BaseFont from the byte array
        BaseFont bf = BaseFont.createFont(
                "digb.ttf",               // arbitrary name
                BaseFont.IDENTITY_H,       // support Unicode
                BaseFont.EMBEDDED,
                true,
                buffer,
                null
        );

        return new Font(bf, size, style, color);
    }


    private String generateRandomPassword(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%&*";
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int index = secureRandom.nextInt(chars.length());
            sb.append(chars.charAt(index));
        }

        return sb.toString();
    }
}

