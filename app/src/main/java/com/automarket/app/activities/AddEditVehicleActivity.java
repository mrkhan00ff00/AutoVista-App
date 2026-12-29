package com.automarket.app.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.automarket.app.R;
import com.automarket.app.api.NhtsaApiService;
import com.automarket.app.api.NominatimApiService;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.Vehicle;
import com.automarket.app.utils.FormatUtils;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AddEditVehicleActivity extends AppCompatActivity {
    public static final String EXTRA_VEHICLE_ID = "extra_vehicle_id";

    private AutoMarketDbHelper db;
    private SessionManager session;
    private Vehicle editingVehicle;
    private long editVehicleId = -1L;

    private ImageView ivPreview;
    private TextView tvGeocodePreview, tvPhotoCount;
    private LinearLayout llPhotoStripHeader, llMultiPhotoStrip;
    private HorizontalScrollView hsvMultiPhoto;
    private TextInputEditText etBrand, etModel, etTitle, etYear, etPrice, etMileage, etEngine, etCity, etLocationDetail, etDesc;
    private Spinner spFuel, spTrans, spCategory, spCondition;

    private String selectedResName = "toyota_corolla";
    private String selectedImageUri = "";
    private final List<String> selectedImageUris = new ArrayList<>();
    private double resolvedLat = 31.5204;
    private double resolvedLon = 74.3587;

    private final String[] fuelTypes = {"Petrol", "Hybrid", "Diesel", "Electric"};
    private final String[] transTypes = {"Automatic", "Manual"};
    private final String[] categories = {"Sedan", "SUV", "Hatchback", "Luxury"};
    private final String[] conditions = {"Used", "New", "Certified"};
    private final String[] presetDrawables = {
            "toyota_corolla", "toyota_camry", "honda_civic", "honda_city",
            "suzuki_alto", "suzuki_swift", "suzuki_cultus", "kia_sportage",
            "hyundai_tucson", "hyundai_elantra", "bmw_3_series", "bmw_5_series",
            "mercedes_c_class", "mercedes_e_class", "audi_a4", "audi_a6",
            "toyota_fortuner", "toyota_yaris", "kia_picanto", "mg_hs"
    };

    private final ActivityResultLauncher<String[]> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenMultipleDocuments(), uris -> {
                if (uris != null && !uris.isEmpty()) {
                    for (Uri uri : uris) {
                        if (uri == null) continue;
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } catch (Exception ignored) {
                        }
                        String s = uri.toString();
                        if (!selectedImageUris.contains(s)) {
                            selectedImageUris.add(s);
                        }
                    }
                    if (!selectedImageUris.isEmpty()) {
                        selectedImageUri = selectedImageUris.get(0);
                        renderMultiPhotoStrip();
                        Toast.makeText(this, selectedImageUris.size() + " photo(s) attached", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_vehicle);

        db = AutoMarketDbHelper.getInstance(this);
        session = new SessionManager(this);

        if (!session.isLoggedIn() || (!session.isSeller() && !session.isAdmin())) {
            Toast.makeText(this, "Only verified Sellers can add or edit vehicle listings", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ivPreview = findViewById(R.id.ivPreviewVehiclePhoto);
        tvGeocodePreview = findViewById(R.id.tvGeocodePreview);
        tvPhotoCount = findViewById(R.id.tvPhotoCountBadge);
        llPhotoStripHeader = findViewById(R.id.llPhotoStripHeader);
        llMultiPhotoStrip = findViewById(R.id.llMultiPhotoStrip);
        hsvMultiPhoto = findViewById(R.id.hsvMultiPhotoPreview);

        etBrand = findViewById(R.id.etVehicleBrand);
        etModel = findViewById(R.id.etVehicleModel);
        etTitle = findViewById(R.id.etVehicleTitle);
        etYear = findViewById(R.id.etVehicleYear);
        etPrice = findViewById(R.id.etVehiclePrice);
        etMileage = findViewById(R.id.etVehicleMileage);
        etEngine = findViewById(R.id.etVehicleEngine);
        etCity = findViewById(R.id.etVehicleCity);
        etLocationDetail = findViewById(R.id.etVehicleLocationDetail);
        etDesc = findViewById(R.id.etVehicleDescription);
        spFuel = findViewById(R.id.spVehicleFuel);
        spTrans = findViewById(R.id.spVehicleTransmission);
        spCategory = findViewById(R.id.spVehicleCategory);
        spCondition = findViewById(R.id.spVehicleCondition);

        setupSpinner(spFuel, fuelTypes);
        setupSpinner(spTrans, transTypes);
        setupSpinner(spCategory, categories);
        setupSpinner(spCondition, conditions);

        findViewById(R.id.btnBackAddEdit).setOnClickListener(v -> finish());
        findViewById(R.id.llUploadCarImages).setOnClickListener(v ->
                galleryLauncher.launch(new String[]{"image/*"}));
        findViewById(R.id.btnChooseDemoPreset).setOnClickListener(v -> showPresetImageDialog());
        findViewById(R.id.btnClearGalleryPhotos).setOnClickListener(v -> {
            selectedImageUris.clear();
            selectedImageUri = "";
            renderMultiPhotoStrip();
        });
        findViewById(R.id.btnFetchNhtsaModels).setOnClickListener(v -> fetchNhtsaModels());
        findViewById(R.id.btnGeocodeCity).setOnClickListener(v -> geocodeLocation());
        findViewById(R.id.btnSaveVehicle).setOnClickListener(v -> saveVehicle());

        editVehicleId = getIntent().getLongExtra(EXTRA_VEHICLE_ID, -1L);
        if (editVehicleId > 0) {
            editingVehicle = db.getVehicleById(editVehicleId);
            if (editingVehicle != null) {
                if (!session.isAdmin() && editingVehicle.getSellerId() != session.getUserId()) {
                    Toast.makeText(this, "You can only edit your own vehicle listings", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                ((TextView) findViewById(R.id.tvAddEditHeader)).setText("Edit Vehicle");
                populateExisting(editingVehicle);
            }
        }
    }

    private void setupSpinner(Spinner sp, String[] items) {
        ArrayAdapter<String> aa = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(aa);
    }

    private void populateExisting(Vehicle v) {
        etBrand.setText(v.getBrand());
        etModel.setText(v.getModel());
        etTitle.setText(v.getTitle());
        etYear.setText(String.valueOf(v.getYear()));
        etPrice.setText(String.valueOf(v.getPricePkr()));
        etMileage.setText(String.valueOf(v.getMileageKm()));
        etEngine.setText(v.getEngineCc());
        etCity.setText(v.getCity());
        etLocationDetail.setText(v.getLocationDetail());
        etDesc.setText(v.getDescription());
        selectedResName = v.getImageResName();
        selectedImageUri = v.getImageUri() != null ? v.getImageUri() : "";
        resolvedLat = v.getLatitude();
        resolvedLon = v.getLongitude();

        selectedImageUris.clear();
        List<String> sources = db.getVehicleImageSources(v.getId(), selectedResName, selectedImageUri);
        for (String src : sources) {
            if (src.startsWith("URI:")) {
                selectedImageUris.add(src.substring(4));
            }
        }
        renderMultiPhotoStrip();
        FormatUtils.loadVehicleImage(this, ivPreview, selectedImageUri, selectedResName);

        selectSpinnerValue(spFuel, fuelTypes, v.getFuelType());
        selectSpinnerValue(spTrans, transTypes, v.getTransmission());
        selectSpinnerValue(spCategory, categories, v.getCategory());
        selectSpinnerValue(spCondition, conditions, v.getConditionLabel());
    }

    private void renderMultiPhotoStrip() {
        llMultiPhotoStrip.removeAllViews();
        if (selectedImageUris.isEmpty()) {
            llPhotoStripHeader.setVisibility(View.GONE);
            hsvMultiPhoto.setVisibility(View.GONE);
            FormatUtils.loadVehicleImage(this, ivPreview, "", selectedResName);
            return;
        }
        llPhotoStripHeader.setVisibility(View.VISIBLE);
        hsvMultiPhoto.setVisibility(View.VISIBLE);
        tvPhotoCount.setText(selectedImageUris.size() + " gallery photo(s) attached");
        ivPreview.setImageURI(Uri.parse(selectedImageUris.get(0)));

        int thumbW = (int) (88 * getResources().getDisplayMetrics().density);
        int thumbH = (int) (64 * getResources().getDisplayMetrics().density);
        int margin = (int) (8 * getResources().getDisplayMetrics().density);

        for (String uriStr : selectedImageUris) {
            ImageView thumb = new ImageView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(thumbW, thumbH);
            lp.setMarginEnd(margin);
            thumb.setLayoutParams(lp);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumb.setBackgroundResource(R.drawable.bg_input_rounded);
            thumb.setPadding(4, 4, 4, 4);
            try {
                thumb.setImageURI(Uri.parse(uriStr));
            } catch (Exception ignored) {}
            llMultiPhotoStrip.addView(thumb);
        }
    }

    private void selectSpinnerValue(Spinner sp, String[] items, String val) {
        for (int i = 0; i < items.length; i++) {
            if (items[i].equalsIgnoreCase(val)) {
                sp.setSelection(i);
                break;
            }
        }
    }

    private void showPresetImageDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Select Built-In Car Photo")
                .setItems(presetDrawables, (d, which) -> {
                    selectedResName = presetDrawables[which];
                    if (selectedImageUris.isEmpty()) {
                        selectedImageUri = "";
                    }
                    FormatUtils.loadVehicleImage(this, ivPreview, selectedImageUri, selectedResName);
                })
                .show();
    }

    private void fetchNhtsaModels() {
        String brand = text(etBrand);
        if (brand.isEmpty()) {
            Toast.makeText(this, "Enter a brand first (e.g. Toyota)", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Fetching models from NHTSA API...", Toast.LENGTH_SHORT).show();
        NhtsaApiService.fetchModelsForMake(brand, new NhtsaApiService.ModelsCallback() {
            @Override
            public void onResult(List<String> models, String makeName) {
                String[] arr = models.subList(0, Math.min(20, models.size())).toArray(new String[0]);
                new AlertDialog.Builder(AddEditVehicleActivity.this)
                        .setTitle("NHTSA Models (" + makeName + ")")
                        .setItems(arr, (d, which) -> {
                            etModel.setText(arr[which]);
                            if (text(etTitle).isEmpty()) {
                                etTitle.setText(makeName + " " + arr[which]);
                            }
                        })
                        .show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(AddEditVehicleActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void geocodeLocation() {
        String city = text(etCity);
        if (city.isEmpty()) {
            Toast.makeText(this, "Enter a city name first", Toast.LENGTH_SHORT).show();
            return;
        }
        tvGeocodePreview.setText("Contacting OpenStreetMap Nominatim...");
        NominatimApiService.geocodeCity(city, new NominatimApiService.GeoCallback() {
            @Override
            public void onResult(double lat, double lon, String displayName) {
                resolvedLat = lat;
                resolvedLon = lon;
                tvGeocodePreview.setText(String.format(Locale.US,
                        "Verified: %s (%.4f, %.4f)", displayName, lat, lon));
            }

            @Override
            public void onError(String error) {
                tvGeocodePreview.setText("Geocoding unavailable: " + error);
            }
        });
    }

    private void saveVehicle() {
        String brand = text(etBrand);
        String model = text(etModel);
        String title = text(etTitle);
        String yearStr = text(etYear);
        String priceStr = text(etPrice);
        String mileageStr = text(etMileage);
        String engine = text(etEngine);
        String city = text(etCity);
        String locDetail = text(etLocationDetail);
        String desc = text(etDesc);

        if (brand.isEmpty() || model.isEmpty() || yearStr.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Brand, Model, Year, and Price are required", Toast.LENGTH_SHORT).show();
            return;
        }

        int year;
        long price;
        int mileage;
        try {
            year = Integer.parseInt(yearStr);
            price = Long.parseLong(priceStr);
            mileage = mileageStr.isEmpty() ? 0 : Integer.parseInt(mileageStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers for Year, Price, and Mileage", Toast.LENGTH_SHORT).show();
            return;
        }

        if (year < 1980 || year > 2027 || price <= 0) {
            Toast.makeText(this, "Invalid Year or Price value", Toast.LENGTH_SHORT).show();
            return;
        }

        Vehicle v = editingVehicle != null ? editingVehicle : new Vehicle();
        if (editingVehicle == null) {
            v.setSellerId(session.getUserId());
        }
        v.setBrand(brand);
        v.setModel(model);
        v.setTitle(title.isEmpty() ? (brand + " " + model) : title);
        v.setYear(year);
        v.setPricePkr(price);
        v.setMileageKm(mileage);
        v.setEngineCc(engine.isEmpty() ? "1500 cc" : engine);
        v.setFuelType(spFuel.getSelectedItem().toString());
        v.setTransmission(spTrans.getSelectedItem().toString());
        v.setCategory(spCategory.getSelectedItem().toString());
        v.setConditionLabel(spCondition.getSelectedItem().toString());
        String resolvedCity = city.isEmpty() ? "Lahore" : city;
        v.setCity(resolvedCity);
        v.setLocationDetail(locDetail.isEmpty() ? resolvedCity : locDetail);
        v.setLatitude(resolvedLat);
        v.setLongitude(resolvedLon);
        v.setDescription(desc.isEmpty() ? "Verified seller listing on AutoVista." : desc);
        v.setImageResName(selectedResName);
        v.setImageUri(selectedImageUris.isEmpty() ? selectedImageUri : selectedImageUris.get(0));

        if (editingVehicle != null) {
            if (db.updateVehicleByOwner(v, session.getUserId(), session.isAdmin())) {
                db.replaceVehicleImages(v.getId(), selectedImageUris, selectedResName);
                Toast.makeText(this, "Vehicle updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update vehicle", Toast.LENGTH_SHORT).show();
            }
        } else {
            v.setApprovalStatus(Vehicle.APPROVAL_PENDING);
            v.setListingStatus(Vehicle.STATUS_ACTIVE);
            long newId = db.insertVehicle(v);
            if (newId > 0) {
                if (!selectedImageUris.isEmpty()) {
                    db.replaceVehicleImages(newId, selectedImageUris, selectedResName);
                }
                Toast.makeText(this, "Vehicle submitted for Admin approval!", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save vehicle", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String text(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
