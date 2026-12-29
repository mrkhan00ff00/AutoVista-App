package com.automarket.app.utils;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.automarket.app.R;
import com.automarket.app.models.User;

import java.text.NumberFormat;
import java.util.Locale;

public final class FormatUtils {
    // Standard PKR per USD reference rate used alongside live Frankfurter USD->EUR/GBP/JPY/AUD cross rates
    public static final double PKR_PER_USD_REFERENCE = 278.5;

    private FormatUtils() {}

    public static String formatPkr(long pricePkr) {
        if (pricePkr >= 10_000_000L) {
            double crores = pricePkr / 10_000_000.0;
            return String.format(Locale.US, "PKR %.2f Crore", crores);
        } else if (pricePkr >= 100_000L) {
            double lacs = pricePkr / 100_000.0;
            return String.format(Locale.US, "PKR %.1f Lacs", lacs);
        }
        return "PKR " + NumberFormat.getNumberInstance(Locale.US).format(pricePkr);
    }

    public static String formatPkrExact(long pricePkr) {
        return "PKR " + NumberFormat.getNumberInstance(Locale.US).format(pricePkr);
    }

    public static String formatMileage(int mileageKm) {
        if (mileageKm <= 0) return "0 km (New)";
        return NumberFormat.getNumberInstance(Locale.US).format(mileageKm) + " km";
    }

    public static int getDrawableResId(Context context, String resName) {
        if (resName == null || resName.trim().isEmpty()) {
            return R.drawable.toyota_corolla;
        }
        String clean = resName.trim().toLowerCase(Locale.US);
        int dotIdx = clean.indexOf('.');
        if (dotIdx > 0) clean = clean.substring(0, dotIdx);
        int id = context.getResources().getIdentifier(clean, "drawable", context.getPackageName());
        return id != 0 ? id : R.drawable.toyota_corolla;
    }

    public static void loadVehicleImage(Context context, ImageView target, String imageUri, String imageResName) {
        if (imageUri != null && !imageUri.trim().isEmpty()) {
            try {
                target.setImageURI(null);
                target.setImageURI(Uri.parse(imageUri));
                if (target.getDrawable() != null) {
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        target.setImageResource(getDrawableResId(context, imageResName));
    }

    public static int getRoleAvatarRes(String role) {
        if (SessionManager.ROLE_GUEST.equalsIgnoreCase(role)) {
            return R.drawable.ic_avatar_guest;
        }
        if (User.ROLE_ADMIN.equalsIgnoreCase(role)) {
            return R.drawable.ic_avatar_admin;
        }
        if (User.ROLE_SELLER.equalsIgnoreCase(role)) {
            return R.drawable.ic_avatar_seller;
        }
        return R.drawable.ic_avatar_buyer;
    }

    public static void loadUserAvatar(Context context, ImageView target, String avatarUri, String role) {
        if (!SessionManager.ROLE_GUEST.equalsIgnoreCase(role)
                && avatarUri != null && !avatarUri.trim().isEmpty()) {
            try {
                target.setImageURI(null);
                target.setImageURI(Uri.parse(avatarUri));
                if (target.getDrawable() != null) {
                    target.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        target.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        target.setImageResource(getRoleAvatarRes(role));
    }

    public static void styleStatusBadge(Context context, TextView badge, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.US);
        int textColorRes;
        int bgColorRes;

        if ("APPROVED".equals(normalized)
                || "ACTIVE".equals(normalized)
                || "ACCEPTED".equals(normalized)
                || "CONFIRMED".equals(normalized)
                || "COMPLETED".equals(normalized)
                || "REPLIED".equals(normalized)
                || "RESOLVED".equals(normalized)) {
            textColorRes = R.color.status_success;
            bgColorRes = R.color.status_success_bg;
        } else if ("PENDING".equals(normalized)
                || "UNDER REVIEW".equals(normalized)
                || "OPEN".equals(normalized)) {
            textColorRes = R.color.status_warning;
            bgColorRes = R.color.status_warning_bg;
        } else if ("PURCHASE REQUEST".equals(normalized) || "SENT".equals(normalized)) {
            textColorRes = R.color.status_info;
            bgColorRes = R.color.status_info_bg;
        } else if ("REJECTED".equals(normalized)
                || "SOLD".equals(normalized)
                || "SUSPENDED".equals(normalized)
                || "DECLINED".equals(normalized)
                || "CANCELLED".equals(normalized)
                || "INACTIVE".equals(normalized)) {
            textColorRes = R.color.status_error;
            bgColorRes = R.color.status_error_bg;
        } else {
            textColorRes = R.color.status_neutral;
            bgColorRes = R.color.status_neutral_bg;
        }

        badge.setText(status == null || status.trim().isEmpty() ? "Active" : status);
        badge.setTextColor(ContextCompat.getColor(context, textColorRes));
        badge.setBackgroundResource(R.drawable.bg_status_pill);
        Drawable bg = badge.getBackground();
        if (bg != null) {
            Drawable wrapped = DrawableCompat.wrap(bg.mutate());
            DrawableCompat.setTint(wrapped, ContextCompat.getColor(context, bgColorRes));
            badge.setBackground(wrapped);
        }
    }
}
