package com.trezzo.giveaway.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.trezzo.giveaway.R;
import com.trezzo.giveaway.databinding.ItemClaimListBinding;
import com.trezzo.giveaway.databinding.ItemReferrallistBinding;
import com.trezzo.giveaway.repository.RepoClaimHistory;
import com.trezzo.giveaway.repository.RepoReferral;

import java.util.List;
import java.util.Random;

public class AdapterClaimHistory extends RecyclerView.Adapter<AdapterClaimHistory.CustomViewHolder> {


    private int[] androidColors;
    private Random random;

    private List<RepoClaimHistory> repoClaimHistories;
    private Context context;

    String directCount;


    public AdapterClaimHistory(Context context, List<RepoClaimHistory> repoClaimHistories, String directCount) {
        this.context = context;
        this.repoClaimHistories = repoClaimHistories;
        this.directCount = directCount;

        if (context == null) {

        } else {
            this.androidColors = context.getResources().getIntArray(R.array.androidcolors);
        }
        this.random = new Random();
    }


    public void clearData() {

        if (this.repoClaimHistories != null) {
            this.repoClaimHistories.clear();
        }
    }

    public List<RepoClaimHistory> getData() {
        return repoClaimHistories;
    }

    class CustomViewHolder extends RecyclerView.ViewHolder {

        ItemClaimListBinding binding;

        CustomViewHolder(ItemClaimListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;



        }


    }

    @Override
    public AdapterClaimHistory.CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        ItemClaimListBinding binding = ItemClaimListBinding.inflate(layoutInflater, parent, false);
        return new AdapterClaimHistory.CustomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(AdapterClaimHistory.CustomViewHolder holder, int position) {




        holder.binding.transType.setText(repoClaimHistories.get(position).getLogType());
        if(repoClaimHistories.get(position).getLogComment() != null && !repoClaimHistories.get(position).getLogComment().trim().isEmpty()){
            holder.binding.transComment.setVisibility(View.VISIBLE);
        }else{
            holder.binding.transComment.setVisibility(View.GONE);
        }


        holder.binding.transComment.setText(repoClaimHistories.get(position).getLogComment());
        holder.binding.transDate.setText(repoClaimHistories.get(position).getLogDate());

        if(repoClaimHistories.get(position).getCreditDebit().equals("request")){
            holder.binding.transAmount.setTextColor(Color.parseColor("#FFA726"));
            holder.binding.transAmountSymbol.setTextColor(Color.parseColor("#FFA726"));

        }else{
            holder.binding.transAmount.setTextColor(Color.parseColor("#2baf2b"));
            holder.binding.transAmountSymbol.setTextColor(Color.parseColor("#2baf2b"));

        }

        holder.binding.transAmount.setText(repoClaimHistories.get(position).getValueIn());
    }

    @Override
    public int getItemCount() {
        return repoClaimHistories.size(); // Return max 10 items
    }
}