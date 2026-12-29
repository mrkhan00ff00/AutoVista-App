package com.automarket.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.automarket.app.R;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.User;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AdminLoginActivity extends AppCompatActivity {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        db = AutoMarketDbHelper.getInstance(this);
        session = new SessionManager(this);

        tilEmail = findViewById(R.id.tilAdminEmail);
        tilPassword = findViewById(R.id.tilAdminPassword);
        etEmail = findViewById(R.id.etAdminEmail);
        etPassword = findViewById(R.id.etAdminPassword);

        findViewById(R.id.btnBackAdminLogin).setOnClickListener(v -> finish());
        findViewById(R.id.btnAdminCancel).setOnClickListener(v -> finish());
        findViewById(R.id.btnAdminLogin).setOnClickListener(v -> attemptAdminLogin());
    }

    private void attemptAdminLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            return;
        }
        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.err_required));
            return;
        }

        User adminUser = db.authenticateUser(email, password, User.ROLE_ADMIN);
        if (adminUser == null) {
            tilPassword.setError(getString(R.string.err_admin_auth_failed));
            Toast.makeText(this, R.string.err_admin_auth_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!adminUser.isActive()) {
            Toast.makeText(this, R.string.err_account_suspended, Toast.LENGTH_LONG).show();
            return;
        }

        session.createSession(adminUser);
        session.setMarketplacePreviewMode(false);
        Toast.makeText(this, "Welcome, " + adminUser.getFullName(), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(AdminLoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
