package com.trezzo.giveaway.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.trezzo.giveaway.R;
import com.trezzo.giveaway.databinding.ItemEnquirylistBinding;
import com.trezzo.giveaway.repository.RepoGiveawayEnquiry;

import java.util.List;
import java.util.Random;

public class AdapterEnquiryList extends RecyclerView.Adapter<AdapterEnquiryList.CustomViewHolder> {

    private List<RepoGiveawayEnquiry> repoGiveawayEnquiries;
    private Context context;
    private int[] androidColors;
    private Random random;
    private String creatorID,winnerID,userID,statusDone,promotersId,promotersName;
    private AdapterEnquiryList.OnItemClickListener onItemClickListener;


    public AdapterEnquiryList(Context context, List<RepoGiveawayEnquiry> repoGiveawayEnquiries, String creatorID, String winnerID, String userID, String  statusDone, String promotersId, String promotersName) {
        this.context = context;
        this.repoGiveawayEnquiries = repoGiveawayEnquiries;
        if (context == null) {

        } else {
            this.androidColors = context.getResources().getIntArray(R.array.androidcolors);
        }
        this.random = new Random();
        this.creatorID = creatorID;
        this.winnerID = winnerID;
        this.userID = userID;
        this.statusDone = statusDone;
        this.promotersId = promotersId;
        this.promotersName = promotersName;

    }


    public void clearData() {

        if (this.repoGiveawayEnquiries != null) {
            this.repoGiveawayEnquiries.clear();
        }
    }

    public List<RepoGiveawayEnquiry> getData() {
        return repoGiveawayEnquiries;
    }


    class CustomViewHolder extends RecyclerView.ViewHolder {

        ItemEnquirylistBinding binding;
        public CountDownTimer countDownTimer;
        CustomViewHolder(ItemEnquirylistBinding binding) {
            super(binding.getRoot());
            this.binding = binding;


        }


    }


    public interface OnItemClickListener {
        void onItemClick(int position, RepoGiveawayEnquiry item);

    }


    public void setOnItemClickListener(AdapterEnquiryList.OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }


    @Override
    public AdapterEnquiryList.CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        ItemEnquirylistBinding binding = ItemEnquirylistBinding.inflate(layoutInflater, parent, false);
        return new AdapterEnquiryList.CustomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(AdapterEnquiryList.CustomViewHolder holder, int position) {

        RepoGiveawayEnquiry item = repoGiveawayEnquiries.get(position);
        holder.binding.creatorName.setText(item.getUserName());
        holder.binding.creatorIconText.setText(item.getUserName());


        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(position, item);
            }
        });


        if (androidColors != null && androidColors.length > 0) {
            int randomIndex = random.nextInt(androidColors.length);
            int randomAndroidColor = androidColors[randomIndex];
            String colorCode = String.format("#%06x", (0xFFFFFF & randomAndroidColor));

            holder.binding.creatorImgProfile.setImageResource(R.drawable.circle_button);
            holder.binding.creatorImgProfile.setColorFilter(Color.parseColor(colorCode), PorterDuff.Mode.SRC_ATOP);
        }



        if (item.getComment() != null &&
                item.getComment().toLowerCase().contains(
                "I confirm that my reward has been received".toLowerCase())) {

            if(statusDone.equals("2")){

                holder.binding.confirmHolder.setVisibility(View.GONE);
                holder.binding.enquiryHolder1.setVisibility(View.GONE);

//                holder.binding.enquiryInfo21.setText("Admin marked the reward as successful.");
//                holder.binding.linback.setBackgroundColor(Color.parseColor("#FBEAFF"));

            }else{

                holder.binding.confirmHolder.setVisibility(View.VISIBLE);
                holder.binding.enquiryHolder1.setVisibility(View.GONE);

                holder.binding.enquiryInfo21.setText(item.getUserName()+", reported as pending");
                holder.binding.linback.setBackgroundColor(Color.parseColor("#FFFCF3"));
            }




        } else if (item.getComment() != null &&
                item.getComment().toLowerCase().contains(
                        "Payment Recieved".toLowerCase())) {

            if(statusDone.equals("2")){

                holder.binding.confirmHolder.setVisibility(View.VISIBLE);
                holder.binding.enquiryHolder1.setVisibility(View.GONE);

                holder.binding.enquiryInfo21.setText("Admin marked the reward as successful.");
                holder.binding.linback.setBackgroundColor(Color.parseColor("#FBEAFF"));

            }else{

                holder.binding.confirmHolder.setVisibility(View.GONE);
                holder.binding.enquiryHolder1.setVisibility(View.GONE);

                holder.binding.enquiryInfo21.setText(item.getUserName()+", reported as pending");
                holder.binding.linback.setBackgroundColor(Color.parseColor("#FFFCF3"));
            }



        } else if (item.getComment() != null &&
                item.getComment().toLowerCase().contains(
                        "Winner added payment details:".toLowerCase())) {

            if(creatorID.equals(userID) || winnerID.equals(userID) || "147".equals(userID) || promotersId.equals(userID)){
                holder.binding.enquiryHolder1.setVisibility(View.VISIBLE);
                holder.binding.confirmHolder.setVisibility(View.GONE);
            }else{
                holder.binding.confirmHolder.setVisibility(View.VISIBLE);
                holder.binding.enquiryHolder1.setVisibility(View.GONE);

                holder.binding.enquiryInfo21.setText(item.getUserName()+", has added payment details\n" +
                        "(only creator & winner can view it)");
                holder.binding.linback.setBackgroundColor(Color.parseColor("#EDF6FD"));
            }




        }else{
            holder.binding.enquiryHolder1.setVisibility(View.VISIBLE);
            holder.binding.confirmHolder.setVisibility(View.GONE);
        }


        holder.binding.enquiryInfo.setText(item.getComment());
        holder.binding.creatorDate.setText(item.getCreatedDate());

        if (creatorID != null && creatorID.equals(item.getUserId())) {

            holder.binding.userStatus.setText("Creator");
            holder.binding.userStatus.setBackgroundTintList(
                    ColorStateList.valueOf(Color.parseColor("#4d43fe")) // example color
            );

        } else if (winnerID != null && winnerID.equals(item.getUserId())) {

            holder.binding.userStatus.setText("Winner");
            holder.binding.userStatus.setBackgroundTintList(
                    ColorStateList.valueOf(Color.parseColor("#26a69a"))
            );

        }else if (promotersId != null && promotersId.equals(item.getUserId())) {

            holder.binding.userStatus.setText("Promoter");
            holder.binding.userStatus.setBackgroundTintList(
                    ColorStateList.valueOf(Color.parseColor("#623A23"))
            );

        } else if ("147".equals(item.getUserId())) {

            holder.binding.userStatus.setText("Admin");
            holder.binding.userStatus.setBackgroundTintList(
                    ColorStateList.valueOf(Color.parseColor("#8d6e63"))
            );

        } else {

            holder.binding.userStatus.setText("Winner");
            holder.binding.userStatus.setBackgroundTintList(
                    ColorStateList.valueOf(Color.parseColor("#26a69a"))
            );
        }

        if(item.getCommentType().equals("1")){

            holder.binding.showImgLayout.setVisibility(View.GONE);
            holder.binding.enquiryInfo.setVisibility(View.VISIBLE);

        }else{
            holder.binding.showImgLayout.setVisibility(View.VISIBLE);
            holder.binding.enquiryInfo.setVisibility(View.GONE);
            holder.binding.showImgClick.setPaintFlags(holder.binding.showImgClick.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        }

        Glide.with(context)
                .asBitmap()
                .placeholder(R.drawable.card_background) // shown while loading
                .load(item.getImage())
                .into(holder.binding.showImgPreview);


        }


    @Override
    public int getItemCount() {
        return repoGiveawayEnquiries.size();
    }


}
