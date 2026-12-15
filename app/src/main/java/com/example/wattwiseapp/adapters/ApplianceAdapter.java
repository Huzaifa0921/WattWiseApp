package com.example.wattwiseapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wattwiseapp.R;
import com.example.wattwiseapp.models.Appliance;

import java.util.List;
import java.util.Locale;

public class ApplianceAdapter extends RecyclerView.Adapter<ApplianceAdapter.ApplianceViewHolder> {

    private final Context context;
    private List<Appliance> applianceList;
    private float tariffRate;
    private final OnApplianceListener listener;

    public interface OnApplianceListener {
        void onEditClick(Appliance appliance);
        void onDeleteClick(Appliance appliance);
    }

    public ApplianceAdapter(Context context, List<Appliance> applianceList, float tariffRate, OnApplianceListener listener) {
        this.context = context;
        this.applianceList = applianceList;
        this.tariffRate = tariffRate;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ApplianceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_appliance, parent, false);
        return new ApplianceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ApplianceViewHolder holder, int position) {
        Appliance appliance = applianceList.get(position);
        holder.tvName.setText(appliance.getName());
        holder.tvCategory.setText(appliance.getCategory());
        holder.tvWattsQty.setText(String.format(Locale.getDefault(), "Power: %.0f W | Qty: %d", appliance.getWatts(), appliance.getQuantity()));
        holder.tvUsage.setText(String.format(Locale.getDefault(), "%.1f hrs/day | %d days/mo", appliance.getHoursPerDay(), appliance.getDaysPerMonth()));
        holder.tvMonthlyUnits.setText(String.format(Locale.getDefault(), "%.1f kWh / month", appliance.getMonthlyUnits()));

        float estCost = appliance.getMonthlyUnits() * tariffRate;
        holder.tvEstimatedCost.setText(String.format(Locale.getDefault(), "Est. Cost: Rs. %.0f", estCost));

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(appliance);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(appliance);
            }
        });
    }

    @Override
    public int getItemCount() {
        return applianceList.size();
    }

    public void updateData(List<Appliance> newList, float newTariffRate) {
        this.applianceList = newList;
        this.tariffRate = newTariffRate;
        notifyDataSetChanged();
    }

    public static class ApplianceViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCategory, tvWattsQty, tvUsage, tvMonthlyUnits, tvEstimatedCost;
        ImageButton btnEdit, btnDelete;

        public ApplianceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemAppName);
            tvCategory = itemView.findViewById(R.id.tvItemCategory);
            tvWattsQty = itemView.findViewById(R.id.tvItemWattsQty);
            tvUsage = itemView.findViewById(R.id.tvItemUsage);
            tvMonthlyUnits = itemView.findViewById(R.id.tvItemMonthlyUnits);
            tvEstimatedCost = itemView.findViewById(R.id.tvItemEstimatedCost);
            btnEdit = itemView.findViewById(R.id.btnEditAppliance);
            btnDelete = itemView.findViewById(R.id.btnDeleteAppliance);
        }
    }
}
