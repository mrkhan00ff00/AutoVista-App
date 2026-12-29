package com.automarket.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Patterns;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.automarket.app.R;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.User;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Random;

public class ForgotPasswordActivity extends AppCompatActivity {

    private AutoMarketDbHelper db;
    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private MaterialCardView cardStatus;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        db = AutoMarketDbHelper.getInstance(this);
        tilEmail = findViewById(R.id.tilForgotEmail);
        etEmail = findViewById(R.id.etForgotEmail);
        cardStatus = findViewById(R.id.cardRecoveryStatus);
        tvStatus = findViewById(R.id.tvRecoveryStatus);

        findViewById(R.id.btnBackForgot).setOnClickListener(v -> finish());
        findViewById(R.id.btnVerifyRecovery).setOnClickListener(v -> startRecovery());
    }

    private void startRecovery() {
        tilEmail.setError(null);
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            return;
        }

        User user = db.getUserByEmail(email);
        if (user == null || User.ROLE_ADMIN.equalsIgnoreCase(user.getRole())) {
            tilEmail.setError("No recoverable user account found for this email");
            return;
        }

        int code = 100000 + new Random().nextInt(900000);
        cardStatus.setVisibility(View.VISIBLE);
        tvStatus.setText("Account verified! Simulated recovery token #" + code
                + " issued for " + user.getEmail() + ". Redirecting to Reset Password...");
        Toast.makeText(this, "Account verified for recovery", Toast.LENGTH_SHORT).show();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
            intent.putExtra(ResetPasswordActivity.EXTRA_EMAIL, user.getEmail());
            startActivity(intent);
            finish();
        }, 1200);
    }
}
