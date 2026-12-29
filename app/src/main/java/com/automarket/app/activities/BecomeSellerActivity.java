package com.automarket.app.activities;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.automarket.app.R;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.SellerApplication;
import com.automarket.app.models.User;
import com.automarket.app.utils.FormatUtils;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class BecomeSellerActivity extends AppCompatActivity {

    private AutoMarketDbHelper db;
    private SessionManager session;

    private MaterialCardView cardStatus;
    private TextView tvStatusBadge, tvStatusDetail, tvAdminNote;
    private LinearLayout llForm;

    private TextInputLayout tilName, tilEmail, tilPhone, tilCity, tilAddress, tilBusiness;
    private TextInputEditText etName, etEmail, etPhone, etCity, etAddress, etBusiness, etContact, etVerification;
    private RadioButton rbDealership;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_become_seller);

        db = AutoMarketDbHelper.getInstance(this);
        session = new SessionManager(this);

        if (!session.isLoggedIn()) {
            Toast.makeText(this, R.string.guest_login_prompt_msg, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cardStatus = findViewById(R.id.cardSellerAppStatus);
        tvStatusBadge = findViewById(R.id.tvSellerAppStatusBadge);
        tvStatusDetail = findViewById(R.id.tvSellerAppStatusDetail);
        tvAdminNote = findViewById(R.id.tvSellerAppAdminNote);
        llForm = findViewById(R.id.llSellerAppForm);

        tilName = findViewById(R.id.tilAppName);
        tilEmail = findViewById(R.id.tilAppEmail);
        tilPhone = findViewById(R.id.tilAppPhone);
        tilCity = findViewById(R.id.tilAppCity);
        tilAddress = findViewById(R.id.tilAppAddress);
        tilBusiness = findViewById(R.id.tilAppBusinessName);

        etName = findViewById(R.id.etAppName);
        etEmail = findViewById(R.id.etAppEmail);
        etPhone = findViewById(R.id.etAppPhone);
        etCity = findViewById(R.id.etAppCity);
        etAddress = findViewById(R.id.etAppAddress);
        etBusiness = findViewById(R.id.etAppBusinessName);
        etContact = findViewById(R.id.etAppContactDetails);
        etVerification = findViewById(R.id.etAppVerification);
        rbDealership = findViewById(R.id.rbAppDealership);

        findViewById(R.id.btnBackBecomeSeller).setOnClickListener(v -> finish());
        findViewById(R.id.btnSubmitSellerApp).setOnClickListener(v -> submitApplication());

        prefillUser();
        refreshStatus();
    }

    private void prefillUser() {
        User u = db.getUserById(session.getUserId());
        if (u != null) {
            etName.setText(u.getFullName());
            etEmail.setText(u.getEmail());
            etPhone.setText(u.getPhone());
            etCity.setText(u.getCity());
        }
    }

    private void refreshStatus() {
        User currentUser = db.getUserById(session.getUserId());
        if (currentUser != null && User.ROLE_SELLER.equalsIgnoreCase(currentUser.getRole())) {
            session.updateRole(User.ROLE_SELLER);
            cardStatus.setVisibility(View.VISIBLE);
            FormatUtils.styleStatusBadge(this, tvStatusBadge, "APPROVED");
            tvStatusDetail.setText("Your Seller account is active! Return to the home dashboard to access Seller Inventory, Add Car, Inquiries & Bookings.");
            llForm.setVisibility(View.GONE);
            return;
        }

        SellerApplication latest = db.getLatestSellerApplicationForUser(session.getUserId());
        if (latest == null) {
            cardStatus.setVisibility(View.GONE);
            llForm.setVisibility(View.VISIBLE);
            return;
        }

        cardStatus.setVisibility(View.VISIBLE);
        String st = latest.getApplicationStatus();
        if (SellerApplication.STATUS_PENDING.equalsIgnoreCase(st)) {
            FormatUtils.styleStatusBadge(this, tvStatusBadge, "UNDER REVIEW");
            tvStatusDetail.setText("Submitted on " + latest.getCreatedAt()
                    + " (" + latest.getSellerType()
                    + (latest.getBusinessName().isEmpty() ? "" : " • " + latest.getBusinessName())
                    + ").\nOur Admin team is reviewing your application.");
            tvAdminNote.setVisibility(View.GONE);
            llForm.setVisibility(View.GONE);
        } else if (SellerApplication.STATUS_REJECTED.equalsIgnoreCase(st)) {
            FormatUtils.styleStatusBadge(this, tvStatusBadge, "REJECTED");
            tvStatusDetail.setText("Your previous application (" + latest.getCreatedAt() + ") was not approved. Update your details below to resubmit.");
            if (latest.getAdminResponse() != null && !latest.getAdminResponse().isEmpty()) {
                tvAdminNote.setVisibility(View.VISIBLE);
                tvAdminNote.setText("Admin feedback: " + latest.getAdminResponse());
            } else {
                tvAdminNote.setVisibility(View.GONE);
            }
            llForm.setVisibility(View.VISIBLE);
        } else {
            FormatUtils.styleStatusBadge(this, tvStatusBadge, "APPROVED");
            tvStatusDetail.setText("Your Seller application was approved!");
            llForm.setVisibility(View.GONE);
        }
    }

    private void submitApplication() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilCity.setError(null);
        tilAddress.setError(null);
        tilBusiness.setError(null);

        String name = text(etName);
        String email = text(etEmail);
        String phone = text(etPhone);
        String city = text(etCity);
        String address = text(etAddress);
        String business = text(etBusiness);
        String contact = text(etContact);
        String verify = text(etVerification);
        boolean isDealer = rbDealership.isChecked();

        if (name.length() < 2) {
            tilName.setError("Enter your full name");
            return;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            return;
        }
        if (phone.length() < 7) {
            tilPhone.setError("Enter a valid contact phone number");
            return;
        }
        if (city.isEmpty()) {
            tilCity.setError("Enter your city");
            return;
        }
        if (address.length() < 5) {
            tilAddress.setError("Enter your complete address or showroom location");
            return;
        }
        if (isDealer && business.isEmpty()) {
            tilBusiness.setError("Enter dealership / showroom name");
            return;
        }

        SellerApplication app = new SellerApplication();
        app.setUserId(session.getUserId());
        app.setFullName(name);
        app.setEmail(email);
        app.setPhone(phone);
        app.setCity(city);
        app.setAddress(address);
        app.setSellerType(isDealer ? SellerApplication.TYPE_DEALERSHIP : SellerApplication.TYPE_INDIVIDUAL);
        app.setBusinessName(business);
        app.setContactDetails(contact.isEmpty() ? phone : contact);
        app.setVerificationInfo(verify);

        long id = db.submitSellerApplication(app);
        if (id > 0) {
            Toast.makeText(this, "Seller application submitted! Pending Admin review.", Toast.LENGTH_LONG).show();
            refreshStatus();
        } else {
            Toast.makeText(this, "Could not submit application", Toast.LENGTH_SHORT).show();
        }
    }

    private String text(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
