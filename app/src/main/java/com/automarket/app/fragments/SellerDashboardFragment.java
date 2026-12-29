package com.automarket.app.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.activities.AddEditVehicleActivity;
import com.automarket.app.adapters.ActivityRecordAdapter;
import com.automarket.app.adapters.VehicleAdapter;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.Inquiry;
import com.automarket.app.models.TestDriveBooking;
import com.automarket.app.models.Vehicle;
import com.automarket.app.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class SellerDashboardFragment extends Fragment implements VehicleAdapter.OnVehicleDataChangedListener {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private TextView tvTotal, tvActive, tvPending, tvSold, tvInq, tvBookings, tvViews;
    private VehicleAdapter vehicleAdapter;
    private RecyclerView rvRequests;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_seller_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AutoMarketDbHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());

        tvTotal = view.findViewById(R.id.tvStatTotalCars);
        tvActive = view.findViewById(R.id.tvStatActiveCars);
        tvPending = view.findViewById(R.id.tvStatPendingCars);
        tvSold = view.findViewById(R.id.tvStatSoldCars);
        tvInq = view.findViewById(R.id.tvStatInquiries);
        tvBookings = view.findViewById(R.id.tvStatBookings);
        tvViews = view.findViewById(R.id.tvStatViews);

        view.findViewById(R.id.btnSellerAddVehicle).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditVehicleActivity.class)));

        RecyclerView rvCars = view.findViewById(R.id.rvSellerDashboardCars);
        int cols = getResources().getInteger(R.integer.vehicle_grid_columns);
        rvCars.setLayoutManager(new GridLayoutManager(requireContext(), cols));
        vehicleAdapter = new VehicleAdapter(requireContext(), new ArrayList<>(), false, true, this);
        rvCars.setAdapter(vehicleAdapter);

        rvRequests = view.findViewById(R.id.rvSellerRecentRequests);
        rvRequests.setLayoutManager(new LinearLayoutManager(requireContext()));

        loadDashboard();
    }

    public void loadDashboard() {
        if (!isAdded() || db == null) return;
        long sid = session.getUserId();
        String sArg = String.valueOf(sid);

        int total = db.countScalar("SELECT COUNT(*) FROM vehicles WHERE seller_id=?", sArg);
        int active = db.countScalar("SELECT COUNT(*) FROM vehicles WHERE seller_id=? AND approval_status='APPROVED' AND listing_status='ACTIVE'", sArg);
        int pending = db.countScalar("SELECT COUNT(*) FROM vehicles WHERE seller_id=? AND approval_status='PENDING'", sArg);
        int sold = db.countScalar("SELECT COUNT(*) FROM vehicles WHERE seller_id=? AND listing_status='SOLD'", sArg);
        int inqCount = db.countScalar("SELECT COUNT(*) FROM inquiries WHERE seller_id=?", sArg);
        int bookCount = db.countScalar("SELECT COUNT(*) FROM bookings WHERE seller_id=?", sArg);
        int views = db.countScalar("SELECT COALESCE(SUM(views_count),0) FROM vehicles WHERE seller_id=?", sArg);

        tvTotal.setText(String.valueOf(total));
        tvActive.setText(String.valueOf(active));
        tvPending.setText(String.valueOf(pending));
        tvSold.setText(String.valueOf(sold));
        tvInq.setText(String.valueOf(inqCount));
        tvBookings.setText(String.valueOf(bookCount));
        tvViews.setText(String.valueOf(views));

        List<Vehicle> cars = db.getVehiclesBySeller(sid, "ALL");
        vehicleAdapter.updateItems(cars);

        List<Object> reqs = new ArrayList<>();
        reqs.addAll(db.getBookingsForSeller(sid));
        reqs.addAll(db.getInquiriesForSeller(sid));
        rvRequests.setAdapter(new ActivityRecordAdapter(requireContext(), reqs, true,
                new ActivityRecordAdapter.OnSellerActionListener() {
                    @Override
                    public void onAcceptBooking(TestDriveBooking booking) {
                        String next = "Pending".equalsIgnoreCase(booking.getStatus()) ? "Accepted" : "Confirmed";
                        db.updateBookingStatus(booking.getId(), next);
                        Toast.makeText(requireContext(), "Booking " + next.toLowerCase(), Toast.LENGTH_SHORT).show();
                        loadDashboard();
                    }

                    @Override
                    public void onRejectBooking(TestDriveBooking booking) {
                        db.updateBookingStatus(booking.getId(), "Rejected");
                        Toast.makeText(requireContext(), "Booking rejected", Toast.LENGTH_SHORT).show();
                        loadDashboard();
                    }

                    @Override
                    public void onCompleteBooking(TestDriveBooking booking) {
                        db.updateBookingStatus(booking.getId(), "Completed");
                        Toast.makeText(requireContext(), "Test drive marked completed", Toast.LENGTH_SHORT).show();
                        loadDashboard();
                    }

                    @Override
                    public void onReplyInquiry(Inquiry inquiry) {
                        final EditText et = new EditText(requireContext());
                        et.setHint("Write reply to buyer...");
                        new AlertDialog.Builder(requireContext())
                                .setTitle("Reply to " + inquiry.getBuyerName())
                                .setView(et)
                                .setPositiveButton("Send", (d, w) -> {
                                    String reply = et.getText().toString().trim();
                                    if (!reply.isEmpty()) {
                                        db.replyToInquiry(inquiry.getId(), reply, "Replied");
                                        Toast.makeText(requireContext(), "Reply sent", Toast.LENGTH_SHORT).show();
                                        loadDashboard();
                                    }
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    }
                }));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboard();
    }

    @Override
    public void onDataChanged() {
        loadDashboard();
    }

    @Override
    public void onContextTargetSelected(Vehicle vehicle) {}
}
