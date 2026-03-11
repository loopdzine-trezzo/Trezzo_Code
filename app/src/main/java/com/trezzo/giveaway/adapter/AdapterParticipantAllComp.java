package com.trezzo.giveaway.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.databinding.ItemPredictionAllBinding;
import com.trezzo.giveaway.repository.RepoParticipantAll;
import com.trezzo.giveaway.views.activity.OwnGiveaway;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class AdapterParticipantAllComp extends RecyclerView.Adapter<AdapterParticipantAllComp.CustomViewHolder> {

    private List<RepoParticipantAll> repoParticipantAllList;
    private Context context;
    private int[] androidColors;
    private Random random;
    String giveawayType,giveawayEndDate;



    public AdapterParticipantAllComp(Context context, List<RepoParticipantAll> repoParticipantAllList, String giveawayType, String giveawayEndDate) {
        this.context = context;
        this.repoParticipantAllList = repoParticipantAllList;
        this.giveawayType = giveawayType;
        this.giveawayEndDate = giveawayEndDate;

        if (context == null) {

        } else {
            this.androidColors = context.getResources().getIntArray(R.array.androidcolors);
        }
        this.random = new Random();

    }


    public void clearData() {

        if (this.repoParticipantAllList != null) {
            this.repoParticipantAllList.clear();
        }
    }

    public List<RepoParticipantAll> getData() {
        return repoParticipantAllList;
    }


    class CustomViewHolder extends RecyclerView.ViewHolder {

        ItemPredictionAllBinding binding;
        public CountDownTimer countDownTimer;
        CustomViewHolder(ItemPredictionAllBinding binding) {
            super(binding.getRoot());
            this.binding = binding;


        }


    }

    @Override
    public AdapterParticipantAllComp.CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        ItemPredictionAllBinding binding = ItemPredictionAllBinding.inflate(layoutInflater, parent, false);
        return new AdapterParticipantAllComp.CustomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(AdapterParticipantAllComp.CustomViewHolder holder, int position) {

        RepoParticipantAll item = repoParticipantAllList.get(position);
        holder.binding.username.setText(item.getUserName());
        holder.binding.predictCode.setText(item.getPredictionCode());

        if (item != null && "1".equals(item.getIsWinner())) {

            Glide.with(context)
                    .asGif()
                    .placeholder(R.drawable.animconfi2) // shown while loading
                    .load(R.drawable.animconfi2)
                    .into(holder.binding.winConfitte);

            holder.binding.winConfitte.setVisibility(View.VISIBLE);

            holder.binding.imgWinner.setVisibility(View.VISIBLE);
            holder.binding.youWon.setVisibility(View.VISIBLE);

            if (item.getWinningValue() == null || item.getWinningValue().isEmpty()) {
                holder.binding.youWon.setText("Winner!");
            }else{
                holder.binding.youWon.setText("Winner! won ₹"+item.getWinningValue());
            }

            holder.binding.imgProfile.setVisibility(View.GONE);
            holder.binding.iconText.setVisibility(View.GONE);
        }else{
            holder.binding.iconText.setVisibility(View.VISIBLE);
            holder.binding.iconText.setText(item.getUserName());
            int randomIndex = random.nextInt(androidColors.length);
            int randomAndroidColor = androidColors[randomIndex];
            String colorCode = String.format("#%06x", randomAndroidColor);

            // Apply the color filter to the image resource
            holder.binding.imgProfile.setImageResource(R.drawable.circle_button);
            holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);


            if (position == 0) {

                boolean show = shouldShowData(giveawayEndDate);
                if(show == true){

                    if(giveawayType.equals("1") || giveawayType.equals("2")|| giveawayType.equals("3")){
                        holder.binding.youWon.setVisibility(View.VISIBLE);
                        holder.binding.youWon.setText("RunnerUp! — Won ₹500");
                        holder.binding.imgWinner.setVisibility(View.VISIBLE);
                        holder.binding.imgProfile.setVisibility(View.GONE);
                        holder.binding.iconText.setVisibility(View.GONE);
                        holder.binding.imgWinner.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.runnerimg));

                        Glide.with(context)
                                .asGif()
                                .placeholder(R.drawable.animconfi2) // shown while loading
                                .load(R.drawable.animconfi2)
                                .into(holder.binding.winConfitte);
                        holder.binding.winConfitte.setVisibility(View.VISIBLE);


                    }else if (giveawayType.equals("4")){
                        holder.binding.youWon.setVisibility(View.VISIBLE);
                        holder.binding.youWon.setText("RunnerUp! — Won ₹250");
                        holder.binding.imgWinner.setVisibility(View.VISIBLE);
                        holder.binding.imgProfile.setVisibility(View.GONE);
                        holder.binding.iconText.setVisibility(View.GONE);
                        holder.binding.imgWinner.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.runnerimg));

                        Glide.with(context)
                                .asGif()
                                .placeholder(R.drawable.animconfi2) // shown while loading
                                .load(R.drawable.animconfi2)
                                .into(holder.binding.winConfitte);
                        holder.binding.winConfitte.setVisibility(View.VISIBLE);


                    }else{
                        holder.binding.youWon.setVisibility(View.GONE);

                    }

                }else{

                  //  Toast.makeText(context,"Fail",Toast.LENGTH_SHORT).show();
                }





            }else{
                holder.binding.imgWinner.setVisibility(View.GONE);

            }




        }



//        holder.binding.iconText.setText(item.getUserName());
//        int randomIndex = random.nextInt(androidColors.length);
//        int randomAndroidColor = androidColors[randomIndex];
//        String colorCode = String.format("#%06x", randomAndroidColor);
//
//        // Apply the color filter to the image resource
//        holder.binding.imgProfile.setImageResource(R.drawable.circle_button);
//        holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);
//
//        holder.binding.imgWinner.setVisibility(View.GONE);
//        holder.binding.youWon.setVisibility(View.GONE);


        holder.binding.profileClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, OwnGiveaway.class);
                intent.putExtra("creatorID", item.getUserId());
                intent.putExtra("chooseTab", "0");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);

            }
        });

       // holder. binding.followbutton.setPaintFlags(holder.binding.followbutton.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);



    }

    @Override
    public int getItemCount() {
        return repoParticipantAllList.size();
    }

    public static boolean shouldShowData(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());
            Date inputDate = sdf.parse(dateString);
            Date referenceDate = sdf.parse("24-10-2025 00:00:00");

            return inputDate != null && !inputDate.before(referenceDate);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
