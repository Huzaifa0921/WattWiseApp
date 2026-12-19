package com.example.wattwiseapp.fragments;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.wattwiseapp.LoginActivity;
import com.example.wattwiseapp.R;
import com.example.wattwiseapp.database.DatabaseHelper;
import com.example.wattwiseapp.utils.NotificationHelper;
import com.example.wattwiseapp.utils.PreferencesManager;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileFragment extends Fragment {

    private static final String TAG = "ProfileFragment";
    private TextView tvInitials, tvNameDisplay, tvEmailDisplay;
    private TextInputEditText etName, etEmail;
    private Spinner spinnerThemeMode, spinnerCurrency;
    private Button btnSaveProfile, btnClearBillHistory, btnBackupData, btnLogout;
    private PreferencesManager preferencesManager;
    private DatabaseHelper databaseHelper;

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
        databaseHelper = new DatabaseHelper(requireContext());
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

        spinnerThemeMode = view.findViewById(R.id.spinnerThemeMode);
        spinnerCurrency = view.findViewById(R.id.spinnerCurrency);

        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        btnClearBillHistory = view.findViewById(R.id.btnClearBillHistory);
        btnBackupData = view.findViewById(R.id.btnBackupData);
        btnLogout = view.findViewById(R.id.btnLogout);

        SwitchMaterial switchNotifications = view.findViewById(R.id.switchNotifications);
        Button btnTriggerReminders = view.findViewById(R.id.btnTriggerReminders);

        if (switchNotifications != null) {
            switchNotifications.setChecked(preferencesManager.isNotificationsEnabled());
            switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
                preferencesManager.setNotificationsEnabled(isChecked);
                Toast.makeText(requireContext(), isChecked ? "Notifications Enabled" : "Notifications Disabled", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnTriggerReminders != null) {
            btnTriggerReminders.setOnClickListener(v -> {
                if (!preferencesManager.isNotificationsEnabled()) {
                    Toast.makeText(requireContext(), "Please enable notifications first.", Toast.LENGTH_SHORT).show();
                    return;
                }
                NotificationHelper.triggerReminders(requireContext(), databaseHelper, preferencesManager);
                Toast.makeText(requireContext(), "Reminders & Energy Alerts Sent!", Toast.LENGTH_SHORT).show();
            });
        }

        setupThemeSpinner();
        setupCurrencySpinner();
        setupActionListeners();

        loadProfileData();
    }

    private void setupThemeSpinner() {
        String[] themes = {"System Default (Follow Device)", "Light Mode ☀️", "Dark Mode 🌙"};
        ArrayAdapter<String> themeAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, themes);
        themeAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerThemeMode.setAdapter(themeAdapter);

        int currentMode = preferencesManager.getThemeMode();
        spinnerThemeMode.setSelection(currentMode);

        spinnerThemeMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != preferencesManager.getThemeMode()) {
                    preferencesManager.setThemeMode(position);
                    Toast.makeText(requireContext(), "App Theme Updated!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupCurrencySpinner() {
        String[] currencies = {"PKR (Rs.) - Pakistani Rupee", "USD ($) - US Dollar", "EUR (€) - Euro", "GBP (£) - British Pound", "AED (AED) - UAE Dirham"};
        ArrayAdapter<String> currencyAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, currencies);
        currencyAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerCurrency.setAdapter(currencyAdapter);

        String currentCurrency = preferencesManager.getCurrencySymbol();
        if (currentCurrency.contains("$")) spinnerCurrency.setSelection(1);
        else if (currentCurrency.contains("€")) spinnerCurrency.setSelection(2);
        else if (currentCurrency.contains("£")) spinnerCurrency.setSelection(3);
        else if (currentCurrency.contains("AED")) spinnerCurrency.setSelection(4);
        else spinnerCurrency.setSelection(0);

        spinnerCurrency.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String symbol = "Rs.";
                if (position == 1) symbol = "$";
                else if (position == 2) symbol = "€";
                else if (position == 3) symbol = "£";
                else if (position == 4) symbol = "AED";

                if (!symbol.equals(preferencesManager.getCurrencySymbol())) {
                    preferencesManager.setCurrencySymbol(symbol);
                    Toast.makeText(requireContext(), "Currency Preference Saved: " + symbol, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupActionListeners() {
        btnSaveProfile.setOnClickListener(v -> {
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
        });

        btnClearBillHistory.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Clear Bill History")
                .setMessage("Are you sure you want to clear all archived bill history entries? This action cannot be undone.")
                .setPositiveButton("Clear All", (dialog, which) -> {
                    databaseHelper.deleteAllBillHistory();
                    Toast.makeText(requireContext(), "Bill History Cleared Successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show());

        btnBackupData.setOnClickListener(v -> Toast.makeText(requireContext(), "Database Status: All WattWiseDB tables are actively persisted on local SQLite storage.", Toast.LENGTH_LONG).show());

        btnLogout.setOnClickListener(v -> {
            preferencesManager.setLoggedIn(false);
            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });
    }

    private void loadProfileData() {
        String name = preferencesManager.getUserName();
        String email = preferencesManager.getUserEmail();

        tvNameDisplay.setText(name);
        tvEmailDisplay.setText(email);
        etName.setText(name);
        etEmail.setText(email);

        if (!TextUtils.isEmpty(name)) {
            String[] parts = name.trim().split("\\s+");
            String initials;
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
