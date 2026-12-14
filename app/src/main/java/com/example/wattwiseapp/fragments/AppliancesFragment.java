package com.example.wattwiseapp.fragments;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class AppliancesFragment extends Fragment implements ApplianceAdapter.OnApplianceListener {

    private static final String TAG = "AppliancesFragment";
    private RecyclerView recyclerView;
    private ApplianceAdapter adapter;
    private DatabaseHelper databaseHelper;
    private List<Appliance> applianceList;
    private FloatingActionButton fabAdd;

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

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        loadAppliances();

        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddEditDialog(null);
            }
        });
    }

    private void loadAppliances() {
        applianceList = databaseHelper.getAllAppliances();
        if (adapter == null) {
            adapter = new ApplianceAdapter(requireContext(), applianceList, this);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.updateData(applianceList);
        }
    }

    private void showAddEditDialog(@Nullable Appliance applianceToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_appliance, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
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

        AlertDialog dialog = builder.create();

        if (applianceToEdit != null) {
            tvTitle.setText("Edit Appliance");
            etName.setText(applianceToEdit.getName());
            etWatts.setText(String.valueOf(applianceToEdit.getWatts()));
            etQuantity.setText(String.valueOf(applianceToEdit.getQuantity()));
            etHours.setText(String.valueOf(applianceToEdit.getHoursPerDay()));
            etDays.setText(String.valueOf(applianceToEdit.getDaysPerMonth()));

            // Select spinner category
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(applianceToEdit.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        } else {
            tvTitle.setText("Add Appliance");
            etQuantity.setText("1");
            etDays.setText("30");
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText() != null ? etName.getText().toString().trim() : "";
                String category = spinnerCategory.getSelectedItem().toString();
                String wattsStr = etWatts.getText() != null ? etWatts.getText().toString().trim() : "";
                String qtyStr = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
                String hoursStr = etHours.getText() != null ? etHours.getText().toString().trim() : "";
                String daysStr = etDays.getText() != null ? etDays.getText().toString().trim() : "";

                // Validation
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
                    if (watts < 0) {
                        etWatts.setError("Wattage cannot be negative");
                        etWatts.requestFocus();
                        return;
                    }
                } catch (NumberFormatException e) {
                    etWatts.setError("Invalid wattage");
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
                        etQuantity.setError("Quantity must be greater than zero");
                        etQuantity.requestFocus();
                        return;
                    }
                } catch (NumberFormatException e) {
                    etQuantity.setError("Invalid quantity");
                    etQuantity.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(hoursStr)) {
                    etHours.setError("Daily hours required");
                    etHours.requestFocus();
                    return;
                }

                float hours;
                try {
                    hours = Float.parseFloat(hoursStr);
                    if (hours < 0 || hours > 24) {
                        etHours.setError("Hours must be between 0 and 24");
                        etHours.requestFocus();
                        return;
                    }
                } catch (NumberFormatException e) {
                    etHours.setError("Invalid hours");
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
                    if (days <= 0 || days > 31) {
                        etDays.setError("Days must be between 1 and 31");
                        etDays.requestFocus();
                        return;
                    }
                } catch (NumberFormatException e) {
                    etDays.setError("Invalid days");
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
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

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
                .setMessage("Are you sure you want to delete " + appliance.getName() + "?")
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
