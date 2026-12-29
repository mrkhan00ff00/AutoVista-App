package com.automarket.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.models.VehicleReport;
import com.automarket.app.utils.FormatUtils;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class AdminReportAdapter extends RecyclerView.Adapter<AdminReportAdapter.ReportViewHolder> {

    public interface OnReportActionListener {
        void onResolve(VehicleReport report);
        void onDismiss(VehicleReport report);
    }

    private final Context context;
    private final List<VehicleReport> reports;
    private final OnReportActionListener listener;

    public AdminReportAdapter(Context context, List<VehicleReport> reports, OnReportActionListener listener) {
        this.context = context;
        this.reports = reports;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_report, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        VehicleReport rep = reports.get(position);
        holder.tvTitle.setText(rep.getVehicleTitle());
        FormatUtils.styleStatusBadge(context, holder.tvStatus, rep.getStatus());
        holder.tvReason.setText("Reason: " + rep.getReason());
        holder.tvDetails.setText("Reported by " + rep.getReporterName() + " • " + rep.getDetails());

        boolean open = "Open".equalsIgnoreCase(rep.getStatus());
        holder.btnResolve.setEnabled(open);
        holder.btnDismiss.setEnabled(open);
        holder.btnResolve.setOnClickListener(v -> listener.onResolve(rep));
        holder.btnDismiss.setOnClickListener(v -> listener.onDismiss(rep));
    }

    @Override
    public int getItemCount() {
        return reports.size();
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvStatus;
        final TextView tvReason;
        final TextView tvDetails;
        final MaterialButton btnResolve;
        final MaterialButton btnDismiss;

        ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvReportVehicleTitle);
            tvStatus = itemView.findViewById(R.id.tvReportStatus);
            tvReason = itemView.findViewById(R.id.tvReportReason);
            tvDetails = itemView.findViewById(R.id.tvReportDetails);
            btnResolve = itemView.findViewById(R.id.btnResolveReport);
            btnDismiss = itemView.findViewById(R.id.btnDismissReport);
        }
    }
}
