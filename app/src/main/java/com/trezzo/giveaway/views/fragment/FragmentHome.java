package com.trezzo.giveaway.views.fragment;

import static android.content.Context.WINDOW_SERVICE;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.adapter.AdapterCreatorList;
import com.trezzo.giveaway.adapter.AdapterGiveaway;
import com.trezzo.giveaway.adapter.AdapterGiveaway11;
import com.trezzo.giveaway.controllers.APIFollowCount;
import com.trezzo.giveaway.controllers.APIGiveAwayType11;
import com.trezzo.giveaway.controllers.APIGiveAwayType7;
import com.trezzo.giveaway.controllers.APIGiveawayCreator;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.databinding.FragmentHomeBinding;
import com.trezzo.giveaway.views.activity.LinkPreview;
import com.trezzo.giveaway.views.activity.MainActivity;
import com.trezzo.giveaway.views.activity.QRScannerActivity;
import com.trezzo.giveaway.views.activity.detailpage.DetailActivity;
import com.trezzo.giveaway.controllers.APIGiveAway;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;


public class FragmentHome extends Fragment {
    private FragmentHomeBinding binding;
    int currentPage = 0,currentPage2 = 0,limitValue=0 ;

    // ********* STRING DATA *********
    String saveduserID,saveduserName,saveSpecialBuy,savetypeDecision,savedfollowerCount;
    private final Handler sliderHandler = new Handler();

    // ********* API CALL *********
    APIGiveAway apiGiveAway;

    APIGiveawayCreator apiGiveawayCreator;

    boolean isLoading = false;

    boolean isLoadingValue = false;
    APIGiveAwayType11 apiGiveAwayType11;
    APIProfile apiProfile;

    AdapterCreatorList adapterCreatorList;
    APIGiveAwayType7 apiGiveAwayType7;

    Animation slideDown;

    String calculateData = "0";

    private ActivityResultLauncher<String> cameraPermissionLauncher;

    private boolean isFollowerCountFetched = false;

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


//    protected void attachBaseContext(Context newBase) {
//        Configuration config = newBase.getResources().getConfiguration();
//        config.fontScale = 1.0f; // Disable system font scaling
//        Context context = newBase.createConfigurationContext(config);
//        super.attachBaseContext(context);
//    }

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
                R.layout.slider_home_1,
                R.layout.slider_home_2,
                R.layout.slider_home_3
        };

        HomeBannerAdapter adapter = new HomeBannerAdapter(getContext(), layouts);
        binding.viewPagerImageSlider.setAdapter(adapter);


        binding.txtUsername.setText("Hi, "+saveduserName);
        binding.viewPagerImageSlider.setOffscreenPageLimit(layouts.length);
        // Calculate the middle position for infinite looping
        int middlePosition = Integer.MAX_VALUE / 2;
        int startPosition = middlePosition - (middlePosition % layouts.length);
        binding.viewPagerImageSlider.setCurrentItem(startPosition, false);

        binding.pageIndicatorView.setCount(layouts.length);

        binding.viewPagerImageSlider.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                // Update the indicator to show the correct position
                binding.pageIndicatorView.setSelection(position % layouts.length);
            }
        });


        CompositePageTransformer compositePageTransformer = new CompositePageTransformer();
        compositePageTransformer.addTransformer(new MarginPageTransformer(25));
        compositePageTransformer.addTransformer(new ViewPager2.PageTransformer() {
            @Override
            public void transformPage(@NonNull View page, float position) {
                float r = 1 - Math.abs(position);
                // page.setScaleY(0.85f + r * 0.15f);
            }
        });
        binding.viewPagerImageSlider.setPageTransformer(compositePageTransformer);
        binding.viewPagerImageSlider.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                sliderHandler.removeCallbacks(sliderRunnable);
                sliderHandler.postDelayed(sliderRunnable, 4000); // slide duration 2 seconds
            }
        });

        binding.viewPagerImageSlider.setClipToPadding(false);
        binding.viewPagerImageSlider.setClipChildren(false);
        binding.viewPagerImageSlider.getChildAt(0).setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);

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

                            callApiGiveAwayCreator("15", currentPage);
                        }
                    }
                });


        binding.rewardClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), MainActivity.class);
                intent.putExtra(MainActivity.EXTRA_NAV, R.id.nav_reward);
               // intent.putExtra("extra_data", "some_value"); // 👈 pass extra data
// safe flags so we reuse existing MainActivity if present
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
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


        callApiGiveAwayCreator("15",0);
        checkSpecialRequest();





        callFollowCount(saveduserID);



        return root;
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
                    binding.alerterror.nodataError.setVisibility(View.GONE);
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
                binding.specialTitle.setVisibility(View.GONE);
                binding.shimmerLayout.setVisibility(View.GONE);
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

        sliderHandler.postDelayed(sliderRunnable, 4000);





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


}
