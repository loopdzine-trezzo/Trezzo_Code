package com.trezzo.giveaway.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.CountDownTimer;
import android.util.SparseIntArray;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.databinding.ItemGiveawayCompleteBinding;
import com.trezzo.giveaway.repository.RepoGiveawayComplete;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class AdapterGiveawayCompleted extends RecyclerView.Adapter<AdapterGiveawayCompleted.CustomViewHolder> {

    private List<RepoGiveawayComplete> repoGiveawayList;
    private Context context;
    String editCoinValue;

    private AdapterGiveawayCompleted.OnItemClickListener onItemClickListener;

    private List<List<Integer>> itemImageSets = new ArrayList<>();
    private List<List<Integer>> itemGiftSets = new ArrayList<>();
    private List<Integer> allImages = Arrays.asList(
            R.drawable.prize1,
            R.drawable.prize2,
            R.drawable.prize3
    );

    private List<Integer> giftAnimations = Arrays.asList(
            R.raw.giftyellow,
            R.raw.giftblue,
            R.raw.giftred
    );


    private int[][] gradients = {
            { Color.parseColor("#CFE8FF"), Color.parseColor("#E6F3FF"), Color.parseColor("#3FF6F6F6") }, // light blue
            { Color.parseColor("#FFEACC"), Color.parseColor("#FFF4E0"), Color.parseColor("#3FF6F6F6") }, // peach
            { Color.parseColor("#D4FFD9"), Color.parseColor("#E8FFEB"), Color.parseColor("#3FF6F6F6") }, // mint green
            { Color.parseColor("#FFD6F7"), Color.parseColor("#FFE6FA"), Color.parseColor("#3FF6F6F6") }, // pink lavender
            { Color.parseColor("#D5FFF7"), Color.parseColor("#E9FFFA"), Color.parseColor("#3FF6F6F6") }, // aqua
            { Color.parseColor("#FFD6D6"), Color.parseColor("#FFE9E9"), Color.parseColor("#3FF6F6F6") }, // soft rose

            { Color.parseColor("#FFF5CC"), Color.parseColor("#FFF9E0"), Color.parseColor("#3FF6F6F6") }, // pale yellow
            { Color.parseColor("#E0D6FF"), Color.parseColor("#F0E9FF"), Color.parseColor("#3FF6F6F6") }, // periwinkle
            { Color.parseColor("#CCFFE6"), Color.parseColor("#E0FFF2"), Color.parseColor("#3FF6F6F6") }, // turquoise mint
            { Color.parseColor("#FFD9CC"), Color.parseColor("#FFEAE0"), Color.parseColor("#3FF6F6F6") }, // coral peach
            { Color.parseColor("#D6FFFF"), Color.parseColor("#E6FFFF"), Color.parseColor("#3FF6F6F6") }, // icy cyan
            { Color.parseColor("#FFE0F5"), Color.parseColor("#FFF0FA"), Color.parseColor("#3FF6F6F6") }, // lilac blush

            { Color.parseColor("#E1FFD1"), Color.parseColor("#F0FFE5"), Color.parseColor("#3FF6F6F6") }, // soft lime
            { Color.parseColor("#FFDAD1"), Color.parseColor("#FFE9E5"), Color.parseColor("#3FF6F6F6") }, // warm salmon
            { Color.parseColor("#D1F0FF"), Color.parseColor("#E5F8FF"), Color.parseColor("#3FF6F6F6") }, // baby blue
            { Color.parseColor("#FDD1FF"), Color.parseColor("#FEE5FF"), Color.parseColor("#3FF6F6F6") }, // pastel magenta
            { Color.parseColor("#FFF0D1"), Color.parseColor("#FFF8E5"), Color.parseColor("#3FF6F6F6") }, // sand beige
            { Color.parseColor("#DAFFD1"), Color.parseColor("#EBFFE5"), Color.parseColor("#3FF6F6F6") }  // pastel green

    };


    // remember assigned gradient index for each adapter position
    private SparseIntArray assignedGradients = new SparseIntArray();

    // random generator (reuse instead of creating each bind)
    private Random random = new Random();


    private AdapterGiveawayCompleted.OnCountdownFinishListener onCountdownFinishListener;
    // listener for countdown finish
    public interface OnCountdownFinishListener {
        void onCountdownFinished(int position, RepoGiveawayComplete item);
    }

    public void setOnCountdownFinishListener(AdapterGiveawayCompleted.OnCountdownFinishListener listener) {
        this.onCountdownFinishListener = listener;
    }

    public AdapterGiveawayCompleted(Context context, List<RepoGiveawayComplete> repoGiveawayList) {
        this.context = context;
        this.repoGiveawayList = repoGiveawayList;

        //  generateGradients();   // pre-generate gradients
        //    generateImageSets();   // pre-generate images
        //  generateGiftSets();   // pre-generate images
    }

    private void generateGradients() {
        int lastIndex = -1;
        for (int i = 0; i < repoGiveawayList.size(); i++) {
            int newIndex;

            if (gradients.length == 1) {
                newIndex = 0;
            } else {
                do {
                    newIndex = random.nextInt(gradients.length);
                } while (newIndex == lastIndex);
            }

            assignedGradients.put(i, newIndex);
            lastIndex = newIndex;
        }
    }

    private void generateImageSets() {
        Random random = new Random();
        Set<String> usedCombinations = new HashSet<>();

        for (int i = 0; i < repoGiveawayList.size(); i++) {
            List<Integer> set;
            String key;
            do {
                Collections.shuffle(allImages, random);
                set = new ArrayList<>(allImages.subList(0, 3)); // pick first 4 shuffled
                key = set.toString(); // used to avoid duplicate sets
            } while (usedCombinations.contains(key));

            usedCombinations.add(key);
            itemImageSets.add(set);
        }
    }

    private void generateGiftSets() {
        Random random = new Random();
        Set<String> usedCombinations = new HashSet<>();

        for (int i = 0; i < repoGiveawayList.size(); i++) {
            List<Integer> set;
            String key;
            do {
                // make a copy so original stays intact
                List<Integer> copy = new ArrayList<>(giftAnimations);
                Collections.shuffle(copy, random);

                // pick first 3 unique items
                set = new ArrayList<>(copy.subList(0, Math.min(3, copy.size())));

                key = set.toString();
            } while (usedCombinations.contains(key));

            usedCombinations.add(key);
            itemGiftSets.add(set);
        }
    }

    // Interface for item click callback
    public interface OnItemClickListener {
        void onItemClick(int position, RepoGiveawayComplete item);
    }

    // Method to set the listener
    public void setOnItemClickListener(AdapterGiveawayCompleted.OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }


    public void clearData() {

        if (this.repoGiveawayList != null) {
            this.repoGiveawayList.clear();
        }
    }

    public List<RepoGiveawayComplete> getData() {
        return repoGiveawayList;
    }


    class CustomViewHolder extends RecyclerView.ViewHolder {

        ItemGiveawayCompleteBinding binding;
        public CountDownTimer countDownTimer;
        CustomViewHolder(ItemGiveawayCompleteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;


        }


    }

    @Override
    public AdapterGiveawayCompleted.CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        ItemGiveawayCompleteBinding binding = ItemGiveawayCompleteBinding.inflate(layoutInflater, parent, false);
        return new AdapterGiveawayCompleted.CustomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(AdapterGiveawayCompleted.CustomViewHolder holder, int position) {

        RepoGiveawayComplete item = repoGiveawayList.get(position);

        // List<Integer> giftSet = itemGiftSets.get(position);
        // Pick a random animation
        Random random2 = new Random();
        int randomIndex2 = random2.nextInt(giftAnimations.size());
        int randomAnimation = giftAnimations.get(randomIndex2);

// Set and play the random animation
        holder.binding.animationView.setAnimation(randomAnimation);
        holder.binding.animationView.playAnimation();

//        int assignedIndex = assignedGradients.get(position);
//        int[] colors = gradients[assignedIndex];
//
//        GradientDrawable gd = new GradientDrawable(
//                GradientDrawable.Orientation.TOP_BOTTOM,
//                colors
//        );
//        gd.setCornerRadius(dpToPx(holder.itemView.getContext(), 15));
//
//
//        holder.binding.mainLayout.setBackground(gd);



        Random random = new Random();
        int randomIndex = random.nextInt(gradients.length); // generates 0 to gradients.length-1

// Get random colors
        int[] colors = gradients[randomIndex];

// Create GradientDrawable
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                colors
        );
        gd.setCornerRadius(dpToPx(holder.itemView.getContext(), 15));

// Set as background
        holder.binding.mainLayout.setBackground(gd);


        holder.binding.giveawayName.setText(repoGiveawayList.get(position).getGiveawayName());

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

      //  String contestType = repoGiveawayList.get(position).getGiveawayType();
        if(repoGiveawayList.get(position).getGiveawayType().equals("1")){

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.iphone) // shown while loading
                    .load(R.drawable.iphone)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Find & Win\n#iPhone17");

            holder.binding.layout1.setVisibility(View.VISIBLE);
            holder.binding.layout4.setVisibility(View.GONE);


        }else if(repoGiveawayList.get(position).getGiveawayType().equals("2")){

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.samsung) // shown while loading
                    .load(R.drawable.samsung)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Find & Win\n#SamsungFold6");


        }else if(repoGiveawayList.get(position).getGiveawayType().equals("3")){

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.sonytv) // shown while loading
                    .load(R.drawable.sonytv)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Find & Win\n#Sony Tv");
            holder.binding.layout1.setVisibility(View.VISIBLE);
            holder.binding.layout4.setVisibility(View.GONE);


            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

        }else if(repoGiveawayList.get(position).getGiveawayType().equals("4")){

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.prize500) // shown while loading
                    .load(R.drawable.prize500)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Find & Win\n₹5000 Cash");

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

            holder.binding.layout1.setVisibility(View.VISIBLE);
            holder.binding.layout4.setVisibility(View.GONE);

        }else if(repoGiveawayList.get(position).getGiveawayType().equals("5")){

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.prize10) // shown while loading
                    .load(R.drawable.prize10)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Find & Win\n₹10 Cash");

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

            holder.binding.layout1.setVisibility(View.VISIBLE);
            holder.binding.layout4.setVisibility(View.GONE);

        }else if(repoGiveawayList.get(position).getGiveawayType().equals("8")){

            if(repoGiveawayList.get(position).getResultPublished().equals("1")){
                holder.binding.matchStatus.setVisibility(View.GONE);
                holder.binding.animationView.setVisibility(View.VISIBLE);
            }else if(repoGiveawayList.get(position).getResultPublished().equals("2")){
                holder.binding.matchStatus.setVisibility(View.VISIBLE);
                holder.binding.matchStatus.setText("Cancelled");
                holder.binding.animationView.setVisibility(View.GONE);
            }else{
                holder.binding.matchStatus.setVisibility(View.VISIBLE);
                holder.binding.animationView.setVisibility(View.GONE);
            }
            holder.binding.layout1.setVisibility(View.GONE);
            holder.binding.layout4.setVisibility(View.VISIBLE);


            holder.binding.teamName1.setText(repoGiveawayList.get(position).getTeamOne());
            holder.binding.teamName2.setText(repoGiveawayList.get(position).getTeamTwo());


            Glide.with(holder.itemView.getContext())
                    .load(repoGiveawayList.get(position).getTeamOneImage())
                    .placeholder(R.drawable.india)
                    .into(holder.binding.teamImg1);

            Glide.with(holder.itemView.getContext())
                    .load(repoGiveawayList.get(position).getTeamTwoImage())
                    .placeholder(R.drawable.australia)
                    .into(holder.binding.teamImg2);

            holder.binding.typeCricPrize.setText("iPhone17");
            holder.binding.typeCricPrizeBcg.setBackgroundResource(R.drawable.win_background);

            holder.binding.typeCricPrize.setTextColor(Color.parseColor("#1E88E5")); // white text

            holder.binding.typeCricBcg.setBackgroundResource(R.drawable.win_background4);


        }else if(repoGiveawayList.get(position).getGiveawayType().equals("9")){

            if(repoGiveawayList.get(position).getResultPublished().equals("1")){
                holder.binding.matchStatus.setVisibility(View.GONE);
                holder.binding.animationView.setVisibility(View.VISIBLE);
            }else if(repoGiveawayList.get(position).getResultPublished().equals("2")){
                holder.binding.matchStatus.setVisibility(View.VISIBLE);
                holder.binding.matchStatus.setText("Cancelled");
                holder.binding.animationView.setVisibility(View.GONE);
            }else{
                holder.binding.matchStatus.setVisibility(View.VISIBLE);
                holder.binding.animationView.setVisibility(View.GONE);
            }
            holder.binding.layout1.setVisibility(View.GONE);
            holder.binding.layout4.setVisibility(View.VISIBLE);


            holder.binding.teamName1.setText(repoGiveawayList.get(position).getTeamOne());
            holder.binding.teamName2.setText(repoGiveawayList.get(position).getTeamTwo());


            Glide.with(holder.itemView.getContext())
                    .load(repoGiveawayList.get(position).getTeamOneImage())
                    .placeholder(R.drawable.india)
                    .into(holder.binding.teamImg1);

            Glide.with(holder.itemView.getContext())
                    .load(repoGiveawayList.get(position).getTeamTwoImage())
                    .placeholder(R.drawable.australia)
                    .into(holder.binding.teamImg2);

            holder.binding.typeCricPrize.setText("₹"+repoGiveawayList.get(position).getPrizeValue());
            holder.binding.typeCricBcg.setBackgroundResource(R.drawable.win_background5);

            holder.binding.typeCricPrizeBcg.setBackgroundResource(R.drawable.win_background2);
            holder.binding.typeCricPrize.setTextColor(Color.parseColor("#5E35B1"));


        }else if(repoGiveawayList.get(position).getGiveawayType().equals("10")){

            if(repoGiveawayList.get(position).getResultPublished().equals("1")){
                holder.binding.matchStatus.setVisibility(View.GONE);
                holder.binding.animationView.setVisibility(View.VISIBLE);
            }else if(repoGiveawayList.get(position).getResultPublished().equals("2")){
                holder.binding.matchStatus.setVisibility(View.VISIBLE);
                holder.binding.matchStatus.setText("Cancelled");
                holder.binding.animationView.setVisibility(View.GONE);
            }else{
                holder.binding.matchStatus.setVisibility(View.VISIBLE);
                holder.binding.animationView.setVisibility(View.GONE);
            }
            holder.binding.layout1.setVisibility(View.GONE);
            holder.binding.layout4.setVisibility(View.VISIBLE);


            holder.binding.teamName1.setText(repoGiveawayList.get(position).getTeamOne());
            holder.binding.teamName2.setText(repoGiveawayList.get(position).getTeamTwo());


            Glide.with(holder.itemView.getContext())
                    .load(repoGiveawayList.get(position).getTeamOneImage())
                    .placeholder(R.drawable.india)
                    .into(holder.binding.teamImg1);

            Glide.with(holder.itemView.getContext())
                    .load(repoGiveawayList.get(position).getTeamTwoImage())
                    .placeholder(R.drawable.australia)
                    .into(holder.binding.teamImg2);

            holder.binding.typeCricPrize.setText("₹"+repoGiveawayList.get(position).getPrizeValue()+" Rupees");
            holder.binding.typeCricBcg.setBackgroundResource(R.drawable.win_background6);

            holder.binding.typeCricPrizeBcg.setBackgroundResource(R.drawable.win_background3);
            holder.binding.typeCricPrize.setTextColor(Color.parseColor("#FB8C00"));


        }else if(repoGiveawayList.get(position).getGiveawayType().equals("15")){

            Glide.with(context)
                    .asBitmap()
                    .placeholder(R.drawable.trezz_wat) // shown while loading
                    .load(repoGiveawayList.get(position).getChannelImage())
                    .into(holder.binding.giveawayImg);

            if(repoGiveawayList.get(position).getVerified().equals("1")) {
                holder.binding.giveawayTitle.setText("Find & Win\n " + repoGiveawayList.get(position).getChanneltitle());
            }else{
                holder.binding.giveawayTitle.setText("Find & Win\n " + repoGiveawayList.get(position).getChanneltitle());
            }

            if(repoGiveawayList.get(position).getChanneltitle()== null || repoGiveawayList.get(position).getChanneltitle().isEmpty()){
                holder.binding.giveawayTitle.setText("Find & Win\n₹" +repoGiveawayList.get(position).getPrizeValue());

            }else{
                holder.binding.giveawayTitle.setText("Find & Win\n" +repoGiveawayList.get(position).getChanneltitle());


            }

            int dpValue = 10; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

            holder.binding.layout1.setVisibility(View.VISIBLE);
            holder.binding.layout4.setVisibility(View.GONE);
        } else if(repoGiveawayList.get(position).getGiveawayType().equals("16")|| repoGiveawayList.get(position).getGiveawayType().equals("17")){

            Glide.with(context)
                    .asBitmap()
                    .placeholder(R.drawable.trezz_wat) // shown while loading
                    .load(repoGiveawayList.get(position).getChannelImage())
                    .into(holder.binding.giveawayImg);

            if(repoGiveawayList.get(position).getVerified().equals("1")) {
                holder.binding.giveawayTitle.setText("Find & Win\n₹" + repoGiveawayList.get(position).getChanneltitle());
            }else{
                holder.binding.giveawayTitle.setText("Find & Win\n" + repoGiveawayList.get(position).getChanneltitle());
            }

            if(repoGiveawayList.get(position).getChanneltitle()== null || repoGiveawayList.get(position).getChanneltitle().isEmpty()){
                holder.binding.giveawayTitle.setText("Find & Win\n₹" +repoGiveawayList.get(position).getPrizeValue());

            }else{
                holder.binding.giveawayTitle.setText("Find & Win\n" +repoGiveawayList.get(position).getChanneltitle());


            }

            int dpValue = 10; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

            holder.binding.layout1.setVisibility(View.VISIBLE);
            holder.binding.layout4.setVisibility(View.GONE);

        }else if(repoGiveawayList.get(position).getGiveawayType().equals("18")){

            Glide.with(context)
                    .asBitmap()
                    .placeholder(R.drawable.trezz_wat) // shown while loading
                    .load(repoGiveawayList.get(position).getGiveawayImage())
                    .into(holder.binding.giveawayImg);

            if(repoGiveawayList.get(position).getVerified().equals("1")) {
                holder.binding.giveawayTitle.setText("Join & Win\n " + repoGiveawayList.get(position).getChanneltitle());
            }else{
                holder.binding.giveawayTitle.setText("Join & Win\n " + repoGiveawayList.get(position).getChanneltitle());
            }

            if(repoGiveawayList.get(position).getChanneltitle()== null || repoGiveawayList.get(position).getChanneltitle().isEmpty()){
                holder.binding.giveawayTitle.setText("Join & Win\n₹" +repoGiveawayList.get(position).getPrizeValue());

            }else{
                holder.binding.giveawayTitle.setText("Join & Win\n" +repoGiveawayList.get(position).getChanneltitle());


            }
            int dpValue = 10; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

            holder.binding.layout1.setVisibility(View.VISIBLE);
            holder.binding.layout4.setVisibility(View.GONE);

        }else if(repoGiveawayList.get(position).getGiveawayType().equals("19")){

            Glide.with(context)
                    .asBitmap()
                    .placeholder(R.drawable.trezz_wat) // shown while loading
                    .load(repoGiveawayList.get(position).getGiveawayImage())
                    .into(holder.binding.giveawayImg);

            if(repoGiveawayList.get(position).getVerified().equals("1")) {
                holder.binding.giveawayTitle.setText("Join & Win\n " + repoGiveawayList.get(position).getChanneltitle());
            }else{
                holder.binding.giveawayTitle.setText("Join & Win\n " + repoGiveawayList.get(position).getChanneltitle());
            }

            if(repoGiveawayList.get(position).getChanneltitle()== null || repoGiveawayList.get(position).getChanneltitle().isEmpty()){
                holder.binding.giveawayTitle.setText("Join & Win\n₹" +repoGiveawayList.get(position).getPrizeValue());

            }else{
                holder.binding.giveawayTitle.setText("Join & Win\n" +repoGiveawayList.get(position).getChanneltitle());


            }

            int dpValue = 10; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

            holder.binding.layout1.setVisibility(View.VISIBLE);
            holder.binding.layout4.setVisibility(View.GONE);

        }else if(repoGiveawayList.get(position).getGiveawayType().equals("20")){

            Glide.with(context)
                    .asBitmap()
                    .placeholder(R.drawable.trezz_wat) // shown while loading
                    .load(repoGiveawayList.get(position).getGiveawayImage())
                    .into(holder.binding.giveawayImg);

            if(repoGiveawayList.get(position).getVerified().equals("1")) {
                holder.binding.giveawayTitle.setText("Join & Win\n " + repoGiveawayList.get(position).getChanneltitle());
            }else{
                holder.binding.giveawayTitle.setText("Join & Win\n " + repoGiveawayList.get(position).getChanneltitle());
            }

            if(repoGiveawayList.get(position).getChanneltitle()== null || repoGiveawayList.get(position).getChanneltitle().isEmpty()){
                holder.binding.giveawayTitle.setText("Join & Win\n₹" +repoGiveawayList.get(position).getPrizeValue());

            }else{
                holder.binding.giveawayTitle.setText("Join & Win\n" +repoGiveawayList.get(position).getChanneltitle());


            }



            int dpValue = 10; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

            holder.binding.layout1.setVisibility(View.VISIBLE);
            holder.binding.layout4.setVisibility(View.GONE);

        }else{

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.prize30) // shown while loading
                    .load(R.drawable.prize30)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Find & Win\n₹"+repoGiveawayList.get(position).getPrizeValue()+" Cash");

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);
            holder.binding.layout1.setVisibility(View.VISIBLE);
            holder.binding.layout4.setVisibility(View.GONE);

        }
        // Set click listener for the item
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(position, item);
            }
        });


    }

    @Override
    public int getItemCount() {
        return repoGiveawayList.size();
    }

    private float dpToPx(Context c, float dp){
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, c.getResources().getDisplayMetrics());
    }


}
