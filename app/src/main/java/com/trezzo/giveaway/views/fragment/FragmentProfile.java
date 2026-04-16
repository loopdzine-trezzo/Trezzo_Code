package com.trezzo.giveaway.views.fragment;

import static android.content.Context.MODE_PRIVATE;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.ViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.material.tabs.TabLayout;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.adapter.AdapterRefferal;
import com.trezzo.giveaway.controllers.APICommonData;
import com.trezzo.giveaway.controllers.APIFollowCount;
import com.trezzo.giveaway.controllers.APIGiveawayJoinedType;
import com.trezzo.giveaway.controllers.APIProfile;
import com.trezzo.giveaway.controllers.APIReferrals;
import com.trezzo.giveaway.controllers.APIUpdateMonth;
import com.trezzo.giveaway.controllers.ApiUpdateProfile;
import com.trezzo.giveaway.databinding.FragmentHomeBinding;
import com.trezzo.giveaway.databinding.FragmentProfileBinding;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.repository.RepoReferral;
import com.trezzo.giveaway.views.activity.MainActivity;
import com.trezzo.giveaway.views.activity.OwnGiveaway;
import com.trezzo.giveaway.views.activity.QRScannerActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FragmentProfile extends Fragment {

    private FragmentProfileBinding binding;

    String saveduserID,savedinviteCode;

    boolean isLoading = false;
    int currentPage = 0,limitValue=0 ;
    private AdapterRefferal adapterReferral;
    APIReferrals apiReferrals;
    APIProfile apiProfile;
    APICommonData apiCommonData;

    double calculateReferral;


    ExecutorService executor = Executors.newSingleThreadExecutor();
    Handler mainHandler = new Handler(Looper.getMainLooper());

    // Step 1: Define interface
    public interface OnButtonClickListener {
        void onButtonClicked(String message, String condition);
    }

    private OnButtonClickListener callback;

    private ActivityResultLauncher<String> cameraPermissionLauncher;


    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            callback = (OnButtonClickListener) context; // attach to activity
        } catch (ClassCastException e) {
            throw new ClassCastException(context.toString()
                    + " must implement OnButtonClickListener");
        }
    }

    public FragmentProfile(){
        // require a empty public constructor
    }

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        SharedPreferences sharedPref = getContext().getSharedPreferences("saveUserId", MODE_PRIVATE);
        saveduserID = sharedPref.getString("userid", "");
        savedinviteCode = sharedPref.getString("inviteCode", "");

        binding.idNestedSV.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (v.getChildAt(v.getChildCount() - 1) != null) {
                    if ((scrollY >= (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) &&
                            scrollY > oldScrollY && !isLoading) {

                        // Bottom reached
                        currentPage++;
                        binding.pageLoadingTxt.setVisibility(View.VISIBLE);
                        loadReferralPage(currentPage);
                    }
                }
            }
        });

        binding.invitecode.setText(savedinviteCode);
        binding.invitecode2.setText(savedinviteCode);
        binding.addInfo.setPaintFlags(binding.addInfo.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.addInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
// Step 2: Call the interface method
                if (callback != null) {
                    callback.onButtonClicked("Only winners can add delivery address & KYC details to receive prizes","0");
                }
            }
        });

        binding.editProfile.setPaintFlags(binding.editProfile.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.editProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                callback.onButtonClicked(binding.editProfile.getText().toString(),"4");
            }
        });

        binding.btnRefer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                referralShare();
            }
        });

        binding.mailus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendEmail();
            }
        });

        binding.privacypolicy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // URL to open
                String url = "https://forms.gle/tXsoQnjXGN4GNg368";

                // Create an intent to open browser
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            }
        });

        binding.termscondtion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // URL to open
                String url = "https://forms.gle/vFpiL8nkLCuN3EHRA";

                // Create an intent to open browser
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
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

        binding.rewardClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), MainActivity.class);
                intent.putExtra(MainActivity.EXTRA_NAV, R.id.nav_reward);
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



        //ADS


        Animation slideUp = AnimationUtils.loadAnimation(getActivity(), R.anim.slide_in_top_to_bottom);
        binding.xplayout.startAnimation(slideUp);
        binding.xplayout.setVisibility(View.VISIBLE);

        binding.btnClaim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                double value = calculateReferral;

                if (value > 100) {


                    SharedPreferences prefs = getActivity().getSharedPreferences("MonthlyPrefs", MODE_PRIVATE);

                    // Get current month + year (e.g. 2026-01)
                    String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault())
                            .format(new Date());

                    String savedMonth = prefs.getString("last_success_month", "");

                    if (!currentMonth.equals(savedMonth)) {
                        // SUCCESS – first time this month
                        //Toast.makeText(requireContext(), "Success!", Toast.LENGTH_SHORT).show();

                        // Save current month
                        prefs.edit()
                                .putString("last_success_month", currentMonth)
                                .apply();

                        sendEmail2();


                    } else {
                        // FAIL – already shown this month
                        callback.onButtonClicked(binding.earnedvalue.getText().toString(),"2");
                    }

                    // valid
                } else {
                    callback.onButtonClicked(binding.earnedvalue.getText().toString(),"1");
                }



            }
        });


        return root;
    }

    private void CallUpdateProfile(String currentMonth) {

        APIUpdateMonth apiPdfClick = new APIUpdateMonth();
        apiPdfClick.getUpdateProfile(saveduserID, currentMonth, new APIUpdateMonth.AuthResponseCallback() {

            @Override
            public void onSuccess() {
Toast.makeText(getContext(),"Succ",Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String errorCode) {
                Toast.makeText(getContext(),"Fail",Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void referralShare() {

        String shareContent;
        BitmapDrawable bitmapDrawable;


        String code = savedinviteCode;
        String shareLink = "https://play.google.com/store/apps/details?id=com.trezzo.giveaway&referrer=tracking_id%3D" + code;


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
                "\uD83D\uDCFA Sony 55\" BRAVIA 2 TV\n\n"  +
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
        File imagefolder = new File(getActivity().getCacheDir(), "images");
        Uri uri = null;
        try {
            imagefolder.mkdirs();
            File file = new File(imagefolder, "shared_image.png");
            FileOutputStream outputStream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, outputStream);
            outputStream.flush();
            outputStream.close();
            uri = FileProvider.getUriForFile(getActivity(), "com.trezzo.giveaway.fileprovider", file);
        } catch (Exception e) {
            Toast.makeText(getActivity(), "" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
        return uri;

    }

    @Override
    public void onResume() {
        super.onResume();

        callFollowCount(saveduserID);

        executor.execute(new Runnable() {
            @Override
            public void run() {
                // Background thread - doesn't block the UI

                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        loadReferralPage(currentPage);
                        loadProfileApi();

                    }
                }, 100);


            }
        });

        callMyprofile(saveduserID);
        callCommonData();

        binding.followClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), OwnGiveaway.class);
                intent.putExtra("creatorID", saveduserID);
                intent.putExtra("chooseTab", "1");
                getActivity().startActivity(intent);
            }
        });

        binding.followingClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), OwnGiveaway.class);
                intent.putExtra("creatorID", saveduserID);
                intent.putExtra("chooseTab", "2");
                getActivity().startActivity(intent);
            }
        });


    }

    private void callMyprofile(String saveduserID) {

        APIProfile  apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy, String testValue, String availbalance,String claimStatus, String ticketBalance, String transferPercentage) {


                binding.trezzocoin.setText(availbalance);


            }

            @Override
            public void onError(String errorCode) {
                // Handle error

            }



        });
    }

    private void callCommonData() {

        apiCommonData = new APICommonData();
        apiCommonData.getcommonData(new APICommonData.AuthResponseCallback() {


            @Override
            public void onSuccess(String shareValue, String shareThreshold, String actualThreshold, String referralThreshold, String referralCommision, String idreferralCommision, String referalUpi, String firebasetrigger, String updateMinimum, String updateMaximum, String referalupiFirst,String distance, String latitude, String longitude,String creatorRange,String creatorOther, String winnerRange, String winnerOther) {


//                binding.inviteinfo.setText(Html.fromHtml(
//                        "Invite Your Friends to Earn <b>₹" + referalupiFirst + "</b> for First Referral & <b>₹" + referalUpi + "</b> for Other Referrals",
//                        Html.FROM_HTML_MODE_LEGACY
//                ));

            }

            @Override
            public void onError(String errorCode) {


            }

        });
    }

    private void loadProfileApi() {

        apiProfile = new APIProfile();
        apiProfile.getprofileResponse(saveduserID, new APIProfile.AuthResponseCallback() {


            @Override
            public void onSuccess(String userName, String userEmail, String specialBuy, String testValue, String balance,String claimStatus, String ticketBalance, String transferPercentage) {

                binding.userName.setText(userName);
                binding.userEmail.setText(userEmail);

                int[] androidColors = getContext().getResources().getIntArray(R.array.androidcolors);
                Random random = new Random();

                int randomIndex1 = random.nextInt(androidColors.length);
                int randomIndex2 = random.nextInt(androidColors.length);
                while (randomIndex1 == randomIndex2) {
                    randomIndex2 = random.nextInt(androidColors.length);
                }

                int randomAndroidColor = androidColors[randomIndex2];
                String colorCode = String.format("#%06x", randomAndroidColor);

                binding.imgProfile.setImageResource(R.drawable.circle_button);
                binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);

                binding.iconText.setText(userName);



            }

            @Override
            public void onError(String errorCode) {
                // Handle error

            }



        });

    }


    private void loadReferralPage(int page) {

        if (page > limitValue) {
            binding.pageLoadingTxt.setVisibility(View.GONE);
            return;
        }

        apiReferrals = new APIReferrals();
        apiReferrals.getreferral(saveduserID, page, new APIReferrals.AuthResponseCallback() {

            @Override
            public void onSuccess(List<RepoReferral> modifiedList, String indirectCount, String directCount, int totalPage) {

                binding.pageLoadingTxt.setVisibility(View.GONE);
                binding.progressCircular.setVisibility(View.GONE);
                binding.alertNodata.nodataError.setVisibility(View.GONE);
                binding.referralCount.setText("("+directCount+")");
                binding.invitedcount.setText(directCount);

                // ✅ correct String
                int count = Integer.parseInt(directCount);
                 calculateReferral = count * 2.50;

                binding.earnedvalue.setText("₹ "+String.valueOf((int) calculateReferral));

                binding.claimNowBtn.setText("Claim ₹"+String.valueOf((int) calculateReferral));




                if (currentPage == 0) {
                    // Clear the adapter data if it's the first page
                    if (adapterReferral != null) {
                        adapterReferral.getData().clear();
                    }
                }

                if (adapterReferral == null) {

                    adapterReferral = new AdapterRefferal(getContext(),modifiedList,directCount);
                    binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
                    binding.recyclerView.setAdapter(adapterReferral);

                }else{

                    adapterReferral.getData().addAll(modifiedList);
                    adapterReferral.notifyDataSetChanged();
                }

                limitValue =totalPage-1;


            }

            @Override
            public void onError(String errorCode) {
                // Handle error
                isLoading = false;
                binding.progressCircular.setVisibility(View.GONE);
                binding.recyclerView.setVisibility(View.GONE);
                binding.alertNodata.nodataError.setVisibility(View.VISIBLE);
                binding.alertNodata.nodataTitle.setText("No Referral yet!");
                binding.alertNodata.nodataContent.setText("Start inviting your friends for extra prediction chance.");

                binding.invitedcount.setText("0");
                binding.earnedvalue.setText("0");
            }


        });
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
            Toast.makeText(requireContext(), "Gmail app is not installed", Toast.LENGTH_SHORT).show();
        }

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


    private void callFollowCount (String creatorUserID) {

        APIFollowCount apiProfile = new APIFollowCount();
        apiProfile.getFollowCount(creatorUserID, new APIFollowCount.AuthResponseCallback() {


            @Override
            public void onSuccess(String followingCount, String followerCount, String userName) {


                binding.followCount.setText(followerCount);
                binding.followingCount.setText(followingCount);
            }

            @Override
            public void onError(String errorCode) {

            }
        });
    }


    private void sendEmail2() {

        String emailsend = "contact.trezzo@gmail.com";
        String emailsubject ="Requesting Invited Rewards";
        String emailbody = "I am writing to request an invited rewards for the following details:\n" +
                "\n" +
                "User ID:"+saveduserID+"\n" +
                "Earned:"+binding.earnedvalue.getText().toString()+"\n" +
                "Your Name:"+""+"\n" +
                "Account Name:"+""+"\n" +
                "Account Number:"+""+"\n" +
                "Account IFSC:"+""+"\n" +
                "UPI ID:"+"";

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

    private void openCamera() {
        Intent intent = new Intent(getActivity(), QRScannerActivity.class);
        // intent.putExtra("createType", "18");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

}
