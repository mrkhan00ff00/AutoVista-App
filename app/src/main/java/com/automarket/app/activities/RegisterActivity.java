package com.automarket.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.automarket.app.R;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.User;
import com.automarket.app.utils.AuthGate;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private TextInputLayout tilName, tilEmail, tilPhone, tilCity, tilPass, tilConfirm;
    private TextInputEditText etName, etEmail, etPhone, etCity, etPass, etConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = AutoMarketDbHelper.getInstance(this);
        session = new SessionManager(this);

        tilName = findViewById(R.id.tilRegName);
        tilEmail = findViewById(R.id.tilRegEmail);
        tilPhone = findViewById(R.id.tilRegPhone);
        tilCity = findViewById(R.id.tilRegCity);
        tilPass = findViewById(R.id.tilRegPassword);
        tilConfirm = findViewById(R.id.tilRegConfirmPassword);

        etName = findViewById(R.id.etRegName);
        etEmail = findViewById(R.id.etRegEmail);
        etPhone = findViewById(R.id.etRegPhone);
        etCity = findViewById(R.id.etRegCity);
        etPass = findViewById(R.id.etRegPassword);
        etConfirm = findViewById(R.id.etRegConfirmPassword);

        findViewById(R.id.btnBackRegister).setOnClickListener(v -> finish());
        findViewById(R.id.tvBackToLogin).setOnClickListener(v -> {
            Intent loginIntent = new Intent(RegisterActivity.this, LoginActivity.class);
            if (getIntent() != null) {
                String action = getIntent().getStringExtra(AuthGate.EXTRA_PENDING_ACTION);
                long vehicleId = getIntent().getLongExtra(AuthGate.EXTRA_PENDING_VEHICLE_ID, -1L);
                if (action != null) loginIntent.putExtra(AuthGate.EXTRA_PENDING_ACTION, action);
                if (vehicleId > 0) loginIntent.putExtra(AuthGate.EXTRA_PENDING_VEHICLE_ID, vehicleId);
            }
            startActivity(loginIntent);
            finish();
        });
        findViewById(R.id.btnRegister).setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilPass.setError(null);
        tilConfirm.setError(null);

        String name = getText(etName);
        String email = getText(etEmail);
        String phone = getText(etPhone);
        String city = getText(etCity);
        String pass = etPass.getText() != null ? etPass.getText().toString() : "";
        String confirm = etConfirm.getText() != null ? etConfirm.getText().toString() : "";

        if (name.length() < 2) {
            tilName.setError("Enter your full name");
            return;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            return;
        }
        if (phone.isEmpty()) {
            tilPhone.setError("Enter your phone number");
            return;
        }
        if (pass.length() < 6) {
            tilPass.setError(getString(R.string.err_password_short));
            return;
        }
        if (!pass.equals(confirm)) {
            tilConfirm.setError(getString(R.string.err_password_mismatch));
            return;
        }

        long result = db.registerUser(name, email, phone, city.isEmpty() ? "Lahore" : city, pass, User.ROLE_BUYER);
        if (result == -1) {
            tilEmail.setError("An account with this email already exists");
            return;
        }
        if (result <= 0) {
            Toast.makeText(this, "Could not register account", Toast.LENGTH_SHORT).show();
            return;
        }

        User newUser = db.getUserById(result);
        if (newUser != null) {
            session.createSession(newUser);
            Toast.makeText(this, "Welcome to AutoVista, " + newUser.getFullName() + "!", Toast.LENGTH_SHORT).show();
            AuthGate.dispatchPostAuth(this, getIntent());
        } else {
            Toast.makeText(this, "Account created! Please login.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        }
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
