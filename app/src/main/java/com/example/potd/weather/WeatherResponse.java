package com.example.potd.weather;

import com.google.gson.annotations.SerializedName;

public class WeatherResponse {
    @SerializedName("current")
    public Current current;

    public static class Current {
        @SerializedName("temperature_2m")
        public double temperature;
        
        @SerializedName("time")
        public String time;
    }
}
