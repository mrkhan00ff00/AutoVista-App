package com.automarket.app.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.activities.VehicleDetailActivity;
import com.automarket.app.models.Vehicle;
import com.automarket.app.utils.FormatUtils;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class AdminListingAdapter extends RecyclerView.Adapter<AdminListingAdapter.ListingViewHolder> {

    public interface OnApprovalActionListener {
        void onApprove(Vehicle vehicle);
        void onReject(Vehicle vehicle);
    }

    private final Context context;
    private final List<Vehicle> vehicles;
    private final OnApprovalActionListener listener;

    public AdminListingAdapter(Context context, List<Vehicle> vehicles, OnApprovalActionListener listener) {
        this.context = context;
        this.vehicles = vehicles;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ListingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_listing, parent, false);
        return new ListingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ListingViewHolder holder, int position) {
        Vehicle v = vehicles.get(position);
        holder.tvTitle.setText(v.getTitle() + " (" + v.getYear() + ")");
        holder.tvMeta.setText(FormatUtils.formatPkr(v.getPricePkr()) + " • " + v.getCity() + " • " + v.getSellerName());
        FormatUtils.styleStatusBadge(context, holder.tvStatus, v.getApprovalStatus());
        FormatUtils.loadVehicleImage(context, holder.ivCar, v.getImageUri(), v.getImageResName());

        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, VehicleDetailActivity.class);
            intent.putExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, v.getId());
            context.startActivity(intent);
        });

        holder.btnApprove.setOnClickListener(view -> listener.onApprove(v));
        holder.btnReject.setOnClickListener(view -> listener.onReject(v));
    }

    @Override
    public int getItemCount() {
        return vehicles.size();
    }

    static class ListingViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivCar;
        final TextView tvTitle;
        final TextView tvMeta;
        final TextView tvStatus;
        final MaterialButton btnApprove;
        final MaterialButton btnReject;

        ListingViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCar = itemView.findViewById(R.id.ivAdminListingCar);
            tvTitle = itemView.findViewById(R.id.tvAdminListingTitle);
            tvMeta = itemView.findViewById(R.id.tvAdminListingMeta);
            tvStatus = itemView.findViewById(R.id.tvAdminListingStatus);
            btnApprove = itemView.findViewById(R.id.btnAdminApprove);
            btnReject = itemView.findViewById(R.id.btnAdminReject);
        }
    }
}
