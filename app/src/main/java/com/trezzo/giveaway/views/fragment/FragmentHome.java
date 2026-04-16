package com.trezzo.giveaway.views.fragment;

import static android.app.Activity.RESULT_OK;
import static android.content.Context.WINDOW_SERVICE;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.content.IntentSender;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.Priority;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.adapter.AdapterCreatorList;
import com.trezzo.giveaway.adapter.AdapterCreatorListLocation;
import com.trezzo.giveaway.adapter.AdapterCreatorListShop;
import com.trezzo.giveaway.adapter.AdapterGiveaway;
import com.trezzo.giveaway.adapter.AdapterGiveaway11;
import com.trezzo.giveaway.controllers.APICreateGiveaway;
import com.trezzo.giveaway.controllers.APIFollowCount;
import com.trezzo.giveaway.controllers.APIGiveAwayType11;
import com.trezzo.giveaway.controllers.APIGiveAwayType7;
import com.trezzo.giveaway.controllers.APIGiveawayCreator;
import com.trezzo.giveaway.controllers.APIGiveawayLocation;
import com.trezzo.giveaway.controllers.APIGiveawayShop;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.location.PermissionManager;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.databinding.FragmentHomeBinding;
import com.trezzo.giveaway.views.activity.LinkPreview;
import com.trezzo.giveaway.views.activity.MainActivity;
import com.trezzo.giveaway.views.activity.QRGenerator;
import com.trezzo.giveaway.views.activity.QRScannerActivity;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivity;
import com.trezzo.giveaway.controllers.APIGiveAway;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;


public class FragmentHome extends Fragment {
    private FragmentHomeBinding binding;
    int currentPage = 0,currentPage2 = 0,limitValue=0 ;
    private boolean isPermissionCalled = false;
    // ********* STRING DATA *********
    String saveduserID,saveduserName,saveSpecialBuy,savetypeDecision,savedfollowerCount;
    private final Handler sliderHandler = new Handler();

    // ********* API CALL *********
    APIGiveAway apiGiveAway;

    APIGiveawayCreator apiGiveawayCreator;
    APIGiveawayLocation apiGiveawayLocation;

    APIGiveawayShop apiGiveawayShop;

    boolean isLoading = false;

    boolean isLoadingValue = false;
    APIGiveAwayType11 apiGiveAwayType11;
    APIProfile apiProfile;

    AdapterCreatorList adapterCreatorList;

    AdapterCreatorListLocation adapterCreatorListLocation;

    AdapterCreatorListShop adapterCreatorListShop;
    APIGiveAwayType7 apiGiveAwayType7;

    Animation slideDown;

    String calculateData = "0";

    String pageLoader="0";

    String   specialFilterTxt = "0",specialFilterRefresh = "0",specialGiveawayCategory="",specialGiveawayType="0";

    private ActivityResultLauncher<String> cameraPermissionLauncher;

    private boolean isFollowerCountFetched = false;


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
    private SettingsClient              settingsClient;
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


    public interface OnDataSendListener {
        void onDataSend(String data);
    }

    private OnDataSendListener monkeyrunListner;

    // ********* GRADIENT BACKGROUND *********
    private int[][] gradients = {

            { Color.parseColor("#FFF5CC"), Color.parseColor("#FFF9E0"), Color.parseColor("#3FF6F6F6") }, // pale yellow
            { Color.parseColor("#E0D6FF"), Color.parseColor("#F0E9FF"), Color.parseColor("#3FF6F6F6") }, // periwinkle
            { Color.parseColor("#CCFFE6"), Color.parseColor("#E0FFF2"), Color.parseColor("#3FF6F6F6") }, // turquoise mint

            { Color.parseColor("#FFD9CC"), Color.parseColor("#FFEAE0"), Color.parseColor("#3FF6F6F6") }, // coral peach
            { Color.parseColor("#D6FFFF"), Color.parseColor("#E6FFFF"), Color.parseColor("#3FF6F6F6") }, // icy cyan
            { Color.parseColor("#FFE0F5"), Color.parseColor("#FFF0FA"), Color.parseColor("#3FF6F6F6") }, // lilac blush

            { Color.parseColor("#E1FFD1"), Color.parseColor("#F0FFE5"), Color.parseColor("#3FF6F6F6") }, // soft lime
            { Color.parseColor("#FFDAD1"), Color.parseColor("#FFE9E5"), Color.parseColor("#3FF6F6F6") }, // warm salmon
            { Color.parseColor("#D1F0FF"), Color.parseColor("#E5F8FF"), Color.parseColor("#3FF6F6F6") }, // baby blue


            { Color.parseColor("#CFCFFF"), Color.parseColor("#EFEFFF"), Color.parseColor("#3FF6F6F6") }, // blue-ish
            { Color.parseColor("#FFEEDA"), Color.parseColor("#FFEEDA"), Color.parseColor("#3FF6F6F6") }, // orange-ish
            { Color.parseColor("#D2FFD2"), Color.parseColor("#E5FFE5"), Color.parseColor("#3FF6F6F6") },  // green-ish

            { Color.parseColor("#FCC5FD"), Color.parseColor("#FEDEFF"), Color.parseColor("#3FF6F6F6") },  // green-ish
            { Color.parseColor("#C5FDE9"), Color.parseColor("#D5FFF0"), Color.parseColor("#3FF6F6F6") },  // green-ish
            { Color.parseColor("#FDC5C5"), Color.parseColor("#FFD5D5"), Color.parseColor("#3FF6F6F6") }  // green-ish


           //            { Color.parseColor("#FDD1FF"), Color.parseColor("#FEE5FF"), Color.parseColor("#3FF6F6F6") }, // pastel magenta
//            { Color.parseColor("#FFF0D1"), Color.parseColor("#FFF8E5"), Color.parseColor("#3FF6F6F6") }, // sand beige
//            { Color.parseColor("#DAFFD1"), Color.parseColor("#EBFFE5"), Color.parseColor("#3FF6F6F6") }  // pastel green


    };


    public interface OnButtonClickListener {
        void onButtonClicked(String message,String condition);
    }

    private FragmentProfile.OnButtonClickListener callback;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            callback = (FragmentProfile.OnButtonClickListener) context; // attach to activity
        } catch (ClassCastException e) {
            throw new ClassCastException(context.toString()
                    + " must implement OnButtonClickListener");
        }


        if (context instanceof OnDataSendListener) {
            monkeyrunListner = (OnDataSendListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnDataSendListener");
        }
      // adjustFontScale(context, 1.0f);

    }


    private void adjustFontScale(Context context, float scale) {
        Configuration configuration = context.getResources().getConfiguration();
        configuration.fontScale = scale;

        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        metrics.scaledDensity = configuration.fontScale * metrics.density;

        context.getResources().updateConfiguration(configuration, metrics);
    }



    public FragmentHome(){
        // require a empty public constructor
    }



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // ********* SHARED PREFERENCE *********
        SharedPreferences sharedPref = getContext().getSharedPreferences("saveUserId", Context.MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");
        saveduserName = sharedPref.getString("userName", "");

        SharedPreferences sharedPref2 = getContext().getSharedPreferences("specialCheck", Context.MODE_PRIVATE);
        saveSpecialBuy = sharedPref2.getString("specialRequest", "");

        slideDown = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_down);




        // ********* VIEW PAGER *********

        int[] layouts = {
                //R.layout.slider_home_1,
                R.layout.slider_home_2
              //  R.layout.slider_home_3
        };

        HomeBannerAdapter adapter = new HomeBannerAdapter(getContext(), layouts);
        binding.viewPagerImageSlider.setAdapter(adapter);


        binding.txtUsername.setText("Hi, "+saveduserName);
      //  binding.viewPagerImageSlider.setOffscreenPageLimit(layouts.length);
         //Calculate the middle position for infinite looping
//        int middlePosition = Integer.MAX_VALUE / 2;
//        int startPosition = middlePosition - (middlePosition % layouts.length);
       // binding.viewPagerImageSlider.setCurrentItem(startPosition, false);

      //  binding.pageIndicatorView.setCount(layouts.length);

//        binding.viewPagerImageSlider.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
//            @Override
//            public void onPageSelected(int position) {
//                super.onPageSelected(position);
//                // Update the indicator to show the correct position
//                binding.pageIndicatorView.setSelection(position % layouts.length);
//            }
//        });


//        CompositePageTransformer compositePageTransformer = new CompositePageTransformer();
//        compositePageTransformer.addTransformer(new MarginPageTransformer(25));
//        compositePageTransformer.addTransformer(new ViewPager2.PageTransformer() {
//            @Override
//            public void transformPage(@NonNull View page, float position) {
//                float r = 1 - Math.abs(position);
//                // page.setScaleY(0.85f + r * 0.15f);
//            }
//        });
     //   binding.viewPagerImageSlider.setPageTransformer(compositePageTransformer);
//        binding.viewPagerImageSlider.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
//            @Override
//            public void onPageSelected(int position) {
//                super.onPageSelected(position);
//                sliderHandler.removeCallbacks(sliderRunnable);
//              // sliderHandler.postDelayed(sliderRunnable, 4000); // slide duration 2 seconds
//            }
//        });

//        binding.viewPagerImageSlider.setClipToPadding(false);
//        binding.viewPagerImageSlider.setClipChildren(false);
//        binding.viewPagerImageSlider.getChildAt(0).setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);

        binding.logoClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), LinkPreview.class);
                startActivity(intent);
            }
        });

        binding.socialNetwork.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String url = "https://whatsapp.com/channel/0029Vb6d8FC4inohlpbvoW3U";
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                intent.setPackage("com.whatsapp"); // Forces opening in WhatsApp app if installed

                try {
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    // Fallback to browser if WhatsApp is not installed
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(browserIntent);
                }
            }
        });

        binding.socialNetwork.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDropDown(v);
            }
        });

//
//        binding.idNestedSV.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
//            @Override
//            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
//                if (v.getChildAt(v.getChildCount() - 1) != null) {
//                    if ((scrollY >= (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) &&
//                            scrollY > oldScrollY && !isLoading) {
//
//                        // Bottom reached
//                        currentPage++;
//                        // binding.pageLoadingTxt.setVisibility(View.VISIBLE);
//                        //loadReferralPage(currentPage);
//                       // binding.progressCircular.setVisibility(View.VISIBLE);
//
//                       callApiGiveAwayCreator("15",currentPage);
//                       binding.progressLoading.setVisibility(View.GONE);
//
//                    }
//                }
//            }
//        });

        binding.idNestedSV.setOnScrollChangeListener(
                new NestedScrollView.OnScrollChangeListener() {

                  private int lastTriggeredPage = -1;

                    @Override
                    public void onScrollChange(NestedScrollView v,
                                               int scrollX, int scrollY,
                                               int oldScrollX, int oldScrollY) {

                        if (scrollY <= oldScrollY) return;

                        View child = v.getChildAt(0);
                        if (child == null) return;

                        int diff = child.getMeasuredHeight()
                                - v.getMeasuredHeight()
                                - scrollY;


                        if (diff < 200 ) {


                            isLoading = true;
                            currentPage++;
                            binding.progressLoading.setVisibility(View.VISIBLE);

                            if(pageLoader.equals("1")){
                                binding.progressLoading.setVisibility(View.GONE);
                            }else if(pageLoader.equals("2")){
                                binding.progressLoading.setVisibility(View.GONE);
                            }else{
                                callApiGiveAwayCreator("15,16", currentPage);

                            }


                        }
                    }
                });


        binding.rewardClick.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(),QRGenerator.class);
                startActivity(intent);

            }
        });


        binding.qrClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(getActivity(),
                        Manifest.permission.CAMERA)
                        == PackageManager.PERMISSION_GRANTED) {

                    openCamera();

                } else {

                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
                }

            }
        });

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

                                Toast.makeText(getActivity(), "Camera Permission Denied ❌", Toast.LENGTH_SHORT).show();
                            }
                        });





        // ********* STATIC LAYOUT *********


       callApiGiveAwayCreator("15,16",0);
      checkSpecialRequest();

       // checkPermissionAndProceed("");
       // specialGiveawayType
        callFollowCount(saveduserID);
       // locationEnableContent();


        binding.allFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                specialFilterTxt = "0";
                pageLoader ="0";
                currentPage = 0;


                binding.clickHorizontal.post(() -> {
                    binding.clickHorizontal.smoothScrollBy(-300, 0); // scroll right by 300 pixels
                });

                binding.locationPermissionTxt.setVisibility(View.GONE);
                binding.recyclerViewLocation.setVisibility(View.GONE);
                binding.recyclerViewShop.setVisibility(View.GONE);
                binding.recyclerViewPredictionType7.setVisibility(View.VISIBLE);

                // Clear old data and add new list

                if("1".equals(specialFilterRefresh)){
                    if (adapterCreatorList != null) {
                        adapterCreatorList.getData().clear();
                        adapterCreatorList.notifyDataSetChanged();
                    }
                }else{

                }


                // Change button text color
                binding.allFilterTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.allFilter.setBackgroundResource(R.drawable.circle_button_tab1);


                binding.specialFilterTxt.setTextColor(Color.parseColor("#4d43fe"));
                binding.specialFilter.setBackgroundResource(R.drawable.circle_button_tab2);

                binding.shopFilterTxt.setTextColor(Color.parseColor("#4d43fe"));
                binding.shopFilter.setBackgroundResource(R.drawable.circle_button_tab2);

                //HIDE
                binding.layoutBanner.setVisibility(View.VISIBLE);
                binding.shimmerLayout.setVisibility(View.VISIBLE);
                binding.recyclerViewPrediction.setVisibility(View.VISIBLE);
                binding.specialTitle.setVisibility(View.VISIBLE);
                binding.recyclerViewPredictionType7.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);

                callApiGiveAwayCreator("15,16",0);
                checkSpecialRequest();
                callFollowCount(saveduserID);

                binding.giveawaycategory.setVisibility(View.GONE);
                binding.creatorBanner.setVisibility(View.GONE);

            }
        });

        binding.specialFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.clickHorizontal.post(() -> {
                    binding.clickHorizontal.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                pageLoader ="1";

                specialFilterTxt = "1";
                specialGiveawayType ="1";

                binding.giveawaycategory.setVisibility(View.GONE);
                binding.creatorBanner.setVisibility(View.GONE);

                binding.recyclerViewLocation.setVisibility(View.VISIBLE);

                binding.recyclerViewShop.setVisibility(View.GONE);
                binding.specialTitle.setVisibility(View.GONE);

                // Change button text color
                binding.specialFilterTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialFilter.setBackgroundResource(R.drawable.circle_button_tab1);


                binding.allFilterTxt.setTextColor(Color.parseColor("#4d43fe"));
                binding.allFilter.setBackgroundResource(R.drawable.circle_button_tab2);

                binding.shopFilterTxt.setTextColor(Color.parseColor("#4d43fe"));
                binding.shopFilter.setBackgroundResource(R.drawable.circle_button_tab2);


                //HIDE
                binding.layoutBanner.setVisibility(View.GONE);
                binding.recyclerViewPrediction.setVisibility(View.GONE);
                binding.specialTitle.setVisibility(View.GONE);
                binding.recyclerViewPredictionType7.setVisibility(View.GONE);

                binding.giveawaycategory.setVisibility(View.VISIBLE);

                checkPermissionAndProceed("");
                binding.creatorBanner.setVisibility(View.VISIBLE);


            }
        });


        binding.shopFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {



                pageLoader ="2";

                specialFilterTxt = "1";
                specialGiveawayType ="0";

                binding.recyclerViewLocation.setVisibility(View.GONE);
                binding.recyclerViewShop.setVisibility(View.VISIBLE);

                binding.giveawaycategory.setVisibility(View.GONE);
                binding.creatorBanner.setVisibility(View.GONE);


                // Change button text color
                binding.shopFilterTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.shopFilter.setBackgroundResource(R.drawable.circle_button_tab1);


                binding.allFilterTxt.setTextColor(Color.parseColor("#4d43fe"));
                binding.allFilter.setBackgroundResource(R.drawable.circle_button_tab2);

                binding.specialFilterTxt.setTextColor(Color.parseColor("#4d43fe"));
                binding.specialFilter.setBackgroundResource(R.drawable.circle_button_tab2);


                //HIDE
                binding.layoutBanner.setVisibility(View.VISIBLE);
                binding.recyclerViewPrediction.setVisibility(View.GONE);
                binding.specialTitle.setVisibility(View.GONE);
                binding.recyclerViewPredictionType7.setVisibility(View.GONE);

              //  binding.giveawaycategory.setVisibility(View.VISIBLE);

                checkPermissionAndProceed("");
              //  binding.creatorBanner.setVisibility(View.generateViewId());


            }
        });

        binding.creatorBanner.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {

                ShortcutManager shortcutManager = getContext().getSystemService(ShortcutManager.class);

                if (shortcutManager != null && shortcutManager.isRequestPinShortcutSupported()) {

                    boolean shortcutExists = false;

                    for (ShortcutInfo shortcut : shortcutManager.getPinnedShortcuts()) {
                        if ("shortcut_id".equals(shortcut.getId())) {
                            shortcutExists = true;
                            break;
                        }
                    }

                    if (!shortcutExists) {
                        ShortcutInfo shortcut = new ShortcutInfo.Builder(getContext(), "shortcut_id")
                                .setShortLabel("Trezzo QR")
                                .setLongLabel("Trezzo QR")
                                .setIcon(Icon.createWithResource(getContext(), R.mipmap.ic_launcher_qr))
                                .setIntent(new Intent(getActivity(), QRGenerator.class)
                                        .setAction(Intent.ACTION_VIEW))
                                .build();

                        shortcutManager.requestPinShortcut(shortcut, null);
                        callback.onButtonClicked("Shortcut created on your phone home screen to generate QR as merchant", "3");

                    } else {
                        //callback.onButtonClicked("Shortcut already exists on home screen", "3");
                        Intent intent = new Intent(getActivity(),QRGenerator.class);
                        startActivity(intent);
                    }
                }else{
                    Intent intent = new Intent(getActivity(),QRGenerator.class);
                    startActivity(intent);
                }

            }

        });



        //CATEGORY

        binding.specialAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve3);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("");
                specialGiveawayCategory = "";
                specialGiveawayType ="1";



            }
        });

        binding.specialFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve3);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("1");
                specialGiveawayCategory = "1";
                specialGiveawayType ="1";


            }
        });

        binding.specialGroc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve3);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("2");
                specialGiveawayCategory = "2";
                specialGiveawayType ="1";


            }
        });

        binding.specialElec.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve3);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("3");
                specialGiveawayCategory = "3";
                specialGiveawayType ="1";


            }
        });

        binding.specialFash.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve3);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("4");
                specialGiveawayCategory = "4";
                specialGiveawayType ="1";


            }
        });

        binding.specialHealth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve3);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("5");
                specialGiveawayCategory = "5";
                specialGiveawayType ="1";


            }
        });

        binding.specialHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve3);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("6");
                specialGiveawayCategory = "6";
                specialGiveawayType ="1";


            }
        });


        binding.specialAutomob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve3);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("7");
                specialGiveawayCategory = "7";
                specialGiveawayType ="1";


            }
        });

        binding.specialBeauty.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve3);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("8");
                specialGiveawayCategory = "8";
                specialGiveawayType ="1";


            }
        });

        binding.specialEdu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve3);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("9");
                specialGiveawayCategory = "9";
                specialGiveawayType ="1";


            }
        });

        binding.specialEnter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve3);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("10");
                specialGiveawayCategory = "10";
                specialGiveawayType ="1";


            }
        });

        binding.specialHardware.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve3);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("11");
                specialGiveawayCategory = "11";
                specialGiveawayType ="1";


            }
        });

        binding.specialFinancial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve3);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("12");
                specialGiveawayCategory ="12";
                specialGiveawayType ="1";


            }
        });

        binding.specialGifts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve3);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("13");
                specialGiveawayCategory ="13";

                specialGiveawayType ="1";

            }
        });

        binding.specialPets.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve3);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve2);


                checkPermissionAndProceed("14");
                specialGiveawayCategory = "14";
                specialGiveawayType ="1";


            }
        });

        binding.specialTravels.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                binding.giveawaycategory.post(() -> {
                    binding.giveawaycategory.smoothScrollBy(300, 0); // scroll right by 300 pixels
                });

                // Change button text color
                binding.specialAllTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAll.setBackgroundResource(R.drawable.card_curve2);


                binding.specialFoodTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFood.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGrocTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGroc.setBackgroundResource(R.drawable.card_curve2);
                binding.specialElecTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialElec.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFashTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFash.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHealthTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHealth.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHomeTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHome.setBackgroundResource(R.drawable.card_curve2);
                binding.specialAutomobTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialAutomob.setBackgroundResource(R.drawable.card_curve2);
                binding.specialBeautyTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialBeauty.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEduTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEdu.setBackgroundResource(R.drawable.card_curve2);
                binding.specialEnterTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialEnter.setBackgroundResource(R.drawable.card_curve2);
                binding.specialHardwareTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialHardware.setBackgroundResource(R.drawable.card_curve2);
                binding.specialFinancialTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialFinancial.setBackgroundResource(R.drawable.card_curve2);
                binding.specialGiftsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialGifts.setBackgroundResource(R.drawable.card_curve2);
                binding.specialPetsTxt.setTextColor(Color.parseColor("#00B0FF"));
                binding.specialPets.setBackgroundResource(R.drawable.card_curve2);
                binding.specialTravelsTxt.setTextColor(Color.parseColor("#FFFFFF"));
                binding.specialTravels.setBackgroundResource(R.drawable.card_curve3);


                checkPermissionAndProceed("15,16");
                specialGiveawayCategory = "15";
                specialGiveawayType ="1";


            }
        });



        return root;
    }

    private void OpenAppSettings() {
        Intent intent = new Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getContext().getPackageName(), null)
        );
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }


    private void callFollowCount (String creatorUserID) {


        APIFollowCount apiProfile = new APIFollowCount();
        apiProfile.getFollowCount(creatorUserID, new APIFollowCount.AuthResponseCallback() {

            @Override
            public void onSuccess(String followingCount, String followerCount, String userName) {


                APIFollowCount apiProfile = new APIFollowCount();
                apiProfile.getFollowCount(creatorUserID, new APIFollowCount.AuthResponseCallback() {

                    @Override
                    public void onSuccess(String followingCount, String followerCount, String userName) {

                        if(isLoadingValue == false){
                            isLoadingValue = true;
                            getFollowerCount(followerCount);
                        }  else{

                        }



                    }

                    @Override
                    public void onError(String errorCode) {
                        isFollowerCountFetched = false; // allow retry on error
                    }
                });


            }

            @Override
            public void onError(String errorCode) {

            }
        });


    }

    private void getFollowerCount(String followerValue) {

        SharedPreferences sharedCount = requireActivity().getSharedPreferences("followerCount", Context.MODE_PRIVATE);
        savedfollowerCount = sharedCount.getString("getfollowerCount", "0");

        getFollowCalculation(followerValue,savedfollowerCount);
      //  isFollowerCountFetched = true;

    }

    private void getFollowCalculation(String followerValue,String savedfollowerCount) {

        int totalCountValue = Integer.parseInt(followerValue) - Integer.parseInt(savedfollowerCount);


        getFollowUi(totalCountValue,followerValue);
    }

    private void getFollowUi(int totalCountValue, String followerValue) {





            if(totalCountValue == 0){

//                binding.alertNotify.errorNotify.setVisibility(View.VISIBLE);
//                binding.alertNotify.notify.setVisibility(View.VISIBLE);
//                binding.alertNotify.errorNotify.setAnimation(slideDown);
//                int color = ContextCompat.getColor(requireContext(), R.color.greencolor); // or Color.parseColor("#FF0000")
//                ViewCompat.setBackgroundTintList(binding.alertNotify.errorNotify, ColorStateList.valueOf(color));
//
//
//
//                binding.alertNotify.errorMessage.setText("Get 10,000 Followers. Earn ₹50,000 — Guaranteed!");
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        binding.alertNotify.errorNotify.setVisibility(View.GONE);
//                    }
//                }, 5000);


            }else{


                // binding.logoClick.setOnClickListener(v -> doButtonAction(String.valueOf(totalCountValue)));
                //  Toast.makeText(requireContext(),String.valueOf(totalCountValue), Toast.LENGTH_SHORT).show();

                binding.alertNotify.errorNotify.setVisibility(View.VISIBLE);

                binding.alertNotify.errorNotify.setAnimation(slideDown);
                int color = ContextCompat.getColor(requireContext(), R.color.instred); // or Color.parseColor("#FF0000")
                ViewCompat.setBackgroundTintList(binding.alertNotify.errorNotify, ColorStateList.valueOf(color));

                binding.alertNotify.notify.setVisibility(View.GONE);
                binding.alertNotify.errorMessage.setText("\uD83E\uDD0D You have "+totalCountValue+" new followers");
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        binding.alertNotify.errorNotify.setVisibility(View.GONE);
                    }
                }, 5000);

                // binding.txtUsername.setText("Hi, "+saveduserName+", You got"+totalCountValue+" followers");


                getFollowSaveUI(followerValue);
            }






    }



    private void getFollowSaveUI(String followerValue) {

        SharedPreferences sharedCountSave = requireActivity().getSharedPreferences("followerCount", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorCountSave = sharedCountSave.edit();
        editorCountSave.putString("getfollowerCount", followerValue);
        editorCountSave.apply();


    }


    private void showDropDown(View v) {

        PopupMenu popupMenu = new PopupMenu(getActivity(), v);
        popupMenu.getMenu().add("Join on WhatsApp");
        popupMenu.getMenu().add("Join on Telegram");

        popupMenu.setOnMenuItemClickListener(item -> {
            String selected = item.getTitle().toString();
            if(selected.equals("Join on WhatsApp")){
                String url = "https://whatsapp.com/channel/0029Vb6d8FC4inohlpbvoW3U";
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                intent.setPackage("com.whatsapp"); //

                try {
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    // Fallback to browser if WhatsApp is not installed
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(browserIntent);
                }
            }else{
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

            return true;
        });

        popupMenu.show();
    }

    private void callApiGiveAway(String testValue) {
        apiGiveAway = new APIGiveAway();
        apiGiveAway.getapigiveaway(testValue,new APIGiveAway.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoGiveawayContest> modifiedList) {

                binding.alerterror.nodataError.setVisibility(View.GONE);

                AdapterGiveaway adapterGiveaway = new AdapterGiveaway(requireContext(),modifiedList);
                adapterGiveaway.setOnItemClickListener((position, item) -> {


                    if(item.getContestStatus().equals("live")){

                        Intent intent = new Intent(getContext(), DetailActivity.class);
                        intent.putExtra("giveawayId", item.getGiveawayId());
                        intent.putExtra("giveawayName", item.getGiveawayName());
                        intent.putExtra("giveawayType", item.getGiveawayType());
                        intent.putExtra("giveawayPdf", item.getGiveawayPdf());
                        intent.putExtra("giveawayStartDate", item.getGiveawayStartdate());
                        intent.putExtra("giveawayServerDate", item.getGiveawayServerdate());
                        intent.putExtra("giveawayEndDate", item.getGiveawayEnddate());
                        intent.putExtra("giveawayWinType", item.getWinType());
                        intent.putExtra("giveawayWinHint", item.getWinHint());
                        intent.putExtra("winInviter", item.getWinInviter());

                        intent.putExtra("team1Name", item.getTeamName1());
                        intent.putExtra("team2Name", item.getTeamName2());
                        intent.putExtra("team1Image", item.getTeamImage1());
                        intent.putExtra("team2Image", item.getTeamImage2());

                        intent.putExtra("contestTypeNine", item.getContestTypeNine());

                        intent.putExtra("pageTitle", item.getGiveawayName());
                        intent.putExtra("pageImage", item.getPageImage());
                        intent.putExtra("pageLink", item.getPageLink());
                        intent.putExtra("languager", item.getLanguage());
                        intent.putExtra("channelType", item.getChannelType());

                        intent.putExtra("winTitle", item.getWinTitle());
                        intent.putExtra("createdbyID", item.getCreatedbyid());
                        intent.putExtra("verified", item.getVerified());
                        intent.putExtra("postLink", item.getPostlink());

                        intent.putExtra("joinedCount", item.getTotalJoined());

                        intent.putExtra("isFirstTime", item.getIsFirstTime());
                        intent.putExtra("isSelfie", item.getIsSelfiUpdated());
                        intent.putExtra("isSelfieImg", item.getSelfiImage());
                        intent.putExtra("uniquejoinedCount", item.getTotalUniqueJoined());
                        intent.putExtra("joinedCountSpcl", item.getJoinedCountSpcl());
                        intent.putExtra("userLimit", item.getUserLimit());
                        intent.putExtra("conditions", item.getConditions());
                        intent.putExtra("distanceKm", item.getDistanceKm());
                        intent.putExtra("latitude", item.getLatitude());
                        intent.putExtra("longitude", item.getLongitude());
                        intent.putExtra("latitude", item.getLatitude());
                        intent.putExtra("visitor_limit", item.getVisitorLimit());
                        intent.putExtra("visitor_joined", item.getVisitorJoined());

                        startActivity(intent);

                    }else{

//


                        SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
                        SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.ENGLISH);
                        Date date = null;
                        try {
                            date = inputFormat.parse(item.getGiveawayStartdate());
                        } catch (ParseException e) {
                            throw new RuntimeException(e);
                        }
                        String output = outputFormat.format(date);


                        callback.onButtonClicked("This giveaway will start on "+output,"0");



                    }




                });


                binding.recyclerViewPrediction.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
                binding.recyclerViewPrediction.setAdapter(adapterGiveaway);
                adapterGiveaway.notifyDataSetChanged();


                adapterGiveaway.setOnCountdownFinishListener((position, item) -> {
                    // reload API again when timer finishes
                    apiGiveAway.getapigiveaway(savetypeDecision,new APIGiveAway.AuthResponseCallback() {
                        @Override
                        public void onSuccess(List<RepoGiveawayContest> refreshedList) {
                            adapterGiveaway.clearData();
                            adapterGiveaway.getData().addAll(refreshedList);
                            adapterGiveaway.notifyDataSetChanged();
                        }

                        @Override
                        public void onError(String errorCode) {

                            if(errorCode.equals("400")){
                                binding.alerterror.nodataError.setVisibility(View.VISIBLE);
                                adapterGiveaway.clearData();
                                adapterGiveaway.notifyDataSetChanged();
                            }else{
                                binding.shimmerLayout.setVisibility(View.GONE);
                                if (callback != null) {
                                    callback.onButtonClicked(getString(R.string.error_api),"0");
                                }
                            }


                        }
                    });
                });

            }

            @Override
            public void onError(String errorCode) {
                if(errorCode.equals("400")){
                    binding.shimmerLayout.setVisibility(View.GONE);
//                    binding.alerterror.nodataError.setVisibility(View.VISIBLE);
//                    binding.alerterror.nodataTitle.setText("No Giveaway yet!");
//                    binding.alerterror.nodataContent.setText("No Giveaway Near You, Start Creating Your Giveaway");

                }else{
                    binding.shimmerLayout.setVisibility(View.GONE);
                    if (callback != null) {
                        callback.onButtonClicked(getString(R.string.error_api),"0");
                    }
                }

            }


        });
    }


    private void callApiGiveAwayType11(String testValue) {
        apiGiveAwayType11 = new APIGiveAwayType11();
        apiGiveAwayType11.getapigiveawayType11(testValue,new APIGiveAwayType11.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoGiveawayContest> modifiedList) {

                AdapterGiveaway11 adapterGiveaway11 = new AdapterGiveaway11(requireContext(),modifiedList);
                adapterGiveaway11.setOnItemClickListener((position, item) -> {


                    if(item.getContestStatus().equals("live")){

                        Intent intent = new Intent(getContext(), DetailActivity.class);
                        intent.putExtra("giveawayId", item.getGiveawayId());
                        intent.putExtra("giveawayName", item.getGiveawayName());
                        intent.putExtra("giveawayType", item.getGiveawayType());
                        intent.putExtra("giveawayPdf", item.getGiveawayPdf());
                        intent.putExtra("giveawayStartDate", item.getGiveawayStartdate());
                        intent.putExtra("giveawayServerDate", item.getGiveawayServerdate());
                        intent.putExtra("giveawayEndDate", item.getGiveawayEnddate());
                        intent.putExtra("giveawayWinType", item.getWinType());
                        intent.putExtra("giveawayWinHint", item.getWinHint());
                        intent.putExtra("winInviter", item.getWinInviter());

                        intent.putExtra("team1Name", item.getTeamName1());
                        intent.putExtra("team2Name", item.getTeamName2());
                        intent.putExtra("team1Image", item.getTeamImage1());
                        intent.putExtra("team2Image", item.getTeamImage2());
                        intent.putExtra("joinedCount", item.getTotalJoined());

                        intent.putExtra("contestTypeNine", item.getContestTypeNine());

                        intent.putExtra("pageTitle", item.getPageTitle());
                        intent.putExtra("pageImage", item.getPageImage());
                        intent.putExtra("pageLink", item.getPageLink());
                        intent.putExtra("languager", item.getLanguage());
                        intent.putExtra("channelType", item.getChannelType());

                        intent.putExtra("winTitle", item.getWinTitle());
                        intent.putExtra("createdbyID", item.getCreatedbyid());
                        intent.putExtra("verified", item.getVerified());
                        intent.putExtra("postLink", item.getPostlink());

                        intent.putExtra("uniquejoinedCount", item.getTotalUniqueJoined());
                        intent.putExtra("isFirstTime", item.getIsFirstTime());
                        intent.putExtra("isSelfie", item.getIsSelfiUpdated());
                        intent.putExtra("isSelfieImg", item.getSelfiImage());
                        intent.putExtra("joinedCountSpcl", item.getJoinedCountSpcl());
                        intent.putExtra("userLimit", item.getUserLimit());
                        intent.putExtra("conditions", item.getConditions());
                        intent.putExtra("distanceKm", item.getDistanceKm());
                        intent.putExtra("latitude", item.getLatitude());
                        intent.putExtra("longitude", item.getLongitude());
                        intent.putExtra("visitor_limit", item.getVisitorLimit());
                        intent.putExtra("visitor_joined", item.getVisitorJoined());
                        startActivity(intent);

                    }else{

//


                        SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
                        SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.ENGLISH);
                        Date date = null;
                        try {
                            date = inputFormat.parse(item.getGiveawayStartdate());
                        } catch (ParseException e) {
                            throw new RuntimeException(e);
                        }
                        String output = outputFormat.format(date);


                        callback.onButtonClicked("This giveaway will start on "+output,"0");



                    }




                });
                binding.recyclerViewType11.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
                // binding.recyclerViewPredictionType7.setLayoutManager(gridLayoutManager);
                binding.recyclerViewType11.setAdapter(adapterGiveaway11);

//                binding.recyclerViewPredictionType7.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
//                binding.recyclerViewPredictionType7.setAdapter(adapterGiveaway7);
                adapterGiveaway11.notifyDataSetChanged();


                adapterGiveaway11.setOnCountdownFinishListener((position, item) -> {
                    // reload API again when timer finishes
                    apiGiveAwayType7.getapigiveawayType7(savetypeDecision,0,new APIGiveAwayType7.AuthResponseCallback() {
                        @Override
                        public void onSuccess(List<RepoGiveawayContest> refreshedList,int totalPage, String totalCount) {
                            adapterGiveaway11.clearData();
                            adapterGiveaway11.getData().addAll(refreshedList);
                            adapterGiveaway11.notifyDataSetChanged();
                        }

                        @Override
                        public void onError(String errorCode) {

//                            if(errorCode.equals("400")){
//                                binding.alerterror.nodataError.setVisibility(View.VISIBLE);
//                                adapterGiveaway.clearData();
//                                adapterGiveaway.notifyDataSetChanged();
//                            }else{
//                                binding.shimmerLayout.setVisibility(View.GONE);
//                                if (callback != null) {
//                                    callback.onButtonClicked(getString(R.string.error_api));
//                                }
//                            }


                        }
                    });
                });

            }

            @Override
            public void onError(String errorCode) {

                if("404".equals(errorCode)){
                 //   binding.specialTitle.setVisibility(View.GONE);
                }else{

                }
//                if(errorCode.equals("400")){
//                    binding.shimmerLayout.setVisibility(View.GONE);
//                    binding.alerterror.nodataError.setVisibility(View.VISIBLE);
//                }else{
//                    binding.shimmerLayout.setVisibility(View.GONE);
//                    if (callback != null) {
//                        callback.onButtonClicked(getString(R.string.error_api));
//                    }
//                }

            }


        });
    }

    private void callApiGiveAwayCreator(String contestType,int pageId) {

        if (pageId > limitValue) {
            binding.progressLoading.setVisibility(View.GONE);
            return;
        }

        apiGiveawayCreator = new APIGiveawayCreator();
        apiGiveawayCreator.getCreatorList(contestType,pageId,new APIGiveawayCreator.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoGiveawayContest> modifiedList,int totalPage, String totalCount) {
                binding.specialTitle.setVisibility(View.VISIBLE);
                binding.progressLoading.setVisibility(View.GONE);
                binding.recyclerViewLocation.setVisibility(View.GONE);
                binding.recyclerViewShop.setVisibility(View.GONE);

                if (pageId == 0) {
                    // Clear the adapter data if it's the first page
                    if (adapterCreatorList != null) {
                        adapterCreatorList.getData().clear();
                    }
                }


                if (adapterCreatorList == null) {


                    adapterCreatorList = new AdapterCreatorList(requireActivity(),requireContext(), modifiedList);
                    adapterCreatorList.setOnItemClickListener((position, item) -> {


                        if (item.getContestStatus().equals("live")) {

                            Intent intent = new Intent(getContext(), DetailActivity.class);
                            intent.putExtra("giveawayId", item.getGiveawayId());
                            intent.putExtra("giveawayName", item.getGiveawayName());
                            intent.putExtra("giveawayType", item.getGiveawayType());
                            intent.putExtra("giveawayPdf", item.getGiveawayPdf());
                            intent.putExtra("giveawayStartDate", item.getGiveawayStartdate());
                            intent.putExtra("giveawayServerDate", item.getGiveawayServerdate());
                            intent.putExtra("giveawayEndDate", item.getGiveawayEnddate());
                            intent.putExtra("giveawayWinType", item.getWinType());
                            intent.putExtra("giveawayWinHint", item.getWinHint());
                            intent.putExtra("winInviter", item.getWinInviter());

                            intent.putExtra("team1Name", item.getTeamName1());
                            intent.putExtra("team2Name", item.getTeamName2());
                            intent.putExtra("team1Image", item.getTeamImage1());
                            intent.putExtra("team2Image", item.getTeamImage2());
                            intent.putExtra("joinedCount", item.getTotalJoined());
                            intent.putExtra("uniquejoinedCount", item.getTotalUniqueJoined());

                            intent.putExtra("contestTypeNine", item.getContestTypeNine());

                            intent.putExtra("pageTitle", item.getPageTitle());
                            intent.putExtra("pageImage", item.getPageImage());
                            intent.putExtra("pageLink", item.getPageLink());
                            intent.putExtra("language", item.getLanguage());
                            intent.putExtra("channelType", item.getChannelType());

                            intent.putExtra("winTitle", item.getWinTitle());

                            intent.putExtra("createdbyID", item.getCreatedbyid());
                            intent.putExtra("verified", item.getVerified());
                            intent.putExtra("postLink", item.getPostlink());



                            intent.putExtra("isFirstTime", item.getIsFirstTime());

                            intent.putExtra("isSelfie", item.getIsSelfiUpdated());
                            intent.putExtra("isSelfieImg", item.getSelfiImage());
                            intent.putExtra("joinedCountSpcl", item.getJoinedCountSpcl());
                            intent.putExtra("userLimit", item.getUserLimit());
                            intent.putExtra("conditions", item.getConditions());
                            intent.putExtra("distanceKm", item.getDistanceKm());
                            intent.putExtra("latitude", item.getLatitude());
                            intent.putExtra("longitude", item.getLongitude());
                            intent.putExtra("visitor_limit", item.getVisitorLimit());
                            intent.putExtra("visitor_joined", item.getVisitorJoined());
                            startActivity(intent);

                        } else {

//


                            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
                            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.ENGLISH);
                            Date date = null;
                            try {
                                date = inputFormat.parse(item.getGiveawayStartdate());
                            } catch (ParseException e) {
                                throw new RuntimeException(e);
                            }
                            String output = outputFormat.format(date);


                            callback.onButtonClicked("This giveaway will start on " + output,"0");


                        }


                    });

                    GridLayoutManager gridLayoutManager =
                            new GridLayoutManager(getContext(), 2, GridLayoutManager.VERTICAL, false);
                    binding.recyclerViewPredictionType7.setLayoutManager(gridLayoutManager);
                    // binding.recyclerViewPredictionType7.setLayoutManager(gridLayoutManager);
                    binding.recyclerViewPredictionType7.setAdapter(adapterCreatorList);

                }else{

                    adapterCreatorList.getData().addAll(modifiedList);
                    adapterCreatorList.notifyDataSetChanged();
                }

                limitValue =totalPage-1;

                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        binding.shimmerLayout.setVisibility(View.GONE);
                    }
                }, 200);



            }

            @Override
            public void onError(String errorCode) {
                binding.alerterror.nodataError.setVisibility(View.VISIBLE);
                binding.alerterror.nodataTitle.setText("No Giveaway yet!");
                binding.alerterror.nodataContent.setText("No Giveaway Near You, Start Creating Your Giveaway");

                binding.progressLoading.setVisibility(View.GONE);
                binding.specialTitle.setVisibility(View.GONE);
                binding.shimmerLayout.setVisibility(View.GONE);
                if("404".equals(errorCode)){
                    binding.alerterror.nodataError.setVisibility(View.VISIBLE);
                    binding.alerterror.nodataTitle.setText("No Giveaway yet!");
                    binding.alerterror.nodataContent.setText("No Giveaway Near You, Start Creating Your Giveaway");

                    binding.specialTitle.setVisibility(View.GONE);
                }else{
                    binding.alerterror.nodataError.setVisibility(View.VISIBLE);
                    binding.alerterror.nodataTitle.setText("No Giveaway yet!");
                    binding.alerterror.nodataContent.setText("No Giveaway Near You, Start Creating Your Giveaway");

                }
            }


        });
    }


    private void callApiGiveAwayLocation(String latitude,String longitude, String category,String type) {
        binding.progressLoading.setVisibility(View.VISIBLE);
        binding.alerterror.nodataError.setVisibility(View.GONE);

        apiGiveawayLocation = new APIGiveawayLocation();
        apiGiveawayLocation.getCreatorList(latitude,longitude,category,"20",new APIGiveawayLocation.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoGiveawayContest> modifiedList,int totalPage, String totalCount) {
                binding.recyclerViewLocation.setVisibility(View.VISIBLE);
                binding.recyclerViewShop.setVisibility(View.GONE);
                binding.locationPermissionTxt.setVisibility(View.GONE);
                binding.progressLoading.setVisibility(View.GONE);

                binding.specialTitle.setVisibility(View.GONE);
                binding.progressLoading.setVisibility(View.GONE);
                binding.alerterror.nodataError.setVisibility(View.GONE);
                specialFilterRefresh = "1";



                if (adapterCreatorListLocation == null) {


                    adapterCreatorListLocation = new AdapterCreatorListLocation(requireActivity(),requireContext(), modifiedList);
                    adapterCreatorListLocation.setOnItemClickListener((position, item) -> {


                        if (item.getContestStatus().equals("live")) {


                            Intent intent = new Intent(getContext(), DetailActivity.class);
                            intent.putExtra("giveawayId", item.getGiveawayId());
                            intent.putExtra("giveawayName", item.getGiveawayName());
                            intent.putExtra("giveawayType", item.getGiveawayType());
                            intent.putExtra("giveawayPdf", item.getGiveawayPdf());
                            intent.putExtra("giveawayStartDate", item.getGiveawayStartdate());
                            intent.putExtra("giveawayServerDate", item.getGiveawayServerdate());
                            intent.putExtra("giveawayEndDate", item.getGiveawayEnddate());
                            intent.putExtra("giveawayWinType", item.getWinType());
                            intent.putExtra("giveawayWinHint", item.getWinHint());
                            intent.putExtra("winInviter", item.getWinInviter());

                            intent.putExtra("team1Name", item.getTeamName1());
                            intent.putExtra("team2Name", item.getTeamName2());
                            intent.putExtra("team1Image", item.getTeamImage1());
                            intent.putExtra("team2Image", item.getTeamImage2());
                            intent.putExtra("joinedCount", item.getTotalJoined());
                            intent.putExtra("uniquejoinedCount", item.getTotalUniqueJoined());

                            intent.putExtra("contestTypeNine", item.getContestTypeNine());

                            intent.putExtra("pageTitle", item.getPageTitle());
                            intent.putExtra("pageImage", item.getPageImage());
                            intent.putExtra("pageLink", item.getPageLink());
                            intent.putExtra("language", item.getLanguage());
                            intent.putExtra("channelType", item.getChannelType());

                            intent.putExtra("winTitle", item.getWinTitle());

                            intent.putExtra("createdbyID", item.getCreatedbyid());
                            intent.putExtra("verified", item.getVerified());
                            intent.putExtra("postLink", item.getPostlink());



                            intent.putExtra("isFirstTime", item.getIsFirstTime());
                            intent.putExtra("isSelfie", item.getIsSelfiUpdated());
                            intent.putExtra("isSelfieImg", item.getSelfiImage());
                            intent.putExtra("giveawayImage", item.getGiveawayImage());
                            intent.putExtra("joinedCountSpcl", item.getJoinedCountSpcl());
                            intent.putExtra("userLimit", item.getUserLimit());
                            intent.putExtra("conditions", item.getConditions());
                            intent.putExtra("distanceKm", item.getDistanceKm());
                            intent.putExtra("latitude", item.getLatitude());
                            intent.putExtra("longitude", item.getLongitude());
                            intent.putExtra("visitor_limit", item.getVisitorLimit());
                            intent.putExtra("visitor_joined", item.getVisitorJoined());
                            startActivity(intent);

                        } else {

//
                            specialFilterRefresh = "0";

                            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
                            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.ENGLISH);
                            Date date = null;
                            try {
                                date = inputFormat.parse(item.getGiveawayStartdate());
                            } catch (ParseException e) {
                                throw new RuntimeException(e);
                            }
                            String output = outputFormat.format(date);


                            callback.onButtonClicked("This giveaway will start on " + output,"0");


                        }


                    });

                    GridLayoutManager gridLayoutManager =
                            new GridLayoutManager(getContext(), 2, GridLayoutManager.VERTICAL, false);
                    binding.recyclerViewLocation.setLayoutManager(gridLayoutManager);
                    // binding.recyclerViewPredictionType7.setLayoutManager(gridLayoutManager);
                    binding.recyclerViewLocation.setAdapter(adapterCreatorListLocation);

                }else{
                    adapterCreatorListLocation.getData().clear();   // 🔥 clear old data
                    adapterCreatorListLocation.getData().addAll(modifiedList);
                    adapterCreatorListLocation.notifyDataSetChanged();
                }


                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        binding.shimmerLayout.setVisibility(View.GONE);
                    }
                }, 200);



            }

            @Override
            public void onError(String errorCode) {


                    specialFilterRefresh = "0";
                    binding.alerterror.nodataError.setVisibility(View.VISIBLE);
                    binding.alerterror.nodataTitle.setText("No Giveaway yet!");
                    binding.alerterror.nodataContent.setText("No Giveaway Near You, Start Creating Your Giveaway");
                    binding.progressLoading.setVisibility(View.GONE);
                    binding.specialTitle.setVisibility(View.GONE);
                    binding.shimmerLayout.setVisibility(View.GONE);
                    binding.recyclerViewLocation.setVisibility(View.GONE);
                    // binding.creatorBanner.setVisibility(View.GONE);
                    if("404".equals(errorCode)){
                        binding.specialTitle.setVisibility(View.GONE);
                    }else{

                    }


            }


        });
    }

    private void callApiGiveAwayLocation2(String latitude,String longitude, String category,String type) {
        binding.progressLoading.setVisibility(View.VISIBLE);
        binding.alerterror.nodataError.setVisibility(View.GONE);



        apiGiveawayShop = new APIGiveawayShop();
        apiGiveawayShop.getCreatorList(latitude,longitude,category,"18",new APIGiveawayShop.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoGiveawayContest> modifiedList,int totalPage, String totalCount) {
                binding.recyclerViewShop.setVisibility(View.VISIBLE);
                binding.locationPermissionTxt.setVisibility(View.GONE);
                binding.recyclerViewPredictionType7.setVisibility(View.GONE);
                binding.recyclerViewLocation.setVisibility(View.GONE);
                binding.progressLoading.setVisibility(View.GONE);

                binding.specialTitle.setVisibility(View.GONE);
                binding.progressLoading.setVisibility(View.GONE);
                binding.alerterror.nodataError.setVisibility(View.GONE);
                specialFilterRefresh = "1";



                if (adapterCreatorListShop == null) {


                    adapterCreatorListShop = new AdapterCreatorListShop(requireActivity(),requireContext(), modifiedList);
                    adapterCreatorListShop.setOnItemClickListener((position, item) -> {


                        if (item.getContestStatus().equals("live")) {


                            Intent intent = new Intent(getContext(), DetailActivity.class);
                            intent.putExtra("giveawayId", item.getGiveawayId());
                            intent.putExtra("giveawayName", item.getGiveawayName());
                            intent.putExtra("giveawayType", item.getGiveawayType());
                            intent.putExtra("giveawayPdf", item.getGiveawayPdf());
                            intent.putExtra("giveawayStartDate", item.getGiveawayStartdate());
                            intent.putExtra("giveawayServerDate", item.getGiveawayServerdate());
                            intent.putExtra("giveawayEndDate", item.getGiveawayEnddate());
                            intent.putExtra("giveawayWinType", item.getWinType());
                            intent.putExtra("giveawayWinHint", item.getWinHint());
                            intent.putExtra("winInviter", item.getWinInviter());

                            intent.putExtra("team1Name", item.getTeamName1());
                            intent.putExtra("team2Name", item.getTeamName2());
                            intent.putExtra("team1Image", item.getTeamImage1());
                            intent.putExtra("team2Image", item.getTeamImage2());
                            intent.putExtra("joinedCount", item.getTotalJoined());
                            intent.putExtra("uniquejoinedCount", item.getTotalUniqueJoined());

                            intent.putExtra("contestTypeNine", item.getContestTypeNine());

                            intent.putExtra("pageTitle", item.getPageTitle());
                            intent.putExtra("pageImage", item.getPageImage());
                            intent.putExtra("pageLink", item.getPageLink());
                            intent.putExtra("language", item.getLanguage());
                            intent.putExtra("channelType", item.getChannelType());

                            intent.putExtra("winTitle", item.getWinTitle());

                            intent.putExtra("createdbyID", item.getCreatedbyid());
                            intent.putExtra("verified", item.getVerified());
                            intent.putExtra("postLink", item.getPostlink());



                            intent.putExtra("isFirstTime", item.getIsFirstTime());
                            intent.putExtra("isSelfie", item.getIsSelfiUpdated());
                            intent.putExtra("isSelfieImg", item.getSelfiImage());
                            intent.putExtra("giveawayImage", item.getGiveawayImage());
                            intent.putExtra("joinedCountSpcl", item.getJoinedCountSpcl());
                            intent.putExtra("creatorWinAmount", item.getCreatorWinAmount());
                           // intent.putExtra("qrClick", "1");
                            intent.putExtra("userLimit", item.getUserLimit());
                            intent.putExtra("conditions", item.getConditions());
                            intent.putExtra("distanceKm", item.getDistanceKm());
                            intent.putExtra("latitude", item.getLatitude());
                            intent.putExtra("longitude", item.getLongitude());
                            intent.putExtra("visitor_limit", item.getVisitorLimit());
                            intent.putExtra("visitor_joined", item.getVisitorJoined());
                            startActivity(intent);

                        } else {

//
                            specialFilterRefresh = "0";

                            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
                            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.ENGLISH);
                            Date date = null;
                            try {
                                date = inputFormat.parse(item.getGiveawayStartdate());
                            } catch (ParseException e) {
                                throw new RuntimeException(e);
                            }
                            String output = outputFormat.format(date);


                            callback.onButtonClicked("This giveaway will start on " + output,"0");


                        }


                    });

                    GridLayoutManager gridLayoutManager =
                            new GridLayoutManager(getContext(), 2, GridLayoutManager.VERTICAL, false);
                    binding.recyclerViewShop.setLayoutManager(gridLayoutManager);
                    // binding.recyclerViewPredictionType7.setLayoutManager(gridLayoutManager);
                    binding.recyclerViewShop.setAdapter(adapterCreatorListShop);

                }else{
                    adapterCreatorListShop.getData().clear();   // 🔥 clear old data
                    adapterCreatorListShop.getData().addAll(modifiedList);
                    adapterCreatorListShop.notifyDataSetChanged();
                }


                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        binding.shimmerLayout.setVisibility(View.GONE);
                    }
                }, 200);



            }

            @Override
            public void onError(String errorCode) {


                specialFilterRefresh = "0";
                binding.alerterror.nodataError.setVisibility(View.VISIBLE);
                binding.alerterror.nodataTitle.setText("No Giveaway yet!");
                binding.alerterror.nodataContent.setText("No Giveaway Near You, Start Creating Your Giveaway");
                binding.progressLoading.setVisibility(View.GONE);
                binding.specialTitle.setVisibility(View.GONE);
                binding.shimmerLayout.setVisibility(View.GONE);
                binding.recyclerViewLocation.setVisibility(View.GONE);
                // binding.creatorBanner.setVisibility(View.GONE);
                if("404".equals(errorCode)){
                    binding.specialTitle.setVisibility(View.GONE);
                }else{

                }


            }


        });
    }

    Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            binding.viewPagerImageSlider.setCurrentItem(binding.viewPagerImageSlider.getCurrentItem() + 1);
        }

    };


    // ********* HOMEBANNER ADAPTER*********

    public class HomeBannerAdapter extends RecyclerView.Adapter<HomeBannerAdapter.ViewHolder> {

        private final LayoutInflater inflater;
        private final int[] layouts;

        public HomeBannerAdapter(Context context, int[] layouts) {
            this.inflater = LayoutInflater.from(context);
            this.layouts = layouts;
        }

        @NonNull
        @Override
        public HomeBannerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = inflater.inflate(layouts[viewType], parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull HomeBannerAdapter.ViewHolder holder, int position) {

            int realPosition = position % layouts.length;

            // CLICK ONLY slider_home_1
            if (layouts[realPosition] == R.layout.slider_home_1) {
                holder.itemView.setOnClickListener(v -> {
                    monkeyrunListner.onDataSend("1");
                });
            } else  if (layouts[realPosition] == R.layout.slider_home_2) {
                holder.itemView.setOnClickListener(v -> {
                    monkeyrunListner.onDataSend("2");
                });
            }else  if (layouts[realPosition] == R.layout.slider_home_3) {
                holder.itemView.setOnClickListener(v -> {
                    monkeyrunListner.onDataSend("3");
                });
            }else {
                holder.itemView.setOnClickListener(null);
            }
            // No binding needed as layout is static
        }

        @Override
        public int getItemCount() {
            return Integer.MAX_VALUE;
        }

        @Override
        public int getItemViewType(int position) {
            return position % layouts.length; // ✅ wrap around
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }
    }



    @Override
    public void onResume() {
        super.onResume();

      //  sliderHandler.postDelayed(sliderRunnable, 4000);

        SharedPreferences sharedinstaTri = getActivity().getSharedPreferences("instaTriggerAlert", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorinstaTri = sharedinstaTri.edit();
        editorinstaTri.putString("trigger", "");
        editorinstaTri.apply();

        SharedPreferences sharedytubeTri = getActivity().getSharedPreferences("ytubeTriggerAlert", Context.MODE_PRIVATE);
        SharedPreferences.Editor editorytubeTri = sharedytubeTri.edit();
        editorytubeTri.putString("trigger", "");
        editorytubeTri.apply();

    }




    private void sendEmail() {

        String emailsend = "contact.trezzo@gmail.com";
        String emailsubject ="";
        String emailbody = "";

        // define Intent object with action attribute as ACTION_SEND
        Intent intent = new Intent(Intent.ACTION_SEND);
        // add three fields to intent using putExtra function
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{emailsend});
        intent.putExtra(Intent.EXTRA_SUBJECT, emailsubject);
        intent.putExtra(Intent.EXTRA_TEXT, emailbody);
        // set type of intent
        intent.setType("message/rfc822");

        // Set Gmail as the target package
        intent.setPackage("com.google.android.gm");

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getContext(), "Gmail app is not installed", Toast.LENGTH_SHORT).show();
        }

    }

    private void setRandomGradientBackground(LinearLayout layout) {
        Random random = new Random();
        int[] gradient = gradients[random.nextInt(gradients.length)];

        // Create gradient drawable
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                gradient
        );
        drawable.setCornerRadius(0f);

        // Apply as background
        layout.setBackground(drawable);
    }

    private void checkSpecialRequest() {

        apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy, String testValue, String availbalance,String claimStatus, String ticketBalance, String transferPercentage) {

                SharedPreferences sharedProf = getActivity().getSharedPreferences("saveProfileData", Context.MODE_PRIVATE);
                SharedPreferences.Editor editorProf = sharedProf.edit();
                editorProf.putString("specialBuy", specialBuy);
                editorProf.putString("claimStatus", claimStatus);
                editorProf.apply();

                binding.trezzocoin.setText(availbalance);

                callApiGiveAway(testValue);



              //  callApiGiveAwayType11("11");

//                if(specialBuy.equals("1")){
//                    binding.staticLayout.cardstatic.setVisibility(View.GONE);
//                }else{
//                    binding.staticLayout.cardstatic.setVisibility(View.VISIBLE);
//                }

            }

            @Override
            public void onError(String errorCode) {
                // Handle error


            }



        });
    }

    private void openCamera() {
        Intent intent = new Intent(getActivity(), QRScannerActivity.class);
        // intent.putExtra("createType", "18");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }



    //LOCATION

    public void checkPermissionAndProceed(String category) {

        locationManager     = (LocationManager)getActivity().getSystemService(Context.LOCATION_SERVICE);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(getActivity());
        settingsClient      = LocationServices.getSettingsClient(getActivity());
        prefs               = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);



        // Show last saved location on startup if available
       // showCachedLocationIfAvailable("Last saved location:",category);

        checkPermissions();

    }



    @Override
    public void onPause() {
        super.onPause();
        stopListening();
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
    private void showCachedLocationIfAvailable(String statusPrefix, String category) {
        if (!hasCachedLocation()) return;

        double lat      = Double.longBitsToDouble(prefs.getLong(KEY_LATITUDE, 0));
        double lon      = Double.longBitsToDouble(prefs.getLong(KEY_LONGITUDE, 0));
        float  accuracy = prefs.getFloat(KEY_ACCURACY, 0f);
        String provider = prefs.getString(KEY_PROVIDER, "unknown").toUpperCase();
        long   savedMs  = prefs.getLong(KEY_TIMESTAMP, 0);

        String timeStr  = new SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault())
                .format(new Date(savedMs));

        setStatus(statusPrefix);

        binding.locationPermissionTxt.setVisibility(View.GONE);

        if(specialGiveawayType.equals("1")){

            callApiGiveAwayLocation(String.valueOf(lat),String.valueOf(lon),specialGiveawayCategory, "20");
        }else{

            callApiGiveAwayLocation2(String.valueOf(lat),String.valueOf(lon),"", "18");
        }

        // callApiGiveAwayLocation(String.valueOf(lat),String.valueOf(lon),specialGiveawayCategory, specialGiveawayType);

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
            checkPermissionAndProceed("");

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
                        "⏱ GPS fix timed out. Showing last saved location:","");
            } else {
                // No cached data at all
                setStatus2("⏱ Unable to fetch your location try again after sometimes...");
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

            if(specialGiveawayType.equals("1")){

                callApiGiveAwayLocation(String.valueOf(location.getLatitude()),String.valueOf(location.getLongitude()),specialGiveawayCategory, "20");
            }else{

                callApiGiveAwayLocation2(String.valueOf(location.getLatitude()),String.valueOf(location.getLongitude()),"", "18");
            }

        }else{

            if ((hasFine || hasCoarse) && gpsOn) {
                // ✅ Permission granted AND GPS is ON — show cached location
                showCachedLocationIfAvailable("Last saved location:", specialGiveawayCategory);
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
            binding.locationPermissionTxt.setVisibility(View.GONE);
            binding.locationPermissionTxt.setText(msg);

            binding.giveawaycategory.setEnabled(true);
            binding.giveawaycategory.setEnabled(true);
            binding.specialAll.setEnabled(true);
            binding.specialFood.setEnabled(true);
            binding.specialGroc.setEnabled(true);
            binding.specialElec.setEnabled(true);
            binding.specialFash.setEnabled(true);
            binding.specialHealth.setEnabled(true);
            binding.specialHome.setEnabled(true);
            binding.specialAutomob.setEnabled(true);
            binding.specialBeauty.setEnabled(true);
            binding.specialEdu.setEnabled(true);
            binding.specialEnter.setEnabled(true);
            binding.specialHardware.setEnabled(true);
            binding.specialFinancial.setEnabled(true);
            binding.specialGifts.setEnabled(true);
            binding.specialPets.setEnabled(true);
            binding.specialTravels.setEnabled(true);
            if(specialGiveawayType.equals("1")){

                binding.recyclerViewLocation.setVisibility(View.VISIBLE);
            }
            binding.progressLoading.setVisibility(View.GONE);
        }else{
            binding.specialAll.setEnabled(false);
            binding.giveawaycategory.setEnabled(false);
            binding.specialFood.setEnabled(false);
            binding.specialGroc.setEnabled(false);
            binding.specialElec.setEnabled(false);
            binding.specialFash.setEnabled(false);
            binding.specialHealth.setEnabled(false);
            binding.specialHome.setEnabled(false);
            binding.specialAutomob.setEnabled(false);
            binding.specialBeauty.setEnabled(false);
            binding.specialEdu.setEnabled(false);
            binding.specialEnter.setEnabled(false);
            binding.specialHardware.setEnabled(false);
            binding.specialFinancial.setEnabled(false);
            binding.specialGifts.setEnabled(false);
            binding.specialPets.setEnabled(false);
            binding.specialTravels.setEnabled(false);

            binding.locationPermissionTxt.setVisibility(View.VISIBLE);
            binding.locationPermissionTxt.setText(msg);
            binding.recyclerViewLocation.setVisibility(View.GONE);
            binding.progressLoading.setVisibility(View.GONE);


        }

    }

    private void setStatus2(String msg) {
        // tvStatus.setText(msg);
        binding.giveawaycategory.setEnabled(true);
        binding.giveawaycategory.setEnabled(true);
        binding.specialAll.setEnabled(true);
        binding.specialFood.setEnabled(true);
        binding.specialGroc.setEnabled(true);
        binding.specialElec.setEnabled(true);
        binding.specialFash.setEnabled(true);
        binding.specialHealth.setEnabled(true);
        binding.specialHome.setEnabled(true);
        binding.specialAutomob.setEnabled(true);
        binding.specialBeauty.setEnabled(true);
        binding.specialEdu.setEnabled(true);
        binding.specialEnter.setEnabled(true);
        binding.specialHardware.setEnabled(true);
        binding.specialFinancial.setEnabled(true);
        binding.specialGifts.setEnabled(true);
        binding.specialPets.setEnabled(true);
        binding.specialTravels.setEnabled(true);

        binding.locationPermissionTxt.setVisibility(View.VISIBLE);
        binding.locationPermissionTxt.setText(msg);

        binding.recyclerViewLocation.setVisibility(View.GONE);
        binding.progressLoading.setVisibility(View.VISIBLE);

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

                    if("1".equals(specialFilterRefresh)){
                        adapterCreatorList.getData().clear();
                        adapterCreatorList.notifyDataSetChanged();
                    }else{

                    }

                    specialFilterTxt = "0";

                    binding.locationPermissionTxt.setVisibility(View.GONE);
                    // Clear old data and add new list
//                    adapterCreatorList.getData().clear();
//                    adapterCreatorList.notifyDataSetChanged();

                    // Change button text color
                    binding.allFilterTxt.setTextColor(Color.parseColor("#FFFFFF"));
                    binding.allFilter.setBackgroundResource(R.drawable.circle_button_tab1);


                    binding.specialFilterTxt.setTextColor(Color.parseColor("#4d43fe"));
                    binding.specialFilter.setBackgroundResource(R.drawable.circle_button_tab2);

                    //HIDE
                    binding.layoutBanner.setVisibility(View.VISIBLE);
                    binding.shimmerLayout.setVisibility(View.VISIBLE);
                    binding.recyclerViewPrediction.setVisibility(View.VISIBLE);
                    binding.specialTitle.setVisibility(View.VISIBLE);
                    binding.recyclerViewPredictionType7.setVisibility(View.VISIBLE);
                    binding.progressLoading.setVisibility(View.GONE);

                    callApiGiveAwayCreator("15,16",0);
                    checkSpecialRequest();
                    callFollowCount(saveduserID);

                    binding.giveawaycategory.setVisibility(View.GONE);
                    binding.creatorBanner.setVisibility(View.GONE);

                    d.dismiss();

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
        //checkPermissions();
        new AlertDialog.Builder(getContext())
                .setTitle("Permission Denied")
                .setMessage("Enable in: Settings → Apps → [App] → Permissions → Location")
                .setPositiveButton("Open Settings", (d, w) -> openAppSettings())
                .setNegativeButton("Cancel", (d, w) -> {
                    //btnGetLocation.setEnabled(true);
                    setStatus("Location unavailable.");
                    d.dismiss();
                })
                .show();
    }

    private void openAppSettings() {
        startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getContext().getPackageName(), null))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    private void locationEnableContent() {


        String fullText = "You need to provide location permission to access this giveaway, Allow Permission";

        SpannableString spannable = new SpannableString(fullText);

        int start = fullText.indexOf("Allow Permission");
        int end = start + "Allow Permission".length();

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                // Handle click here
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(Color.BLUE);
                ds.setUnderlineText(true);
            }
        };

        spannable.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        binding.locationContent.setText(spannable);
        binding.locationContent.setMovementMethod(LinkMovementMethod.getInstance());
        binding.locationContent.setHighlightColor(Color.TRANSPARENT);

    }


}
