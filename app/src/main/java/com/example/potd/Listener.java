package com.example.potd;

public interface Listener {
    void onSuccess(String result);
    void onFailure(String error);
}
