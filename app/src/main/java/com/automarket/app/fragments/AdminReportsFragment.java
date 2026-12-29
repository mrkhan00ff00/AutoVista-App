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
import com.automarket.app.adapters.AdminReportAdapter;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.VehicleReport;
import com.automarket.app.utils.SessionManager;

import java.util.List;

public class AdminReportsFragment extends Fragment {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private RecyclerView rv;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_reports, container, false);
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

        rv = view.findViewById(R.id.rvAdminReports);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        tvEmpty = view.findViewById(R.id.tvAdminReportsEmpty);

        loadReports();
    }

    public void loadReports() {
        if (!isAdded() || db == null || !session.isAdmin()) return;
        List<VehicleReport> list = db.getAllReports();
        rv.setAdapter(new AdminReportAdapter(requireContext(), list,
                new AdminReportAdapter.OnReportActionListener() {
                    @Override
                    public void onResolve(VehicleReport report) {
                        db.updateReportStatus(report.getId(), "Resolved");
                        Toast.makeText(requireContext(), "Report marked Resolved", Toast.LENGTH_SHORT).show();
                        loadReports();
                    }

                    @Override
                    public void onDismiss(VehicleReport report) {
                        db.updateReportStatus(report.getId(), "Dismissed");
                        Toast.makeText(requireContext(), "Report dismissed", Toast.LENGTH_SHORT).show();
                        loadReports();
                    }
                }));
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
