package com.trezzo.giveaway.views.pager;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.trezzo.giveaway.views.fragment.FragmentClaim;
import com.trezzo.giveaway.views.fragment.FragmentClaimHistroy;

public class ViewPageScoreTab extends FragmentStateAdapter {

    public ViewPageScoreTab(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {

        switch(position){

            case 0:
                return  FragmentClaim.newInstance();

            case 1:
                return  FragmentClaimHistroy.newInstance();

        }

        return  FragmentClaim.newInstance();
    }

    @Override
    public int getItemCount() {
        return 2;
    }

}
