package com.automarket.app.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.automarket.app.R;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.Vehicle;
import com.automarket.app.utils.CompareManager;
import com.automarket.app.utils.FormatUtils;

import java.util.List;
import java.util.Locale;

public class CompareVehiclesActivity extends AppCompatActivity {

    private AutoMarketDbHelper db;
    private Vehicle car1, car2;
    private ImageView iv1, iv2;
    private TextView tvTitle1, tvPrice1, tvTitle2, tvPrice2;
    private LinearLayout llTable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compare_vehicles);

        db = AutoMarketDbHelper.getInstance(this);
        iv1 = findViewById(R.id.ivCompare1);
        iv2 = findViewById(R.id.ivCompare2);
        tvTitle1 = findViewById(R.id.tvCompareTitle1);
        tvPrice1 = findViewById(R.id.tvComparePrice1);
        tvTitle2 = findViewById(R.id.tvCompareTitle2);
        tvPrice2 = findViewById(R.id.tvComparePrice2);
        llTable = findViewById(R.id.llCompareTableContainer);

        findViewById(R.id.btnBackCompare).setOnClickListener(v -> finish());
        findViewById(R.id.btnPickCompare1).setOnClickListener(v -> openVehiclePicker(1));
        findViewById(R.id.btnPickCompare2).setOnClickListener(v -> openVehiclePicker(2));
        findViewById(R.id.btnRemoveCompare1).setOnClickListener(v -> {
            if (car1 != null) CompareManager.removeVehicle(car1.getId());
            car1 = null;
            renderComparison();
        });
        findViewById(R.id.btnRemoveCompare2).setOnClickListener(v -> {
            if (car2 != null) CompareManager.removeVehicle(car2.getId());
            car2 = null;
            renderComparison();
        });
        findViewById(R.id.btnCompareSummary).setOnClickListener(v -> showSummary());

        loadInitialCars();
        renderComparison();
    }

    private void loadInitialCars() {
        List<Long> ids = CompareManager.getVehicleIds();
        List<Vehicle> catalog = db.getApprovedActiveVehicles("NEWEST");

        if (!ids.isEmpty()) car1 = db.getVehicleById(ids.get(0));
        if (ids.size() > 1) car2 = db.getVehicleById(ids.get(1));

        if (car1 == null && !catalog.isEmpty()) {
            car1 = catalog.get(0);
            CompareManager.addVehicle(car1.getId());
        }
        if (car2 == null && catalog.size() > 1) {
            car2 = catalog.get(1);
            CompareManager.addVehicle(car2.getId());
        }
    }

    private void openVehiclePicker(int slot) {
        List<Vehicle> all = db.getApprovedActiveVehicles("NEWEST");
        if (all.isEmpty()) return;
        String[] labels = new String[all.size()];
        for (int i = 0; i < all.size(); i++) {
            labels[i] = all.get(i).getTitle() + " (" + FormatUtils.formatPkr(all.get(i).getPricePkr()) + ")";
        }
        new AlertDialog.Builder(this)
                .setTitle("Select Vehicle " + slot)
                .setItems(labels, (d, which) -> {
                    Vehicle chosen = all.get(which);
                    if (slot == 1) car1 = chosen;
                    else car2 = chosen;
                    CompareManager.clear();
                    if (car1 != null) CompareManager.addVehicle(car1.getId());
                    if (car2 != null) CompareManager.addVehicle(car2.getId());
                    renderComparison();
                })
                .show();
    }

    private void renderComparison() {
        if (car1 != null) {
            FormatUtils.loadVehicleImage(this, iv1, car1.getImageUri(), car1.getImageResName());
            tvTitle1.setText(car1.getTitle());
            tvPrice1.setText(FormatUtils.formatPkr(car1.getPricePkr()));
        } else {
            iv1.setImageResource(R.drawable.ic_car);
            tvTitle1.setText("No Car Selected");
            tvPrice1.setText("--");
        }

        if (car2 != null) {
            FormatUtils.loadVehicleImage(this, iv2, car2.getImageUri(), car2.getImageResName());
            tvTitle2.setText(car2.getTitle());
            tvPrice2.setText(FormatUtils.formatPkr(car2.getPricePkr()));
        } else {
            iv2.setImageResource(R.drawable.ic_car);
            tvTitle2.setText("No Car Selected");
            tvPrice2.setText("--");
        }

        llTable.removeAllViews();
        addRow("Price",
                car1 != null ? FormatUtils.formatPkr(car1.getPricePkr()) : "--",
                car2 != null ? FormatUtils.formatPkr(car2.getPricePkr()) : "--");
        addRow("Year",
                car1 != null ? String.valueOf(car1.getYear()) : "--",
                car2 != null ? String.valueOf(car2.getYear()) : "--");
        addRow("Mileage",
                car1 != null ? FormatUtils.formatMileage(car1.getMileageKm()) : "--",
                car2 != null ? FormatUtils.formatMileage(car2.getMileageKm()) : "--");
        addRow("Engine",
                car1 != null ? car1.getEngineCc() : "--",
                car2 != null ? car2.getEngineCc() : "--");
        addRow("Fuel",
                car1 != null ? car1.getFuelType() : "--",
                car2 != null ? car2.getFuelType() : "--");
        addRow("Gearbox",
                car1 != null ? car1.getTransmission() : "--",
                car2 != null ? car2.getTransmission() : "--");
        addRow("City",
                car1 != null ? car1.getCity() : "--",
                car2 != null ? car2.getCity() : "--");
        addRow("Rating",
                car1 != null ? String.format(Locale.US, "%.1f ★", car1.getRating()) : "--",
                car2 != null ? String.format(Locale.US, "%.1f ★", car2.getRating()) : "--");
    }

    private void addRow(String label, String v1, String v2) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(8, 20, 8, 20);

        TextView tvLabel = new TextView(this);
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        tvLabel.setText(label);
        tvLabel.setTextSize(12);
        tvLabel.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));

        TextView tvVal1 = new TextView(this);
        tvVal1.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f));
        tvVal1.setText(v1);
        tvVal1.setTextSize(13);
        tvVal1.setGravity(Gravity.CENTER);
        tvVal1.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

        TextView tvVal2 = new TextView(this);
        tvVal2.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f));
        tvVal2.setText(v2);
        tvVal2.setTextSize(13);
        tvVal2.setGravity(Gravity.CENTER);
        tvVal2.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

        row.addView(tvLabel);
        row.addView(tvVal1);
        row.addView(tvVal2);
        llTable.addView(row);
    }

    private void showSummary() {
        if (car1 == null || car2 == null) {
            Toast.makeText(this, "Select two vehicles to compare", Toast.LENGTH_SHORT).show();
            return;
        }
        String cheaper = car1.getPricePkr() <= car2.getPricePkr() ? car1.getTitle() : car2.getTitle();
        String newer = car1.getYear() >= car2.getYear() ? car1.getTitle() : car2.getTitle();
        String lowerMileage = car1.getMileageKm() <= car2.getMileageKm() ? car1.getTitle() : car2.getTitle();

        new AlertDialog.Builder(this)
                .setTitle("Comparison Verdict")
                .setMessage("• More Affordable: " + cheaper + "\n"
                        + "• Newer Model Year: " + newer + "\n"
                        + "• Lower Mileage: " + lowerMileage)
                .setPositiveButton("Close", null)
                .show();
    }
}
