package com.automarket.app.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class SecurityUtils {
    private static final String SALT = "AutoMarket2026Salt!";

    private SecurityUtils() {}

    public static String hashPassword(String rawPassword) {
        if (rawPassword == null) return "";
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest((SALT + rawPassword).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(encoded.length * 2);
            for (byte b : encoded) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return "";
        }
    }

    public static boolean verifyPassword(String rawPassword, String expectedHash) {
        if (rawPassword == null || expectedHash == null || expectedHash.isEmpty()) {
            return false;
        }
        String candidate = hashPassword(rawPassword);
        if (candidate.length() != expectedHash.length()) {
            return false;
        }
        int diff = 0;
        for (int i = 0; i < candidate.length(); i++) {
            diff |= candidate.charAt(i) ^ expectedHash.charAt(i);
        }
        return diff == 0;
    }
}
