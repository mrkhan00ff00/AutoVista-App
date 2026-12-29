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
import com.automarket.app.adapters.ActivityRecordAdapter;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class AdminBookingsFragment extends Fragment {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private RecyclerView rv;
    private TextView tvEmpty;
    private int currentTab = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_bookings, container, false);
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

        rv = view.findViewById(R.id.rvAdminBookings);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        tvEmpty = view.findViewById(R.id.tvAdminBookingsEmpty);

        TabLayout tabs = view.findViewById(R.id.tabAdminBookings);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                loadRecords();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) { loadRecords(); }
        });

        loadRecords();
    }

    public void loadRecords() {
        if (!isAdded() || db == null || !session.isAdmin()) return;
        List<Object> items = new ArrayList<>();
        if (currentTab == 0) {
            items.addAll(db.getAllBookings());
        } else {
            items.addAll(db.getAllInquiries());
        }
        rv.setAdapter(new ActivityRecordAdapter(requireContext(), items, false, null));
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRecords();
    }
}
