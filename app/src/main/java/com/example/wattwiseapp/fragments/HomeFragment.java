package com.example.wattwiseapp.fragments;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.wattwiseapp.R;
import com.example.wattwiseapp.database.DatabaseHelper;
import com.example.wattwiseapp.models.Appliance;
import com.example.wattwiseapp.utils.CalculatorUtils;
import com.example.wattwiseapp.utils.PreferencesManager;

import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private static final String TAG = "HomeFragment";
    private TextView tvUserName, tvTotalUnits, tvEstimatedBill, tvApplianceCount, tvHighestConsumer, tvTariffRate;
    private DatabaseHelper databaseHelper;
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
        databaseHelper = new DatabaseHelper(requireContext());
        preferencesManager = new PreferencesManager(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView()");
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated()");

        tvUserName = view.findViewById(R.id.tvHomeUserName);
        tvTotalUnits = view.findViewById(R.id.tvHomeTotalUnits);
        tvEstimatedBill = view.findViewById(R.id.tvHomeEstimatedBill);
        tvApplianceCount = view.findViewById(R.id.tvHomeApplianceCount);
        tvHighestConsumer = view.findViewById(R.id.tvHomeHighestConsumer);
        tvTariffRate = view.findViewById(R.id.tvHomeTariffRate);

        loadDashboardData();
    }

    private void loadDashboardData() {
        tvUserName.setText(preferencesManager.getUserName());

        List<Appliance> applianceList = databaseHelper.getAllAppliances();
        float totalUnits = CalculatorUtils.calculateTotalMonthlyUnits(applianceList);
        float tariffRate = preferencesManager.getTariffRate();
        float additionalCharges = preferencesManager.getAdditionalCharges();
        float estimatedBill = CalculatorUtils.calculateEstimatedBill(totalUnits, tariffRate, additionalCharges);

        tvTotalUnits.setText(String.format(Locale.getDefault(), "%.1f kWh", totalUnits));
        tvEstimatedBill.setText(String.format(Locale.getDefault(), "Rs. %.0f", estimatedBill));
        tvApplianceCount.setText(String.valueOf(applianceList.size()));

        Appliance highest = CalculatorUtils.getHighestConsumingAppliance(applianceList);
        if (highest != null) {
            tvHighestConsumer.setText(String.format(Locale.getDefault(), "%s (%.1f kWh)", highest.getName(), highest.getMonthlyUnits()));
        } else {
            tvHighestConsumer.setText("None");
        }

        tvTariffRate.setText(String.format(Locale.getDefault(), "Rs. %.1f / unit", tariffRate));
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume()");
        loadDashboardData(); // Refresh data when returning to home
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
