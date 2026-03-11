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

import androidx.recyclerview.widget.RecyclerView;

import com.trezzo.giveaway.R;
import com.trezzo.giveaway.repository.RepoParticipantAll;
import com.trezzo.giveaway.databinding.ItemPredictionAllBinding;
import com.trezzo.giveaway.views.activity.OwnGiveaway;

import java.util.List;
import java.util.Random;

public class AdapterParticipantAll extends RecyclerView.Adapter<AdapterParticipantAll.CustomViewHolder> {

    private List<RepoParticipantAll> repoParticipantAllList;
    private Context context;
    private int[] androidColors;
    private Random random;
    String giveawayType;



    public AdapterParticipantAll(Context context, List<RepoParticipantAll> repoParticipantAllList, String giveawayType) {
        this.context = context;
        this.repoParticipantAllList = repoParticipantAllList;
        this.giveawayType = giveawayType;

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
    public AdapterParticipantAll.CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        ItemPredictionAllBinding binding = ItemPredictionAllBinding.inflate(layoutInflater, parent, false);
        return new AdapterParticipantAll.CustomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(AdapterParticipantAll.CustomViewHolder holder, int position) {

        RepoParticipantAll item = repoParticipantAllList.get(position);
        holder.binding.username.setText(item.getUserName());
        holder.binding.predictCode.setText(item.getPredictionCode());

        if (item != null && "1".equals(item.getIsWinner())) {

           holder.binding.imgWinner.setVisibility(View.VISIBLE);
           holder.binding.youWon.setVisibility(View.VISIBLE);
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

           holder.binding.imgWinner.setVisibility(View.GONE);

       }

        holder.binding.profileClick.setOnClickListener(new View.OnClickListener() {
            @Override

            public void onClick(View v) {
               // android.util.AndroidRuntimeException: Calling startActivity() from outside of an Activity  context requires the FLAG_ACTIVITY_NEW_TASK flag. Is this really what you want?

                Intent intent = new Intent(context, OwnGiveaway.class);
                intent.putExtra("creatorID", item.getUserId());
                intent.putExtra("chooseTab", "0");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        });

       // holder. binding.followbutton.setPaintFlags(holder.binding.followbutton.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);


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



    }

    @Override
    public int getItemCount() {
        return repoParticipantAllList.size();
    }

}
