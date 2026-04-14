package com.trezzo.giveaway.adapter;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.util.SparseIntArray;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.databinding.ItemGiveawayType7Binding;
import com.trezzo.giveaway.repository.RepoGiveawayContest;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class AdapterCreatorList extends RecyclerView.Adapter<AdapterCreatorList.CustomViewHolder> {

    private List<RepoGiveawayContest> repoGiveawayList;
    private Context context;
    private  Activity activity;
    String formattedTime;
    String editCoinValue;

    private AdapterCreatorList.OnItemClickListener onItemClickListener;

    private List<List<Integer>> itemImageSets = new ArrayList<>();
    private List<List<Integer>> itemImageSets2 = new ArrayList<>();
    private List<List<Integer>> itemGiftSets = new ArrayList<>();



    // remember assigned gradient index for each adapter position
    private SparseIntArray assignedGradients = new SparseIntArray();

    // random generator (reuse instead of creating each bind)
    private Random random = new Random();

    private int[] androidColors;


    private AdapterCreatorList.OnCountdownFinishListener onCountdownFinishListener;
    // listener for countdown finish
    public interface OnCountdownFinishListener {
        void onCountdownFinished(int position, RepoGiveawayContest item);
    }

    public void setOnCountdownFinishListener(AdapterCreatorList.OnCountdownFinishListener listener) {
        this.onCountdownFinishListener = listener;
    }

    public AdapterCreatorList(Activity activity, Context context, List<RepoGiveawayContest> repoGiveawayList) {
        this.activity = activity;
        this.context = context;
        this.repoGiveawayList = repoGiveawayList;

        if (context == null) {

        } else {
            this.androidColors = context.getResources().getIntArray(R.array.androidcolors);
        }

        //  generateGradients();   // pre-generate gradients
        // pre-generate images
        //   generateGiftSets();   // pre-generate images
    }




    // Interface for item click callback
    public interface OnItemClickListener {
        void onItemClick(int position, RepoGiveawayContest item);
    }

    // Method to set the listener
    public void setOnItemClickListener(AdapterCreatorList.OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }


    public void clearData() {

        if (this.repoGiveawayList != null) {
            this.repoGiveawayList.clear();
        }
    }

    public List<RepoGiveawayContest> getData() {
        return repoGiveawayList;
    }


    class CustomViewHolder extends RecyclerView.ViewHolder {

        ItemGiveawayType7Binding binding;
        public CountDownTimer countDownTimer;
        CustomViewHolder(ItemGiveawayType7Binding binding) {
            super(binding.getRoot());
            this.binding = binding;


        }


    }

    @Override
    public AdapterCreatorList.CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        ItemGiveawayType7Binding binding = ItemGiveawayType7Binding.inflate(layoutInflater, parent, false);
        return new AdapterCreatorList.CustomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(AdapterCreatorList.CustomViewHolder holder, int position) {



        RepoGiveawayContest item = repoGiveawayList.get(position);

//        if(repoGiveawayList.get(position).getGiveawayType().equals("8") || repoGiveawayList.get(position).getGiveawayType().equals("9") || repoGiveawayList.get(position).getGiveawayType().equals("10")){
//
//           // generateImageSets2();
//            List<Integer> images = itemImageSets2.get(position);
//            holder.binding.prize1.setImageResource(images.get(0));
//            holder.binding.prize2.setImageResource(images.get(1));
//            holder.binding.prize3.setImageResource(images.get(2));
//
//        }else{
//          //  generateImageSets();
//            List<Integer> images = itemImageSets.get(position);
//            holder.binding.prize1.setImageResource(images.get(0));
//            holder.binding.prize2.setImageResource(images.get(1));
//            holder.binding.prize3.setImageResource(images.get(2));
//        }
//




        int assignedIndex = assignedGradients.get(position);
        //int[] colors = gradients[assignedIndex];

//        GradientDrawable gd = new GradientDrawable(
//                GradientDrawable.Orientation.TOP_BOTTOM,
//                colors
//        );
//        gd.setCornerRadius(dpToPx(holder.itemView.getContext(), 15));

        //holder.binding.mainLayout.setBackground(gd);

        holder.binding.giveawayName.setText(repoGiveawayList.get(position).getGiveawayName());

        String contestType = repoGiveawayList.get(position).getGiveawayType();

        SimpleDateFormat inputFormat2 = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");

        // Output format (12-hour with AM/PM)
        SimpleDateFormat outputFormat2 = new SimpleDateFormat("hh:mm a");

        try {
            Date date = inputFormat2.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            formattedTime = outputFormat2.format(date);
            System.out.println(formattedTime); // Output: 10:30 PM
        } catch (ParseException e) {
            e.printStackTrace();
        }

        if(contestType.equals("1")){

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.iphone) // shown while loading
                    .load(R.drawable.iphone)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Predict & Win\n#iPhone17");
            holder.binding.giveawayDesc.setText("Predict 5 Digit Number before "+formattedTime);

        }else if(contestType.equals("2")){

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.samsung) // shown while loading
                    .load(R.drawable.samsung)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Predict & Win\n#SamsungFold6");
            holder.binding.giveawayDesc.setText("Predict 5 Digit Number before "+formattedTime);

        }else if(contestType.equals("3")){

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sonytv) // shown while loading
                    .load(R.drawable.sonytv)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Predict & Win\n#Sony Tv");
            holder.binding.giveawayDesc.setText("Predict 5 Digit Number before "+formattedTime);

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);



        }else if(contestType.equals("4")){

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.prize500) // shown while loading
                    .load(R.drawable.prize500)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Predict & Win\n₹5000 Cash");
            holder.binding.giveawayDesc.setText("Predict 4 Digit Number before "+formattedTime);

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);


        } else if(contestType.equals("5")){

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.prize10) // shown while loading
                    .load(R.drawable.prize10)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Predict & Win\n₹10 Cash");
            holder.binding.giveawayDesc.setText("Predict 2 Digit Number before "+formattedTime);

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

        } else if(contestType.equals("7")){

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sparkle) // shown while loading
                    .load(R.drawable.sparkle)
                    .into(holder.binding.sparkle);



//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    holder.binding.giveawayInfoLay.setVisibility(View.GONE);
//                    holder.binding.giveawayInfo.setVisibility(View.VISIBLE);
//                }
//            }, 3000);

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sonytv) // shown while loading
                    .load(R.drawable.sonytv)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Predict & Win \n₹"+ repoGiveawayList.get(position).getContestTypeNine());

            if(repoGiveawayList.get(position).getWinInviter().equals("1")){
                holder.binding.type7Progress.setVisibility(View.VISIBLE);
                holder.binding.type7Click.setVisibility(View.GONE);

                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getTotalUniqueJoined() +" / 2,50,000 filled");
                holder.binding.giveawayDesc.setText("Predict 3 Digit Number\n(000 to 999)");

                holder.binding.progressBar2.setMax(250000);
                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getTotalJoined()));
                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));

                Glide.with(context)
                        .asGif()
                        .placeholder(R.drawable.mggvwy) // shown while loading
                        .load(R.drawable.mggvwy)
                        .into(holder.binding.giveawayInfoImg);

                holder.binding.sponsorTitle.setVisibility(View.GONE);


            } else if(repoGiveawayList.get(position).getWinInviter().equals("2")) {

                //INSTA

                holder.binding.alertPredictionClick.setBackgroundResource(R.drawable.insta_btn);

                holder.binding.giveawayDesc.setText("Predict 5 Digit Number & Win Cash Prize");
                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.type7Click.setVisibility(View.VISIBLE);
                holder.binding.btnTxt.setText("Follow");

                Glide.with(context)
                        .asBitmap()
                        .placeholder(R.drawable.ultrainsta) // shown while loading
                        .load(R.drawable.ultrainsta)
                        .into(holder.binding.giveawayInfoImg);


            } else if(repoGiveawayList.get(position).getWinInviter().equals("3")) {

                //YOUTUBE
                holder.binding.alertPredictionClick.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));
                holder.binding.giveawayDesc.setText("Predict 5 Digit Number & Win Cash Prize");
                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.type7Click.setVisibility(View.VISIBLE);
                holder.binding.btnTxt.setText("Subscribe");
                Glide.with(context)
                        .asBitmap()
                        .placeholder(R.drawable.card_background) // shown while loading
                        .load(repoGiveawayList.get(position).getPageImage())
                        .into(holder.binding.giveawayInfoImg);

            } else if(repoGiveawayList.get(position).getWinInviter().equals("4")) {

                //PLAYSTORE
                holder.binding.alertPredictionClick.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#222936")));

                holder.binding.giveawayDesc.setText("Predict 5 Digit Number & Win Cash Prize");
                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.type7Click.setVisibility(View.VISIBLE);
                holder.binding.btnTxt.setText("Install");

                Glide.with(context)
                        .asBitmap()
                        .placeholder(R.drawable.sampleback4) // shown while loading
                        .load(R.drawable.sampleback4)
                        .into(holder.binding.giveawayInfoImg);

            }else{

                holder.binding.type7Progress.setVisibility(View.VISIBLE);
                holder.binding.type7Click.setVisibility(View.GONE);
                holder.binding.giveawayDesc.setText("Predict 2 Digit Number\n(00 to 99)");
                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getTotalUniqueJoined() +" / 1,00,000 filled");
                holder.binding.progressBar2.setMax(100000);
                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getTotalJoined()));
                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                holder.binding.sponsorTitle.setVisibility(View.GONE);

                Glide.with(context)
                        .asGif()
                        .placeholder(R.drawable.splgiveaway) // shown while loading
                        .load(R.drawable.splgiveaway)
                        .into(holder.binding.giveawayInfoImg);


            }


        } else if(contestType.equals("8")){

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            holder.binding.layout4.setVisibility(View.VISIBLE);
            holder.binding.layout1.setVisibility(View.GONE);

            holder.binding.teamName1.setText(repoGiveawayList.get(position).getTeamName1());
            holder.binding.teamName2.setText(repoGiveawayList.get(position).getTeamName2());



            Glide.with(holder.itemView.getContext())
                    .load(repoGiveawayList.get(position).getTeamImage1())
                    .placeholder(R.drawable.india)
                    .into(holder.binding.teamImg1);

            Glide.with(holder.itemView.getContext())
                    .load(repoGiveawayList.get(position).getTeamImage2())
                    .placeholder(R.drawable.australia)
                    .into(holder.binding.teamImg2);

            holder.binding.typeCricPrize.setText("iPhone17");
            holder.binding.typeCricPrizeBcg.setBackgroundResource(R.drawable.win_background);

            holder.binding.typeCricPrize.setTextColor(Color.parseColor("#1E88E5")); // white text

            holder.binding.typeCricBcg.setBackgroundResource(R.drawable.win_background4);

        } else if(contestType.equals("9")){

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            holder.binding.layout4.setVisibility(View.VISIBLE);
            holder.binding.layout1.setVisibility(View.GONE);

            holder.binding.teamName1.setText(repoGiveawayList.get(position).getTeamName1());
            holder.binding.teamName2.setText(repoGiveawayList.get(position).getTeamName2());




            Glide.with(holder.itemView.getContext())
                    .load(repoGiveawayList.get(position).getTeamImage1())
                    .placeholder(R.drawable.india)
                    .into(holder.binding.teamImg1);

            Glide.with(holder.itemView.getContext())
                    .load(repoGiveawayList.get(position).getTeamImage2())
                    .placeholder(R.drawable.australia)
                    .into(holder.binding.teamImg2);

            holder.binding.typeCricPrize.setText("₹"+repoGiveawayList.get(position).getContestTypeNine());
            holder.binding.typeCricBcg.setBackgroundResource(R.drawable.win_background5);

            holder.binding.typeCricPrizeBcg.setBackgroundResource(R.drawable.win_background2);
            holder.binding.typeCricPrize.setTextColor(Color.parseColor("#5E35B1"));


        } else if(contestType.equals("10")){

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            holder.binding.layout4.setVisibility(View.VISIBLE);
            holder.binding.layout1.setVisibility(View.GONE);

            holder.binding.teamName1.setText(repoGiveawayList.get(position).getTeamName1());
            holder.binding.teamName2.setText(repoGiveawayList.get(position).getTeamName2());



            Glide.with(holder.itemView.getContext())
                    .load(repoGiveawayList.get(position).getTeamImage1())
                    .placeholder(R.drawable.india)
                    .into(holder.binding.teamImg1);

            Glide.with(holder.itemView.getContext())
                    .load(repoGiveawayList.get(position).getTeamImage2())
                    .placeholder(R.drawable.australia)
                    .into(holder.binding.teamImg2);

            holder.binding.typeCricPrize.setText("₹"+repoGiveawayList.get(position).getContestTypeNine()+" Rupees");
            holder.binding.typeCricBcg.setBackgroundResource(R.drawable.win_background6);

            holder.binding.typeCricPrizeBcg.setBackgroundResource(R.drawable.win_background3);
            holder.binding.typeCricPrize.setTextColor(Color.parseColor("#FB8C00"));


        }else if(contestType.equals("15") ){

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sparkle) // shown while loading
                    .load(R.drawable.sparkle)
                    .into(holder.binding.sparkle);



//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    holder.binding.giveawayInfoLay.setVisibility(View.GONE);
//                    holder.binding.giveawayInfo.setVisibility(View.VISIBLE);
//                }
//            }, 3000);

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sonytv) // shown while loading
                    .load(R.drawable.sonytv)
                    .into(holder.binding.giveawayImg);

            if(TextUtils.isEmpty(repoGiveawayList.get(position).getResultPublished())) {
                holder.binding.layout2.setVisibility(View.GONE);
            }
            else if(repoGiveawayList.get(position).getResultPublished().equals("1")){
                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.view2.setVisibility(View.GONE);
                holder.binding.sparkle.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.layout3.setVisibility(View.VISIBLE);


            }else{
                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.view2.setVisibility(View.VISIBLE);
                holder.binding.sparkle.setVisibility(View.VISIBLE);
            }



            if(repoGiveawayList.get(position).getVerified().equals("1")) {

                holder.binding.prizeTitle.setVisibility(View.VISIBLE);

                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.type7Progress.setVisibility(View.GONE);


            }else if(repoGiveawayList.get(position).getVerified().equals("2")) {



                if(repoGiveawayList.get(position).getIsFirstTime().equals("1")){
                    holder.binding.prizeTitle.setVisibility(View.VISIBLE);
                    holder.binding.assuredColor.setBackgroundTintList(
                            ColorStateList.valueOf(Color.parseColor("#006BCD")) // example color
                    );

                }else{
                    holder.binding.prizeTitle.setVisibility(View.GONE);
                }

                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.VISIBLE);

                double getCount = Double.parseDouble(repoGiveawayList.get(position).getContestTypeNine());
                String getTotalCount = formatNumberIndia2(getCount);

                int count = Integer.parseInt(repoGiveawayList.get(position).getContestTypeNine());
                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getTotalUniqueJoined() +" / " +getTotalCount+" filled");
                holder.binding.progressBar2.setMax(count);
                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getTotalUniqueJoined()));
                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));



            }else{

                if(repoGiveawayList.get(position).getIsFirstTime().equals("1")){
                    holder.binding.prizeTitle.setVisibility(View.VISIBLE);

                    holder.binding.assuredColor.setBackgroundTintList(
                            ColorStateList.valueOf(Color.parseColor("#006BCD")) // example color
                    );

                }else{
                    holder.binding.prizeTitle.setVisibility(View.GONE);
                }



                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.type7Progress.setVisibility(View.GONE);



            }




            if(repoGiveawayList.get(position).getChannelType().equals("1")) {


                if(contestType.equals("17")){

                    holder.binding.dialogBlur.setVisibility(View.GONE);
                }else{

                    if(repoGiveawayList.get(position).getPostlink().isEmpty()){
                        holder.binding.dialogBlur.setVisibility(View.VISIBLE);
                        float radius = 0.3f;

                        View decorView = activity.getWindow().getDecorView();
                        // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
                        ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);

                        Drawable windowBackground = decorView.getBackground();

                        holder.binding.dialogUploadscreen.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
                                .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
                                .setBlurRadius(radius);
                    }else{
                        holder.binding.dialogBlur.setVisibility(View.GONE);
                    }

                }



                Drawable drawable = ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.cardback_youtube
                );
                // holder.binding.mainLayout.setBackground(drawable);

                //YOUTUBE

                if(repoGiveawayList.get(position).getVerified().equals("1")) {

                    holder.binding.giveawayTitle.setText("Subscribe & Win ₹" + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");



                }else if(repoGiveawayList.get(position).getVerified().equals("2")) {

                    holder.binding.giveawayTitle.setText("Subscribe & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    if(repoGiveawayList.get(position).getWinTitle()== null || repoGiveawayList.get(position).getWinTitle().isEmpty()){
                        holder.binding.giveawayTitle.setText("Subscribe & Win ₹" + repoGiveawayList.get(position).getContestTypeNine());
                        holder.binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                        holder.binding.giveawayTitle.setText("Win " + repoGiveawayList.get(position).getWinTitle());
                        holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());

                    }

                }

                holder.binding.sponsorTitle.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
              //  holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.VISIBLE);
                holder.binding.promotedtitle.setText("Subscribe");


                Glide.with(context)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(repoGiveawayList.get(position).getPageImage())
                        .into(holder.binding.giveawayInfoImg);

                holder.binding.iconText.setVisibility(View.VISIBLE);
                holder.binding.iconText.setText(item.getGiveawayName());
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

                holder.binding.imgProfile.setImageResource(R.drawable.user_name_profile);
                holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);



            } else if(repoGiveawayList.get(position).getChannelType().equals("2")) {

                //INSTA
                if(contestType.equals("17")){

                    holder.binding.dialogBlur.setVisibility(View.GONE);
                }else{
                    if(repoGiveawayList.get(position).getPostlink().isEmpty()){
                        holder.binding.dialogBlur.setVisibility(View.VISIBLE);
                        float radius = 0.3f;

                        View decorView = activity.getWindow().getDecorView();
                        // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
                        ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);

                        Drawable windowBackground = decorView.getBackground();

                        holder.binding.dialogUploadscreen.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
                                .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
                                .setBlurRadius(radius);
                    }else{
                        holder.binding.dialogBlur.setVisibility(View.GONE);
                    }
                }



                Drawable drawable = ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.cardback_insta
                );
                // holder.binding.mainLayout.setBackground(drawable);

                if(repoGiveawayList.get(position).getVerified().equals("1")) {
                    holder.binding.giveawayTitle.setText("Follow & Win ₹" + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");

                }else if(repoGiveawayList.get(position).getVerified().equals("2")) {

                    holder.binding.giveawayTitle.setText("Follow & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    if(repoGiveawayList.get(position).getWinTitle()== null || repoGiveawayList.get(position).getWinTitle().isEmpty()){
                        holder.binding.giveawayTitle.setText("Follow & Win ₹" + repoGiveawayList.get(position).getContestTypeNine());
                        holder.binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                        holder.binding.giveawayTitle.setText("Win " + repoGiveawayList.get(position).getWinTitle());
                        holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());

                    }


                }

                holder.binding.promotedtitleback.setBackgroundResource(R.drawable.insta_btn);
                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
           //     holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.VISIBLE);
                holder.binding.promotedtitle.setText("Follow");


                Glide.with(context)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(repoGiveawayList.get(position).getPageImage())
                        .into(holder.binding.giveawayInfoImg);

                holder.binding.iconText.setVisibility(View.VISIBLE);
                holder.binding.iconText.setText(item.getGiveawayName());
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

                holder.binding.imgProfile.setImageResource(R.drawable.user_name_profile);
                holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);




            } else if(repoGiveawayList.get(position).getChannelType().equals("4")) {

                //PLAYSTORE
                holder.binding.alertPredictionClick.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#222936")));

                holder.binding.giveawayDesc.setText("Predict 5 Digit Number & Win Cash Prize");
                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
            //    holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.type7Click.setVisibility(View.VISIBLE);
                holder.binding.btnTxt.setText("Install");

                Glide.with(context)
                        .asBitmap()
                        .placeholder(R.drawable.sampleback4) // shown while loading
                        .load(R.drawable.sampleback4)
                        .into(holder.binding.giveawayInfoImg);

            }else{

                holder.binding.type7Progress.setVisibility(View.VISIBLE);
                holder.binding.type7Click.setVisibility(View.GONE);
                holder.binding.giveawayDesc.setText("Predict 2 Digit Number\n(00 to 99)");
                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getTotalUniqueJoined() +" / 1,00,000 filled");
                holder.binding.progressBar2.setMax(100000);
                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getTotalJoined()));
                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                holder.binding.sponsorTitle.setVisibility(View.GONE);

                Glide.with(context)
                        .asGif()
                        .placeholder(R.drawable.splgiveaway) // shown while loading
                        .load(R.drawable.splgiveaway)
                        .into(holder.binding.giveawayInfoImg);


            }


        }else if(contestType.equals("16")){

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sparkle) // shown while loading
                    .load(R.drawable.sparkle)
                    .into(holder.binding.sparkle);



//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    holder.binding.giveawayInfoLay.setVisibility(View.GONE);
//                    holder.binding.giveawayInfo.setVisibility(View.VISIBLE);
//                }
//            }, 3000);

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sonytv) // shown while loading
                    .load(R.drawable.sonytv)
                    .into(holder.binding.giveawayImg);

            if(TextUtils.isEmpty(repoGiveawayList.get(position).getResultPublished())) {
                holder.binding.layout2.setVisibility(View.GONE);
            }
            else if(repoGiveawayList.get(position).getResultPublished().equals("1")){
                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.view2.setVisibility(View.GONE);
                holder.binding.sparkle.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.layout3.setVisibility(View.VISIBLE);


            }else{
                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.view2.setVisibility(View.VISIBLE);
                holder.binding.sparkle.setVisibility(View.VISIBLE);
            }





                if(repoGiveawayList.get(position).getIsFirstTime().equals("1")){
                    holder.binding.prizeTitle.setVisibility(View.VISIBLE);
                    holder.binding.assuredColor.setBackgroundTintList(
                            ColorStateList.valueOf(Color.parseColor("#006BCD")) // example color
                    );

                }else{
                    holder.binding.prizeTitle.setVisibility(View.GONE);
                }

                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.VISIBLE);

                double getCount = Double.parseDouble(repoGiveawayList.get(position).getUserLimit());
                String getTotalCount = formatNumberIndia2(getCount);

                int count = Integer.parseInt(repoGiveawayList.get(position).getUserLimit());
                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getTotalUniqueJoined() +" / " +getTotalCount+" filled");
                holder.binding.progressBar2.setMax(count);
                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getTotalUniqueJoined()));
                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));







            if(repoGiveawayList.get(position).getChannelType().equals("1")) {



                    if(repoGiveawayList.get(position).getPostlink().isEmpty()){
                        holder.binding.dialogBlur.setVisibility(View.VISIBLE);
                        float radius = 0.3f;

                        View decorView = activity.getWindow().getDecorView();
                        // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
                        ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);

                        Drawable windowBackground = decorView.getBackground();

                        holder.binding.dialogUploadscreen.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
                                .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
                                .setBlurRadius(radius);
                    }else{
                        holder.binding.dialogBlur.setVisibility(View.GONE);
                    }





                Drawable drawable = ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.cardback_youtube
                );
                // holder.binding.mainLayout.setBackground(drawable);

                //YOUTUBE

                if(repoGiveawayList.get(position).getVerified().equals("1")) {

                    if(repoGiveawayList.get(position).getWinTitle()== null || repoGiveawayList.get(position).getWinTitle().isEmpty()){
                        holder.binding.giveawayTitle.setText("Subscribe & Win ₹" + repoGiveawayList.get(position).getContestTypeNine());
                        holder.binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                        holder.binding.giveawayTitle.setText("Win " + repoGiveawayList.get(position).getWinTitle());
                        holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());

                    }




                }else if(repoGiveawayList.get(position).getVerified().equals("0")) {


                    if(repoGiveawayList.get(position).getWinTitle()== null || repoGiveawayList.get(position).getWinTitle().isEmpty()){
                        holder.binding.giveawayTitle.setText("Subscribe & Win ₹" + repoGiveawayList.get(position).getContestTypeNine());
                        holder.binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                        holder.binding.giveawayTitle.setText("Win " + repoGiveawayList.get(position).getWinTitle());
                        holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());

                    }




                }else{
                    holder.binding.giveawayTitle.setText("Subscribe & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());
                }

                holder.binding.sponsorTitle.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //  holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.VISIBLE);
                holder.binding.promotedtitle.setText("Subscribe");


                Glide.with(context)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(repoGiveawayList.get(position).getPageImage())
                        .into(holder.binding.giveawayInfoImg);

                holder.binding.iconText.setVisibility(View.VISIBLE);
                holder.binding.iconText.setText(item.getGiveawayName());
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

                holder.binding.imgProfile.setImageResource(R.drawable.user_name_profile);
                holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);



            } else if(repoGiveawayList.get(position).getChannelType().equals("2")) {

                //INSTA

                    if(repoGiveawayList.get(position).getPostlink().isEmpty()){
                        holder.binding.dialogBlur.setVisibility(View.VISIBLE);
                        float radius = 0.3f;

                        View decorView = activity.getWindow().getDecorView();
                        // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
                        ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);

                        Drawable windowBackground = decorView.getBackground();

                        holder.binding.dialogUploadscreen.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
                                .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
                                .setBlurRadius(radius);
                    }else{
                        holder.binding.dialogBlur.setVisibility(View.GONE);
                    }




                Drawable drawable = ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.cardback_insta
                );
                // holder.binding.mainLayout.setBackground(drawable);

                if(repoGiveawayList.get(position).getVerified().equals("1")) {
//                    holder.binding.giveawayTitle.setText("Follow & Win ₹" + repoGiveawayList.get(position).getWinTitle());
//                    holder.binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");

                    if(repoGiveawayList.get(position).getWinTitle()== null || repoGiveawayList.get(position).getWinTitle().isEmpty()){
                        holder.binding.giveawayTitle.setText("Follow & Win ₹" + repoGiveawayList.get(position).getContestTypeNine());
                        holder.binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                        holder.binding.giveawayTitle.setText("Win " + repoGiveawayList.get(position).getWinTitle());
                        holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());

                    }

                }else if(repoGiveawayList.get(position).getVerified().equals("2")) {

                    holder.binding.giveawayTitle.setText("Follow & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    holder.binding.giveawayTitle.setText("Follow & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());

                }

                holder.binding.promotedtitleback.setBackgroundResource(R.drawable.insta_btn);
                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //     holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.VISIBLE);
                holder.binding.promotedtitle.setText("Follow");


                Glide.with(context)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(repoGiveawayList.get(position).getPageImage())
                        .into(holder.binding.giveawayInfoImg);

                holder.binding.iconText.setVisibility(View.VISIBLE);
                holder.binding.iconText.setText(item.getGiveawayName());
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

                holder.binding.imgProfile.setImageResource(R.drawable.user_name_profile);
                holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);




            } else if(repoGiveawayList.get(position).getChannelType().equals("4")) {

                //PLAYSTORE
                holder.binding.alertPredictionClick.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#222936")));

                holder.binding.giveawayDesc.setText("Predict 5 Digit Number & Win Cash Prize");
                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //    holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.type7Click.setVisibility(View.VISIBLE);
                holder.binding.btnTxt.setText("Install");

                Glide.with(context)
                        .asBitmap()
                        .placeholder(R.drawable.sampleback4) // shown while loading
                        .load(R.drawable.sampleback4)
                        .into(holder.binding.giveawayInfoImg);

            }else{

                holder.binding.type7Progress.setVisibility(View.VISIBLE);
                holder.binding.type7Click.setVisibility(View.GONE);
                holder.binding.giveawayDesc.setText("Predict 2 Digit Number\n(00 to 99)");
                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getTotalUniqueJoined() +" / 1,00,000 filled");
                holder.binding.progressBar2.setMax(100000);
                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getTotalJoined()));
                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                holder.binding.sponsorTitle.setVisibility(View.GONE);

                Glide.with(context)
                        .asGif()
                        .placeholder(R.drawable.splgiveaway) // shown while loading
                        .load(R.drawable.splgiveaway)
                        .into(holder.binding.giveawayInfoImg);


            }

        }else if(contestType.equals("17")){

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sparkle) // shown while loading
                    .load(R.drawable.sparkle)
                    .into(holder.binding.sparkle);



//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    holder.binding.giveawayInfoLay.setVisibility(View.GONE);
//                    holder.binding.giveawayInfo.setVisibility(View.VISIBLE);
//                }
//            }, 3000);

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sonytv) // shown while loading
                    .load(R.drawable.sonytv)
                    .into(holder.binding.giveawayImg);

            if(TextUtils.isEmpty(repoGiveawayList.get(position).getResultPublished())) {
                holder.binding.layout2.setVisibility(View.GONE);
            }
            else if(repoGiveawayList.get(position).getResultPublished().equals("1")){
                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.view2.setVisibility(View.GONE);
                holder.binding.sparkle.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.layout3.setVisibility(View.VISIBLE);


            }else{
                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.view2.setVisibility(View.VISIBLE);
                holder.binding.sparkle.setVisibility(View.VISIBLE);
            }



            if(repoGiveawayList.get(position).getVerified().equals("1")) {

                holder.binding.prizeTitle.setVisibility(View.VISIBLE);

                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.type7Progress.setVisibility(View.GONE);


            }else if(repoGiveawayList.get(position).getVerified().equals("0")) {



                if(repoGiveawayList.get(position).getIsFirstTime().equals("1")){
                    holder.binding.prizeTitle.setVisibility(View.VISIBLE);
                    holder.binding.assuredColor.setBackgroundTintList(
                            ColorStateList.valueOf(Color.parseColor("#006BCD")) // example color
                    );

                }else{
                    holder.binding.prizeTitle.setVisibility(View.GONE);
                }

                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.VISIBLE);

                double getCount = Double.parseDouble(repoGiveawayList.get(position).getUserLimit());
                String getTotalCount = formatNumberIndia2(getCount);

                int count = Integer.parseInt(repoGiveawayList.get(position).getUserLimit());
                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getTotalUniqueJoined() +" / " +getTotalCount+" filled");
                holder.binding.progressBar2.setMax(count);
                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getTotalUniqueJoined()));
                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));



            }else{

                if(repoGiveawayList.get(position).getIsFirstTime().equals("1")){
                    holder.binding.prizeTitle.setVisibility(View.VISIBLE);

                    holder.binding.assuredColor.setBackgroundTintList(
                            ColorStateList.valueOf(Color.parseColor("#006BCD")) // example color
                    );

                }else{
                    holder.binding.prizeTitle.setVisibility(View.GONE);
                }



                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.type7Progress.setVisibility(View.GONE);



            }




            if(repoGiveawayList.get(position).getChannelType().equals("1")) {


                if(contestType.equals("17")){

                    holder.binding.dialogBlur.setVisibility(View.GONE);
                }else{

                    if(repoGiveawayList.get(position).getPostlink().isEmpty()){
                        holder.binding.dialogBlur.setVisibility(View.VISIBLE);
                        float radius = 0.3f;

                        View decorView = activity.getWindow().getDecorView();
                        // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
                        ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);

                        Drawable windowBackground = decorView.getBackground();

                        holder.binding.dialogUploadscreen.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
                                .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
                                .setBlurRadius(radius);
                    }else{
                        holder.binding.dialogBlur.setVisibility(View.GONE);
                    }

                }



                Drawable drawable = ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.cardback_youtube
                );
                // holder.binding.mainLayout.setBackground(drawable);

                //YOUTUBE

                if(repoGiveawayList.get(position).getVerified().equals("1")) {

                    if(repoGiveawayList.get(position).getWinTitle()== null || repoGiveawayList.get(position).getWinTitle().isEmpty()){
                        holder.binding.giveawayTitle.setText("Subscribe & Win ₹" + repoGiveawayList.get(position).getContestTypeNine());
                        holder.binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                        holder.binding.giveawayTitle.setText("Win " + repoGiveawayList.get(position).getWinTitle());
                        holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());

                    }




                }else if(repoGiveawayList.get(position).getVerified().equals("0")) {


                    holder.binding.giveawayTitle.setText("Subscribe & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    holder.binding.giveawayTitle.setText("Subscribe & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());
                }

                holder.binding.sponsorTitle.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //  holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.VISIBLE);
                holder.binding.promotedtitle.setText("Subscribe");


                Glide.with(context)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(repoGiveawayList.get(position).getPageImage())
                        .into(holder.binding.giveawayInfoImg);

                holder.binding.iconText.setVisibility(View.VISIBLE);
                holder.binding.iconText.setText(item.getGiveawayName());
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

                holder.binding.imgProfile.setImageResource(R.drawable.user_name_profile);
                holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);



            } else if(repoGiveawayList.get(position).getChannelType().equals("2")) {

                //INSTA
                if(contestType.equals("17")){

                    holder.binding.dialogBlur.setVisibility(View.GONE);
                }else{
                    if(repoGiveawayList.get(position).getPostlink().isEmpty()){
                        holder.binding.dialogBlur.setVisibility(View.VISIBLE);
                        float radius = 0.3f;

                        View decorView = activity.getWindow().getDecorView();
                        // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
                        ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);

                        Drawable windowBackground = decorView.getBackground();

                        holder.binding.dialogUploadscreen.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
                                .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
                                .setBlurRadius(radius);
                    }else{
                        holder.binding.dialogBlur.setVisibility(View.GONE);
                    }
                }



                Drawable drawable = ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.cardback_insta
                );
                // holder.binding.mainLayout.setBackground(drawable);

                if(repoGiveawayList.get(position).getVerified().equals("1")) {
//                    holder.binding.giveawayTitle.setText("Follow & Win ₹" + repoGiveawayList.get(position).getWinTitle());
//                    holder.binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");

                    if(repoGiveawayList.get(position).getWinTitle()== null || repoGiveawayList.get(position).getWinTitle().isEmpty()){
                        holder.binding.giveawayTitle.setText("Follow & Win ₹" + repoGiveawayList.get(position).getContestTypeNine());
                        holder.binding.giveawayDesc.setText("Join Now & Win Rewards");
                    }else{
                        holder.binding.giveawayTitle.setText("Win " + repoGiveawayList.get(position).getWinTitle());
                        holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());

                    }

                }else if(repoGiveawayList.get(position).getVerified().equals("2")) {

                    holder.binding.giveawayTitle.setText("Follow & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    holder.binding.giveawayTitle.setText("Follow & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());

                }

                holder.binding.promotedtitleback.setBackgroundResource(R.drawable.insta_btn);
                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //     holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.VISIBLE);
                holder.binding.promotedtitle.setText("Follow");


                Glide.with(context)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(repoGiveawayList.get(position).getPageImage())
                        .into(holder.binding.giveawayInfoImg);

                holder.binding.iconText.setVisibility(View.VISIBLE);
                holder.binding.iconText.setText(item.getGiveawayName());
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

                holder.binding.imgProfile.setImageResource(R.drawable.user_name_profile);
                holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);




            } else if(repoGiveawayList.get(position).getChannelType().equals("4")) {

                //PLAYSTORE
                holder.binding.alertPredictionClick.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#222936")));

                holder.binding.giveawayDesc.setText("Predict 5 Digit Number & Win Cash Prize");
                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //    holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.type7Click.setVisibility(View.VISIBLE);
                holder.binding.btnTxt.setText("Install");

                Glide.with(context)
                        .asBitmap()
                        .placeholder(R.drawable.sampleback4) // shown while loading
                        .load(R.drawable.sampleback4)
                        .into(holder.binding.giveawayInfoImg);

            }else{

                holder.binding.type7Progress.setVisibility(View.VISIBLE);
                holder.binding.type7Click.setVisibility(View.GONE);
                holder.binding.giveawayDesc.setText("Predict 2 Digit Number\n(00 to 99)");
                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getTotalUniqueJoined() +" / 1,00,000 filled");
                holder.binding.progressBar2.setMax(100000);
                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getTotalJoined()));
                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                holder.binding.sponsorTitle.setVisibility(View.GONE);

                Glide.with(context)
                        .asGif()
                        .placeholder(R.drawable.splgiveaway) // shown while loading
                        .load(R.drawable.splgiveaway)
                        .into(holder.binding.giveawayInfoImg);


            }

        }else if(contestType.equals("18")){


            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sparkle) // shown while loading
                    .load(R.drawable.sparkle)
                    .into(holder.binding.sparkle);


            int count = Integer.parseInt(repoGiveawayList.get(position).getUserLimit());
            holder.binding.joinedUser.setText(repoGiveawayList.get(position).getJoinedCountSpcl() +" / " +repoGiveawayList.get(position).getUserLimit()+" filled");
            holder.binding.progressBar2.setMax(count);
            holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getJoinedCountSpcl()));
            holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));


            if(repoGiveawayList.get(position).getDistanceKm()== null || repoGiveawayList.get(position).getDistanceKm().isEmpty()){

                holder.binding.sponsorTitle.setVisibility(View.GONE);
                //  holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.GONE);

            }else{

                holder.binding.promotedtitleback.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#26a69a")));

                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //  holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.VISIBLE);
                holder.binding.giveawayLctnImg.setVisibility(View.VISIBLE);
                String disance = repoGiveawayList.get(position).getDistanceKm();
                holder.binding.promotedtitle.setText(repoGiveawayList.get(position).getDistanceKm()+" km");

            }



//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    holder.binding.giveawayInfoLay.setVisibility(View.GONE);
//                    holder.binding.giveawayInfo.setVisibility(View.VISIBLE);
//                }
//            }, 3000);

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sonytv) // shown while loading
                    .load(R.drawable.sonytv)
                    .into(holder.binding.giveawayImg);

            if(TextUtils.isEmpty(repoGiveawayList.get(position).getResultPublished())) {
                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.VISIBLE);
            }
            else if(repoGiveawayList.get(position).getResultPublished().equals("1")){
                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.view2.setVisibility(View.GONE);
                holder.binding.sparkle.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.layout3.setVisibility(View.VISIBLE);


            }else{
                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.VISIBLE);
                holder.binding.view2.setVisibility(View.VISIBLE);
                holder.binding.sparkle.setVisibility(View.VISIBLE);
            }


            if(repoGiveawayList.get(position).getVerified().equals("1")) {

                if(repoGiveawayList.get(position).getIsFirstTime().equals("1")){
                    holder.binding.prizeTitle.setVisibility(View.VISIBLE);
                    holder.binding.assuredColor.setBackgroundTintList(
                            ColorStateList.valueOf(Color.parseColor("#006BCD")) // example color
                    );

                }else{
                    holder.binding.prizeTitle.setVisibility(View.GONE);
                }

                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.VISIBLE);

                double getCount = Double.parseDouble(repoGiveawayList.get(position).getContestTypeNine());
                String getTotalCount = formatNumberIndia2(getCount);



            }else if(repoGiveawayList.get(position).getVerified().equals("2")) {



                if(repoGiveawayList.get(position).getIsFirstTime().equals("1")){
                    holder.binding.prizeTitle.setVisibility(View.VISIBLE);
                    holder.binding.assuredColor.setBackgroundTintList(
                            ColorStateList.valueOf(Color.parseColor("#006BCD")) // example color
                    );

                }else{
                    holder.binding.prizeTitle.setVisibility(View.GONE);
                }

                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.VISIBLE);

                double getCount = Double.parseDouble(repoGiveawayList.get(position).getContestTypeNine());
                String getTotalCount = formatNumberIndia2(getCount);

//                int count = Integer.parseInt(repoGiveawayList.get(position).getContestTypeNine());
//                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getTotalUniqueJoined() +" / " +getTotalCount+" filled");
//                holder.binding.progressBar2.setMax(count);
//                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getTotalUniqueJoined()));
//                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
//


            }else{

                if(repoGiveawayList.get(position).getIsFirstTime().equals("1")){
                    holder.binding.prizeTitle.setVisibility(View.VISIBLE);

                    holder.binding.assuredColor.setBackgroundTintList(
                            ColorStateList.valueOf(Color.parseColor("#006BCD")) // example color
                    );

                }else{
                    holder.binding.prizeTitle.setVisibility(View.GONE);
                }



                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.VISIBLE);



            }

            if(repoGiveawayList.get(position).getChannelType().equals("1")) {


//                if(repoGiveawayList.get(position).getPostlink().isEmpty()){
//                    holder.binding.dialogBlur.setVisibility(View.VISIBLE);
//                    float radius = 0.3f;
//
//                    View decorView = activity.getWindow().getDecorView();
//                    // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
//                    ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);
//
//                    Drawable windowBackground = decorView.getBackground();
//
//                    holder.binding.dialogUploadscreen.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
//                            .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
//                            .setBlurRadius(radius);
//                }else{
//                    holder.binding.dialogBlur.setVisibility(View.GONE);
//                }


                Drawable drawable = ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.cardback_youtube
                );
                // holder.binding.mainLayout.setBackground(drawable);

                //YOUTUBE

                if(repoGiveawayList.get(position).getVerified().equals("1")) {

                    holder.binding.giveawayTitle.setText("Scan QR & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");



                }else if(repoGiveawayList.get(position).getVerified().equals("2")) {

                    holder.binding.giveawayTitle.setText("Scan QR & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    holder.binding.giveawayTitle.setText("Scan QR & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");
                }

              //  holder.binding.sponsorTitle.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

              //  holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //  holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.GONE);
                holder.binding.promotedtitle.setText("Subscribe");


                Glide.with(context)
                        .asBitmap()
                        .placeholder(android.R.color.transparent)
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(repoGiveawayList.get(position).getGiveawayImage())
                        .into(holder.binding.giveawayInfoImg);

                holder.binding.iconText.setVisibility(View.VISIBLE);
                holder.binding.iconText.setText(item.getGiveawayName());
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);
                holder.binding.imgProfile.setImageResource(R.drawable.user_name_profile);
                holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);


            } else if(repoGiveawayList.get(position).getChannelType().equals("2")) {

                //INSTA

//                if(repoGiveawayList.get(position).getPostlink().isEmpty()){
//                    holder.binding.dialogBlur.setVisibility(View.VISIBLE);
//                    float radius = 0.3f;
//
//                    View decorView = activity.getWindow().getDecorView();
//                    // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
//                    ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);
//
//                    Drawable windowBackground = decorView.getBackground();
//
//                    holder.binding.dialogUploadscreen.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
//                            .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
//                            .setBlurRadius(radius);
//                }else{
//                    holder.binding.dialogBlur.setVisibility(View.GONE);
//                }

                Drawable drawable = ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.cardback_insta
                );
                // holder.binding.mainLayout.setBackground(drawable);

                if(repoGiveawayList.get(position).getVerified().equals("1")) {
                    holder.binding.giveawayTitle.setText("Scan QR & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else if(repoGiveawayList.get(position).getVerified().equals("2")) {

                    holder.binding.giveawayTitle.setText("Scan QR & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    holder.binding.giveawayTitle.setText("Scan QR & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");

                }

               // holder.binding.promotedtitleback.setBackgroundResource(R.drawable.insta_btn);
              //  holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //     holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.GONE);
                holder.binding.promotedtitle.setText("Follow");


                Glide.with(context)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(repoGiveawayList.get(position).getGiveawayImage())
                        .into(holder.binding.giveawayInfoImg);

                holder.binding.iconText.setVisibility(View.VISIBLE);
                holder.binding.iconText.setText(item.getGiveawayName());
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);
                holder.binding.imgProfile.setImageResource(R.drawable.user_name_profile);
                holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);




            } else if(repoGiveawayList.get(position).getChannelType().equals("4")) {

                //PLAYSTORE
                holder.binding.alertPredictionClick.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#222936")));

                holder.binding.giveawayDesc.setText("Predict 5 Digit Number & Win Cash Prize");
                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //    holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.type7Click.setVisibility(View.VISIBLE);
                holder.binding.btnTxt.setText("Install");

                Glide.with(context)
                        .asBitmap()
                        .placeholder(R.drawable.sampleback4) // shown while loading
                        .load(R.drawable.sampleback4)
                        .into(holder.binding.giveawayInfoImg);

            }else{

                holder.binding.type7Progress.setVisibility(View.VISIBLE);
                holder.binding.type7Click.setVisibility(View.GONE);
                holder.binding.giveawayDesc.setText("Predict 2 Digit Number\n(00 to 99)");
                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getTotalUniqueJoined() +" / 1,00,000 filled");
                holder.binding.progressBar2.setMax(100000);
                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getTotalJoined()));
                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                holder.binding.sponsorTitle.setVisibility(View.GONE);

                Glide.with(context)
                        .asGif()
                        .placeholder(R.drawable.splgiveaway) // shown while loading
                        .load(R.drawable.splgiveaway)
                        .into(holder.binding.giveawayInfoImg);


            }


        }else if(contestType.equals("19")){

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sparkle) // shown while loading
                    .load(R.drawable.sparkle)
                    .into(holder.binding.sparkle);



//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    holder.binding.giveawayInfoLay.setVisibility(View.GONE);
//                    holder.binding.giveawayInfo.setVisibility(View.VISIBLE);
//                }
//            }, 3000);

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sonytv) // shown while loading
                    .load(R.drawable.sonytv)
                    .into(holder.binding.giveawayImg);

            if(TextUtils.isEmpty(repoGiveawayList.get(position).getResultPublished())) {
                holder.binding.layout2.setVisibility(View.GONE);
            }
            else if(repoGiveawayList.get(position).getResultPublished().equals("1")){
                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.view2.setVisibility(View.GONE);
                holder.binding.sparkle.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.layout3.setVisibility(View.VISIBLE);


            }else{
                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.view2.setVisibility(View.VISIBLE);
                holder.binding.sparkle.setVisibility(View.VISIBLE);
            }


            if(repoGiveawayList.get(position).getVerified().equals("1")) {

                holder.binding.prizeTitle.setVisibility(View.VISIBLE);

                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.type7Progress.setVisibility(View.GONE);


            }else if(repoGiveawayList.get(position).getVerified().equals("2")) {



                if(repoGiveawayList.get(position).getIsFirstTime().equals("1")){
                    holder.binding.prizeTitle.setVisibility(View.VISIBLE);
                    holder.binding.assuredColor.setBackgroundTintList(
                            ColorStateList.valueOf(Color.parseColor("#006BCD")) // example color
                    );

                }else{
                    holder.binding.prizeTitle.setVisibility(View.GONE);
                }

                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.VISIBLE);

                double getCount = Double.parseDouble(repoGiveawayList.get(position).getContestTypeNine());
                String getTotalCount = formatNumberIndia2(getCount);

                int count = Integer.parseInt(repoGiveawayList.get(position).getContestTypeNine());
                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getTotalUniqueJoined() +" / " +getTotalCount+" filled");
                holder.binding.progressBar2.setMax(count);
                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getTotalUniqueJoined()));
                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));



            }else{

                if(repoGiveawayList.get(position).getIsFirstTime().equals("1")){
                    holder.binding.prizeTitle.setVisibility(View.VISIBLE);

                    holder.binding.assuredColor.setBackgroundTintList(
                            ColorStateList.valueOf(Color.parseColor("#006BCD")) // example color
                    );

                }else{
                    holder.binding.prizeTitle.setVisibility(View.GONE);
                }



                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.type7Progress.setVisibility(View.GONE);



            }

            if(repoGiveawayList.get(position).getChannelType().equals("1")) {


//                if(repoGiveawayList.get(position).getPostlink().isEmpty()){
//                    holder.binding.dialogBlur.setVisibility(View.VISIBLE);
//                    float radius = 0.3f;
//
//                    View decorView = activity.getWindow().getDecorView();
//                    // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
//                    ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);
//
//                    Drawable windowBackground = decorView.getBackground();
//
//                    holder.binding.dialogUploadscreen.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
//                            .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
//                            .setBlurRadius(radius);
//                }else{
//                    holder.binding.dialogBlur.setVisibility(View.GONE);
//                }


                Drawable drawable = ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.cardback_youtube
                );
                // holder.binding.mainLayout.setBackground(drawable);

                //YOUTUBE

                if(repoGiveawayList.get(position).getVerified().equals("1")) {

                    holder.binding.giveawayTitle.setText("Join & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");



                }else if(repoGiveawayList.get(position).getVerified().equals("2")) {

                    holder.binding.giveawayTitle.setText("Join & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    holder.binding.giveawayTitle.setText("Join & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());
                }

                holder.binding.sponsorTitle.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF0000")));

                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //  holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.GONE);
                holder.binding.promotedtitle.setText("Subscribe");


                Glide.with(context)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(repoGiveawayList.get(position).getGiveawayImage())
                        .into(holder.binding.giveawayInfoImg);

                holder.binding.iconText.setVisibility(View.VISIBLE);
                holder.binding.iconText.setText(item.getGiveawayName());
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);
                holder.binding.imgProfile.setImageResource(R.drawable.user_name_profile);
                holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);



            } else if(repoGiveawayList.get(position).getChannelType().equals("2")) {

                //INSTA

//                if(repoGiveawayList.get(position).getPostlink().isEmpty()){
//                    holder.binding.dialogBlur.setVisibility(View.VISIBLE);
//                    float radius = 0.3f;
//
//                    View decorView = activity.getWindow().getDecorView();
//                    // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
//                    ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);
//
//                    Drawable windowBackground = decorView.getBackground();
//
//                    holder.binding.dialogUploadscreen.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
//                            .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
//                            .setBlurRadius(radius);
//                }else{
//                    holder.binding.dialogBlur.setVisibility(View.GONE);
//                }

                Drawable drawable = ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.cardback_insta
                );
                // holder.binding.mainLayout.setBackground(drawable);

                if(repoGiveawayList.get(position).getVerified().equals("1")) {

                    holder.binding.giveawayTitle.setText("Join & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Predict 4 Digit Number & Win Rewards");

                }else if(repoGiveawayList.get(position).getVerified().equals("2")) {

                    holder.binding.giveawayTitle.setText("Join & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Join Now & Win Rewards");

                }else{
                    holder.binding.giveawayTitle.setText("Join & Win " + repoGiveawayList.get(position).getWinTitle());
                    holder.binding.giveawayDesc.setText("Rewards Worth ₹"+repoGiveawayList.get(position).getContestTypeNine());

                }

                holder.binding.promotedtitleback.setBackgroundResource(R.drawable.insta_btn);
                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //     holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.GONE);
                holder.binding.promotedtitle.setText("Follow");


                Glide.with(context)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(repoGiveawayList.get(position).getGiveawayImage())
                        .into(holder.binding.giveawayInfoImg);


                holder.binding.iconText.setVisibility(View.VISIBLE);
                holder.binding.iconText.setText(item.getGiveawayName());
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);
                holder.binding.imgProfile.setImageResource(R.drawable.user_name_profile);
                holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);


            } else if(repoGiveawayList.get(position).getChannelType().equals("4")) {

                //PLAYSTORE
                holder.binding.alertPredictionClick.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#222936")));

                holder.binding.giveawayDesc.setText("Predict 5 Digit Number & Win Cash Prize");
                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //    holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.type7Click.setVisibility(View.VISIBLE);
                holder.binding.btnTxt.setText("Install");

                Glide.with(context)
                        .asBitmap()
                        .placeholder(R.drawable.sampleback4) // shown while loading
                        .load(R.drawable.sampleback4)
                        .into(holder.binding.giveawayInfoImg);

            }else{

                holder.binding.type7Progress.setVisibility(View.VISIBLE);
                holder.binding.type7Click.setVisibility(View.GONE);
                holder.binding.giveawayDesc.setText("Predict 2 Digit Number\n(00 to 99)");
                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getTotalUniqueJoined() +" / 1,00,000 filled");
                holder.binding.progressBar2.setMax(100000);
                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getTotalJoined()));
                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                holder.binding.sponsorTitle.setVisibility(View.GONE);

                Glide.with(context)
                        .asGif()
                        .placeholder(R.drawable.splgiveaway) // shown while loading
                        .load(R.drawable.splgiveaway)
                        .into(holder.binding.giveawayInfoImg);


            }


        }else if(contestType.equals("20")){

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sparkle) // shown while loading
                    .load(R.drawable.sparkle)
                    .into(holder.binding.sparkle);


            if(repoGiveawayList.get(position).getDistanceKm()== null || repoGiveawayList.get(position).getDistanceKm().isEmpty()){

                holder.binding.sponsorTitle.setVisibility(View.GONE);
                //  holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.GONE);

            }else{

                holder.binding.promotedtitleback.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#26a69a")));

                holder.binding.sponsorTitle.setVisibility(View.VISIBLE);
                //  holder.binding.type7Progress.setVisibility(View.GONE);

                holder.binding.promotedtitleback.setVisibility(View.VISIBLE);
                holder.binding.giveawayLctnImg.setVisibility(View.VISIBLE);
                String disance = repoGiveawayList.get(position).getDistanceKm();
                holder.binding.promotedtitle.setText(repoGiveawayList.get(position).getDistanceKm()+" km");

            }



//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    holder.binding.giveawayInfoLay.setVisibility(View.GONE);
//                    holder.binding.giveawayInfo.setVisibility(View.VISIBLE);
//                }
//            }, 3000);

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sonytv) // shown while loading
                    .load(R.drawable.sonytv)
                    .into(holder.binding.giveawayImg);

            if(TextUtils.isEmpty(repoGiveawayList.get(position).getResultPublished())) {
                holder.binding.layout2.setVisibility(View.GONE);
            }
            else if(repoGiveawayList.get(position).getResultPublished().equals("1")){
                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.view2.setVisibility(View.GONE);
                holder.binding.sparkle.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.GONE);
                holder.binding.layout3.setVisibility(View.VISIBLE);


            }else{
                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.view2.setVisibility(View.VISIBLE);
                holder.binding.sparkle.setVisibility(View.VISIBLE);
            }



            if(repoGiveawayList.get(position).getVerified().equals("1")) {

                holder.binding.prizeTitle.setVisibility(View.VISIBLE);

                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.type7Progress.setVisibility(View.GONE);


            }else if(repoGiveawayList.get(position).getVerified().equals("0")) {



                if(repoGiveawayList.get(position).getIsFirstTime().equals("1")){
                    holder.binding.prizeTitle.setVisibility(View.VISIBLE);
                    holder.binding.assuredColor.setBackgroundTintList(
                            ColorStateList.valueOf(Color.parseColor("#006BCD")) // example color
                    );

                }else{
                    holder.binding.prizeTitle.setVisibility(View.GONE);
                }

                holder.binding.layout2.setVisibility(View.GONE);
                holder.binding.type7Progress.setVisibility(View.VISIBLE);

                double getCount = Double.parseDouble(repoGiveawayList.get(position).getUserLimit());
                String getTotalCount = formatNumberIndia2(getCount);

                int count = Integer.parseInt(repoGiveawayList.get(position).getUserLimit());
                holder.binding.joinedUser.setText(repoGiveawayList.get(position).getJoinedCountSpcl() +" / " +getTotalCount+" filled");
                holder.binding.progressBar2.setMax(count);
                holder.binding.progressBar2.setProgress(Integer.parseInt(repoGiveawayList.get(position).getJoinedCountSpcl()));
                holder.binding.progressBar2.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));



            }else{

                if(repoGiveawayList.get(position).getIsFirstTime().equals("1")){
                    holder.binding.prizeTitle.setVisibility(View.VISIBLE);

                    holder.binding.assuredColor.setBackgroundTintList(
                            ColorStateList.valueOf(Color.parseColor("#006BCD")) // example color
                    );

                }else{
                    holder.binding.prizeTitle.setVisibility(View.GONE);
                }



                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.type7Progress.setVisibility(View.GONE);



            }






                if(contestType.equals("20")){

                    holder.binding.dialogBlur.setVisibility(View.GONE);
                }else{

                    if(repoGiveawayList.get(position).getPostlink().isEmpty()){
                        holder.binding.dialogBlur.setVisibility(View.VISIBLE);
                        float radius = 0.3f;

                        View decorView = activity.getWindow().getDecorView();
                        // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
                        ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);

                        Drawable windowBackground = decorView.getBackground();

                        holder.binding.dialogUploadscreen.setupWith(rootView) // Optionally pass RenderEffectBlur or RenderScriptBlur as the second parameter
                                .setFrameClearDrawable(windowBackground) // Optional. Useful when your root has a lot of transparent background, which results in semi-transparent blurred content. This will make the background opaque
                                .setBlurRadius(radius);
                    }else{
                        holder.binding.dialogBlur.setVisibility(View.GONE);
                    }

                }



                Drawable drawable = ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.cardback_youtube
                );
                // holder.binding.mainLayout.setBackground(drawable);

                //YOUTUBE


            if(repoGiveawayList.get(position).getWinTitle()== null || repoGiveawayList.get(position).getWinTitle().isEmpty()){
                holder.binding.giveawayTitle.setText(repoGiveawayList.get(position).getGiveawayName());
                holder.binding.giveawayDesc.setText("Visit & Win ₹"+repoGiveawayList.get(position).getContestTypeNine());

            }else{
                holder.binding.giveawayTitle.setText(repoGiveawayList.get(position).getGiveawayName());
                holder.binding.giveawayDesc.setText("Win "+repoGiveawayList.get(position).getWinTitle());

            }




                Glide.with(context)
                        .asBitmap()
                        .placeholder(android.R.color.transparent) // shown while loading
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)// shown while loading
                        .load(repoGiveawayList.get(position).getGiveawayImage())
                        .into(holder.binding.giveawayInfoImg);

                holder.binding.iconText.setVisibility(View.VISIBLE);
                holder.binding.iconText.setText(item.getGiveawayName());
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", randomAndroidColor);

                holder.binding.imgProfile.setImageResource(R.drawable.user_name_profile);
                holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);



            }else{

            // Input format
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
            Date date = null;
            try {
                date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayEnddate());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            String output = outputFormat.format(date);
            holder.binding.giveawayDate.setText(output);

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(R.drawable.prize30)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Predict & Win\n₹"+repoGiveawayList.get(position).getContestTypeNine()+" Cash");
            holder.binding.giveawayDesc.setText("Predict 1 Digit Number before "+formattedTime);

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

        }


        // Set click listener for the item
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(position, item);
            }
        });

        SimpleDateFormat originalDateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        String dateString1 = repoGiveawayList.get(position).getGiveawayServerdate();
        String dateString2 = repoGiveawayList.get(position).getGiveawayEnddate();

        try {
            Date date1 = originalDateFormat.parse(dateString1);
            Date date2 = originalDateFormat.parse(dateString2);

            long differenceInSeconds = TimeUnit.MILLISECONDS.toSeconds(date2.getTime() - date1.getTime());

// cancel any previous timer for this holder to avoid multiple timers when views are recycled
            if (holder.countDownTimer != null) {
                holder.countDownTimer.cancel();
                holder.countDownTimer = null;
            }
            long millisUntilFinished = differenceInSeconds * 1000;

            holder.countDownTimer = new CountDownTimer(millisUntilFinished, 1000) {
                @Override
                public void onTick(long remainingMillis) {
                    // Use integer math on seconds to avoid TimeUnit complexity
                    long totalSeconds = remainingMillis / 1000L;
                    long hours = totalSeconds / 3600L;
                    long minutes = (totalSeconds % 3600L) / 60L;
                    long seconds = totalSeconds % 60L;

                    // Format with leading zeros
                    String strHours   = String.format("%02d", hours);
                    String strMinutes = String.format("%02d", minutes);
                    String strSeconds = String.format("%02d", seconds);

                    // Set text in each TextView
                    holder.binding.textViewHourTens.setText(strHours);
                    holder.binding.textViewMinutesTens.setText(strMinutes);
                    holder.binding.textViewSecondsTens.setText(strSeconds);

                    // Optionally hide hours TextView if zero:
                    // holder.binding.textViewHourTens.setVisibility(hours > 0 ? View.VISIBLE : View.GONE);
                }

                @Override
                public void onFinish() {
                    if (onCountdownFinishListener != null) {
                        onCountdownFinishListener.onCountdownFinished(position, item);
                    }
                    holder.binding.layout2.setVisibility(View.GONE);
                    holder.binding.type7Progress.setVisibility(View.GONE);
                    holder.binding.layout3.setVisibility(View.VISIBLE);
                    holder.binding.sparkle.setVisibility(View.GONE);

                    holder.binding.view2.setVisibility(View.GONE);


                }
            }.start();


        } catch (ParseException e) {
            e.printStackTrace();
        }


    }



    @Override
    public int getItemCount() {
        return repoGiveawayList.size();
    }

    private float dpToPx(Context c, float dp){
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, c.getResources().getDisplayMetrics());
    }

    public static String formatNumberIndia2(double number) {
        Locale indianLocale = new Locale("en", "IN");
        NumberFormat formatter = NumberFormat.getInstance(indianLocale);

        formatter.setMaximumFractionDigits(0);  // No decimals
        formatter.setMinimumFractionDigits(0);  // No decimals

        return formatter.format(number);
    }


}
