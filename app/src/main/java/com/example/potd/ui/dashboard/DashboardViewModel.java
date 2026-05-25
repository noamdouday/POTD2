package com.example.potd.ui.dashboard;

import android.app.Activity;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.potd.AIHELPER;
import com.example.potd.Listener;

public class DashboardViewModel extends ViewModel {

    private final MutableLiveData<String> aiResult = new MutableLiveData<>();

    public LiveData<String> getAiResult() {
        return aiResult;
    }

    public void searchFragrance(Activity activity, String input) {

        String prompt =
                "You are a fragrance expert.\n\n" +
                        "The user will provide a fragrance name or scent description.\n" +
                        "Your task is to recommend the 3 best matching fragrances.\n\n" +
                        "Respond in EXACTLY the following format and nothing else:\n\n" +
                        "1.\n" +
                        "Name: <fragrance name>\n" +
                        "Company: <brand or house>\n" +
                        "Price: <average retail price in USD>\n" +
                        "Scent: <short scent description>\n\n" +
                        "2.\n" +
                        "Name: <fragrance name>\n" +
                        "Company: <brand or house>\n" +
                        "Price: <average retail price in USD>\n" +
                        "Scent: <short scent description>\n\n" +
                        "3.\n" +
                        "Name: <fragrance name>\n" +
                        "Company: <brand or house>\n" +
                        "Price: <average retail price in USD>\n" +
                        "Scent: <short scent description>\n\n" +
                        "User input: \"" + input + "\"";


        AIHELPER.runAIModel(activity, prompt, new Listener() {

            @Override
            public void onSuccess(String result) {
                aiResult.postValue(result);
            }

            @Override
            public void onFailure(String error) {
                aiResult.postValue("Error: " + error);
            }
        });
    }
}
