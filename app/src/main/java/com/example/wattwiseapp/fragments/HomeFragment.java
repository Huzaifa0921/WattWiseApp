package com.example.wattwiseapp.fragments;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
import com.example.wattwiseapp.utils.ElectricityPredictor;
import com.example.wattwiseapp.utils.EnergySavingsManager;
import com.example.wattwiseapp.utils.PreferencesManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private static final String TAG = "HomeFragment";
    private TextView tvUserName, tvTotalUnits, tvDailyAvg, tvEstimatedBill, tvBillSubtext;
    private TextView tvApplianceCount, tvHighestConsumer, tvComparisonTag, tvTariffRate, tvFixedCharges;
    private Button btnQuickAdd, btnQuickCalc, btnQuickReports;
    private LinearLayout layoutRecentActivity;
    private DatabaseHelper databaseHelper;
    private PreferencesManager preferencesManager;

    // AI Electricity Prediction UI fields
    private LinearLayout layoutAiSuccess;
    private TextView tvAiPrevConsumption, tvAiPredictedConsumption, tvAiPredictedBill, tvAiTrend, tvAiRecommendation, tvAiError;
    private Button btnGeneratePrediction;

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
        tvEstimatedBill = view.findViewById(R.id.tvHomeEstimatedBill);
        tvBillSubtext = view.findViewById(R.id.tvHomeBillSubtext);
        tvTotalUnits = view.findViewById(R.id.tvHomeTotalUnits);
        tvDailyAvg = view.findViewById(R.id.tvHomeDailyAvg);
        tvApplianceCount = view.findViewById(R.id.tvHomeApplianceCount);
        tvHighestConsumer = view.findViewById(R.id.tvHomeHighestConsumer);
        btnQuickAdd = view.findViewById(R.id.btnQuickAddAppliance);
        btnQuickCalc = view.findViewById(R.id.btnQuickCalculate);
        btnQuickReports = view.findViewById(R.id.btnQuickViewReports);
        tvComparisonTag = view.findViewById(R.id.tvHomeComparisonTag);
        tvTariffRate = view.findViewById(R.id.tvHomeTariffRate);
        tvFixedCharges = view.findViewById(R.id.tvHomeFixedCharges);
        layoutRecentActivity = view.findViewById(R.id.layoutHomeRecentActivity);

        // AI Prediction UI bindings
        layoutAiSuccess = view.findViewById(R.id.layoutAiPredictionSuccess);
        tvAiPrevConsumption = view.findViewById(R.id.tvAiPrevConsumption);
        tvAiPredictedConsumption = view.findViewById(R.id.tvAiPredictedConsumption);
        tvAiPredictedBill = view.findViewById(R.id.tvAiPredictedBill);
        tvAiTrend = view.findViewById(R.id.tvAiTrend);
        tvAiRecommendation = view.findViewById(R.id.tvAiRecommendation);
        tvAiError = view.findViewById(R.id.tvAiError);
        btnGeneratePrediction = view.findViewById(R.id.btnGeneratePrediction);

        if (btnGeneratePrediction != null) {
            btnGeneratePrediction.setOnClickListener(v -> generateAiPrediction());
        }

        setupQuickActions();
        loadDashboardData();
    }

    private void setupQuickActions() {
        btnQuickAdd.setOnClickListener(v -> navigateToTab(R.id.nav_appliances));
        btnQuickCalc.setOnClickListener(v -> navigateToTab(R.id.nav_calculator));
        btnQuickReports.setOnClickListener(v -> navigateToTab(R.id.nav_reports));

        Button btnHomeEnergySavings = getView() != null ? getView().findViewById(R.id.btnHomeEnergySavings) : null;
        if (btnHomeEnergySavings != null) {
            btnHomeEnergySavings.setOnClickListener(v -> EnergySavingsManager.showEnergySavingsDialog(requireContext(), databaseHelper, preferencesManager));
        }
    }

    private void navigateToTab(int navItemId) {
        if (getActivity() != null) {
            BottomNavigationView bnv = getActivity().findViewById(R.id.bottomNavigationView);
            if (bnv != null) {
                bnv.setSelectedItemId(navItemId);
            }
        }
    }

    private void loadDashboardData() {
        tvUserName.setText(preferencesManager.getUserName());

        List<Appliance> applianceList = databaseHelper.getAllAppliances();
        float totalUnits = CalculatorUtils.calculateTotalMonthlyUnits(applianceList);
        float dailyAvg = totalUnits > 0 ? totalUnits / 30.0f : 0.0f;
        float tariffRate = preferencesManager.getTariffRate();
        float estimatedBill = CalculatorUtils.calculateTotalEstimatedBillFromPrefs(preferencesManager, totalUnits, null);

        // Hero Card
        tvEstimatedBill.setText(String.format(Locale.getDefault(), "Rs. %.0f", estimatedBill));
        String mode = preferencesManager.getTariffMode();
        if ("SLAB".equalsIgnoreCase(mode)) {
            tvBillSubtext.setText("Active Mode: Slab-Based Tariff (Slabs 1-5)");
        } else {
            tvBillSubtext.setText(String.format(Locale.getDefault(), "Active Mode: Flat Tariff (Rs. %.1f/unit)", tariffRate));
        }

        // Metric Cards
        tvTotalUnits.setText(String.format(Locale.getDefault(), "%.1f kWh", totalUnits));
        tvDailyAvg.setText(String.format(Locale.getDefault(), "%.1f kWh/day", dailyAvg));
        tvApplianceCount.setText(String.valueOf(applianceList.size()));

        // Highest Consumer
        Appliance highest = CalculatorUtils.getHighestConsumingAppliance(applianceList);
        if (highest != null) {
            tvHighestConsumer.setText(String.format(Locale.getDefault(), "%s (%.1f kWh)", highest.getName(), highest.getMonthlyUnits()));
        } else {
            tvHighestConsumer.setText("None");
        }

        // Insights & Baseline Comparison
        final float BASELINE_MONTHLY_KWH = 250.0f;
        if (applianceList.isEmpty()) {
            tvComparisonTag.setText("No active appliances found. Add your appliances to start tracking!");
            tvComparisonTag.setTextColor(getResources().getColor(R.color.text_secondary, null));
        } else {
            float diff = ((totalUnits - BASELINE_MONTHLY_KWH) / BASELINE_MONTHLY_KWH) * 100.0f;
            if (diff > 0) {
                tvComparisonTag.setText(String.format(Locale.getDefault(), "📈 Usage is %.1f%% higher than standard baseline (250 kWh)", Math.abs(diff)));
                tvComparisonTag.setTextColor(getResources().getColor(R.color.red_error, null));
            } else if (diff < 0) {
                tvComparisonTag.setText(String.format(Locale.getDefault(), "📉 Usage is %.1f%% lower than standard baseline (250 kWh)", Math.abs(diff)));
                tvComparisonTag.setTextColor(getResources().getColor(R.color.primary_green, null));
            } else {
                tvComparisonTag.setText("📊 Usage matches standard household baseline (250 kWh)");
                tvComparisonTag.setTextColor(getResources().getColor(R.color.primary_green, null));
            }
        }

        float fixedCharges = preferencesManager.getFixedCharges();
        tvTariffRate.setText(String.format(Locale.getDefault(), "Rs. %.1f / unit", tariffRate));
        tvFixedCharges.setText(String.format(Locale.getDefault(), "Rs. %.1f", fixedCharges));

        // Generate AI Prediction
        generateAiPrediction();

        // Recent Activity Section
        populateRecentActivity(applianceList);
    }

    private void generateAiPrediction() {
        if (getContext() == null || databaseHelper == null || preferencesManager == null) return;

        ElectricityPredictor.PredictionResult result = ElectricityPredictor.generatePrediction(requireContext(), databaseHelper, preferencesManager);

        if (result != null && result.isSuccess()) {
            if (layoutAiSuccess != null) layoutAiSuccess.setVisibility(View.VISIBLE);
            if (tvAiError != null) tvAiError.setVisibility(View.GONE);

            if (tvAiPrevConsumption != null) {
                tvAiPrevConsumption.setText(String.format(Locale.getDefault(), "%.1f kWh", result.getPreviousUnits()));
            }
            if (tvAiPredictedConsumption != null) {
                tvAiPredictedConsumption.setText(String.format(Locale.getDefault(), "%.1f kWh", result.getPredictedUnits()));
            }
            if (tvAiPredictedBill != null) {
                tvAiPredictedBill.setText(String.format(Locale.getDefault(), "Rs. %,.0f", result.getPredictedBill()));
            }
            if (tvAiTrend != null) {
                if (result.isIncrease()) {
                    tvAiTrend.setText(String.format(Locale.getDefault(), "📈 +%.1f%%", Math.abs(result.getPercentageChange())));
                    tvAiTrend.setTextColor(getResources().getColor(R.color.red_error, null));
                } else {
                    tvAiTrend.setText(String.format(Locale.getDefault(), "📉 -%.1f%%", Math.abs(result.getPercentageChange())));
                    tvAiTrend.setTextColor(getResources().getColor(R.color.primary_green, null));
                }
            }
            if (tvAiRecommendation != null) {
                tvAiRecommendation.setText(result.getRecommendation());
            }
        } else {
            if (layoutAiSuccess != null) layoutAiSuccess.setVisibility(View.GONE);
            if (tvAiError != null) {
                tvAiError.setVisibility(View.VISIBLE);
                String msg = (result != null && result.getStatusMessage() != null) ?
                        result.getStatusMessage() :
                        "Not enough historical consumption data to generate an AI prediction. Save more monthly consumption records to enable this feature.";
                tvAiError.setText(msg);
            }
        }
    }

    private void populateRecentActivity(List<Appliance> applianceList) {
        layoutRecentActivity.removeAllViews();
        if (applianceList.isEmpty()) {
            TextView emptyTv = new TextView(requireContext());
            emptyTv.setText("No recent activity. Click 'Add' above to register your household appliances.");
            emptyTv.setTextColor(getResources().getColor(R.color.text_secondary, null));
            emptyTv.setTextSize(14f);
            emptyTv.setPadding(0, 8, 0, 8);
            layoutRecentActivity.addView(emptyTv);
        } else {
            int count = Math.min(applianceList.size(), 3);
            for (int i = 0; i < count; i++) {
                Appliance app = applianceList.get(i);
                View itemRow = LayoutInflater.from(requireContext()).inflate(R.layout.item_report_breakdown, layoutRecentActivity, false);
                TextView tvName = itemRow.findViewById(R.id.tvReportAppName);
                TextView tvUnits = itemRow.findViewById(R.id.tvReportAppUnits);
                ProgressBar progressBar = itemRow.findViewById(R.id.progressReportAppliance);

                tvName.setText(app.getName() + " (" + app.getCategory() + ")");
                tvUnits.setText(String.format(Locale.getDefault(), "%.1f kWh/mo", app.getMonthlyUnits()));
                progressBar.setProgress(Math.min(100, Math.round((app.getMonthlyUnits() / 150.0f) * 100)));

                layoutRecentActivity.addView(itemRow);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume()");
        loadDashboardData();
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
