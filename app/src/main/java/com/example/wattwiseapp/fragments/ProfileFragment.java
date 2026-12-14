package com.example.wattwiseapp.fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.wattwiseapp.LoginActivity;
import com.example.wattwiseapp.R;
import com.example.wattwiseapp.utils.PreferencesManager;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileFragment extends Fragment {

    private static final String TAG = "ProfileFragment";
    private TextView tvInitials, tvNameDisplay, tvEmailDisplay;
    private TextInputEditText etName, etEmail;
    private Button btnSaveProfile, btnLogout;
    private PreferencesManager preferencesManager;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        Log.d(TAG, "onAttach()");
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate()");
        preferencesManager = new PreferencesManager(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView()");
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated()");

        tvInitials = view.findViewById(R.id.tvProfileInitials);
        tvNameDisplay = view.findViewById(R.id.tvProfileNameDisplay);
        tvEmailDisplay = view.findViewById(R.id.tvProfileEmailDisplay);
        etName = view.findViewById(R.id.etProfileName);
        etEmail = view.findViewById(R.id.etProfileEmail);
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        btnLogout = view.findViewById(R.id.btnLogout);

        loadProfileData();

        btnSaveProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newName = etName.getText() != null ? etName.getText().toString().trim() : "";
                String newEmail = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

                if (TextUtils.isEmpty(newName)) {
                    etName.setError("Name is required");
                    etName.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(newEmail)) {
                    etEmail.setError("Email is required");
                    etEmail.requestFocus();
                    return;
                }

                if (!Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                    etEmail.setError("Enter a valid email");
                    etEmail.requestFocus();
                    return;
                }

                preferencesManager.setUserName(newName);
                preferencesManager.setUserEmail(newEmail);
                Toast.makeText(requireContext(), "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();
                loadProfileData();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                preferencesManager.setLoggedIn(false);
                Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(requireActivity(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            }
        });
    }

    private void loadProfileData() {
        String name = preferencesManager.getUserName();
        String email = preferencesManager.getUserEmail();

        tvNameDisplay.setText(name);
        tvEmailDisplay.setText(email);
        etName.setText(name);
        etEmail.setText(email);

        // Generate initials
        if (!TextUtils.isEmpty(name)) {
            String[] parts = name.trim().split("\\s+");
            String initials = "";
            if (parts.length >= 2) {
                initials = (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
            } else if (parts.length == 1 && !parts[0].isEmpty()) {
                initials = parts[0].substring(0, Math.min(parts[0].length(), 2)).toUpperCase();
            } else {
                initials = "MH";
            }
            tvInitials.setText(initials);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume()");
        loadProfileData();
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d(TAG, "onStart()");
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause()");
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d(TAG, "onStop()");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView()");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy()");
    }
}
