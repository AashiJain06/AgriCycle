package com.agriloop.service;

import com.agriloop.common.WasteCatalog;
import com.agriloop.dto.Dtos.PriceSuggestion;
import com.agriloop.model.Role;
import com.agriloop.model.User;
import com.agriloop.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/** Rule-based "smart" features: price suggestion, carbon tracker, transport estimate. */
@Service
public class InsightService {
    /** INR per tonne per km (illustrative truck freight rate) */
    public static final double RATE_PER_TON_KM = 3.5;
    public static final double MIN_FARE = 300;

    private final UserRepository users;

    public InsightService(UserRepository users) {
        this.users = users;
    }

    public static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public static Set<String> interests(User u) {
        if (u.getInterestedTypes() == null || u.getInterestedTypes().isBlank()) {
            return Collections.emptySet();
        }
        return Arrays.stream(u.getInterestedTypes().split(","))
                .map(s -> s.trim().toUpperCase())
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    public double transportCost(double distanceKm, double quantityKg) {
        return round2(Math.max(MIN_FARE, distanceKm * (quantityKg / 1000.0) * RATE_PER_TON_KM));
    }

    /** Estimated CO2e (kg) avoided because the residue was sold instead of burned. */
    public double co2Saved(String wasteType, double quantityKg) {
        WasteCatalog.Info info = WasteCatalog.get(wasteType);
        double factor = info == null ? 1.2 : info.co2Factor();
        return round2(quantityKg * factor);
    }

    public PriceSuggestion suggest(String wasteType, double quantityKg) {
        WasteCatalog.Info info = WasteCatalog.get(wasteType);
        if (info == null) {
            throw com.agriloop.common.ApiException.bad("Unknown waste type");
        }
        int month = LocalDate.now().getMonthValue();
        boolean peak = info.peakMonths().contains(month);
        // harvest season = lots of supply -> slightly lower price; off season -> higher
        double seasonFactor = info.peakMonths().isEmpty() ? 1.0 : (peak ? 0.92 : 1.12);

        long interested = users.findByRoleAndVerifiedTrue(Role.INDUSTRY).stream()
                .filter(u -> !u.isBlocked() && interests(u).contains(info.key()))
                .count();
        double demandFactor = 1.0 + Math.min(0.20, interested * 0.02);
        double bulkFactor = quantityKg >= 5000 ? 0.95 : 1.0;

        double suggested = round2(info.basePrice() * seasonFactor * demandFactor * bulkFactor);
        String note = "Rule-based estimate: base price x season (" + (peak ? "harvest, high supply" : "off-season")
                + ") x demand (" + interested + " interested industries)"
                + (quantityKg >= 5000 ? " x bulk discount" : "") + ".";
        return new PriceSuggestion(info.key(), round2(suggested * 0.85), suggested, round2(suggested * 1.15),
                peak, (int) interested, note);
    }
}
