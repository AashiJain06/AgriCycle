package com.agriloop.controller;

import com.agriloop.dto.Dtos.*;
import com.agriloop.security.AuthUser;
import com.agriloop.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
public class RequestController {
    private final RequestService svc;

    public RequestController(RequestService svc) {
        this.svc = svc;
    }

    @PostMapping
    @PreAuthorize("hasRole('INDUSTRY')")
    public RequestView create(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody RequestForm f) {
        return svc.create(me.id(), f);
    }

    @GetMapping("/incoming")
    @PreAuthorize("hasRole('FARMER')")
    public List<RequestView> incoming(@AuthenticationPrincipal AuthUser me) {
        return svc.incoming(me.id());
    }

    @GetMapping("/outgoing")
    @PreAuthorize("hasRole('INDUSTRY')")
    public List<RequestView> outgoing(@AuthenticationPrincipal AuthUser me) {
        return svc.outgoing(me.id());
    }

    // ---- farmer ----
    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('FARMER')")
    public RequestView accept(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return svc.farmerAccept(me.id(), id);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('FARMER')")
    public RequestView reject(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return svc.farmerReject(me.id(), id);
    }

    @PostMapping("/{id}/counter")
    @PreAuthorize("hasRole('FARMER')")
    public RequestView counter(@AuthenticationPrincipal AuthUser me, @PathVariable Long id,
                               @Valid @RequestBody CounterForm f) {
        return svc.farmerCounter(me.id(), id, f.pricePerKg());
    }

    // ---- industry ----
    @PostMapping("/{id}/accept-counter")
    @PreAuthorize("hasRole('INDUSTRY')")
    public RequestView acceptCounter(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return svc.industryAcceptCounter(me.id(), id);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('INDUSTRY')")
    public RequestView cancel(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return svc.industryCancel(me.id(), id);
    }

    @PostMapping("/{id}/pickup")
    @PreAuthorize("hasRole('INDUSTRY')")
    public RequestView pickup(@AuthenticationPrincipal AuthUser me, @PathVariable Long id,
                              @Valid @RequestBody PickupForm f) {
        return svc.schedulePickup(me.id(), id, f);
    }

    @PostMapping("/{id}/confirm-pickup")
    @PreAuthorize("hasRole('INDUSTRY')")
    public RequestView confirm(@AuthenticationPrincipal AuthUser me, @PathVariable Long id,
                               @Valid @RequestBody OtpForm f) {
        return svc.confirmPickup(me.id(), id, f.otp());
    }

    // ---- both ----
    @PostMapping("/{id}/review")
    public Map<String, String> review(@AuthenticationPrincipal AuthUser me, @PathVariable Long id,
                                      @Valid @RequestBody ReviewForm f) {
        svc.review(me.id(), id, f);
        return Map.of("message", "Review saved");
    }
}
