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
    private TextView tvEstimatedBill, tvTotalUnits, tvRate, tvCharges;
    private Spinner spinnerTariff;
    private TextInputEditText etCustomTariff, etAdditionalCharges;
    private Button btnSaveCalculator;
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
        tvTotalUnits = view.findViewById(R.id.tvCalcTotalUnits);
        tvRate = view.findViewById(R.id.tvCalcRate);
        tvCharges = view.findViewById(R.id.tvCalcCharges);
        spinnerTariff = view.findViewById(R.id.spinnerTariff);
        etCustomTariff = view.findViewById(R.id.etCustomTariff);
        etAdditionalCharges = view.findViewById(R.id.etAdditionalCharges);
        btnSaveCalculator = view.findViewById(R.id.btnSaveCalculator);

        // Populate Tariff Spinner
        String[] tariffOptions = {"Select Tariff / Custom", "Rs. 25 per unit", "Rs. 35 per unit", "Rs. 45 per unit", "Rs. 55 per unit", "Custom Rate"};
        ArrayAdapter<String> tariffAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, tariffOptions);
        tariffAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerTariff.setAdapter(tariffAdapter);

        // Load saved values
        float currentRate = preferencesManager.getTariffRate();
        float currentCharges = preferencesManager.getAdditionalCharges();
        etAdditionalCharges.setText(String.valueOf(currentCharges));
        etCustomTariff.setText(String.valueOf(currentRate));

        // Match spinner selection
        if (currentRate == 25.0f) spinnerTariff.setSelection(1);
        else if (currentRate == 35.0f) spinnerTariff.setSelection(2);
        else if (currentRate == 45.0f) spinnerTariff.setSelection(3);
        else if (currentRate == 55.0f) spinnerTariff.setSelection(4);
        else {
            spinnerTariff.setSelection(5);
        }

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

        btnSaveCalculator.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String rateStr = etCustomTariff.getText() != null ? etCustomTariff.getText().toString().trim() : "";
                String chargesStr = etAdditionalCharges.getText() != null ? etAdditionalCharges.getText().toString().trim() : "";

                if (TextUtils.isEmpty(rateStr)) {
                    etCustomTariff.setError("Tariff rate is required");
                    etCustomTariff.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(chargesStr)) {
                    etAdditionalCharges.setError("Additional charges required");
                    etAdditionalCharges.requestFocus();
                    return;
                }

                float rate, charges;
                try {
                    rate = Float.parseFloat(rateStr);
                    if (rate < 0) {
                        etCustomTariff.setError("Rate cannot be negative");
                        return;
                    }
                } catch (NumberFormatException e) {
                    etCustomTariff.setError("Invalid rate");
                    return;
                }

                try {
                    charges = Float.parseFloat(chargesStr);
                    if (charges < 0) {
                        etAdditionalCharges.setError("Charges cannot be negative");
                        return;
                    }
                } catch (NumberFormatException e) {
                    etAdditionalCharges.setError("Invalid charges");
                    return;
                }

                preferencesManager.setTariffRate(rate);
                preferencesManager.setAdditionalCharges(charges);
                Toast.makeText(requireContext(), "Tariff Settings Saved!", Toast.LENGTH_SHORT).show();
                calculateAndDisplay();
            }
        });

        calculateAndDisplay();
    }

    private void calculateAndDisplay() {
        List<Appliance> applianceList = databaseHelper.getAllAppliances();
        float totalUnits = CalculatorUtils.calculateTotalMonthlyUnits(applianceList);
        float rate = preferencesManager.getTariffRate();
        float charges = preferencesManager.getAdditionalCharges();
        float estimatedBill = CalculatorUtils.calculateEstimatedBill(totalUnits, rate, charges);

        tvTotalUnits.setText(String.format(Locale.getDefault(), "%.1f kWh", totalUnits));
        tvRate.setText(String.format(Locale.getDefault(), "Rs. %.1f", rate));
        tvCharges.setText(String.format(Locale.getDefault(), "Rs. %.1f", charges));
        tvEstimatedBill.setText(String.format(Locale.getDefault(), "Rs. %.2f", estimatedBill));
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
