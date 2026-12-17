package com.example.wattwiseapp.fragments;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.wattwiseapp.R;
import com.example.wattwiseapp.database.DatabaseHelper;
import com.example.wattwiseapp.models.Appliance;
import com.example.wattwiseapp.models.SlabBreakdownItem;
import com.example.wattwiseapp.models.TariffSlab;
import com.example.wattwiseapp.utils.BillHistoryManager;
import com.example.wattwiseapp.utils.CalculatorUtils;
import com.example.wattwiseapp.utils.PreferencesManager;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CalculatorFragment extends Fragment {

    private static final String TAG = "CalculatorFragment";
    private TextView tvEstimatedBill, tvDailyCost;
    private TextView tvTotalUnits, tvBaseCost, tvFixedChargesDisplay, tvAdditionalChargesDisplay, tvCustomChargesDisplay, tvTaxLabel, tvTaxChargesDisplay, tvFinalBill;
    private Spinner spinnerTariffMode, spinnerTariff;
    private LinearLayout layoutFlatTariffSettings, layoutSlabTariffSettings, layoutSlabListContainer, layoutSlabBreakdownContainer;
    private TextInputEditText etCustomTariff, etFixedCharges, etAdditionalCharges, etCustomCharges, etTaxPercentage;
    private Button btnAddSlab, btnResetSlabs, btnSaveCalculator;
    private LinearLayout layoutApplianceBreakdown;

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
        return inflater.inflate(R.layout.fragment_calculator, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated()");

        tvEstimatedBill = view.findViewById(R.id.tvCalcEstimatedBill);
        tvDailyCost = view.findViewById(R.id.tvCalcDailyCost);

        spinnerTariffMode = view.findViewById(R.id.spinnerTariffMode);
        layoutFlatTariffSettings = view.findViewById(R.id.layoutFlatTariffSettings);
        layoutSlabTariffSettings = view.findViewById(R.id.layoutSlabTariffSettings);
        spinnerTariff = view.findViewById(R.id.spinnerTariff);
        etCustomTariff = view.findViewById(R.id.etCustomTariff);

        layoutSlabListContainer = view.findViewById(R.id.layoutSlabListContainer);
        btnAddSlab = view.findViewById(R.id.btnAddSlab);
        btnResetSlabs = view.findViewById(R.id.btnResetSlabs);

        etFixedCharges = view.findViewById(R.id.etFixedCharges);
        etAdditionalCharges = view.findViewById(R.id.etAdditionalCharges);
        etCustomCharges = view.findViewById(R.id.etCustomCharges);
        etTaxPercentage = view.findViewById(R.id.etTaxPercentage);
        btnSaveCalculator = view.findViewById(R.id.btnSaveCalculator);

        Button btnArchiveBill = view.findViewById(R.id.btnArchiveBill);
        Button btnViewBillHistory = view.findViewById(R.id.btnViewBillHistory);

        btnArchiveBill.setOnClickListener(v -> {
            BillHistoryManager.archiveCurrentBill(requireContext(), databaseHelper, preferencesManager);
            Toast.makeText(requireContext(), "Current Bill Calculation Archived to History!", Toast.LENGTH_SHORT).show();
        });

        btnViewBillHistory.setOnClickListener(v -> {
            BillHistoryManager.showBillHistoryDialog(requireContext(), databaseHelper);
        });

        tvTotalUnits = view.findViewById(R.id.tvCalcTotalUnits);
        layoutSlabBreakdownContainer = view.findViewById(R.id.layoutSlabBreakdownContainer);
        tvBaseCost = view.findViewById(R.id.tvCalcBaseCost);
        tvFixedChargesDisplay = view.findViewById(R.id.tvCalcFixedCharges);
        tvAdditionalChargesDisplay = view.findViewById(R.id.tvCalcAdditionalCharges);
        tvCustomChargesDisplay = view.findViewById(R.id.tvCalcCustomCharges);
        tvTaxLabel = view.findViewById(R.id.tvCalcTaxLabel);
        tvTaxChargesDisplay = view.findViewById(R.id.tvCalcTaxCharges);
        tvFinalBill = view.findViewById(R.id.tvCalcFinalBill);

        layoutApplianceBreakdown = view.findViewById(R.id.layoutCalcApplianceBreakdown);

        setupModeSpinner();
        setupFlatTariffSpinner();
        loadSavedPreferences();

        btnAddSlab.setOnClickListener(v -> addNewSlabRow());
        btnResetSlabs.setOnClickListener(v -> resetDefaultSlabs());
        btnSaveCalculator.setOnClickListener(v -> saveAndCalculate());

        calculateAndDisplay();
    }

    private void setupModeSpinner() {
        String[] modes = {"Slab-Based Tariff Mode (Pakistan Standard)", "Custom Flat Rate Mode"};
        ArrayAdapter<String> modeAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, modes);
        modeAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerTariffMode.setAdapter(modeAdapter);

        spinnerTariffMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) { // SLAB
                    layoutSlabTariffSettings.setVisibility(View.VISIBLE);
                    layoutFlatTariffSettings.setVisibility(View.GONE);
                } else { // FLAT
                    layoutSlabTariffSettings.setVisibility(View.GONE);
                    layoutFlatTariffSettings.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupFlatTariffSpinner() {
        String[] tariffOptions = {"Select Tariff / Custom", "Rs. 25 per unit", "Rs. 35 per unit", "Rs. 45 per unit", "Rs. 55 per unit", "Custom Rate"};
        ArrayAdapter<String> tariffAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, tariffOptions);
        tariffAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerTariff.setAdapter(tariffAdapter);

        spinnerTariff.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 1 && position <= 4) {
                    float rate = 25.0f;
                    if (position == 2) rate = 35.0f;
                    else if (position == 3) rate = 45.0f;
                    else if (position == 4) rate = 55.0f;
                    etCustomTariff.setText(String.valueOf(rate));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadSavedPreferences() {
        String mode = preferencesManager.getTariffMode();
        if ("FLAT".equalsIgnoreCase(mode)) {
            spinnerTariffMode.setSelection(1);
        } else {
            spinnerTariffMode.setSelection(0);
        }

        float currentFlatRate = preferencesManager.getTariffRate();
        etCustomTariff.setText(String.valueOf(currentFlatRate));

        if (currentFlatRate == 25.0f) spinnerTariff.setSelection(1);
        else if (currentFlatRate == 35.0f) spinnerTariff.setSelection(2);
        else if (currentFlatRate == 45.0f) spinnerTariff.setSelection(3);
        else if (currentFlatRate == 55.0f) spinnerTariff.setSelection(4);
        else spinnerTariff.setSelection(5);

        etFixedCharges.setText(String.valueOf(preferencesManager.getFixedCharges()));
        etAdditionalCharges.setText(String.valueOf(preferencesManager.getAdditionalCharges()));
        etCustomCharges.setText(String.valueOf(preferencesManager.getCustomCharges()));
        etTaxPercentage.setText(String.valueOf(preferencesManager.getTaxPercentage()));

        renderSlabRows(preferencesManager.getSlabList());
    }

    private void renderSlabRows(List<TariffSlab> slabs) {
        layoutSlabListContainer.removeAllViews();
        if (slabs != null) {
            for (TariffSlab slab : slabs) {
                addSlabRowToContainer(slab.getFromUnit(), slab.isUnlimited() ? "MAX" : String.valueOf(slab.getToUnit()), slab.getRate());
            }
        }
    }

    private void addSlabRowToContainer(int fromUnit, String toUnitStr, float rate) {
        View row = LayoutInflater.from(requireContext()).inflate(R.layout.item_slab_edit_row, layoutSlabListContainer, false);
        TextInputEditText etFrom = row.findViewById(R.id.etSlabFrom);
        TextInputEditText etTo = row.findViewById(R.id.etSlabTo);
        TextInputEditText etRate = row.findViewById(R.id.etSlabRate);
        ImageButton btnRemove = row.findViewById(R.id.btnRemoveSlab);

        etFrom.setText(String.valueOf(fromUnit));
        etTo.setText(toUnitStr);
        etRate.setText(String.valueOf(rate));

        btnRemove.setOnClickListener(v -> layoutSlabListContainer.removeView(row));

        layoutSlabListContainer.addView(row);
    }

    private void addNewSlabRow() {
        int nextFrom = 1;
        int count = layoutSlabListContainer.getChildCount();
        if (count > 0) {
            View lastRow = layoutSlabListContainer.getChildAt(count - 1);
            TextInputEditText etTo = lastRow.findViewById(R.id.etSlabTo);
            String toStr = etTo.getText() != null ? etTo.getText().toString().trim() : "";
            try {
                if (!toStr.equalsIgnoreCase("MAX")) {
                    nextFrom = Integer.parseInt(toStr) + 1;
                } else {
                    nextFrom = 1000;
                }
            } catch (Exception ignored) {}
        }
        addSlabRowToContainer(nextFrom, "MAX", 40.0f);
    }

    private void resetDefaultSlabs() {
        preferencesManager.setSlabsData("1-100:18.0;101-200:24.0;201-300:32.0;301-700:42.0;701-MAX:50.0");
        renderSlabRows(preferencesManager.getSlabList());
        Toast.makeText(requireContext(), "Default Pakistan Standard Slabs Restored", Toast.LENGTH_SHORT).show();
    }

    private void saveAndCalculate() {
        boolean isSlabMode = spinnerTariffMode.getSelectedItemPosition() == 0;
        preferencesManager.setTariffMode(isSlabMode ? "SLAB" : "FLAT");

        // Save Additional Charges
        String fixedStr = etFixedCharges.getText() != null ? etFixedCharges.getText().toString().trim() : "";
        String addStr = etAdditionalCharges.getText() != null ? etAdditionalCharges.getText().toString().trim() : "";
        String customStr = etCustomCharges.getText() != null ? etCustomCharges.getText().toString().trim() : "";
        String taxStr = etTaxPercentage.getText() != null ? etTaxPercentage.getText().toString().trim() : "";

        float fixed = TextUtils.isEmpty(fixedStr) ? 0.0f : Float.parseFloat(fixedStr);
        float additional = TextUtils.isEmpty(addStr) ? 0.0f : Float.parseFloat(addStr);
        float custom = TextUtils.isEmpty(customStr) ? 0.0f : Float.parseFloat(customStr);
        float tax = TextUtils.isEmpty(taxStr) ? 0.0f : Float.parseFloat(taxStr);

        preferencesManager.setFixedCharges(fixed);
        preferencesManager.setAdditionalCharges(additional);
        preferencesManager.setCustomCharges(custom);
        preferencesManager.setTaxPercentage(tax);

        if (isSlabMode) {
            // Validate and Save Slabs
            List<TariffSlab> parsedSlabs = extractSlabsFromContainer();
            String errorMsg = CalculatorUtils.validateSlabs(parsedSlabs);
            if (errorMsg != null) {
                Toast.makeText(requireContext(), "Slab Validation Error: " + errorMsg, Toast.LENGTH_LONG).show();
                return;
            }
            preferencesManager.setSlabList(parsedSlabs);
        } else {
            // Save Flat Rate
            String flatRateStr = etCustomTariff.getText() != null ? etCustomTariff.getText().toString().trim() : "";
            if (TextUtils.isEmpty(flatRateStr)) {
                etCustomTariff.setError("Flat rate is required");
                etCustomTariff.requestFocus();
                return;
            }
            float flatRate = Float.parseFloat(flatRateStr);
            preferencesManager.setTariffRate(flatRate);
        }

        Toast.makeText(requireContext(), "Tariff Configuration Saved!", Toast.LENGTH_SHORT).show();
        calculateAndDisplay();
    }

    private List<TariffSlab> extractSlabsFromContainer() {
        List<TariffSlab> list = new ArrayList<>();
        int count = layoutSlabListContainer.getChildCount();
        for (int i = 0; i < count; i++) {
            View row = layoutSlabListContainer.getChildAt(i);
            TextInputEditText etFrom = row.findViewById(R.id.etSlabFrom);
            TextInputEditText etTo = row.findViewById(R.id.etSlabTo);
            TextInputEditText etRate = row.findViewById(R.id.etSlabRate);

            String fromStr = etFrom.getText() != null ? etFrom.getText().toString().trim() : "0";
            String toStr = etTo.getText() != null ? etTo.getText().toString().trim() : "MAX";
            String rateStr = etRate.getText() != null ? etRate.getText().toString().trim() : "0";

            int from = Integer.parseInt(TextUtils.isEmpty(fromStr) ? "1" : fromStr);
            int to = (toStr.equalsIgnoreCase("MAX") || TextUtils.isEmpty(toStr)) ? -1 : Integer.parseInt(toStr);
            float rate = Float.parseFloat(TextUtils.isEmpty(rateStr) ? "0" : rateStr);

            list.add(new TariffSlab(from, to, rate));
        }
        return list;
    }

    private void calculateAndDisplay() {
        List<Appliance> applianceList = databaseHelper.getAllAppliances();
        float totalUnits = CalculatorUtils.calculateTotalMonthlyUnits(applianceList);

        List<SlabBreakdownItem> slabBreakdown = new ArrayList<>();
        float finalBill = CalculatorUtils.calculateTotalEstimatedBillFromPrefs(preferencesManager, totalUnits, slabBreakdown);
        float baseEnergyCost = CalculatorUtils.calculateBaseCostFromPrefs(preferencesManager, totalUnits, null);
        float dailyCost = CalculatorUtils.calculateDailyCost(finalBill);

        float fixed = preferencesManager.getFixedCharges();
        float additional = preferencesManager.getAdditionalCharges();
        float custom = preferencesManager.getCustomCharges();
        float taxPercent = preferencesManager.getTaxPercentage();
        float subtotal = baseEnergyCost + fixed + additional + custom;
        float taxAmount = (taxPercent / 100.0f) * subtotal;

        // Hero Card Updates
        tvEstimatedBill.setText(String.format(Locale.getDefault(), "Rs. %.0f", finalBill));
        tvDailyCost.setText(String.format(Locale.getDefault(), "Est. Daily Cost: Rs. %.2f / day", dailyCost));

        // Itemized Breakdown Updates
        tvTotalUnits.setText(String.format(Locale.getDefault(), "%.1f kWh", totalUnits));
        tvBaseCost.setText(String.format(Locale.getDefault(), "Rs. %.2f", baseEnergyCost));
        tvFixedChargesDisplay.setText(String.format(Locale.getDefault(), "Rs. %.2f", fixed));
        tvAdditionalChargesDisplay.setText(String.format(Locale.getDefault(), "Rs. %.2f", additional));
        tvCustomChargesDisplay.setText(String.format(Locale.getDefault(), "Rs. %.2f", custom));
        tvTaxLabel.setText(String.format(Locale.getDefault(), "Sales Tax / GST (%.1f%%):", taxPercent));
        tvTaxChargesDisplay.setText(String.format(Locale.getDefault(), "Rs. %.2f", taxAmount));
        tvFinalBill.setText(String.format(Locale.getDefault(), "Rs. %.2f", finalBill));

        // Populate Slab-by-Slab Breakdown
        populateSlabBreakdownUI(slabBreakdown);

        // Populate Appliance-Wise Cost Breakdown
        float effectiveRate = totalUnits > 0 ? (baseEnergyCost / totalUnits) : preferencesManager.getTariffRate();
        populateApplianceCostBreakdown(applianceList, effectiveRate, totalUnits);
    }

    private void populateSlabBreakdownUI(List<SlabBreakdownItem> breakdown) {
        layoutSlabBreakdownContainer.removeAllViews();
        if (breakdown != null && !breakdown.isEmpty()) {
            for (SlabBreakdownItem item : breakdown) {
                TextView rowTv = new TextView(requireContext());
                rowTv.setText(String.format(Locale.getDefault(), "• %s: %d kWh × Rs. %.1f = Rs. %.2f",
                        item.getSlabLabel(), item.getUnitsInSlab(), item.getRate(), item.getCost()));
                rowTv.setTextColor(getResources().getColor(R.color.primary_green_dark, null));
                rowTv.setTextSize(13f);
                rowTv.setPadding(0, 4, 0, 4);
                layoutSlabBreakdownContainer.addView(rowTv);
            }
        }
    }

    private void populateApplianceCostBreakdown(List<Appliance> applianceList, float effectiveRate, float totalUnits) {
        layoutApplianceBreakdown.removeAllViews();
        if (applianceList == null || applianceList.isEmpty()) {
            TextView emptyTv = new TextView(requireContext());
            emptyTv.setText("No appliances registered yet. Add appliances to calculate cost breakdown.");
            emptyTv.setTextColor(getResources().getColor(R.color.text_secondary, null));
            emptyTv.setTextSize(14f);
            emptyTv.setPadding(0, 8, 0, 8);
            layoutApplianceBreakdown.addView(emptyTv);
        } else {
            for (Appliance app : applianceList) {
                View itemRow = LayoutInflater.from(requireContext()).inflate(R.layout.item_report_breakdown, layoutApplianceBreakdown, false);
                TextView tvName = itemRow.findViewById(R.id.tvReportAppName);
                TextView tvUnits = itemRow.findViewById(R.id.tvReportAppUnits);
                ProgressBar progressBar = itemRow.findViewById(R.id.progressReportAppliance);

                float appUnits = app.getMonthlyUnits();
                float appCost = appUnits * effectiveRate;
                float percentage = totalUnits > 0 ? (appUnits / totalUnits) * 100.0f : 0.0f;

                tvName.setText(app.getName() + " (" + app.getCategory() + ")");
                tvUnits.setText(String.format(Locale.getDefault(), "%.1f kWh | Rs. %.0f", appUnits, appCost));
                progressBar.setProgress(Math.round(percentage));

                layoutApplianceBreakdown.addView(itemRow);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume()");
        calculateAndDisplay();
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
