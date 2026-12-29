package com.automarket.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.automarket.app.models.User;

public class SessionManager {
    public static final String ROLE_GUEST = "GUEST";

    private static final String PREF_NAME = "AutoVistaSession";
    private static final String KEY_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_NAME = "full_name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";
    private static final String KEY_AVATAR_URI = "avatar_uri";
    private static final String KEY_NIGHT_MODE = "night_mode";
    private static final String KEY_CURRENCY = "currency";
    private static final String KEY_MARKETPLACE_PREVIEW = "marketplace_preview";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void createSession(User user) {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putLong(KEY_USER_ID, user.getId())
                .putString(KEY_NAME, user.getFullName())
                .putString(KEY_EMAIL, user.getEmail())
                .putString(KEY_ROLE, user.getRole())
                .putString(KEY_AVATAR_URI, user.getAvatarUri())
                .putBoolean(KEY_MARKETPLACE_PREVIEW, false)
                .apply();
    }

    public void updateUserProfile(String fullName) {
        prefs.edit().putString(KEY_NAME, fullName).apply();
    }

    public void updateRole(String newRole) {
        if (newRole != null && !newRole.isEmpty()) {
            prefs.edit().putString(KEY_ROLE, newRole).apply();
        }
    }

    public String getAvatarUri() {
        return prefs.getString(KEY_AVATAR_URI, "");
    }

    public void setAvatarUri(String avatarUri) {
        prefs.edit().putString(KEY_AVATAR_URI, avatarUri == null ? "" : avatarUri).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false) && getUserId() > 0;
    }

    public boolean isGuest() {
        return !isLoggedIn();
    }

    public long getUserId() {
        return isLoggedIn() ? prefs.getLong(KEY_USER_ID, -1L) : -1L;
    }

    public String getFullName() {
        return isLoggedIn() ? prefs.getString(KEY_NAME, "User") : "Guest User";
    }

    public String getEmail() {
        return isLoggedIn() ? prefs.getString(KEY_EMAIL, "") : "Browse public listings • Sign in to buy or sell";
    }

    public String getRole() {
        if (!isLoggedIn()) return ROLE_GUEST;
        return prefs.getString(KEY_ROLE, User.ROLE_BUYER);
    }

    public boolean isBuyer() {
        return isLoggedIn() && User.ROLE_BUYER.equals(getRole());
    }

    public boolean isSeller() {
        return isLoggedIn() && User.ROLE_SELLER.equals(getRole());
    }

    public boolean isAdmin() {
        return isLoggedIn() && User.ROLE_ADMIN.equals(getRole());
    }

    public boolean isNightMode() {
        return prefs.getBoolean(KEY_NIGHT_MODE, false);
    }

    public void setNightMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_NIGHT_MODE, enabled).apply();
    }

    public String getPreferredCurrency() {
        return prefs.getString(KEY_CURRENCY, "PKR");
    }

    public void setPreferredCurrency(String currency) {
        prefs.edit().putString(KEY_CURRENCY, currency).apply();
    }

    public boolean isMarketplacePreviewMode() {
        return isLoggedIn() && prefs.getBoolean(KEY_MARKETPLACE_PREVIEW, false);
    }

    public void setMarketplacePreviewMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_MARKETPLACE_PREVIEW, enabled).apply();
    }

    public void logout() {
        boolean night = isNightMode();
        prefs.edit().clear().putBoolean(KEY_NIGHT_MODE, night).apply();
    }
}
