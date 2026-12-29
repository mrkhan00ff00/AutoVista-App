package com.automarket.app.fragments;

import android.os.Bundle;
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
import com.automarket.app.adapters.VehicleAdapter;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.Vehicle;
import com.automarket.app.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class FavoritesFragment extends Fragment implements VehicleAdapter.OnVehicleDataChangedListener {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private VehicleAdapter adapter;
    private TextView tvCount, tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AutoMarketDbHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());
        tvCount = view.findViewById(R.id.tvFavoritesCount);
        tvEmpty = view.findViewById(R.id.tvFavoritesEmpty);

        int gridCols = getResources().getInteger(R.integer.vehicle_grid_columns);
        RecyclerView rv = view.findViewById(R.id.rvFavorites);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), gridCols));
        adapter = new VehicleAdapter(requireContext(), new ArrayList<>(), false, false, this);
        rv.setAdapter(adapter);
        loadFavorites();
    }

    public void loadFavorites() {
        if (!isAdded() || db == null) return;
        if (!session.isLoggedIn()) {
            adapter.updateItems(new ArrayList<>());
            tvCount.setText("Sign in to manage favorites");
            tvEmpty.setText(R.string.guest_login_prompt_msg);
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }
        List<Vehicle> list = db.getFavoriteVehicles(session.getUserId());
        adapter.updateItems(list);
        tvCount.setText(list.size() + " saved vehicle" + (list.size() == 1 ? "" : "s"));
        tvEmpty.setText(R.string.msg_no_favorites);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFavorites();
    }

    @Override
    public void onDataChanged() {
        loadFavorites();
    }

    @Override
    public void onContextTargetSelected(Vehicle vehicle) {}
}
