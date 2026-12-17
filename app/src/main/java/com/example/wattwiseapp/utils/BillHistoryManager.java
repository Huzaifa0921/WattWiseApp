package com.example.wattwiseapp.utils;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wattwiseapp.R;
import com.example.wattwiseapp.adapters.BillHistoryAdapter;
import com.example.wattwiseapp.database.DatabaseHelper;
import com.example.wattwiseapp.models.Appliance;
import com.example.wattwiseapp.models.BillHistoryRecord;
import com.example.wattwiseapp.models.SlabBreakdownItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BillHistoryManager {

    public static long archiveCurrentBill(Context context, DatabaseHelper db, PreferencesManager prefs) {
        List<Appliance> appliances = db.getAllAppliances();
        float totalUnits = CalculatorUtils.calculateTotalMonthlyUnits(appliances);

        List<SlabBreakdownItem> slabBreakdown = new ArrayList<>();
        float finalBill = CalculatorUtils.calculateTotalEstimatedBillFromPrefs(prefs, totalUnits, slabBreakdown);
        float baseCost = CalculatorUtils.calculateBaseCostFromPrefs(prefs, totalUnits, null);

        SimpleDateFormat sdfDate = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault());
        SimpleDateFormat sdfPeriod = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        Date now = new Date();

        String calcDate = sdfDate.format(now);
        String billingPeriod = sdfPeriod.format(now);

        String tariffMode = prefs.getTariffMode();
        float tariffRate = prefs.getTariffRate();
        float fixed = prefs.getFixedCharges();
        float additional = prefs.getAdditionalCharges();
        float custom = prefs.getCustomCharges();
        float taxPercent = prefs.getTaxPercentage();
        float subtotal = baseCost + fixed + additional + custom;
        float taxAmount = (taxPercent / 100.0f) * subtotal;

        // Serialize appliance & tariff snapshot
        StringBuilder sb = new StringBuilder();
        sb.append("=== TARIFF & CHARGES SNAPSHOT ===\n");
        sb.append("Tariff Mode: ").append(tariffMode).append("\n");
        sb.append("Base Energy Cost: Rs. ").append(String.format(Locale.getDefault(), "%.2f", baseCost)).append("\n");
        sb.append("Fixed Monthly Charges: Rs. ").append(String.format(Locale.getDefault(), "%.2f", fixed)).append("\n");
        sb.append("Fuel Adjustments (FPA): Rs. ").append(String.format(Locale.getDefault(), "%.2f", additional)).append("\n");
        sb.append("Custom Duty / Fee: Rs. ").append(String.format(Locale.getDefault(), "%.2f", custom)).append("\n");
        sb.append("Sales Tax / GST (").append(taxPercent).append("%): Rs. ").append(String.format(Locale.getDefault(), "%.2f", taxAmount)).append("\n\n");

        if (!slabBreakdown.isEmpty()) {
            sb.append("=== ITEMISED SLAB BREAKDOWN ===\n");
            for (SlabBreakdownItem item : slabBreakdown) {
                sb.append("• ").append(item.getSlabLabel()).append(": ").append(item.getUnitsInSlab())
                        .append(" kWh × Rs. ").append(item.getRate()).append(" = Rs. ")
                        .append(String.format(Locale.getDefault(), "%.2f", item.getCost())).append("\n");
            }
            sb.append("\n");
        }

        sb.append("=== APPLIANCE SNAPSHOT AT TIME OF BILL ===\n");
        if (appliances.isEmpty()) {
            sb.append("No appliances registered at time of bill calculation.\n");
        } else {
            float effectiveRate = totalUnits > 0 ? (baseCost / totalUnits) : tariffRate;
            for (Appliance app : appliances) {
                float units = app.getMonthlyUnits();
                float cost = units * effectiveRate;
                sb.append("• ").append(app.getName()).append(" (").append(app.getCategory()).append("): ")
                        .append(String.format(Locale.getDefault(), "%.1f kWh", units))
                        .append(" | Est. Cost: Rs. ").append(String.format(Locale.getDefault(), "%.0f", cost)).append("\n");
            }
        }

        BillHistoryRecord record = new BillHistoryRecord(
                calcDate, billingPeriod, totalUnits, finalBill, tariffMode,
                tariffRate, fixed, additional, custom, taxAmount, appliances.size(), sb.toString()
        );

        return db.insertBillHistory(record);
    }

    public static void showBillHistoryDialog(Context context, DatabaseHelper db) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_bill_history_list, null);
        builder.setView(dialogView);

        RecyclerView recyclerView = dialogView.findViewById(R.id.recyclerViewBillHistory);
        LinearLayout layoutEmpty = dialogView.findViewById(R.id.layoutEmptyHistory);
        Button btnClose = dialogView.findViewById(R.id.btnCloseBillHistory);

        recyclerView.setLayoutManager(new LinearLayoutManager(context));

        AlertDialog dialog = builder.create();

        loadHistoryList(context, db, recyclerView, layoutEmpty, dialog);

        btnClose.setOnClickListener(v -> dialog.dismiss());

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();
    }

    private static void loadHistoryList(Context context, DatabaseHelper db, RecyclerView recyclerView, LinearLayout layoutEmpty, AlertDialog parentDialog) {
        List<BillHistoryRecord> history = db.getAllBillHistory();

        if (history.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            BillHistoryAdapter adapter = new BillHistoryAdapter(context, history, new BillHistoryAdapter.OnHistoryListener() {
                @Override
                public void onViewDetails(BillHistoryRecord record) {
                    showHistoryDetailsSnapshotDialog(context, record);
                }

                @Override
                public void onDelete(BillHistoryRecord record) {
                    new AlertDialog.Builder(context)
                            .setTitle("Delete History Entry")
                            .setMessage("Are you sure you want to delete this archived bill record (" + record.getCalcDate() + ")?")
                            .setPositiveButton("Delete", (d, which) -> {
                                db.deleteBillHistory(record.getId());
                                Toast.makeText(context, "History Entry Deleted", Toast.LENGTH_SHORT).show();
                                loadHistoryList(context, db, recyclerView, layoutEmpty, parentDialog);
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                }
            });
            recyclerView.setAdapter(adapter);
        }
    }

    public static void showHistoryDetailsSnapshotDialog(Context context, BillHistoryRecord record) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_bill_history_details, null);
        builder.setView(dialogView);

        TextView tvDate = dialogView.findViewById(R.id.tvDialogHistDate);
        TextView tvPeriod = dialogView.findViewById(R.id.tvDialogHistPeriod);
        TextView tvBill = dialogView.findViewById(R.id.tvDialogHistBill);
        TextView tvUnits = dialogView.findViewById(R.id.tvDialogHistUnits);
        TextView tvBreakdownText = dialogView.findViewById(R.id.tvDialogHistBreakdownText);
        Button btnClose = dialogView.findViewById(R.id.btnDialogHistClose);

        tvDate.setText(record.getCalcDate());
        tvPeriod.setText(String.format("Billing Period: %s", record.getBillingPeriod()));
        tvBill.setText(String.format(Locale.getDefault(), "Rs. %.0f", record.getEstimatedBill()));
        tvUnits.setText(String.format(Locale.getDefault(), "Total Units: %.1f kWh", record.getTotalUnits()));
        tvBreakdownText.setText(record.getSnapshotDetails());

        AlertDialog dialog = builder.create();

        btnClose.setOnClickListener(v -> dialog.dismiss());

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();
    }
}
