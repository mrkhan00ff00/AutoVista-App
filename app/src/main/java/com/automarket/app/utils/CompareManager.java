package com.automarket.app.utils;

import java.util.ArrayList;
import java.util.List;

public final class CompareManager {
    private static final List<Long> compareIds = new ArrayList<>();

    private CompareManager() {}

    public static synchronized int addVehicle(long vehicleId) {
        if (compareIds.contains(vehicleId)) {
            return 0; // already present
        }
        if (compareIds.size() >= 2) {
            compareIds.remove(0);
        }
        compareIds.add(vehicleId);
        return 1; // added
    }

    public static synchronized void removeVehicle(long vehicleId) {
        compareIds.remove(vehicleId);
    }

    public static synchronized List<Long> getVehicleIds() {
        return new ArrayList<>(compareIds);
    }

    public static synchronized boolean contains(long vehicleId) {
        return compareIds.contains(vehicleId);
    }

    public static synchronized void clear() {
        compareIds.clear();
    }
}
