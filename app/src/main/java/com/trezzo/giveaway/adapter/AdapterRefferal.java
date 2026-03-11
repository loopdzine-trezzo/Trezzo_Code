package com.trezzo.giveaway.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;


import com.trezzo.giveaway.R;
import com.trezzo.giveaway.databinding.ItemReferrallistBinding;
import com.trezzo.giveaway.repository.RepoReferral;
import com.trezzo.giveaway.views.activity.OwnGiveaway;

import java.util.List;
import java.util.Random;

public class AdapterRefferal extends RecyclerView.Adapter<AdapterRefferal.CustomViewHolder> {


    private int[] androidColors;
    private Random random;

    private List<RepoReferral> repoReferrals;
    private Context context;

    String directCount,userID;


    public AdapterRefferal(Context context, List<RepoReferral> repoReferrals, String directCount) {
        this.context = context;
        this.repoReferrals = repoReferrals;
        this.directCount = directCount;
        this.userID = userID;

        if (context == null) {

        } else {
            this.androidColors = context.getResources().getIntArray(R.array.androidcolors);
        }
        this.random = new Random();
    }


    public void clearData() {

        if (this.repoReferrals != null) {
            this.repoReferrals.clear();
        }
    }

    public List<RepoReferral> getData() {
        return repoReferrals;
    }

    class CustomViewHolder extends RecyclerView.ViewHolder {

        ItemReferrallistBinding binding;

        CustomViewHolder(ItemReferrallistBinding binding) {
            super(binding.getRoot());
            this.binding = binding;



        }


    }

    @Override
    public CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        ItemReferrallistBinding binding = ItemReferrallistBinding.inflate(layoutInflater, parent, false);
        return new CustomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(CustomViewHolder holder, int position) {

        if(repoReferrals.get(position).getReferralCount().equals("0")){
            holder.binding.invName.setText(repoReferrals.get(position).getUserName());

        }else{
            holder.binding.invName.setText(repoReferrals.get(position).getUserName());
        }


            holder.binding.iconText.setText(repoReferrals.get(position).getUserName());

            // Select a random color index
            int randomIndex = random.nextInt(androidColors.length);
            int randomAndroidColor = androidColors[randomIndex];
            String colorCode = String.format("#%06x", randomAndroidColor);

            // Apply the color filter to the image resource
            holder.binding.imgProfile.setImageResource(R.drawable.circle_button);
            holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);

            holder.binding.layoutUsername.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, OwnGiveaway.class);
                    intent.putExtra("creatorID", repoReferrals.get(position).getUserId());
                    intent.putExtra("chooseTab", "0");
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                }
            });

            

    }

    @Override
    public int getItemCount() {
        return repoReferrals.size(); // Return max 10 items
    }
}
