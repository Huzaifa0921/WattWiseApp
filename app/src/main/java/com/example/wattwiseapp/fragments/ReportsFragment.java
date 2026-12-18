package com.example.wattwiseapp.fragments;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.wattwiseapp.R;
import com.example.wattwiseapp.database.DatabaseHelper;
import com.example.wattwiseapp.models.Appliance;
import com.example.wattwiseapp.utils.BillHistoryManager;
import com.example.wattwiseapp.utils.CalculatorUtils;
import com.example.wattwiseapp.utils.PdfReportGenerator;
import com.example.wattwiseapp.utils.PreferencesManager;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class ReportsFragment extends Fragment {

    private static final String TAG = "ReportsFragment";
    private TextView tvReportOverviewTitle, tvReportUnitsLabel, tvReportTotalUnits, tvReportBillLabel, tvReportEstimatedBill;
    private TextView tvReportHighestConsumer, tvReportLowestConsumer, tvReportComparisonInsight, tvChartTitle;
    private Button btnFilterWeekly, btnFilterMonthly, btnFilterYearly;
    private LinearLayout layoutVisualConsumptionChart, layoutCategoryBreakdown, layoutApplianceBreakdown;

    private DatabaseHelper databaseHelper;
    private PreferencesManager preferencesManager;
    private String activeFilterMode = "MONTHLY"; // "WEEKLY", "MONTHLY", "YEARLY"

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

        tvReportOverviewTitle = view.findViewById(R.id.tvReportOverviewTitle);
        tvReportUnitsLabel = view.findViewById(R.id.tvReportUnitsLabel);
        tvReportTotalUnits = view.findViewById(R.id.tvReportTotalUnits);
        tvReportBillLabel = view.findViewById(R.id.tvReportBillLabel);
        tvReportEstimatedBill = view.findViewById(R.id.tvReportEstimatedBill);
        tvReportHighestConsumer = view.findViewById(R.id.tvReportHighestConsumer);
        tvReportLowestConsumer = view.findViewById(R.id.tvReportLowestConsumer);
        tvReportComparisonInsight = view.findViewById(R.id.tvReportComparisonInsight);
        tvChartTitle = view.findViewById(R.id.tvChartTitle);

        btnFilterWeekly = view.findViewById(R.id.btnFilterWeekly);
        btnFilterMonthly = view.findViewById(R.id.btnFilterMonthly);
        btnFilterYearly = view.findViewById(R.id.btnFilterYearly);

        Button btnExportPdfReport = view.findViewById(R.id.btnExportPdfReport);
        if (btnExportPdfReport != null) {
            btnExportPdfReport.setOnClickListener(v -> {
                File pdfFile = PdfReportGenerator.generatePdfReport(requireContext(), databaseHelper, preferencesManager);
                if (pdfFile != null && pdfFile.exists()) {
                    Toast.makeText(requireContext(), "PDF Generated: " + pdfFile.getName(), Toast.LENGTH_SHORT).show();
                    PdfReportGenerator.sharePdfReport(requireContext(), pdfFile);
                } else {
                    Toast.makeText(requireContext(), "Failed to generate PDF report", Toast.LENGTH_SHORT).show();
                }
            });
        }

        Button btnReportBillHistory = view.findViewById(R.id.btnReportBillHistory);
        if (btnReportBillHistory != null) {
            btnReportBillHistory.setOnClickListener(v -> BillHistoryManager.showBillHistoryDialog(requireContext(), databaseHelper));
        }

        layoutVisualConsumptionChart = view.findViewById(R.id.layoutVisualConsumptionChart);
        layoutCategoryBreakdown = view.findViewById(R.id.layoutCategoryBreakdown);
        layoutApplianceBreakdown = view.findViewById(R.id.layoutApplianceBreakdown);

        setupFilterListeners();
        loadReportsData();
    }

    private void setupFilterListeners() {
        btnFilterWeekly.setOnClickListener(v -> {
            activeFilterMode = "WEEKLY";
            updateFilterButtonsUI();
            loadReportsData();
        });

        btnFilterMonthly.setOnClickListener(v -> {
            activeFilterMode = "MONTHLY";
            updateFilterButtonsUI();
            loadReportsData();
        });

        btnFilterYearly.setOnClickListener(v -> {
            activeFilterMode = "YEARLY";
            updateFilterButtonsUI();
            loadReportsData();
        });
    }

    private void updateFilterButtonsUI() {
        int primaryGreen = ContextCompat.getColor(requireContext(), R.color.primary_green);
        int white = ContextCompat.getColor(requireContext(), R.color.white);

        btnFilterWeekly.setBackgroundTintList(ColorStateList.valueOf("WEEKLY".equals(activeFilterMode) ? primaryGreen : ContextCompat.getColor(requireContext(), android.R.color.transparent)));
        btnFilterWeekly.setTextColor("WEEKLY".equals(activeFilterMode) ? white : primaryGreen);

        btnFilterMonthly.setBackgroundTintList(ColorStateList.valueOf("MONTHLY".equals(activeFilterMode) ? primaryGreen : ContextCompat.getColor(requireContext(), android.R.color.transparent)));
        btnFilterMonthly.setTextColor("MONTHLY".equals(activeFilterMode) ? white : primaryGreen);

        btnFilterYearly.setBackgroundTintList(ColorStateList.valueOf("YEARLY".equals(activeFilterMode) ? primaryGreen : ContextCompat.getColor(requireContext(), android.R.color.transparent)));
        btnFilterYearly.setTextColor("YEARLY".equals(activeFilterMode) ? white : primaryGreen);
    }

    private void loadReportsData() {
        List<Appliance> applianceList = databaseHelper.getAllAppliances();
        float monthlyUnits = CalculatorUtils.calculateTotalMonthlyUnits(applianceList);
        float monthlyEstimatedBill = CalculatorUtils.calculateTotalEstimatedBillFromPrefs(preferencesManager, monthlyUnits, null);

        // Calculate Time Multiplier Scale
        float scale = 1.0f;
        String periodLabel = "Monthly";
        if ("WEEKLY".equals(activeFilterMode)) {
            scale = 7.0f / 30.0f;
            periodLabel = "Weekly";
        } else if ("YEARLY".equals(activeFilterMode)) {
            scale = 12.0f;
            periodLabel = "Yearly";
        }

        float periodUnits = monthlyUnits * scale;
        float periodBill = monthlyEstimatedBill * scale;

        // Overview Header & Titles
        tvReportOverviewTitle.setText(String.format("%s Consumption Overview", periodLabel));
        tvReportUnitsLabel.setText(String.format("Total %s Units:", periodLabel));
        tvReportBillLabel.setText(String.format("Estimated %s Bill:", periodLabel));

        tvReportTotalUnits.setText(String.format(Locale.getDefault(), "%.1f kWh", periodUnits));
        tvReportEstimatedBill.setText(String.format(Locale.getDefault(), "Rs. %.0f", periodBill));

        // Highest & Lowest Consumers
        Appliance highest = CalculatorUtils.getHighestConsumingAppliance(applianceList);
        if (highest != null) {
            tvReportHighestConsumer.setText(String.format(Locale.getDefault(), "%s (%.1f kWh)", highest.getName(), highest.getMonthlyUnits() * scale));
        } else {
            tvReportHighestConsumer.setText("None");
        }

        Appliance lowest = CalculatorUtils.getLowestConsumingAppliance(applianceList);
        if (lowest != null) {
            tvReportLowestConsumer.setText(String.format(Locale.getDefault(), "%s (%.1f kWh)", lowest.getName(), lowest.getMonthlyUnits() * scale));
        } else {
            tvReportLowestConsumer.setText("None");
        }

        // Period Insights
        float baseMonthlyLimit = 250.0f;
        float periodLimit = baseMonthlyLimit * scale;
        if (applianceList.isEmpty()) {
            tvReportComparisonInsight.setText("No active appliances found. Add your appliances to view analytics.");
            tvReportComparisonInsight.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        } else {
            float diff = ((periodUnits - periodLimit) / periodLimit) * 100.0f;
            if (diff > 0) {
                tvReportComparisonInsight.setText(String.format(Locale.getDefault(), "📈 Usage is %.1f%% higher than standard %s baseline", Math.abs(diff), periodLabel.toLowerCase()));
                tvReportComparisonInsight.setTextColor(ContextCompat.getColor(requireContext(), R.color.red_error));
            } else {
                tvReportComparisonInsight.setText(String.format(Locale.getDefault(), "📉 Usage is %.1f%% lower than standard %s baseline", Math.abs(diff), periodLabel.toLowerCase()));
                tvReportComparisonInsight.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_green));
            }
        }

        // Render Visual Distribution Bar Chart
        tvChartTitle.setText(String.format("%s Energy Distribution Chart", periodLabel));
        renderVisualConsumptionChart(applianceList, periodUnits, scale);

        // Render Category-Wise Energy Distribution
        renderCategoryBreakdown(applianceList, periodUnits, scale);

        // Render Appliance-Wise Cost & Energy Breakdown
        renderApplianceBreakdown(applianceList, periodUnits, scale);
    }

    private void renderVisualConsumptionChart(List<Appliance> applianceList, float periodUnits, float scale) {
        layoutVisualConsumptionChart.removeAllViews();
        if (applianceList == null || applianceList.isEmpty()) {
            TextView emptyTv = new TextView(requireContext());
            emptyTv.setText("No consumption data available for chart visual.");
            emptyTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            emptyTv.setPadding(0, 8, 0, 8);
            layoutVisualConsumptionChart.addView(emptyTv);
        } else {
            int count = Math.min(applianceList.size(), 5);
            for (int i = 0; i < count; i++) {
                Appliance app = applianceList.get(i);
                View itemRow = LayoutInflater.from(requireContext()).inflate(R.layout.item_report_breakdown, layoutVisualConsumptionChart, false);
                TextView tvName = itemRow.findViewById(R.id.tvReportAppName);
                TextView tvUnits = itemRow.findViewById(R.id.tvReportAppUnits);
                ProgressBar progressBar = itemRow.findViewById(R.id.progressReportAppliance);

                float appPeriodUnits = app.getMonthlyUnits() * scale;
                float percentage = periodUnits > 0 ? (appPeriodUnits / periodUnits) * 100.0f : 0.0f;

                tvName.setText(app.getName());
                tvUnits.setText(String.format(Locale.getDefault(), "%.1f kWh (%.1f%%)", appPeriodUnits, percentage));
                progressBar.setProgress(Math.round(percentage));

                layoutVisualConsumptionChart.addView(itemRow);
            }
        }
    }

    private void renderCategoryBreakdown(List<Appliance> applianceList, float periodUnits, float scale) {
        layoutCategoryBreakdown.removeAllViews();
        if (applianceList == null || applianceList.isEmpty()) {
            TextView emptyTv = new TextView(requireContext());
            emptyTv.setText("No category data available.");
            emptyTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            emptyTv.setPadding(0, 8, 0, 8);
            layoutCategoryBreakdown.addView(emptyTv);
        } else {
            HashMap<String, Float> categoryMap = new HashMap<>();
            for (Appliance app : applianceList) {
                String cat = app.getCategory();
                float units = app.getMonthlyUnits() * scale;
                Float current = categoryMap.get(cat);
                categoryMap.put(cat, (current != null ? current : 0.0f) + units);
            }

            for (String cat : categoryMap.keySet()) {
                Float catUnitsObj = categoryMap.get(cat);
                float catUnits = catUnitsObj != null ? catUnitsObj : 0.0f;
                float percentage = periodUnits > 0 ? (catUnits / periodUnits) * 100.0f : 0.0f;

                View itemRow = LayoutInflater.from(requireContext()).inflate(R.layout.item_report_breakdown, layoutCategoryBreakdown, false);
                TextView tvName = itemRow.findViewById(R.id.tvReportAppName);
                TextView tvUnits = itemRow.findViewById(R.id.tvReportAppUnits);
                ProgressBar progressBar = itemRow.findViewById(R.id.progressReportAppliance);

                tvName.setText(cat);
                tvUnits.setText(String.format(Locale.getDefault(), "%.1f kWh (%.1f%%)", catUnits, percentage));
                progressBar.setProgress(Math.round(percentage));

                layoutCategoryBreakdown.addView(itemRow);
            }
        }
    }

    private void renderApplianceBreakdown(List<Appliance> applianceList, float periodUnits, float scale) {
        layoutApplianceBreakdown.removeAllViews();
        if (applianceList == null || applianceList.isEmpty()) {
            TextView emptyTv = new TextView(requireContext());
            emptyTv.setText("No appliances added yet. Add appliances to generate reports.");
            emptyTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            emptyTv.setPadding(0, 8, 0, 8);
            layoutApplianceBreakdown.addView(emptyTv);
        } else {
            float effectiveRate = preferencesManager.getTariffRate();
            for (Appliance app : applianceList) {
                View itemRow = LayoutInflater.from(requireContext()).inflate(R.layout.item_report_breakdown, layoutApplianceBreakdown, false);
                TextView tvName = itemRow.findViewById(R.id.tvReportAppName);
                TextView tvUnits = itemRow.findViewById(R.id.tvReportAppUnits);
                ProgressBar progressBar = itemRow.findViewById(R.id.progressReportAppliance);

                float appPeriodUnits = app.getMonthlyUnits() * scale;
                float appCost = appPeriodUnits * effectiveRate;
                float percentage = periodUnits > 0 ? (appPeriodUnits / periodUnits) * 100.0f : 0.0f;

                tvName.setText(String.format("%s (%s)", app.getName(), app.getCategory()));
                tvUnits.setText(String.format(Locale.getDefault(), "%.1f kWh | Rs. %.0f", appPeriodUnits, appCost));
                progressBar.setProgress(Math.round(percentage));

                layoutApplianceBreakdown.addView(itemRow);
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
