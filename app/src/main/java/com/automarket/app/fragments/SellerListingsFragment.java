package com.automarket.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.activities.AddEditVehicleActivity;
import com.automarket.app.adapters.VehicleAdapter;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.Vehicle;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class SellerListingsFragment extends Fragment implements VehicleAdapter.OnVehicleDataChangedListener {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private VehicleAdapter adapter;
    private TextView tvEmpty;
    private TextInputEditText etSearch;
    private String currentTab = "ALL";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_seller_listings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AutoMarketDbHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());
        tvEmpty = view.findViewById(R.id.tvSellerListingsEmpty);
        etSearch = view.findViewById(R.id.etSearchSellerListings);

        view.findViewById(R.id.btnListingsAddNew).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditVehicleActivity.class)));

        int gridCols = getResources().getInteger(R.integer.vehicle_grid_columns);
        RecyclerView rv = view.findViewById(R.id.rvSellerListings);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), gridCols));
        adapter = new VehicleAdapter(requireContext(), new ArrayList<>(), false, true, this);
        rv.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { loadListings(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        TabLayout tabs = view.findViewById(R.id.tabSellerListings);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int pos = tab.getPosition();
                if (pos == 1) currentTab = "Active";
                else if (pos == 2) currentTab = "Pending";
                else if (pos == 3) currentTab = "Sold";
                else if (pos == 4) currentTab = "Inactive";
                else currentTab = "ALL";
                loadListings();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) { loadListings(); }
        });

        loadListings();
    }

    public void loadListings() {
        if (!isAdded() || db == null) return;
        String q = etSearch != null && etSearch.getText() != null ? etSearch.getText().toString() : "";
        List<Vehicle> list = db.getVehiclesBySellerSearch(session.getUserId(), currentTab, q);
        adapter.updateItems(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadListings();
    }

    @Override
    public void onDataChanged() {
        loadListings();
    }

    @Override
    public void onContextTargetSelected(Vehicle vehicle) {}
}
