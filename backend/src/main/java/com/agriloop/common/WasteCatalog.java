package com.agriloop.common;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Master list of agricultural waste types.
 * NOTE: co2Factor and basePrice are ILLUSTRATIVE values for the academic demo
 * (kg CO2-equivalent avoided per kg of residue not burned, and INR per kg).
 * Replace them with figures from a cited source before presenting them as facts.
 */
public final class WasteCatalog {

    public record Info(String key, String label, double co2Factor, double basePrice,
                       List<Integer> peakMonths, String uses) {
    }

    private static final Map<String, Info> MAP = new LinkedHashMap<>();

    static {
        add("RICE_STRAW", "Rice Straw", 1.46, 2.5, List.of(10, 11),
                "Bio-ethanol and briquettes, paper & packaging pulp, mushroom beds, power generation");
        add("WHEAT_STRAW", "Wheat Straw", 1.51, 4.0, List.of(4, 5),
                "Cattle fodder, paper and board, biogas, bio-composites");
        add("SUGARCANE_BAGASSE", "Sugarcane Bagasse", 1.2, 1.8, List.of(11, 12, 1, 2, 3),
                "Cogeneration power, paper/pulp, biodegradable tableware, ethanol");
        add("RICE_HUSK", "Rice Husk", 1.3, 3.0, List.of(10, 11),
                "Boiler fuel, silica extraction, bricks, biochar");
        add("CORN_STOVER", "Corn Stover", 1.4, 2.5, List.of(9, 10),
                "Biogas, ethanol, fodder, fuel pellets");
        add("COTTON_STALK", "Cotton Stalk", 1.5, 3.0, List.of(11, 12, 1),
                "Briquettes and pellets, particle board, biochar");
        add("MUSTARD_STALK", "Mustard Stalk", 1.4, 3.0, List.of(3, 4),
                "Briquettes, boiler fuel, compost");
        add("COCONUT_SHELL", "Coconut Shell", 1.5, 12.0, List.of(),
                "Activated carbon, charcoal, handicrafts");
        add("OTHER", "Other Crop Residue", 1.2, 2.0, List.of(),
                "Compost, biogas, fuel pellets");
    }

    private WasteCatalog() {
    }

    private static void add(String key, String label, double co2, double price, List<Integer> peak, String uses) {
        MAP.put(key, new Info(key, label, co2, price, peak, uses));
    }

    public static Info get(String key) {
        return key == null ? null : MAP.get(key.trim().toUpperCase());
    }

    public static Collection<Info> all() {
        return MAP.values();
    }
}
