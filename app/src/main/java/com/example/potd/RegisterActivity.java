package com.example.potd;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.potd.ui.dashboard.Fragrance;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNameRegister, etIdRegister, etPasswordRegister;
    private Button btnRegister;
    private TextView tvHaveAccount;

    FirebaseDatabase database;
    DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etNameRegister = findViewById(R.id.etNameRegister);
        etIdRegister = findViewById(R.id.etIdRegister);
        etPasswordRegister = findViewById(R.id.etPasswordRegister);
        btnRegister = findViewById(R.id.btnRegister);
        tvHaveAccount = findViewById(R.id.tvHaveAccount);

        database = FirebaseDatabase.getInstance();
        usersRef = database.getReference("users");

        btnRegister.setOnClickListener(v -> {
            String name = etNameRegister.getText().toString().trim();
            String id = etIdRegister.getText().toString().trim();
            String password = etPasswordRegister.getText().toString().trim();

            if (name.isEmpty() || id.isEmpty() || password.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "אנא מלא את כל השדות", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isValidId(id)) {
                Toast.makeText(RegisterActivity.this, "אנא הזן תעודת זהות תקינה (5–9 ספרות)", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(RegisterActivity.this, "הסיסמה חייבת להכיל לפחות 6 תווים", Toast.LENGTH_SHORT).show();
                return;
            }

            saveUserToFirebase(name, id, password);
            Toast.makeText(RegisterActivity.this, "נרשמת בהצלחה! כעת ניתן להתחבר", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        tvHaveAccount.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void saveUserToFirebase(String name, String id, String password) {
        DatabaseReference userRef = usersRef.child(id);
        List<Fragrance> wishlist = new ArrayList<>();
        List<Fragrance> myCollection = new ArrayList<>();
        User user = new User(name, id, password, wishlist, myCollection);
        userRef.setValue(user);
    }

    private boolean isValidId(String id) {
        if (id.length() < 5 || id.length() > 9) return false;
        for (int i = 0; i < id.length(); i++) {
            if (!Character.isDigit(id.charAt(i))) return false;
        }
        return true;
    }
}