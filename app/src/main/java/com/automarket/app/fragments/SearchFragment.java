package com.automarket.app.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.activities.MainActivity;
import com.automarket.app.activities.VehicleDetailActivity;
import com.automarket.app.adapters.VehicleAdapter;
import com.automarket.app.api.NhtsaApiService;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.Vehicle;
import com.automarket.app.utils.AuthGate;
import com.automarket.app.utils.CompareManager;
import com.automarket.app.utils.FormatUtils;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment implements VehicleAdapter.OnVehicleDataChangedListener {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private VehicleAdapter adapter;
    private TextInputEditText etQuery;
    private Spinner spBrand, spCategory, spFuel, spTransmission, spCity;
    private SeekBar sbMaxPrice, sbMinYear, sbMaxMileage;
    private TextView tvPriceLabel, tvYearLabel, tvMileageLabel, tvCount, tvEmpty, tvNhtsaBanner;
    private Vehicle contextTarget;
    private boolean initializing = true;

    private final String[] brands = {"All", "Toyota", "Honda", "Suzuki", "Kia", "Hyundai", "BMW", "Mercedes-Benz", "Audi", "MG"};
    private final String[] categories = {"All", "Sedan", "SUV", "Hatchback", "Luxury"};
    private final String[] fuels = {"All", "Petrol", "Hybrid", "Diesel"};
    private final String[] transmissions = {"All", "Automatic", "Manual"};
    private final String[] cities = {"All", "Lahore", "Karachi", "Islamabad", "Rawalpindi", "Faisalabad"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AutoMarketDbHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());

        etQuery = view.findViewById(R.id.etSearchQuery);
        spBrand = view.findViewById(R.id.spFilterBrand);
        spCategory = view.findViewById(R.id.spFilterCategory);
        spFuel = view.findViewById(R.id.spFilterFuel);
        spTransmission = view.findViewById(R.id.spFilterTransmission);
        spCity = view.findViewById(R.id.spFilterCity);
        sbMaxPrice = view.findViewById(R.id.sbMaxPrice);
        sbMinYear = view.findViewById(R.id.sbMinYear);
        sbMaxMileage = view.findViewById(R.id.sbMaxMileage);
        tvPriceLabel = view.findViewById(R.id.tvPriceFilterLabel);
        tvYearLabel = view.findViewById(R.id.tvYearFilterLabel);
        tvMileageLabel = view.findViewById(R.id.tvMileageFilterLabel);
        tvCount = view.findViewById(R.id.tvSearchResultCount);
        tvEmpty = view.findViewById(R.id.tvSearchEmpty);
        tvNhtsaBanner = view.findViewById(R.id.tvNhtsaSearchBanner);

        setupSpinner(spBrand, brands);
        setupSpinner(spCategory, categories);
        setupSpinner(spFuel, fuels);
        setupSpinner(spTransmission, transmissions);
        setupSpinner(spCity, cities);

        if (getArguments() != null) {
            if (getArguments().containsKey("brand")) {
                selectSpinnerValue(spBrand, brands, getArguments().getString("brand", "All"));
            }
            if (getArguments().containsKey("category")) {
                selectSpinnerValue(spCategory, categories, getArguments().getString("category", "All"));
            }
        }

        int gridCols = getResources().getInteger(R.integer.vehicle_grid_columns);
        RecyclerView rv = view.findViewById(R.id.rvSearchResults);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), gridCols));
        adapter = new VehicleAdapter(requireContext(), new ArrayList<>(), false, false, this);
        rv.setAdapter(adapter);
        registerForContextMenu(rv);

        AdapterView.OnItemSelectedListener liveFilterSpinnerListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (!initializing) applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };
        spBrand.setOnItemSelectedListener(liveFilterSpinnerListener);
        spCategory.setOnItemSelectedListener(liveFilterSpinnerListener);
        spFuel.setOnItemSelectedListener(liveFilterSpinnerListener);
        spTransmission.setOnItemSelectedListener(liveFilterSpinnerListener);
        spCity.setOnItemSelectedListener(liveFilterSpinnerListener);

        sbMaxPrice.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                long pkr = Math.max(2, progress) * 1_000_000L;
                tvPriceLabel.setText("Max Price: " + FormatUtils.formatPkr(pkr));
                if (fromUser) applyFilters();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        sbMinYear.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int yr = 2016 + progress;
                tvYearLabel.setText("Min Year: " + yr);
                if (fromUser) applyFilters();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        sbMaxMileage.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (progress >= 20) {
                    tvMileageLabel.setText("Max Mileage: Any Mileage");
                } else {
                    int km = Math.max(1, progress) * 5_000;
                    tvMileageLabel.setText("Max Mileage: " + FormatUtils.formatMileage(km));
                }
                if (fromUser) applyFilters();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        etQuery.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { applyFilters(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        view.findViewById(R.id.btnApplyFilters).setOnClickListener(v -> applyFilters());
        view.findViewById(R.id.btnResetFilters).setOnClickListener(v -> resetFilters());
        view.findViewById(R.id.btnExploreNhtsa).setOnClickListener(v -> fetchNhtsaBrandModels());

        initializing = false;
        applyFilters();
    }

    private void selectSpinnerValue(Spinner spinner, String[] items, String target) {
        for (int i = 0; i < items.length; i++) {
            if (items[i].equalsIgnoreCase(target)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void setupSpinner(Spinner sp, String[] items) {
        ArrayAdapter<String> aa = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, items);
        aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(aa);
    }

    private void resetFilters() {
        initializing = true;
        etQuery.setText("");
        spBrand.setSelection(0);
        spCategory.setSelection(0);
        spFuel.setSelection(0);
        spTransmission.setSelection(0);
        spCity.setSelection(0);
        sbMaxPrice.setProgress(30);
        sbMinYear.setProgress(0);
        sbMaxMileage.setProgress(20);
        tvPriceLabel.setText("Max Price: PKR 3.00 Crore");
        tvYearLabel.setText("Min Year: 2016");
        tvMileageLabel.setText("Max Mileage: Any Mileage");
        initializing = false;
        applyFilters();
    }

    public void applyFilters() {
        if (!isAdded() || db == null) return;
        String q = etQuery.getText() != null ? etQuery.getText().toString() : "";
        String brand = spBrand.getSelectedItem().toString();
        String cat = spCategory.getSelectedItem().toString();
        String fuel = spFuel.getSelectedItem().toString();
        String trans = spTransmission.getSelectedItem().toString();
        String city = spCity.getSelectedItem().toString();
        int minYear = 2016 + sbMinYear.getProgress();
        long maxPrice = Math.max(2, sbMaxPrice.getProgress()) * 1_000_000L;
        int mileageProgress = sbMaxMileage.getProgress();
        int maxMileage = mileageProgress >= 20 ? 0 : Math.max(1, mileageProgress) * 5_000;
        String sortBy = (getActivity() instanceof MainActivity)
                ? ((MainActivity) getActivity()).getCurrentSortMode() : "NEWEST";

        List<Vehicle> list = db.searchVehicles(
                q, brand, fuel, trans, cat, minYear, maxPrice, maxMileage, city, sortBy);
        adapter.updateItems(list);
        tvCount.setText("Showing " + list.size() + " vehicle" + (list.size() == 1 ? "" : "s"));
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void fetchNhtsaBrandModels() {
        String brand = spBrand.getSelectedItem().toString();
        if ("All".equalsIgnoreCase(brand)) brand = "Toyota";
        tvNhtsaBanner.setText("Loading NHTSA vPIC catalog for " + brand + "...");
        NhtsaApiService.fetchModelsForMake(brand, new NhtsaApiService.ModelsCallback() {
            @Override
            public void onResult(List<String> models, String makeName) {
                if (!isAdded()) return;
                tvNhtsaBanner.setText("NHTSA API (" + makeName + "): " + models.size() + " global models verified.");
                String[] top = models.subList(0, Math.min(12, models.size())).toArray(new String[0]);
                new AlertDialog.Builder(requireContext())
                        .setTitle("NHTSA vPIC Models: " + makeName)
                        .setItems(top, (d, which) -> etQuery.setText(top[which]))
                        .setNegativeButton("Close", null)
                        .show();
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                tvNhtsaBanner.setText("NHTSA API offline fallback: " + error);
            }
        });
    }

    @Override
    public void onDataChanged() {
        applyFilters();
    }

    @Override
    public void onContextTargetSelected(Vehicle vehicle) {
        this.contextTarget = vehicle;
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        requireActivity().getMenuInflater().inflate(R.menu.menu_vehicle_context, menu);
        menu.findItem(R.id.ctx_edit_vehicle).setVisible(false);
        menu.findItem(R.id.ctx_delete_vehicle).setVisible(false);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (contextTarget == null) return super.onContextItemSelected(item);
        int id = item.getItemId();
        if (id == R.id.ctx_view_details) {
            Intent i = new Intent(requireContext(), VehicleDetailActivity.class);
            i.putExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, contextTarget.getId());
            startActivity(i);
            return true;
        } else if (id == R.id.ctx_toggle_favorite) {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(requireContext(), AuthGate.ACTION_FAVORITE, contextTarget.getId());
                return true;
            }
            boolean fav = db.toggleFavorite(session.getUserId(), contextTarget.getId());
            Toast.makeText(requireContext(), fav ? "Saved to Favorites" : "Removed from Favorites", Toast.LENGTH_SHORT).show();
            applyFilters();
            return true;
        } else if (id == R.id.ctx_add_compare) {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(requireContext(), AuthGate.ACTION_COMPARE_SAVE, contextTarget.getId());
                return true;
            }
            CompareManager.addVehicle(contextTarget.getId());
            Toast.makeText(requireContext(), "Added to Compare", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
