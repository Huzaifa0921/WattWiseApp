package com.example.wattwiseapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wattwiseapp.R;
import com.example.wattwiseapp.models.BillHistoryRecord;

import java.util.List;
import java.util.Locale;

public class BillHistoryAdapter extends RecyclerView.Adapter<BillHistoryAdapter.HistoryViewHolder> {

    private final Context context;
    private List<BillHistoryRecord> historyList;
    private final OnHistoryListener listener;

    public interface OnHistoryListener {
        void onViewDetails(BillHistoryRecord record);
        void onDelete(BillHistoryRecord record);
    }

    public BillHistoryAdapter(Context context, List<BillHistoryRecord> historyList, OnHistoryListener listener) {
        this.context = context;
        this.historyList = historyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_bill_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        BillHistoryRecord record = historyList.get(position);

        holder.tvDate.setText(record.getCalcDate());
        holder.tvPeriod.setText(String.format("Billing Period: %s", record.getBillingPeriod()));
        holder.tvModeBadge.setText(record.getTariffMode());
        holder.tvUnits.setText(String.format(Locale.getDefault(), "Units: %.1f kWh", record.getTotalUnits()));
        holder.tvBill.setText(String.format(Locale.getDefault(), "Rs. %.0f", record.getEstimatedBill()));
        holder.tvAppCount.setText(String.format(Locale.getDefault(), "%d Appliances Included", record.getApplianceCount()));

        holder.btnViewDetails.setOnClickListener(v -> {
            if (listener != null) listener.onViewDetails(record);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(record);
        });
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public void updateData(List<BillHistoryRecord> newList) {
        this.historyList = newList;
        notifyDataSetChanged();
    }

    public static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvPeriod, tvModeBadge, tvUnits, tvBill, tvAppCount;
        Button btnViewDetails;
        ImageButton btnDelete;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvHistDate);
            tvPeriod = itemView.findViewById(R.id.tvHistPeriod);
            tvModeBadge = itemView.findViewById(R.id.tvHistModeBadge);
            tvUnits = itemView.findViewById(R.id.tvHistUnits);
            tvBill = itemView.findViewById(R.id.tvHistBill);
            tvAppCount = itemView.findViewById(R.id.tvHistAppCount);
            btnViewDetails = itemView.findViewById(R.id.btnViewHistoryDetails);
            btnDelete = itemView.findViewById(R.id.btnDeleteHistory);
        }
    }
}
