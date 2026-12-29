package com.automarket.app.api;

import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Integrates the NHTSA vPIC Vehicle API (https://vpic.nhtsa.dot.gov/api/)
 * to retrieve verified vehicle makes and models.
 */
public final class NhtsaApiService {
    public interface ModelsCallback {
        void onResult(List<String> models, String makeName);
        void onError(String error);
    }

    private NhtsaApiService() {}

    public static void fetchModelsForMake(final String make, final ModelsCallback callback) {
        if (make == null || make.trim().isEmpty()) {
            callback.onError("Brand name is required for NHTSA lookup");
            return;
        }
        String encodedMake = Uri.encode(make.trim());
        String url = "https://vpic.nhtsa.dot.gov/api/vehicles/GetModelsForMake/" + encodedMake + "?format=json";
        ApiClient.get(url, new ApiClient.Callback() {
            @Override
            public void onSuccess(String body) {
                try {
                    JSONObject root = new JSONObject(body);
                    JSONArray results = root.optJSONArray("Results");
                    if (results == null || results.length() == 0) {
                        callback.onError("No NHTSA models found for " + make);
                        return;
                    }
                    List<String> models = new ArrayList<>();
                    String resolvedMake = make.trim();
                    for (int i = 0; i < results.length(); i++) {
                        JSONObject item = results.optJSONObject(i);
                        if (item != null) {
                            if (i == 0) {
                                resolvedMake = item.optString("Make_Name", resolvedMake);
                            }
                            String modelName = item.optString("Model_Name", "").trim();
                            if (!modelName.isEmpty() && !models.contains(modelName)) {
                                models.add(modelName);
                            }
                        }
                    }
                    if (models.isEmpty()) {
                        callback.onError("Empty model catalog from NHTSA");
                    } else {
                        callback.onResult(models, resolvedMake);
                    }
                } catch (Exception e) {
                    callback.onError("Failed to parse NHTSA API response");
                }
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }
}
