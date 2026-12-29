package com.automarket.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;

import java.util.List;

public class BrandChipAdapter extends RecyclerView.Adapter<BrandChipAdapter.ChipViewHolder> {

    public interface OnBrandClickListener {
        void onBrandSelected(String brand);
    }

    private final Context context;
    private final List<String> brands;
    private final OnBrandClickListener listener;
    private int selectedPosition = 0;

    public BrandChipAdapter(Context context, List<String> brands, OnBrandClickListener listener) {
        this.context = context;
        this.brands = brands;
        this.listener = listener;
    }

    public void setSelectedBrand(String brand) {
        for (int i = 0; i < brands.size(); i++) {
            if (brands.get(i).equalsIgnoreCase(brand)) {
                selectedPosition = i;
                notifyDataSetChanged();
                return;
            }
        }
        selectedPosition = 0;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_brand_chip, parent, false);
        return new ChipViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChipViewHolder holder, int position) {
        String brand = brands.get(position);
        holder.tvChip.setText(brand);

        boolean selected = position == selectedPosition;
        holder.tvChip.setBackgroundResource(selected ? R.drawable.bg_navy_card : R.drawable.bg_input_rounded);
        holder.tvChip.setTextColor(ContextCompat.getColor(context,
                selected ? R.color.gold_accent : R.color.text_primary));

        holder.tvChip.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                selectedPosition = pos;
                notifyDataSetChanged();
                listener.onBrandSelected(brands.get(pos));
            }
        });
    }

    @Override
    public int getItemCount() {
        return brands.size();
    }

    static class ChipViewHolder extends RecyclerView.ViewHolder {
        final TextView tvChip;

        ChipViewHolder(@NonNull View itemView) {
            super(itemView);
            tvChip = itemView.findViewById(R.id.tvBrandChip);
        }
    }
}
