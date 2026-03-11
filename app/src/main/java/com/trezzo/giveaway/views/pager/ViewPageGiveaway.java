package com.trezzo.giveaway.views.pager;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.trezzo.giveaway.views.fragment.FragmentCreateGiveaway;
import com.trezzo.giveaway.views.fragment.FragmentOwnGiveAway;

public class ViewPageGiveaway extends FragmentStateAdapter {
    String chooseType, upiID,isFisrtTime,firstPrize,firstUserLimit,firstCreatorValue, prizeValue,userLimit,creatorValue;

    public ViewPageGiveaway(@NonNull FragmentActivity fragmentActivity, String number, String upiID, String isFisrtTime,String firstPrize,String firstUserLimit,String firstCreatorValue, String prizeValue,String userLimit,String creatorValue) {
        super(fragmentActivity);

        this.chooseType = number;
        this.upiID = upiID;
        this.isFisrtTime = isFisrtTime;

        this.firstPrize = firstPrize;
        this.firstUserLimit = firstUserLimit;
        this.firstCreatorValue = firstCreatorValue;

        this.prizeValue = prizeValue;
        this.userLimit = userLimit;
        this.creatorValue = creatorValue;



    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {

        if(chooseType == null || chooseType.isEmpty()){

            switch (position) {

                case 0:
                    return FragmentCreateGiveaway.newInstance("","","","","","","","","");
                case 1:
                    return FragmentOwnGiveAway.newInstance();
                default:
                    return FragmentCreateGiveaway.newInstance("","","","","","","","","");
            }

        }else if(chooseType.equals("18")){

            switch (position) {

                case 0:
                    return FragmentCreateGiveaway.newInstance("18",upiID,isFisrtTime,firstPrize,firstUserLimit,firstCreatorValue, prizeValue,userLimit,creatorValue);
                case 1:
                    return FragmentOwnGiveAway.newInstance();
                default:
                    return FragmentCreateGiveaway.newInstance("18",upiID,isFisrtTime,firstPrize,firstUserLimit,firstCreatorValue, prizeValue,userLimit,creatorValue);
            }

        }else{
            switch (position) {

                case 0:
                    return FragmentCreateGiveaway.newInstance("","","","","","","","","");
                case 1:
                    return FragmentOwnGiveAway.newInstance();
                default:
                    return FragmentCreateGiveaway.newInstance("","","","","","","","","");
            }

        }

    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
