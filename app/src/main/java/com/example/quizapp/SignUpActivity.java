package com.example.quizapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SignUpActivity extends AppCompatActivity {

    FrameLayout container;
    View phoneNumberLayout;
    View otpLayout;
    View registerLayout;

    String phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String phoneNumber = prefs.getString("phoneNumber", null);

        if (phoneNumber != null) {
            // ✅ Already registered → go directly to home
            startActivity(new Intent(SignUpActivity.this, MainActivity.class));
            finish();
            return;
        }

        // else → show signup layout

        setContentView(R.layout.activity_sign_up); // contains FrameLayout with id=container

        container = findViewById(R.id.container);

        // Load phone number screen first
        loadPhoneNumberLayout();


            Window window = getWindow();
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);

            WindowInsetsController controller = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                controller = window.getInsetsController();
            }
            if (controller != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    controller.setSystemBarsBehavior(
                            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    );
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    controller.hide(WindowInsets.Type.navigationBars());
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    controller.hide(WindowInsets.Type.statusBars());
                }
            }



    }

    private void loadPhoneNumberLayout() {
        container.removeAllViews();
        phoneNumberLayout = LayoutInflater.from(this).inflate(R.layout.phone_number_layout, container, false);
        container.addView(phoneNumberLayout);

        EditText phoneEt = phoneNumberLayout.findViewById(R.id.mobileNumberInsertEditTxtId);
        MaterialButton phoneNumberBtn = phoneNumberLayout.findViewById(R.id.phoneNumberBtnId);

        phoneNumberBtn.setOnClickListener(v -> {
            phoneNumber = phoneEt.getText().toString().trim(); // save number
            if (phoneNumber.isEmpty()) {
                Toast.makeText(this, "Enter phone number", Toast.LENGTH_SHORT).show();
            } else {
                loadOtpLayout();
            }
        });
    }
    private void loadOtpLayout() {
        container.removeAllViews();
        otpLayout = LayoutInflater.from(this).inflate(R.layout.otp_layout, container, false);
        container.addView(otpLayout);

        MaterialButton otpBtn = otpLayout.findViewById(R.id.otpComfirmBtnId);
        otpBtn.setOnClickListener(v -> loadRegisterLayout());
    }

    private void loadRegisterLayout() {
        container.removeAllViews();
        registerLayout = LayoutInflater.from(this).inflate(R.layout.register_layout, container, false);
        container.addView(registerLayout);

        EditText firstNameEt = registerLayout.findViewById(R.id.firstNameEditTxtId);
        EditText lastNameEt = registerLayout.findViewById(R.id.lastNameEditTxtId);
        EditText ageEt = registerLayout.findViewById(R.id.ageEditTxtId);
        RadioGroup genderGroup = registerLayout.findViewById(R.id.genderRadioBtnsId);
        MaterialButton registerBtn = registerLayout.findViewById(R.id.registerBtnId);

        // Lottie Loading Animation
        LottieAnimationView loadingAnimation = registerLayout.findViewById(R.id.loadingAnimation);

        registerBtn.setOnClickListener(v -> {
            String firstName = firstNameEt.getText().toString().trim();
            String lastName = lastNameEt.getText().toString().trim();
            String age = ageEt.getText().toString().trim();


            // Gender
            int selectedId = genderGroup.getCheckedRadioButtonId();
            String gender = "";
            if (selectedId != -1) {
                RadioButton selectedRadio = registerLayout.findViewById(selectedId);
                gender = selectedRadio.getText().toString();
            }

            if (firstName.isEmpty() || lastName.isEmpty() || age.isEmpty()
                    || gender.isEmpty() ) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Show loading animation
            loadingAnimation.setVisibility(View.VISIBLE);
            loadingAnimation.playAnimation();


            // Disable register button to prevent multiple clicks
            registerBtn.setEnabled(false);

            // Create User object
            User user = new User(firstName, lastName, age, gender);

            // Save using phone number as key
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Users");


// Use entered phone number (unique) as key


            ref.child(phoneNumber).setValue(user).addOnCompleteListener(task -> {
                // Hide loading animation
                loadingAnimation.pauseAnimation();
                loadingAnimation.setVisibility(View.GONE);
                registerBtn.setEnabled(true);

                if (task.isSuccessful()) {
                    // ✅ Save phone number locally
                    SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                    prefs.edit().putString("phoneNumber", phoneNumber).apply();

                    Intent intent = new Intent(SignUpActivity.this, QuizActivity.class);
                    intent.putExtra("PHONE_NUMBER", phoneNumber);  // phoneNumber = logged user’s number
                    startActivity(intent);

                    Toast.makeText(this, "Registered Successfully", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(SignUpActivity.this, MainActivity.class));
                    finish();

                } else {
                    Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }



}
