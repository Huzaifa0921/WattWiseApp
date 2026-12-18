package com.example.wattwiseapp.utils;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.wattwiseapp.R;
import com.example.wattwiseapp.database.DatabaseHelper;
import com.example.wattwiseapp.models.Appliance;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;
import java.util.Locale;

public class EnergySavingsManager {

    public static void showEnergySavingsDialog(Context context, DatabaseHelper db, PreferencesManager prefs) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_energy_savings, null);
        builder.setView(dialogView);

        TextView tvTopRecommendation = dialogView.findViewById(R.id.tvTopRecommendation);
        Spinner spinnerSavingsAppliance = dialogView.findViewById(R.id.spinnerSavingsAppliance);
        TextInputEditText etNewDailyHours = dialogView.findViewById(R.id.etNewDailyHours);

        TextView tvOrigUsage = dialogView.findViewById(R.id.tvSavingsOrigUsage);
        TextView tvNewUsage = dialogView.findViewById(R.id.tvSavingsNewUsage);
        TextView tvUnitsSaved = dialogView.findViewById(R.id.tvSavingsUnitsSaved);
        TextView tvMoneySaved = dialogView.findViewById(R.id.tvSavingsMoneySaved);

        Button btnClose = dialogView.findViewById(R.id.btnSavingsClose);

        List<Appliance> appliances = db.getAllAppliances();
        float tariffRate = prefs.getTariffRate();

        generateTopRecommendation(appliances, tariffRate, tvTopRecommendation);

        setupSavingsCalculator(context, appliances, tariffRate, spinnerSavingsAppliance, etNewDailyHours,
                tvOrigUsage, tvNewUsage, tvUnitsSaved, tvMoneySaved);

        AlertDialog dialog = builder.create();

        btnClose.setOnClickListener(v -> dialog.dismiss());

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();
    }

    private static void generateTopRecommendation(List<Appliance> appliances, float tariffRate, TextView tvTopRecommendation) {
        if (appliances == null || appliances.isEmpty()) {
            tvTopRecommendation.setText("No appliances registered yet. Add appliances to get personalized energy saving recommendations.");
            return;
        }

        Appliance highest = CalculatorUtils.getHighestConsumingAppliance(appliances);
        float totalUnits = CalculatorUtils.calculateTotalMonthlyUnits(appliances);

        if (highest != null && totalUnits > 0) {
            float highestMonthlyUnits = highest.getMonthlyUnits();
            float pct = (highestMonthlyUnits / totalUnits) * 100.0f;

            float oneHourDailyReductionKwh = (highest.getWatts() * highest.getQuantity() * 1.0f * highest.getDaysPerMonth()) / 1000.0f;
            float pkrSaved = oneHourDailyReductionKwh * tariffRate;

            String msg = String.format(Locale.getDefault(),
                    "Your %s is your highest consuming appliance, taking %.1f kWh (%.1f%% of total energy).\n\n💡 Recommendation: Reducing its daily usage by just 1 hour will save approximately %.1f kWh and Rs. %.0f on your monthly bill!",
                    highest.getName(), highestMonthlyUnits, pct, oneHourDailyReductionKwh, pkrSaved);

            tvTopRecommendation.setText(msg);
        }
    }

    private static void setupSavingsCalculator(Context context, List<Appliance> appliances, float tariffRate,
                                                Spinner spinnerAppliance, TextInputEditText etNewHours,
                                                TextView tvOrigUsage, TextView tvNewUsage,
                                                TextView tvUnitsSaved, TextView tvMoneySaved) {

        if (appliances == null || appliances.isEmpty()) {
            String[] emptyArr = {"No Appliances Available"};
            ArrayAdapter<String> emptyAdapter = new ArrayAdapter<>(context, R.layout.item_spinner, emptyArr);
            spinnerAppliance.setAdapter(emptyAdapter);
            return;
        }

        ArrayAdapter<Appliance> adapter = new ArrayAdapter<Appliance>(context, R.layout.item_spinner, appliances) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                if (v instanceof TextView) {
                    Appliance item = getItem(position);
                    if (item != null) {
                        ((TextView) v).setText(String.format(Locale.getDefault(), "%s (%.1f hrs/day)", item.getName(), item.getHoursPerDay()));
                    }
                }
                return v;
            }

            @Override
            public View getDropDownView(int position, View convertView, @NonNull ViewGroup parent) {
                View v = super.getDropDownView(position, convertView, parent);
                if (v instanceof TextView) {
                    Appliance item = getItem(position);
                    if (item != null) {
                        ((TextView) v).setText(String.format(Locale.getDefault(), "%s (%.1f hrs/day)", item.getName(), item.getHoursPerDay()));
                    }
                }
                return v;
            }
        };

        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerAppliance.setAdapter(adapter);

        spinnerAppliance.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Appliance app = appliances.get(position);
                float proposedHours = Math.max(0.0f, app.getHoursPerDay() - 1.0f);
                etNewHours.setText(String.valueOf(proposedHours));
                recalculateSavings(app, proposedHours, tariffRate, tvOrigUsage, tvNewUsage, tvUnitsSaved, tvMoneySaved);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        etNewHours.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int pos = spinnerAppliance.getSelectedItemPosition();
                if (pos >= 0 && pos < appliances.size()) {
                    Appliance app = appliances.get(pos);
                    String hStr = s != null ? s.toString().trim() : "";
                    float proposedHours = 0.0f;
                    try {
                        proposedHours = Float.parseFloat(hStr);
                    } catch (Exception ignored) {}
                    recalculateSavings(app, proposedHours, tariffRate, tvOrigUsage, tvNewUsage, tvUnitsSaved, tvMoneySaved);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private static void recalculateSavings(Appliance app, float proposedHours, float tariffRate,
                                           TextView tvOrigUsage, TextView tvNewUsage,
                                           TextView tvUnitsSaved, TextView tvMoneySaved) {

        float origHours = app.getHoursPerDay();
        float origMonthlyKwh = app.getMonthlyUnits();

        float newDailyUnits = (app.getWatts() * app.getQuantity() * proposedHours) / 1000.0f;
        float newMonthlyKwh = newDailyUnits * app.getDaysPerMonth();

        float kwhSaved = Math.max(0.0f, origMonthlyKwh - newMonthlyKwh);
        float pkrSaved = kwhSaved * tariffRate;

        tvOrigUsage.setText(String.format(Locale.getDefault(), "%.1f hrs (%.1f kWh)", origHours, origMonthlyKwh));
        tvNewUsage.setText(String.format(Locale.getDefault(), "%.1f hrs (%.1f kWh)", proposedHours, newMonthlyKwh));
        tvUnitsSaved.setText(String.format(Locale.getDefault(), "%.1f kWh / mo", kwhSaved));
        tvMoneySaved.setText(String.format(Locale.getDefault(), "Rs. %.0f / month", pkrSaved));
    }
}
