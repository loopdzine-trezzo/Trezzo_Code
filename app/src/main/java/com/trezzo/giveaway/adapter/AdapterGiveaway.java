package com.trezzo.giveaway.adapter;

import android.content.Context;
import android.content.res.Configuration;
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
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.databinding.ItemGiveawayBinding;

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
import java.util.concurrent.TimeUnit;


public  class AdapterGiveaway extends RecyclerView.Adapter<AdapterGiveaway.CustomViewHolder> {

    private List<RepoGiveawayContest> repoGiveawayList;
    private Context context;
    String formattedTime;
    String editCoinValue;

    private AdapterGiveaway.OnItemClickListener onItemClickListener;

    private List<List<Integer>> itemImageSets = new ArrayList<>();
    private List<List<Integer>> itemImageSets2 = new ArrayList<>();
    private List<List<Integer>> itemGiftSets = new ArrayList<>();
    private List<Integer> allImages = Arrays.asList(
            R.drawable.prize1,
            R.drawable.prize2,
            R.drawable.prize3


    );

    private List<Integer> allImages2 = Arrays.asList(
            R.drawable.cricket1,
            R.drawable.cricket2,
            R.drawable.cricket3
    );

    private List<Integer> giftAnimations = Arrays.asList(

            R.raw.giftyellow,
            R.raw.giftblue,
            R.raw.giftred,

            R.raw.giftyellow,
            R.raw.giftblue,
            R.raw.giftred,

            R.raw.giftyellow,
            R.raw.giftblue,
            R.raw.giftred,

            R.raw.giftyellow,
            R.raw.giftblue,
            R.raw.giftred

    );


    private int[][] gradients = {

            { Color.parseColor("#CFCFFF"), Color.parseColor("#EFEFFF"), Color.parseColor("#3FF6F6F6") }, // blue-ish
            { Color.parseColor("#FFEEDA"), Color.parseColor("#FFEEDA"), Color.parseColor("#3FF6F6F6") }, // orange-ish
            { Color.parseColor("#D2FFD2"), Color.parseColor("#E5FFE5"), Color.parseColor("#3FF6F6F6") },  // green-ish

            { Color.parseColor("#FCC5FD"), Color.parseColor("#FEDEFF"), Color.parseColor("#3FF6F6F6") },  // green-ish
            { Color.parseColor("#C5FDE9"), Color.parseColor("#D5FFF0"), Color.parseColor("#3FF6F6F6") },  // green-ish
            { Color.parseColor("#FDC5C5"), Color.parseColor("#FFD5D5"), Color.parseColor("#3FF6F6F6") },  // green-ish


            { Color.parseColor("#FFF5CC"), Color.parseColor("#FFF9E0"), Color.parseColor("#3FF6F6F6") }, // pale yellow
            { Color.parseColor("#E0D6FF"), Color.parseColor("#F0E9FF"), Color.parseColor("#3FF6F6F6") }, // periwinkle
            { Color.parseColor("#CCFFE6"), Color.parseColor("#E0FFF2"), Color.parseColor("#3FF6F6F6") }, // turquoise mint

            { Color.parseColor("#FFD9CC"), Color.parseColor("#FFEAE0"), Color.parseColor("#3FF6F6F6") }, // coral peach
            { Color.parseColor("#D6FFFF"), Color.parseColor("#E6FFFF"), Color.parseColor("#3FF6F6F6") }, // icy cyan
            { Color.parseColor("#FFE0F5"), Color.parseColor("#FFF0FA"), Color.parseColor("#3FF6F6F6") }, // lilac blush

            { Color.parseColor("#E1FFD1"), Color.parseColor("#F0FFE5"), Color.parseColor("#3FF6F6F6") }, // soft lime
            { Color.parseColor("#FFDAD1"), Color.parseColor("#FFE9E5"), Color.parseColor("#3FF6F6F6") }, // warm salmon
            { Color.parseColor("#D1F0FF"), Color.parseColor("#E5F8FF"), Color.parseColor("#3FF6F6F6") } // baby blue
//            { Color.parseColor("#FDD1FF"), Color.parseColor("#FEE5FF"), Color.parseColor("#3FF6F6F6") }, // pastel magenta
//            { Color.parseColor("#FFF0D1"), Color.parseColor("#FFF8E5"), Color.parseColor("#3FF6F6F6") }, // sand beige
//            { Color.parseColor("#DAFFD1"), Color.parseColor("#EBFFE5"), Color.parseColor("#3FF6F6F6") }  // pastel green


    };


    // remember assigned gradient index for each adapter position
    private SparseIntArray assignedGradients = new SparseIntArray();

    // random generator (reuse instead of creating each bind)
    private Random random = new Random();


    private OnCountdownFinishListener onCountdownFinishListener;
    // listener for countdown finish
    public interface OnCountdownFinishListener {
        void onCountdownFinished(int position, RepoGiveawayContest item);
    }

    public void setOnCountdownFinishListener(OnCountdownFinishListener listener) {
        this.onCountdownFinishListener = listener;
    }

    public AdapterGiveaway(Context context, List<RepoGiveawayContest> repoGiveawayList) {
      //  this.context = context;
        this.context = context;
        this.repoGiveawayList = repoGiveawayList;

        generateGradients();   // pre-generate gradients
          // pre-generate images
     //   generateGiftSets();   // pre-generate images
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

    private void generateImageSets2() {
        Random random = new Random();
        Set<String> usedCombinations = new HashSet<>();

        for (int i = 0; i < repoGiveawayList.size(); i++) {
            List<Integer> set;
            String key;
            do {
                Collections.shuffle(allImages2, random);
                set = new ArrayList<>(allImages2.subList(0, 3)); // pick first 4 shuffled
                key = set.toString(); // used to avoid duplicate sets
            } while (usedCombinations.contains(key));

            usedCombinations.add(key);
            itemImageSets2.add(set);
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
        void onItemClick(int position, RepoGiveawayContest item);
    }

    // Method to set the listener
    public void setOnItemClickListener(AdapterGiveaway.OnItemClickListener listener) {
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

        ItemGiveawayBinding binding;
        public CountDownTimer countDownTimer;
        CustomViewHolder(ItemGiveawayBinding binding) {
            super(binding.getRoot());
            this.binding = binding;


        }


    }

    @Override
    public AdapterGiveaway.CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        ItemGiveawayBinding binding = ItemGiveawayBinding.inflate(layoutInflater, parent, false);
        return new AdapterGiveaway.CustomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(AdapterGiveaway.CustomViewHolder holder, int position) {


        RepoGiveawayContest item = repoGiveawayList.get(position);

        if (repoGiveawayList.get(position).getGiveawayType().equals("8") || repoGiveawayList.get(position).getGiveawayType().equals("9") || repoGiveawayList.get(position).getGiveawayType().equals("10")) {

            generateImageSets2();
            List<Integer> images = itemImageSets2.get(position);
            holder.binding.prize1.setImageResource(images.get(0));
            holder.binding.prize2.setImageResource(images.get(1));
            holder.binding.prize3.setImageResource(images.get(2));

        } else {
            generateImageSets();
            List<Integer> images = itemImageSets.get(position);
            holder.binding.prize1.setImageResource(images.get(0));
            holder.binding.prize2.setImageResource(images.get(1));
            holder.binding.prize3.setImageResource(images.get(2));
        }


        int assignedIndex = assignedGradients.get(position);
        int[] colors = gradients[assignedIndex];

        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                colors
        );
        gd.setCornerRadius(dpToPx(holder.itemView.getContext(), 15));

        holder.binding.mainLayout.setBackground(gd);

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

        if (contestType.equals("1")) {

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

            holder.binding.giveawayTitle.setText("Find & Win\n#iPhone17");

            holder.binding.giveawayDesc.setText("Find 5 Digit Number before " + formattedTime);

        } else if (contestType.equals("2")) {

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

            holder.binding.giveawayTitle.setText("Find & Win\n#SamsungFold6");
            holder.binding.giveawayDesc.setText("Find 5 Digit Number before " + formattedTime);

        } else if (contestType.equals("3")) {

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

            holder.binding.giveawayTitle.setText("Find & Win\n#Sony Tv");
            holder.binding.giveawayDesc.setText("Find 5 Digit Number before " + formattedTime);

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);


        } else if (contestType.equals("4")) {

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

            holder.binding.giveawayTitle.setText("Find & Win\n₹5000 Cash");
            holder.binding.giveawayDesc.setText("Find 4 Digit Number before " + formattedTime);

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);


        } else if (contestType.equals("5")) {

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

            holder.binding.giveawayTitle.setText("Find & Win\n₹10 Cash");
            holder.binding.giveawayDesc.setText("Find 2 Digit Number before " + formattedTime);

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

        } else if (contestType.equals("7")) {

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

            holder.binding.giveawayTitle.setText("Find & Win\n#Sony Tv");
            holder.binding.giveawayDesc.setText("Find 3 Digit Number before " + formattedTime);

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

        } else if (contestType.equals("8")) {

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

        } else if (contestType.equals("9")) {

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

            holder.binding.typeCricPrize.setText("₹" + repoGiveawayList.get(position).getContestTypeNine());
            holder.binding.typeCricBcg.setBackgroundResource(R.drawable.win_background5);

            holder.binding.typeCricPrizeBcg.setBackgroundResource(R.drawable.win_background2);
            holder.binding.typeCricPrize.setTextColor(Color.parseColor("#5E35B1"));


        } else if (contestType.equals("10")) {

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

            holder.binding.typeCricPrize.setText("₹" + repoGiveawayList.get(position).getContestTypeNine() + " Rupees");
            holder.binding.typeCricBcg.setBackgroundResource(R.drawable.win_background6);

            holder.binding.typeCricPrizeBcg.setBackgroundResource(R.drawable.win_background3);
            holder.binding.typeCricPrize.setTextColor(Color.parseColor("#FB8C00"));


        } else if (contestType.equals("12")){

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
                    .placeholder(R.drawable.thar) // shown while loading
                    .load(R.drawable.thar)
                    .into(holder.binding.giveawayImg);

            holder.binding.giveawayTitle.setText("Find & Win Mahindra Thar");
            holder.binding.giveawayDesc.setText("Find 6 Digit Number before "+formattedTime);

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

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

                holder.binding.giveawayTitle.setText("Find & Win\n₹"+repoGiveawayList.get(position).getContestTypeNine()+" Cash");
                holder.binding.giveawayDesc.setText("Find 1 Digit Number before "+formattedTime);

            int dpValue = 5; // 16dp
            float scale = context.getResources().getDisplayMetrics().density;
            int pxValue = (int) (dpValue * scale + 0.5f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams)  holder.binding.giveawayTitle.getLayoutParams();

            params.leftMargin = pxValue;
            holder.binding.giveawayTitle.setLayoutParams(params);

        }

        // Input format
//        SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ENGLISH);
//        SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
//        Date date = null;
//        try {
//            date = inputFormat.parse(repoGiveawayList.get(position).getGiveawayStartdate());
//        } catch (ParseException e) {
//            throw new RuntimeException(e);
//        }
//        String output = outputFormat.format(date);
//        holder.binding.giveawayDate.setText(output);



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





}
