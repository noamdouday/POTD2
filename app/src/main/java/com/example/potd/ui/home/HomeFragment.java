package com.example.potd.ui.home;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.potd.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private ArrayAdapter<String> adapter;
    private List<String> perfumeList = new ArrayList<>();
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        ListView listView = view.findViewById(R.id.listView);

        // אתחול ה-Adapter וה-ListView
        adapter = new ArrayAdapter<>(getContext(),
                R.layout.list_item_white_text,
                R.id.text1,
                perfumeList);
        listView.setAdapter(adapter);

        // אתחול פיירבייס
        db = FirebaseFirestore.getInstance();

        // שליפת תעודת הזהות של המשתמש מתוך ה-Intent של ה-Activity שמארח את הפרגמנט
        String currentUserId = null;
        if (getActivity() != null && getActivity().getIntent() != null) {
            currentUserId = getActivity().getIntent().getStringExtra("user_id");
        }

        // אם מצאנו תעודת זהות, נטען את הנתונים מפיירבייס
        if (currentUserId != null && !currentUserId.isEmpty()) {
            loadPerfumesFromFirebase(currentUserId);
        } else {
            Toast.makeText(getContext(), "שגיאה: לא נמצאה תעודת זהות של משתמש", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    // פונקציה ששולפת את הנתונים מ-Firestore בזמן אמת
    private void loadPerfumesFromFirebase(String userId) {
        // משתמשים ב-addSnapshotListener כדי שהמסך יתעדכן אוטומטית בכל שינוי בפיירבייס!
        db.collection("users")
                .document(userId)
                .collection("wishlist") // או "my_collection" בהתאם למה שהפרגמנט הזה מציג
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e("FirebaseError", "שגיאה בטעינת הנתונים", error);
                        return;
                    }

                    if (value != null) {
                        perfumeList.clear(); // מנקים את הרשימה הישנה כדי שלא יהיו כפילויות

                        // רצים על כל המסמכים שחזרו מהליסט בפיירבייס
                        for (QueryDocumentSnapshot doc : value) {
                            String perfumeDetails = doc.getString("perfumeDetails");
                            if (perfumeDetails != null) {
                                perfumeList.add(perfumeDetails);
                            }
                        }

                        // מעדכנים את האדפטר שהמידע השתנה כדי שיציג אותו על המסך
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}