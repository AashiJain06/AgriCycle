package com.agriloop.controller;

import com.agriloop.dto.Dtos.*;
import com.agriloop.model.User;
import com.agriloop.security.AuthUser;
import com.agriloop.service.AccessService;
import com.agriloop.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService auth;
    private final AccessService access;

    public AuthController(AuthService auth, AccessService access) {
        this.auth = auth;
        this.access = access;
    }

    @PostMapping("/auth/register")
    public AuthResponse register(@Valid @RequestBody RegisterForm f) {
        return auth.register(f);
    }

    @PostMapping("/auth/login")
    public AuthResponse login(@Valid @RequestBody LoginForm f) {
        return auth.login(f);
    }

    @GetMapping("/me")
    public User me(@AuthenticationPrincipal AuthUser me) {
        return access.user(me.id());
    }

    @PutMapping("/me")
    public User updateMe(@AuthenticationPrincipal AuthUser me, @RequestBody ProfileForm f) {
        return auth.updateProfile(me.id(), f);
    }
}
