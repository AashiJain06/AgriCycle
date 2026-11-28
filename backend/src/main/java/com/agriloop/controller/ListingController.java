package com.agriloop.controller;

import com.agriloop.dto.Dtos.*;
import com.agriloop.security.AuthUser;
import com.agriloop.service.InsightService;
import com.agriloop.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ListingController {
    private final ListingService listings;
    private final InsightService insights;

    public ListingController(ListingService listings, InsightService insights) {
        this.listings = listings;
        this.insights = insights;
    }

    @PostMapping("/listings")
    @PreAuthorize("hasRole('FARMER')")
    public ListingView create(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody ListingForm f) {
        return listings.create(me.id(), f);
    }

    @GetMapping("/listings")
    public List<ListingView> search(@AuthenticationPrincipal AuthUser me,
                                    @RequestParam(required = false) String type,
                                    @RequestParam(required = false) String state,
                                    @RequestParam(required = false) String city,
                                    @RequestParam(required = false) String q,
                                    @RequestParam(required = false) Double minQty,
                                    @RequestParam(required = false) Double maxPrice,
                                    @RequestParam(required = false) String sort,
                                    @RequestParam(defaultValue = "false") boolean recommended) {
        return listings.search(me.id(), type, state, city, q, minQty, maxPrice, sort, recommended);
    }

    @GetMapping("/listings/mine")
    @PreAuthorize("hasRole('FARMER')")
    public List<ListingView> mine(@AuthenticationPrincipal AuthUser me) {
        return listings.mine(me.id());
    }

    @GetMapping("/listings/{id}")
    public ListingView one(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return listings.get(me.id(), id);
    }

    @PutMapping("/listings/{id}")
    @PreAuthorize("hasRole('FARMER')")
    public ListingView update(@AuthenticationPrincipal AuthUser me, @PathVariable Long id,
                              @Valid @RequestBody ListingForm f) {
        return listings.update(me.id(), id, f);
    }

    @DeleteMapping("/listings/{id}")
    @PreAuthorize("hasRole('FARMER')")
    public Map<String, String> close(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        listings.close(me.id(), id);
        return Map.of("message", "Listing closed");
    }

    @GetMapping("/insights/price")
    public PriceSuggestion price(@RequestParam String type, @RequestParam(defaultValue = "0") double quantityKg) {
        return insights.suggest(type, quantityKg);
    }
}
