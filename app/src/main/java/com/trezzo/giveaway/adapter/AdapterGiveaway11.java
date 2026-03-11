package com.trezzo.giveaway.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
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
import com.trezzo.giveaway.databinding.ItemGiveawayType11Binding;
import com.trezzo.giveaway.databinding.ItemGiveawayType7Binding;
import com.trezzo.giveaway.repository.RepoGiveawayContest;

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

public class AdapterGiveaway11 extends RecyclerView.Adapter<AdapterGiveaway11.CustomViewHolder> {

    private List<RepoGiveawayContest> repoGiveawayList;
    private Context context;
    String formattedTime;
    String editCoinValue;

    private AdapterGiveaway11.OnItemClickListener onItemClickListener;




    private AdapterGiveaway11.OnCountdownFinishListener onCountdownFinishListener;
    // listener for countdown finish
    public interface OnCountdownFinishListener {
        void onCountdownFinished(int position, RepoGiveawayContest item);
    }

    public void setOnCountdownFinishListener(AdapterGiveaway11.OnCountdownFinishListener listener) {
        this.onCountdownFinishListener = listener;
    }

    public AdapterGiveaway11(Context context, List<RepoGiveawayContest> repoGiveawayList) {
        this.context = context;
        this.repoGiveawayList = repoGiveawayList;
    }



    // Interface for item click callback
    public interface OnItemClickListener {
        void onItemClick(int position, RepoGiveawayContest item);
    }

    // Method to set the listener
    public void setOnItemClickListener(AdapterGiveaway11.OnItemClickListener listener) {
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

        ItemGiveawayType11Binding binding;
        public CountDownTimer countDownTimer;
        CustomViewHolder(ItemGiveawayType11Binding binding) {
            super(binding.getRoot());
            this.binding = binding;


        }


    }

    @Override
    public AdapterGiveaway11.CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        ItemGiveawayType11Binding binding = ItemGiveawayType11Binding.inflate(layoutInflater, parent, false);
        return new AdapterGiveaway11.CustomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(AdapterGiveaway11.CustomViewHolder holder, int position) {



        RepoGiveawayContest item = repoGiveawayList.get(position);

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