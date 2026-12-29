package com.automarket.app.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.activities.VehicleDetailActivity;
import com.automarket.app.models.Inquiry;
import com.automarket.app.models.TestDriveBooking;
import com.automarket.app.utils.FormatUtils;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ActivityRecordAdapter extends RecyclerView.Adapter<ActivityRecordAdapter.RecordViewHolder> {

    public interface OnSellerActionListener {
        void onAcceptBooking(TestDriveBooking booking);
        void onRejectBooking(TestDriveBooking booking);
        default void onCompleteBooking(TestDriveBooking booking) {}
        void onReplyInquiry(Inquiry inquiry);
    }

    public interface OnBuyerActionListener {
        void onCancelBooking(TestDriveBooking booking);
    }

    private final Context context;
    private final List<Object> items;
    private final boolean sellerMode;
    private final OnSellerActionListener actionListener;
    private final OnBuyerActionListener buyerListener;

    public ActivityRecordAdapter(Context context, List<Object> items, boolean sellerMode,
                                 OnSellerActionListener actionListener) {
        this(context, items, sellerMode, actionListener, null);
    }

    public ActivityRecordAdapter(Context context, List<Object> items, boolean sellerMode,
                                 OnSellerActionListener actionListener,
                                 OnBuyerActionListener buyerListener) {
        this.context = context;
        this.items = items;
        this.sellerMode = sellerMode;
        this.actionListener = actionListener;
        this.buyerListener = buyerListener;
    }

    @NonNull
    @Override
    public RecordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_activity_record, parent, false);
        return new RecordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecordViewHolder holder, int position) {
        Object obj = items.get(position);
        if (obj instanceof TestDriveBooking) {
            TestDriveBooking bk = (TestDriveBooking) obj;
            holder.tvTitle.setText(bk.getVehicleTitle());
            holder.tvSubtitle.setText("Test Drive • " + bk.getBookingDate() + " at " + bk.getBookingTime()
                    + (sellerMode ? " • Buyer: " + bk.getBuyerName() : " • Seller: " + bk.getSellerName()));
            FormatUtils.styleStatusBadge(context, holder.tvStatus, bk.getStatus());
            holder.tvMessage.setText(bk.getNotes() != null && !bk.getNotes().isEmpty()
                    ? bk.getNotes() : "Scheduled showroom inspection & test drive.");
            FormatUtils.loadVehicleImage(context, holder.ivCar, bk.getVehicleImageUri(), bk.getVehicleImageRes());

            String status = bk.getStatus() == null ? "" : bk.getStatus().trim();
            if (sellerMode && actionListener != null) {
                if ("Pending".equalsIgnoreCase(status) || "Accepted".equalsIgnoreCase(status)) {
                    holder.llSellerActions.setVisibility(View.VISIBLE);
                    holder.btnAccept.setVisibility(View.VISIBLE);
                    holder.btnReject.setVisibility(View.VISIBLE);
                    holder.btnAccept.setText("Pending".equalsIgnoreCase(status) ? "Accept" : "Confirm");
                    holder.btnReject.setText("Reject");
                    holder.btnAccept.setOnClickListener(v -> actionListener.onAcceptBooking(bk));
                    holder.btnReject.setOnClickListener(v -> actionListener.onRejectBooking(bk));
                } else if ("Confirmed".equalsIgnoreCase(status)) {
                    holder.llSellerActions.setVisibility(View.VISIBLE);
                    holder.btnAccept.setVisibility(View.VISIBLE);
                    holder.btnReject.setVisibility(View.GONE);
                    holder.btnAccept.setText("Mark Completed");
                    holder.btnAccept.setOnClickListener(v -> actionListener.onCompleteBooking(bk));
                } else {
                    holder.llSellerActions.setVisibility(View.GONE);
                }
            } else if (!sellerMode && buyerListener != null
                    && ("Pending".equalsIgnoreCase(status) || "Accepted".equalsIgnoreCase(status))) {
                holder.llSellerActions.setVisibility(View.VISIBLE);
                holder.btnAccept.setVisibility(View.GONE);
                holder.btnReject.setVisibility(View.VISIBLE);
                holder.btnReject.setText("Cancel Booking");
                holder.btnReject.setOnClickListener(v -> buyerListener.onCancelBooking(bk));
            } else {
                holder.llSellerActions.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(v -> {
                Intent i = new Intent(context, VehicleDetailActivity.class);
                i.putExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, bk.getVehicleId());
                context.startActivity(i);
            });
        } else if (obj instanceof Inquiry) {
            Inquiry inq = (Inquiry) obj;
            holder.tvTitle.setText(inq.getVehicleTitle());
            String kind = "Purchase Request".equalsIgnoreCase(inq.getStatus()) ? "Buy Now Request" : "Inquiry";
            holder.tvSubtitle.setText(kind + " • " + inq.getCreatedAt()
                    + (sellerMode ? " • From: " + inq.getBuyerName() : " • To: " + inq.getSellerName()));
            FormatUtils.styleStatusBadge(context, holder.tvStatus, inq.getStatus());
            StringBuilder msg = new StringBuilder(inq.getMessage());
            if (inq.getSellerReply() != null && !inq.getSellerReply().isEmpty()) {
                msg.append("\nSeller reply: ").append(inq.getSellerReply());
            }
            holder.tvMessage.setText(msg.toString());
            FormatUtils.loadVehicleImage(context, holder.ivCar, inq.getVehicleImageUri(), inq.getVehicleImageRes());

            if (sellerMode && actionListener != null) {
                holder.llSellerActions.setVisibility(View.VISIBLE);
                holder.btnAccept.setVisibility(View.VISIBLE);
                holder.btnAccept.setText("Reply");
                holder.btnReject.setVisibility(View.GONE);
                holder.btnAccept.setOnClickListener(v -> actionListener.onReplyInquiry(inq));
            } else {
                holder.llSellerActions.setVisibility(View.GONE);
                holder.btnReject.setVisibility(View.VISIBLE);
            }

            holder.itemView.setOnClickListener(v -> {
                Intent i = new Intent(context, VehicleDetailActivity.class);
                i.putExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, inq.getVehicleId());
                context.startActivity(i);
            });
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class RecordViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivCar;
        final TextView tvTitle;
        final TextView tvSubtitle;
        final TextView tvStatus;
        final TextView tvMessage;
        final LinearLayout llSellerActions;
        final MaterialButton btnAccept;
        final MaterialButton btnReject;

        RecordViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCar = itemView.findViewById(R.id.ivActivityCar);
            tvTitle = itemView.findViewById(R.id.tvActivityTitle);
            tvSubtitle = itemView.findViewById(R.id.tvActivitySubtitle);
            tvStatus = itemView.findViewById(R.id.tvActivityStatus);
            tvMessage = itemView.findViewById(R.id.tvActivityMessage);
            llSellerActions = itemView.findViewById(R.id.llSellerActionRow);
            btnAccept = itemView.findViewById(R.id.btnRequestAccept);
            btnReject = itemView.findViewById(R.id.btnRequestReject);
        }
    }
}
