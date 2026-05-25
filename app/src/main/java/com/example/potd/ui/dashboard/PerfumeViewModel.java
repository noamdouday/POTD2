package com.example.potd.ui.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class PerfumeViewModel extends ViewModel {

    private final MutableLiveData<List<String>> myCollection =
            new MutableLiveData<>(new ArrayList<>());

    private final MutableLiveData<List<String>> wishlist =
            new MutableLiveData<>(new ArrayList<>());

    public LiveData<List<String>> getMyCollection() {
        return myCollection;
    }

    public LiveData<List<String>> getWishlist() {
        return wishlist;
    }

    public void addToCollection(String perfume) {
        List<String> list = new ArrayList<>(myCollection.getValue());
        list.add(perfume);
        myCollection.setValue(list);
    }

    public void addToWishlist(String perfume) {
        List<String> list = new ArrayList<>(wishlist.getValue());
        list.add(perfume);
        wishlist.setValue(list);
    }
}