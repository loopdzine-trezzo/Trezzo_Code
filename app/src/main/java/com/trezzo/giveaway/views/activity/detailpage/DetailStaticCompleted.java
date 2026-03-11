package com.trezzo.giveaway.views.activity.detailpage;

import android.app.DownloadManager;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.databinding.ActivityDetailStaticCompletedBinding;

import java.io.File;

public class DetailStaticCompleted extends AppCompatActivity {

    private ActivityDetailStaticCompletedBinding binding;

    private static final String FILE_PROVIDER_AUTHORITY = "com.trezzo.giveaway.fileprovider"; //

    String giveawayPdf = "https://www.trezzo.fun/production/uploads/giveaway/Trezzo-Special-Giveaway.pdf";


    String predictionSave1,predictionSave2,predictionSave3,randomNumber,pdfPassword,lastPredictDate;

    String saveduserID,saveduserName;
    private static final int REQUEST_CODE_OPEN_DOCUMENT = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailStaticCompletedBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("savePredictions", Context.MODE_PRIVATE);
         predictionSave1 = sharedPref.getString("prediction1", "");
         predictionSave2 = sharedPref.getString("prediction2", "");
         predictionSave3 = sharedPref.getString("prediction3", "");
         randomNumber = sharedPref.getString("randomNumber", "");
         pdfPassword = sharedPref.getString("pdfPassword", "");
         lastPredictDate = sharedPref.getString("finalDate", "");

        // ********* SHARED PREFERENCE *********
        SharedPreferences sharedPref2 = getApplicationContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref2.getString("userid", "");
        saveduserName = sharedPref2.getString("userName", "");




         binding.txtDate.setText(lastPredictDate);
         binding.editOtpView.setOTP(randomNumber);
         binding.pdfpassword.setText(pdfPassword);

        binding.staticuser1.iconText.setText(saveduserName);
        binding.staticuser1.username.setText(saveduserName);

        binding.staticuser2.iconText.setText(saveduserName);
        binding.staticuser2.username.setText(saveduserName);

        binding.staticuser3.iconText.setText(saveduserName);
        binding.staticuser3.username.setText(saveduserName);
        binding.staticuser1.predictCode.setText(predictionSave1);
        binding.staticuser2.predictCode.setText(predictionSave2);
        binding.staticuser3.predictCode.setText(predictionSave3);


        Animation slideUp = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_in_top_to_bottom);
        binding.layoutRefund.startAnimation(slideUp);
        binding.layoutRefund.setVisibility(View.VISIBLE);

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

        binding.pdfDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertpdfDialog.pdfdownloadAlert.setVisibility(View.VISIBLE);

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

    }
}