package com.example.quizapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;


public class SettingsFragment extends Fragment {
    ImageButton BackBtn;

    MaterialCardView TermsAndCondtionsBtn,PrivacyPolicyBtn,UnsubscribeBtn;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_setting, container, false);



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


        BackBtn = view.findViewById(R.id.backBtnId);
        UnsubscribeBtn = view.findViewById(R.id.unsubscribeCardViewId);
        TermsAndCondtionsBtn = view.findViewById(R.id.termsCardViewId);
        PrivacyPolicyBtn = view.findViewById(R.id.privacyCardViewId);

        TermsAndCondtionsBtn.setOnClickListener(v -> {
                    Intent intent = new Intent(getActivity(), TermsAndConditionsActivity.class);
                    startActivity(intent);

                });

        PrivacyPolicyBtn.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), PrivacyPolicyActivity.class);
            startActivity(intent);

        });

        UnsubscribeBtn.setOnClickListener(v -> {
            showUnsubscribeDialog();
        });

        BackBtn.setOnClickListener(v -> {
            // Replace current fragment with ProfileFragment
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new HomeFragment())
                    .addToBackStack(null) // allows back navigation
                    .commit();
        });
        return view;
    }

    private void showUnsubscribeDialog() {
        View dialogView = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_unsubscribe, null);

        androidx.appcompat.app.AlertDialog.Builder builder =
                new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setView(dialogView);

        final androidx.appcompat.app.AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            WindowManager.LayoutParams lp = dialog.getWindow().getAttributes();
            lp.dimAmount = 1.0f;
            dialog.getWindow().setAttributes(lp);
            dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }

        dialog.show();

        // No button → close popup
        dialogView.findViewById(R.id.noBtnId).setOnClickListener(v -> dialog.dismiss());

        // Yes button → unsubscribe
        // Yes button → unsubscribe (keep user data)
        dialogView.findViewById(R.id.yesBtnId).setOnClickListener(v -> {
            dialog.dismiss();

            SharedPreferences prefs = requireActivity().getSharedPreferences("UserPrefs", getContext().MODE_PRIVATE);
            String phoneNumber = prefs.getString("phoneNumber", null);

            if (phoneNumber != null) {
                // ✅ Only clear local session (don’t delete from Firebase)
                prefs.edit().clear().apply();

                Toast.makeText(getContext(), "You’ve been unsubscribed successfully. You can log in again anytime.", Toast.LENGTH_SHORT).show();

                // Redirect to SignUp/Login activity
                Intent intent = new Intent(requireActivity(), SignUpActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            } else {
                Toast.makeText(getContext(), "No user logged in", Toast.LENGTH_SHORT).show();
            }
        });

    }





}

