package com.example.potd.ui.notifications;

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

public class NotificationsFragment extends Fragment {

    private ArrayAdapter<String> adapter;
    private List<String> perfumeList = new ArrayList<>();
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // קישור ה-Layout של נוטיפיקציות
        View view = inflater.inflate(R.layout.fragment_notifications, container, false);
        ListView listView = view.findViewById(R.id.listView);

        // אתחול ה-Adapter וה-ListView (בדיוק כמו ב-Home)
        adapter = new ArrayAdapter<>(getContext(),
                R.layout.list_item_white_text,
                R.id.text1,
                perfumeList);
        listView.setAdapter(adapter);

        // אתחול פיירבייס
        db = FirebaseFirestore.getInstance();

        // שליפת תעודת הזהות של המשתמש מתוך ה-Intent של ה-MainActivity
        String currentUserId = null;
        if (getActivity() != null && getActivity().getIntent() != null) {
            currentUserId = getActivity().getIntent().getStringExtra("user_id");
        }

        // אם מצאנו תעודת זהות, נטען את הנתונים מתוך קולקציית האוסף שלי (my_collection)
        if (currentUserId != null && !currentUserId.isEmpty()) {
            loadCollectionFromFirebase(currentUserId);
        } else {
            Toast.makeText(getContext(), "שגיאה ב-Notifications: לא נמצאה תעודת זהות", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    // פונקציה ששולפת את הנתונים מ-Firestore בזמן אמת
    private void loadCollectionFromFirebase(String userId) {
        db.collection("users")
                .document(userId)
                .collection("my_collection") // פנייה לקולקציה של המיי קולקשיין
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e("FirebaseError", "שגיאה בטעינת ה-Collection בנוטיפיקציות", error);
                        return;
                    }

                    if (value != null) {
                        perfumeList.clear(); // מנקים כדי למנוע כפילויות

                        // רצים על המסמכים ומחלצים את הטקסט של הבושם
                        for (QueryDocumentSnapshot doc : value) {
                            String perfumeDetails = doc.getString("perfumeDetails");
                            if (perfumeDetails != null) {
                                perfumeList.add(perfumeDetails);
                            }
                        }

                        // עדכון ה-ListView
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}