package com.example.wattwiseapp.fragments;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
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

public class ReportsFragment extends Fragment {

    private static final String TAG = "ReportsFragment";
    private TextView tvTotalUnits, tvHighestConsumer, tvEstimatedBill;
    private LinearLayout layoutBreakdown;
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
        return inflater.inflate(R.layout.fragment_reports, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated()");

        tvTotalUnits = view.findViewById(R.id.tvReportTotalUnits);
        tvHighestConsumer = view.findViewById(R.id.tvReportHighestConsumer);
        tvEstimatedBill = view.findViewById(R.id.tvReportEstimatedBill);
        layoutBreakdown = view.findViewById(R.id.layoutApplianceBreakdown);

        loadReportsData();
    }

    private void loadReportsData() {
        List<Appliance> applianceList = databaseHelper.getAllAppliances();
        float totalUnits = CalculatorUtils.calculateTotalMonthlyUnits(applianceList);
        float rate = preferencesManager.getTariffRate();
        float charges = preferencesManager.getAdditionalCharges();
        float estimatedBill = CalculatorUtils.calculateEstimatedBill(totalUnits, rate, charges);

        tvTotalUnits.setText(String.format(Locale.getDefault(), "%.1f kWh", totalUnits));
        tvEstimatedBill.setText(String.format(Locale.getDefault(), "Rs. %.0f", estimatedBill));

        Appliance highest = CalculatorUtils.getHighestConsumingAppliance(applianceList);
        if (highest != null) {
            tvHighestConsumer.setText(String.format(Locale.getDefault(), "%s (%.1f kWh)", highest.getName(), highest.getMonthlyUnits()));
        } else {
            tvHighestConsumer.setText("None");
        }

        // Populate appliance breakdown dynamically
        layoutBreakdown.removeAllViews();
        if (applianceList.isEmpty()) {
            TextView emptyTv = new TextView(requireContext());
            emptyTv.setText("No appliances added yet.");
            emptyTv.setTextColor(getResources().getColor(R.color.text_secondary, null));
            emptyTv.setPadding(0, 16, 0, 16);
            layoutBreakdown.addView(emptyTv);
        } else {
            for (Appliance app : applianceList) {
                View itemRow = LayoutInflater.from(requireContext()).inflate(R.layout.item_report_breakdown, layoutBreakdown, false);
                TextView tvName = itemRow.findViewById(R.id.tvReportAppName);
                TextView tvUnits = itemRow.findViewById(R.id.tvReportAppUnits);
                ProgressBar progressBar = itemRow.findViewById(R.id.progressReportAppliance);

                float units = app.getMonthlyUnits();
                float percentage = totalUnits > 0 ? (units / totalUnits) * 100 : 0;

                tvName.setText(app.getName() + " (" + app.getCategory() + ")");
                tvUnits.setText(String.format(Locale.getDefault(), "%.1f kWh (%.1f%%)", units, percentage));
                progressBar.setProgress(Math.round(percentage));

                layoutBreakdown.addView(itemRow);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume()");
        loadReportsData();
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
