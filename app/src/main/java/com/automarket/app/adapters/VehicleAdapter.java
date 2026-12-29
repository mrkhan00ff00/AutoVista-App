package com.automarket.app.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.activities.AddEditVehicleActivity;
import com.automarket.app.activities.VehicleDetailActivity;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.Vehicle;
import com.automarket.app.utils.AuthGate;
import com.automarket.app.utils.CompareManager;
import com.automarket.app.utils.FormatUtils;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class VehicleAdapter extends RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder> {

    public interface OnVehicleDataChangedListener {
        void onDataChanged();
        void onContextTargetSelected(Vehicle vehicle);
    }

    private final Context context;
    private final List<Vehicle> vehicles;
    private final boolean horizontalMode;
    private final boolean sellerMode;
    private final AutoMarketDbHelper db;
    private final SessionManager session;
    private final OnVehicleDataChangedListener listener;

    public VehicleAdapter(Context context, List<Vehicle> vehicles, boolean horizontalMode,
                          boolean sellerMode, OnVehicleDataChangedListener listener) {
        this.context = context;
        this.vehicles = vehicles;
        this.horizontalMode = horizontalMode;
        this.sellerMode = sellerMode;
        this.db = AutoMarketDbHelper.getInstance(context);
        this.session = new SessionManager(context);
        this.listener = listener;
    }

    private int lastAnimatedPosition = -1;

    public void updateItems(List<Vehicle> newItems) {
        vehicles.clear();
        vehicles.addAll(newItems);
        lastAnimatedPosition = -1;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VehicleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = horizontalMode ? R.layout.item_vehicle_horizontal : R.layout.item_vehicle_card;
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        if (horizontalMode) {
            float density = context.getResources().getDisplayMetrics().density;
            int parentWidth = parent.getMeasuredWidth();
            if (parentWidth <= 0) {
                int screenPadPx = Math.round(28 * density);
                parentWidth = context.getResources().getDisplayMetrics().widthPixels - screenPadPx;
            }
            int gapPx = Math.round(10 * density);
            int cardWidth = Math.max(Math.round(148 * density), (parentWidth - gapPx) / 2);
            RecyclerView.LayoutParams lp = (RecyclerView.LayoutParams) view.getLayoutParams();
            if (lp != null) {
                lp.width = cardWidth;
                lp.setMarginEnd(gapPx);
                view.setLayoutParams(lp);
            }
        }
        return new VehicleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VehicleViewHolder holder, int position) {
        Vehicle v = vehicles.get(position);
        holder.tvTitle.setText(v.getTitle());
        holder.tvPrice.setText(FormatUtils.formatPkr(v.getPricePkr()));
        holder.tvSpecs.setText(v.getYear() + " • " + FormatUtils.formatMileage(v.getMileageKm())
                + " • " + v.getFuelType() + " • " + v.getCity());
        if (holder.tvBodyChip != null) {
            holder.tvBodyChip.setText(v.getYear() + " • " + v.getCategory());
        }
        FormatUtils.loadVehicleImage(context, holder.ivCar, v.getImageUri(), v.getImageResName());

        if (holder.tvStatusTag != null) {
            if (sellerMode) {
                holder.tvStatusTag.setVisibility(View.VISIBLE);
                String tag;
                if (Vehicle.STATUS_SOLD.equalsIgnoreCase(v.getListingStatus())) {
                    tag = "SOLD";
                } else if (Vehicle.STATUS_INACTIVE.equalsIgnoreCase(v.getListingStatus())) {
                    tag = "INACTIVE";
                } else {
                    tag = v.getApprovalStatus();
                }
                FormatUtils.styleStatusBadge(context, holder.tvStatusTag, tag);
            } else {
                holder.tvStatusTag.setVisibility(View.GONE);
            }
        }

        long userId = session.getUserId();
        boolean fav = session.isLoggedIn() && db.isFavorite(userId, v.getId());
        holder.btnFavorite.setImageResource(fav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);

        holder.itemView.setOnClickListener(view -> openDetails(v));

        boolean isOwnListing = session.isLoggedIn() && v.getSellerId() == session.getUserId();
        boolean isSold = Vehicle.STATUS_SOLD.equalsIgnoreCase(v.getListingStatus());

        if (holder.btnContact != null) {
            if ((sellerMode && isOwnListing) || isSold) {
                holder.btnContact.setVisibility(View.GONE);
            } else {
                holder.btnContact.setVisibility(View.VISIBLE);
                holder.btnContact.setOnClickListener(view -> {
                    if (!session.isLoggedIn()) {
                        AuthGate.promptLogin(context, AuthGate.ACTION_CONTACT_SELLER, v.getId());
                        return;
                    }
                    showContactSellerDialog(context, db, session, v);
                });
            }
        }

        if (holder.btnBuyNow != null) {
            if (sellerMode && isOwnListing) {
                holder.btnBuyNow.setText("Edit");
                holder.btnBuyNow.setEnabled(true);
                holder.btnBuyNow.setOnClickListener(view -> {
                    Intent intent = new Intent(context, AddEditVehicleActivity.class);
                    intent.putExtra(AddEditVehicleActivity.EXTRA_VEHICLE_ID, v.getId());
                    context.startActivity(intent);
                });
            } else if (isSold) {
                holder.btnBuyNow.setText("Sold");
                holder.btnBuyNow.setEnabled(false);
            } else {
                holder.btnBuyNow.setText(R.string.buy_now);
                holder.btnBuyNow.setEnabled(true);
                holder.btnBuyNow.setOnClickListener(view -> showBuyNowDialog(context, db, session, v));
            }
        }

        holder.btnFavorite.setOnClickListener(view -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(context, AuthGate.ACTION_FAVORITE, v.getId());
                return;
            }
            boolean nowFav = db.toggleFavorite(session.getUserId(), v.getId());
            holder.btnFavorite.setImageResource(nowFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
            holder.btnFavorite.animate().scaleX(1.22f).scaleY(1.22f).setDuration(110)
                    .withEndAction(() -> holder.btnFavorite.animate().scaleX(1f).scaleY(1f).setDuration(110).start())
                    .start();
            Toast.makeText(context, nowFav ? "Saved to Favorites" : "Removed from Favorites", Toast.LENGTH_SHORT).show();
            if (listener != null) listener.onDataChanged();
        });

        int adapterPos = holder.getBindingAdapterPosition();
        if (adapterPos != RecyclerView.NO_POSITION && adapterPos > lastAnimatedPosition) {
            holder.itemView.setAlpha(0f);
            holder.itemView.setTranslationY(18f);
            holder.itemView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(220)
                    .setStartDelay(Math.min(adapterPos, 5) * 35L)
                    .start();
            lastAnimatedPosition = adapterPos;
        } else {
            holder.itemView.setAlpha(1f);
            holder.itemView.setTranslationY(0f);
        }

        holder.btnCompare.setOnClickListener(view -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(context, AuthGate.ACTION_COMPARE_SAVE, v.getId());
                return;
            }
            if (CompareManager.contains(v.getId())) {
                CompareManager.removeVehicle(v.getId());
                Toast.makeText(context, "Removed from Compare list", Toast.LENGTH_SHORT).show();
            } else {
                CompareManager.addVehicle(v.getId());
                Toast.makeText(context, v.getTitle() + " added to Compare (" + CompareManager.getVehicleIds().size() + "/2)", Toast.LENGTH_SHORT).show();
            }
        });

        holder.btnOverflow.setOnClickListener(view -> showPopupMenu(view, v));

        holder.itemView.setOnLongClickListener(view -> {
            if (listener != null) {
                listener.onContextTargetSelected(v);
            }
            return false;
        });
    }

    public static void showContactSellerDialog(Context ctx, AutoMarketDbHelper db, SessionManager session, Vehicle v) {
        if (!session.isLoggedIn()) {
            AuthGate.promptLogin(ctx, AuthGate.ACTION_CONTACT_SELLER, v.getId());
            return;
        }
        if (v.getSellerId() == session.getUserId()) {
            Toast.makeText(ctx, "This is your own listing", Toast.LENGTH_SHORT).show();
            return;
        }
        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 8);

        final EditText etMsg = new EditText(ctx);
        etMsg.setHint("Write your inquiry to " + v.getSellerName());
        etMsg.setText("Hi, is the " + v.getTitle() + " still available? Please share inspection details.");
        container.addView(etMsg);

        new AlertDialog.Builder(ctx)
                .setTitle("Contact " + v.getSellerName())
                .setView(container)
                .setPositiveButton("Send Inquiry", (d, w) -> {
                    String msg = etMsg.getText().toString().trim();
                    if (msg.isEmpty()) {
                        Toast.makeText(ctx, "Message cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    long id = db.createInquiry(v.getId(), session.getUserId(), v.getSellerId(), msg);
                    if (id > 0) {
                        Toast.makeText(ctx, "Inquiry sent to seller! Track it in My Activity.", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public static void showBuyNowDialog(Context ctx, AutoMarketDbHelper db, SessionManager session, Vehicle v) {
        if (!session.isLoggedIn()) {
            AuthGate.promptLogin(ctx, AuthGate.ACTION_BUY_NOW, v.getId());
            return;
        }
        if (v.getSellerId() == session.getUserId()) {
            Toast.makeText(ctx, "You cannot purchase your own listing", Toast.LENGTH_SHORT).show();
            return;
        }
        if (Vehicle.STATUS_SOLD.equalsIgnoreCase(v.getListingStatus())) {
            Toast.makeText(ctx, "This vehicle has already been marked as Sold", Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 8);

        TextView tvSummary = new TextView(ctx);
        tvSummary.setText(v.getTitle() + " (" + v.getYear() + ")\n"
                + "Asking Price: " + FormatUtils.formatPkr(v.getPricePkr())
                + " (" + FormatUtils.formatPkrExact(v.getPricePkr()) + ")\n"
                + "Location: " + v.getCity() + "\n"
                + "Seller: " + v.getSellerName());
        tvSummary.setTextSize(14f);
        tvSummary.setLineSpacing(6f, 1.0f);
        container.addView(tvSummary);

        final EditText etNote = new EditText(ctx);
        etNote.setHint("Optional message or offer note for seller");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 24;
        etNote.setLayoutParams(lp);
        container.addView(etNote);

        new AlertDialog.Builder(ctx)
                .setTitle("Confirm Buy Now Interest")
                .setView(container)
                .setPositiveButton("Submit Purchase Request", (dialog, which) -> {
                    long reqId = db.createPurchaseRequest(
                            v.getId(), session.getUserId(), v.getSellerId(),
                            v.getPricePkr(), etNote.getText().toString().trim());
                    if (reqId > 0) {
                        Toast.makeText(ctx,
                                "Purchase request sent to " + v.getSellerName() + "! Track it in My Activity.",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(ctx, "Failed to save purchase request", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openDetails(Vehicle v) {
        Intent intent = new Intent(context, VehicleDetailActivity.class);
        intent.putExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, v.getId());
        context.startActivity(intent);
    }

    private void showPopupMenu(View anchor, Vehicle v) {
        PopupMenu popup = new PopupMenu(context, anchor);
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.menu_vehicle_popup, popup.getMenu());

        boolean canManage = session.isAdmin() || (session.isSeller() && v.getSellerId() == session.getUserId());
        boolean isSold = Vehicle.STATUS_SOLD.equalsIgnoreCase(v.getListingStatus());
        boolean isInactive = Vehicle.STATUS_INACTIVE.equalsIgnoreCase(v.getListingStatus());

        popup.getMenu().findItem(R.id.pop_edit_vehicle).setVisible(canManage);
        popup.getMenu().findItem(R.id.pop_mark_sold).setVisible(canManage && !isSold);
        MenuItem toggleActiveItem = popup.getMenu().findItem(R.id.pop_toggle_active);
        if (toggleActiveItem != null) {
            toggleActiveItem.setVisible(canManage && !isSold);
            toggleActiveItem.setTitle(isInactive ? "Activate Listing" : "Deactivate Listing");
        }
        popup.getMenu().findItem(R.id.pop_delete_vehicle).setVisible(canManage);

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.pop_view_details) {
                openDetails(v);
                return true;
            } else if (id == R.id.pop_edit_vehicle) {
                Intent intent = new Intent(context, AddEditVehicleActivity.class);
                intent.putExtra(AddEditVehicleActivity.EXTRA_VEHICLE_ID, v.getId());
                context.startActivity(intent);
                return true;
            } else if (id == R.id.pop_mark_sold) {
                if (db.setVehicleListingStatus(v.getId(), session.getUserId(), session.isAdmin(), Vehicle.STATUS_SOLD)) {
                    Toast.makeText(context, "Vehicle marked as Sold", Toast.LENGTH_SHORT).show();
                    if (listener != null) listener.onDataChanged();
                }
                return true;
            } else if (id == R.id.pop_toggle_active) {
                String nextStatus = isInactive ? Vehicle.STATUS_ACTIVE : Vehicle.STATUS_INACTIVE;
                if (db.setVehicleListingStatus(v.getId(), session.getUserId(), session.isAdmin(), nextStatus)) {
                    Toast.makeText(context,
                            Vehicle.STATUS_ACTIVE.equals(nextStatus) ? "Listing activated" : "Listing deactivated",
                            Toast.LENGTH_SHORT).show();
                    if (listener != null) listener.onDataChanged();
                }
                return true;
            } else if (id == R.id.pop_delete_vehicle) {
                confirmDelete(v);
                return true;
            } else if (id == R.id.pop_share_vehicle) {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_TEXT,
                        v.getTitle() + " (" + v.getYear() + ") - " + FormatUtils.formatPkr(v.getPricePkr()) + " in " + v.getCity() + " on AutoVista");
                context.startActivity(Intent.createChooser(share, "Share Vehicle"));
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void confirmDelete(Vehicle v) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Listing")
                .setMessage("Are you sure you want to delete \"" + v.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (db.deleteVehicleByOwner(v.getId(), session.getUserId(), session.isAdmin())) {
                        Toast.makeText(context, "Listing deleted", Toast.LENGTH_SHORT).show();
                        if (listener != null) listener.onDataChanged();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return vehicles.size();
    }

    static class VehicleViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        final ImageView ivCar;
        final TextView tvTitle;
        final TextView tvSpecs;
        final TextView tvPrice;
        final TextView tvStatusTag;
        final TextView tvBodyChip;
        final ImageButton btnFavorite;
        final ImageButton btnCompare;
        final ImageButton btnOverflow;
        final MaterialButton btnContact;
        final MaterialButton btnBuyNow;

        VehicleViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCar = itemView.findViewById(R.id.ivCardVehicle);
            tvTitle = itemView.findViewById(R.id.tvCardTitle);
            tvSpecs = itemView.findViewById(R.id.tvCardSpecs);
            tvPrice = itemView.findViewById(R.id.tvCardPrice);
            tvStatusTag = itemView.findViewById(R.id.tvCardStatusTag);
            tvBodyChip = itemView.findViewById(R.id.tvCardBodyChip);
            btnFavorite = itemView.findViewById(R.id.btnCardFavorite);
            btnCompare = itemView.findViewById(R.id.btnCardCompare);
            btnOverflow = itemView.findViewById(R.id.btnCardOverflow);
            btnContact = itemView.findViewById(R.id.btnCardContact);
            btnBuyNow = itemView.findViewById(R.id.btnCardBuyNow);
            itemView.setOnCreateContextMenuListener(this);
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            // Inflated by hosting Fragment/Activity via registerForContextMenu
        }
    }
}
