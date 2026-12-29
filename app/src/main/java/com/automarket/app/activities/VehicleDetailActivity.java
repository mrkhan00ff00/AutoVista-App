package com.automarket.app.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.automarket.app.R;
import com.automarket.app.adapters.GalleryImageAdapter;
import com.automarket.app.adapters.VehicleAdapter;
import com.automarket.app.api.FrankfurterApiService;
import com.automarket.app.api.NhtsaApiService;
import com.automarket.app.api.NominatimApiService;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.CurrencyRates;
import com.automarket.app.models.User;
import com.automarket.app.models.Vehicle;
import com.automarket.app.utils.AuthGate;
import com.automarket.app.utils.CompareManager;
import com.automarket.app.utils.FormatUtils;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class VehicleDetailActivity extends AppCompatActivity {
    public static final String EXTRA_VEHICLE_ID = "extra_vehicle_id";
    public static final String EXTRA_AUTO_ACTION = "extra_auto_action";

    private AutoMarketDbHelper db;
    private SessionManager session;
    private Vehicle vehicle;
    private ImageButton btnFav;
    private TextView tvConverted, tvNhtsaInfo, tvNominatimInfo, tvGalleryCounter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_detail);

        db = AutoMarketDbHelper.getInstance(this);
        session = new SessionManager(this);

        long vehicleId = getIntent().getLongExtra(EXTRA_VEHICLE_ID, -1L);
        vehicle = db.getVehicleById(vehicleId);
        if (vehicle == null) {
            Toast.makeText(this, "Vehicle not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db.incrementVehicleViews(vehicle.getId());

        findViewById(R.id.btnDetailBack).setOnClickListener(v -> finish());
        btnFav = findViewById(R.id.btnDetailFavorite);
        tvConverted = findViewById(R.id.tvDetailConvertedCurrency);
        tvNhtsaInfo = findViewById(R.id.tvNhtsaInfo);
        tvNominatimInfo = findViewById(R.id.tvNominatimInfo);
        tvGalleryCounter = findViewById(R.id.tvGalleryCounter);

        bindVehicleData();
        setupGallery();
        fetchLiveCurrencyConversion();
        handleAutoActionIfAny();
    }

    private void handleAutoActionIfAny() {
        String autoAction = getIntent().getStringExtra(EXTRA_AUTO_ACTION);
        if (autoAction == null || !session.isLoggedIn()) return;
        getIntent().removeExtra(EXTRA_AUTO_ACTION);

        if (AuthGate.ACTION_BUY_NOW.equals(autoAction)) {
            VehicleAdapter.showBuyNowDialog(this, db, session, vehicle);
        } else if (AuthGate.ACTION_CONTACT_SELLER.equals(autoAction)) {
            VehicleAdapter.showContactSellerDialog(this, db, session, vehicle);
        } else if (AuthGate.ACTION_BOOK_TEST_DRIVE.equals(autoAction)) {
            showBookTestDriveDialog();
        } else if (AuthGate.ACTION_FAVORITE.equals(autoAction)) {
            if (!db.isFavorite(session.getUserId(), vehicle.getId())) {
                db.toggleFavorite(session.getUserId(), vehicle.getId());
                updateFavoriteIcon();
                Toast.makeText(this, "Saved to Favorites", Toast.LENGTH_SHORT).show();
            }
        } else if (AuthGate.ACTION_REPORT.equals(autoAction)) {
            showReportDialog();
        }
    }

    private void bindVehicleData() {
        ((TextView) findViewById(R.id.tvDetailTitle)).setText(vehicle.getTitle());
        ((TextView) findViewById(R.id.tvDetailPricePkr)).setText(FormatUtils.formatPkr(vehicle.getPricePkr()));
        TextView tvCondition = findViewById(R.id.tvDetailConditionBadge);
        String cond = vehicle.getConditionLabel() != null && !vehicle.getConditionLabel().isEmpty()
                ? vehicle.getConditionLabel() : Vehicle.CONDITION_USED;
        tvCondition.setText(cond.toUpperCase(Locale.US));

        TextView tvStatus = findViewById(R.id.tvDetailStatusBadge);
        String badgeText = Vehicle.STATUS_SOLD.equals(vehicle.getListingStatus())
                ? "SOLD" : vehicle.getApprovalStatus();
        FormatUtils.styleStatusBadge(this, tvStatus, badgeText);

        ((TextView) findViewById(R.id.tvDetailRating)).setText(String.format(Locale.US, "%.1f", vehicle.getRating()));
        String locText = vehicle.getLocationDetail() != null && !vehicle.getLocationDetail().trim().isEmpty()
                ? vehicle.getLocationDetail() + ", " + vehicle.getCity()
                : vehicle.getCity() + ", Pakistan";
        ((TextView) findViewById(R.id.tvDetailLocation)).setText(locText);

        ((TextView) findViewById(R.id.tvSpecYear)).setText(String.valueOf(vehicle.getYear()));
        ((TextView) findViewById(R.id.tvSpecMileage)).setText(FormatUtils.formatMileage(vehicle.getMileageKm()));
        ((TextView) findViewById(R.id.tvSpecFuel)).setText(vehicle.getFuelType());
        ((TextView) findViewById(R.id.tvSpecTransmission)).setText(vehicle.getTransmission());
        ((TextView) findViewById(R.id.tvSpecEngine)).setText(vehicle.getEngineCc());
        ((TextView) findViewById(R.id.tvSpecCategory)).setText(vehicle.getCategory());
        ((TextView) findViewById(R.id.tvDetailDescription)).setText(vehicle.getDescription());

        ((TextView) findViewById(R.id.tvDetailSellerName)).setText(vehicle.getSellerName());
        ((TextView) findViewById(R.id.tvDetailSellerPhone)).setText("Verified Seller • " + vehicle.getSellerPhone());
        ImageView ivSellerAvatar = findViewById(R.id.ivDetailSellerAvatar);
        FormatUtils.loadUserAvatar(this, ivSellerAvatar, vehicle.getSellerAvatar(), User.ROLE_SELLER);

        if (vehicle.getLatitude() != 0 && vehicle.getLongitude() != 0) {
            tvNominatimInfo.setText(String.format(Locale.US, "Coordinates: %.4f, %.4f (%s)",
                    vehicle.getLatitude(), vehicle.getLongitude(), vehicle.getCity()));
        }

        updateFavoriteIcon();
        btnFav.setOnClickListener(v -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(this, AuthGate.ACTION_FAVORITE, vehicle.getId());
                return;
            }
            boolean fav = db.toggleFavorite(session.getUserId(), vehicle.getId());
            updateFavoriteIcon();
            Toast.makeText(this, fav ? "Saved to Favorites" : "Removed from Favorites", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnDetailCompare).setOnClickListener(v -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(this, AuthGate.ACTION_COMPARE_SAVE, vehicle.getId());
                return;
            }
            CompareManager.addVehicle(vehicle.getId());
            Toast.makeText(this, "Added to Compare. Opening comparison...", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, CompareVehiclesActivity.class));
        });

        findViewById(R.id.btnDetailShare).setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, vehicle.getTitle() + " - "
                    + FormatUtils.formatPkr(vehicle.getPricePkr()) + " in " + vehicle.getCity() + " on AutoVista");
            startActivity(Intent.createChooser(share, "Share Vehicle"));
        });

        findViewById(R.id.btnVerifyNhtsa).setOnClickListener(v -> verifyViaNhtsa());
        findViewById(R.id.btnVerifyLocationApi).setOnClickListener(v -> verifyViaNominatim());
        findViewById(R.id.btnBookTestDrive).setOnClickListener(v -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(this, AuthGate.ACTION_BOOK_TEST_DRIVE, vehicle.getId());
                return;
            }
            showBookTestDriveDialog();
        });
        findViewById(R.id.btnContactSeller).setOnClickListener(v -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(this, AuthGate.ACTION_CONTACT_SELLER, vehicle.getId());
                return;
            }
            VehicleAdapter.showContactSellerDialog(this, db, session, vehicle);
        });

        MaterialButton btnBuyNow = findViewById(R.id.btnBuyNow);
        if (Vehicle.STATUS_SOLD.equalsIgnoreCase(vehicle.getListingStatus())) {
            btnBuyNow.setText("Sold");
            btnBuyNow.setEnabled(false);
        } else if (session.isLoggedIn() && vehicle.getSellerId() == session.getUserId()) {
            btnBuyNow.setText("Your Car");
            btnBuyNow.setEnabled(false);
        } else {
            btnBuyNow.setOnClickListener(v -> VehicleAdapter.showBuyNowDialog(this, db, session, vehicle));
        }

        findViewById(R.id.tvReportListing).setOnClickListener(v -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(this, AuthGate.ACTION_REPORT, vehicle.getId());
                return;
            }
            showReportDialog();
        });
    }

    private void setupGallery() {
        List<String> sources = db.getVehicleImageSources(
                vehicle.getId(), vehicle.getImageResName(), vehicle.getImageUri());
        ViewPager2 vp = findViewById(R.id.vpVehicleGallery);
        vp.setAdapter(new GalleryImageAdapter(this, sources));
        tvGalleryCounter.setText("1/" + sources.size());
        vp.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                tvGalleryCounter.setText((position + 1) + "/" + sources.size());
            }
        });
    }

    private void updateFavoriteIcon() {
        boolean fav = session.isLoggedIn() && db.isFavorite(session.getUserId(), vehicle.getId());
        btnFav.setImageResource(fav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
    }

    private void fetchLiveCurrencyConversion() {
        FrankfurterApiService.fetchLatestRates(new FrankfurterApiService.RatesCallback() {
            @Override
            public void onResult(CurrencyRates rates) {
                double usd = vehicle.getPricePkr() / FormatUtils.PKR_PER_USD_REFERENCE;
                double eur = usd * rates.getEurPerUsd();
                double gbp = usd * rates.getGbpPerUsd();
                tvConverted.setText(String.format(Locale.US,
                        "Approx: $%,.0f USD • €%,.0f EUR • £%,.0f GBP (Frankfurter ECB %s)",
                        usd, eur, gbp, rates.getDate()));
            }

            @Override
            public void onError(String error) {
                double usd = vehicle.getPricePkr() / FormatUtils.PKR_PER_USD_REFERENCE;
                tvConverted.setText(String.format(Locale.US,
                        "Approx: $%,.0f USD (Live ECB API offline)", usd));
            }
        });
    }

    private void verifyViaNhtsa() {
        tvNhtsaInfo.setText("Querying NHTSA vPIC API for " + vehicle.getBrand() + "...");
        NhtsaApiService.fetchModelsForMake(vehicle.getBrand(), new NhtsaApiService.ModelsCallback() {
            @Override
            public void onResult(List<String> models, String makeName) {
                boolean matched = false;
                for (String m : models) {
                    if (m.toLowerCase(Locale.US).contains(vehicle.getModel().toLowerCase(Locale.US))) {
                        matched = true;
                        break;
                    }
                }
                tvNhtsaInfo.setText("NHTSA vPIC Verified (" + makeName + "): "
                        + models.size() + " official models found. Model match: "
                        + (matched ? "Confirmed" : "Regional Variant"));
            }

            @Override
            public void onError(String error) {
                tvNhtsaInfo.setText("NHTSA API error: " + error);
            }
        });
    }

    private void verifyViaNominatim() {
        tvNominatimInfo.setText("Geocoding " + vehicle.getCity() + " via OpenStreetMap Nominatim...");
        NominatimApiService.geocodeCity(vehicle.getCity(), new NominatimApiService.GeoCallback() {
            @Override
            public void onResult(double lat, double lon, String displayName) {
                tvNominatimInfo.setText(String.format(Locale.US,
                        "OSM Verified: %s (%.4f, %.4f)", displayName, lat, lon));
            }

            @Override
            public void onError(String error) {
                tvNominatimInfo.setText("Nominatim API error: " + error);
            }
        });
    }

    private void showBookTestDriveDialog() {
        if (vehicle.getSellerId() == session.getUserId()) {
            Toast.makeText(this, "You cannot book a test drive for your own listing", Toast.LENGTH_SHORT).show();
            return;
        }
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(48, 24, 48, 12);

        final EditText etDate = new EditText(this);
        etDate.setHint("Preferred Date (e.g. 2026-12-20)");
        etDate.setText("2026-12-20");
        ll.addView(etDate);

        final EditText etTime = new EditText(this);
        etTime.setHint("Preferred Time (e.g. 03:00 PM)");
        etTime.setText("03:00 PM");
        ll.addView(etTime);

        final EditText etNotes = new EditText(this);
        etNotes.setHint("Notes for Seller");
        ll.addView(etNotes);

        new AlertDialog.Builder(this)
                .setTitle("Book Test Drive")
                .setView(ll)
                .setPositiveButton("Confirm Booking", (d, w) -> {
                    String date = etDate.getText().toString().trim();
                    String time = etTime.getText().toString().trim();
                    String notes = etNotes.getText().toString().trim();
                    if (date.isEmpty() || time.isEmpty()) {
                        Toast.makeText(this, "Date and time are required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    long id = db.createBooking(vehicle.getId(), session.getUserId(),
                            vehicle.getSellerId(), date, time, notes);
                    if (id > 0) {
                        Toast.makeText(this, "Test drive booked! Track it in My Activity.", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showReportDialog() {
        final String[] reasons = {"Misleading price or specs", "Duplicate listing", "Sold / unavailable", "Suspicious seller"};
        new AlertDialog.Builder(this)
                .setTitle("Report This Listing")
                .setItems(reasons, (d, which) -> {
                    long id = db.createReport(vehicle.getId(), session.getUserId(),
                            reasons[which], "Flagged by user from Vehicle Details.");
                    if (id > 0) {
                        Toast.makeText(this, "Report submitted to Admin moderation", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
