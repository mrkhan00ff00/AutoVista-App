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

public class SellerRequestsFragment extends Fragment {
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
        return inflater.inflate(R.layout.fragment_seller_requests, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AutoMarketDbHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());

        rv = view.findViewById(R.id.rvSellerRequests);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        tvEmpty = view.findViewById(R.id.tvSellerRequestsEmpty);

        TabLayout tabs = view.findViewById(R.id.tabSellerRequests);
        if (getArguments() != null && getArguments().containsKey(ARG_INITIAL_TAB)) {
            currentTab = getArguments().getInt(ARG_INITIAL_TAB, 0);
            TabLayout.Tab initial = tabs.getTabAt(currentTab);
            if (initial != null) initial.select();
        }

        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                loadRequests();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) { loadRequests(); }
        });

        loadRequests();
    }

    public void loadRequests() {
        if (!isAdded() || db == null) return;
        long sid = session.getUserId();
        List<Object> items = new ArrayList<>();
        if (currentTab == 0) {
            items.addAll(db.getBookingsForSeller(sid));
        } else {
            items.addAll(db.getInquiriesForSeller(sid));
        }

        rv.setAdapter(new ActivityRecordAdapter(requireContext(), items, true,
                new ActivityRecordAdapter.OnSellerActionListener() {
                    @Override
                    public void onAcceptBooking(TestDriveBooking booking) {
                        String next = "Pending".equalsIgnoreCase(booking.getStatus()) ? "Accepted" : "Confirmed";
                        db.updateBookingStatus(booking.getId(), next);
                        Toast.makeText(requireContext(), "Booking " + next.toLowerCase(), Toast.LENGTH_SHORT).show();
                        loadRequests();
                    }

                    @Override
                    public void onRejectBooking(TestDriveBooking booking) {
                        db.updateBookingStatus(booking.getId(), "Rejected");
                        Toast.makeText(requireContext(), "Booking rejected", Toast.LENGTH_SHORT).show();
                        loadRequests();
                    }

                    @Override
                    public void onCompleteBooking(TestDriveBooking booking) {
                        db.updateBookingStatus(booking.getId(), "Completed");
                        Toast.makeText(requireContext(), "Test drive completed", Toast.LENGTH_SHORT).show();
                        loadRequests();
                    }

                    @Override
                    public void onReplyInquiry(Inquiry inquiry) {
                        final EditText et = new EditText(requireContext());
                        et.setHint("Type reply to buyer...");
                        new AlertDialog.Builder(requireContext())
                                .setTitle("Reply to " + inquiry.getBuyerName())
                                .setView(et)
                                .setPositiveButton("Send Reply", (d, w) -> {
                                    String msg = et.getText().toString().trim();
                                    if (!msg.isEmpty()) {
                                        db.replyToInquiry(inquiry.getId(), msg, "Replied");
                                        Toast.makeText(requireContext(), "Reply saved", Toast.LENGTH_SHORT).show();
                                        loadRequests();
                                    }
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    }
                }));

        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRequests();
    }
}
