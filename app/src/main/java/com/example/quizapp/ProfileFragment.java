package com.example.quizapp;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileFragment extends Fragment {

    private TextView childNameTxtId, MobileNumberTxt, MarksTxt;
    private ImageButton backBtnId;

    private DatabaseReference databaseReference;
    private String phoneNumber; // key for user node

    @SuppressLint("MissingInflatedId")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Transparent status/navigation bars
        Window window = requireActivity().getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);

            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
                controller.hide(WindowInsets.Type.navigationBars());
                controller.hide(WindowInsets.Type.statusBars());
            }
        }

        // Initialize views
        childNameTxtId = view.findViewById(R.id.childNameTxtId);
        MobileNumberTxt = view.findViewById(R.id.mobileNumberTxtId);
        MarksTxt = view.findViewById(R.id.overallMarksTxtId);
        backBtnId = view.findViewById(R.id.backBtnId);

        // Back button
        backBtnId.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        // Get phone number (saved at login)
        SharedPreferences prefs = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        phoneNumber = prefs.getString("phoneNumber", null);

        if (phoneNumber != null) {
            databaseReference = FirebaseDatabase.getInstance()
                    .getReference("Users")
                    .child(phoneNumber);
            loadUserProfile();
        }

        return view;
    }

    private void loadUserProfile() {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String firstName = snapshot.child("firstName").getValue(String.class);
                    String lastName = snapshot.child("lastName").getValue(String.class);
                    String gender = snapshot.child("gender").getValue(String.class);
                    String age = snapshot.child("age").getValue(String.class);

                    // ✅ Safely get correct count from quizProgress (latest date)
                    long totalCorrect = 0;
                    DataSnapshot quizProgressSnap = snapshot.child("quizProgress");
                    for (DataSnapshot dateSnap : quizProgressSnap.getChildren()) {
                        Long correct = dateSnap.child("correctCount").getValue(Long.class);
                        if (correct != null) totalCorrect += correct;
                    }

                    // Update UI
                    childNameTxtId.setText(firstName + " " + lastName);
                    MobileNumberTxt.setText(phoneNumber); // from SharedPreferences
                    MarksTxt.setText(String.valueOf(totalCorrect)); // total correct answers
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
