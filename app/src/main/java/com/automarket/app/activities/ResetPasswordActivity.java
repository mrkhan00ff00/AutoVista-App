package com.automarket.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.automarket.app.R;
import com.automarket.app.database.AutoMarketDbHelper;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ResetPasswordActivity extends AppCompatActivity {
    public static final String EXTRA_EMAIL = "extra_email";

    private AutoMarketDbHelper db;
    private String targetEmail;
    private TextInputLayout tilPass, tilConfirm;
    private TextInputEditText etPass, etConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        db = AutoMarketDbHelper.getInstance(this);
        targetEmail = getIntent().getStringExtra(EXTRA_EMAIL);
        if (targetEmail == null || targetEmail.isEmpty()) {
            Toast.makeText(this, "Missing recovery email", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvTarget = findViewById(R.id.tvResetEmailTarget);
        tvTarget.setText("Resetting password for: " + targetEmail);

        tilPass = findViewById(R.id.tilNewPassword);
        tilConfirm = findViewById(R.id.tilConfirmNewPassword);
        etPass = findViewById(R.id.etNewPassword);
        etConfirm = findViewById(R.id.etConfirmNewPassword);

        findViewById(R.id.btnBackReset).setOnClickListener(v -> finish());
        findViewById(R.id.btnSaveResetPassword).setOnClickListener(v -> saveNewPassword());
    }

    private void saveNewPassword() {
        tilPass.setError(null);
        tilConfirm.setError(null);

        String pass = etPass.getText() != null ? etPass.getText().toString() : "";
        String confirm = etConfirm.getText() != null ? etConfirm.getText().toString() : "";

        if (pass.length() < 6) {
            tilPass.setError(getString(R.string.err_password_short));
            return;
        }
        if (!pass.equals(confirm)) {
            tilConfirm.setError(getString(R.string.err_password_mismatch));
            return;
        }

        if (db.updatePasswordByEmail(targetEmail, pass)) {
            Toast.makeText(this, "Password updated successfully. Please login.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Failed to update password", Toast.LENGTH_SHORT).show();
        }
    }
}
