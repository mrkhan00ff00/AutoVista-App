package com.automarket.app.fragments;

import android.app.AlertDialog;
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
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.adapters.AdminApplicationAdapter;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.SellerApplication;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class AdminApplicationsFragment extends Fragment {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private RecyclerView rv;
    private TextView tvEmpty;
    private String filter = SellerApplication.STATUS_PENDING;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_applications, container, false);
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

        rv = view.findViewById(R.id.rvAdminApplications);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        tvEmpty = view.findViewById(R.id.tvAdminApplicationsEmpty);

        TabLayout tabs = view.findViewById(R.id.tabAdminApplications);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int pos = tab.getPosition();
                if (pos == 0) filter = SellerApplication.STATUS_PENDING;
                else if (pos == 1) filter = SellerApplication.STATUS_APPROVED;
                else if (pos == 2) filter = SellerApplication.STATUS_REJECTED;
                else filter = "ALL";
                loadApplications();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) { loadApplications(); }
        });

        loadApplications();
    }

    public void loadApplications() {
        if (!isAdded() || db == null || !session.isAdmin()) return;
        List<SellerApplication> list = db.getSellerApplications(filter);
        rv.setAdapter(new AdminApplicationAdapter(requireContext(), list,
                new AdminApplicationAdapter.OnApplicationDecisionListener() {
                    @Override
                    public void onApprove(SellerApplication app) {
                        new AlertDialog.Builder(requireContext())
                                .setTitle("Approve Seller Application")
                                .setMessage("Promote " + app.getFullName() + " to SELLER role so they can list vehicles?")
                                .setPositiveButton("Approve", (d, w) -> {
                                    boolean ok = db.reviewSellerApplication(
                                            app.getId(), app.getUserId(), true,
                                            "Verified and promoted to AutoVista Seller.");
                                    if (ok) {
                                        Toast.makeText(requireContext(),
                                                app.getFullName() + " approved as Seller",
                                                Toast.LENGTH_SHORT).show();
                                        loadApplications();
                                    }
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    }

                    @Override
                    public void onReject(SellerApplication app) {
                        final EditText etReason = new EditText(requireContext());
                        etReason.setHint("Reason for rejection (shown to applicant)");
                        new AlertDialog.Builder(requireContext())
                                .setTitle("Reject Seller Application")
                                .setView(etReason)
                                .setPositiveButton("Reject", (d, w) -> {
                                    String reason = etReason.getText().toString().trim();
                                    if (reason.isEmpty()) reason = "Incomplete verification details.";
                                    boolean ok = db.reviewSellerApplication(
                                            app.getId(), app.getUserId(), false, reason);
                                    if (ok) {
                                        Toast.makeText(requireContext(),
                                                "Application rejected", Toast.LENGTH_SHORT).show();
                                        loadApplications();
                                    }
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    }
                }));
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadApplications();
    }
}
