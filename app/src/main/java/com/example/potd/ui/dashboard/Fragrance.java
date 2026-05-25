package com.example.potd.ui.dashboard;

import java.io.Serializable;

public class Fragrance implements Serializable {

    public String name;
    public String company;
    public String price;
    public String scent;

    public Fragrance(String name, String company, String price, String scent) {
        this.name = name;
        this.company = company;
        this.price = price;
        this.scent = scent;
    }

    public Fragrance() {}
}