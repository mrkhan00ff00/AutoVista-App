package com.automarket.app.api;

import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Integrates OpenStreetMap Nominatim Geocoding API (https://nominatim.org/)
 * for resolving Pakistani city/seller locations to real coordinates.
 */
public final class NominatimApiService {
    public interface GeoCallback {
        void onResult(double lat, double lon, String displayName);
        void onError(String error);
    }

    private NominatimApiService() {}

    public static void geocodeCity(final String cityQuery, final GeoCallback callback) {
        if (cityQuery == null || cityQuery.trim().isEmpty()) {
            callback.onError("Enter a city name first");
            return;
        }
        String query = cityQuery.trim();
        if (!query.toLowerCase().contains("pakistan")) {
            query = query + ", Pakistan";
        }
        String url = "https://nominatim.openstreetmap.org/search?q="
                + Uri.encode(query) + "&format=json&limit=1";

        ApiClient.get(url, new ApiClient.Callback() {
            @Override
            public void onSuccess(String body) {
                try {
                    JSONArray array = new JSONArray(body);
                    if (array.length() == 0) {
                        callback.onError("Location not found on OpenStreetMap");
                        return;
                    }
                    JSONObject first = array.getJSONObject(0);
                    double lat = Double.parseDouble(first.getString("lat"));
                    double lon = Double.parseDouble(first.getString("lon"));
                    String display = first.optString("display_name", cityQuery);
                    callback.onResult(lat, lon, display);
                } catch (Exception e) {
                    callback.onError("Failed to parse Nominatim geocoding response");
                }
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }
}
