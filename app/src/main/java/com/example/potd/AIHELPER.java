package com.example.potd;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;    

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public abstract class AIHELPER {

    static OkHttpClient client = new OkHttpClient();
    public static final String OPENAI_API_KEY = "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";

    public static void runAIModel(Activity a, String prompt, Listener listener) {

        try {
            JSONObject body = new JSONObject();
            body.put("model", "gpt-4o");

            JSONArray messages = new JSONArray();
            messages.put(
                    new JSONObject()
                            .put("role", "user")
                            .put("content", prompt)
            );

            body.put("messages", messages);

            Request request = new Request.Builder()
                    .url("https://api.openai.com/v1/chat/completions")
                    .addHeader("Authorization", "Bearer " + OPENAI_API_KEY)
                    .addHeader("Content-Type", "application/json")
                    .post(
                            RequestBody.create(
                                    body.toString(),
                                    MediaType.parse("application/json")
                            )
                    )
                    .build();

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    a.runOnUiThread(() ->
                            listener.onFailure(e.getMessage())
                    );
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {

                    String resBody = response.body() != null
                            ? response.body().string()
                            : "";

                    try {
                        JSONObject json = new JSONObject(resBody);

                        if (json.has("error")) {
                            String errMsg = json
                                    .getJSONObject("error")
                                    .optString("message", "Unknown AI error");

                            a.runOnUiThread(() ->
                                    listener.onFailure(errMsg)
                            );
                            return;
                        }

                        String aiText = json
                                .getJSONArray("choices")
                                .getJSONObject(0)
                                .getJSONObject("message")
                                .getString("content");

                        // where the actual response is sent back
                        a.runOnUiThread(() ->
                                listener.onSuccess(aiText.trim())
                        );

                    } catch (Exception e) {
                        a.runOnUiThread(() ->
                                listener.onFailure("Parse error: " + resBody)
                        );
                    }
                }
            });

        } catch (Exception e) {
            listener.onFailure("AI setup error: " + e.getMessage());
        }
    }
}
