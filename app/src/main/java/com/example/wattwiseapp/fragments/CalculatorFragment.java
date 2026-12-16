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
import com.example.wattwiseapp.utils.CalculatorUtils;
import com.example.wattwiseapp.utils.PreferencesManager;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;
import java.util.Locale;

public class CalculatorFragment extends Fragment {

    private static final String TAG = "CalculatorFragment";
    private TextView tvEstimatedBill, tvDailyCost;
    private TextView tvTotalUnits, tvBaseCost, tvFixedChargesDisplay, tvAdditionalChargesDisplay, tvTaxChargesDisplay, tvFinalBill;
    private Spinner spinnerTariff;
    private TextInputEditText etCustomTariff, etFixedCharges, etAdditionalCharges, etTaxCharges;
    private Button btnSaveCalculator;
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

        spinnerTariff = view.findViewById(R.id.spinnerTariff);
        etCustomTariff = view.findViewById(R.id.etCustomTariff);
        etFixedCharges = view.findViewById(R.id.etFixedCharges);
        etAdditionalCharges = view.findViewById(R.id.etAdditionalCharges);
        etTaxCharges = view.findViewById(R.id.etTaxCharges);
        btnSaveCalculator = view.findViewById(R.id.btnSaveCalculator);

        tvTotalUnits = view.findViewById(R.id.tvCalcTotalUnits);
        tvBaseCost = view.findViewById(R.id.tvCalcBaseCost);
        tvFixedChargesDisplay = view.findViewById(R.id.tvCalcFixedCharges);
        tvAdditionalChargesDisplay = view.findViewById(R.id.tvCalcAdditionalCharges);
        tvTaxChargesDisplay = view.findViewById(R.id.tvCalcTaxCharges);
        tvFinalBill = view.findViewById(R.id.tvCalcFinalBill);

        layoutApplianceBreakdown = view.findViewById(R.id.layoutCalcApplianceBreakdown);

        // Populate Tariff Spinner Options
        String[] tariffOptions = {"Select Tariff / Custom", "Rs. 25 per unit", "Rs. 35 per unit", "Rs. 45 per unit", "Rs. 55 per unit", "Custom Rate"};
        ArrayAdapter<String> tariffAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, tariffOptions);
        tariffAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerTariff.setAdapter(tariffAdapter);

        // Load saved preference values
        float currentRate = preferencesManager.getTariffRate();
        float currentFixed = preferencesManager.getFixedCharges();
        float currentAdditional = preferencesManager.getAdditionalCharges();
        float currentTax = preferencesManager.getTaxCharges();

        etCustomTariff.setText(String.valueOf(currentRate));
        etFixedCharges.setText(String.valueOf(currentFixed));
        etAdditionalCharges.setText(String.valueOf(currentAdditional));
        etTaxCharges.setText(String.valueOf(currentTax));

        // Match spinner selection
        if (currentRate == 25.0f) spinnerTariff.setSelection(1);
        else if (currentRate == 35.0f) spinnerTariff.setSelection(2);
        else if (currentRate == 45.0f) spinnerTariff.setSelection(3);
        else if (currentRate == 55.0f) spinnerTariff.setSelection(4);
        else spinnerTariff.setSelection(5);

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

        btnSaveCalculator.setOnClickListener(v -> {
            String rateStr = etCustomTariff.getText() != null ? etCustomTariff.getText().toString().trim() : "";
            String fixedStr = etFixedCharges.getText() != null ? etFixedCharges.getText().toString().trim() : "";
            String additionalStr = etAdditionalCharges.getText() != null ? etAdditionalCharges.getText().toString().trim() : "";
            String taxStr = etTaxCharges.getText() != null ? etTaxCharges.getText().toString().trim() : "";

            if (TextUtils.isEmpty(rateStr)) {
                etCustomTariff.setError("Tariff rate is required");
                etCustomTariff.requestFocus();
                return;
            }

            float rate, fixed, additional, tax;
            try {
                rate = Float.parseFloat(rateStr);
                if (rate < 0) {
                    etCustomTariff.setError("Rate cannot be negative");
                    return;
                }
            } catch (NumberFormatException e) {
                etCustomTariff.setError("Invalid tariff rate");
                return;
            }

            try {
                fixed = TextUtils.isEmpty(fixedStr) ? 0.0f : Float.parseFloat(fixedStr);
                if (fixed < 0) {
                    etFixedCharges.setError("Fixed charges cannot be negative");
                    return;
                }
            } catch (NumberFormatException e) {
                etFixedCharges.setError("Invalid fixed charges");
                return;
            }

            try {
                additional = TextUtils.isEmpty(additionalStr) ? 0.0f : Float.parseFloat(additionalStr);
                if (additional < 0) {
                    etAdditionalCharges.setError("Additional charges cannot be negative");
                    return;
                }
            } catch (NumberFormatException e) {
                etAdditionalCharges.setError("Invalid additional charges");
                return;
            }

            try {
                tax = TextUtils.isEmpty(taxStr) ? 0.0f : Float.parseFloat(taxStr);
                if (tax < 0) {
                    etTaxCharges.setError("Taxes cannot be negative");
                    return;
                }
            } catch (NumberFormatException e) {
                etTaxCharges.setError("Invalid tax amount");
                return;
            }

            preferencesManager.setTariffRate(rate);
            preferencesManager.setFixedCharges(fixed);
            preferencesManager.setAdditionalCharges(additional);
            preferencesManager.setTaxCharges(tax);

            Toast.makeText(requireContext(), "Calculator & Tariff Settings Saved!", Toast.LENGTH_SHORT).show();
            calculateAndDisplay();
        });

        calculateAndDisplay();
    }

    private void calculateAndDisplay() {
        List<Appliance> applianceList = databaseHelper.getAllAppliances();
        float totalUnits = CalculatorUtils.calculateTotalMonthlyUnits(applianceList);
        float rate = preferencesManager.getTariffRate();
        float fixed = preferencesManager.getFixedCharges();
        float additional = preferencesManager.getAdditionalCharges();
        float tax = preferencesManager.getTaxCharges();

        float baseCost = CalculatorUtils.calculateBaseCost(totalUnits, rate);
        float finalEstimatedBill = CalculatorUtils.calculateTotalEstimatedBill(totalUnits, rate, fixed, additional, tax);
        float dailyCost = CalculatorUtils.calculateDailyCost(finalEstimatedBill);

        // Update Hero Views
        tvEstimatedBill.setText(String.format(Locale.getDefault(), "Rs. %.0f", finalEstimatedBill));
        tvDailyCost.setText(String.format(Locale.getDefault(), "Est. Daily Cost: Rs. %.2f / day", dailyCost));

        // Update Itemized Breakdown Views
        tvTotalUnits.setText(String.format(Locale.getDefault(), "%.1f kWh", totalUnits));
        tvBaseCost.setText(String.format(Locale.getDefault(), "Rs. %.2f", baseCost));
        tvFixedChargesDisplay.setText(String.format(Locale.getDefault(), "Rs. %.2f", fixed));
        tvAdditionalChargesDisplay.setText(String.format(Locale.getDefault(), "Rs. %.2f", additional));
        tvTaxChargesDisplay.setText(String.format(Locale.getDefault(), "Rs. %.2f", tax));
        tvFinalBill.setText(String.format(Locale.getDefault(), "Rs. %.2f", finalEstimatedBill));

        // Update Appliance-Wise Cost Breakdown List
        populateApplianceCostBreakdown(applianceList, rate, totalUnits);
    }

    private void populateApplianceCostBreakdown(List<Appliance> applianceList, float rate, float totalUnits) {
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
                float appCost = appUnits * rate;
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
