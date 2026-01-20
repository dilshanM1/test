package com.example.quizapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageButton;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment {

    ImageButton SettingsBtn, ProfilBtn, SmallQuizBtn, ExamResultBtn, PassPaperBtn;
    MaterialButton QuizBigBtn;

    TextView childNameTxt, markCountTxt;

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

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

        // UI setup
        SettingsBtn = view.findViewById(R.id.settingsBtnId);
        ProfilBtn = view.findViewById(R.id.childProfilePicId);
        QuizBigBtn = view.findViewById(R.id.quizBigBtn);
        SmallQuizBtn = view.findViewById(R.id.quizBtnId);
        ExamResultBtn = view.findViewById(R.id.examResultsBtnId);
        PassPaperBtn = view.findViewById(R.id.passpaperBtnId);

        childNameTxt = view.findViewById(R.id.childNameTxtId);
        markCountTxt = view.findViewById(R.id.markCountTxtId);

        // 🔥 Load user details from Firebase
        loadUserDetails();

        // Navigation buttons

        SmallQuizBtn.setOnClickListener(v -> startActivity(new Intent(getActivity(), QuizActivity.class)));
        QuizBigBtn.setOnClickListener(v -> startActivity(new Intent(getActivity(), QuizActivity.class)));

        ExamResultBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = "https://doenets.lk/";
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                startActivity(intent);
            }
        });

        PassPaperBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = "https://www.doenets.lk/pastpapers";
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                startActivity(intent);
            }
        });

        ProfilBtn.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new ProfileFragment())
                    .addToBackStack(null)
                    .commit();
        });

        SettingsBtn.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new SettingsFragment())
                    .addToBackStack(null)
                    .commit();
        });



        return view;
    }

    private void loadUserDetails() {
        // ✅ Get phone number from SharedPreferences
        SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", getContext().MODE_PRIVATE);
        String phoneNumber = prefs.getString("phoneNumber", null);
        if (phoneNumber == null) return; // user not logged in

        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("Users")
                .child(phoneNumber);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Name
                    String firstName = snapshot.child("firstName").getValue(String.class);
                    String lastName = snapshot.child("lastName").getValue(String.class);
                    if (firstName != null && lastName != null) {
                        childNameTxt.setText(firstName + " " + lastName);
                    }

                    // Total Correct Answers
                    Long totalCorrectAnswers = 0L;

                    if (snapshot.child("totalCorrectAnswers").exists()) {
                        totalCorrectAnswers = snapshot.child("totalCorrectAnswers").getValue(Long.class);
                    }

                    markCountTxt.setText(String.valueOf(totalCorrectAnswers));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
