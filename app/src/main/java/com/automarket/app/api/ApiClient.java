package com.automarket.app.api;

import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ApiClient {
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(3);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onSuccess(String body);
        void onError(String message);
    }

    private ApiClient() {}

    public static void get(final String urlString, final Callback callback) {
        EXECUTOR.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(urlString);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Accept", "application/json");
                conn.setRequestProperty("User-Agent", "AutoMarketAndroidApp/1.0 (UniversityProject)");

                int code = conn.getResponseCode();
                InputStream stream = (code >= 200 && code < 300)
                        ? conn.getInputStream()
                        : conn.getErrorStream();

                if (stream == null) {
                    postError(callback, "HTTP " + code + ": Empty server response");
                    return;
                }

                StringBuilder sb = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                }

                String response = sb.toString().trim();
                if (code >= 200 && code < 300) {
                    if (response.isEmpty()) {
                        postError(callback, "Empty response returned from API");
                    } else {
                        postSuccess(callback, response);
                    }
                } else {
                    postError(callback, "HTTP " + code + " from API");
                }
            } catch (Exception e) {
                postError(callback, "Network unavailable: " + e.getMessage());
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }

    private static void postSuccess(final Callback callback, final String body) {
        MAIN_HANDLER.post(() -> callback.onSuccess(body));
    }

    private static void postError(final Callback callback, final String msg) {
        MAIN_HANDLER.post(() -> callback.onError(msg));
    }
}
