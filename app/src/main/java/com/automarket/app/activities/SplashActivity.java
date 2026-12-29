package com.automarket.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.automarket.app.R;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SessionManager session = new SessionManager(this);
        AppCompatDelegate.setDefaultNightMode(session.isNightMode()
                ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize SQLite database and seeded sample listings in background/ready state
        AutoMarketDbHelper.getInstance(this).getReadableDatabase();

        // Always open MainActivity directly: Guests browse public marketplace, authenticated users restore their role
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent next = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(next);
            finish();
        }, 1400);
    }
}
