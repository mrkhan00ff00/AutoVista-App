package com.automarket.app.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.adapters.ActivityRecordAdapter;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.Inquiry;
import com.automarket.app.models.TestDriveBooking;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class ActivityFragment extends Fragment {
    public static final String ARG_INITIAL_TAB = "initial_tab";

    private AutoMarketDbHelper db;
    private SessionManager session;
    private RecyclerView rv;
    private TextView tvEmpty;
    private int currentTab = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_activity, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AutoMarketDbHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());

        rv = view.findViewById(R.id.rvActivityRecords);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        tvEmpty = view.findViewById(R.id.tvActivityEmpty);

        TabLayout tabs = view.findViewById(R.id.tabActivity);
        if (getArguments() != null && getArguments().containsKey(ARG_INITIAL_TAB)) {
            currentTab = getArguments().getInt(ARG_INITIAL_TAB, 0);
            TabLayout.Tab initial = tabs.getTabAt(currentTab);
            if (initial != null) initial.select();
        }

        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                loadTab();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) { loadTab(); }
        });

        loadTab();
    }

    public void loadTab() {
        if (!isAdded() || db == null) return;
        if (!session.isLoggedIn()) {
            rv.setAdapter(new ActivityRecordAdapter(requireContext(), new ArrayList<>(), false, null));
            tvEmpty.setText("Sign in to view your inquiries, Buy Now requests, and test drive bookings.");
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }
        long uid = session.getUserId();
        List<Object> items = new ArrayList<>();
        if (currentTab == 0) {
            items.addAll(db.getInquiriesForBuyer(uid));
        } else if (currentTab == 1) {
            items.addAll(db.getBookingsForBuyer(uid));
        } else {
            List<Inquiry> inqs = db.getInquiriesForBuyer(uid);
            List<TestDriveBooking> bks = db.getBookingsForBuyer(uid);
            items.addAll(bks);
            items.addAll(inqs);
        }
        rv.setAdapter(new ActivityRecordAdapter(requireContext(), items, false, null,
                booking -> new AlertDialog.Builder(requireContext())
                        .setTitle("Cancel Booking")
                        .setMessage("Cancel test drive for " + booking.getVehicleTitle() + "?")
                        .setPositiveButton("Cancel Booking", (d, w) -> {
                            if (db.cancelBookingByBuyer(booking.getId(), uid)) {
                                Toast.makeText(requireContext(), "Booking cancelled", Toast.LENGTH_SHORT).show();
                                loadTab();
                            }
                        })
                        .setNegativeButton("Keep", null)
                        .show()));
        tvEmpty.setText("No inquiries or test drive bookings yet.");
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTab();
    }
}
