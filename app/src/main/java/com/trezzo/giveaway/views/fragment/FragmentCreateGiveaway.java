package com.trezzo.giveaway.views.fragment;

import static android.app.Activity.RESULT_OK;
import static com.google.firebase.inappmessaging.internal.Logging.TAG;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.budiyev.android.codescanner.CodeScanner;
import com.budiyev.android.codescanner.CodeScannerView;
import com.budiyev.android.codescanner.DecodeCallback;
import com.bumptech.glide.Glide;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.google.zxing.Result;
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
import com.leocardz.link.preview.library.LinkPreviewCallback;
import com.leocardz.link.preview.library.SourceContent;
import com.leocardz.link.preview.library.TextCrawler;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.controllers.APICheckGiveaway;
import com.trezzo.giveaway.controllers.APICheckLink;
import com.trezzo.giveaway.controllers.APICreateGiveaway;
import com.trezzo.giveaway.controllers.APICreateGiveawaySpecial;
import com.trezzo.giveaway.controllers.APICreateGiveawayType;
import com.trezzo.giveaway.controllers.APIGiveawayJoinedType;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.controllers.ApiDeductTicket;
import com.trezzo.giveaway.controllers.ApiUpdateProfile;
import com.trezzo.giveaway.databinding.FragmentClaimBinding;
import com.trezzo.giveaway.databinding.FragmentCreateBinding;
import com.trezzo.giveaway.views.activity.LinkPreview;
import com.trezzo.giveaway.views.activity.MainActivity;
import com.trezzo.giveaway.views.activity.creategiveaway.CreateActivity;
import com.trezzo.giveaway.views.activity.creategiveaway.CreateGiveawayActivity;

import org.json.JSONException;
import org.json.JSONObject;
import org.spongycastle.jce.provider.BouncyCastleProvider;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.SecureRandom;
import java.security.Security;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FragmentCreateGiveaway extends Fragment implements AdapterView.OnItemSelectedListener {


    public interface OnAssuredClickListener {
        void onAssuredClicked(int value);
    }

    private OnAssuredClickListener callback;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);

        if (context instanceof OnAssuredClickListener) {
            callback = (OnAssuredClickListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnAssuredClickListener");
        }
    }

    private boolean isChangingPrizeText = false;


    private FragmentCreateBinding binding;
    private String  isFirstTime = "0";

    private static final int PICK_IMAGE_REQUEST = 1001;

    private String imageBase64 = null;
    private String imageFileName = null;
    private String imgExtension = null;

    private String userNameQr;

    private ActivityResultLauncher<String[]> pickPdfLauncher;

    private String[] userLanguage = {
            "All","Hindi", "English",
            "Bengali", "Tamil",
            "Telugu", "Marathi", "Gujarati",
            "Kannada", "Malayalam", "Punjabi", "Assamese", "Manipuri"
    };

    boolean[] selectedLanguages = new boolean[userLanguage.length];
    ArrayList<Integer> langList = new ArrayList<>();

    private ApiDeductTicket apiDeductTicket;

    private String[] channelCategory = {
            "Channel Type", "Youtube", "Instagram"
    };

    Animation slideDown;

    private static final String API_KEY = "AIzaSyDJ3PwTtbaqBhKONvrhdL1JW-nqWNA5nr8";


    String saveduserID;

    String pdfFileBase64, pdfFileBase642;

    String userPassword, winningNumber, channelimageLink;

    String channelIDVALUE;

    String ticketVerifyCheck="0";

    //CREATE PDF
    private ActivityResultLauncher<String> requestPermissionLauncher;
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "&*#"; // use whatever symbols you want
    // Combined pool (lowercase + digits + symbols)
    private static final String ALL = LOWER + DIGITS + SYMBOLS;

    private final SecureRandom random = new SecureRandom();

    private Long selectedDateMillis = null;
    private Integer selectedHour = null;
    private Integer selectedMinute = null;

    private int languageValue = 50;

    String finalText2;

    private TextCrawler textCrawler;

    private  String radioString = "3";

    private  String verifyPostLink="0";
    private boolean isUpdating = false;

    private  String followerGetCount="0";

    Animation zoomIn, zoomOut;
    String shopCreate,qrUPIId,isFisrtTime,prizeSplValue,userSplLimit,creatorSplValue, prizeValue,userLimit,creatorValue;

    private CodeScanner mCodeScanner;

    private static final int CAMERA_PERMISSION_CODE = 100;
    private ActivityResultLauncher<String> cameraPermissionLauncher;

    private Uri photoUri;
    private String currentPhotoPath,isFisrtTimeGet;

    private  APIProfile apiProfile;

    private  String verfiedSpecial = "0";
    private Uri createImageUri() throws IOException {
        String fileName = "selfie_" + System.currentTimeMillis();
        File storageDir = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(fileName, ".jpg", storageDir);

        currentPhotoPath = image.getAbsolutePath();

        return FileProvider.getUriForFile(
                getActivity(),
                getActivity().getPackageName() + ".fileprovider",
                image
        );
    }


    public static Fragment newInstance(String shopCreate, String qrUPIId,String isFisrtTime,String prizeSplValue,String userSplLimit,String creatorSplValue, String prizeValue,String userLimit,String creatorValue) {
//        FragmentCreateGiveaway fragment = new FragmentCreateGiveaway();
//        Bundle args = new Bundle();
//        fragment.setArguments(args);
//        return fragment;

        FragmentCreateGiveaway fragment = new FragmentCreateGiveaway();
        Bundle args = new Bundle();
        args.putString("shopCreate", shopCreate);
        args.putString("qrUPIId", qrUPIId);
        args.putString("isFisrtTime", isFisrtTime);

        args.putString("prizeSplValue", prizeSplValue);
        args.putString("userSplLimit", userSplLimit);
        args.putString("creatorSplValue", creatorSplValue);

        args.putString("prizeValue", prizeValue);
        args.putString("userLimit", userLimit);
        args.putString("creatorValue", creatorValue);

        fragment.setArguments(args);
        return fragment;
    }

    public FragmentCreateGiveaway() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentCreateBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        textCrawler = new TextCrawler();


        if(getArguments() != null){
            shopCreate = getArguments().getString("shopCreate");
            qrUPIId = getArguments().getString("qrUPIId");
            isFisrtTime = getArguments().getString("isFisrtTime");

            prizeSplValue = getArguments().getString("prizeSplValue");
            userSplLimit = getArguments().getString("userSplLimit");
            creatorSplValue = getArguments().getString("creatorSplValue");

            prizeValue = getArguments().getString("prizeValue");
            userLimit = getArguments().getString("userLimit");
            creatorValue = getArguments().getString("creatorValue");
        }

        // ********* SHARED PREFERENCE *********
        SharedPreferences sharedPref = getActivity().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");
        //savedinviteCode = sharedPref.getString("inviteCode", "");


        //CREATE PDF
        // add only if not already present
        if (Security.getProvider("SC") == null) {
            Security.addProvider(new BouncyCastleProvider());
        }

        // Setup permission launcher
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                new ActivityResultCallback<Boolean>() {
                    @Override
                    public void onActivityResult(Boolean isGranted) {
                        if (Boolean.TRUE.equals(isGranted)) {
                            createPdfFlow();
                        } else {
                            Toast.makeText(getActivity(), "Permission denied", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        cameraPermissionLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.RequestPermission(),
                        isGranted -> {

                            if (isGranted) {

                                Toast.makeText(getContext(),
                                        "Camera Permission Granted ✅",
                                        Toast.LENGTH_SHORT).show();

                                openCamera();

                            } else {

                                Toast.makeText(getContext(),
                                        "Camera Permission Denied ❌",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });


        // Take the instance of Spinner and apply OnItemSelectedListener on it

        /*ANIMATION*/
        slideDown = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_down);

        zoomIn = AnimationUtils.loadAnimation(getActivity(), R.anim.zoom_in);
        zoomOut = AnimationUtils.loadAnimation(getActivity(), R.anim.zoom_out);

        // Optional: give the zoom-in a nice overshoot/bounce feel (works for ObjectAnimator too)
        try {
            zoomIn.setInterpolator(new OvershootInterpolator());
        } catch (Exception ignored) {}


// Assume index 0 = "All"
        selectedLanguages = new boolean[userLanguage.length];

// Select all by default
        for (int i = 0; i < selectedLanguages.length; i++) {
            selectedLanguages[i] = true;
        }

// Fill langList with all indexes
        langList.clear();
        for (int i = 0; i < userLanguage.length; i++) {
            langList.add(i);
        }

        binding.languagespinner.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                showLanguageDialog();
            }
            return true; // prevents default spinner dropdown
        });

        binding.languagespinner.setAdapter(
                new ArrayAdapter<>(getActivity(),
                        android.R.layout.simple_spinner_item,
                        new String[]{"Choose audience language"})
        );

//        selectedLanguages = new boolean[userLanguage.length];
//        langList.clear();
//
//        for (int i = 0; i < userLanguage.length; i++) {
//            selectedLanguages[i] = true;   // all checked by default
//            langList.add(i);
//        }




//        binding.languagespinner.setPrompt("Choose language");
//        binding.languagespinner.setOnItemSelectedListener(this);
//
//        // Create the instance of ArrayAdapter having the list of courses
//        ArrayAdapter<String> ad = new ArrayAdapter<>(
//                this,
//                android.R.layout.simple_spinner_item,
//                userLanguage
//        );
//
//        // Set simple layout resource file for each item of spinner
//        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//
//        // Set the ArrayAdapter (ad) data on the Spinner which binds data to spinner
//        binding.languagespinner.setAdapter(ad);


        binding.editDate.setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker =
                    MaterialDatePicker.Builder.datePicker()
                            .setTitleText("Select Date")
                            .build();

            datePicker.show(getActivity().getSupportFragmentManager(), "DATE_PICKER");
            // save selected date

            datePicker.addOnPositiveButtonClickListener(selection -> {
                selectedDateMillis = selection;
                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(selection);

                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                binding.editDate.setText(sdf.format(calendar.getTime()));

                validateDateTimeIfReady();

            });
        });





        binding.editTime.setOnClickListener(v -> {

            MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                    .setTitleText("Select Time")
                    .setTimeFormat(TimeFormat.CLOCK_24H) // or TimeFormat.CLOCK_24H
                    .build();

            timePicker.show(getActivity().getSupportFragmentManager(), "TIME_PICKER");

            timePicker.addOnPositiveButtonClickListener(dialog -> {

                int hour = timePicker.getHour();
                int minute = timePicker.getMinute();

                selectedHour = timePicker.getHour();
                selectedMinute = timePicker.getMinute();

                // Convert to desired format
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.HOUR_OF_DAY, hour);
                calendar.set(Calendar.MINUTE, minute);

                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
                binding.editTime.setText(sdf.format(calendar.getTime()));


                validateDateTimeIfReady();

            });
        });


        binding.editName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputName.setError(null);
                binding.textInputName.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.editDate.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputDate.setError(null);
                binding.textInputDate.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.editTime.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputTime.setError(null);
                binding.textInputTime.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.editPrize.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String prizeValue = binding.editPrize.getText().toString().trim();
                if (isChangingPrizeText) return;   // prevent recursion

                binding.textInputPrize.setError(null);
                binding.textInputPrize.setErrorEnabled(false);

                if (TextUtils.isEmpty(radioString)) {
                    showErrorMessage("Choose Giveaway Type");

                    isChangingPrizeText = true;
                    binding.editPrize.setText("");   // now safe
                    isChangingPrizeText = false;

                }else{

                    if (TextUtils.isEmpty(prizeValue)) {

                    }else if (Long.parseLong(prizeValue) == 0) {
                        showErrorMessage("Prize value cannot be zero");

                        isChangingPrizeText = true;
                        binding.editPrize.setText("");   // now safe
                        isChangingPrizeText = false;
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

                String text = s.toString().trim();



                if (text.isEmpty()) {
                    // binding.textInputTitle.setError("Field cannot be empty");
                    return;
                }else{

                    if (TextUtils.isEmpty(radioString)) {
                        showErrorMessage("Choose Giveaway Type");
                    }
                    else if(radioString.equals("1")){
                        APIProfile apiProfile = new APIProfile();
                        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {
                            @Override
                            public void onSuccess(String userName, String userEmail, String specialBuy, String testValue, String availbalance,String claimStatus, String ticketBalance, String  transferPercentage) {

                                // Convert to numeric safely
                                try {
                                    double available = Double.parseDouble(availbalance);
                                    double entered = s.toString().isEmpty() ? 0 : Double.parseDouble(s.toString());

                                    if (entered > available) {
                                        binding.editPrize.setError("Enter value below your available balance: ₹"+availbalance);
                                        // binding.editPrize.setErrorEnabled(true);
                                        // callEditClear();
                                        binding.editPrize.setText("");
                                    }

                                } catch (NumberFormatException e) {
                                    binding.textInputPrize.setError("Invalid number format");
                                    binding.textInputPrize.setErrorEnabled(true);


                                }

                            }

                            @Override
                            public void onError(String errorCode) {
                                // Handle error

                            }
                        });
                    } else if(radioString.equals("2")){


                        try {
                            double available = Double.parseDouble(followerGetCount);
                            double entered = s.toString().isEmpty() ? 0 : Double.parseDouble(s.toString());

                            if (entered > available) {
                                binding.editPrize.setError("Enter value below your available balance: ₹"+followerGetCount);
                                // binding.editPrize.setErrorEnabled(true);
                                // callEditClear();
                                binding.editPrize.setText("");
                                binding.editTitle.setText("");


                            }else{


                                if(binding.editTitle.getText().toString().isEmpty()){

                                }else{

                                    double titleValue = Double.parseDouble(binding.editTitle.getText().toString());
                                    double prizeValue = Double.parseDouble(binding.editPrize.getText().toString());

                                    if(titleValue > prizeValue){
                                        binding.editTitle.setError("Enter value below your available balance: ₹"+binding.editPrize.getText().toString());
                                        binding.editTitle.setText("");
                                    }
                                }



                            }

                        } catch (NumberFormatException e) {
                            binding.textInputPrize.setError("Invalid number format");
                            binding.textInputPrize.setErrorEnabled(true);


                        }


                    }

                }




            }

        });





        binding.editTitle.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputTitle.setError(null);
                binding.textInputTitle.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {

                int length = s.length();
                String text = s.toString().trim();



                if (text.isEmpty()) {
                    // binding.textInputTitle.setError("Field cannot be empty");
                    return;
                }else{

//                    if(binding.editPrize.getText().toString().isEmpty()){
//
//                        binding.editTitle.setText("");
//                        showErrorMessage("Enter Follower Request");
//                    }else{



                    if(radioString.equals("2")){

                        if(binding.editPrize.getText().toString().isEmpty()){
                            binding.editTitle.setText("");
                            binding.editPrize.setError("Follower Request");
                            //  showErrorMessage("");
                        }else{


                            int length2 = Integer.parseInt(text);
                            int prizeValue = Integer.parseInt(binding.editPrize.getText().toString());

                            if (length == 0) {
                                binding.editTitle.setError(null); // Clear error
                            } else if (length2>prizeValue) {
                                binding.editTitle.setError("Prize value below "+ binding.editPrize.getText().toString());
                                binding.editTitle.setText("");

                            } else {
                                binding.editTitle.setError(null); // Clear error
                            }



                        }



                    }else{

                        if (length == 0) {
                            binding.editTitle.setError(null); // Clear error
                        } else if (length < 8 || length > 20) {
                            binding.editTitle.setError("Prize detail min 8 to 20");
                        } else {
                            binding.editTitle.setError(null); // Clear error
                        }

                    }



                }




            }
        });


        binding.qrClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(radioString.equals("3") || radioString.equals("4")){

                    hideKeyboard();

                    if (ContextCompat.checkSelfPermission(requireContext(),
                            Manifest.permission.CAMERA)
                            == PackageManager.PERMISSION_GRANTED) {

                        openCamera();

                    } else {

                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
                    }
                }else{
                    // Toast.makeText(getActivity(),"2",Toast.LENGTH_SHORT).show();
                }
            }
        });


        binding.editChannellink.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputChannelLink.setError(null);
                binding.textInputChannelLink.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {


                if (isUpdating) return;
                isUpdating = true;

                String input = s.toString();

                if (!input.isEmpty() && input.contains("instagram.com")) {

                    // Add '?' only if it does not already end with '?'
                    if (!input.endsWith("?")) {
                        input = input + "?";
                    }

                    // Set back to EditText if needed
                    binding.editChannellink.setText(input);
                }


                int q = input.indexOf('?');
                if (q != -1) {
                    String trimmed = input.substring(0, q); // keep everything before '?'
                    // Only update if different (avoids needless setText)
                    if (!trimmed.equals(input)) {
                        binding.editChannellink.setText(trimmed);
                        // move cursor to end
                        binding.editChannellink.setSelection(trimmed.length());

                        int selectedId = binding.idRadioGroup.getCheckedRadioButtonId();

//                        if (selectedId == -1) {
//
//                            binding.editChannellink.setError("Choose Giveaway Type");
//                            binding.editChannellink.setText("");
//                        }else{

                            String getValue = radioString;

                            if(getValue.equals("2")){
                                // startPreview();
                            }else{

                                startPreview();
                            }


//                            if(getValue.equals("1")){
//                                startPreview();
//                            }
//                            else if(getValue.equals("0")){
//                                startPreviewDirect();
//                            }

                       // }

                    }
                }
                else{


                }
                isUpdating = false;


            }
        });


        binding.channelType.setPrompt("Channel Type");
        binding.channelType.setOnItemSelectedListener(this);


        ArrayAdapter<String> channelAdapter = new ArrayAdapter<>(
                getActivity(),
                android.R.layout.simple_spinner_item,
                channelCategory
        );

        channelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.channelType.setAdapter(channelAdapter);


        pickPdfLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        handlePdfUri(uri);
                    }
                }
        );

        binding.btnAddpdf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {




                String name = binding.editName.getText().toString().trim();
                String date = binding.editDate.getText().toString().trim();
                String time = binding.editTime.getText().toString().trim();

                if (name.isEmpty() || date.isEmpty() || time.isEmpty()) {
                    binding.progressPdf.setVisibility(View.GONE);
                    binding.btnAddpdf.setVisibility(View.VISIBLE);
                    showErrorMessage("Complete all details to generate PDF");

                }else{

                    binding.btnAddpdf.setVisibility(View.GONE);


                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        createPdfFlow();
                    } else {
                        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
                                != PackageManager.PERMISSION_GRANTED) {
                            if (shouldShowRequestPermissionRationale(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                                Toast.makeText(getActivity(), "Storage permission is required to save the PDF", Toast.LENGTH_LONG).show();
                            }
                            requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                        } else {
                            createPdfFlow();
                        }
                    }
                }

                binding.progressPdf.setVisibility(View.VISIBLE);



            }
        });

        binding.btnImgupload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {



                hideKeyboard();


                String name = binding.editName.getText().toString().trim();
                String date = binding.editDate.getText().toString().trim();
                String time = binding.editTime.getText().toString().trim();
                String location = binding.editLocation.getText().toString().trim();

                if (name.isEmpty() || date.isEmpty() || time.isEmpty() || location.isEmpty()) {
                    binding.progressPdf.setVisibility(View.GONE);
                    binding.btnImgupload.setVisibility(View.VISIBLE);
                    showErrorMessage("Complete all details upload image");

                }else{

                    binding.btnImgupload.setVisibility(View.GONE);

                    openImagePicker();
                }

                binding.progressimg.setVisibility(View.VISIBLE);
            }






        });




        binding.btnPostverify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.progressLink.setVisibility(View.VISIBLE);
                binding.btnPostverify.setVisibility(View.GONE);
                shareVideoToInstagram(requireContext());
                //startPostPreview(binding.editPostverify.getText().toString());

//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        try {
//                            Bitmap bitmap = BitmapFactory.decodeResource(
//                                    requireContext().getResources(),
//                                    R.drawable.giveawayshare
//                            );
//
//                            File cachePath = new File(requireContext().getCacheDir(), "images");
//                            if (!cachePath.exists()) {
//                                cachePath.mkdirs();
//                            }
//
//                            File file = new File(cachePath, "shared_image.png");
//
//                            try (FileOutputStream stream = new FileOutputStream(file)) {
//                                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
//                            }
//
//                            Uri contentUri = FileProvider.getUriForFile(
//                                    requireContext(),
//                                    requireContext().getPackageName() + ".fileprovider",
//                                    file
//                            );
//
//                            SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
//                            SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
//                            editorLinkSave.putString("saved", "1");
//                            editorLinkSave.apply();
//
//                            Intent intent = new Intent(Intent.ACTION_SEND);
//                            intent.setType("image/*");
//
//                            // ✅ Instagram package
//                            intent.setPackage("com.instagram.android");
//
//                            intent.putExtra(Intent.EXTRA_STREAM, contentUri);
//                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//
//                            startActivity(intent);
//
//                        } catch (ActivityNotFoundException e) {
//                            SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
//                            SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
//                            editorLinkSave.putString("saved", "0");
//                            editorLinkSave.apply();
//
//
//
//                            Toast.makeText(requireContext(),
//                                    "Instagram app is not installed",
//                                    Toast.LENGTH_SHORT).show();
//                            binding.progressLink.setVisibility(View.GONE);
//                            binding.btnPostverify.setVisibility(View.VISIBLE);
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//                }, 500);





            }
        });

        binding.alertSuGiv.alertSuccgivOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


//                Intent intent = new Intent(getActivity(), MainActivity.class);
//                startActivity(intent);
//                getActivity().finish();

                ((CreateGiveawayActivity) requireActivity()).switchToTab2();
                binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.GONE);

            }
        });


        binding.btnCreategiveawy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if(radioString.equals("3")){

                    userNameQr = binding.editName.getText().toString().trim().toUpperCase();

//                    if (!userNameQr.isEmpty()) {
//                        userNameQr = userNameQr.substring(0, 1).toUpperCase() + userNameQr.substring(1).toLowerCase();
//                    }

                    String channelLink = binding.editChannellink.getText().toString();
                    String pdfName = binding.pdfName.getText().toString();
                    String imageName = binding.uploadImage.getText().toString();
                    String location = binding.editLocation.getText().toString();
                    int selectedId = binding.idRadioGroup.getCheckedRadioButtonId();
                    String prizeAmount;
                    String qrUserLimit,qrCreatorWinning;





//                    if (selectedId == -1) {
//                        showErrorMessage("Choose Giveaway Type");
//                    }else{

                        if (userNameQr.isEmpty()) {
                            binding.textInputName.setError("Shop name is required");
                            binding.textInputName.requestFocus();

                        }else if (channelLink.isEmpty()) {
                            binding.textInputChannelLink.setError("UPI ID is required");
                            binding.textInputChannelLink.requestFocus();

                        }else if (location.isEmpty()) {
                            binding.textInputLocation.setError("Location is required");
                            binding.textInputLocation.requestFocus();

                        }else if (imageName.isEmpty()) {

                            showErrorMessage("Please upload image");
                            binding.progressimg.setVisibility(View.GONE);
                            binding.btnImgupload.setVisibility(View.VISIBLE);

                        }else if (pdfName.isEmpty()) {

                            showErrorMessage("Please generate PDF");

                        }else if(!binding.checkboxRegular.isChecked() && !binding.checkboxSpecial.isChecked()){
                            final Animation zoomIn = AnimationUtils.loadAnimation(getActivity(), R.anim.zoom_in);
                            final Animation zoomOut = AnimationUtils.loadAnimation(getActivity(), R.anim.zoom_out);

                            // Optional: give the zoom-in a nice overshoot/bounce feel (works for ObjectAnimator too)
                            try {
                                zoomIn.setInterpolator(new OvershootInterpolator());
                            } catch (Exception ignored) {}

                            binding.regularCreator.startAnimation(zoomIn);
                            binding.specialCreator.startAnimation(zoomIn);

                            zoomIn.setAnimationListener(new Animation.AnimationListener() {
                                boolean outStarted = false;

                                @Override
                                public void onAnimationStart(Animation animation) { }

                                @Override
                                public void onAnimationEnd(Animation animation) {
                                    // Prevents double-calls (safety)
                                    if (!outStarted) {
                                        outStarted = true;
                                        binding.regularCreator.startAnimation(zoomOut);
                                        binding.specialCreator.startAnimation(zoomOut);

                                    }
                                }

                                @Override
                                public void onAnimationRepeat(Animation animation) { }
                            });



                        }else{

                            if(isFisrtTimeGet.equals("1")){
                                prizeAmount = binding.qrPrizevalueSpcl.getText().toString().replace("₹", "").trim();
                                qrUserLimit = binding.qrUserlimitSpcl.getText().toString().replace("₹", "").trim();
                                qrCreatorWinning = binding.qrCreatorwinningSpcl.getText().toString().replace("₹", "").trim();

                            }else{
                                prizeAmount = binding.qrPrizevalue.getText().toString().replace("₹", "").trim();
                                qrUserLimit = binding.qrUserlimit.getText().toString().replace("₹", "").trim();
                                qrCreatorWinning = binding.qrCreatorwinning.getText().toString().replace("₹", "").trim();

                            }


                            new AlertDialog.Builder(getContext())
                                    .setTitle("Confirm")
                                    .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                    .setPositiveButton("Create Now", (dialog, which) -> {


                                        binding.layoutLoading.setVisibility(View.VISIBLE);

                                        APICreateGiveawaySpecial callSignupBlockApi = new APICreateGiveawaySpecial();
                                        callSignupBlockApi.getCreateGiveaway(saveduserID, userNameQr, "20-04-2027" + " " + "22:00", "0,1,2,3,4,5,6,7,8,9,10,11", qrUserLimit, "1", channelLink, winningNumber, userPassword, pdfFileBase64, verfiedSpecial, "₹"+prizeAmount, binding.editPostverify.getText().toString(), "",channelimageLink,"18",isFirstTime,"1",qrUserLimit,qrCreatorWinning,imageBase64,"png", new APICreateGiveawaySpecial.AuthResponseCallback() {

                                            @Override
                                            public void onResponse(String responseCode) {

                                                binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
                                                binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                binding.alertSuGiv.givwaytypetitle.setText("Share this link or QR code with your friends to help complete the giveaway and earn your creator reward.");
                                                binding.alertSuGiv.givwaytypeNote.setVisibility(View.GONE);
                                                binding.alertSuGiv.givwaytypeheading.setText("Giveaway Created Successfully!");
                                                binding.alertSuGiv.givwaytypebtn.setText("Okay");
                                                binding.editLocation.setText("");
                                                binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.succ_giveaway);
                                                binding.layoutLoading.setVisibility(View.GONE);

                                                if("1".equals(ticketVerifyCheck)){
                                                    apiDeductTicket = new ApiDeductTicket();
                                                    apiDeductTicket.getDeductResponse(saveduserID, "2",new ApiDeductTicket.AuthResponseCallback() {

                                                        @Override
                                                        public void onSuccess(String responseCode) {
                                                            String Check = "1";
                                                        }

                                                        @Override
                                                        public void onError(String responseCode, String message) {
                                                            String Check = "0";
                                                        }
                                                    });

                                                }

                                            }

                                            @Override
                                            public void onError(String responseCode) {

                                                binding.layoutLoading.setVisibility(View.GONE);
                                                if(responseCode.equals("You have already created a giveaway")){

                                                    binding.progressLoading.setVisibility(View.GONE);
                                                    binding.btnCreategiveawy.setVisibility(View.VISIBLE);

                                                    showErrorMessage("Only one giveaway can be live at the same time, you can create other giveaway once this completed");
                                                    binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                }else{

                                                    binding.progressLoading.setVisibility(View.GONE);
                                                    binding.btnCreategiveawy.setVisibility(View.VISIBLE);

                                                    showErrorMessage(getString(R.string.error_api));
                                                    binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                                                }

                                            }

                                        });

                                        dialog.dismiss();
                                    })
                                    .setNegativeButton("Cancel", (dialog, which) -> {
                                        // Cancel clicked
                                        dialog.dismiss();
                                    })
                                    .show();

                        }
                   // }


                }else if(radioString.equals("4")){

                    userNameQr = binding.editName.getText().toString().trim().toUpperCase();

//                    if (!userNameQr.isEmpty()) {
//                        userNameQr = userNameQr.substring(0, 1).toUpperCase() + userNameQr.substring(1).toLowerCase();
//                    }

                    String channelLink = binding.editChannellink.getText().toString();
                    String pdfName = binding.pdfName.getText().toString();
                    String imageName = binding.uploadImage.getText().toString();
                    String location = binding.editLocation.getText().toString();
                    int selectedId = binding.idRadioGroup.getCheckedRadioButtonId();
                    String prizeAmount;
                    String qrUserLimit,qrCreatorWinning;





//                    if (selectedId == -1) {
//                        showErrorMessage("Choose Giveaway Type");
//                    }else{

                        if (userNameQr.isEmpty()) {
                            binding.textInputName.setError("Channel name is required");
                            binding.textInputName.requestFocus();

                        }else if (channelLink.isEmpty()) {
                            binding.textInputChannelLink.setError("UPI ID is required");
                            binding.textInputChannelLink.requestFocus();

                        }else if (location.isEmpty()) {
                            binding.textInputLocation.setError("Location is required");
                            binding.textInputLocation.requestFocus();

                        }else if (imageName.isEmpty()) {

                            showErrorMessage("Please upload image");
                            binding.progressimg.setVisibility(View.GONE);
                            binding.btnImgupload.setVisibility(View.VISIBLE);

                        }else if (pdfName.isEmpty()) {

                            showErrorMessage("Please generate PDF");

                        }else{


                            if(isFisrtTimeGet.equals("1")){
                                prizeAmount = binding.qrPrizevalueSpcl.getText().toString().replace("₹", "").trim();
                                qrUserLimit = binding.qrUserlimitSpcl.getText().toString().replace("₹", "").trim();
                                qrCreatorWinning = binding.qrCreatorwinningSpcl.getText().toString().replace("₹", "").trim();

                            }else{
                                prizeAmount = binding.qrPrizevalue.getText().toString().replace("₹", "").trim();
                                qrUserLimit = binding.qrUserlimit.getText().toString().replace("₹", "").trim();
                                qrCreatorWinning = binding.qrCreatorwinning.getText().toString().replace("₹", "").trim();

                            }

                            new AlertDialog.Builder(getContext())
                                    .setTitle("Confirm")
                                    .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                    .setPositiveButton("Create Now", (dialog, which) -> {


                                        binding.layoutLoading.setVisibility(View.VISIBLE);

                                        APICreateGiveawaySpecial callSignupBlockApi = new APICreateGiveawaySpecial();
                                        callSignupBlockApi.getCreateGiveaway(saveduserID, userNameQr, "20-04-2027" + " " + "22:00", "0,1,2,3,4,5,6,7,8,9,10,11", qrUserLimit, "1", channelLink, winningNumber, userPassword, pdfFileBase64, "0", "₹"+prizeAmount, binding.editPostverify.getText().toString(), "",channelimageLink,"17",isFirstTime,"1",qrUserLimit,qrCreatorWinning,imageBase64,"png", new APICreateGiveawaySpecial.AuthResponseCallback() {

                                            @Override
                                            public void onResponse(String responseCode) {

                                                binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
                                                binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                binding.alertSuGiv.givwaytypetitle.setText("Share this link or QR code with your friends to help complete the giveaway and earn your creator reward.");
                                                binding.alertSuGiv.givwaytypeNote.setVisibility(View.GONE);
                                                binding.alertSuGiv.givwaytypeheading.setText("Giveaway Created Successfully!");
                                                binding.alertSuGiv.givwaytypebtn.setText("Okay");
                                                binding.editLocation.setText("");
                                                binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.succ_giveaway);
                                                binding.layoutLoading.setVisibility(View.GONE);

                                                if("1".equals(ticketVerifyCheck)){
                                                    apiDeductTicket = new ApiDeductTicket();
                                                    apiDeductTicket.getDeductResponse(saveduserID, "2",new ApiDeductTicket.AuthResponseCallback() {

                                                        @Override
                                                        public void onSuccess(String responseCode) {
                                                            String Check = "1";
                                                        }

                                                        @Override
                                                        public void onError(String responseCode, String message) {
                                                            String Check = "0";
                                                        }
                                                    });

                                                }

                                            }

                                            @Override
                                            public void onError(String responseCode) {

                                                binding.layoutLoading.setVisibility(View.GONE);
                                                if(responseCode.equals("You have already created a giveaway")){

                                                    binding.progressLoading.setVisibility(View.GONE);
                                                    binding.btnCreategiveawy.setVisibility(View.VISIBLE);

                                                    showErrorMessage("Only one giveaway can be live at the same time, you can create other giveaway once this completed");
                                                    binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                }else{

                                                    binding.progressLoading.setVisibility(View.GONE);
                                                    binding.btnCreategiveawy.setVisibility(View.VISIBLE);

                                                    showErrorMessage(getString(R.string.error_api));
                                                    binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                                                }

                                            }

                                        });

                                        dialog.dismiss();
                                    })
                                    .setNegativeButton("Cancel", (dialog, which) -> {
                                        // Cancel clicked
                                        dialog.dismiss();
                                    })
                                    .show();

                        }
                   // }


                }else{

                    String userName = binding.editName.getText().toString();
                    String endDate = binding.editDate.getText().toString();
                    String endTime = binding.editTime.getText().toString();
                    String prizeAmount = binding.editPrize.getText().toString();
                    //String value = binding.languagespinner.getSelectedItem().toString();
                    int languageSpinner = languageValue;
                    int channelType = binding.channelType.getSelectedItemPosition();
                    String prizeTitle = binding.editTitle.getText().toString().trim();
                    String channelLink = binding.editChannellink.getText().toString();

                    String pdfName = binding.pdfName.getText().toString();
                    String imageName = binding.uploadImage.getText().toString();
                    String pdfFile = pdfFileBase64;
                    String postVerify = binding.editPostverify.getText().toString();

                    int selectedId = binding.idRadioGroup.getCheckedRadioButtonId();


//                    if (selectedId == -1) {
//
//                        showErrorMessage("Choose Giveaway Type");
//
//
//                    }else{
                        String getValue = radioString;

                        if (getValue.equals("0")) {

                            SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                            String linkSavedValue = sharedLinkSave.getString("saved", "");
                            //UN-VERIFIED

                            if (channelType == 0) {
                                showErrorMessage("Please select a channel type");
                                // Toast.makeText(getApplicationContext(), "Please select a channel type", Toast.LENGTH_SHORT).show();
                            }

                            else if (userName.isEmpty()) {
                                binding.textInputName.setError("Channel name is required");
                                binding.textInputName.requestFocus();

                            } else if (endDate.isEmpty()) {
                                binding.textInputDate.setError("EndDate is required");
                                binding.textInputDate.requestFocus();
                            } else if (endTime.isEmpty()) {
                                binding.textInputTime.setError("EndTime is required");
                                binding.textInputTime.requestFocus();
                            }else if (prizeAmount.isEmpty()) {
                                binding.textInputPrize.setError("Prize value is required");
                                binding.textInputPrize.requestFocus();
//                        } else if (prizeTitle.length() < 8 || prizeTitle.length() > 20) {
//                            binding.textInputTitle.setError("Prize Name min 8 to 20");
//                            binding.textInputTitle.requestFocus();

                            } else if (languageSpinner == 50) {
                                showErrorMessage("Please select a language");
                                // Toast.makeText(getApplicationContext(), "Please select a language", Toast.LENGTH_SHORT).show();
                            }  else if (channelLink.isEmpty()) {
                                binding.textInputChannelLink.setError("Channel link is required");
                                binding.textInputChannelLink.requestFocus();

                            } else if (pdfName.isEmpty()) {

                                showErrorMessage("Please generate PDF");

                            }else if (linkSavedValue.equals("")|| linkSavedValue.equals("0")) {
                                showErrorMessage("Share post to verify");

                                binding.btnPostverify.startAnimation(zoomIn);
                                binding.shrImg.startAnimation(zoomIn);
                                zoomIn.setAnimationListener(new Animation.AnimationListener() {
                                    boolean outStarted = false;

                                    @Override
                                    public void onAnimationStart(Animation animation) { }

                                    @Override
                                    public void onAnimationEnd(Animation animation) {
                                        // Prevents double-calls (safety)
                                        if (!outStarted) {
                                            outStarted = true;
                                            binding.btnPostverify.startAnimation(zoomOut);
                                            binding.shrImg.startAnimation(zoomOut);

                                        }
                                    }

                                    @Override
                                    public void onAnimationRepeat(Animation animation) { }
                                });

                            }else {

                                new AlertDialog.Builder(getContext())
                                        .setTitle("Confirm")
                                        .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                        .setPositiveButton("Create Now", (dialog, which) -> {


                                            APICreateGiveaway callSignupBlockApi = new APICreateGiveaway();
                                            callSignupBlockApi.getCreateGiveaway(saveduserID, userName, binding.editDate.getText().toString() + " " + binding.editTime.getText().toString(), finalText2, prizeAmount, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, radioString, "₹"+prizeAmount, binding.editPostverify.getText().toString(), "",channelimageLink,isFirstTime, new APICreateGiveaway.AuthResponseCallback() {

                                                @Override
                                                public void onResponse(String responseCode) {

                                                    binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
                                                    binding.alertSuGiv.givwaytypetitle.setText("You must create a Reel/Short/Post about this giveaway within \uD83D\uDD50 1 hour. Otherwise, your submission will be deleted.");
                                                    binding.alertSuGiv.givwaytypeNote.setVisibility(View.VISIBLE);
                                                    binding.alertSuGiv.givwaytypeheading.setText("Giveaway Submitted");
                                                    binding.alertSuGiv.givwaytypebtn.setText("I understand");

                                                    binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                    binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.sand_clock);





                                                }

                                                @Override
                                                public void onError(String responseCode) {

                                                    if(responseCode.equals("You have already created a giveaway")){

                                                        binding.progressLoading.setVisibility(View.GONE);
                                                        binding.btnCreategiveawy.setVisibility(View.VISIBLE);

                                                        showErrorMessage("Only one giveaway can be live at the same time, you can create other giveaway once this completed");
                                                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                    }else{

                                                        binding.progressLoading.setVisibility(View.GONE);
                                                        binding.btnCreategiveawy.setVisibility(View.VISIBLE);

                                                        showErrorMessage(getString(R.string.error_api));
                                                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                                                    }


                                                }

                                            });


                                            dialog.dismiss();
                                        })
                                        .setNegativeButton("Cancel", (dialog, which) -> {
                                            // Cancel clicked
                                            dialog.dismiss();
                                        })
                                        .show();


//                            if ( binding.signupAgeverifyCheckbox.isChecked()) {
//
//
//
//
//                            }else{
//                                showErrorMessage("Click On I Understand");
//                                binding.checkboxholder.startAnimation(zoomIn);
//
//                                // When zoom-in ends, start zoom-out automatically
//                                zoomIn.setAnimationListener(new Animation.AnimationListener() {
//                                    boolean outStarted = false;
//
//                                    @Override
//                                    public void onAnimationStart(Animation animation) { }
//
//                                    @Override
//                                    public void onAnimationEnd(Animation animation) {
//                                        // Prevents double-calls (safety)
//                                        if (!outStarted) {
//                                            outStarted = true;
//                                            binding.checkboxholder.startAnimation(zoomOut);
//
//                                        }
//                                    }
//
//                                    @Override
//                                    public void onAnimationRepeat(Animation animation) { }
//                                });
//
//                            }










//                            if(postVerify.isEmpty()){
//
//                            showErrorMessage("Please Verify Shared Post");
//
//
//                           }else if(verifyPostLink.equals("1")){
//
//
//
//                            }else{
//                                showErrorMessage("Please Verify Shared Post");
//
//                            }

                            }




                        }

                        else if (getValue.equals("2")) {
                            SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                            String linkSavedValue = sharedLinkSave.getString("saved", "");

                            //2X FOLLOWERS

                            if (channelType == 0) {
                                showErrorMessage("Please select a channel type");
                                // Toast.makeText(getApplicationContext(), "Please select a channel type", Toast.LENGTH_SHORT).show();
                            }

                            else if (userName.isEmpty()) {
                                binding.textInputName.setError("Channel name is required");
                                binding.textInputName.requestFocus();

                            } else if (endDate.isEmpty()) {
                                binding.textInputDate.setError("EndDate is required");
                                binding.textInputDate.requestFocus();
                            } else if (endTime.isEmpty()) {
                                binding.textInputTime.setError("EndTime is required");
                                binding.textInputTime.requestFocus();

                            }else if (prizeAmount.isEmpty()) {

                                binding.textInputPrize.setError("Followers Required ("+followerGetCount+")");
                                binding.textInputPrize.requestFocus();

                            } else if (prizeTitle.isEmpty()) {
                                binding.textInputTitle.setError("Prize value below "+followerGetCount);
                                binding.textInputTitle.requestFocus();
                            }

                            else if (languageSpinner == 50) {
                                showErrorMessage("Please select a language");
                                // Toast.makeText(getApplicationContext(), "Please select a language", Toast.LENGTH_SHORT).show();
                            } else if (channelLink.isEmpty()) {
                                binding.textInputChannelLink.setError("Channel link is required");
                                binding.textInputChannelLink.requestFocus();
//
//                        } else if (channelLink.isEmpty()) {
//                            binding.textInputChannelLink.setError("Verify post link");
//                            binding.textInputChannelLink.requestFocus();
                            }  else if (pdfName.isEmpty()) {

                                showErrorMessage("Please generate PDF");

                            }else if (linkSavedValue.equals("") || linkSavedValue.equals("0")) {
                                showErrorMessage("Share post to verify");

                                binding.btnPostverify.startAnimation(zoomIn);
                                binding.shrImg.startAnimation(zoomIn);
                                zoomIn.setAnimationListener(new Animation.AnimationListener() {
                                    boolean outStarted = false;

                                    @Override
                                    public void onAnimationStart(Animation animation) {
                                    }

                                    @Override
                                    public void onAnimationEnd(Animation animation) {
                                        // Prevents double-calls (safety)
                                        if (!outStarted) {
                                            outStarted = true;
                                            binding.btnPostverify.startAnimation(zoomOut);
                                            binding.shrImg.startAnimation(zoomOut);

                                        }
                                    }

                                    @Override
                                    public void onAnimationRepeat(Animation animation) {
                                    }
                                });


                            }else {

                                new AlertDialog.Builder(getContext())
                                        .setTitle("Confirm")
                                        .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                        .setPositiveButton("Create Now", (dialog, which) -> {

                                            NumberFormat formatter = NumberFormat.getInstance(new Locale("en", "IN"));
                                            String formattedTitle = formatter.format(Long.parseLong(prizeTitle));

                                            APICreateGiveawayType callSignupBlockApi = new APICreateGiveawayType();
                                            callSignupBlockApi.getCreateGiveaway(saveduserID, userName, "13-04-2026" + " " + "22:00", finalText2, prizeAmount, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, radioString, "₹"+prizeAmount, binding.editPostverify.getText().toString(), "",channelimageLink,"16",isFirstTime, new APICreateGiveawayType.AuthResponseCallback() {

                                                @Override
                                                public void onResponse(String responseCode) {

                                                    binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
                                                    binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                    binding.alertSuGiv.givwaytypetitle.setText("You must create a Reel/Short/Post about this giveaway within \uD83D\uDD50 1 hour. Otherwise, your submission will be deleted.");
                                                    binding.alertSuGiv.givwaytypeNote.setVisibility(View.VISIBLE);
                                                    binding.alertSuGiv.givwaytypeheading.setText("Giveaway Submitted");
                                                    binding.alertSuGiv.givwaytypebtn.setText("I understand");

                                                    binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.sand_clock);

                                                }

                                                @Override
                                                public void onError(String responseCode) {

                                                    if(responseCode.equals("You have already created a giveaway")){

                                                        binding.progressLoading.setVisibility(View.GONE);
                                                        binding.btnCreategiveawy.setVisibility(View.VISIBLE);

                                                        showErrorMessage("Only one giveaway can be live at the same time, you can create other giveaway once this completed");
                                                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                    }else{

                                                        binding.progressLoading.setVisibility(View.GONE);
                                                        binding.btnCreategiveawy.setVisibility(View.VISIBLE);

                                                        showErrorMessage(getString(R.string.error_api));
                                                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                                                    }

                                                }

                                            });

                                            dialog.dismiss();
                                        })
                                        .setNegativeButton("Cancel", (dialog, which) -> {
                                            // Cancel clicked
                                            dialog.dismiss();
                                        })
                                        .show();



//                            if ( binding.signupAgeverifyCheckbox.isChecked()) {
//
//
//                            }else{
//
//                                showErrorMessage("Click On I Understand");
//                                binding.checkboxholder.startAnimation(zoomIn);
//
//                                // When zoom-in ends, start zoom-out automatically
//                                zoomIn.setAnimationListener(new Animation.AnimationListener() {
//                                    boolean outStarted = false;
//
//                                    @Override
//                                    public void onAnimationStart(Animation animation) { }
//
//                                    @Override
//                                    public void onAnimationEnd(Animation animation) {
//                                        // Prevents double-calls (safety)
//                                        if (!outStarted) {
//                                            outStarted = true;
//                                            binding.checkboxholder.startAnimation(zoomOut);
//
//                                        }
//                                    }
//
//                                    @Override
//                                    public void onAnimationRepeat(Animation animation) { }
//                                });
//
//                            }






//                            if(postVerify.isEmpty()){
//
//                                showErrorMessage("Please Verify Shared Post");
//
//
//                            }else if(verifyPostLink.equals("2")){
//
//
//
//
//
//
//
//                            }else{
//                                showErrorMessage("Please Verify Shared Post");
//
//                            }

                            }




                        }
                        else{


                            //VERIFIED

                            if (channelType == 0) {
                                showErrorMessage("Please select a channel type");
                                // Toast.makeText(getApplicationContext(), "Please select a channel type", Toast.LENGTH_SHORT).show();
                            }

                            else if (userName.isEmpty()) {
                                binding.textInputName.setError("Channel name is required");
                                binding.textInputName.requestFocus();

                            } else if (endDate.isEmpty()) {
                                binding.textInputDate.setError("EndDate is required");
                                binding.textInputDate.requestFocus();
                            } else if (endTime.isEmpty()) {
                                binding.textInputTime.setError("EndTime is required");
                                binding.textInputTime.requestFocus();
                            } else if (prizeAmount.isEmpty()) {
                                binding.textInputPrize.setError("Prize value is required");
                                binding.textInputPrize.requestFocus();
                            } else if (languageSpinner == 50) {
                                showErrorMessage("Please select a language");
                                // Toast.makeText(getApplicationContext(), "Please select a language", Toast.LENGTH_SHORT).show();
                            } else if (channelLink.isEmpty()) {
                                binding.textInputChannelLink.setError("Channel link is required");
                                binding.textInputChannelLink.requestFocus();

                            } else if (pdfName.isEmpty()) {

                                showErrorMessage("Please generate PDF");

                            }else{

                                new AlertDialog.Builder(getContext())
                                        .setTitle("Confirm")
                                        .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                        .setPositiveButton("Create Now", (dialog, which) -> {

                                            binding.alertLink.alertVerifyLink.setVisibility(View.VISIBLE);
                                            binding.alertLink.alertVerifyLinkTxt.setText("Creating Giveaway");
                                            binding.alertLink.alertVerifyLinkDesc.setText("Please wait while we are creating your giveaway.");


                                            // OK clicked
                                            APICreateGiveaway callSignupBlockApi = new APICreateGiveaway();
                                            callSignupBlockApi.getCreateGiveaway(saveduserID, userName, binding.editDate.getText().toString() + " " + binding.editTime.getText().toString(), finalText2, prizeAmount, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, radioString, prizeAmount, "", "",channelimageLink,isFirstTime, new APICreateGiveaway.AuthResponseCallback() {

                                                @Override
                                                public void onResponse(String responseCode) {

                                                    binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
                                                    binding.alertSuGiv.givwaytypetitle.setText("Your giveaway entry has been submitted successfully! Your submission is confirmed.");
                                                    binding.alertSuGiv.givwaytypeNote.setVisibility(View.GONE);
                                                    binding.alertSuGiv.givwaytypeheading.setText("Giveaway Submitted");
                                                    binding.alertSuGiv.givwaytypebtn.setText("Okay");

                                                    binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                    binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.succ_giveaway);

                                                }

                                                @Override
                                                public void onError(String responseCode) {

                                                    if(responseCode.equals("You have already created a giveaway")){

                                                        binding.progressLoading.setVisibility(View.GONE);
                                                        binding.btnCreategiveawy.setVisibility(View.VISIBLE);

                                                        showErrorMessage("Only one giveaway can be live at the same time, you can create other giveaway once this completed");
                                                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                    }else{

                                                        binding.progressLoading.setVisibility(View.GONE);
                                                        binding.btnCreategiveawy.setVisibility(View.VISIBLE);

                                                        showErrorMessage(getString(R.string.error_api));
                                                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                                                    }

                                                }

                                            });

                                            dialog.dismiss();
                                        })
                                        .setNegativeButton("Cancel", (dialog, which) -> {
                                            // Cancel clicked
                                            dialog.dismiss();
                                        })
                                        .show();




                            }

                        }

                   // }




//                if (selectedId == -1) {
//
//                    showErrorMessage("Choose Verified are UnVerified users");
//                }
//               else  if (userName.isEmpty()) {
//                    binding.textInputName.setError("Channel name is required");
//                    binding.textInputName.requestFocus();
//
//                } else if (endDate.isEmpty()) {
//                    binding.textInputDate.setError("EndDate is required");
//                    binding.textInputDate.requestFocus();
//                } else if (endTime.isEmpty()) {
//                    binding.textInputTime.setError("EndTime is required");
//                    binding.textInputTime.requestFocus();
//                } else if (prizeAmount.isEmpty()) {
//                    binding.textInputPrize.setError("Prize amount is required");
//                    binding.textInputPrize.requestFocus();
//                } else if (languageSpinner == 50) {
//                    showErrorMessage("Please select a language");
//                    // Toast.makeText(getApplicationContext(), "Please select a language", Toast.LENGTH_SHORT).show();
//                }  else if (prizeDetail.length() < 2 || prizeDetail.length() > 15) {
//                    binding.textInputTitle.setError("Prize Name min 2 to 15");
//                    binding.textInputTitle.requestFocus();
//                } else if (channelLink.isEmpty()) {
//                    binding.textInputChannelLink.setError("Channel link is required");
//                    binding.textInputChannelLink.requestFocus();
//
//                } else if (pdfName.isEmpty()) {
//
//                    showErrorMessage("Please generate PDF");
//
//                }  else if (getValue.equals("0")) {
//
//                   if(postVerify.isEmpty()){
//
//                    showErrorMessage("Please Verify Shared Post");
//
//
//                   }else if(verifyPostLink.equals("1")){
//
//
//
//                       APICreateGiveaway callSignupBlockApi = new APICreateGiveaway();
//                       callSignupBlockApi.getCreateGiveaway(saveduserID, userName, binding.editDate.getText().toString() + " " + binding.editTime.getText().toString(), finalText2, prizeAmount, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, radioString, prizeDetail, binding.editPostverify.getText().toString(), "",channelimageLink, new APICreateGiveaway.AuthResponseCallback() {
//
//                           @Override
//                           public void onResponse(String responseCode) {
//
//                               binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
//                               binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
//
//                           }
//
//                           @Override
//                           public void onError(String responseCode) {
//                               binding.progressLoading.setVisibility(View.GONE);
//                               binding.btnCreategiveawy.setVisibility(View.VISIBLE);
//
//                               showErrorMessage(getString(R.string.error_api));
//                               binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
//
//                           }
//
//                       });
//
//
//                    }else{
//
//                       showErrorMessage("Invalid post link");
//
//
//                   }
//
//
//
//
//                } else {
//                    // All fields valid
//
//                    binding.alertLink.alertVerifyLink.setVisibility(View.VISIBLE);
//                    binding.alertLink.alertVerifyLinkTxt.setText("Uploading");
//                    binding.alertLink.alertVerifyLinkDesc.setText("Please wait while we are verifying your channel link.");
//
//
//                    APICreateGiveaway callSignupBlockApi = new APICreateGiveaway();
//                    callSignupBlockApi.getCreateGiveaway(saveduserID, userName, binding.editDate.getText().toString() + " " + binding.editTime.getText().toString(), finalText2, prizeAmount, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, radioString, prizeDetail, "", "",channelimageLink, new APICreateGiveaway.AuthResponseCallback() {
//
//                        @Override
//                        public void onResponse(String responseCode) {
//
//                            binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
//
//                            binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
//
//                        }
//
//                        @Override
//                        public void onError(String responseCode) {
//                            binding.progressLoading.setVisibility(View.GONE);
//                            binding.btnCreategiveawy.setVisibility(View.VISIBLE);
//
//                            showErrorMessage(getString(R.string.error_api));
//                            binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
//
//                        }
//
//                    });
//
//                }

                }



            }
        });





        if(shopCreate.equals("18")){

            if (qrUPIId == null || qrUPIId.trim().isEmpty()) {


            }else{
                binding.editChannellink.setText(qrUPIId);
            }

            binding.idRadioGroup.check(R.id.idBtn3X);
            binding.horizontalScrollView.post(() ->
                    binding.horizontalScrollView.fullScroll(View.FOCUS_RIGHT)
            );
            callShopBasedFun(qrUPIId);

        }else{
            binding.idRadioGroup.check(R.id.idBtnKotlinRadio);
           // callTimeBasedFun();
            callShopBasedFun(qrUPIId);
        }




        binding.filter3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.qrFirsttime.setVisibility(View.GONE);
                binding.checkboxSpecial.setChecked(false);
                binding.checkboxRegular.setChecked(false);

                binding.filter3txt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.filter3img.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter3.getBackground().setTint(Color.parseColor("#FFB300"));

                binding.filter4txt.setTextColor(Color.parseColor("#D81B60"));
                binding.filter4img.setColorFilter(Color.parseColor("#D81B60"));
                binding.filter4.getBackground().setTint(Color.parseColor("#11D81B60"));

                binding.filter2txt.setTextColor(Color.parseColor("#039BE5"));
                binding.filter2img.setColorFilter(Color.parseColor("#039BE5"));
                binding.filter2.getBackground().setTint(Color.parseColor("#11039BE5"));

                binding.filter1txt.setTextColor(Color.parseColor("#43A047"));
                binding.filter1img.setColorFilter(Color.parseColor("#43A047"));
                binding.filter1.getBackground().setTint(Color.parseColor("#1143A047"));


                //SHOP QR
                binding.showUploadImg.setVisibility(View.VISIBLE);
                binding.showUploadTxt.setVisibility(View.VISIBLE);
                binding.textInputLocation.setVisibility(View.VISIBLE);

                binding.channelTypeRel.setVisibility(View.GONE);
                binding.textInputPrize.setVisibility(View.GONE);
                binding.textInputTitle.setVisibility(View.GONE);
                binding.languagerelative.setVisibility(View.GONE);
                binding.qrScanner.setVisibility(View.VISIBLE);
                binding.qrClick.setVisibility(View.VISIBLE);

                binding.horizontalScrollView.smoothScrollBy(300, 0);

                SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
                editorLinkSave.putString("saved", "0");
                editorLinkSave.apply();

                binding.congratsLayout.setVisibility(View.GONE);

                binding.textInputName.setHint("Enter Shop Name");
                binding.textInputChannelLink.setHint("Shop UPI QR code");
                //  binding.textInputPrize.setHint("User Required");

                Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
                hideKeyboard();

                //binding.textInputTitle.setVisibility(View.VISIBLE);

                radioString = "3";

                //DUMMY
                binding.postVerifyLayout.setVisibility(View.GONE);

                //STOP
                binding.hasttagLayout.setVisibility(View.GONE);

                //     binding.alertaddChannel.addChannelLink.setVisibility(View.VISIBLE);

                binding.textInputPrize.setPrefixText("");
                binding.textInputTitle.setPrefixText("₹");
                binding.editTitle.setInputType(InputType.TYPE_CLASS_NUMBER);

                //RESET
                binding.channelType.setSelection(0);
                binding.editName.setText("");
                binding.editDate.setText("13:04:2026");
                binding.editTime.setText("22:00");
                binding.editPrize.setText("");
                binding.editTitle.setText("");
                binding.languagespinner.setSelection(0);
                binding.editChannellink.setText("");
                binding.editPostverify.setText("");
                binding.pdfName.setText("");
                binding.uploadImage.setText("");
                pdfFileBase64 = "";

                binding.timeHideHeader.setVisibility(View.GONE);

                binding.editChannellink.setFocusable(false);
                binding.editChannellink.setClickable(false);
                binding.editChannellink.setLongClickable(false);
                binding.editChannellink.setFocusableInTouchMode(false);


            }
        });

        binding.filter4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.qrFirsttime.setVisibility(View.GONE);
                binding.checkboxSpecial.setChecked(false);
                binding.checkboxRegular.setChecked(false);

                binding.filter3txt.setTextColor(Color.parseColor("#FFB300"));
                binding.filter3img.setColorFilter(Color.parseColor("#FFB300"));
                binding.filter3.getBackground().setTint(Color.parseColor("#11FFB300"));

                binding.filter4txt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.filter4img.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter4.getBackground().setTint(Color.parseColor("#D81B60"));

                binding.filter2txt.setTextColor(Color.parseColor("#039BE5"));
                binding.filter2img.setColorFilter(Color.parseColor("#039BE5"));
                binding.filter2.getBackground().setTint(Color.parseColor("#11039BE5"));

                binding.filter1txt.setTextColor(Color.parseColor("#43A047"));
                binding.filter1img.setColorFilter(Color.parseColor("#43A047"));
                binding.filter1.getBackground().setTint(Color.parseColor("#1143A047"));

                //PROMOTION
                binding.showUploadImg.setVisibility(View.VISIBLE);
                binding.showUploadTxt.setVisibility(View.VISIBLE);
                binding.textInputLocation.setVisibility(View.VISIBLE);

                binding.channelTypeRel.setVisibility(View.GONE);
                binding.textInputPrize.setVisibility(View.GONE);
                binding.textInputTitle.setVisibility(View.GONE);
                binding.languagerelative.setVisibility(View.GONE);
                binding.qrScanner.setVisibility(View.VISIBLE);
                binding.qrClick.setVisibility(View.VISIBLE);

                binding.horizontalScrollView.smoothScrollBy(300, 0);

                SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
                editorLinkSave.putString("saved", "0");
                editorLinkSave.apply();

                binding.congratsLayout.setVisibility(View.GONE);

                binding.textInputName.setHint("Enter Shop Name");
                binding.textInputChannelLink.setHint("Shop UPI QR code");
                //  binding.textInputPrize.setHint("User Required");

                Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
                hideKeyboard();

                //binding.textInputTitle.setVisibility(View.VISIBLE);

                radioString = "4";

                //DUMMY
                binding.postVerifyLayout.setVisibility(View.GONE);

                //STOP
                binding.hasttagLayout.setVisibility(View.GONE);

                //     binding.alertaddChannel.addChannelLink.setVisibility(View.VISIBLE);

                binding.textInputPrize.setPrefixText("");
                binding.textInputTitle.setPrefixText("₹");
                binding.editTitle.setInputType(InputType.TYPE_CLASS_NUMBER);

                //RESET
                binding.channelType.setSelection(0);
                binding.editName.setText("");
                binding.editDate.setText("13:04:2026");
                binding.editTime.setText("22:00");
                binding.editPrize.setText("");
                binding.editTitle.setText("");
                binding.languagespinner.setSelection(0);
                binding.editChannellink.setText("");
                binding.editPostverify.setText("");
                binding.pdfName.setText("");
                binding.uploadImage.setText("");
                pdfFileBase64 = "";

                binding.timeHideHeader.setVisibility(View.GONE);

                binding.editChannellink.setFocusable(false);
                binding.editChannellink.setClickable(false);
                binding.editChannellink.setLongClickable(false);
                binding.editChannellink.setFocusableInTouchMode(false);


            }
        });


        binding.filter2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.filter3txt.setTextColor(Color.parseColor("#FFB300"));
                binding.filter3img.setColorFilter(Color.parseColor("#FFB300"));
                binding.filter3.getBackground().setTint(Color.parseColor("#11FFB300"));

                binding.filter4txt.setTextColor(Color.parseColor("#D81B60"));
                binding.filter4img.setColorFilter(Color.parseColor("#D81B60"));
                binding.filter4.getBackground().setTint(Color.parseColor("#11D81B60"));

                binding.filter2txt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.filter2img.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter2.getBackground().setTint(Color.parseColor("#039BE5"));

                binding.filter1txt.setTextColor(Color.parseColor("#43A047"));
                binding.filter1img.setColorFilter(Color.parseColor("#43A047"));
                binding.filter1.getBackground().setTint(Color.parseColor("#1143A047"));

                //2X FOLLOWERS
                binding.showUploadImg.setVisibility(View.GONE);
                binding.showUploadTxt.setVisibility(View.GONE);
                binding.textInputLocation.setVisibility(View.GONE);

                binding.channelTypeRel.setVisibility(View.VISIBLE);
                binding.textInputPrize.setVisibility(View.VISIBLE);
                binding.languagerelative.setVisibility(View.VISIBLE);
                binding.qrScanner.setVisibility(View.GONE);
                binding.qrClick.setVisibility(View.GONE);
                //  binding.textInputTitle.setVisibility(View.VISIBLE);

                binding.horizontalScrollView.smoothScrollBy(-300, 0);

                SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
                editorLinkSave.putString("saved", "0");
                editorLinkSave.apply();

                binding.congratsLayout.setVisibility(View.GONE);
                //  binding.textInputPrize.setHint("Enter Prize Worth");
                binding.textInputName.setHint("Channel Name");
                binding.textInputPrize.setHint("Followers Required");

                Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
                hideKeyboard();

                binding.textInputTitle.setVisibility(View.VISIBLE);

                radioString = "2";

                //DUMMY
                binding.postVerifyLayout.setVisibility(View.GONE);

                //STOP
                binding.hasttagLayout.setVisibility(View.GONE);

                binding.alertaddChannel.addChannelLink.setVisibility(View.VISIBLE);

                binding.textInputPrize.setPrefixText("");
                binding.textInputTitle.setPrefixText("₹");
                binding.editTitle.setInputType(InputType.TYPE_CLASS_NUMBER);

                //RESET
                binding.channelType.setSelection(0);
                binding.editName.setText("");
                binding.editDate.setText("13:04:2026");
                binding.editTime.setText("22:00");
                binding.editPrize.setText("");
                binding.editTitle.setText("");
                binding.languagespinner.setSelection(0);
                binding.editChannellink.setText("");
                binding.editPostverify.setText("");
                binding.pdfName.setText("");
                binding.uploadImage.setText("");
                pdfFileBase64 = "";

                binding.timeHideHeader.setVisibility(View.GONE);

                binding.editChannellink.setFocusable(true);
                binding.editChannellink.setClickable(true);
                binding.editChannellink.setLongClickable(true);
                binding.editChannellink.setFocusableInTouchMode(true);

                binding.textInputChannelLink.setHint("Add Channel Link");


            }
        });

        binding.filter1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.filter3txt.setTextColor(Color.parseColor("#FFB300"));
                binding.filter3img.setColorFilter(Color.parseColor("#FFB300"));
                binding.filter3.getBackground().setTint(Color.parseColor("#11FFB300"));

                binding.filter4txt.setTextColor(Color.parseColor("#D81B60"));
                binding.filter4img.setColorFilter(Color.parseColor("#D81B60"));
                binding.filter4.getBackground().setTint(Color.parseColor("#11D81B60"));

                binding.filter2txt.setTextColor(Color.parseColor("#039BE5"));
                binding.filter2img.setColorFilter(Color.parseColor("#039BE5"));
                binding.filter2.getBackground().setTint(Color.parseColor("#11039BE5"));

                binding.filter1txt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.filter1img.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter1.getBackground().setTint(Color.parseColor("#43A047"));

                //TIMEBASED

                binding.showUploadImg.setVisibility(View.GONE);
                binding.textInputLocation.setVisibility(View.GONE);
                binding.showUploadTxt.setVisibility(View.GONE);

                binding.channelTypeRel.setVisibility(View.VISIBLE);
                binding.textInputPrize.setVisibility(View.VISIBLE);
                binding.languagerelative.setVisibility(View.VISIBLE);
                binding.qrScanner.setVisibility(View.GONE);
                binding.qrClick.setVisibility(View.GONE);
                // binding.textInputTitle.setVisibility(View.VISIBLE);

                SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
                editorLinkSave.putString("saved", "0");
                editorLinkSave.apply();
                binding.textInputName.setHint("Channel Name");
                binding.textInputPrize.setHint("Enter Prize Worth (Min ₹25)");

                binding.congratsLayout.setVisibility(View.GONE);
                Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
                hideKeyboard();

                binding.textInputTitle.setVisibility(View.GONE);

                radioString = "0";

                //DUMMY
                binding.postVerifyLayout.setVisibility(View.GONE);
                //STOP
                binding.hasttagLayout.setVisibility(View.GONE);

                binding.textInputPrize.setPrefixText("₹");
                binding.textInputTitle.setPrefixText("");
                binding.editTitle.setInputType(InputType.TYPE_CLASS_TEXT);

                //RESET
                binding.channelType.setSelection(0);
                binding.editName.setText("");
                binding.editDate.setText("");
                binding.editTime.setText("");
                binding.editPrize.setText("");
                binding.editTitle.setText("");
                binding.languagespinner.setSelection(0);
                binding.editChannellink.setText("");
                binding.editPostverify.setText("");
                binding.pdfName.setText("");
                binding.uploadImage.setText("");
                pdfFileBase64 = "";
                binding.timeHideHeader.setVisibility(View.VISIBLE);

                //   binding.textInputTitle.setVisibility(View.GONE);

                binding.editChannellink.setFocusable(true);
                binding.editChannellink.setClickable(true);
                binding.editChannellink.setLongClickable(true);
                binding.editChannellink.setFocusableInTouchMode(true);

                binding.textInputChannelLink.setHint("Add Channel Link");


            }
        });






        // Set listener on RadioGroup
//        binding.idRadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
//            @Override
//            public void onCheckedChanged(RadioGroup group, int checkedId) {
//                // Find the selected RadioButton by ID
//                RadioButton radioButton = group.findViewById(checkedId);
//
//                // Set selected text to TextView
//                if (radioButton != null) {
//                    //   textView.setText(radioButton.getText());
//
//                    if(radioButton.getText().equals("Time Based")){
//                        binding.showUploadImg.setVisibility(View.GONE);
//                        binding.textInputLocation.setVisibility(View.GONE);
//                        binding.showUploadTxt.setVisibility(View.GONE);
//
//                        binding.channelTypeRel.setVisibility(View.VISIBLE);
//                        binding.textInputPrize.setVisibility(View.VISIBLE);
//                        binding.languagerelative.setVisibility(View.VISIBLE);
//                        binding.qrScanner.setVisibility(View.GONE);
//                        binding.qrClick.setVisibility(View.GONE);
//                        // binding.textInputTitle.setVisibility(View.VISIBLE);
//
//                        SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
//                        SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
//                        editorLinkSave.putString("saved", "0");
//                        editorLinkSave.apply();
//                        binding.textInputName.setHint("Channel Name");
//                        binding.textInputPrize.setHint("Enter Prize Worth (Min ₹25)");
//
//                        binding.congratsLayout.setVisibility(View.GONE);
//                        Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
//                        hideKeyboard();
//
//                        binding.textInputTitle.setVisibility(View.GONE);
//
//                        radioString = "0";
//
//                        //DUMMY
//                        binding.postVerifyLayout.setVisibility(View.GONE);
//                        //STOP
//                        binding.hasttagLayout.setVisibility(View.GONE);
//
//                        binding.textInputPrize.setPrefixText("₹");
//                        binding.textInputTitle.setPrefixText("");
//                        binding.editTitle.setInputType(InputType.TYPE_CLASS_TEXT);
//
//                        //RESET
//                        binding.channelType.setSelection(0);
//                        binding.editName.setText("");
//                        binding.editDate.setText("");
//                        binding.editTime.setText("");
//                        binding.editPrize.setText("");
//                        binding.editTitle.setText("");
//                        binding.languagespinner.setSelection(0);
//                        binding.editChannellink.setText("");
//                        binding.editPostverify.setText("");
//                        binding.pdfName.setText("");
//                        binding.uploadImage.setText("");
//                        pdfFileBase64 = "";
//                        binding.timeHideHeader.setVisibility(View.VISIBLE);
//
//                        //   binding.textInputTitle.setVisibility(View.GONE);
//
//                        binding.editChannellink.setFocusable(true);
//                        binding.editChannellink.setClickable(true);
//                        binding.editChannellink.setLongClickable(true);
//                        binding.editChannellink.setFocusableInTouchMode(true);
//
//                        binding.textInputChannelLink.setHint("Add Channel Link");
//
//
//                    } else if(radioButton.getText().equals("2x Followers")){
//                        binding.showUploadImg.setVisibility(View.GONE);
//                        binding.showUploadTxt.setVisibility(View.GONE);
//                        binding.textInputLocation.setVisibility(View.GONE);
//
//                        binding.channelTypeRel.setVisibility(View.VISIBLE);
//                        binding.textInputPrize.setVisibility(View.VISIBLE);
//                        binding.languagerelative.setVisibility(View.VISIBLE);
//                        binding.qrScanner.setVisibility(View.GONE);
//                        binding.qrClick.setVisibility(View.GONE);
//                        //  binding.textInputTitle.setVisibility(View.VISIBLE);
//
//                        binding.horizontalScrollView.smoothScrollBy(-300, 0);
//
//                        SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
//                        SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
//                        editorLinkSave.putString("saved", "0");
//                        editorLinkSave.apply();
//
//                        binding.congratsLayout.setVisibility(View.GONE);
//                        //  binding.textInputPrize.setHint("Enter Prize Worth");
//                        binding.textInputName.setHint("Channel Name");
//                        binding.textInputPrize.setHint("Followers Required");
//
//                        Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
//                        hideKeyboard();
//
//                        binding.textInputTitle.setVisibility(View.VISIBLE);
//
//                        radioString = "2";
//
//                        //DUMMY
//                        binding.postVerifyLayout.setVisibility(View.GONE);
//
//                        //STOP
//                        binding.hasttagLayout.setVisibility(View.GONE);
//
//                        binding.alertaddChannel.addChannelLink.setVisibility(View.VISIBLE);
//
//                        binding.textInputPrize.setPrefixText("");
//                        binding.textInputTitle.setPrefixText("₹");
//                        binding.editTitle.setInputType(InputType.TYPE_CLASS_NUMBER);
//
//                        //RESET
//                        binding.channelType.setSelection(0);
//                        binding.editName.setText("");
//                        binding.editDate.setText("13:04:2026");
//                        binding.editTime.setText("22:00");
//                        binding.editPrize.setText("");
//                        binding.editTitle.setText("");
//                        binding.languagespinner.setSelection(0);
//                        binding.editChannellink.setText("");
//                        binding.editPostverify.setText("");
//                        binding.pdfName.setText("");
//                        binding.uploadImage.setText("");
//                        pdfFileBase64 = "";
//
//                        binding.timeHideHeader.setVisibility(View.GONE);
//
//                        binding.editChannellink.setFocusable(true);
//                        binding.editChannellink.setClickable(true);
//                        binding.editChannellink.setLongClickable(true);
//                        binding.editChannellink.setFocusableInTouchMode(true);
//
//                        binding.textInputChannelLink.setHint("Add Channel Link");
//
//
//
//
//                    }else if(radioButton.getText().equals("Shop QR")){
//                        binding.showUploadImg.setVisibility(View.VISIBLE);
//                        binding.showUploadTxt.setVisibility(View.VISIBLE);
//                        binding.textInputLocation.setVisibility(View.VISIBLE);
//
//                        binding.channelTypeRel.setVisibility(View.GONE);
//                        binding.textInputPrize.setVisibility(View.GONE);
//                        binding.textInputTitle.setVisibility(View.GONE);
//                        binding.languagerelative.setVisibility(View.GONE);
//                        binding.qrScanner.setVisibility(View.VISIBLE);
//                        binding.qrClick.setVisibility(View.VISIBLE);
//
//                        binding.horizontalScrollView.smoothScrollBy(300, 0);
//
//                        SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
//                        SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
//                        editorLinkSave.putString("saved", "0");
//                        editorLinkSave.apply();
//
//                        binding.congratsLayout.setVisibility(View.GONE);
//
//                        binding.textInputName.setHint("Enter Shop Name");
//                        binding.textInputChannelLink.setHint("Shop UPI QR code");
//                        //  binding.textInputPrize.setHint("User Required");
//
//                        Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
//                        hideKeyboard();
//
//                        //binding.textInputTitle.setVisibility(View.VISIBLE);
//
//                        radioString = "3";
//
//                        //DUMMY
//                        binding.postVerifyLayout.setVisibility(View.GONE);
//
//                        //STOP
//                        binding.hasttagLayout.setVisibility(View.GONE);
//
//                        //     binding.alertaddChannel.addChannelLink.setVisibility(View.VISIBLE);
//
//                        binding.textInputPrize.setPrefixText("");
//                        binding.textInputTitle.setPrefixText("₹");
//                        binding.editTitle.setInputType(InputType.TYPE_CLASS_NUMBER);
//
//                        //RESET
//                        binding.channelType.setSelection(0);
//                        binding.editName.setText("");
//                        binding.editDate.setText("13:04:2026");
//                        binding.editTime.setText("22:00");
//                        binding.editPrize.setText("");
//                        binding.editTitle.setText("");
//                        binding.languagespinner.setSelection(0);
//                        binding.editChannellink.setText("");
//                        binding.editPostverify.setText("");
//                        binding.pdfName.setText("");
//                        binding.uploadImage.setText("");
//                        pdfFileBase64 = "";
//
//                        binding.timeHideHeader.setVisibility(View.GONE);
//
//                        binding.editChannellink.setFocusable(false);
//                        binding.editChannellink.setClickable(false);
//                        binding.editChannellink.setLongClickable(false);
//                        binding.editChannellink.setFocusableInTouchMode(false);
//
//
//                    }else{
//
//                        binding.congratsLayout.setVisibility(View.GONE);
//                        binding.timeHideHeader.setVisibility(View.VISIBLE);
//
//
//                        binding.textInputPrize.setHint("Enter Prize Value (Min ₹25)");
//                        hideKeyboard();
//
//                        binding.textInputTitle.setVisibility(View.GONE);
//
//                        radioString = "1";
//
//                        binding.postVerifyLayout.setVisibility(View.GONE);
//                        binding.hasttagLayout.setVisibility(View.GONE);
//
//                        binding.textInputPrize.setPrefixText("₹");
//                        binding.textInputTitle.setPrefixText("");
//                        binding.editTitle.setInputType(InputType.TYPE_CLASS_TEXT);
//
//                        //RESET
//                        binding.channelType.setSelection(0);
//                        binding.editName.setText("");
//                        binding.editDate.setText("");
//                        binding.editTime.setText("");
//                        binding.editPrize.setText("");
//                        binding.editTitle.setText("");
//                        binding.languagespinner.setSelection(0);
//                        binding.editChannellink.setText("");
//                        binding.editPostverify.setText("");
//                        binding.pdfName.setText("");
//                        binding.uploadImage.setText("");
//                        pdfFileBase64 = "";
//
//                        binding.editChannellink.setFocusable(true);
//                        binding.editChannellink.setClickable(true);
//                        binding.editChannellink.setLongClickable(true);
//                        binding.editChannellink.setFocusableInTouchMode(true);
//
//
//                    }
//                    //Toast.makeText(getActivity(), radioButton.getText(),Toast.LENGTH_SHORT).show();
//
//                }
//            }
//        });

        String otpGenerate = generateVerifyCode(4);
        binding.hasttagTxt.setText("#TrezzoApp #"+otpGenerate);

        binding.copyTag.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                ClipboardManager clipboard = (ClipboardManager)getActivity().getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("verifyCode", binding.hasttagTxt.getText().toString());
                clipboard.setPrimaryClip(clip);
                showErrorMessage("Hashtag! Copied");

                SharedPreferences sharedHashTag = getActivity().getSharedPreferences("hashTagCopy", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorHashTag = sharedHashTag.edit();
                editorHashTag.putString("hashtag", binding.hasttagTxt.getText().toString());
                editorHashTag.apply();

            }
        });


        binding.shopInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (callback != null) {
                    callback.onAssuredClicked(1);   // Send value 1 to Activity
                }

            }
        });

        binding.directInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callback != null) {
                    callback.onAssuredClicked(2);   // Send value 1 to Activity
                }
            }
        });

        binding.twoxInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callback != null) {
                    callback.onAssuredClicked(3);   // Send value 1 to Activity
                }
            }
        });


        //2X FOLLOWERS

        binding.alertaddChannel.addChannellink.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.alertaddChannel.textInputAddChannelLink.setError(null);
                binding.alertaddChannel.textInputAddChannelLink.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {


            }
        });


        binding.alertaddChannel.channelLinkClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.idRadioGroup.clearCheck();
                binding.alertaddChannel.addChannelLink.setVisibility(View.GONE);
                binding.alertaddChannel.addChannellink.setError(null);
                binding.alertaddChannel.addChannellink.setText("");
            }
        });



        binding.alertaddChannel.channelLinkOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String CHANNEL_TYPE ="0";

                if(binding.alertaddChannel.addChannellink.getText().toString().isEmpty()){

                    binding.alertaddChannel.addChannellink.setError("Enter channel link");

                } else{

                    if (isUpdating) return;
                    isUpdating = true;

                    String input = binding.alertaddChannel.addChannellink.getText().toString();

                    if (!input.isEmpty() && input.contains("instagram.com")) {

                        // Add '?' only if it does not already end with '?'
                        if (!input.endsWith("?")) {
                            input = input + "?";
                        }

                        // Set back to EditText if needed
                        binding.alertaddChannel.addChannellink.setText(input);

                        CHANNEL_TYPE ="1";
                    }else{

                        if (!input.endsWith("?")) {
                            input = input + "?";
                        }

                        binding.alertaddChannel.addChannellink.setText(input);
                    }



                    int q = input.indexOf('?');
                    if (q != -1) {
                        String trimmed = input.substring(0, q); // keep everything before '?'
                        // Only update if different (avoids needless setText)
                        if (!trimmed.equals(input)) {

                            // channelIDVALUE = input.split("si=")[1];
                            binding.alertaddChannel.addChannellink.setText(trimmed);

                            channelIDVALUE =  trimmed.substring(trimmed.indexOf("@") + 1);


                            // move cursor to end
                            binding.alertaddChannel.addChannellink.setSelection(trimmed.length());

                            int selectedId = binding.idRadioGroup.getCheckedRadioButtonId();

//                            if (selectedId == -1) {
//
//                                binding.alertaddChannel.addChannellink.setError("Choose Giveaway Type");
//                                binding.alertaddChannel.addChannellink.setText("");
//                            }else{

                                start2XPreview(CHANNEL_TYPE);
                                binding.alertaddChannel.addChannelLink.setVisibility(View.GONE);


                           // }

                        }
                    }
                    else{


                    }
                    isUpdating = false;
                }




            }
        });



        binding.verifyInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertverifyInfo.alertVerify.setVisibility(View.VISIBLE);
            }
        });

        binding.alertverifyInfo.alertVerifyClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertverifyInfo.alertVerify.setVisibility(View.GONE);
            }
        });

        //QR CODE SCANNER



        mCodeScanner = new CodeScanner(requireContext(), binding.scannerView);
        mCodeScanner.setDecodeCallback(new DecodeCallback() {
            @Override
            public void onDecoded(@NonNull final Result result) {
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // qrText.setText("QR Code Scanning...");
                        String qrCopy = result.getText();
                        Uri uri = Uri.parse(qrCopy);
                        String paValue = uri.getQueryParameter("pa");
                        // Toast.makeText(requireContext(), paValue, Toast.LENGTH_SHORT).show();
                        binding.editChannellink.setText(paValue);
                        binding.triggerQrcode.setVisibility(View.GONE);
                        checkGiveawayLive(saveduserID,paValue);

//                        if(!result.getText().isEmpty()){
//                            progressBar.setVisibility(View.GONE);
//                        }else{
//                            progressBar.setVisibility(View.VISIBLE);
//                        }

                    }
                });
            }
        });
        binding.scannerView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mCodeScanner.startPreview();
            }
        });

        binding.qrScanCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.triggerQrcode.setVisibility(View.GONE);
            }
        });

        if(shopCreate.equals("18")){
            binding.qrFirsttime.setVisibility(View.VISIBLE);
            binding.showUploadImg.setVisibility(View.VISIBLE);
            binding.showUploadTxt.setVisibility(View.VISIBLE);
            binding.textInputLocation.setVisibility(View.VISIBLE);

            binding.qrPrizevalueSpcl.setText("₹"+prizeSplValue);
            binding.qrUserlimitSpcl.setText("₹"+userSplLimit);
            binding.qrCreatorwinningSpcl.setText("₹"+creatorSplValue);
            binding.qrUserlimit2Spcl.setText("Max. "+userSplLimit+" participants allowed");

            binding.qrPrizevalue.setText("₹"+prizeValue);
            binding.qrUserlimit.setText("₹"+userLimit);
            binding.qrCreatorwinning.setText("₹"+creatorValue);
            binding.qrUserlimit2.setText("Max. "+userLimit+" participants allowed");


            if(isFisrtTime.equals("1")){

                verfiedSpecial = "1";
                isFisrtTimeGet = "1";

                binding.checkboxSpecial.setChecked(true);
                binding.checkboxRegular.setChecked(false);

            }else{

                verfiedSpecial = "0";
                isFisrtTimeGet = "0";

                binding.checkboxSpecial.setChecked(false);
                binding.checkboxRegular.setChecked(true);

            }

        }else if(shopCreate == null || shopCreate.isEmpty()){

            binding.qrFirsttime.setVisibility(View.GONE);
            binding.showUploadImg.setVisibility(View.VISIBLE);
            binding.showUploadTxt.setVisibility(View.VISIBLE);
            binding.textInputLocation.setVisibility(View.VISIBLE);

            binding.textInputChannelLink.setHint("Shop UPI QR code");

            binding.qrPrizevalueSpcl.setText("₹"+prizeSplValue);
            binding.qrUserlimitSpcl.setText("₹"+userSplLimit);
            binding.qrCreatorwinningSpcl.setText("₹"+creatorSplValue);
            binding.qrUserlimit2Spcl.setText("Max. "+userSplLimit+" participants allowed");

            binding.qrPrizevalue.setText("₹"+prizeValue);
            binding.qrUserlimit.setText("₹"+userLimit);
            binding.qrCreatorwinning.setText("₹"+creatorValue);
            binding.qrUserlimit2.setText("Max. "+userLimit+" participants allowed");

        }else{
            binding.qrFirsttime.setVisibility(View.GONE);
            binding.showUploadImg.setVisibility(View.GONE);
            binding.showUploadTxt.setVisibility(View.GONE);
            binding.textInputLocation.setVisibility(View.GONE);
        }

        binding.checkboxRegular.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                binding.checkboxSpecial.setChecked(false);
                verfiedSpecial = "0";
                isFisrtTimeGet = "0";
            } else {

            }
        });

        binding.checkboxSpecial.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if(verfiedSpecial.equals("1")){

                    binding.checkboxRegular.setChecked(false);
                    binding.checkboxSpecial.setChecked(true);
                    verfiedSpecial = "1";
                    isFisrtTimeGet = "1";

                }else{
                    if(isFisrtTimeGet.equals("0")){

                        new AlertDialog.Builder(getContext())
                                .setTitle("Confirm")
                                .setMessage("You need to spend 2XP's to create the special giveaway")
                                .setPositiveButton("Create Now", (dialog, which) -> {
                                    callMyProfile(saveduserID);
                                })
                                .setNegativeButton("Cancel", (dialog, which) -> {
                                    // Cancel clicked
                                    dialog.dismiss();
                                })
                                .show();


                        binding.checkboxRegular.setChecked(false);
                        binding.checkboxSpecial.setChecked(false);

                    }else{
                        binding.checkboxRegular.setChecked(false);
                        verfiedSpecial = "1";
                        isFisrtTimeGet = "1";
                    }
                }


            } else {

            }
        });


        return root;
    }

    private void callMyProfile(String saveduserID) {

        apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy,String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {

                if(Integer.parseInt(ticketBalance)>2) {
                    isFisrtTimeGet="1";
                    verfiedSpecial = "1";
                    ticketVerifyCheck = "1";

                    binding.checkboxSpecial.setChecked(true);
                    binding.checkboxRegular.setChecked(false);

                }else{

                    new AlertDialog.Builder(getContext())
                            .setTitle("Insufficent XP's")
                            .setMessage("You dont have enough XP's to create special giveaway so try to create a regular giveaway\n(or)\nyou can invite your friends to earn XP's (1 invite = 1XP)")
                            .setPositiveButton("Create Regular", (dialog, which) -> {
                                binding.checkboxSpecial.setChecked(false);
                                binding.checkboxRegular.setChecked(true);
                                verfiedSpecial = "0";
                            })
                            .setNegativeButton("Cancel", (dialog, which) -> {
                                // Cancel clicked
                                dialog.dismiss();
                            })
                            .show();

                }

            }

            @Override
            public void onError(String errorCode) {
                // Handle error

            }

        });

    }

    private void openImagePicker() {

        try {
            photoUri = createImageUri();
            takePictureLauncher.launch(photoUri);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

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

                        // 1️⃣ Crop to rectangle (16:9)
                        Bitmap rectangularBitmap = cropToAspectRatio(originalBitmap, 5, 4);

                        // 2️⃣ Add watermark bottom-right
                        Bitmap watermarkedBitmap = addWatermark(
                                getActivity(),
                                rectangularBitmap,
                                R.drawable.trezzwater,// center watermark logo
                                "\uD83D\uDCCD "+binding.editLocation.getText().toString()
                        );



                        // 3️⃣ Convert to Base64
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        watermarkedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);

                        byte[] bytes = out.toByteArray();
                        imageBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP);

                        binding.uploadImage.setText(imageFileName);
                        binding.progressimg.setVisibility(View.GONE);
                        binding.btnImgupload.setVisibility(View.VISIBLE);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }else{
                    binding.progressimg.setVisibility(View.GONE);
                    binding.btnImgupload.setVisibility(View.VISIBLE);
                }
            });

    private Bitmap addWatermark2(Bitmap src, String watermarkText) {

        Bitmap result = src.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(result);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setTextAlign(Paint.Align.LEFT);

        // Responsive text size (8% of image width)
        float textSize = src.getWidth() * 0.2f;
        paint.setTextSize(textSize);

        paint.setAlpha(80); // Slight transparency
        //  paint.setShadowLayer(8f, 3f, 3f, Color.BLACK);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        Rect bounds = new Rect();
        paint.getTextBounds(watermarkText, 0, watermarkText.length(), bounds);

        // Calculate center position
        float x = (src.getWidth() - bounds.width()) / 2f;
        float y = (src.getHeight() + bounds.height()) / 2f;

        canvas.drawText(watermarkText, x, y, paint);

        return result;
    }


    private Bitmap cropToAspectRatio(Bitmap src, int widthRatio, int heightRatio) {

        int srcWidth = src.getWidth();
        int srcHeight = src.getHeight();

        float targetRatio = (float) widthRatio / heightRatio;
        float currentRatio = (float) srcWidth / srcHeight;

        int newWidth = srcWidth;
        int newHeight = srcHeight;

        if (currentRatio > targetRatio) {
            newWidth = (int) (srcHeight * targetRatio);
        } else {
            newHeight = (int) (srcWidth / targetRatio);
        }

        int xOffset = (srcWidth - newWidth) / 2;
        int yOffset = (srcHeight - newHeight) / 2;

        return Bitmap.createBitmap(src, xOffset, yOffset, newWidth, newHeight);
    }


//    private Bitmap addWatermark(Bitmap src, String watermarkText) {
//
//        Bitmap result = src.copy(Bitmap.Config.ARGB_8888, true);
//        Canvas canvas = new Canvas(result);
//
//        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
//        paint.setColor(Color.WHITE);
//        paint.setTextAlign(Paint.Align.CENTER);
//
//        // Bigger text size (10% of width)
//        float textSize = src.getWidth()  * 0.30f;
//        paint.setTextSize(textSize);
//
//        paint.setAlpha(90);
//        //paint.setShadowLayer(10f, 4f, 4f, Color.BLACK);
//        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
//
//        float x = src.getWidth() / 2f;
//
//        // ✅ Use FontMetrics instead of Rect
//        Paint.FontMetrics fontMetrics = paint.getFontMetrics();
//        float y = src.getHeight() / 2f - (fontMetrics.ascent + fontMetrics.descent) / 2f;
//
//        canvas.drawText(watermarkText, x, y, paint);
//
//        return result;
//    }


    private Bitmap addWatermark(Context context, Bitmap src, int logoResId, String rightText) {

        Bitmap result = src.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(result);

        int width = result.getWidth();
        int height = result.getHeight();

        float padding = width * 0.03f;

        // Text paint
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextSize(width * 0.035f);

        // -------- TEXT (TOP LEFT) --------
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textY = padding - fm.ascent;

        canvas.drawText(rightText, padding, textY, textPaint);

        // -------- LOGO (BOTTOM RIGHT) --------
        Bitmap logo = BitmapFactory.decodeResource(context.getResources(), logoResId);

        int logoHeight = (int) (width * 0.07f);
        int logoWidth = (logo.getWidth() * logoHeight) / logo.getHeight();

        Bitmap resizedLogo = Bitmap.createScaledBitmap(logo, logoWidth, logoHeight, true);

        float logoX = width - logoWidth - padding;
        float logoY = height - logoHeight - padding;
        // Paint with alpha


        canvas.drawBitmap(resizedLogo, logoX, logoY, null);

        return result;
    }


//    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//
//        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
//            Uri imageUri = data.getData();
//            // Show image using Glide
//
//
//            try {
//                // Get file name
//                imageFileName = getFileNameFromUri(imageUri);
//
//                if (imageFileName != null && imageFileName.contains(".")) {
//                    imgExtension = imageFileName.substring(imageFileName.lastIndexOf(".") + 1).toLowerCase();
//                }
//
//                // Get bytes of the image
//                InputStream inputStream =getActivity().getContentResolver().openInputStream(imageUri);
//                byte[] imageBytes =getBytesImg(inputStream);
//
//                // Convert to Base64
//                imageBase64 = android.util.Base64.encodeToString(imageBytes, android.util.Base64.NO_WRAP);
//
//                // Show file name somewhere in UI (for example a TextView)
//                binding.uploadImage.setText(imageFileName);
//                binding.progressimg.setVisibility(View.GONE);
//                binding.btnImgupload.setVisibility(View.VISIBLE);
    ////                binding.alertverifyIdy.identityAlert.setVisibility(View.GONE);
//
//                // For debug
//                //    Log.d("Base64Image", imageBase64);
//
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }else{
//            //  CallEnquiry();
//            //  CallSendEnquiry("3");
//        }
//    }



    private void checkGiveawayLive(String saveduserID, String channelLink) {


        APICheckGiveaway apiCheckGiveaway = new APICheckGiveaway();
        apiCheckGiveaway.getgiveawayList(saveduserID, channelLink, new APICheckGiveaway.AuthResponseCallback() {


            @Override
            public void onSuccess(int isFirstTime, int isActiveContest, String giveawayId, String prizeSplValue, String userSplLimit, String creatorSplValue, String prizeValue, String userLimit, String creatorValue) {

                if(isActiveContest == 1){

                    binding.alertError.errorNotify.setAnimation(slideDown);
                    binding.alertError.errorNotify.setVisibility(View.VISIBLE);
                    binding.alertError.errorMessage.setText("Giveaway already created using this UPI id");
                    binding.alertError.errorNotify.setBackgroundTintList(ContextCompat.getColorStateList(getActivity(), R.color.color1));
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            binding.alertError.errorNotify.setVisibility(View.GONE);
                        }
                    }, 4000);
                    binding.editChannellink.clearFocus();
                    binding.editChannellink.setText("");
                    hideKeyboard();


                }else{

                    if(radioString.equals("3")){

                        binding.qrFirsttime.setVisibility(View.VISIBLE);
                        binding.specialCreator.setVisibility(View.VISIBLE);
                        binding.checkboxRegular.setVisibility(View.VISIBLE);

                        binding.qrPrizevalueSpcl.setText("₹"+prizeSplValue);
                        binding.qrUserlimitSpcl.setText("₹"+userSplLimit);
                        binding.qrCreatorwinningSpcl.setText("₹"+creatorSplValue);
                        binding.qrUserlimit2Spcl.setText("Max. "+userSplLimit+" participants allowed");

                        binding.qrPrizevalue.setText("₹"+prizeValue);
                        binding.qrUserlimit.setText("₹"+userLimit);
                        binding.qrCreatorwinning.setText("₹"+creatorValue);
                        binding.qrUserlimit2.setText("Max. "+userLimit+" participants allowed");


                        if(isFirstTime == 1){

                            verfiedSpecial = "1";
                            isFisrtTimeGet = "1";

                            binding.checkboxSpecial.setChecked(true);
                            binding.checkboxRegular.setChecked(false);



                        }else{

                            verfiedSpecial = "0";
                            isFisrtTimeGet = "0";

                            binding.checkboxSpecial.setChecked(false);
                            binding.checkboxRegular.setChecked(true);

                        }

                    }else{

                        binding.qrFirsttime.setVisibility(View.VISIBLE);
                        binding.specialCreator.setVisibility(View.GONE);
                        binding.checkboxRegular.setVisibility(View.GONE);

                        binding.qrPrizevalueSpcl.setText("₹"+prizeSplValue);
                        binding.qrUserlimitSpcl.setText("₹"+userSplLimit);
                        binding.qrCreatorwinningSpcl.setText("₹"+creatorSplValue);
                        binding.qrUserlimit2Spcl.setText("Max. "+userSplLimit+" participants allowed");

                        binding.qrPrizevalue.setText("₹"+prizeValue);
                        binding.qrUserlimit.setText("₹"+userLimit);
                        binding.qrCreatorwinning.setText("₹"+creatorValue);
                        binding.qrUserlimit2.setText("Max. "+userLimit+" participants allowed");



                            verfiedSpecial = "0";
                            isFisrtTimeGet = "0";

                            binding.checkboxSpecial.setChecked(false);
                            binding.checkboxRegular.setChecked(true);



                    }




                }



            }

            @Override
            public void onError(String errorCode, int isFirstTime, int isActiveContest, String giveawayId, String prizeSplValue, String userSplLimit, String creatorSplValue, String prizeValue, String userLimit, String creatorValue) {

                binding.alertError.errorNotify.setAnimation(slideDown);
                binding.alertError.errorNotify.setVisibility(View.VISIBLE);
                binding.alertError.errorMessage.setText("Giveaway already created using this UPI id");
                binding.alertError.errorNotify.setBackgroundTintList(ContextCompat.getColorStateList(getActivity(), R.color.color1));
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        binding.alertError.errorNotify.setVisibility(View.GONE);
                    }
                }, 4000);
                binding.editChannellink.clearFocus();
                binding.editChannellink.setText("");
                hideKeyboard();

            }
        });

    }

    private void checkCameraPermission() {

        if (ContextCompat.checkSelfPermission(getActivity(),
                Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {

            openCamera();

        } else if (ActivityCompat.shouldShowRequestPermissionRationale(getActivity(),
                Manifest.permission.CAMERA)) {

            // User denied once → show explanation
//            Toast.makeText(getActivity(),
//                    "Camera permission is required to take photos",
//                    Toast.LENGTH_LONG).show();
            showErrorMessage("Camera permission is required to scan QR code");

            ActivityCompat.requestPermissions(getActivity(),
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_CODE);

        } else {

            // First time OR Don't Ask Again selected
            ActivityCompat.requestPermissions(getActivity(),
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_CODE);
        }
    }

    private void openCamera() {
        binding.triggerQrcode.setVisibility(View.VISIBLE);
        mCodeScanner.startPreview();
    }





    private void shareVideoToInstagram(Context context) {
        int channelType = binding.channelType.getSelectedItemPosition();

        if(channelType == 0){
            showErrorMessage("Please select a channel type");
            binding.progressLink.setVisibility(View.GONE);
            binding.btnPostverify.setVisibility(View.VISIBLE);

        }else if(channelType == 1){

            try {
                File outFile = new File(context.getExternalCacheDir(), "giveawaypromo.mp4");

                InputStream inputStream = getResources().openRawResource(R.raw.giveawaypromo);
                FileOutputStream outputStream = new FileOutputStream(outFile);
                byte[] buffer = new byte[4096];
                int read;
                while ((read = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, read);
                }

                outputStream.flush();
                inputStream.close();
                outputStream.close();

                SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
                editorLinkSave.putString("saved", "1");
                editorLinkSave.apply();

                Uri videoUri = FileProvider.getUriForFile(
                        context,
                        context.getPackageName() + ".fileprovider",
                        outFile
                );

                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("video/mp4");
                intent.putExtra(Intent.EXTRA_STREAM, videoUri);

                intent.setPackage("com.google.android.youtube");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                // ✅ Let system decide compatible apps
                startActivity(Intent.createChooser(intent, "Share video"));


            } catch (ActivityNotFoundException e) {
                SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
                editorLinkSave.putString("saved", "0");
                editorLinkSave.apply();


                binding.progressLink.setVisibility(View.GONE);
                binding.btnPostverify.setVisibility(View.VISIBLE);


                Toast.makeText(context, "Youtube not installed", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
            }

        }else if(channelType == 2){

            try {
                File outFile = new File(context.getExternalCacheDir(), "giveawaypromo.mp4");

                InputStream inputStream = getResources().openRawResource(R.raw.giveawaypromo);
                FileOutputStream outputStream = new FileOutputStream(outFile);
                byte[] buffer = new byte[4096];
                int read;
                while ((read = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, read);
                }

                outputStream.flush();
                inputStream.close();
                outputStream.close();

                SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
                editorLinkSave.putString("saved", "1");
                editorLinkSave.apply();

                Uri videoUri = FileProvider.getUriForFile(
                        context,
                        context.getPackageName() + ".fileprovider",
                        outFile
                );

                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("video/mp4");
                intent.putExtra(Intent.EXTRA_STREAM, videoUri);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);


                PackageManager pm = context.getPackageManager();
                List<ResolveInfo> matches = pm.queryIntentActivities(intent, 0);

                for (ResolveInfo info : matches) {
                    if (info.activityInfo.packageName.contains("instagram")) {
                        intent.setPackage(info.activityInfo.packageName);
                        break;
                    }
                }

                // ✅ Let system decide compatible apps
                startActivity(Intent.createChooser(intent, "Share video"));


            } catch (ActivityNotFoundException e) {
                SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
                editorLinkSave.putString("saved", "0");
                editorLinkSave.apply();


                binding.progressLink.setVisibility(View.GONE);
                binding.btnPostverify.setVisibility(View.VISIBLE);


                Toast.makeText(context, "Instagram not installed", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
            }

        }


    }

    private Uri getImageUri(Context context) {
        Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.giveawayshare);
        File file = new File(context.getCacheDir(), "share_image.png");

        try (FileOutputStream fos = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".provider",
                file
        );
    }


    private void callShopBasedFun(String qrUPIId) {

        binding.channelTypeRel.setVisibility(View.GONE);
        binding.textInputPrize.setVisibility(View.GONE);
        binding.textInputTitle.setVisibility(View.GONE);
        binding.languagerelative.setVisibility(View.GONE);
        binding.qrScanner.setVisibility(View.VISIBLE);
        binding.qrClick.setVisibility(View.VISIBLE);
        binding.showUploadImg.setVisibility(View.VISIBLE);
        binding.textInputLocation.setVisibility(View.VISIBLE);





        SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
        editorLinkSave.putString("saved", "0");
        editorLinkSave.apply();

        binding.congratsLayout.setVisibility(View.GONE);
        //  binding.textInputPrize.setHint("Enter Prize Worth");
        binding.textInputPrize.setHint("TEST Required");
        binding.textInputName.setHint("Enter Shop Name");
        binding.textInputChannelLink.setHint("Shop UPI QR code");

        Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
        hideKeyboard();

        //  binding.textInputTitle.setVisibility(View.VISIBLE);

        radioString = "3";

        //DUMMY
        binding.postVerifyLayout.setVisibility(View.GONE);

        //STOP
        binding.hasttagLayout.setVisibility(View.GONE);

        //     binding.alertaddChannel.addChannelLink.setVisibility(View.VISIBLE);

        binding.textInputPrize.setPrefixText("");
        binding.textInputTitle.setPrefixText("₹");
        binding.editTitle.setInputType(InputType.TYPE_CLASS_NUMBER);

        //RESET
        binding.channelType.setSelection(0);
        binding.editName.setText("");
        binding.editDate.setText("13:04:2026");
        binding.editTime.setText("22:00");
        binding.editPrize.setText("");
        binding.editTitle.setText("");
        binding.languagespinner.setSelection(0);

        if (qrUPIId == null || qrUPIId.trim().isEmpty()) {
            binding.editChannellink.setText("");
        }else{
            //binding.editChannellink.setText(qrUPIId);
        }

        binding.editPostverify.setText("");
        binding.pdfName.setText("");
        binding.uploadImage.setText("");
        pdfFileBase64 = "";

        binding.timeHideHeader.setVisibility(View.GONE);

        binding.editChannellink.setFocusable(false);
        binding.editChannellink.setClickable(false);
        binding.editChannellink.setLongClickable(false);
        binding.editChannellink.setFocusableInTouchMode(false);

    }
    private void callTimeBasedFun() {

        binding.channelTypeRel.setVisibility(View.VISIBLE);
        binding.textInputPrize.setVisibility(View.VISIBLE);
        binding.languagerelative.setVisibility(View.VISIBLE);
        binding.qrScanner.setVisibility(View.GONE);
        binding.qrClick.setVisibility(View.GONE);
        // binding.textInputTitle.setVisibility(View.VISIBLE);
        binding.textInputChannelLink.setHint("Add Channel Link");
        binding.textInputName.setHint("Channel Name");

        binding.textInputPrize.setHint("Enter Prize Worth (Min ₹25)");

        binding.congratsLayout.setVisibility(View.GONE);
        Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
        hideKeyboard();

        binding.textInputTitle.setVisibility(View.GONE);

        radioString = "0";

        //DUMMY
        binding.postVerifyLayout.setVisibility(View.GONE);
        //STOP
        binding.hasttagLayout.setVisibility(View.GONE);

        binding.textInputPrize.setPrefixText("₹");
        binding.textInputTitle.setPrefixText("");
        binding.editTitle.setInputType(InputType.TYPE_CLASS_TEXT);

        //RESET
        binding.channelType.setSelection(0);
        binding.editName.setText("");
        binding.editDate.setText("");
        binding.editTime.setText("");
        binding.editPrize.setText("");
        binding.editTitle.setText("");
        binding.languagespinner.setSelection(0);
        binding.editChannellink.setText("");
        binding.editPostverify.setText("");
        binding.pdfName.setText("");
        pdfFileBase64 = "";
        binding.timeHideHeader.setVisibility(View.VISIBLE);

        binding.editChannellink.setFocusable(true);
        binding.editChannellink.setClickable(true);
        binding.editChannellink.setLongClickable(true);
        binding.editChannellink.setFocusableInTouchMode(true);
    }



    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

        String channelType = parent.getItemAtPosition(position).toString();

        if(channelType.equals("Youtube")){

            binding.textInputName.setHint("Youtube Channel Name");

            binding.shareTitle.setText("Share on YouTube");
            binding.shareLayout1.setVisibility(View.GONE);
            binding.shareContent.setText("Please share this giveaway reel on YouTube before submitting your giveaway.");
            binding.hasttagLayout2.setVisibility(View.VISIBLE);



        }else if(channelType.equals("Instagram")){

            binding.textInputName.setHint("Instagram Channel Name");
            binding.hasttagLayout2.setVisibility(View.VISIBLE);

            binding.shareTitle.setText("Share on Instagram");
            binding.shareLayout1.setVisibility(View.VISIBLE);
            binding.shareContent.setText("Please share this giveaway reel on Instagram before submitting your giveaway.");

            String text = "Tag us @trezzo_app";
            SpannableString spannableString = new SpannableString(text);

            int start = text.indexOf("@trezzo_app");
            int end = start + "@trezzo_app".length();

            spannableString.setSpan(
                    new ClickableSpan() {
                        @Override
                        public void onClick(@NonNull View widget) {
                            Intent intent = new Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.instagram.com/trezzo_app/")
                            );
                            widget.getContext().startActivity(intent);
                        }

                        @Override
                        public void updateDrawState(@NonNull TextPaint ds) {
                            super.updateDrawState(ds);
                            ds.setColor(Color.BLUE);     // Blue color
                            ds.setUnderlineText(false); // No underline (optional)
                        }
                    },
                    start,
                    end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );

// Set text
            binding.shareSubContent.setText(spannableString);

// IMPORTANT: enable clicking
            binding.shareSubContent.setMovementMethod(LinkMovementMethod.getInstance());


        }else{

            binding.textInputName.setHint("Channel Name");

        }

    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {

    }

    private void showErrorMessage(String content) {

        binding.alertError.errorNotify.setAnimation(slideDown);
        binding.alertError.errorNotify.setVisibility(View.VISIBLE);
        binding.alertError.errorMessage.setText(content);
        binding.alertError.errorNotify.setBackgroundTintList(ContextCompat.getColorStateList(getActivity(), R.color.apptheme));
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.alertError.errorNotify.setVisibility(View.GONE);
            }
        }, 4000);
    }


    private void handlePdfUri(Uri uri) {
        try {

            String pdfFileName = getFileNameFromUri(uri);   // ← GET FILE NAME
            binding.pdfName.setText(pdfFileName);

            InputStream is = getActivity().getContentResolver().openInputStream(uri);
            byte[] pdfBytes = readAllBytes(is);


            // Convert to Base64
            //  pdfFileBase64 = Base64.encodeToString(pdfBytes, Base64.DEFAULT);

            // TODO: save or upload your Base64 string
            //   Log.d("BASE64_PDF", base64String);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getFileNameFromUri(Uri uri) {
        String fileName = null;

        Cursor cursor = getActivity().getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex);
                    }
                }
            } finally {
                cursor.close();
            }
        }

        // Fallback if cursor failed (e.g., for "file://" URIs)
        if (fileName == null) {
            fileName = uri.getLastPathSegment();
        }

        return fileName;
    }


    private byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[4096];
        while ((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }


    //CREATE PDF
    private void createPdfFlow() {

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                            .format(new Date());
                    String name = binding.editName.getText().toString() + "_" + binding.editDate.getText().toString() + "_" + time + ".pdf";

                    Bitmap logoBitmap = drawableToBitmap(R.drawable.bannerlogo);

                    // 1️⃣ Create and save PDF → get Uri
                    Uri savedUri = createPdfWithCenteredLogo(getActivity(), name, logoBitmap);

                    // 2️⃣ Convert saved PDF to Base64
                    pdfFileBase64 = null;
                    if (savedUri != null) {
                        pdfFileBase64 = getBase64FromUri(savedUri);  // ← HERE!
                    }

                    final Uri finalUri = savedUri;
                    pdfFileBase642 = pdfFileBase64;


                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            binding.progressPdf.setVisibility(View.GONE);
                            binding.btnAddpdf.setVisibility(View.VISIBLE);

                            if (finalUri != null) {
                                //  Toast.makeText(getActivity(), "PDF saved", Toast.LENGTH_LONG).show();
                                String pdfFileName = getFileNameFromUri(savedUri);   // ← GET FILE NAME
                                binding.pdfName.setText(pdfFileName);
                                // 3️⃣ Use Base64
                                if (pdfFileBase642 != null) {
                                    Log.d("PDF_BASE64", pdfFileBase642);
                                    // sendToServer(finalBase64);
                                    // copyToClipboard(finalBase64);
                                    // storeInDatabase(finalBase64);
                                }

                                // openPdf(CreateActivity.this, finalUri);
                            } else {
                                Toast.makeText(getActivity(), "PDF creation failed", Toast.LENGTH_LONG).show();
                            }
                        }
                    });

                } catch (final Exception e) {

                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            binding.progressPdf.setVisibility(View.GONE);
                            binding.btnAddpdf.setVisibility(View.VISIBLE);
                            createPdfFlow();
                            // Toast.makeText(CreateActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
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
            Drawable drawable = ContextCompat.getDrawable(getActivity(), drawableResId);
            if (drawable == null) {
                //Log.e(TAG, "drawableToBitmap: drawable is null for resId=" + drawableResId);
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
        String pwd = generatePassword(32);

        userPassword = pwd;                       // password required to open
        final String ownerPassword = pwd;   // should be strong & different


//        ClipboardManager clipboard = (ClipboardManager) getActivity().getSystemService(Context.CLIPBOARD_SERVICE);
//        ClipData clip = ClipData.newPlainText("Password", userPassword);
//        clipboard.setPrimaryClip(clip);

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
            //  Log.w(TAG, "AES-256 not available, falling back to AES-128", e256);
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
                //Log.e(TAG, "Failed adding logo to PDF", e);
                // continue without logo
            }
        } else {
            // Log.w(TAG, "createPdfWithCenteredLogo: logoBitmap is null, skipping logo");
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
        Paragraph announcementHeading = new Paragraph();
        announcementHeading.add(new Chunk("We’re excited to announce the results for ", normalFont));
        announcementHeading.add(new Chunk(binding.editName.getText().toString(), boldFont)); // Title bold
        announcementHeading.add(new Chunk(" conducted on ", normalFont));
        announcementHeading.add(new Chunk(binding.editDate.getText().toString(), boldFont)); // Start date bold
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
        String otpGenerate = generateNumericPassword(4);

        String otp = otpGenerate;

        winningNumber = otpGenerate;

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

            // Add as a single cell so wrapping and sxpacing work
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
            // Log.e(TAG, "Failed to draw bottom info box", e);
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

    private String generatePassword(int length) {
        if (length <= 0) return "";

        // Ensure at least one digit and one symbol included
        List<Character> chars = new ArrayList<>(length);

        // Add one digit
        chars.add(randomCharFrom(DIGITS));
        // Add one symbol
        chars.add(randomCharFrom(SYMBOLS));
        // Fill the remaining with random chars from ALL
        for (int i = 2; i < length; i++) {
            chars.add(randomCharFrom(ALL));
        }

        // Shuffle to avoid predictable placement of digit/symbol
        Collections.shuffle(chars, random);

        // Build string
        StringBuilder sb = new StringBuilder(length);
        for (char c : chars) sb.append(c);
        return sb.toString();
    }

    private String generateNumericPassword(int length) {
        if (length <= 0) return "";

        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(DIGITS.charAt(random.nextInt(DIGITS.length())));
        }
        return sb.toString();
    }

    private String generateVerifyCode(int length) {
        if (length <= 0) return "";

        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(DIGITS.charAt(random.nextInt(DIGITS.length())));
        }
        return sb.toString();
    }

    private char randomCharFrom(String pool) {
        int idx = random.nextInt(pool.length());
        return pool.charAt(idx);
    }


    private String getBase64FromUri(Uri uri) throws Exception {
        InputStream is = getActivity().getContentResolver().openInputStream(uri);
        byte[] pdfBytes = readAllBytes(is);
        is.close();
        return Base64.encodeToString(pdfBytes, Base64.NO_WRAP);
    }


    private void showLanguageDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Choose Languages");

//        builder.setMultiChoiceItems(userLanguage, selectedLanguages, (dialog, which, isChecked) -> {
//            if (isChecked) {
//                if (!langList.contains(which)) {
//                    langList.add(which);
//                }
//            } else {
//                langList.remove(Integer.valueOf(which));
//            }
//        });

//        builder.setMultiChoiceItems(userLanguage, selectedLanguages, null);
//
//        AlertDialog dialog = builder.create();
//        dialog.show();
//
//        ListView listView = dialog.getListView();
//
//        listView.setOnItemClickListener((parent, view, position, id) -> {
//
//            if (position != 0) {
//                listView.setItemChecked(position, selectedLanguages[position]);
//                return;
//            }
//
//            boolean newState = !selectedLanguages[0];
//
//            for (int i = 0; i < selectedLanguages.length; i++) {
//                selectedLanguages[i] = newState;
//                listView.setItemChecked(i, newState);
//            }
//
//            langList.clear();
//            if (newState) {
//                for (int i = 0; i < userLanguage.length; i++) {
//                    langList.add(i);
//                }
//            }
//        });

//        builder.setMultiChoiceItems(userLanguage, selectedLanguages,
//                (dialog, which, isChecked) -> {
//
//                    // If "All" is clicked
//                    if (which == 0) {
//                        for (int i = 0; i < selectedLanguages.length; i++) {
//                            selectedLanguages[i] = isChecked;
//                            ((AlertDialog) dialog).getListView().setItemChecked(i, isChecked);
//                        }
//
//                        langList.clear();
//                        if (isChecked) {
//                            for (int i = 0; i < userLanguage.length; i++) {
//                                langList.add(i);
//                            }
//                        }
//                    }
//                    // If any other language clicked
//                    else {
//                        if (isChecked) {
//                            langList.add(which);
//                        } else {
//                            langList.remove(Integer.valueOf(which));
//                        }
//
//                        // If any item unchecked → uncheck "All"
//                        if (!isChecked) {
//                            selectedLanguages[0] = false;
//                            ((AlertDialog) dialog).getListView().setItemChecked(0, false);
//                            langList.remove(Integer.valueOf(0));
//                        }
//                    }
//                });


//        builder.setPositiveButton("OK", (dialog, which) -> {
//            StringBuilder sb = new StringBuilder();
//            StringBuilder sb2 = new StringBuilder();
//
//            for (int pos : langList) {
//                Log.d("SelectedPos", "User selected index: " + pos);
//
//                languageValue = pos;
//
//            }
//
//            for (int i = 0; i < langList.size(); i++) {
//                int pos = langList.get(i);
//                sb2.append(pos);
//                sb.append(userLanguage[langList.get(i)]);
//                if (i != langList.size() - 1) sb.append(", ");
//                if (i != langList.size() - 1)
//                    sb2.append(",");
//            }
//
//            finalText2 = sb.length() == 0 ? "Choose language" : sb2.toString();
//            // If nothing selected → show hint again
//            String finalText = sb.length() == 0 ? "Choose language" : sb.toString();
//            finalText = finalText.replaceFirst("^All,\\s*", "");
//            if (finalText.equals("Choose language")) {
//                languageValue = 50;
//            }
//            ArrayAdapter<String> adapter = new ArrayAdapter<>(
//                    getActivity(),
//                    android.R.layout.simple_spinner_item,
//                    new String[]{finalText}
//            );
//            binding.languagespinner.setAdapter(adapter);
//        });
//
//        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
//
//        builder.create().show();

        builder.setMultiChoiceItems(userLanguage, selectedLanguages, null);

        builder.setPositiveButton("OK", (dialogInterface, which) -> {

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
            finalText = finalText.replaceFirst("^All,\\s*", "");
            if (finalText.equals("Choose language")) {
                languageValue = 50;
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    getActivity(),
                    android.R.layout.simple_spinner_item,
                    new String[]{finalText}
            );
            binding.languagespinner.setAdapter(adapter);
//            StringBuilder sb = new StringBuilder();
//            StringBuilder sb2 = new StringBuilder();
//
//            for (int i = 0; i < langList.size(); i++) {
//                int pos = langList.get(i);
//                sb.append(userLanguage[pos]);
//                sb2.append(pos);
//
//                if (i != langList.size() - 1) {
//                    sb.append(", ");
//                    sb2.append(",");
//                }
//            }
//
//            finalText2 = sb.length() == 0 ? "Choose language" : sb2.toString();
//            String finalText = sb.length() == 0 ? "Choose language" : sb.toString();
//            finalText = finalText.replaceFirst("^All,\\s*", "");
//
//            if (finalText.equals("Choose language")) {
//                languageValue = 50;
//            }
//
//            ArrayAdapter<String> adapter = new ArrayAdapter<>(
//                    getActivity(),
//                    android.R.layout.simple_spinner_item,
//                    new String[]{finalText}
//            );
//            binding.languagespinner.setAdapter(adapter);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

// 🔥 HANDLE CLICKS PROPERLY HERE
        ListView listView = dialog.getListView();

        listView.setOnItemClickListener((parent, view, position, id) -> {

            // ❌ Block clicks except "All"
            if (position != 0) {
                listView.setItemChecked(position, selectedLanguages[position]);
                return;
            }

            // ✅ Toggle all
            boolean newState = !selectedLanguages[0];

            for (int i = 0; i < selectedLanguages.length; i++) {
                selectedLanguages[i] = newState;
                listView.setItemChecked(i, newState);
            }

            langList.clear();
            if (newState) {
                for (int i = 0; i < userLanguage.length; i++) {
                    langList.add(i);
                }
            }
        });

    }


    private void validateDateTimeIfReady() {
        // Only validate when both date and time are selected
        if (selectedDateMillis == null || selectedHour == null || selectedMinute == null) {
            return;
        }

        // Build full DateTime from picked date + time
        Calendar selectedCal = Calendar.getInstance();
        selectedCal.setTimeInMillis(selectedDateMillis);
        selectedCal.set(Calendar.HOUR_OF_DAY, selectedHour);
        selectedCal.set(Calendar.MINUTE, selectedMinute);
        selectedCal.set(Calendar.SECOND, 0);
        selectedCal.set(Calendar.MILLISECOND, 0);

        long now = System.currentTimeMillis();
        long selectedMillis = selectedCal.getTimeInMillis();

        // Condition A: selected time must be >= current time
        if (selectedMillis < now) {
            showErrorMessage("Selected date & time cannot be in the past!");
            binding.editDate.setText("");
            binding.editTime.setText("");
            return;
        }

        // Condition B: selected time must be within 3 days
        long maxAllowed = now + (3L * 24 * 60 * 60 * 1000); // now + 3 days

        if (selectedMillis > maxAllowed) {
            showErrorMessage("Date & time must be within 3 days from now!");
            binding.editDate.setText("");
            binding.editTime.setText("");
            return;
        }

        // If both conditions pass → valid
        // Toast.makeText(this, "Date & time is valid!", Toast.LENGTH_SHORT).show();
    }


    private void startPreview() {
        String url = binding.editChannellink.getText().toString().trim();

        binding.alertLink.alertVerifyLink.setVisibility(View.VISIBLE);
        binding.alertLink.alertVerifyLinkTxt.setText("Verifying the link");
        binding.alertLink.alertVerifyLinkDesc.setText("Please wait while we are verifying your channel link.");
        hideKeyboard();

        //       previewContainer.setVisibility(View.GONE);

        LinkPreviewCallback callback = new LinkPreviewCallback() {
            @Override
            public void onPre() {
                // Already showing progress; nothing extra here
            }

            @Override
            public void onPos(final SourceContent sourceContent, boolean isNull) {


                // This callback runs on a background thread – switch to UI thread
                getActivity().runOnUiThread(() -> {
                    //progress.setVisibility(View.GONE);

                    if (isNull || sourceContent == null || sourceContent.getFinalUrl() == null) {
                        showErrorMessage("Invalid Channel Link");
                        binding.editChannellink.setText("");
                        binding.alertLink.alertVerifyLink.setVisibility(View.VISIBLE);
                        return;
                    }



                    //          previewContainer.setVisibility(View.VISIBLE);

                    String tvTitle = (sourceContent.getTitle());
                    String editName = binding.editName.getText().toString();


//                    if (editName != null && !editName.trim().isEmpty() &&
//                            tvTitle.toLowerCase().contains(editName.toLowerCase())) {
//                        // System.out.println("Match found!");
//                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
//
//                    }else{
//                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
//                        showErrorMessage("Invalid Channel Name");
//                        binding.editChannellink.setText("");
//
//                    }



                    if (sourceContent.getImages() != null
                            && !sourceContent.getImages().isEmpty()) {
                        channelimageLink = sourceContent.getImages().get(0);
                        String getLink = channelimageLink;
                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                        if(radioString.equals("0")){
                            callLinkCheck(binding.editChannellink.getText().toString());
                        }

                    } else {
                        // ivPreviewImage.setImageResource(R.drawable.ic_launcher_foreground);
                    }




                    //                    tvDescription.setText(sourceContent.getDescription());
//                    tvUrl.setText(sourceContent.getFinalUrl());


                });

            }
        };

        // This does the network work in background for you:
        //Assured Call | Direct
        textCrawler.makePreview(callback, url);
    }

    private void startPreviewDirect() {
        String url = binding.editChannellink.getText().toString().trim();

        binding.alertLink.alertVerifyLink.setVisibility(View.VISIBLE);
        binding.alertLink.alertVerifyLinkTxt.setText("Verifying the link");
        binding.alertLink.alertVerifyLinkDesc.setText("Please wait while we are verifying your channel link.");
        hideKeyboard();

        //       previewContainer.setVisibility(View.GONE);

        LinkPreviewCallback callback = new LinkPreviewCallback() {
            @Override
            public void onPre() {
                // Already showing progress; nothing extra here
            }

            @Override
            public void onPos(final SourceContent sourceContent, boolean isNull) {


                // This callback runs on a background thread – switch to UI thread
                getActivity().runOnUiThread(() -> {
                    //progress.setVisibility(View.GONE);

                    if (isNull || sourceContent == null || sourceContent.getFinalUrl() == null) {
                        showErrorMessage("Invalid Channel Link");
                        binding.editChannellink.setText("");
                        binding.alertLink.alertVerifyLink.setVisibility(View.VISIBLE);
                        return;
                    }



                    //          previewContainer.setVisibility(View.VISIBLE);

                    String tvTitle = (sourceContent.getTitle());
                    String editName = binding.editName.getText().toString();


//                    if (editName != null && !editName.trim().isEmpty() &&
//                            tvTitle.toLowerCase().contains(editName.toLowerCase())) {
//                        // System.out.println("Match found!");
//                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
//
//                    }else{
//
//                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
//                        showErrorMessage("Invalid Channel Name");
//                        binding.editChannellink.setText("");
//
//                    }



                    if (sourceContent.getImages() != null
                            && !sourceContent.getImages().isEmpty()) {
                        channelimageLink = sourceContent.getImages().get(0);
                        String getLink = channelimageLink;
                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                        callLinkCheck(binding.editChannellink.getText().toString());
                    } else {
                        // ivPreviewImage.setImageResource(R.drawable.ic_launcher_foreground);
                    }




                    //                    tvDescription.setText(sourceContent.getDescription());
//                    tvUrl.setText(sourceContent.getFinalUrl());


                });

            }
        };

        // This does the network work in background for you:
        textCrawler.makePreview(callback, url);
    }


    private void startPostPreview(String getpostLink) {
        String url =getpostLink;

//        SharedPreferences sharedHashTag = getActivity().getSharedPreferences("hashTagCopy", Context.MODE_PRIVATE);
//      String Hashtag  = sharedHashTag.getString("hashtag", "");
        String title2 =binding.hasttagTxt.getText().toString();

        binding.alertLink.alertVerifyLink.setVisibility(View.VISIBLE);
        binding.alertLink.alertVerifyLinkTxt.setText("Verifying the post");
        binding.alertLink.alertVerifyLinkDesc.setText("Please wait while we are verifying your post link.");

        hideKeyboard();


        //       previewContainer.setVisibility(View.GONE);

        LinkPreviewCallback callback = new LinkPreviewCallback() {
            @Override
            public void onPre() {
                // Already showing progress; nothing extra here
            }

            @Override
            public void onPos(final SourceContent sourceContent, boolean isNull) {
                // This callback runs on a background thread – switch to UI thread
                getActivity().runOnUiThread(() -> {

                    if (isNull || sourceContent == null || sourceContent.getFinalUrl() == null) {
                        showErrorMessage("• Enter the correct post link\n• Add tags in starting line of the description, NOT in the bottom/end");

                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                        binding.postVerify.setVisibility(View.GONE);
                        binding.editPostverify.setText("");
                        return;
                    }
                    // Laughing Colours
                    String getTitle= sourceContent.getTitle();
                    String getName= binding.editName.getText().toString().toLowerCase();


                    if (getName != null && !getName.trim().isEmpty() &&
                            getTitle.toLowerCase().contains(getName.toLowerCase())) {
                        // System.out.println("Match found!");
                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                        if (getTitle.toLowerCase().contains(title2.toLowerCase())) {


                            binding.btnPostverify.setVisibility(View.GONE);
                            binding.editPostverify.setFocusable(false);
                            binding.editPostverify.setClickable(false);
                            binding.postVerify.setVisibility(View.VISIBLE);

                            if(radioString.equals("0")){
                                verifyPostLink = "1";

                            }else{
                                verifyPostLink = "2";
                            }


                        }else{
                            showErrorMessage("Invalid post link");
                            // Toast.makeText(getActivity(),"Not Matched", Toast.LENGTH_SHORT).show();
                            binding.btnPostverify.setVisibility(View.VISIBLE);
                            binding.postVerify.setVisibility(View.GONE);
                            binding.editPostverify.setText("");

                        }

                    } else {

                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                        showErrorMessage("Invalid Channel Name");
                        binding.editPostverify.setText("");

                    }




                    binding.alertLink.alertVerifyLink.setVisibility(View.GONE);


                });
            }
        };

        // This does the network work in background for you:
        textCrawler.makePreview(callback, url);
    }

    private void start2XPreview(String CHANNEL_TYPE) {

        String url = binding.alertaddChannel.addChannellink.getText().toString().trim();

        binding.alertLink.alertVerifyLink.setVisibility(View.VISIBLE);
        binding.alertLink.alertVerifyLinkTxt.setText("Verifying the link");
        binding.alertLink.alertVerifyLinkDesc.setText("Please wait while we are verifying your channel link.");
        hideKeyboard();

        //       previewContainer.setVisibility(View.GONE);

        LinkPreviewCallback callback = new LinkPreviewCallback() {
            @Override
            public void onPre() {
                // Already showing progress; nothing extra here
            }

            @Override
            public void onPos(final SourceContent sourceContent, boolean isNull) {


                // This callback runs on a background thread – switch to UI thread
                getActivity().runOnUiThread(() -> {
                    //progress.setVisibility(View.GONE);

                    if (isNull || sourceContent == null || sourceContent.getFinalUrl() == null) {
                        showErrorMessage("Invalid Channel Link");
                        binding.alertaddChannel.addChannellink.setText("");
                        binding.alertaddChannel.addChannelLink.setVisibility(View.VISIBLE);
                        //  binding.channelType.setSelection(0);
                        return;
                    }



                    //          previewContainer.setVisibility(View.VISIBLE);

                    String tvTitle = (sourceContent.getTitle());
                    String editName = binding.editName.getText().toString();
                    String editDesc = sourceContent.getDescription();

                    if(CHANNEL_TYPE.equals("0")){



                        binding.editChannellink.setText(url);
                        binding.editChannellink.setFocusable(false);
                        binding.editChannellink.setClickable(false);
                        binding.editChannellink.setLongClickable(false);

                    }else{


                        Pattern pattern = Pattern.compile("([\\d,]+(?:\\.\\d+)?)([MK]?)\\sFollowers");
                        Matcher matcher = pattern.matcher(editDesc);

                        if (matcher.find()) {
                            String number = matcher.group(1).replace(",", ""); // removes commas
                            String suffix = matcher.group(2);                  // M or K (if any)

                            double value = Double.parseDouble(number);

                            double followers;

                            if ("M".equals(suffix)) {
                                followers = value * 1_000_000;
                            } else if ("K".equals(suffix)) {
                                followers = value * 1_000;
                            } else {
                                followers = value;
                            }

                            // multiply by 2
                            followers = followers * 2;

                            long finalFollowers = (long) followers;

                            //System.out.println(finalFollowers);

                            followerGetCount = String.valueOf(finalFollowers);
                            //Toast.makeText(getActivity(), followerGetCount, Toast.LENGTH_SHORT).show();
                            binding.textInputPrize.setHint("Followers Required ("+followerGetCount+")");

                            binding.textInputTitle.setHint("Enter Prize Value  (Min ₹25)");

                            binding.editChannellink.setText(url);
                            binding.editChannellink.setFocusable(false);
                            binding.editChannellink.setClickable(false);
                            binding.editChannellink.setLongClickable(false);

                            binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                            binding.alertaddChannel.addChannellink.setText("");
                            binding.alertaddChannel.addChannelLink.setVisibility(View.GONE);

                            callLinkCheck(binding.editChannellink.getText().toString());
                            //  verifyPostLink = "2";
                        }else {

                            binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                            showErrorMessage("Invalid Channel Link");
                            binding.alertaddChannel.addChannellink.setText("");
                            binding.alertaddChannel.addChannelLink.setVisibility(View.VISIBLE);
                            //  binding.channelType.setSelection(0);

                        }

                    }





                    if (sourceContent.getImages() != null
                            && !sourceContent.getImages().isEmpty()) {
                        channelimageLink = sourceContent.getImages().get(0);
                        String getLink = channelimageLink;
                        binding.alertaddChannel.addChannellink.setText("");
                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                        if(CHANNEL_TYPE.equals("0")){
                            fetchSubscriberCount();

                            callLinkCheck(binding.editChannellink.getText().toString());
                        }

                    } else {
                        //   binding.channelType.setSelection(0);
                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                        showErrorMessage("Invalid Channel Link");
                        binding.alertaddChannel.addChannellink.setText("");
                        binding.alertaddChannel.addChannelLink.setVisibility(View.VISIBLE);
                    }

                    // tvDescription.setText(sourceContent.getDescription());
//                    tvUrl.setText(sourceContent.getFinalUrl());


                });

            }
        };

        // This does the network work in background for you:
        //2xFollowers
        textCrawler.makePreview(callback, url);
    }



    private void fetchSubscriberCount() {
        String url = "https://www.googleapis.com/youtube/v3/channels"
                + "?part=statistics"
                + "&forHandle=" + channelIDVALUE
                + "&key=" + API_KEY;

        RequestQueue queue = Volley.newRequestQueue(getActivity());

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            JSONObject channel = response.getJSONArray("items")
                                    .getJSONObject(0);
                            JSONObject stats = channel.getJSONObject("statistics");

                            String follower =  stats.getString("subscriberCount");
                            int followerCount;
                          if(follower.equals("0")){
                              followerCount  = 1;
                          }else{
                              followerCount  = Integer.parseInt(follower) * 2;

                          }
                            followerGetCount = String.valueOf(followerCount);

                            binding.textInputPrize.setHint("Subscriber Required ("+followerGetCount+")");

                            binding.textInputTitle.setHint("Enter Prize Value");

                            binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                            binding.alertaddChannel.addChannellink.setText("");
                            binding.alertaddChannel.addChannelLink.setVisibility(View.GONE);
                            // verifyPostLink = "2";

                            // Log.d(TAG, "Subscribers: " + subCount);
                            // You can update UI with subCount here

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);
                        showErrorMessage("Invalid Channel Link");
                        binding.alertaddChannel.addChannellink.setText("");
                        binding.alertaddChannel.addChannelLink.setVisibility(View.VISIBLE);

                    }
                });

        queue.add(request);
    }




    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.editName.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editDate.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editTime.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editPrize.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editTitle.getWindowToken(), 0);
            imm.hideSoftInputFromWindow(binding.editChannellink.getWindowToken(), 0);
            //  imm.hideSoftInputFromWindow(binding.editTitle.getWindowToken(), 0);
        }
    }

    private void callLinkCheck(String linkUrl) {

        APICheckLink apiCheckLink = new APICheckLink();
        apiCheckLink.checkLinkStatus(linkUrl, new APICheckLink.AuthResponseCallback() {
            @Override
            public void onSuccess() {
                isFirstTime = "0";
            }

            @Override
            public void onError(String errorCode) {
                // binding.congratsLayout.setVisibility(View.VISIBLE);
                isFirstTime = "1";
            }
        });

    }


    @Override
    public void onResume() {
        super.onResume();
        binding.progressLink.setVisibility(View.GONE);
        binding.btnPostverify.setVisibility(View.VISIBLE);
    }


    @Override
    public void onPause() {
        mCodeScanner.releaseResources();
        super.onPause();
    }

    private byte[] getBytesImg(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];

        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }

        return byteBuffer.toByteArray();
    }

}
