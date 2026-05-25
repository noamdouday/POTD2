package com.example.potd;

import com.example.potd.ui.dashboard.Fragrance;

import java.util.ArrayList;
import java.util.List;

public class User {
    public String name;
    public String id;
    public String password;
    public List<Fragrance> wishlist;
    public List<Fragrance> myCollection;

    public User() {
        // נדרש ע"י Firebase
    }

    public User(String name, String id, String password, List<Fragrance> wishlist, List<Fragrance> myCollection) {
        this.name = name;
        this.id = id;
        this.password = password;
        this.wishlist = wishlist;
        this.myCollection = myCollection;
    }
}
