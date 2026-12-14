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

    private Context context;
    private List<Appliance> applianceList;
    private OnApplianceListener listener;

    public interface OnApplianceListener {
        void onEditClick(Appliance appliance);
        void onDeleteClick(Appliance appliance);
    }

    public ApplianceAdapter(Context context, List<Appliance> applianceList, OnApplianceListener listener) {
        this.context = context;
        this.applianceList = applianceList;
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
        holder.tvWattsQty.setText(String.format(Locale.getDefault(), "Watts: %.0fW | Qty: %d", appliance.getWatts(), appliance.getQuantity()));
        holder.tvUsage.setText(String.format(Locale.getDefault(), "%.1f hrs/day | %d days", appliance.getHoursPerDay(), appliance.getDaysPerMonth()));
        holder.tvMonthlyUnits.setText(String.format(Locale.getDefault(), "%.1f kWh / month", appliance.getMonthlyUnits()));

        holder.btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onEditClick(appliance);
                }
            }
        });

        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onDeleteClick(appliance);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return applianceList.size();
    }

    public void updateData(List<Appliance> newList) {
        this.applianceList = newList;
        notifyDataSetChanged();
    }

    public static class ApplianceViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCategory, tvWattsQty, tvUsage, tvMonthlyUnits;
        ImageButton btnEdit, btnDelete;

        public ApplianceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemAppName);
            tvCategory = itemView.findViewById(R.id.tvItemCategory);
            tvWattsQty = itemView.findViewById(R.id.tvItemWattsQty);
            tvUsage = itemView.findViewById(R.id.tvItemUsage);
            tvMonthlyUnits = itemView.findViewById(R.id.tvItemMonthlyUnits);
            btnEdit = itemView.findViewById(R.id.btnEditAppliance);
            btnDelete = itemView.findViewById(R.id.btnDeleteAppliance);
        }
    }
}
