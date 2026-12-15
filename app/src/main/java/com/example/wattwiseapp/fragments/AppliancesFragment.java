package com.example.wattwiseapp.fragments;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wattwiseapp.R;
import com.example.wattwiseapp.adapters.ApplianceAdapter;
import com.example.wattwiseapp.database.DatabaseHelper;
import com.example.wattwiseapp.models.Appliance;
import com.example.wattwiseapp.utils.PreferencesManager;
import com.example.wattwiseapp.utils.PredefinedLibrary;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AppliancesFragment extends Fragment implements ApplianceAdapter.OnApplianceListener {

    private static final String TAG = "AppliancesFragment";
    private RecyclerView recyclerView;
    private ApplianceAdapter adapter;
    private DatabaseHelper databaseHelper;
    private PreferencesManager preferencesManager;
    private List<Appliance> allApplianceList = new ArrayList<>();
    private List<Appliance> filteredApplianceList = new ArrayList<>();
    private FloatingActionButton fabAdd;
    private TextInputEditText etSearch;
    private Spinner spinnerFilter;
    private LinearLayout layoutEmpty;
    private TextView tvEmptyMessage, tvSummary;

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
        return inflater.inflate(R.layout.fragment_appliances, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated()");

        recyclerView = view.findViewById(R.id.recyclerViewAppliances);
        fabAdd = view.findViewById(R.id.fabAddAppliance);
        etSearch = view.findViewById(R.id.etSearchAppliance);
        spinnerFilter = view.findViewById(R.id.spinnerCategoryFilter);
        layoutEmpty = view.findViewById(R.id.layoutEmptyAppliances);
        tvEmptyMessage = view.findViewById(R.id.tvEmptyMessage);
        tvSummary = view.findViewById(R.id.tvAppliancesSummary);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        setupFilterSpinner();
        setupSearchListener();

        loadAppliances();

        fabAdd.setOnClickListener(v -> showAddEditDialog(null));
    }

    private void setupFilterSpinner() {
        String[] categories = {"All Categories", "Lighting", "Cooling", "Kitchen", "Entertainment", "Other"};
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, categories);
        filterAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerFilter.setAdapter(filterAdapter);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterAppliances();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAppliances();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadAppliances() {
        allApplianceList = databaseHelper.getAllAppliances();
        filterAppliances();
    }

    private void filterAppliances() {
        String query = etSearch.getText() != null ? etSearch.getText().toString().trim().toLowerCase(Locale.getDefault()) : "";
        String selectedCategory = spinnerFilter.getSelectedItem() != null ? spinnerFilter.getSelectedItem().toString() : "All Categories";

        filteredApplianceList.clear();
        float filteredTotalUnits = 0;

        for (Appliance app : allApplianceList) {
            boolean matchesSearch = TextUtils.isEmpty(query) ||
                    app.getName().toLowerCase(Locale.getDefault()).contains(query) ||
                    app.getCategory().toLowerCase(Locale.getDefault()).contains(query);

            boolean matchesCategory = selectedCategory.equals("All Categories") ||
                    app.getCategory().equalsIgnoreCase(selectedCategory);

            if (matchesSearch && matchesCategory) {
                filteredApplianceList.add(app);
                filteredTotalUnits += app.getMonthlyUnits();
            }
        }

        float tariffRate = preferencesManager.getTariffRate();

        if (adapter == null) {
            adapter = new ApplianceAdapter(requireContext(), filteredApplianceList, tariffRate, this);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.updateData(filteredApplianceList, tariffRate);
        }

        // Empty State & Summary Handling
        if (filteredApplianceList.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            if (!TextUtils.isEmpty(query)) {
                tvEmptyMessage.setText(String.format("No appliances found matching '%s'", query));
            } else if (!selectedCategory.equals("All Categories")) {
                tvEmptyMessage.setText(String.format("No appliances found in '%s' category", selectedCategory));
            } else {
                tvEmptyMessage.setText("No appliances registered yet. Tap '+' to add your first appliance.");
            }
        } else {
            layoutEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }

        tvSummary.setText(String.format(Locale.getDefault(), "%d Appliances (%.1f kWh)", filteredApplianceList.size(), filteredTotalUnits));
    }

    private void showAddEditDialog(@Nullable Appliance applianceToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_appliance, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        LinearLayout layoutPresetContainer = dialogView.findViewById(R.id.layoutPresetContainer);
        Spinner spinnerPresetLibrary = dialogView.findViewById(R.id.spinnerPresetLibrary);
        TextInputEditText etName = dialogView.findViewById(R.id.etDialogName);
        Spinner spinnerCategory = dialogView.findViewById(R.id.spinnerCategory);
        TextInputEditText etWatts = dialogView.findViewById(R.id.etDialogWatts);
        TextInputEditText etQuantity = dialogView.findViewById(R.id.etDialogQuantity);
        TextInputEditText etHours = dialogView.findViewById(R.id.etDialogHours);
        TextInputEditText etDays = dialogView.findViewById(R.id.etDialogDays);
        Button btnSave = dialogView.findViewById(R.id.btnDialogSave);
        Button btnCancel = dialogView.findViewById(R.id.btnDialogCancel);

        // Populate Category Spinner
        String[] categories = {"Lighting", "Cooling", "Kitchen", "Entertainment", "Other"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, categories);
        spinnerAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerCategory.setAdapter(spinnerAdapter);

        // Populate Predefined Library Spinner
        List<PredefinedLibrary.PresetAppliance> presets = PredefinedLibrary.getPredefinedAppliances();
        ArrayAdapter<PredefinedLibrary.PresetAppliance> presetAdapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner, presets);
        presetAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerPresetLibrary.setAdapter(presetAdapter);

        AlertDialog dialog = builder.create();

        if (applianceToEdit != null) {
            tvTitle.setText("Edit Appliance");
            layoutPresetContainer.setVisibility(View.GONE);
            etName.setText(applianceToEdit.getName());
            etWatts.setText(String.valueOf(applianceToEdit.getWatts()));
            etQuantity.setText(String.valueOf(applianceToEdit.getQuantity()));
            etHours.setText(String.valueOf(applianceToEdit.getHoursPerDay()));
            etDays.setText(String.valueOf(applianceToEdit.getDaysPerMonth()));

            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equalsIgnoreCase(applianceToEdit.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        } else {
            tvTitle.setText("Add Appliance");
            layoutPresetContainer.setVisibility(View.VISIBLE);
            etQuantity.setText("1");
            etDays.setText("30");

            spinnerPresetLibrary.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    PredefinedLibrary.PresetAppliance selectedPreset = presets.get(position);
                    if (selectedPreset.getName().equals("Custom Appliance")) {
                        etName.setText("");
                        etWatts.setText("100");
                        for (int i = 0; i < categories.length; i++) {
                            if (categories[i].equalsIgnoreCase("Other")) {
                                spinnerCategory.setSelection(i);
                                break;
                            }
                        }
                    } else {
                        etName.setText(selectedPreset.getName());
                        etWatts.setText(String.valueOf((int) selectedPreset.getDefaultWatts()));
                        for (int i = 0; i < categories.length; i++) {
                            if (categories[i].equalsIgnoreCase(selectedPreset.getCategory())) {
                                spinnerCategory.setSelection(i);
                                break;
                            }
                        }
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
        }

        btnSave.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String category = spinnerCategory.getSelectedItem().toString();
            String wattsStr = etWatts.getText() != null ? etWatts.getText().toString().trim() : "";
            String qtyStr = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
            String hoursStr = etHours.getText() != null ? etHours.getText().toString().trim() : "";
            String daysStr = etDays.getText() != null ? etDays.getText().toString().trim() : "";

            // Strict Validation Rules
            if (TextUtils.isEmpty(name)) {
                etName.setError("Appliance name is required");
                etName.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(wattsStr)) {
                etWatts.setError("Wattage is required");
                etWatts.requestFocus();
                return;
            }

            float watts;
            try {
                watts = Float.parseFloat(wattsStr);
                if (watts <= 0) {
                    etWatts.setError("Wattage must be greater than 0");
                    etWatts.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etWatts.setError("Invalid wattage value");
                etWatts.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(qtyStr)) {
                etQuantity.setError("Quantity is required");
                etQuantity.requestFocus();
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(qtyStr);
                if (quantity <= 0) {
                    etQuantity.setError("Quantity must be at least 1");
                    etQuantity.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etQuantity.setError("Invalid quantity value");
                etQuantity.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(hoursStr)) {
                etHours.setError("Daily usage hours required");
                etHours.requestFocus();
                return;
            }

            float hours;
            try {
                hours = Float.parseFloat(hoursStr);
                if (hours <= 0 || hours > 24) {
                    etHours.setError("Hours must be between 0.1 and 24");
                    etHours.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etHours.setError("Invalid daily hours value");
                etHours.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(daysStr)) {
                etDays.setError("Days per month required");
                etDays.requestFocus();
                return;
            }

            int days;
            try {
                days = Integer.parseInt(daysStr);
                if (days < 1 || days > 31) {
                    etDays.setError("Days must be between 1 and 31");
                    etDays.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etDays.setError("Invalid monthly days value");
                etDays.requestFocus();
                return;
            }

            if (applianceToEdit == null) {
                Appliance newApp = new Appliance(name, category, watts, quantity, hours, days);
                databaseHelper.insertAppliance(newApp);
                Toast.makeText(requireContext(), "Appliance Added Successfully", Toast.LENGTH_SHORT).show();
            } else {
                applianceToEdit.setName(name);
                applianceToEdit.setCategory(category);
                applianceToEdit.setWatts(watts);
                applianceToEdit.setQuantity(quantity);
                applianceToEdit.setHoursPerDay(hours);
                applianceToEdit.setDaysPerMonth(days);
                databaseHelper.updateAppliance(applianceToEdit);
                Toast.makeText(requireContext(), "Appliance Updated Successfully", Toast.LENGTH_SHORT).show();
            }

            loadAppliances();
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();
    }

    @Override
    public void onEditClick(Appliance appliance) {
        showAddEditDialog(appliance);
    }

    @Override
    public void onDeleteClick(Appliance appliance) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Appliance")
                .setMessage("Are you sure you want to delete '" + appliance.getName() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    databaseHelper.deleteAppliance(appliance.getId());
                    loadAppliances();
                    Toast.makeText(requireContext(), "Appliance Deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume()");
        loadAppliances();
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
