package com.agriloop.service;

import com.agriloop.model.*;
import com.agriloop.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.ToDoubleFunction;

@Service
public class StatsService {
    private final TradeTransactionRepository txs;
    private final ListingRepository listings;
    private final RequestRepository requests;
    private final PickupRepository pickups;
    private final UserRepository users;
    private final AccessService access;

    public StatsService(TradeTransactionRepository txs, ListingRepository listings, RequestRepository requests,
                        PickupRepository pickups, UserRepository users, AccessService access) {
        this.txs = txs;
        this.listings = listings;
        this.requests = requests;
        this.pickups = pickups;
        this.users = users;
        this.access = access;
    }

    private static double sum(List<TradeTransaction> list, ToDoubleFunction<TradeTransaction> f) {
        return InsightService.round2(list.stream().mapToDouble(f).sum());
    }

    public static String greenLevel(double co2Kg) {
        if (co2Kg < 100) return "Seedling";
        if (co2Kg < 1000) return "Green Farmer";
        if (co2Kg < 5000) return "Eco Champion";
        return "Planet Guardian";
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dashboard(Long userId) {
        User u = access.user(userId);
        Map<String, Object> m = new LinkedHashMap<>();
        if (u.getRole() == Role.FARMER) {
            List<TradeTransaction> tx = txs.findByFarmerIdOrderByCreatedAtDesc(userId);
            double co2 = sum(tx, TradeTransaction::getCo2SavedKg);
            m.put("totalEarned", sum(tx, TradeTransaction::getTotalAmount));
            m.put("kgSold", sum(tx, TradeTransaction::getQuantityKg));
            m.put("co2SavedKg", co2);
            m.put("greenScore", (int) Math.round(co2 / 10.0));
            m.put("greenLevel", greenLevel(co2));
            m.put("activeListings", listings.countByFarmerIdAndStatus(userId, ListingStatus.AVAILABLE));
            m.put("pendingRequests", requests.countByListingFarmerIdAndStatusIn(userId,
                    List.of(RequestStatus.PENDING)));
            m.put("dealsInProgress", requests.countByListingFarmerIdAndStatusIn(userId,
                    List.of(RequestStatus.ACCEPTED, RequestStatus.COUNTERED)));
        } else if (u.getRole() == Role.INDUSTRY) {
            List<TradeTransaction> tx = txs.findByIndustryIdOrderByCreatedAtDesc(userId);
            m.put("totalSpent", sum(tx, TradeTransaction::getTotalAmount));
            m.put("kgBought", sum(tx, TradeTransaction::getQuantityKg));
            m.put("co2SavedKg", sum(tx, TradeTransaction::getCo2SavedKg));
            m.put("openRequests", requests.countByIndustryIdAndStatusIn(userId,
                    List.of(RequestStatus.PENDING, RequestStatus.COUNTERED)));
            m.put("dealsInProgress", requests.countByIndustryIdAndStatusIn(userId,
                    List.of(RequestStatus.ACCEPTED)));
            m.put("completedDeals", tx.size());
        }
        return m;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> publicStats() {
        List<TradeTransaction> all = txs.findAll();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("kgSold", sum(all, TradeTransaction::getQuantityKg));
        m.put("co2SavedKg", sum(all, TradeTransaction::getCo2SavedKg));
        m.put("farmerEarnings", sum(all, TradeTransaction::getTotalAmount));
        m.put("deals", all.size());
        m.put("farmers", users.countByRole(Role.FARMER));
        m.put("industries", users.countByRole(Role.INDUSTRY));
        return m;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> adminAnalytics() {
        List<TradeTransaction> all = txs.findAll();
        Map<String, Double> byType = new TreeMap<>();
        Map<String, Double> monthly = new TreeMap<>();
        Map<String, Double> byState = new TreeMap<>();
        for (TradeTransaction t : all) {
            byType.merge(t.getWasteType(), t.getQuantityKg(), Double::sum);
            monthly.merge(YearMonth.from(t.getCreatedAt()).toString(), t.getTotalAmount(), Double::sum);
            String st = t.getFarmer().getState() == null || t.getFarmer().getState().isBlank()
                    ? "Unknown" : t.getFarmer().getState();
            byState.merge(st, t.getQuantityKg(), Double::sum);
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("farmers", users.countByRole(Role.FARMER));
        m.put("industries", users.countByRole(Role.INDUSTRY));
        m.put("pendingVerifications", users.countByRoleAndVerifiedFalse(Role.FARMER)
                + users.countByRoleAndVerifiedFalse(Role.INDUSTRY));
        m.put("activeListings", listings.countByStatus(ListingStatus.AVAILABLE));
        m.put("totalRequests", requests.count());
        m.put("completedDeals", all.size());
        m.put("totalKgSold", sum(all, TradeTransaction::getQuantityKg));
        m.put("totalValue", sum(all, TradeTransaction::getTotalAmount));
        m.put("totalCo2SavedKg", sum(all, TradeTransaction::getCo2SavedKg));
        m.put("byWasteType", byType);
        m.put("monthlyValue", monthly);
        m.put("byState", byState);
        return m;
    }
}
