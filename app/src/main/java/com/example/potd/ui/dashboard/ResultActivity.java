package com.example.potd.ui.dashboard;// תיקון ה-Package לתיקייה הראשית של האפליקציה

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import com.example.potd.R;

public class ResultActivity extends AppCompatActivity {

    private String selectedPerfume;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // אתחול פיירבייס
        db = FirebaseFirestore.getInstance();

        TextView resultText = findViewById(R.id.resultText);
        Button backButton = findViewById(R.id.backButton);

        // הגדרת הכפתורים
        Button collectionButton = findViewById(R.id.collectionButton);
        Button wishlistButton = findViewById(R.id.wishlistButton);

        selectedPerfume = getIntent().getStringExtra("result");

        if (selectedPerfume != null && !selectedPerfume.isEmpty()) {
            resultText.setText(selectedPerfume);
        } else {
            resultText.setText("No data received");
        }

        backButton.setOnClickListener(v -> finish());

        // האזנה ללחיצה על כפתור קולקשיין
        collectionButton.setOnClickListener(v -> {
            Log.d("POTD_RESULT", "נלחץ כפתור קולקשיין, שומר ל-my_collection");
            saveToFirebase("my_collection");
        });

        // האזנה ללחיצה על כפתור ווישליסט
        wishlistButton.setOnClickListener(v -> {
            Log.d("POTD_RESULT", "נלחץ כפתור ווישליסט, שומר ל-wishlist");
            saveToFirebase("wishlist");
        });
    }

    private void saveToFirebase(String listType) {
        if (selectedPerfume == null || selectedPerfume.isEmpty()) {
            Toast.makeText(this, "אין מידע על הבושם לשמירה", Toast.LENGTH_SHORT).show();
            return;
        }

        // קליטת תעודת הזהות שהעברנו מהמסך הקודם
        String currentUserId = getIntent().getStringExtra("user_id");

        // הגנה קטנה למקרה שתעודת הזהות לא עברה כמו שצריך
        if (currentUserId == null || currentUserId.isEmpty()) {
            Log.e("POTD_RESULT", "שגיאה קריטית: user_id שהגיע ב-Intent הוא NULL או ריק!");
            Toast.makeText(this, "שגיאה: לא נמצאה תעודת זהות של משתמש מחובר", Toast.LENGTH_SHORT).show();
            return;
        }

        // יצירת מבנה הנתונים
        Map<String, Object> perfumeData = new HashMap<>();
        perfumeData.put("perfumeDetails", selectedPerfume);
        perfumeData.put("timestamp", FieldValue.serverTimestamp());

        Log.d("POTD_RESULT", "מנסה לשמור בענן עבור משתמש: " + currentUserId + " לתוך קולקציית: " + listType);

        // שליחה לפיירבייס תחת ה-ת"ז של המשתמש
        db.collection("users")
                .document(currentUserId)
                .collection(listType)
                .document()
                .set(perfumeData)
                .addOnSuccessListener(aVoid -> {
                    Log.d("POTD_RESULT", "השמירה הצליחה עבור " + listType);
                    Toast.makeText(ResultActivity.this, "נוסף בהצלחה לענן!", Toast.LENGTH_SHORT).show();

                    Intent data = new Intent();
                    data.putExtra("selectedPerfume", selectedPerfume);
                    data.putExtra("targetFragment", listType.equals("wishlist") ? "wishlist" : "collection");
                    setResult(RESULT_OK, data);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e("POTD_RESULT", "שגיאה בשמירה לפיירבייס", e);
                    Toast.makeText(ResultActivity.this, "שגיאה בשמירה: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}