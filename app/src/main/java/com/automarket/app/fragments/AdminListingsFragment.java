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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.adapters.AdminListingAdapter;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.Vehicle;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class AdminListingsFragment extends Fragment {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private RecyclerView rv;
    private TextView tvEmpty;
    private String filter = Vehicle.APPROVAL_PENDING;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_listings, container, false);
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

        rv = view.findViewById(R.id.rvAdminListings);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        tvEmpty = view.findViewById(R.id.tvAdminListingsEmpty);

        TabLayout tabs = view.findViewById(R.id.tabAdminListings);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) filter = Vehicle.APPROVAL_PENDING;
                else if (tab.getPosition() == 1) filter = Vehicle.APPROVAL_APPROVED;
                else filter = Vehicle.APPROVAL_REJECTED;
                loadListings();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) { loadListings(); }
        });

        loadListings();
    }

    public void loadListings() {
        if (!isAdded() || db == null || !session.isAdmin()) return;
        List<Vehicle> list = db.getVehiclesForAdmin(filter);
        rv.setAdapter(new AdminListingAdapter(requireContext(), list,
                new AdminListingAdapter.OnApprovalActionListener() {
                    @Override
                    public void onApprove(Vehicle vehicle) {
                        db.updateVehicleApproval(vehicle.getId(), Vehicle.APPROVAL_APPROVED);
                        Toast.makeText(requireContext(), "Listing approved & published", Toast.LENGTH_SHORT).show();
                        loadListings();
                    }

                    @Override
                    public void onReject(Vehicle vehicle) {
                        db.updateVehicleApproval(vehicle.getId(), Vehicle.APPROVAL_REJECTED);
                        Toast.makeText(requireContext(), "Listing rejected", Toast.LENGTH_SHORT).show();
                        loadListings();
                    }
                }));
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadListings();
    }
}
