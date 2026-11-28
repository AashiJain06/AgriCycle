package com.agriloop.service;

import com.agriloop.common.ApiException;
import com.agriloop.common.WasteCatalog;
import com.agriloop.dto.Dtos.ListingForm;
import com.agriloop.dto.Dtos.ListingView;
import com.agriloop.model.Listing;
import com.agriloop.model.ListingStatus;
import com.agriloop.model.Role;
import com.agriloop.model.User;
import com.agriloop.repository.ListingRepository;
import com.agriloop.repository.ReviewRepository;
import com.agriloop.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ListingService {
    private final ListingRepository listings;
    private final UserRepository users;
    private final ReviewRepository reviews;
    private final AccessService access;
    private final InsightService insights;
    private final NotificationService notifications;

    public ListingService(ListingRepository listings, UserRepository users, ReviewRepository reviews,
                          AccessService access, InsightService insights, NotificationService notifications) {
        this.listings = listings;
        this.users = users;
        this.reviews = reviews;
        this.access = access;
        this.insights = insights;
        this.notifications = notifications;
    }

    @Transactional
    public ListingView create(Long farmerId, ListingForm f) {
        User farmer = access.active(farmerId, Role.FARMER);
        Listing l = new Listing();
        l.setFarmer(farmer);
        apply(l, f, farmer);
        listings.save(l);

        // smart matching: tell interested, verified industries about the new listing
        String label = WasteCatalog.get(l.getWasteType()).label();
        for (User ind : users.findByRoleAndVerifiedTrue(Role.INDUSTRY)) {
            if (!ind.isBlocked() && InsightService.interests(ind).contains(l.getWasteType())) {
                notifications.send(ind, "New match: " + Math.round(l.getQuantityKg()) + " kg " + label
                        + " listed in " + nz(l.getCity()) + " at Rs " + l.getPricePerKg() + "/kg");
            }
        }
        return toView(l, null);
    }

    @Transactional
    public ListingView update(Long farmerId, Long id, ListingForm f) {
        Listing l = owned(farmerId, id);
        if (l.getStatus() == ListingStatus.SOLD) {
            throw ApiException.bad("A sold listing cannot be edited");
        }
        apply(l, f, l.getFarmer());
        return toView(l, null);
    }

    @Transactional
    public void close(Long farmerId, Long id) {
        Listing l = owned(farmerId, id);
        l.setStatus(ListingStatus.CLOSED);
    }

    @Transactional
    public void adminClose(Long id) {
        Listing l = listings.findById(id).orElseThrow(() -> ApiException.notFound("Listing not found"));
        l.setStatus(ListingStatus.CLOSED);
    }

    @Transactional(readOnly = true)
    public List<ListingView> mine(Long farmerId) {
        return listings.findByFarmerIdOrderByCreatedAtDesc(farmerId).stream().map(l -> toView(l, null)).toList();
    }

    @Transactional(readOnly = true)
    public List<ListingView> all() {
        return listings.findAllByOrderByCreatedAtDesc().stream().map(l -> toView(l, null)).toList();
    }

    @Transactional(readOnly = true)
    public ListingView get(Long viewerId, Long id) {
        User viewer = access.user(viewerId);
        Listing l = listings.findById(id).orElseThrow(() -> ApiException.notFound("Listing not found"));
        return toView(l, viewer);
    }

    @Transactional(readOnly = true)
    public List<ListingView> search(Long viewerId, String type, String state, String city, String q,
                                    Double minQty, Double maxPrice, String sort, boolean recommended) {
        User viewer = access.user(viewerId);
        Set<String> interests = InsightService.interests(viewer);

        List<ListingView> out = listings.findByStatusOrderByCreatedAtDesc(ListingStatus.AVAILABLE).stream()
                .filter(l -> blank(type) || l.getWasteType().equalsIgnoreCase(type))
                .filter(l -> blank(state) || (l.getState() != null && l.getState().equalsIgnoreCase(state)))
                .filter(l -> blank(city) || (l.getCity() != null && l.getCity().toLowerCase().contains(city.toLowerCase())))
                .filter(l -> blank(q) || (l.getTitle() + " " + nz(l.getDescription())).toLowerCase().contains(q.toLowerCase()))
                .filter(l -> minQty == null || l.getQuantityKg() >= minQty)
                .filter(l -> maxPrice == null || l.getPricePerKg() <= maxPrice)
                .filter(l -> !recommended || interests.contains(l.getWasteType()))
                .map(l -> toView(l, viewer))
                .collect(Collectors.toCollection(ArrayList::new));

        Comparator<ListingView> cmp;
        String s = sort == null ? "newest" : sort;
        switch (s) {
            case "distance" -> cmp = Comparator.comparing(ListingView::distanceKm, Comparator.nullsLast(Comparator.naturalOrder()));
            case "price" -> cmp = Comparator.comparingDouble(ListingView::pricePerKg);
            case "quantity" -> cmp = Comparator.comparingDouble(ListingView::quantityKg).reversed();
            default -> cmp = null;
        }
        if (cmp != null) {
            out.sort(cmp);
        }
        return out;
    }

    // ---------- helpers ----------
    private Listing owned(Long farmerId, Long id) {
        Listing l = listings.findById(id).orElseThrow(() -> ApiException.notFound("Listing not found"));
        if (!l.getFarmer().getId().equals(farmerId)) {
            throw ApiException.forbidden("This is not your listing");
        }
        return l;
    }

    private void apply(Listing l, ListingForm f, User farmer) {
        WasteCatalog.Info info = WasteCatalog.get(f.wasteType());
        if (info == null) {
            throw ApiException.bad("Unknown waste type");
        }
        l.setWasteType(info.key());
        l.setTitle(f.title().trim());
        l.setDescription(f.description());
        l.setQuantityKg(f.quantityKg());
        l.setPricePerKg(f.pricePerKg());
        l.setCity(blank(f.city()) ? farmer.getCity() : f.city());
        l.setState(blank(f.state()) ? farmer.getState() : f.state());
        l.setLatitude(f.latitude() != null ? f.latitude() : farmer.getLatitude());
        l.setLongitude(f.longitude() != null ? f.longitude() : farmer.getLongitude());
        l.setImageUrl(f.imageUrl());
    }

    public ListingView toView(Listing l, User viewer) {
        User f = l.getFarmer();
        Double dist = null;
        Double cost = null;
        if (viewer != null && viewer.getRole() == Role.INDUSTRY
                && viewer.getLatitude() != null && viewer.getLongitude() != null) {
            Double lat = l.getLatitude() != null ? l.getLatitude() : f.getLatitude();
            Double lng = l.getLongitude() != null ? l.getLongitude() : f.getLongitude();
            if (lat != null && lng != null) {
                dist = Math.round(InsightService.haversineKm(viewer.getLatitude(), viewer.getLongitude(), lat, lng) * 10.0) / 10.0;
                cost = insights.transportCost(dist, l.getQuantityKg());
            }
        }
        WasteCatalog.Info info = WasteCatalog.get(l.getWasteType());
        String label = info == null ? l.getWasteType() : info.label();
        Double rating = reviews.averageFor(f.getId());
        if (rating != null) {
            rating = Math.round(rating * 10.0) / 10.0;
        }
        return new ListingView(l.getId(), f.getId(), f.getName(), f.isVerified(), rating,
                l.getWasteType(), label, l.getTitle(), l.getDescription(),
                l.getQuantityKg(), l.getPricePerKg(),
                l.getCity(), l.getState(), l.getLatitude(), l.getLongitude(), l.getImageUrl(),
                l.getStatus(), l.getCreatedAt(), dist, cost,
                insights.co2Saved(l.getWasteType(), l.getQuantityKg()));
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
