package com.automarket.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.models.SellerApplication;
import com.automarket.app.utils.FormatUtils;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class AdminApplicationAdapter extends RecyclerView.Adapter<AdminApplicationAdapter.AppVH> {

    public interface OnApplicationDecisionListener {
        void onApprove(SellerApplication app);
        void onReject(SellerApplication app);
    }

    private final Context context;
    private final List<SellerApplication> items;
    private final OnApplicationDecisionListener listener;

    public AdminApplicationAdapter(Context context, List<SellerApplication> items,
                                   OnApplicationDecisionListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AppVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_seller_application, parent, false);
        return new AppVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppVH holder, int position) {
        SellerApplication app = items.get(position);
        String displayTitle = app.getBusinessName() != null && !app.getBusinessName().isEmpty()
                ? app.getBusinessName() + " (" + app.getFullName() + ")"
                : app.getFullName();
        holder.tvName.setText(displayTitle);
        holder.tvType.setText(app.getSellerType() + " • " + app.getCity() + " • " + app.getCreatedAt());
        FormatUtils.styleStatusBadge(context, holder.tvStatus, app.getApplicationStatus());

        holder.tvContact.setText("Email: " + app.getEmail() + " • Phone: " + app.getPhone()
                + (app.getContactDetails().isEmpty() ? "" : "\nBusiness Contact: " + app.getContactDetails()));

        StringBuilder details = new StringBuilder();
        details.append("Address: ").append(app.getAddress());
        if (app.getVerificationInfo() != null && !app.getVerificationInfo().isEmpty()) {
            details.append("\nVerification: ").append(app.getVerificationInfo());
        }
        holder.tvDetails.setText(details.toString());

        if (app.getAdminResponse() != null && !app.getAdminResponse().isEmpty()) {
            holder.tvAdminNote.setVisibility(View.VISIBLE);
            holder.tvAdminNote.setText("Admin note: " + app.getAdminResponse());
        } else {
            holder.tvAdminNote.setVisibility(View.GONE);
        }

        boolean pending = SellerApplication.STATUS_PENDING.equalsIgnoreCase(app.getApplicationStatus());
        holder.llActions.setVisibility(pending ? View.VISIBLE : View.GONE);
        holder.btnApprove.setOnClickListener(v -> listener.onApprove(app));
        holder.btnReject.setOnClickListener(v -> listener.onReject(app));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class AppVH extends RecyclerView.ViewHolder {
        final TextView tvName, tvType, tvStatus, tvContact, tvDetails, tvAdminNote;
        final LinearLayout llActions;
        final MaterialButton btnApprove, btnReject;

        AppVH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvAppItemName);
            tvType = itemView.findViewById(R.id.tvAppItemType);
            tvStatus = itemView.findViewById(R.id.tvAppItemStatus);
            tvContact = itemView.findViewById(R.id.tvAppItemContact);
            tvDetails = itemView.findViewById(R.id.tvAppItemDetails);
            tvAdminNote = itemView.findViewById(R.id.tvAppItemAdminNote);
            llActions = itemView.findViewById(R.id.llAppItemActions);
            btnApprove = itemView.findViewById(R.id.btnAppApprove);
            btnReject = itemView.findViewById(R.id.btnAppReject);
        }
    }
}
