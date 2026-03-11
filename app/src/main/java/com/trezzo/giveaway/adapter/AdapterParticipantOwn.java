package com.trezzo.giveaway.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.trezzo.giveaway.R;
import com.trezzo.giveaway.databinding.ItemPredictionOwnBinding;
import com.trezzo.giveaway.helper.OnWinnerListener;
import com.trezzo.giveaway.repository.RepoParticipantOwn;
import com.trezzo.giveaway.views.activity.OwnGiveaway;


import java.util.List;
import java.util.Random;

public class AdapterParticipantOwn extends RecyclerView.Adapter<AdapterParticipantOwn.CustomViewHolder> {

    private List<RepoParticipantOwn> repoParticipantOwns;
    private Context context;
    private int[] androidColors;
    private Random random;

    private OnWinnerListener listener;


    public AdapterParticipantOwn(OnWinnerListener listener, List<RepoParticipantOwn> repoParticipantOwns) {
       // this.context = context;
        this.repoParticipantOwns = repoParticipantOwns;

        if (context == null) {

        } else {
            this.androidColors = context.getResources().getIntArray(R.array.androidcolors);
        }
        this.random = new Random();
        this.listener = listener;

    }

    public void clearData() {

        if (this.repoParticipantOwns != null) {
            this.repoParticipantOwns.clear();
        }
    }

    public List<RepoParticipantOwn> getData() {
        return repoParticipantOwns;
    }


    class CustomViewHolder extends RecyclerView.ViewHolder {

        ItemPredictionOwnBinding binding;
        public CountDownTimer countDownTimer;
        CustomViewHolder(ItemPredictionOwnBinding binding) {
            super(binding.getRoot());
            this.binding = binding;


        }


    }

    @Override
    public AdapterParticipantOwn.CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        ItemPredictionOwnBinding binding = ItemPredictionOwnBinding.inflate(layoutInflater, parent, false);
        return new AdapterParticipantOwn.CustomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(AdapterParticipantOwn.CustomViewHolder holder, int position) {

        RepoParticipantOwn item = repoParticipantOwns.get(position);
        holder.binding.username.setText(item.getUserName());
        holder.binding.predictCode.setText(item.getPredictionCode());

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


        if (item != null && "1".equals(item.getIsWinner())) {
            holder.binding.imgWinner.setVisibility(View.VISIBLE);
            holder.binding.youWon.setVisibility(View.VISIBLE);
           // holder.binding.youWon.setText("Winner! won ₹"+item.getWinningValue());
            if (item.getWinningValue() == null || item.getWinningValue().isEmpty()) {
                holder.binding.youWon.setText("Winner!");
            }else{
                holder.binding.youWon.setText("Winner! won ₹"+item.getWinningValue());
            }
            holder.binding.imgProfile.setVisibility(View.GONE);

            // Trigger callback to fragment
            if (listener != null) {
                listener.onWinnerFound(item);
            }

        }else{
            holder.binding.iconText.setVisibility(View.VISIBLE);
            holder.binding.iconText.setText(item.getUserName());
            if (androidColors != null && androidColors.length > 0) {
                int randomIndex = random.nextInt(androidColors.length);
                int randomAndroidColor = androidColors[randomIndex];
                String colorCode = String.format("#%06x", (0xFFFFFF & randomAndroidColor));

                holder.binding.imgProfile.setImageResource(R.drawable.circle_button);
                holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);
            }

            holder.binding.imgWinner.setVisibility(View.GONE);
            holder.binding.youWon.setVisibility(View.GONE);
            listener.onWinnerFound(item);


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


    }

    @Override
    public int getItemCount() {
        return repoParticipantOwns.size();
    }

}
