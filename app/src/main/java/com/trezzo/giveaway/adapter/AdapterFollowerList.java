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
import com.trezzo.giveaway.databinding.ItemFollowerListBinding;
import com.trezzo.giveaway.helper.OnFollowClickListener;
import com.trezzo.giveaway.repository.RepoFollowers;
import com.trezzo.giveaway.repository.RepoGiveawayContest;
import com.trezzo.giveaway.views.activity.OwnGiveaway;

import java.util.List;
import java.util.Random;

public class AdapterFollowerList extends RecyclerView.Adapter<AdapterFollowerList.CustomViewHolder> {

    private List<RepoFollowers> repoFollowers;
    private Context context;
    private int[] androidColors;
    private Random random;
    String creatorId,userId;





    OnFollowClickListener listener;




    public AdapterFollowerList(Context context, String creatorId, String userId,List<RepoFollowers> repoFollowers,OnFollowClickListener listener) {
        this.context = context;
        this.creatorId = creatorId;
        this.userId = userId;
        this.repoFollowers = repoFollowers;
        this.listener = listener;

        if (context == null) {

        } else {
            this.androidColors = context.getResources().getIntArray(R.array.androidcolors);
        }
        this.random = new Random();

    }




    public void clearData() {

        if (this.repoFollowers != null) {
            this.repoFollowers.clear();
        }
    }

    public List<RepoFollowers> getData() {
        return repoFollowers;
    }



    class CustomViewHolder extends RecyclerView.ViewHolder {

        ItemFollowerListBinding binding;
        public CountDownTimer countDownTimer;
        CustomViewHolder(ItemFollowerListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;


        }


    }

    @Override
    public AdapterFollowerList.CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        ItemFollowerListBinding binding = ItemFollowerListBinding.inflate(layoutInflater, parent, false);
        return new AdapterFollowerList.CustomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(AdapterFollowerList.CustomViewHolder holder, int position) {

        RepoFollowers item = repoFollowers.get(position);
        holder.binding.username.setText(item.getUserName());

            holder.binding.iconText.setVisibility(View.VISIBLE);
            holder.binding.iconText.setText(item.getUserName());
            int randomIndex = random.nextInt(androidColors.length);
            int randomAndroidColor = androidColors[randomIndex];
            String colorCode = String.format("#%06x", randomAndroidColor);

            // Apply the color filter to the image resource
            holder.binding.imgProfile.setImageResource(R.drawable.circle_button);
            holder.binding.imgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);

            holder.binding.imgWinner.setVisibility(View.GONE);


            if(creatorId.equals(userId)){

                if(item.getIfollowBack().equals("1")){
                    holder.binding.followingBtn.setVisibility(View.VISIBLE);
                    holder.binding.followBtn.setVisibility(View.GONE);
                    holder.binding.profileviewBtn.setVisibility(View.GONE);
                }else{
                    holder.binding.followingBtn.setVisibility(View.GONE);
                    holder.binding.followBtn.setVisibility(View.VISIBLE);
                    holder.binding.profileviewBtn.setVisibility(View.GONE);
                }

            }else{

                holder.binding.followingBtn.setVisibility(View.GONE);
                holder.binding.followBtn.setVisibility(View.GONE);
                holder.binding.profileviewBtn.setVisibility(View.VISIBLE);
            }


            holder.binding.profileviewBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, OwnGiveaway.class);
                    intent.putExtra("creatorID", item.getUserID());
                    intent.putExtra("chooseTab", "0");
                    context.startActivity(intent);
                }
            });

        holder.binding.profileClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, OwnGiveaway.class);
                intent.putExtra("creatorID", item.getUserID());
                intent.putExtra("chooseTab", "0");
                context.startActivity(intent);
            }
        });



        holder.binding.followBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onFollowClick(position,"1",item.getUserID());
                }
            }
        });

        holder.binding.followingBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onFollowClick(position,"2",item.getUserID());
                }
            }
        });




    }

    @Override
    public int getItemCount() {
        return repoFollowers.size();
    }

}
