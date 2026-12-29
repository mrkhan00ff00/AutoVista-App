package com.automarket.app.api;

import com.automarket.app.models.CurrencyRates;

import org.json.JSONObject;

/**
 * Integrates the Frankfurter Currency API (https://api.frankfurter.dev/v1/latest)
 * for live ECB foreign exchange reference rates.
 */
public final class FrankfurterApiService {
    public interface RatesCallback {
        void onResult(CurrencyRates rates);
        void onError(String error);
    }

    private static CurrencyRates cachedRates;

    private FrankfurterApiService() {}

    public static CurrencyRates getCachedRates() {
        return cachedRates;
    }

    public static void fetchLatestRates(final RatesCallback callback) {
        String url = "https://api.frankfurter.dev/v1/latest?base=USD&symbols=EUR,GBP,JPY,AUD";
        ApiClient.get(url, new ApiClient.Callback() {
            @Override
            public void onSuccess(String body) {
                try {
                    JSONObject root = new JSONObject(body);
                    String date = root.optString("date", "Latest");
                    JSONObject ratesObj = root.optJSONObject("rates");
                    if (ratesObj == null) {
                        callback.onError("Missing rates object in Frankfurter response");
                        return;
                    }
                    double eur = ratesObj.optDouble("EUR", 0.0);
                    double gbp = ratesObj.optDouble("GBP", 0.0);
                    double jpy = ratesObj.optDouble("JPY", 0.0);
                    double aud = ratesObj.optDouble("AUD", 0.0);
                    if (eur <= 0 || gbp <= 0) {
                        callback.onError("Incomplete currency data from Frankfurter API");
                        return;
                    }
                    cachedRates = new CurrencyRates(date, eur, gbp, jpy, aud);
                    callback.onResult(cachedRates);
                } catch (Exception e) {
                    callback.onError("Failed to parse Frankfurter API response");
                }
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }
}
