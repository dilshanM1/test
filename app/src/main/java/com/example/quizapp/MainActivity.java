package com.example.quizapp;

import android.os.Bundle;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ImageButton ProfileBtn, HomeBtn, SettingsBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Initialize buttons
        ProfileBtn = findViewById(R.id.profileBtnId);
        HomeBtn = findViewById(R.id.homeBtnId);
        SettingsBtn = findViewById(R.id.settingsBtnId);

        // Load default fragment
        if (savedInstanceState == null) {
            setSelectedButton(HomeBtn);
            loadFragment(new HomeFragment());
        }

        // Home button click
        HomeBtn.setOnClickListener(v -> {
            setSelectedButton(HomeBtn);
            loadFragment(new HomeFragment());
        });

        // Settings button click
        SettingsBtn.setOnClickListener(v -> {
            setSelectedButton(SettingsBtn);
            loadFragment(new SettingsFragment());
        });

        // Profile button click
        ProfileBtn.setOnClickListener(v -> {
            setSelectedButton(ProfileBtn);
            loadFragment(new ProfileFragment());
        });
    }

    // Helper method to switch fragments
    private void loadFragment(androidx.fragment.app.Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    // Helper method to update button visuals
    private void setSelectedButton(ImageButton selectedButton) {
        // Reset all to outline
        HomeBtn.setImageResource(R.drawable.profilebtnoutline);
        SettingsBtn.setImageResource(R.drawable.lsicon_setting_outline);
        ProfileBtn.setImageResource(R.drawable.iconamoon_profile);

        // Set selected to filled
        if (selectedButton == HomeBtn) {
            HomeBtn.setImageResource(R.drawable.group_80);
        } else if (selectedButton == SettingsBtn) {
            SettingsBtn.setImageResource(R.drawable.lsicon_setting_filed);
        } else if (selectedButton == ProfileBtn) {
            ProfileBtn.setImageResource(R.drawable.profilefiled);
        }
    }
}
