package com.trezzo.giveaway.views.fragment;

import static android.app.Activity.RESULT_OK;
import static com.google.firebase.inappmessaging.internal.Logging.TAG;

import android.Manifest;
import android.annotation.SuppressLint;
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
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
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
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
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
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.Priority;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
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
import com.trezzo.giveaway.controllers.APICheckUser;
import com.trezzo.giveaway.controllers.APICreateGiveaway;
import com.trezzo.giveaway.controllers.APICreateGiveawaySpecial;
import com.trezzo.giveaway.controllers.APICreateGiveawaySuper;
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
import java.util.Map;
import java.util.Random;
import java.util.UUID;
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

    String gmailStatus = "0";
    String gmailValue;
    private String imageBase64 = null;
    private String imageFileName = null;
    private String imgExtension = null;

    private String userNameQr;

    int locationisFirstTime = 0;

    private ActivityResultLauncher<String[]> pickPdfLauncher;


    String chooseLanguage = "1";
    private String[] userLanguage = {
            "All","Hindi", "English",
            "Bengali", "Tamil",
            "Telugu", "Marathi", "Gujarati",
            "Kannada", "Malayalam", "Punjabi", "Assamese", "Manipuri"
    };

    boolean[] selectedLanguages = new boolean[userLanguage.length];

    private String[] userLanguage2 = {
            "Food & Dining", "Grocery & Daily Needs",
            "Electronics & Mobiles", "Fashion & Accessories",
            "Health & Pharmacy", "Home Services", "Automobiles",
            "Beauty & Personal Care", "Education & Training", "Entertainment & Leisure", "Home, Furniture & Hardware", "Financial, Legal & Real Estate",
            "Gifts, Stationery & Printing","Pet Shops & Services","Travel & Transport"
    };

    boolean[] selectedLanguages2 = new boolean[userLanguage2.length];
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

    String prizeWorthCash="0";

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
    private ActivityResultLauncher<String> cameraPermissionLauncher2;

    private Uri photoUri;
    private String currentPhotoPath,isFisrtTimeGet,backendisFisrtTimeGet;

    private  APIProfile apiProfile;

    private ActivityResultLauncher<String> locationPermissionLauncher;

    private  String verfiedSpecial = "0";

    int PERMISSION_ID = 44;
    private static final int REQUEST_GALLERY = 200;


    static String latitudeTextView;
    String longitTextView;

    //LOCATION
    private static final String TAG = "LocationActivity";

    // SharedPreferences keys
    private static final String PREFS_NAME     = "location_prefs";
    private static final String KEY_LATITUDE   = "last_latitude";
    private static final String KEY_LONGITUDE  = "last_longitude";
    private static final String KEY_ACCURACY   = "last_accuracy";
    private static final String KEY_PROVIDER   = "last_provider";
    private static final String KEY_TIMESTAMP  = "last_timestamp";
    private static final double NO_VALUE       = Double.MIN_VALUE;

    private LocationManager locationManager;
    private FusedLocationProviderClient fusedLocationClient;
    private SettingsClient settingsClient;
    private SharedPreferences           prefs;

    private boolean preciseGranted = false;
    private boolean isListening    = false;

    private static final long  MIN_TIME_MS = 500;
    private static final float MIN_DIST_M  = 0;
    private static final long  TIMEOUT_MS  = 60_000;

    private final Handler  timeoutHandler = new Handler(Looper.getMainLooper());
    private Runnable       timeoutRunnable;

    // =========================================================================
    // Location Listeners
    // =========================================================================
    private final LocationListener gpsListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            Log.d(TAG, "GPS: " + location.getLatitude() + ", " + location.getLongitude());
            handleLocationReceived(location);
        }
        @Override public void onProviderEnabled(@NonNull String p)  { setStatus("📡 GPS enabled — locking…"); }
        @Override public void onProviderDisabled(@NonNull String p) { setStatus("⚠ GPS disabled."); }
        @Override public void onStatusChanged(String p, int s, Bundle e) {}
    };

    private final LocationListener networkListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            Log.d(TAG, "Network: " + location.getLatitude() + ", " + location.getLongitude());
            handleLocationReceived(location);
        }
        @Override public void onProviderEnabled(@NonNull String p)  {}
        @Override public void onProviderDisabled(@NonNull String p) {}
        @Override public void onStatusChanged(String p, int s, Bundle e) {}
    };

    // =========================================================================
    // Launchers
    // =========================================================================
    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    this::handlePermissionResult
            );

    private final ActivityResultLauncher<IntentSenderRequest> gpsResolutionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartIntentSenderForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            setStatus("GPS enabled ✓  Acquiring fix…");
                            startListening();
                        } else {
                            //btnGetLocation.setEnabled(true);
                            setStatus("GPS not enabled.");
                            showGpsManualDialog();
                        }
                    }
            );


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

        cameraPermissionLauncher2 =
                registerForActivityResult(
                        new ActivityResultContracts.RequestPermission(),
                        isGranted -> {

                            if (isGranted) {

                                Toast.makeText(getContext(),
                                        "Camera Permission Granted ✅",
                                        Toast.LENGTH_SHORT).show();

                                openGallery();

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
        selectedLanguages2 = new boolean[userLanguage2.length];

// Select all by default
//        for (int i = 0; i < selectedLanguages.length; i++) {
//            selectedLanguages[i] = true;
//        }

// Fill langList with all indexes
//        langList.clear();
//        for (int i = 0; i < userLanguage.length; i++) {
//            langList.add(i);
//        }

        binding.languagespinner.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                showLanguageDialog();
            }
            return true; // prevents default spinner dropdown
        });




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



        binding.btnAddloc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(radioString.equals("3")){

                  if (binding.editUserLimit.getText().toString().isEmpty()) {
                        binding.textInputUserLimit.setError("UserLimit is required");
                        binding.textInputUserLimit.requestFocus();

                    }else{
                      binding.progressloc.setVisibility(View.VISIBLE);
                      binding.btnAddloc.setVisibility(View.GONE);

                      //LOCATION
                      checkPermissionAndProceed();
                  }


                }else{

                    String[] options = {"Auto Fetch Location", "Add Location Manually"};

                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                    builder.setTitle("Enable GPS");

                    builder.setItems(options, (dialog, which) -> {
                        if (which == 0) {

                            binding.progressloc.setVisibility(View.VISIBLE);
                            binding.btnAddloc.setVisibility(View.GONE);

                            //LOCATION
                            checkPermissionAndProceed();

                        } else {

                            binding.alertlocationGPS.alertLocationlay.setVisibility(View.VISIBLE);

                        }
                    });

                    builder.show();
                }



            }
        });

        binding.alertlocationGPS.alertLocationClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.alertlocationGPS.alertLocationlay.setVisibility(View.GONE);
            }
        });

        binding.alertlocationGPS.btnAddLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String latInput = binding.alertlocationGPS.editLatitude.getText().toString().trim();
                String logInput = binding.alertlocationGPS.editLongitude.getText().toString().trim();


                if (!isValidLatitude(latInput)) {
                    binding.alertlocationGPS.textInputLatitude.setError("Invalid latitude");
                    binding.alertlocationGPS.textInputLatitude.requestFocus();
                } else if (!isValidLatitude(logInput)) {
                    binding.alertlocationGPS.textInputLongitude.setError("Invalid longitude");
                    binding.alertlocationGPS.textInputLongitude.requestFocus();
                } else {

                   latitudeTextView = binding.alertlocationGPS.editLatitude.getText().toString();
                   longitTextView = binding.alertlocationGPS.editLongitude.getText().toString();
                   binding.alertlocationGPS.alertLocationlay.setVisibility(View.GONE);
                    binding.addLocation.setText("Location Enabled");
                    binding.addLocation.setTextColor(Color.parseColor("#1E88E5"));
                    binding.progressloc.setVisibility(View.GONE);
                    binding.locCheck.setVisibility(View.VISIBLE);

                }

            }
        });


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

        binding.editEmailid.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputEmailId.setError(null);
                binding.textInputEmailId.setErrorEnabled(false);
                binding.btnVerifymail.setVisibility(View.VISIBLE);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.editUserLimit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputUserLimit.setError(null);
                binding.textInputUserLimit.setErrorEnabled(false);
                String text = s.toString().trim();

                if (text.isEmpty()) {
                    // Reset values when input is empty
                    binding.qrCreatorwinning.setText("₹0");
                    binding.qrPrizevalue.setText("₹0");
                    binding.qrUserlimit.setText("Max. 0 participants allowed");
                    binding.qrUserlimit2.setText("Max. 0 participants allowed");
                    binding.checkboxRegular.setVisibility(View.GONE);
                    return;
                }

                if(binding.addLocation.getText().toString().equals("Location Enabled")){


                    try {
                      //  int userLimit = Integer.parseInt(text);

                        float distanceKm = calculateDistance();

                        String userLimitData = text;

                        SharedPreferences sharedDistance = getContext().getSharedPreferences("distancekm", Context.MODE_PRIVATE);
                        String distanceKMS  = sharedDistance.getString("distance", "");
                        String creatorRange  = sharedDistance.getString("creatorRange", "");
                        String creatorOther  = sharedDistance.getString("creatorOther", "");

                        String winnerRange  = sharedDistance.getString("winnerRange", "");
                        String winnerOther  = sharedDistance.getString("winnerOther", "");





                        float distanceKm2 = Float.parseFloat(distanceKMS);




                        if (distanceKm < distanceKm2) {

                            int calcualteCreator = Integer.parseInt(userLimitData) * Integer.parseInt(creatorRange);
                            int calcualteWinning = Integer.parseInt(userLimitData) * Integer.parseInt(winnerRange);


                            binding.alertpromReg.winRegTxt.setText("₹"+String.valueOf(calcualteWinning));
                            binding.alertpromReg.youRegTxt.setText("₹"+String.valueOf(calcualteCreator));


                        } else {

                            int calcualteCreator = Integer.parseInt(userLimitData) * Integer.parseInt(creatorOther);
                            int calcualteWinning = Integer.parseInt(userLimitData) * Integer.parseInt(winnerOther);


                            binding.alertpromReg.winRegTxt.setText("₹"+String.valueOf(calcualteWinning));
                            binding.alertpromReg.youRegTxt.setText("₹"+String.valueOf(calcualteCreator));


                            binding.specialCreator.setVisibility(View.GONE);


                        }



                    } catch (NumberFormatException e) {
                        binding.textInputUserLimit.setError("Enter a valid number");
                    }

                }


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


        binding.editPrizeWorth.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputWorth.setError(null);
                binding.textInputWorth.setErrorEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable s) {
                int length = s.length();
                String text = s.toString().trim();

                if (text.isEmpty()) {
                    // binding.textInputTitle.setError("Field cannot be empty");
                    return;
                }else{

                    if (length == 0) {
                        binding.editPrizeWorth.setError(null); // Clear error
                    } else if (length< 8 || length >20) {


                            binding.textInputWorth.setError("Prize Name min 8 to 20");
                            binding.textInputWorth.requestFocus();


                    } else {
                        binding.editPrizeWorth.setError(null); // Clear error
                    }
                }



            }
        });

        binding.editVisitor.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.textInputVisitor.setError(null);
                binding.textInputVisitor.setErrorEnabled(false);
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
                    binding.editTitle.setText("");

                    binding.alertpromReg.winRegTxt.setText("");
                    binding.alertpromReg.youRegTxt.setText("");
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
                                        binding.textInputPrize.setError("Enter value below your available balance: ₹"+availbalance);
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

                        if(binding.editChannellink.getText().toString().isEmpty()){

                            binding.alertaddChannel.addChannelLink.setVisibility(View.VISIBLE);
                            hideKeyboard();
                            binding.editPrize.setText("");

                        }else{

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





                    }else if(radioString.equals("4")){

                        if(binding.editChannellink.getText().toString().isEmpty()){

                            binding.alertaddChannel.addChannelLink.setVisibility(View.VISIBLE);
                            hideKeyboard();
                            binding.editPrize.setText("");
                            binding.editTitle.setText("");

                            binding.alertpromReg.winRegTxt.setText("");
                            binding.alertpromReg.youRegTxt.setText("");

                        }else{

                            binding.editTitle.setText(text);
                            binding.textInputTitle.setEnabled(false);
                            binding.textInputTitle.setClickable(false);
                            binding.textInputTitle.setFocusable(false);

                            binding.promotionClaims.setVisibility(View.VISIBLE);

                            binding.alertpromReg.winRegTxt.setText("₹"+text);
                            binding.alertpromReg.youRegTxt.setText("₹"+text);

                          //  int calcualteSPcl = Integer.parseInt(text) * 10;

                        }



//                        binding.alertpromSpcl.winSpclTxt.setText(String.valueOf(calcualteSPcl));
//                        binding.alertpromSpcl.youSpclTxt.setText(String.valueOf(calcualteSPcl));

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

//
//                            int length2 = Integer.parseInt(text);
//                            int prizeValue = Integer.parseInt(binding.editPrize.getText().toString());

                            if (length == 0) {
                                binding.editTitle.setError(null); // Clear error
                            //}

//                            else if (length2>prizeValue) {
//                                binding.editTitle.setError("Prize value below "+ binding.editPrize.getText().toString());
//                                binding.editTitle.setText("");

                            } else {
                                binding.editTitle.setError(null); // Clear error
                            }



                        }



                    }else{

                        if(radioString.equals("4")){

                            if (length == 0) {
                                binding.editTitle.setError(null); // Clear error
                            }

                        }else{

                            if (length == 0) {
                                binding.editTitle.setError(null); // Clear error
//                            } else if (length < 8 || length > 20) {
//                                binding.editTitle.setError("Prize detail min 8 to 20");
                            } else {
                                binding.editTitle.setError(null); // Clear error
                            }

                        }


                    }



                }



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


//                            int length2 = Integer.parseInt(text);
//                            int prizeValue = Integer.parseInt(binding.editPrize.getText().toString());

                            if (length == 0) {
                                binding.editTitle.setError(null); // Clear error
//                            }
//
//                            else if (length2>prizeValue) {
//                                binding.editTitle.setError("Prize value below "+ binding.editPrize.getText().toString());
//                                binding.editTitle.setText("");

                            } else {
                                binding.editTitle.setError(null); // Clear error
                            }



                        }



                    }else{

                        if(radioString.equals("4")){
                            if (length == 0) {
                                binding.editTitle.setError(null); // Clear error
                            }
                        }else{
                            if (length == 0) {
                                binding.editTitle.setError(null); // Clear error
//                            } else if (length < 8 || length > 20) {
//                                binding.editTitle.setError("Prize detail min 8 to 20");
                            } else {
                                binding.editTitle.setError(null); // Clear error
                            }
                        }



                    }



                }




            }
        });


        binding.editCondition2.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                int length = s.length();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                int length = s.length();
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = s.length();
                String input = s.toString().trim();

                if (input.length() < 15) {
                    binding.editCondition2.setError("Minimum 15 characters required");
                    binding.editCondition2.requestFocus();
                } else if (input.length() > 50) {
                    binding.editCondition2.setError("Maximum 50 characters allowed");
                    binding.editCondition2.requestFocus();
                } else {
                    binding.editCondition2.setError(null);
                  //  binding.editCondition2.setErrorEnabled(false);
                }

            }
        });


        binding.editCondition3.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                int length = s.length();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                int length = s.length();
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = s.length();
                String input = s.toString().trim();

                if (input.length() < 15) {
                    binding.editCondition3.setError("Minimum 15 characters required");
                    binding.editCondition3.requestFocus();
                } else if (input.length() > 50) {
                    binding.editCondition3.setError("Maximum 50 characters allowed");
                    binding.editCondition3.requestFocus();
                } else {
                    binding.editCondition3.setError(null);
                    //  binding.editCondition2.setErrorEnabled(false);
                }

            }
        });

        binding.editCondition4.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                int length = s.length();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                int length = s.length();
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = s.length();
                String input = s.toString().trim();

                if (input.length() < 15) {
                    binding.editCondition4.setError("Minimum 15 characters required");
                    binding.editCondition4.requestFocus();
                } else if (input.length() > 50) {
                    binding.editCondition4.setError("Maximum 50 characters allowed");
                    binding.editCondition4.requestFocus();
                } else {
                    binding.editCondition4.setError(null);
                    //  binding.editCondition2.setErrorEnabled(false);
                }

            }
        });

        binding.editCondition5.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                int length = s.length();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                int length = s.length();
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = s.length();
                String input = s.toString().trim();

                if (input.length() < 15) {
                    binding.editCondition5.setError("Minimum 15 characters required");
                    binding.editCondition5.requestFocus();
                } else if (input.length() > 50) {
                    binding.editCondition5.setError("Maximum 50 characters allowed");
                    binding.editCondition5.requestFocus();
                } else {
                    binding.editCondition5.setError(null);
                    //  binding.editCondition2.setErrorEnabled(false);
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
                        }else if(getValue.equals("5")){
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

                if(radioString.equals("5")){

                    if("1".equals(chooseLanguage)){

                        String[] options = {"Take Photo", "Choose from Gallery"};

                        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                        builder.setTitle("Select Option");

                        builder.setItems(options, (dialog, which) -> {
                            if (which == 0) {

                                if (ContextCompat.checkSelfPermission(requireContext(),
                                        Manifest.permission.CAMERA)
                                        == PackageManager.PERMISSION_GRANTED) {

                                    hideKeyboard();

                                    binding.btnImgupload.setVisibility(View.GONE);
                                    openImagePicker();

                                    binding.progressimg.setVisibility(View.VISIBLE);

                                } else {

                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
                                }


                            } else {

                                if (ContextCompat.checkSelfPermission(requireContext(),
                                        Manifest.permission.CAMERA)
                                        == PackageManager.PERMISSION_GRANTED) {

                                    hideKeyboard();

                                    binding.btnImgupload.setVisibility(View.GONE);
                                    openGallery();

                                    binding.progressimg.setVisibility(View.VISIBLE);

                                } else {

                                    cameraPermissionLauncher2.launch(Manifest.permission.CAMERA);
                                }



                            }
                        });

                        builder.show();

                    }else{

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

                }else{

//                    hideKeyboard();
//
//                    binding.btnImgupload.setVisibility(View.GONE);
//                    openImagePicker();
//
//                    binding.progressimg.setVisibility(View.VISIBLE);

                    String[] options = {"Take Photo", "Choose from Gallery"};

                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                    builder.setTitle("Select Option");

                    builder.setItems(options, (dialog, which) -> {
                        if (which == 0) {

                            if (ContextCompat.checkSelfPermission(requireContext(),
                                    Manifest.permission.CAMERA)
                                    == PackageManager.PERMISSION_GRANTED) {

                                hideKeyboard();

                                binding.btnImgupload.setVisibility(View.GONE);
                                openImagePicker();

                                binding.progressimg.setVisibility(View.VISIBLE);

                            } else {

                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
                            }


                        } else {

                            if (ContextCompat.checkSelfPermission(requireContext(),
                                    Manifest.permission.CAMERA)
                                    == PackageManager.PERMISSION_GRANTED) {

                                hideKeyboard();

                                binding.btnImgupload.setVisibility(View.GONE);
                                openGallery();

                                binding.progressimg.setVisibility(View.VISIBLE);

                            } else {

                                cameraPermissionLauncher2.launch(Manifest.permission.CAMERA);
                            }



                        }
                    });

                    builder.show();

                }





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

        binding.imgCondition1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutCondition2.setVisibility(View.VISIBLE);
                binding.imgCondition1.setVisibility(View.GONE);
            }
        });

        binding.imgCondition2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutCondition3.setVisibility(View.VISIBLE);
                binding.imgCondition2.setVisibility(View.GONE);
            }
        });

        binding.imgCondition3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutCondition4.setVisibility(View.VISIBLE);
                binding.imgCondition3.setVisibility(View.GONE);
            }
        });

        binding.imgCondition4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.layoutCondition5.setVisibility(View.VISIBLE);
                binding.imgCondition4.setVisibility(View.GONE);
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
                    String addLocation = binding.addLocation.getText().toString();
                    String location = binding.editLocation.getText().toString();
                    int selectedId = binding.idRadioGroup.getCheckedRadioButtonId();
                    String  shopLink = binding.editShoplink.getText().toString();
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

                    }else if (addLocation.isEmpty()) {

                        showErrorMessage("Enable GPS Location");

                    }else if (pdfName.isEmpty()) {

                        showErrorMessage("Please generate PDF");

                    }else{

//                        if(backendisFisrtTimeGet.equals("1")){
//                            prizeAmount = binding.qrPrizevalueSpcl.getText().toString().replace("₹", "").trim();
//                            qrUserLimit = binding.qrUserlimitSpcl.getText().toString().replace("₹", "").trim();
//                            qrCreatorWinning = binding.qrCreatorwinningSpcl.getText().toString().replace("₹", "").trim();
//
//                        }else{
//                            prizeAmount = binding.qrPrizevalue.getText().toString().replace("₹", "").trim();
//                            qrUserLimit = binding.qrUserlimit.getText().toString().replace("₹", "").trim();
//                            qrCreatorWinning = binding.qrCreatorwinning.getText().toString().replace("₹", "").trim();
//
//                        }

                        prizeAmount = binding.alertpromReg.winRegTxt.getText().toString().replace("₹", "").trim();
                        qrUserLimit = binding.editUserLimit.getText().toString();
                        qrCreatorWinning = binding.alertpromReg.youRegTxt.getText().toString().replace("₹", "").trim();



                        new AlertDialog.Builder(getContext())
                                .setTitle("Confirm")
                                .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                .setPositiveButton("Create Now", (dialog, which) -> {


                                    binding.layoutLoading.setVisibility(View.VISIBLE);

                                    APICreateGiveawaySuper callSignupBlockApi = new APICreateGiveawaySuper();
                                    callSignupBlockApi.createGiveawaySuper(saveduserID, userNameQr, "20-04-2027" + " " + "22:00", "0,1,2,3,4,5,6,7,8,9,10,11", qrUserLimit, "1", channelLink, winningNumber, userPassword, pdfFileBase64, "1", "₹"+prizeAmount,shopLink, "",channelimageLink,"18",isFirstTime,"1",qrUserLimit,qrCreatorWinning,imageBase64,"png",latitudeTextView,longitTextView,"","","", new APICreateGiveawaySpecial.AuthResponseCallback() {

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

                                            hideKeyboard();
                                            clearFields();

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
                                                Intent intent = requireActivity().getIntent();
                                                requireActivity().overridePendingTransition(0, 0);
                                                requireActivity().finish();
                                                requireActivity().overridePendingTransition(0, 0);
                                                startActivity(intent);
                                                requireActivity().overridePendingTransition(0, 0);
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

                    String getValue = radioString;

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

                        if (channelType == 1) {
                            binding.textInputPrize.setError("No. of participants needed ("+followerGetCount+")");
                            binding.textInputPrize.requestFocus();

                        }else{
                            binding.textInputPrize.setError("No. of participants needed ("+followerGetCount+")");
                            binding.textInputPrize.requestFocus();

                        }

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

                    }else if (channelType == 1) {

                        if (linkSavedValue.equals("") || linkSavedValue.equals("0")) {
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


                        }else{

                            new AlertDialog.Builder(getContext())
                                    .setTitle("Confirm")
                                    .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                    .setPositiveButton("Create Now", (dialog, which) -> {

                                        NumberFormat formatter = NumberFormat.getInstance(new Locale("en", "IN"));
                                        String formattedTitle = formatter.format(Long.parseLong(prizeTitle));

                                        APICreateGiveawayType callSignupBlockApi = new APICreateGiveawayType();
                                        callSignupBlockApi.getCreateGiveaway(saveduserID, userName, "13-04-2027" + " " + "22:00", finalText2, prizeAmount, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, "0", "₹"+prizeAmount, binding.editPostverify.getText().toString(), "",channelimageLink,"17",isFirstTime,"1",prizeAmount,binding.editPrize.getText().toString(), new APICreateGiveawayType.AuthResponseCallback() {

                                            @Override
                                            public void onResponse(String responseCode) {

                                                binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
                                                binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                binding.alertSuGiv.givwaytypetitle.setText("Share this link with your friends to help complete the giveaway and earn your creator reward.");

                                                // binding.alertSuGiv.givwaytypetitle.setText("Share this link or QR code with your friends to help complete the giveaway and earn your creator reward.");
                                                binding.alertSuGiv.givwaytypeNote.setVisibility(View.GONE);
                                                binding.alertSuGiv.givwaytypeheading.setText("Giveaway Created Successfully!");
                                                binding.alertSuGiv.givwaytypebtn.setText("Okay");
                                                binding.editLocation.setText("");
                                                binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.succ_giveaway);
                                                binding.layoutLoading.setVisibility(View.GONE);

                                                hideKeyboard();
                                                clearFields();

                                                // binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.sand_clock);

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

                       else {

                        new AlertDialog.Builder(getContext())
                                .setTitle("Confirm")
                                .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                .setPositiveButton("Create Now", (dialog, which) -> {

                                    NumberFormat formatter = NumberFormat.getInstance(new Locale("en", "IN"));
                                    String formattedTitle = formatter.format(Long.parseLong(prizeTitle));

                                    APICreateGiveawayType callSignupBlockApi = new APICreateGiveawayType();
                                    callSignupBlockApi.getCreateGiveaway(saveduserID, userName, "13-04-2027" + " " + "22:00", finalText2, prizeAmount, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, "0", "₹"+prizeAmount, binding.editPostverify.getText().toString(), "",channelimageLink,"17",isFirstTime,"1",prizeAmount,binding.editPrize.getText().toString(), new APICreateGiveawayType.AuthResponseCallback() {

                                        @Override
                                        public void onResponse(String responseCode) {

                                            binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
                                            binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                            binding.alertSuGiv.givwaytypetitle.setText("Share this link with your friends to help complete the giveaway and earn your creator reward.");

                                            // binding.alertSuGiv.givwaytypetitle.setText("Share this link or QR code with your friends to help complete the giveaway and earn your creator reward.");
                                            binding.alertSuGiv.givwaytypeNote.setVisibility(View.GONE);
                                            binding.alertSuGiv.givwaytypeheading.setText("Giveaway Created Successfully!");
                                            binding.alertSuGiv.givwaytypebtn.setText("Okay");
                                            binding.editLocation.setText("");
                                            binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.succ_giveaway);
                                            binding.layoutLoading.setVisibility(View.GONE);

                                            hideKeyboard();
                                            clearFields();
                                            // binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.sand_clock);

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



                }else if(radioString.equals("5")){


                    String userName = binding.editName.getText().toString();
                    String prizeAmount = binding.editPrize.getText().toString();
                    String visitorValue = binding.editVisitor.getText().toString();
                    int languageSpinner = languageValue;
                    int channelType = binding.channelType.getSelectedItemPosition();
                    String prizeTitle = binding.editTitle.getText().toString().trim();
                    String prizeWorth = binding.editPrizeWorth.getText().toString().trim();
                    String channelLink = binding.editChannellink.getText().toString();

                    String pdfName = binding.pdfName.getText().toString();
                    String addLocation = binding.addLocation.getText().toString();
                    String imageName = binding.uploadImage.getText().toString();
                    String conditionTxt1 =  binding.editCondition1.getText().toString();
                    String conditionTxt =  binding.editCondition1.getText().toString()+"@"+binding.editCondition2.getText().toString()+"@"+binding.editCondition3.getText().toString()+"@"+binding.editCondition4.getText().toString()+"@"+binding.editCondition5.getText().toString();
                    String postVerify = binding.editChannellink.getText().toString();

                    int selectedId = binding.idRadioGroup.getCheckedRadioButtonId();

                    String getValue = radioString;

                    SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                    String linkSavedValue = sharedLinkSave.getString("saved", "");

                    //2X FOLLOWERS

                    if(prizeWorthCash.equals("0")){

                        if (userName.isEmpty()) {
                            binding.textInputName.setError("Shop/Business name is required");
                            binding.textInputName.requestFocus();

                        }else if (gmailStatus.equals("0")) {

                            binding.textInputEmailId.setError("Gmail required");
                            binding.textInputEmailId.requestFocus();
                            binding.locCheckEmail.setVisibility(View.GONE);

                        }else if (visitorValue.length() < 1) {

                            binding.textInputVisitor.setError("Invalid Value");
                            binding.textInputVisitor.requestFocus();

                        } else if (prizeAmount.isEmpty()) {

                            binding.textInputPrize.setError("No. of Customers Required");
                            binding.textInputPrize.requestFocus();

                        } else if (prizeWorth.isEmpty()) {

                            binding.textInputWorth.setError("Prize Details Required");
                            binding.textInputWorth.requestFocus();

                        }else if (prizeTitle.isEmpty()) {

                            binding.textInputTitle.setError("Prize Worth Required");
                            binding.textInputTitle.requestFocus();

                        }

                        else if (languageSpinner == 50) {
                            showErrorMessage("Choose Merchant Categories");
                            // Toast.makeText(getApplicationContext(), "Please select a language", Toast.LENGTH_SHORT).show();
                        }else if (addLocation.isEmpty()) {

                            showErrorMessage("Enable GPS Location");

                        }else if (imageName.isEmpty()) {

                            showErrorMessage("Upload Images");

                        }
                        else if (pdfName.isEmpty()) {

                            showErrorMessage("Please generate PDF");

                        }else if (conditionTxt1.length() < 15) {
                            // Toast.makeText(getContext(), "Minimum 15 characters required", Toast.LENGTH_SHORT).show();
                            binding.editCondition1.setError("Minimum 15 characters required");
                            binding.editCondition1.requestFocus();
                        } else if (conditionTxt1.length() > 50) {
                            // Toast.makeText(getContext(), "Maximum 50 characters allowed", Toast.LENGTH_SHORT).show();

                            binding.editCondition1.setError("Maximum 50 characters allowed");
                            binding.editCondition1.requestFocus();

                        }else {

                            new AlertDialog.Builder(getContext())
                                    .setTitle("Confirm")
                                    .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                    .setPositiveButton("Create Now", (dialog, which) -> {


                                        binding.layoutLoading.setVisibility(View.VISIBLE);
                                        String resultCategory = String.valueOf(Integer.parseInt(finalText2) + 1);
                                        APICreateGiveawaySuper callSignupBlockApi = new APICreateGiveawaySuper();
                                        callSignupBlockApi.createGiveawaySuper(saveduserID, userName, "20-04-2027" + " " + "22:00", "0,1,2,3,4,5,6,7,8,9,10,11", prizeTitle, "1", channelLink, winningNumber, userPassword, pdfFileBase64, "0", prizeWorth, postVerify, conditionTxt,channelimageLink,"20",isFirstTime,"1",prizeAmount,prizeAmount,imageBase64,"png",latitudeTextView,longitTextView,resultCategory,visitorValue,gmailValue, new APICreateGiveawaySpecial.AuthResponseCallback() {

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

                                                binding.editName.setText("");
                                                binding.editPrizeWorth.setText("");
                                                binding.editPrize.setText("");
                                                binding.editTitle.setText("");
                                                binding.editPostverify.setText("");
                                                binding.editEmailid.setText("");
                                                binding.editVisitor.setText("");
                                                binding.editCondition1.setText("");
                                                binding.editCondition2.setText("");
                                                binding.editCondition3.setText("");
                                                binding.editCondition4.setText("");
                                                binding.editCondition5.setText("");

                                                binding.uploadImage.setText("");
                                                binding.pdfName.setText("");
                                                binding.addLocation.setText("");
                                                binding.locCheck.setVisibility(View.GONE);
                                                binding.btnAddloc.setVisibility(View.VISIBLE);
                                                binding.channelType.setSelection(0);

                                                binding.editCondition1.setError(null);
                                                binding.editCondition2.setError(null);
                                                binding.editCondition3.setError(null);
                                                binding.editCondition4.setError(null);
                                                binding.editCondition5.setError(null);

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


                    }else if(prizeWorthCash.equals("1")){

                        if (userName.isEmpty()) {
                            binding.textInputName.setError("Shop/Business name is required");
                            binding.textInputName.requestFocus();

                        }else if (visitorValue.length() < 1) {

                            binding.textInputVisitor.setError("Invalid Value");
                            binding.textInputVisitor.requestFocus();

                        } else if (prizeAmount.isEmpty()) {

                            binding.textInputPrize.setError("No. of Customers Required");
                            binding.textInputPrize.requestFocus();

                        }else if (prizeTitle.isEmpty()) {

                            binding.textInputTitle.setError("Prize Worth Required");
                            binding.textInputTitle.requestFocus();

                        }

                        else if (languageSpinner == 50) {
                            showErrorMessage("Choose Merchant Categories");
                            // Toast.makeText(getApplicationContext(), "Please select a language", Toast.LENGTH_SHORT).show();
                        }else if (addLocation.isEmpty()) {

                            showErrorMessage("Enable GPS Location");

                        }else if (imageName.isEmpty()) {

                            showErrorMessage("Upload Images");

                        }
                        else if (pdfName.isEmpty()) {

                            showErrorMessage("Please generate PDF");

                        }else if (conditionTxt1.length() < 15) {
                            // Toast.makeText(getContext(), "Minimum 15 characters required", Toast.LENGTH_SHORT).show();
                            binding.editCondition1.setError("Minimum 15 characters required");
                            binding.editCondition1.requestFocus();
                        } else if (conditionTxt1.length() > 50) {
                            // Toast.makeText(getContext(), "Maximum 50 characters allowed", Toast.LENGTH_SHORT).show();

                            binding.editCondition1.setError("Maximum 50 characters allowed");
                            binding.editCondition1.requestFocus();

                        }else {

                            new AlertDialog.Builder(getContext())
                                    .setTitle("Confirm")
                                    .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                    .setPositiveButton("Create Now", (dialog, which) -> {


                                        binding.layoutLoading.setVisibility(View.VISIBLE);
                                        String resultCategory = String.valueOf(Integer.parseInt(finalText2) + 1);
                                        APICreateGiveawaySuper callSignupBlockApi = new APICreateGiveawaySuper();
                                        callSignupBlockApi.createGiveawaySuper(saveduserID, userName, "20-04-2027" + " " + "22:00", "0,1,2,3,4,5,6,7,8,9,10,11", prizeTitle, "1", channelLink, winningNumber, userPassword, pdfFileBase64, "0", prizeWorth, postVerify, conditionTxt,channelimageLink,"20",isFirstTime,"1",prizeAmount,prizeAmount,imageBase64,"png",latitudeTextView,longitTextView,resultCategory,visitorValue,gmailValue, new APICreateGiveawaySpecial.AuthResponseCallback() {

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

                                                binding.editName.setText("");
                                                binding.editPrizeWorth.setText("");
                                                binding.editPrize.setText("");
                                                binding.editTitle.setText("");
                                                binding.editPostverify.setText("");
                                                binding.editCondition1.setText("");
                                                binding.editCondition2.setText("");
                                                binding.editCondition3.setText("");
                                                binding.editCondition4.setText("");
                                                binding.editCondition5.setText("");

                                                binding.uploadImage.setText("");
                                                binding.pdfName.setText("");
                                                binding.addLocation.setText("");
                                                binding.locCheck.setVisibility(View.GONE);
                                                binding.btnAddloc.setVisibility(View.VISIBLE);
                                                binding.channelType.setSelection(0);

                                                binding.editCondition1.setError(null);
                                                binding.editCondition2.setError(null);
                                                binding.editCondition3.setError(null);
                                                binding.editCondition4.setError(null);
                                                binding.editCondition5.setError(null);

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



                    }




                }else{

                    String userName = binding.editName.getText().toString();
                    String endDate = binding.editDate.getText().toString();
                    String endTime = binding.editTime.getText().toString();

                    //String value = binding.languagespinner.getSelectedItem().toString();
                    int languageSpinner = languageValue;
                    int channelType = binding.channelType.getSelectedItemPosition();
                    String prizeTitle = binding.editTitle.getText().toString().trim();
                    String prizeWorth = binding.editPrizeWorth.getText().toString().trim();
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
                        String prizeAmount = binding.editTitle.getText().toString();

                        SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                        String linkSavedValue = sharedLinkSave.getString("saved", "");
                        //UN-VERIFIED

                        if(prizeWorthCash.equals("0")){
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
                            }else if (prizeWorth.isEmpty()) {
                                binding.textInputWorth.setError("Prize Detail is required");
                                binding.textInputWorth.requestFocus();
//                        } else if (prizeTitle.length() < 8 || prizeTitle.length() > 20) {
//                            binding.textInputTitle.setError("Prize Name min 8 to 20");
//                            binding.textInputTitle.requestFocus();

                            }else if (prizeAmount.isEmpty()) {
                                binding.textInputTitle.setError("Prize value is required");
                                binding.textInputTitle.requestFocus();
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

                            }else if (channelType == 1) {

                                if (linkSavedValue.equals("")|| linkSavedValue.equals("0")) {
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

                                }else{

                                    new AlertDialog.Builder(getContext())
                                            .setTitle("Confirm")
                                            .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                            .setPositiveButton("Create Now", (dialog, which) -> {


                                                APICreateGiveaway callSignupBlockApi = new APICreateGiveaway();
                                                callSignupBlockApi.getCreateGiveaway(saveduserID, userName, binding.editDate.getText().toString() + " " + binding.editTime.getText().toString(), finalText2, prizeAmount, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, radioString, prizeWorth, binding.editPostverify.getText().toString(), "",channelimageLink,isFirstTime, new APICreateGiveaway.AuthResponseCallback() {

                                                    @Override
                                                    public void onResponse(String responseCode) {

                                                        binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
                                                        binding.alertSuGiv.givwaytypetitle.setText("You must create a Reel/Short/Post about this giveaway within \uD83D\uDD50 1 hour. Otherwise, your submission will be deleted.");
                                                        binding.alertSuGiv.givwaytypeNote.setVisibility(View.VISIBLE);
                                                        binding.alertSuGiv.givwaytypeheading.setText("Giveaway Submitted");
                                                        binding.alertSuGiv.givwaytypebtn.setText("I understand");

                                                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                        binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.sand_clock);

                                                        hideKeyboard();
                                                        clearFields();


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

                            }else {

                                new AlertDialog.Builder(getContext())
                                        .setTitle("Confirm")
                                        .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                        .setPositiveButton("Create Now", (dialog, which) -> {


                                            APICreateGiveaway callSignupBlockApi = new APICreateGiveaway();
                                            callSignupBlockApi.getCreateGiveaway(saveduserID, userName, binding.editDate.getText().toString() + " " + binding.editTime.getText().toString(), finalText2, prizeAmount, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, radioString, prizeWorth, binding.editPostverify.getText().toString(), "",channelimageLink,isFirstTime, new APICreateGiveaway.AuthResponseCallback() {

                                                @Override
                                                public void onResponse(String responseCode) {

                                                    binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
                                                    binding.alertSuGiv.givwaytypetitle.setText("You must create a Reel/Short/Post about this giveaway within \uD83D\uDD50 1 hour. Otherwise, your submission will be deleted.");
                                                    binding.alertSuGiv.givwaytypeNote.setVisibility(View.VISIBLE);
                                                    binding.alertSuGiv.givwaytypeheading.setText("Giveaway Submitted");
                                                    binding.alertSuGiv.givwaytypebtn.setText("I understand");

                                                    binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                    binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.sand_clock);

                                                    hideKeyboard();
                                                    clearFields();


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

                        }else{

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

                            }else if (channelType == 1) {

                                if (linkSavedValue.equals("")|| linkSavedValue.equals("0")) {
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

                                }else{

                                    new AlertDialog.Builder(getContext())
                                            .setTitle("Confirm")
                                            .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                            .setPositiveButton("Create Now", (dialog, which) -> {


                                                APICreateGiveaway callSignupBlockApi = new APICreateGiveaway();
                                                callSignupBlockApi.getCreateGiveaway(saveduserID, userName, binding.editDate.getText().toString() + " " + binding.editTime.getText().toString(), finalText2, prizeAmount, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, radioString, prizeWorth, binding.editPostverify.getText().toString(), "",channelimageLink,isFirstTime, new APICreateGiveaway.AuthResponseCallback() {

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

                                }

                            }
                            else {

                                new AlertDialog.Builder(getContext())
                                        .setTitle("Confirm")
                                        .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                        .setPositiveButton("Create Now", (dialog, which) -> {


                                            APICreateGiveaway callSignupBlockApi = new APICreateGiveaway();
                                            callSignupBlockApi.getCreateGiveaway(saveduserID, userName, binding.editDate.getText().toString() + " " + binding.editTime.getText().toString(), finalText2, prizeAmount, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, radioString, prizeWorth, binding.editPostverify.getText().toString(), "",channelimageLink,isFirstTime, new APICreateGiveaway.AuthResponseCallback() {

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



                            }

                        }






                    }

                    else if (getValue.equals("2")) {
                        String prizeAmount = binding.editPrize.getText().toString();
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

                            if (channelType == 1) {
                                binding.textInputPrize.setError("Subscriber Required ("+followerGetCount+")");
                                binding.textInputPrize.requestFocus();
                            }else{
                                binding.textInputPrize.setError("Followers Required ("+followerGetCount+")");
                                binding.textInputPrize.requestFocus();
                            }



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

                        } else if (channelType == 1) {

                            if (linkSavedValue.equals("") || linkSavedValue.equals("0")) {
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


                            }else{

                                new AlertDialog.Builder(getContext())
                                        .setTitle("Confirm")
                                        .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                        .setPositiveButton("Create Now", (dialog, which) -> {

                                            NumberFormat formatter = NumberFormat.getInstance(new Locale("en", "IN"));
                                            String formattedTitle = formatter.format(Long.parseLong(prizeTitle));

                                            APICreateGiveawayType callSignupBlockApi = new APICreateGiveawayType();
                                            callSignupBlockApi.getCreateGiveaway(saveduserID, userName, "13-04-2027" + " " + "22:00", finalText2, prizeTitle, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, "0", prizeWorth, binding.editPostverify.getText().toString(), "",channelimageLink,"16",isFirstTime,"1",prizeAmount,"", new APICreateGiveawayType.AuthResponseCallback() {

                                                @Override
                                                public void onResponse(String responseCode) {

                                                    binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
                                                    binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                    binding.alertSuGiv.givwaytypetitle.setText("You must create a Reel/Short/Post about this giveaway within \uD83D\uDD50 1 hour. Otherwise, your submission will be deleted.");
                                                    binding.alertSuGiv.givwaytypeNote.setVisibility(View.VISIBLE);
                                                    binding.alertSuGiv.givwaytypeheading.setText("Giveaway Submitted");
                                                    binding.alertSuGiv.givwaytypebtn.setText("I understand");

                                                    binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.sand_clock);

                                                    hideKeyboard();
                                                    clearFields();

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
                            else {

                            new AlertDialog.Builder(getContext())
                                    .setTitle("Confirm")
                                    .setMessage("Once giveaway created, You cannot edit this giveaway later")
                                    .setPositiveButton("Create Now", (dialog, which) -> {

                                        NumberFormat formatter = NumberFormat.getInstance(new Locale("en", "IN"));
                                        String formattedTitle = formatter.format(Long.parseLong(prizeTitle));

                                        APICreateGiveawayType callSignupBlockApi = new APICreateGiveawayType();
                                        callSignupBlockApi.getCreateGiveaway(saveduserID, userName, "13-04-2027" + " " + "22:00", finalText2, prizeTitle, String.valueOf(channelType), channelLink, winningNumber, userPassword, pdfFileBase64, "0", prizeWorth, binding.editPostverify.getText().toString(), "",channelimageLink,"16",isFirstTime,"1",prizeAmount,"", new APICreateGiveawayType.AuthResponseCallback() {

                                            @Override
                                            public void onResponse(String responseCode) {

                                                binding.alertSuGiv.alertSuccgivLayout.setVisibility(View.VISIBLE);
                                                binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

                                                binding.alertSuGiv.givwaytypetitle.setText("You must create a Reel/Short/Post about this giveaway within \uD83D\uDD50 1 hour. Otherwise, your submission will be deleted.");
                                                binding.alertSuGiv.givwaytypeNote.setVisibility(View.VISIBLE);
                                                binding.alertSuGiv.givwaytypeheading.setText("Giveaway Submitted");
                                                binding.alertSuGiv.givwaytypebtn.setText("I understand");

                                                binding.alertSuGiv.imgresiurce.setImageResource(R.drawable.sand_clock);

                                                hideKeyboard();
                                                clearFields();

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
                        String prizeAmount = binding.editPrize.getText().toString();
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


        binding.prizeWorth.setOnClickListener(new View.OnClickListener() {
         @Override
        public void onClick(View v) {
             binding.textInputWorth.setVisibility(View.VISIBLE);
             prizeWorthCash = "0";
        }
        }

        );

        binding.cashPrize.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View v) {

             binding.textInputWorth.setVisibility(View.GONE);
             prizeWorthCash = "1";

          }
          }

        );


        binding.filter5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.editEmailid.setText("");

                binding.textInputUserLimit.setVisibility(View.GONE);

                binding.emailVerify.setVisibility(View.VISIBLE);

                chooseLanguage = "1";
                CallLanguage();

                //SHOP QR
                binding.promotionClaims.setVisibility(View.GONE);
                binding.textInputWorth.setVisibility(View.VISIBLE);
                binding.idRadioGroupOption.setVisibility(View.VISIBLE);

                binding.giveawayconditionLayout.setVisibility(View.VISIBLE);
                binding.textInputCondition.setVisibility(View.VISIBLE);

                binding.textInputTitle.setEnabled(true);
                binding.textInputTitle.setClickable(true);
                binding.textInputTitle.setFocusable(true);

                binding.filter5txt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.filter5img.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter5Info.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter5.getBackground().setTint(Color.parseColor("#5E35B1"));

                binding.alertaddChannel.addChannelLink.setVisibility(View.GONE);
                binding.alertaddChannel.addChannellink.setError(null);
                binding.alertaddChannel.addChannellink.setText("");

                binding.filter3txt.setTextColor(Color.parseColor("#FFB300"));
                binding.filter3img.setColorFilter(Color.parseColor("#FFB300"));
                binding.filter3Info.setColorFilter(Color.parseColor("#FFB300"));
                binding.filter3.getBackground().setTint(Color.parseColor("#11FFB300"));

                binding.filter4txt.setTextColor(Color.parseColor("#D81B60"));
                binding.filter4img.setColorFilter(Color.parseColor("#D81B60"));
                binding.filter4Info.setColorFilter(Color.parseColor("#D81B60"));
                binding.filter4.getBackground().setTint(Color.parseColor("#11D81B60"));

                binding.filter2txt.setTextColor(Color.parseColor("#039BE5"));
                binding.filter2img.setColorFilter(Color.parseColor("#039BE5"));
                binding.filter2Info.setColorFilter(Color.parseColor("#039BE5"));
                binding.filter2.getBackground().setTint(Color.parseColor("#11039BE5"));

                binding.filter1txt.setTextColor(Color.parseColor("#43A047"));
                binding.filter1img.setColorFilter(Color.parseColor("#43A047"));
                binding.filter1Info.setColorFilter(Color.parseColor("#43A047"));
                binding.filter1.getBackground().setTint(Color.parseColor("#1143A047"));

                //TIMEBASED

                binding.showUploadImg.setVisibility(View.VISIBLE);
                binding.textInputLocation.setVisibility(View.GONE);
                binding.showUploadTxt.setVisibility(View.VISIBLE);

                //LOCATION
                binding.showLocationLay.setVisibility(View.VISIBLE);
                binding.showLocTxt.setVisibility(View.VISIBLE);


                binding.channelTypeRel.setVisibility(View.GONE);
                binding.textInputVisitor.setVisibility(View.VISIBLE);
                binding.textInputPrize.setVisibility(View.VISIBLE);
                binding.languagerelative.setVisibility(View.VISIBLE);
                binding.qrScanner.setVisibility(View.GONE);
                binding.qrClick.setVisibility(View.GONE);
                // binding.textInputTitle.setVisibility(View.VISIBLE);

                SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
                editorLinkSave.putString("saved", "0");
                editorLinkSave.apply();
                binding.textInputName.setHint("Enter Shop/Business Name");
                binding.textInputTitle.setHint("Enter Prize Worth");

                binding.congratsLayout.setVisibility(View.GONE);
                Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
                hideKeyboard();
                binding.textInputTitle.setVisibility(View.VISIBLE);
                binding.textInputPrize.setVisibility(View.VISIBLE);
                binding.textInputPrize.setHint("No. of Customers Required");
                radioString = "5";

                //DUMMY
                binding.postVerifyLayout.setVisibility(View.GONE);
                //STOP
                binding.hasttagLayout.setVisibility(View.GONE);

                binding.textInputPrize.setPrefixText("");
                binding.textInputTitle.setPrefixText("₹");
                binding.editTitle.setInputType(InputType.TYPE_CLASS_NUMBER);

                //RESET
                binding.channelType.setSelection(0);
                binding.editName.setText("");
                binding.editDate.setText("13:04:2027");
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

                //   binding.textInputTitle.setVisibility(View.GONE);

                binding.editChannellink.setFocusable(true);
                binding.editChannellink.setClickable(true);
                binding.editChannellink.setLongClickable(true);
                binding.editChannellink.setFocusableInTouchMode(true);

                binding.textInputChannelLink.setHint("Social Media Post Link (optional)");



            }
        });


        binding.filter3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.editEmailid.setText("");

                binding.emailVerify.setVisibility(View.GONE);

                binding.clickHorizontal.post(() -> {
                    binding.clickHorizontal.smoothScrollBy(-300, 0); // scroll right by 300 pixels
                });

                chooseLanguage = "0";
                CallLanguage();

                //SHOP QR
                binding.promotionClaims.setVisibility(View.GONE);
                binding.textInputWorth.setVisibility(View.GONE);
                binding.idRadioGroupOption.setVisibility(View.GONE);
                binding.textInputVisitor.setVisibility(View.GONE);

                binding.giveawayconditionLayout.setVisibility(View.GONE);
                binding.textInputCondition.setVisibility(View.GONE);

                binding.alertaddChannel.addChannelLink.setVisibility(View.GONE);
                binding.alertaddChannel.addChannellink.setError(null);
                binding.alertaddChannel.addChannellink.setText("");

                //LOCATION
                binding.showLocationLay.setVisibility(View.VISIBLE);
                binding.showLocTxt.setVisibility(View.VISIBLE);

                binding.qrFirsttime.setVisibility(View.GONE);
                binding.checkboxSpecial.setChecked(false);
                binding.checkboxRegular.setChecked(false);

                binding.filter5txt.setTextColor(Color.parseColor("#5E35B1"));
                binding.filter5img.setColorFilter(Color.parseColor("#5E35B1"));
                binding.filter5Info.setColorFilter(Color.parseColor("#5E35B1"));
                binding.filter5.getBackground().setTint(Color.parseColor("#115E35B1"));

                binding.filter3txt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.filter3img.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter3Info.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter3.getBackground().setTint(Color.parseColor("#FFB300"));

                binding.filter4txt.setTextColor(Color.parseColor("#D81B60"));
                binding.filter4img.setColorFilter(Color.parseColor("#D81B60"));
                binding.filter4Info.setColorFilter(Color.parseColor("#D81B60"));
                binding.filter4.getBackground().setTint(Color.parseColor("#11D81B60"));

                binding.filter2txt.setTextColor(Color.parseColor("#039BE5"));
                binding.filter2img.setColorFilter(Color.parseColor("#039BE5"));
                binding.filter2Info.setColorFilter(Color.parseColor("#039BE5"));
                binding.filter2.getBackground().setTint(Color.parseColor("#11039BE5"));

                binding.filter1txt.setTextColor(Color.parseColor("#43A047"));
                binding.filter1img.setColorFilter(Color.parseColor("#43A047"));
                binding.filter1Info.setColorFilter(Color.parseColor("#43A047"));
                binding.filter1.getBackground().setTint(Color.parseColor("#1143A047"));


                //SHOP QR
                binding.showUploadImg.setVisibility(View.VISIBLE);
                binding.showUploadTxt.setVisibility(View.VISIBLE);
                binding.textInputLocation.setVisibility(View.GONE);

                binding.channelTypeRel.setVisibility(View.GONE);
                binding.textInputPrize.setVisibility(View.GONE);
                binding.textInputTitle.setVisibility(View.GONE);
                binding.languagerelative.setVisibility(View.GONE);
                binding.qrScanner.setVisibility(View.GONE);
                binding.qrClick.setVisibility(View.GONE);
                binding.channelQR.setVisibility(View.GONE);

                binding.horizontalScrollView.smoothScrollBy(300, 0);

                SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
                editorLinkSave.putString("saved", "0");
                editorLinkSave.apply();

                binding.congratsLayout.setVisibility(View.GONE);

                binding.textInputName.setHint("Enter Giveaway Name");
                binding.textInputChannelLink.setHint("Shop UPI QR code");

                binding.textInputShopLink.setVisibility(View.VISIBLE);
                binding.textInputUserLimit.setVisibility(View.VISIBLE);

                String time = new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault())
                        .format(new Date());
                int random = new Random().nextInt(9999);

               String uniqueCode = time + random;
                binding.editChannellink.setText(uniqueCode);
                binding.textInputChannelLink.setVisibility(View.GONE);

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
                binding.editDate.setText("13:04:2027");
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

                binding.textInputUserLimit.setVisibility(View.GONE);
                binding.emailVerify.setVisibility(View.GONE);
                binding.editEmailid.setText("");

                chooseLanguage = "0";
                CallLanguage();

                //PROMOTION
                binding.promotionClaims.setVisibility(View.GONE);
                binding.textInputWorth.setVisibility(View.GONE);
                binding.idRadioGroupOption.setVisibility(View.GONE);
                binding.textInputVisitor.setVisibility(View.GONE);

                binding.giveawayconditionLayout.setVisibility(View.GONE);
                binding.textInputCondition.setVisibility(View.GONE);

                binding.textInputTitle.setEnabled(false);
                binding.textInputTitle.setClickable(false);
                binding.textInputTitle.setFocusable(false);

                //LOCATION
                binding.showLocationLay.setVisibility(View.GONE);
                binding.showLocTxt.setVisibility(View.GONE);

                binding.filter5txt.setTextColor(Color.parseColor("#5E35B1"));
                binding.filter5img.setColorFilter(Color.parseColor("#5E35B1"));
                binding.filter5Info.setColorFilter(Color.parseColor("#5E35B1"));
                binding.filter5.getBackground().setTint(Color.parseColor("#115E35B1"));

                binding.filter3txt.setTextColor(Color.parseColor("#FFB300"));
                binding.filter3img.setColorFilter(Color.parseColor("#FFB300"));
                binding.filter3Info.setColorFilter(Color.parseColor("#FFB300"));
                binding.filter3.getBackground().setTint(Color.parseColor("#11FFB300"));

                binding.filter4txt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.filter4img.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter4Info.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter4.getBackground().setTint(Color.parseColor("#D81B60"));

                binding.filter2txt.setTextColor(Color.parseColor("#039BE5"));
                binding.filter2img.setColorFilter(Color.parseColor("#039BE5"));
                binding.filter2Info.setColorFilter(Color.parseColor("#039BE5"));
                binding.filter2.getBackground().setTint(Color.parseColor("#11039BE5"));

                binding.filter1txt.setTextColor(Color.parseColor("#43A047"));
                binding.filter1img.setColorFilter(Color.parseColor("#43A047"));
                binding.filter1Info.setColorFilter(Color.parseColor("#43A047"));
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
                binding.textInputPrize.setHint("No. of participants needed");

                Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
                hideKeyboard();

                binding.textInputTitle.setVisibility(View.VISIBLE);

                radioString = "4";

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
                binding.editDate.setText("13:04:2027");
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


        binding.filter2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.textInputUserLimit.setVisibility(View.GONE);
                binding.editEmailid.setText("");

                binding.clickHorizontal.post(() -> {
                    binding.clickHorizontal.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                chooseLanguage = "0";
                CallLanguage();
                binding.emailVerify.setVisibility(View.GONE);

                binding.promotionClaims.setVisibility(View.GONE);
               binding.textInputWorth.setVisibility(View.VISIBLE);
               binding.idRadioGroupOption.setVisibility(View.VISIBLE);
                binding.textInputVisitor.setVisibility(View.GONE);

                binding.giveawayconditionLayout.setVisibility(View.GONE);
                binding.textInputCondition.setVisibility(View.GONE);

                //LOCATION
                binding.showLocationLay.setVisibility(View.GONE);
                binding.showLocTxt.setVisibility(View.GONE);

                //2x FOLLOWERS
                binding.textInputTitle.setEnabled(true);
                binding.textInputTitle.setClickable(true);
                binding.textInputTitle.setFocusable(true);

                binding.filter5txt.setTextColor(Color.parseColor("#5E35B1"));
                binding.filter5img.setColorFilter(Color.parseColor("#5E35B1"));
                binding.filter5Info.setColorFilter(Color.parseColor("#5E35B1"));
                binding.filter5.getBackground().setTint(Color.parseColor("#115E35B1"));

                binding.filter3txt.setTextColor(Color.parseColor("#FFB300"));
                binding.filter3img.setColorFilter(Color.parseColor("#FFB300"));
                binding.filter3Info.setColorFilter(Color.parseColor("#FFB300"));
                binding.filter3.getBackground().setTint(Color.parseColor("#11FFB300"));

                binding.filter4txt.setTextColor(Color.parseColor("#D81B60"));
                binding.filter4img.setColorFilter(Color.parseColor("#D81B60"));
                binding.filter4Info.setColorFilter(Color.parseColor("#D81B60"));
                binding.filter4.getBackground().setTint(Color.parseColor("#11D81B60"));

                binding.filter2txt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.filter2img.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter2Info.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter2.getBackground().setTint(Color.parseColor("#039BE5"));

                binding.filter1txt.setTextColor(Color.parseColor("#43A047"));
                binding.filter1img.setColorFilter(Color.parseColor("#43A047"));
                binding.filter1Info.setColorFilter(Color.parseColor("#43A047"));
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
                binding.textInputTitle.setHint("Enter Prize Worth");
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
                binding.editDate.setText("13:04:2027");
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

                binding.textInputUserLimit.setVisibility(View.GONE);
                binding.emailVerify.setVisibility(View.GONE);
                binding.editEmailid.setText("");

                chooseLanguage = "0";
                CallLanguage();

                //TIME BASED
                binding.promotionClaims.setVisibility(View.GONE);
                binding.textInputWorth.setVisibility(View.VISIBLE);
                binding.idRadioGroupOption.setVisibility(View.VISIBLE);

                binding.giveawayconditionLayout.setVisibility(View.GONE);
                binding.textInputCondition.setVisibility(View.GONE);
                binding.textInputVisitor.setVisibility(View.GONE);

                //LOCATION
                binding.showLocationLay.setVisibility(View.GONE);
                binding.showLocTxt.setVisibility(View.GONE);

                binding.textInputTitle.setEnabled(true);
                binding.textInputTitle.setClickable(true);
                binding.textInputTitle.setFocusable(true);

                binding.filter5txt.setTextColor(Color.parseColor("#5E35B1"));
                binding.filter5img.setColorFilter(Color.parseColor("#5E35B1"));
                binding.filter5Info.setColorFilter(Color.parseColor("#5E35B1"));
                binding.filter5.getBackground().setTint(Color.parseColor("#115E35B1"));

                binding.alertaddChannel.addChannelLink.setVisibility(View.GONE);
                binding.alertaddChannel.addChannellink.setError(null);
                binding.alertaddChannel.addChannellink.setText("");

                binding.filter3txt.setTextColor(Color.parseColor("#FFB300"));
                binding.filter3img.setColorFilter(Color.parseColor("#FFB300"));
                binding.filter3Info.setColorFilter(Color.parseColor("#FFB300"));
                binding.filter3.getBackground().setTint(Color.parseColor("#11FFB300"));

                binding.filter4txt.setTextColor(Color.parseColor("#D81B60"));
                binding.filter4img.setColorFilter(Color.parseColor("#D81B60"));
                binding.filter4Info.setColorFilter(Color.parseColor("#D81B60"));
                binding.filter4.getBackground().setTint(Color.parseColor("#11D81B60"));

                binding.filter2txt.setTextColor(Color.parseColor("#039BE5"));
                binding.filter2img.setColorFilter(Color.parseColor("#039BE5"));
                binding.filter2Info.setColorFilter(Color.parseColor("#039BE5"));
                binding.filter2.getBackground().setTint(Color.parseColor("#11039BE5"));

                binding.filter1txt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.filter1img.setColorFilter(Color.parseColor("#FFFFFF"));
                binding.filter1Info.setColorFilter(Color.parseColor("#FFFFFF"));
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
                binding.textInputTitle.setHint("Enter Prize Worth");

                binding.congratsLayout.setVisibility(View.GONE);
                Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
                hideKeyboard();

                binding.textInputTitle.setVisibility(View.VISIBLE);
                binding.textInputPrize.setVisibility(View.GONE);

                radioString = "0";

                //DUMMY
                binding.postVerifyLayout.setVisibility(View.GONE);
                //STOP
                binding.hasttagLayout.setVisibility(View.GONE);

                binding.textInputPrize.setPrefixText("");
                binding.textInputTitle.setPrefixText("₹");
                binding.editTitle.setInputType(InputType.TYPE_CLASS_NUMBER);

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
                    callback.onAssuredClicked(0);   // Send value 1 to Activity
                }

            }
        });

        binding.filter1Info.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callback != null) {
                    callback.onAssuredClicked(1);   // Send value 1 to Activity
                }
            }
        });

        binding.filter2Info.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callback != null) {
                    callback.onAssuredClicked(2);   // Send value 1 to Activity
                }
            }
        });

        binding.filter3Info.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callback != null) {
                    callback.onAssuredClicked(3);   // Send value 1 to Activity
                }
            }
        });

        binding.filter4Info.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callback != null) {
                    callback.onAssuredClicked(4);   // Send value 1 to Activity
                }
            }
        });

        binding.filter5Info.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callback != null) {
                    callback.onAssuredClicked(5);   // Send value 1 to Activity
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
            binding.promotionClaims.setVisibility(View.VISIBLE);
            binding.showUploadImg.setVisibility(View.VISIBLE);
            binding.showUploadTxt.setVisibility(View.VISIBLE);
            binding.textInputLocation.setVisibility(View.GONE);

            //LOCATION
            binding.showLocationLay.setVisibility(View.VISIBLE);
            binding.showLocTxt.setVisibility(View.VISIBLE);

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
                backendisFisrtTimeGet ="1";

                binding.checkboxSpecial.setChecked(true);
                binding.checkboxRegular.setChecked(false);

            }else{

                verfiedSpecial = "0";
                isFisrtTimeGet = "0";
                backendisFisrtTimeGet ="0";

                binding.checkboxSpecial.setChecked(false);
                binding.checkboxRegular.setChecked(true);

            }

        }else if(shopCreate == null || shopCreate.isEmpty()){

            binding.qrFirsttime.setVisibility(View.GONE);
            binding.showUploadImg.setVisibility(View.VISIBLE);
            binding.showUploadTxt.setVisibility(View.VISIBLE);
            binding.textInputLocation.setVisibility(View.GONE);

            //LOCATION
            binding.showLocationLay.setVisibility(View.VISIBLE);
            binding.showLocTxt.setVisibility(View.VISIBLE);

            binding.textInputChannelLink.setHint("Shop UPI QR code");

            String time = new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault())
                    .format(new Date());
            int random = new Random().nextInt(9999);

            String uniqueCode = time + random;
            binding.editChannellink.setText(uniqueCode);
            binding.textInputChannelLink.setVisibility(View.GONE);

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
               // isFisrtTimeGet = "0";
                backendisFisrtTimeGet ="0";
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
                    backendisFisrtTimeGet ="1";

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
                        backendisFisrtTimeGet ="1";
                    }
                }


            } else {

            }
        });


        binding.btnVerifymail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.btnVerifymail.setVisibility(View.GONE);
                binding.progressEmail.setVisibility(View.VISIBLE);
                hideKeyboard();
                String emailID =binding.editEmailid.getText().toString();
                if (emailID.isEmpty()) {

                    binding.textInputEmailId.setError("EmailId required");
                    binding.textInputEmailId.requestFocus();

                    binding.btnVerifymail.setVisibility(View.GONE);
                    binding.progressEmail.setVisibility(View.GONE);
                    binding.locCheckEmail.setVisibility(View.GONE);

                }else{

                    APICheckUser  apiCheckUser = new APICheckUser();
                    apiCheckUser.getAuthResponse(emailID, new APICheckUser.AuthResponseCallback() {

                        @Override
                        public void onSuccess(String responseCode, String userId, String inviteCode, String userName, String emailId, String specialBuy) {

                            binding.btnVerifymail.setVisibility(View.GONE);
                            binding.progressEmail.setVisibility(View.GONE);
                            binding.locCheckEmail.setVisibility(View.VISIBLE);
                            gmailStatus = "1";
                            gmailValue =userId +"@"+ userName;
                            hideKeyboard();

                        }

                        @Override
                        public void onError(String responseCode) {

                            binding.btnVerifymail.setVisibility(View.GONE);
                            binding.progressEmail.setVisibility(View.GONE);
                            binding.locCheckEmail.setVisibility(View.GONE);
                            binding.textInputEmailId.setError("EmailId not exist");
                            binding.textInputEmailId.requestFocus();

                            gmailStatus = "0";
                        }
                    });

                }



            }
        });


        return root;
    }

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
                                        getActivity().getContentResolver(), imageUri
                                );
                                imageFileName= UUID.randomUUID().toString();
                                imageBase64 = convertToBase64(bitmap);
                                Log.d("BASE64_IMAGE", imageBase64);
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

    private String convertToBase64(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos);
        byte[] bytes = baos.toByteArray();
        return Base64.encodeToString(bytes, Base64.NO_WRAP);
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
                    backendisFisrtTimeGet ="1";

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
                                "\uD83D\uDCCC "+binding.editLocation.getText().toString()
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

                      //  String location = binding.addLocation.getText().toString();

                        if(binding.addLocation.getText().toString() != null && !binding.addLocation.getText().toString().isEmpty()){

                            binding.promotionClaims.setVisibility(View.VISIBLE);
                        }

                    //    binding.qrFirsttime.setVisibility(View.VISIBLE);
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



                      //  isFirstTime = locationisFirstTime;

                        locationisFirstTime = isFirstTime;

                    }else{

                        binding.qrFirsttime.setVisibility(View.GONE);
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
                        backendisFisrtTimeGet ="0";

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


    private void callShopSpecialFun() {




    }

    private void callShopBasedFun(String qrUPIId) {

        binding.channelTypeRel.setVisibility(View.GONE);
        binding.textInputPrize.setVisibility(View.GONE);
        binding.textInputTitle.setVisibility(View.GONE);
        binding.languagerelative.setVisibility(View.GONE);
        binding.qrScanner.setVisibility(View.GONE);
        binding.qrClick.setVisibility(View.GONE);
        binding.channelQR.setVisibility(View.GONE);
        binding.showUploadImg.setVisibility(View.VISIBLE);
        binding.textInputLocation.setVisibility(View.VISIBLE);





        SharedPreferences sharedLinkSave = getActivity().getSharedPreferences("linkshare", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorLinkSave = sharedLinkSave.edit();
        editorLinkSave.putString("saved", "0");
        editorLinkSave.apply();

        binding.congratsLayout.setVisibility(View.GONE);
        //  binding.textInputPrize.setHint("Enter Prize Worth");
        binding.textInputPrize.setHint("TEST Required");
        binding.textInputName.setHint("Enter Giveaway Name");
        binding.textInputChannelLink.setHint("Shop UPI QR code");

        binding.textInputUserLimit.setVisibility(View.VISIBLE);
        binding.textInputShopLink.setVisibility(View.VISIBLE);

        String time = new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault())
                .format(new Date());
        int random = new Random().nextInt(9999);

        String uniqueCode = time + random;
        binding.editChannellink.setText(uniqueCode);
        binding.textInputChannelLink.setVisibility(View.GONE);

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
        binding.editDate.setText("13:04:2027");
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

        binding.textInputPrize.setHint("Enter Prize Worth");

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
            if(radioString.equals("2")){
                binding.textInputPrize.setHint("Subscribers Required("+followerGetCount+")");

            }else{


                binding.textInputPrize.setHint("Subscribers Required");

            }
            binding.shareTitle.setText("Share on YouTube");
            binding.shareLayout1.setVisibility(View.GONE);
            binding.shareContent.setText("Please share this giveaway reel on YouTube before submitting your giveaway.");
            binding.hasttagLayout2.setVisibility(View.VISIBLE);



        }else if(channelType.equals("Instagram")){

            binding.textInputName.setHint("Instagram Channel Name");
            if(radioString.equals("2")){
                binding.textInputPrize.setHint("Followers Required("+followerGetCount+")");

            }else{

                binding.textInputPrize.setHint("Followers Required");

            }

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



        if(chooseLanguage.equals("1")){


            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("Choose Merchant Categories\n");

            ListView listView = new ListView(requireContext());
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_list_item_single_choice,
                    userLanguage2
            );

            listView.setAdapter(adapter);
            listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
            listView.setItemChecked(languageValue, true);

            listView.setOnItemClickListener((parent, view, position, id) -> {
                languageValue = position;
            });

// Wrap ListView in a container with a top divider
            LinearLayout container = new LinearLayout(requireContext());
            container.setOrientation(LinearLayout.VERTICAL);

// Divider View
            View divider = new View(requireContext());
            LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1  // height in pixels (1px line)
            );
            divider.setLayoutParams(dividerParams);
            divider.setBackgroundColor(Color.parseColor("#FFCCCCCC")); // light grey

            container.addView(divider);
            container.addView(listView);

            builder.setView(container);

            builder.setPositiveButton("OK", (dialogInterface, which) -> {

                String finalText;

                if (languageValue >= 0) {
                    finalText = userLanguage2[languageValue];
                    finalText2 = String.valueOf(languageValue);
                } else {
                    finalText = "Choose Merchant Categories";
                    finalText2 = "Choose Merchant Categories";
                    languageValue = 50;
                }

                ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                        getActivity(),
                        android.R.layout.simple_spinner_item,
                        new String[]{finalText}
                );
                binding.languagespinner.setAdapter(spinnerAdapter);
            });

            builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

            AlertDialog dialog = builder.create();
            dialog.show();

// 🔥 HANDLE CLICKS PROPERLY HERE


        }else{
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setTitle("Choose Languages");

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

                if (position == 0) {
                    // ✅ "All" clicked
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

                } else {
                    // ✅ Individual item clicked
                    boolean newState = !selectedLanguages[position];
                    selectedLanguages[position] = newState;
                    listView.setItemChecked(position, newState);

                    if (newState) {
                        langList.add(position);
                    } else {
                        langList.remove(Integer.valueOf(position));
                    }

                    // ❗ Uncheck "All"
                    selectedLanguages[0] = false;
                    listView.setItemChecked(0, false);
                    langList.remove(Integer.valueOf(0));
                }
            });


        }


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
                        binding.alertLink.alertVerifyLink.setVisibility(View.GONE);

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

                            binding.textInputTitle.setHint("Enter Prize Value");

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

                            if(radioString.equals("4")){

                            }else{
                                binding.textInputPrize.setHint("Subscriber Required ("+followerGetCount+")");

                            }

                            // binding.textInputPrize.setHint("Subscriber Required ("+followerGetCount+")");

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

      //   CallLanguage();

        binding.progressLink.setVisibility(View.GONE);
        binding.btnPostverify.setVisibility(View.VISIBLE);
    }

    private void CallLanguage() {

        if(chooseLanguage.equals("1")){
            binding.languagespinner.setAdapter(
                    new ArrayAdapter<>(getActivity(),
                            android.R.layout.simple_spinner_item,
                            new String[]{"\uD83D\uDECD\uFE0F Choose Merchant Categories"})
            );
        }else{
            binding.languagespinner.setAdapter(
                    new ArrayAdapter<>(getActivity(),
                            android.R.layout.simple_spinner_item,
                            new String[]{"Choose audience language"})
            );
        }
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



    //LOCATION
    @Override
    public void onPause() {
        super.onPause();
        stopListening();
        mCodeScanner.releaseResources();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopListening();
    }

    // =========================================================================
    // SharedPreferences — Save & Load
    // =========================================================================

    /** Save a valid location fix to SharedPreferences. */
    private void saveLocationToPrefs(Location location) {
        String provider = location.getProvider() != null ? location.getProvider() : "unknown";
        prefs.edit()
                .putLong(KEY_LATITUDE,   Double.doubleToRawLongBits(location.getLatitude()))
                .putLong(KEY_LONGITUDE,  Double.doubleToRawLongBits(location.getLongitude()))
                .putFloat(KEY_ACCURACY,  location.getAccuracy())
                .putString(KEY_PROVIDER, provider)
                .putLong(KEY_TIMESTAMP,  System.currentTimeMillis())
                .apply();
        Log.d(TAG, "Location saved to prefs: " + location.getLatitude() + ", " + location.getLongitude());
    }

    /** Returns true if a previously saved location exists in SharedPreferences. */
    private boolean hasCachedLocation() {
        return prefs.contains(KEY_LATITUDE) && prefs.contains(KEY_LONGITUDE);
    }

    /**
     * Reads the last saved location from SharedPreferences and displays it.
     * @param statusPrefix  Message shown above the coordinates (e.g. "Last saved location:")
     */
    private void showCachedLocationIfAvailable(String statusPrefix) {
        if (!hasCachedLocation()) return;

        double lat      = Double.longBitsToDouble(prefs.getLong(KEY_LATITUDE, 0));
        double lon      = Double.longBitsToDouble(prefs.getLong(KEY_LONGITUDE, 0));
        float  accuracy = prefs.getFloat(KEY_ACCURACY, 0f);
        String provider = prefs.getString(KEY_PROVIDER, "unknown").toUpperCase();
        long   savedMs  = prefs.getLong(KEY_TIMESTAMP, 0);

        String timeStr  = new SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault())
                .format(new Date(savedMs));

        setStatus(statusPrefix);


        if(radioString.equals("3")){
           if(binding.editChannellink.getText().toString() != null && !binding.editChannellink.getText().toString().isEmpty()){

               binding.promotionClaims.setVisibility(View.VISIBLE);
           }
        }

        binding.addLocation.setText("Location Enabled");
        binding.addLocation.setTextColor(Color.parseColor("#1E88E5"));
        binding.progressloc.setVisibility(View.GONE);
        binding.locCheck.setVisibility(View.VISIBLE);
        binding.btnAddloc.setVisibility(View.GONE);
        latitudeTextView= String.valueOf(lat);
        longitTextView= String.valueOf(lon);


//        latitudeTextView = String.valueOf(lat);
//        longitTextView   = String.valueOf(lon);



//        tvCoordinates.setText(
//                "Latitude:   " + String.format("%.6f°", lat)
//                        + "\nLongitude:  " + String.format("%.6f°", lon)
//                        + "\nAccuracy:   " + (accuracy > 0 ? String.format("±%.1f m", accuracy) : "n/a")
//                        + "\nProvider:   " + provider
//                        + "\nSaved at:   " + timeStr
//        );
    }

    // =========================================================================
    // STEP 1 — Permissions
    // =========================================================================
    private void checkPermissions() {
        boolean hasFine   = hasPermission(Manifest.permission.ACCESS_FINE_LOCATION);
        boolean hasCoarse = hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION);

        if (hasFine || hasCoarse) {
            preciseGranted = hasFine;
            checkGpsEnabled();
        } else {
            if (shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
                showPermissionRationaleDialog();
            } else {
                permissionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                });
            }
        }
    }

    private void handlePermissionResult(@NonNull Map<String, Boolean> result) {
        boolean hasFine   = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION));
        boolean hasCoarse = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));

        if (hasFine || hasCoarse) {
            preciseGranted = hasFine;
            checkGpsEnabled();
        } else {
            //btnGetLocation.setEnabled(true);
            if (!shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
                showPermanentlyDeniedDialog();
            } else {
                setStatus("Permission denied.");
            }
        }
    }

    // =========================================================================
    // STEP 2 — GPS settings check
    // =========================================================================
    private void checkGpsEnabled() {
        setStatus("Checking GPS Please Wait…");

        LocationRequest req = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 1000L).build();

        settingsClient.checkLocationSettings(
                        new LocationSettingsRequest.Builder()
                                .addLocationRequest(req)
                                .setAlwaysShow(true)
                                .build()
                )
                .addOnSuccessListener(getActivity(), r -> {
                    setStatus("📡 Acquiring location please wait…");
                    startListening();
                })
                .addOnFailureListener(getActivity(), e -> {
                    if (e instanceof ResolvableApiException) {
                        try {
                            gpsResolutionLauncher.launch(
                                    new IntentSenderRequest.Builder(
                                            ((ResolvableApiException) e).getResolution()).build());
                        } catch (Exception ex) {
                            // btnGetLocation.setEnabled(true);
                            setStatus("Cannot show GPS dialog.");
                        }
                    } else {
                        // btnGetLocation.setEnabled(true);
                        showGpsManualDialog();
                    }
                });
    }

    // =========================================================================
    // STEP 3 — Start listening on GPS + Network simultaneously
    // =========================================================================
    @SuppressLint("MissingPermission")
    private void startListening() {
        if (isListening) return;
        isListening = true;

        setStatus("📡 Acquiring location please wait…");
        // binding.giveawaycategory.setEnabled(false);

        boolean gpsEnabled     = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        boolean networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

        // --- Try last known first (instant) ---
        Location bestLast = null;

        if (gpsEnabled) {
            Location last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (last != null && isFresh(last)) bestLast = last;
        }
        if (networkEnabled) {
            Location last = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (last != null && isFresh(last)) {
                if (bestLast == null || last.getAccuracy() < bestLast.getAccuracy())
                    bestLast = last;
            }
        }

        // Also try fused last location
        fusedLocationClient.getLastLocation().addOnSuccessListener(getActivity(), fusedLast -> {
            if (fusedLast != null && isFresh(fusedLast)) {
                handleLocationReceived(fusedLast);
            }
        });

        if (bestLast != null) {
            handleLocationReceived(bestLast);
            return;
        }

        // --- Live listeners ---
        if (gpsEnabled) {
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, MIN_TIME_MS, MIN_DIST_M,
                    gpsListener, Looper.getMainLooper());
        }
        if (networkEnabled) {
            locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER, MIN_TIME_MS, MIN_DIST_M,
                    networkListener, Looper.getMainLooper());
        }

        if (!gpsEnabled && !networkEnabled) {
            isListening = false;
            //  btnGetLocation.setEnabled(true);
            setStatus("No location providers available.");
            checkPermissionAndProceed();

            return;
        }

        // ---- Timeout ----
        // On timeout: stop listening, show cached location if available,
        // otherwise show the generic timeout message.
        timeoutRunnable = () -> {
            stopListening();
            // btnGetLocation.setEnabled(true);

            if (hasCachedLocation()) {
                // Show the last stored lat/long from SharedPreferences
                showCachedLocationIfAvailable(
                        "⏱ GPS fix timed out. Showing last saved location:");
            } else {
                // No cached data at all
                setStatus2("⏱ Location failed try again later...");
                // tvCoordinates.setText("");

                //  binding.locationPermissionTxt.setText("");
            }
        };
        timeoutHandler.postDelayed(timeoutRunnable, TIMEOUT_MS);
    }

    private void stopListening() {
        if (isListening) {
            locationManager.removeUpdates(gpsListener);
            locationManager.removeUpdates(networkListener);
            isListening = false;
        }
        if (timeoutRunnable != null) {
            timeoutHandler.removeCallbacks(timeoutRunnable);
            timeoutRunnable = null;
        }
    }

    // =========================================================================
    // Handle received location
    // =========================================================================
    private void handleLocationReceived(Location location) {
        stopListening();
        // btnGetLocation.setEnabled(true);

        // Save to SharedPreferences every time we get a real fix
        saveLocationToPrefs(location);

        displayLocation(location, "Location found");
    }

    private boolean isFresh(Location location) {
        return (System.currentTimeMillis() - location.getTime()) < 2 * 60 * 1000;
    }

    // =========================================================================
    // Display
    // =========================================================================
    private void displayLocation(Location location, String statusMsg) {
        String provider = location.getProvider() != null
                ? location.getProvider().toUpperCase() : "UNKNOWN";
        String accuracy = location.getAccuracy() > 0
                ? String.format("±%.1f m", location.getAccuracy()) : "n/a";

        setStatus(statusMsg);
//        tvCoordinates.setText(
//                "Latitude:   " + String.format("%.6f°", location.getLatitude())
//                        + "\nLongitude:  " + String.format("%.6f°", location.getLongitude())
//                        + "\nAccuracy:   " + accuracy
//                        + "\nProvider:   " + provider
//        );

        boolean hasFine   = hasPermission(Manifest.permission.ACCESS_FINE_LOCATION);
        boolean hasCoarse = hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION);
        boolean gpsOn     = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);



        if(String.valueOf(location.getProvider())!=null){

            if(radioString.equals("3")){
                if(binding.editChannellink.getText().toString() != null && !binding.editChannellink.getText().toString().isEmpty()){

                    binding.promotionClaims.setVisibility(View.VISIBLE);
                }
            }

            binding.addLocation.setText("Location Enabled");

            binding.addLocation.setTextColor(Color.parseColor("#1E88E5"));
            binding.progressloc.setVisibility(View.GONE);
            binding.locCheck.setVisibility(View.VISIBLE);
            binding.btnAddloc.setVisibility(View.GONE);
            latitudeTextView= String.valueOf(location.getLatitude());
            longitTextView= String.valueOf(location.getLongitude());


            float distanceKm = calculateDistance();

            String userLimitData = binding.editUserLimit.getText().toString();

            SharedPreferences sharedDistance = getContext().getSharedPreferences("distancekm", Context.MODE_PRIVATE);
            String distanceKMS  = sharedDistance.getString("distance", "");
            String creatorRange  = sharedDistance.getString("creatorRange", "");
            String creatorOther  = sharedDistance.getString("creatorOther", "");

            String winnerRange  = sharedDistance.getString("winnerRange", "");
            String winnerOther  = sharedDistance.getString("winnerOther", "");





            float distanceKm2 = Float.parseFloat(distanceKMS);




            if (distanceKm < distanceKm2) {

                int calcualteCreator = Integer.parseInt(userLimitData) * Integer.parseInt(creatorRange);
                int calcualteWinning = Integer.parseInt(userLimitData) * Integer.parseInt(winnerRange);


                binding.alertpromReg.winRegTxt.setText("₹"+String.valueOf(calcualteWinning));
                binding.alertpromReg.youRegTxt.setText("₹"+String.valueOf(calcualteCreator));

                verfiedSpecial = "0";
                isFisrtTimeGet = "0";
                backendisFisrtTimeGet ="0";

                binding.checkboxSpecial.setChecked(false);
                binding.checkboxRegular.setChecked(true);
                binding.specialCreator.setVisibility(View.GONE);

            } else {

                int calcualteCreator = Integer.parseInt(userLimitData) * Integer.parseInt(creatorOther);
                int calcualteWinning = Integer.parseInt(userLimitData) * Integer.parseInt(winnerOther);


                binding.alertpromReg.winRegTxt.setText("₹"+String.valueOf(calcualteWinning));
                binding.alertpromReg.youRegTxt.setText("₹"+String.valueOf(calcualteCreator));


                binding.specialCreator.setVisibility(View.GONE);

                if(locationisFirstTime == 1){

                    verfiedSpecial = "1";
                    isFisrtTimeGet = "1";
                    backendisFisrtTimeGet ="1";

                    binding.checkboxSpecial.setChecked(true);
                    binding.checkboxRegular.setChecked(false);


                }else{

                    verfiedSpecial = "0";
                    isFisrtTimeGet = "0";
                    backendisFisrtTimeGet ="0";

                    binding.checkboxSpecial.setChecked(false);
                    binding.checkboxRegular.setChecked(true);

                }

            }








            // callApiGiveAwayLocation(String.valueOf(location.getLatitude()),String.valueOf(location.getLongitude()),specialGiveawayCategory);

        }else{

            if ((hasFine || hasCoarse) && gpsOn) {
                // ✅ Permission granted AND GPS is ON — show cached location
                showCachedLocationIfAvailable("Last saved location:");
            } else if (!hasFine && !hasCoarse) {
                // ❌ No location permission
                // Toast.makeText(getActivity(), "Location permission is not granted.", Toast.LENGTH_SHORT).show();
            } else {
                // ❌ Permission granted but GPS is OFF
                // Toast.makeText(getActivity(), "GPS is turned off. Please enable location.", Toast.LENGTH_SHORT).show();
            }
        }


    }

    private void setStatus(String msg) {
        // tvStatus.setText(msg);
        if("Location found".equals(msg)){

            if(radioString.equals("3")){
                if(binding.editChannellink.getText().toString() != null && !binding.editChannellink.getText().toString().isEmpty()){

                    binding.promotionClaims.setVisibility(View.VISIBLE);
                }

//                String userLimitData = binding.editUserLimit.getText().toString();
//                float distanceKm = calculateDistance();
//
//                SharedPreferences sharedDistance = getContext().getSharedPreferences("distancekm", Context.MODE_PRIVATE);
//                String distanceKMS  = sharedDistance.getString("distance", "");
//
//
//                String creatorRange  = sharedDistance.getString("creatorRange", "");
//                String creatorOther  = sharedDistance.getString("creatorOther", "");
//
//                String winnerRange  = sharedDistance.getString("winnerRange", "");
//                String winnerOther  = sharedDistance.getString("winnerOther", "");
//
//                float distanceKm2 = Float.parseFloat(distanceKMS);
//
//
//                if (distanceKm > distanceKm2) {
//
//                    binding.alertpromReg.winRegTxt.setText("₹"+winnerRange);
//                    binding.alertpromReg.youRegTxt.setText("₹"+creatorRange);
//                }   else{
//
//                    binding.alertpromReg.winRegTxt.setText("₹"+winnerOther);
//                    binding.alertpromReg.youRegTxt.setText("₹"+creatorOther);
//                }
//





                binding.checkboxRegular.setVisibility(View.GONE);
            }






            binding.addLocation.setText("Location Enabled");
            binding.addLocation.setTextColor(Color.parseColor("#1E88E5"));
            binding.progressloc.setVisibility(View.GONE);
            binding.locCheck.setVisibility(View.VISIBLE);
            binding.btnAddloc.setVisibility(View.GONE);
        }else{
            binding.addLocation.setText(msg);
            binding.txtAddloc.setText("Try again");
            binding.addLocation.setTextColor(Color.parseColor("#e84e40"));
            binding.progressloc.setVisibility(View.GONE);
            binding.btnAddloc.setVisibility(View.GONE);

        }

    }

    private void setStatus2(String msg) {
        // tvStatus.setText(msg);
        binding.addLocation.setText(msg);
        binding.txtAddloc.setText("Try again");
        binding.addLocation.setTextColor(Color.parseColor("#e84e40"));
        binding.progressloc.setVisibility(View.GONE);
        binding.btnAddloc.setVisibility(View.VISIBLE);

    }

    private boolean hasPermission(String perm) {
        return ContextCompat.checkSelfPermission(getContext(), perm) == PackageManager.PERMISSION_GRANTED;
    }

    // =========================================================================
    // Dialogs
    // =========================================================================
    private void showPermissionRationaleDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("Location Permission Required")
                .setMessage("Grant location access to get Nearby Giveaways.")
                .setPositiveButton("OK", (d, w) -> permissionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                }))
                .setNegativeButton("Cancel", (d, w) -> {
                    //tnGetLocation.setEnabled(true);
                    setStatus("Permission not granted.");


                    binding.addLocation.setText("Permission not granted.");
                    binding.txtAddloc.setText("Try again");

                })
                .show();
    }

    private void showGpsManualDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("GPS Is Off")
                .setMessage("Enable location: Settings → Location → Turn ON")
                .setPositiveButton("Open Settings", (d, w) ->
                        startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                .setNegativeButton("Cancel", (d, w) -> {
                    // btnGetLocation.setEnabled(true);
                    setStatus("GPS not enabled.");
                })
                .show();
    }

    private void showPermanentlyDeniedDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("Permission Denied")
                .setMessage("Enable in: Settings → Apps → [App] → Permissions → Location")
                .setPositiveButton("Open Settings", (d, w) -> openAppSettings())
                .setNegativeButton("Cancel", (d, w) -> {
                    //btnGetLocation.setEnabled(true);
                    setStatus("Location unavailable.");
                })
                .show();
    }

    private void openAppSettings() {
        startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getContext().getPackageName(), null))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    public void checkPermissionAndProceed() {

        locationManager     = (LocationManager)getActivity().getSystemService(Context.LOCATION_SERVICE);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(getActivity());
        settingsClient      = LocationServices.getSettingsClient(getActivity());
        prefs               = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        checkPermissions();

    }


    public boolean isValidLatitude(String input) {
        String regex = "^[-+]?([1-8]?\\d(\\.\\d+)?|90(\\.0+)?)$";
        return input.matches(regex);
    }

    public void clearFields() {

        binding.channelType.setSelection(0);
        binding.editName.setText("");
        binding.editDate.setText("");
        binding.editTime.setText("");
        binding.editPrize.setText("");
        binding.editTitle.setText("");
        binding.editVisitor.setText("");
        binding.editPrizeWorth.setText("");
        binding.editLocation.setText("");
        binding.languagespinner.setSelection(0);
        binding.editChannellink.setText("");
        binding.editPostverify.setText("");
        binding.pdfName.setText("");
        binding.uploadImage.setText("");
        pdfFileBase64 = "";
        binding.qrFirsttime.setVisibility(View.GONE);
        binding.checkboxSpecial.setChecked(false);
        binding.checkboxRegular.setChecked(false);


    }


    public float calculateDistance() {

        SharedPreferences sharedDistance = getContext().getSharedPreferences("distancekm", Context.MODE_PRIVATE);
        String latitudeKm  = sharedDistance.getString("latitude", "");
        String longitudeKm  = sharedDistance.getString("longitude", "");
        double latiKm = Double.parseDouble(latitudeKm);
        double longKm = Double.parseDouble(longitudeKm);

        Location loc1 = new Location("");
        loc1.setLatitude(latiKm);
        loc1.setLongitude(longKm);


        Location loc2 = new Location("");
        loc2.setLatitude(Double.parseDouble(latitudeTextView));
        loc2.setLongitude(Double.parseDouble(longitTextView));

        // Distance in meters
        float distanceInMeters = loc1.distanceTo(loc2);
        float km = distanceInMeters / 1000;

        return km; // returns ~8450 meters
    }

}
