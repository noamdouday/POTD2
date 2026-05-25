package com.example.potd.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.potd.R;

public class DashboardFragment extends Fragment {

    private DashboardViewModel viewModel;
    private PerfumeViewModel perfumeViewModel;
    private static final int REQUEST_RESULT = 100;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        EditText input = view.findViewById(R.id.input);
        Button send = view.findViewById(R.id.send);
        TextView output1 = view.findViewById(R.id.output1);
        TextView output2 = view.findViewById(R.id.output2);
        TextView output3 = view.findViewById(R.id.output3);

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        perfumeViewModel = new ViewModelProvider(requireActivity()).get(PerfumeViewModel.class);

        send.setOnClickListener(v ->
                viewModel.searchFragrance(requireActivity(), input.getText().toString()));

        viewModel.getAiResult().observe(getViewLifecycleOwner(), result -> {
            if (result == null || result.isEmpty()) return;
            String[] perfumes = result.split("\n\n");
            if (perfumes.length > 0) output1.setText(perfumes[0]);
            if (perfumes.length > 1) output2.setText(perfumes[1]);
            if (perfumes.length > 2) output3.setText(perfumes[2]);
        });

        output1.setOnClickListener(v -> openResult(output1.getText().toString()));
        output2.setOnClickListener(v -> openResult(output2.getText().toString()));
        output3.setOnClickListener(v -> openResult(output3.getText().toString()));

        return view;
    }



    private void openResult(String text) {
        Log.d("POTD_DEBUG", "נכנסנו ל-openResult, הטקסט שנתקבל: " + text);

        if (text == null || text.isEmpty()) {
            Log.d("POTD_DEBUG", "הטקסט ריק! לכן עצרנו ולא עברנו מסך.");
            return;
        }

        Intent intent = new Intent(requireContext(), ResultActivity.class);
        intent.putExtra("result", text);

        String currentUserId = null;
        if (getActivity() != null && getActivity().getIntent() != null) {
            currentUserId = getActivity().getIntent().getStringExtra("user_id");
        }
        Log.d("POTD_DEBUG", "תעודת הזהות שנשלחת: " + currentUserId);

        intent.putExtra("user_id", currentUserId);

        Log.d("POTD_DEBUG", "מפעילים את startActivityForResult...");
        startActivityForResult(intent, REQUEST_RESULT);
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_RESULT
                && resultCode == getActivity().RESULT_OK
                && data != null) {
            String perfume = data.getStringExtra("selectedPerfume");
            String target = data.getStringExtra("targetFragment");
            if ("collection".equals(target)) {
                perfumeViewModel.addToCollection(perfume);
            } else if ("wishlist".equals(target)) {
                perfumeViewModel.addToWishlist(perfume);
            }
        }
    }
}