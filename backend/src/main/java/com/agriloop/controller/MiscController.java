package com.agriloop.controller;

import com.agriloop.common.WasteCatalog;
import com.agriloop.dto.Dtos.TxView;
import com.agriloop.model.Notification;
import com.agriloop.model.Role;
import com.agriloop.model.User;
import com.agriloop.repository.TradeTransactionRepository;
import com.agriloop.security.AuthUser;
import com.agriloop.service.AccessService;
import com.agriloop.service.NotificationService;
import com.agriloop.service.StatsService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Transactions, notifications, dashboard and public endpoints. */
@RestController
@RequestMapping("/api")
public class MiscController {
    private final TradeTransactionRepository txs;
    private final NotificationService notifications;
    private final StatsService stats;
    private final AccessService access;

    public MiscController(TradeTransactionRepository txs, NotificationService notifications,
                          StatsService stats, AccessService access) {
        this.txs = txs;
        this.notifications = notifications;
        this.stats = stats;
        this.access = access;
    }

    @GetMapping("/transactions")
    @Transactional(readOnly = true)
    public List<TxView> myTransactions(@AuthenticationPrincipal AuthUser me) {
        User u = access.user(me.id());
        var list = u.getRole() == Role.FARMER
                ? txs.findByFarmerIdOrderByCreatedAtDesc(u.getId())
                : u.getRole() == Role.INDUSTRY
                ? txs.findByIndustryIdOrderByCreatedAtDesc(u.getId())
                : txs.findAllByOrderByCreatedAtDesc();
        return list.stream().map(TxView::of).toList();
    }

    @GetMapping("/notifications")
    public List<Notification> notifications(@AuthenticationPrincipal AuthUser me) {
        return notifications.latest(me.id());
    }

    @PostMapping("/notifications/read-all")
    public Map<String, String> readAll(@AuthenticationPrincipal AuthUser me) {
        notifications.markAllSeen(me.id());
        return Map.of("message", "ok");
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(@AuthenticationPrincipal AuthUser me) {
        return stats.dashboard(me.id());
    }

    @GetMapping("/public/stats")
    public Map<String, Object> publicStats() {
        return stats.publicStats();
    }

    @GetMapping("/public/waste-types")
    public Collection<WasteCatalog.Info> wasteTypes() {
        return WasteCatalog.all();
    }
}
