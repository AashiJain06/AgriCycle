package com.agriloop.controller;

import com.agriloop.common.ApiException;
import com.agriloop.dto.Dtos.ListingView;
import com.agriloop.dto.Dtos.RequestView;
import com.agriloop.dto.Dtos.TxView;
import com.agriloop.model.Role;
import com.agriloop.model.User;
import com.agriloop.repository.TradeTransactionRepository;
import com.agriloop.repository.UserRepository;
import com.agriloop.security.AuthUser;
import com.agriloop.service.ListingService;
import com.agriloop.service.NotificationService;
import com.agriloop.service.RequestService;
import com.agriloop.service.StatsService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** All /api/admin/** routes require ROLE_ADMIN (see SecurityConfig). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository users;
    private final TradeTransactionRepository txs;
    private final ListingService listings;
    private final RequestService requests;
    private final StatsService stats;
    private final NotificationService notifications;

    public AdminController(UserRepository users, TradeTransactionRepository txs, ListingService listings,
                           RequestService requests, StatsService stats, NotificationService notifications) {
        this.users = users;
        this.txs = txs;
        this.listings = listings;
        this.requests = requests;
        this.stats = stats;
        this.notifications = notifications;
    }

    @GetMapping("/users")
    public List<User> users(@RequestParam(required = false) Role role,
                            @RequestParam(required = false) Boolean verified) {
        return users.findAllByOrderByCreatedAtDesc().stream()
                .filter(u -> u.getRole() != Role.ADMIN)
                .filter(u -> role == null || u.getRole() == role)
                .filter(u -> verified == null || u.isVerified() == verified)
                .toList();
    }

    @PutMapping("/users/{id}/verified")
    @Transactional
    public User verify(@PathVariable Long id, @RequestParam boolean value) {
        User u = target(id);
        u.setVerified(value);
        notifications.send(u, value
                ? "Your account has been verified. You can now use all features."
                : "Your verification was removed by admin.");
        return u;
    }

    @PutMapping("/users/{id}/blocked")
    @Transactional
    public User block(@PathVariable Long id, @RequestParam boolean value) {
        User u = target(id);
        u.setBlocked(value);
        return u;
    }

    @GetMapping("/listings")
    public List<ListingView> listings() {
        return listings.all();
    }

    @PostMapping("/listings/{id}/close")
    public Map<String, String> closeListing(@PathVariable Long id) {
        listings.adminClose(id);
        return Map.of("message", "Listing closed");
    }

    @GetMapping("/requests")
    public List<RequestView> requests(@AuthenticationPrincipal AuthUser me) {
        return requests.all(me.id());
    }

    @GetMapping("/transactions")
    @Transactional(readOnly = true)
    public List<TxView> transactions() {
        return txs.findAllByOrderByCreatedAtDesc().stream().map(TxView::of).toList();
    }

    @GetMapping("/analytics")
    public Map<String, Object> analytics() {
        return stats.adminAnalytics();
    }

    private User target(Long id) {
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        if (u.getRole() == Role.ADMIN) {
            throw ApiException.forbidden("Admin accounts cannot be modified");
        }
        return u;
    }
}
