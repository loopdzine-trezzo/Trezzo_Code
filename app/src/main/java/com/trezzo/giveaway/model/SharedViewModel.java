package com.trezzo.giveaway.model;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SharedViewModel extends ViewModel {

    private MutableLiveData<String> total = new MutableLiveData<>();

    public LiveData<String> getTotal() {
        return total;
    }

    public void setTotal(String value) {
        total.setValue(value);
    }
}
