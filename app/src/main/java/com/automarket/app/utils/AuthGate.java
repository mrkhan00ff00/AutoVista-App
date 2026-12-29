package com.automarket.app.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import com.automarket.app.R;
import com.automarket.app.activities.BecomeSellerActivity;
import com.automarket.app.activities.CompareVehiclesActivity;
import com.automarket.app.activities.LoginActivity;
import com.automarket.app.activities.MainActivity;
import com.automarket.app.activities.RegisterActivity;
import com.automarket.app.activities.VehicleDetailActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class AuthGate {
    public static final String EXTRA_PENDING_ACTION = "extra_pending_action";
    public static final String EXTRA_PENDING_VEHICLE_ID = "extra_pending_vehicle_id";

    public static final String ACTION_BUY_NOW = "BUY_NOW";
    public static final String ACTION_CONTACT_SELLER = "CONTACT_SELLER";
    public static final String ACTION_BOOK_TEST_DRIVE = "BOOK_TEST_DRIVE";
    public static final String ACTION_FAVORITE = "FAVORITE";
    public static final String ACTION_COMPARE_SAVE = "COMPARE_SAVE";
    public static final String ACTION_REPORT = "REPORT";
    public static final String ACTION_BECOME_SELLER = "BECOME_SELLER";
    public static final String ACTION_OPEN_FAVORITES = "OPEN_FAVORITES";
    public static final String ACTION_OPEN_ACTIVITY = "OPEN_ACTIVITY";
    public static final String ACTION_OPEN_BOOKINGS = "OPEN_BOOKINGS";
    public static final String ACTION_OPEN_PROFILE = "OPEN_PROFILE";

    private AuthGate() {}

    public static void promptLogin(Context context, String pendingAction, long vehicleId) {
        new MaterialAlertDialogBuilder(context)
                .setIcon(R.drawable.ic_automarket_logo)
                .setTitle(R.string.guest_login_prompt_msg)
                .setMessage(R.string.guest_login_prompt_sub)
                .setPositiveButton(R.string.btn_login, (dialog, which) -> {
                    Intent intent = new Intent(context, LoginActivity.class);
                    if (pendingAction != null) intent.putExtra(EXTRA_PENDING_ACTION, pendingAction);
                    if (vehicleId > 0) intent.putExtra(EXTRA_PENDING_VEHICLE_ID, vehicleId);
                    context.startActivity(intent);
                })
                .setNeutralButton(R.string.btn_register, (dialog, which) -> {
                    Intent intent = new Intent(context, RegisterActivity.class);
                    if (pendingAction != null) intent.putExtra(EXTRA_PENDING_ACTION, pendingAction);
                    if (vehicleId > 0) intent.putExtra(EXTRA_PENDING_VEHICLE_ID, vehicleId);
                    context.startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public static void dispatchPostAuth(Activity currentActivity, Intent sourceIntent) {
        String pendingAction = sourceIntent != null ? sourceIntent.getStringExtra(EXTRA_PENDING_ACTION) : null;
        long pendingVehicleId = sourceIntent != null ? sourceIntent.getLongExtra(EXTRA_PENDING_VEHICLE_ID, -1L) : -1L;

        Intent mainIntent = new Intent(currentActivity, MainActivity.class);
        mainIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        if (ACTION_BECOME_SELLER.equals(pendingAction)) {
            currentActivity.startActivity(mainIntent);
            currentActivity.startActivity(new Intent(currentActivity, BecomeSellerActivity.class));
            currentActivity.finish();
            return;
        }

        if (ACTION_COMPARE_SAVE.equals(pendingAction)) {
            if (pendingVehicleId > 0) CompareManager.addVehicle(pendingVehicleId);
            currentActivity.startActivity(mainIntent);
            currentActivity.startActivity(new Intent(currentActivity, CompareVehiclesActivity.class));
            currentActivity.finish();
            return;
        }

        if ((ACTION_BUY_NOW.equals(pendingAction)
                || ACTION_CONTACT_SELLER.equals(pendingAction)
                || ACTION_BOOK_TEST_DRIVE.equals(pendingAction)
                || ACTION_FAVORITE.equals(pendingAction)
                || ACTION_REPORT.equals(pendingAction))
                && pendingVehicleId > 0) {
            currentActivity.startActivity(mainIntent);
            Intent detail = new Intent(currentActivity, VehicleDetailActivity.class);
            detail.putExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, pendingVehicleId);
            detail.putExtra(VehicleDetailActivity.EXTRA_AUTO_ACTION, pendingAction);
            currentActivity.startActivity(detail);
            currentActivity.finish();
            return;
        }

        if (pendingAction != null) {
            mainIntent.putExtra(EXTRA_PENDING_ACTION, pendingAction);
        }
        currentActivity.startActivity(mainIntent);
        currentActivity.finish();
    }
}
