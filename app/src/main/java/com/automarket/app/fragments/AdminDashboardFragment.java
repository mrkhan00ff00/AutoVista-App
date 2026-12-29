package com.automarket.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.automarket.app.R;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.utils.SessionManager;

public class AdminDashboardFragment extends Fragment {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private TextView tvUsers, tvBuyers, tvSellers, tvPendingApps;
    private TextView tvVehicles, tvActiveListings, tvPendingListings, tvReports, tvInquiries, tvBookings;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AutoMarketDbHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());

        if (!session.isAdmin()) {
            Toast.makeText(requireContext(), R.string.err_unauthorized_admin, Toast.LENGTH_LONG).show();
            Navigation.findNavController(view).navigate(R.id.homeFragment);
            return;
        }

        tvUsers = view.findViewById(R.id.tvAdminTotalUsers);
        tvBuyers = view.findViewById(R.id.tvAdminTotalBuyers);
        tvSellers = view.findViewById(R.id.tvAdminTotalSellers);
        tvPendingApps = view.findViewById(R.id.tvAdminPendingApps);
        tvVehicles = view.findViewById(R.id.tvAdminTotalVehicles);
        tvActiveListings = view.findViewById(R.id.tvAdminActiveListings);
        tvPendingListings = view.findViewById(R.id.tvAdminPendingListings);
        tvReports = view.findViewById(R.id.tvAdminReportedCount);
        tvInquiries = view.findViewById(R.id.tvAdminTotalInquiries);
        tvBookings = view.findViewById(R.id.tvAdminTotalBookings);

        view.findViewById(R.id.btnAdminGoApplications).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.adminApplicationsFragment));
        view.findViewById(R.id.btnAdminGoApprovals).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.adminListingsFragment));
        view.findViewById(R.id.btnAdminGoUsers).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.adminUsersFragment));
        view.findViewById(R.id.btnAdminGoReports).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.adminReportsFragment));
        view.findViewById(R.id.btnAdminGoBookings).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.adminBookingsFragment));

        loadStats();
    }

    public void loadStats() {
        if (!isAdded() || db == null || !session.isAdmin()) return;
        tvUsers.setText(String.valueOf(db.countScalar("SELECT COUNT(*) FROM users")));
        tvBuyers.setText(String.valueOf(db.countScalar("SELECT COUNT(*) FROM users WHERE role='BUYER'")));
        tvSellers.setText(String.valueOf(db.countScalar("SELECT COUNT(*) FROM users WHERE role='SELLER'")));
        tvPendingApps.setText(String.valueOf(db.countScalar("SELECT COUNT(*) FROM seller_applications WHERE application_status='Pending'")));
        tvVehicles.setText(String.valueOf(db.countScalar("SELECT COUNT(*) FROM vehicles")));
        tvActiveListings.setText(String.valueOf(db.countScalar("SELECT COUNT(*) FROM vehicles WHERE approval_status='APPROVED' AND listing_status='ACTIVE'")));
        tvPendingListings.setText(String.valueOf(db.countScalar("SELECT COUNT(*) FROM vehicles WHERE approval_status='PENDING'")));
        tvReports.setText(String.valueOf(db.countScalar("SELECT COUNT(*) FROM reports WHERE status='Open'")));
        tvInquiries.setText(String.valueOf(db.countScalar("SELECT COUNT(*) FROM inquiries")));
        tvBookings.setText(String.valueOf(db.countScalar("SELECT COUNT(*) FROM bookings")));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStats();
    }
}
