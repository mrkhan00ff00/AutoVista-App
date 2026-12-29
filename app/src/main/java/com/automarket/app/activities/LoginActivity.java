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

public class LoginActivity extends AppCompatActivity {

    private static final String DEMO_EMAIL = "abc123@gmail.com";
    private static final String DEMO_PASS = "12345";

    private AutoMarketDbHelper db;
    private SessionManager session;
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = AutoMarketDbHelper.getInstance(this);
        session = new SessionManager(this);

        tilEmail = findViewById(R.id.tilLoginEmail);
        tilPassword = findViewById(R.id.tilLoginPassword);
        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);

        findViewById(R.id.btnBackLogin).setOnClickListener(v -> finish());
        findViewById(R.id.tvContinueGuest).setOnClickListener(v -> finish());

        findViewById(R.id.btnLogin).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.btnDemoAccount).setOnClickListener(v ->
                performCredentialLogin(DEMO_EMAIL, DEMO_PASS));

        findViewById(R.id.tvForgotPassword).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class)));

        findViewById(R.id.tvGoRegister).setOnClickListener(v -> {
            Intent regIntent = new Intent(LoginActivity.this, RegisterActivity.class);
            if (getIntent() != null) {
                String action = getIntent().getStringExtra(AuthGate.EXTRA_PENDING_ACTION);
                long vehicleId = getIntent().getLongExtra(AuthGate.EXTRA_PENDING_VEHICLE_ID, -1L);
                if (action != null) regIntent.putExtra(AuthGate.EXTRA_PENDING_ACTION, action);
                if (vehicleId > 0) regIntent.putExtra(AuthGate.EXTRA_PENDING_VEHICLE_ID, vehicleId);
            }
            startActivity(regIntent);
        });
    }

    private void attemptLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String identifier = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (identifier.length() < 3
                || (identifier.contains("@") && !Patterns.EMAIL_ADDRESS.matcher(identifier).matches())) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            return;
        }
        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.err_required));
            return;
        }

        performCredentialLogin(identifier, password);
    }

    private void performCredentialLogin(String email, String password) {
        User user = db.authenticateAnyUser(email, password);
        if (user == null) {
            Toast.makeText(this, R.string.err_auth_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!user.isActive()) {
            Toast.makeText(this, R.string.err_account_suspended, Toast.LENGTH_LONG).show();
            return;
        }

        session.createSession(user);
        session.setMarketplacePreviewMode(User.ROLE_ADMIN.equalsIgnoreCase(user.getRole()));
        Toast.makeText(this, "Welcome, " + user.getFullName(), Toast.LENGTH_SHORT).show();
        AuthGate.dispatchPostAuth(this, getIntent());
    }
}
