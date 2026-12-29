package com.automarket.app.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.activities.AddEditVehicleActivity;
import com.automarket.app.activities.CompareVehiclesActivity;
import com.automarket.app.activities.MainActivity;
import com.automarket.app.activities.VehicleDetailActivity;
import com.automarket.app.adapters.BrandChipAdapter;
import com.automarket.app.adapters.VehicleAdapter;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.Vehicle;
import com.automarket.app.utils.AuthGate;
import com.automarket.app.utils.CompareManager;
import com.automarket.app.utils.SessionManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment implements VehicleAdapter.OnVehicleDataChangedListener {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private BrandChipAdapter brandChipAdapter;
    private VehicleAdapter featuredAdapter;
    private VehicleAdapter recentAdapter;
    private VehicleAdapter recommendedAdapter;

    private String selectedBrand = "All";
    private String selectedCategory = "All";
    private Vehicle contextTarget;

    private TextView catAll, catSedan, catSuv, catHatchback, catLuxury;
    private LinearLayout llActiveFilters;
    private TextView tvFilterSummary, tvFeaturedEmpty, tvRecentEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AutoMarketDbHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());

        view.findViewById(R.id.llHomeSearchTrigger).setOnClickListener(v -> openSearchWithFilters(view));
        view.findViewById(R.id.btnHeroBrowse).setOnClickListener(v -> openSearchWithFilters(view));
        view.findViewById(R.id.tvSeeAllFeatured).setOnClickListener(v -> openSearchWithFilters(view));
        view.findViewById(R.id.tvSeeAllRecent).setOnClickListener(v -> openSearchWithFilters(view));
        view.findViewById(R.id.tvSeeAllRecommended).setOnClickListener(v -> openSearchWithFilters(view));

        view.findViewById(R.id.btnHomeCompareShortcut).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CompareVehiclesActivity.class)));

        catAll = view.findViewById(R.id.catAll);
        catSedan = view.findViewById(R.id.catSedan);
        catSuv = view.findViewById(R.id.catSuv);
        catHatchback = view.findViewById(R.id.catHatchback);
        catLuxury = view.findViewById(R.id.catLuxury);

        llActiveFilters = view.findViewById(R.id.llHomeActiveFilters);
        tvFilterSummary = view.findViewById(R.id.tvHomeFilterSummary);
        tvFeaturedEmpty = view.findViewById(R.id.tvHomeFeaturedEmpty);
        tvRecentEmpty = view.findViewById(R.id.tvHomeRecentEmpty);

        catAll.setOnClickListener(v -> selectCategory("All"));
        catSedan.setOnClickListener(v -> selectCategory("Sedan"));
        catSuv.setOnClickListener(v -> selectCategory("SUV"));
        catHatchback.setOnClickListener(v -> selectCategory("Hatchback"));
        catLuxury.setOnClickListener(v -> selectCategory("Luxury"));

        view.findViewById(R.id.btnHomeClearFilters).setOnClickListener(v -> {
            selectedBrand = "All";
            selectedCategory = "All";
            if (brandChipAdapter != null) {
                brandChipAdapter.setSelectedBrand("All");
            }
            updateCategoryChipsUi();
            loadData();
        });

        RecyclerView rvBrands = view.findViewById(R.id.rvPopularBrands);
        rvBrands.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        List<String> brands = Arrays.asList("All", "Toyota", "Honda", "Suzuki", "Kia", "Hyundai", "BMW", "Mercedes-Benz", "Audi", "MG");
        brandChipAdapter = new BrandChipAdapter(requireContext(), brands, brand -> {
            selectedBrand = brand;
            loadData();
        });
        rvBrands.setAdapter(brandChipAdapter);

        RecyclerView rvFeatured = view.findViewById(R.id.rvFeaturedCars);
        rvFeatured.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        featuredAdapter = new VehicleAdapter(requireContext(), new ArrayList<>(), true, false, this);
        rvFeatured.setAdapter(featuredAdapter);
        registerForContextMenu(rvFeatured);

        int gridCols = getResources().getInteger(R.integer.vehicle_grid_columns);
        RecyclerView rvRecent = view.findViewById(R.id.rvRecentCars);
        rvRecent.setLayoutManager(new GridLayoutManager(requireContext(), gridCols));
        recentAdapter = new VehicleAdapter(requireContext(), new ArrayList<>(), false, false, this);
        rvRecent.setAdapter(recentAdapter);
        registerForContextMenu(rvRecent);

        RecyclerView rvRecommended = view.findViewById(R.id.rvRecommendedCars);
        rvRecommended.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        recommendedAdapter = new VehicleAdapter(requireContext(), new ArrayList<>(), true, false, this);
        rvRecommended.setAdapter(recommendedAdapter);
        registerForContextMenu(rvRecommended);

        updateCategoryChipsUi();
        loadData();
    }

    private void selectCategory(String category) {
        selectedCategory = category;
        updateCategoryChipsUi();
        loadData();
    }

    private void updateCategoryChipsUi() {
        styleCategoryChip(catAll, "All".equalsIgnoreCase(selectedCategory));
        styleCategoryChip(catSedan, "Sedan".equalsIgnoreCase(selectedCategory));
        styleCategoryChip(catSuv, "SUV".equalsIgnoreCase(selectedCategory));
        styleCategoryChip(catHatchback, "Hatchback".equalsIgnoreCase(selectedCategory));
        styleCategoryChip(catLuxury, "Luxury".equalsIgnoreCase(selectedCategory));
    }

    private void styleCategoryChip(TextView chip, boolean active) {
        if (chip == null) return;
        chip.setBackgroundResource(active ? R.drawable.bg_navy_card : R.drawable.bg_input_rounded);
        chip.setTextColor(ContextCompat.getColor(requireContext(),
                active ? R.color.gold_accent : R.color.text_primary));
    }

    private void openSearchWithFilters(View root) {
        Bundle args = new Bundle();
        args.putString("brand", selectedBrand);
        args.putString("category", selectedCategory);
        Navigation.findNavController(root).navigate(R.id.searchFragment, args);
    }

    public void loadData() {
        if (!isAdded() || db == null) return;
        String sortBy = (getActivity() instanceof MainActivity)
                ? ((MainActivity) getActivity()).getCurrentSortMode() : "NEWEST";

        List<Vehicle> featured = db.getFeaturedVehicles(selectedBrand, selectedCategory);
        featuredAdapter.updateItems(featured);
        tvFeaturedEmpty.setVisibility(featured.isEmpty() ? View.VISIBLE : View.GONE);

        List<Vehicle> recent = db.searchVehicles(
                "", selectedBrand, "All", "All", selectedCategory, 0, 0, 0, "All", sortBy);
        recentAdapter.updateItems(recent);
        tvRecentEmpty.setVisibility(recent.isEmpty() ? View.VISIBLE : View.GONE);

        List<Vehicle> recommended = db.getRecommendedVehicles(selectedBrand, selectedCategory);
        recommendedAdapter.updateItems(recommended);

        boolean hasActiveFilter = !"All".equalsIgnoreCase(selectedBrand) || !"All".equalsIgnoreCase(selectedCategory);
        llActiveFilters.setVisibility(hasActiveFilter ? View.VISIBLE : View.GONE);
        if (hasActiveFilter) {
            StringBuilder summary = new StringBuilder("Active filter: ");
            if (!"All".equalsIgnoreCase(selectedBrand)) {
                summary.append(selectedBrand);
            }
            if (!"All".equalsIgnoreCase(selectedCategory)) {
                if (!"All".equalsIgnoreCase(selectedBrand)) summary.append(" • ");
                summary.append(selectedCategory);
            }
            summary.append(" (").append(recent.size()).append(" car").append(recent.size() == 1 ? "" : "s").append(")");
            tvFilterSummary.setText(summary.toString());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    @Override
    public void onDataChanged() {
        loadData();
    }

    @Override
    public void onContextTargetSelected(Vehicle vehicle) {
        this.contextTarget = vehicle;
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        MenuInflater inflater = requireActivity().getMenuInflater();
        inflater.inflate(R.menu.menu_vehicle_context, menu);
        boolean canManage = contextTarget != null && (session.isAdmin()
                || (session.isSeller() && contextTarget.getSellerId() == session.getUserId()));
        menu.findItem(R.id.ctx_edit_vehicle).setVisible(canManage);
        menu.findItem(R.id.ctx_delete_vehicle).setVisible(canManage);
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
            Toast.makeText(requireContext(), fav ? "Added to Favorites" : "Removed from Favorites", Toast.LENGTH_SHORT).show();
            loadData();
            return true;
        } else if (id == R.id.ctx_add_compare) {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(requireContext(), AuthGate.ACTION_COMPARE_SAVE, contextTarget.getId());
                return true;
            }
            CompareManager.addVehicle(contextTarget.getId());
            Toast.makeText(requireContext(), "Added to Compare", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.ctx_edit_vehicle) {
            Intent i = new Intent(requireContext(), AddEditVehicleActivity.class);
            i.putExtra(AddEditVehicleActivity.EXTRA_VEHICLE_ID, contextTarget.getId());
            startActivity(i);
            return true;
        } else if (id == R.id.ctx_delete_vehicle) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Delete Listing")
                    .setMessage("Delete " + contextTarget.getTitle() + "?")
                    .setPositiveButton("Delete", (d, w) -> {
                        db.deleteVehicleByOwner(contextTarget.getId(), session.getUserId(), session.isAdmin());
                        loadData();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
