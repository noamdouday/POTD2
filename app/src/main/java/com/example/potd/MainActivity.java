package com.example.potd;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.bottomnavigation.BottomNavigationView;

// ייבוא של רכיבי ה-Weather שכתבתם
import com.example.potd.weather.RetrofitClient;
import com.example.potd.weather.WeatherResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    // הגדרת המשתנה של ה-TextView למזג אוויר
    private TextView weatherTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // 1. קישור ה-TextView של המזג אוויר מה-XML שלך
        weatherTextView = findViewById(R.id.text_main_weather);

        // 2. הפעלת הפונקציה שמושכת את הנתונים ומציגה אותם
        fetchWeatherData();

        // --- קוד הניווט המקורי והתקין שלכם ---
        BottomNavigationView navView = findViewById(R.id.nav_view);

        AppBarConfiguration appBarConfiguration =
                new AppBarConfiguration.Builder(
                        R.id.navigation_home,
                        R.id.navigation_dashboard,
                        R.id.navigation_notifications
                ).build();

        NavController navController =
                Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);

        NavigationUI.setupWithNavController(navView, navController);
    }

    // פונקציה שמבצעת את פניית ה-API ומעדכנת את המסך
    private void fetchWeatherData() {
        // מיקום גאוגרפי (למשל קווי רוחב ואורך) והפרמטר לטמפרטורה
        double latitude = 32.0853;
        double longitude = 34.7818;
        String currentParams = "temperature_2m";

        RetrofitClient.getWeatherApi().getWeather(latitude, longitude, currentParams)
                .enqueue(new Callback<WeatherResponse>() {
                    @Override
                    public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                        // בדיקה שהתשובה חזרה בהצלחה ויש בה נתונים
                        if (response.isSuccessful() && response.body() != null && response.body().current != null) {
                            double temp = response.body().current.temperature;

                            // עדכון הטקסט בראש המסך
                            weatherTextView.setText("☀️ מזג אוויר: " + temp + "°C");
                        } else {
                            weatherTextView.setText("☀️ מזג אוויר: שגיאה בנתונים");
                        }
                    }
                    @Override
                    public void onFailure(Call<WeatherResponse> call, Throwable t) {
                        // במקרה שאין אינטרנט או שהשרת נפל
                        weatherTextView.setText("☀️ מזג אוויר: אין חיבור");
                    }
                });
    }
}